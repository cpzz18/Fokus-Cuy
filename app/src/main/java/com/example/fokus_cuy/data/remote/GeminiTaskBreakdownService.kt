package com.example.fokus_cuy.data.remote

import android.content.Context
import android.net.Uri
import android.util.Base64
import com.example.fokus_cuy.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.ByteArrayOutputStream
import java.io.InputStream
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

/**
 * Klien ringan Google Gemini API (gemini-2.5-flash) untuk memecah tugas dan file PDF asli
 * menjadi daftar langkah kerja (subtask) + estimasi sesi Pomodoro (1..4).
 */
object GeminiTaskBreakdownService {

    private const val MODEL = "gemini-3.5-flash-lite"
    private const val ENDPOINT_BASE = "https://generativelanguage.googleapis.com/v1beta/models"
    private const val TIMEOUT_MS = 25_000
    private const val MAX_PDF_BYTES = 4 * 1024 * 1024 // 4 MB

    suspend fun breakdownTask(
        context: Context,
        taskTitle: String,
        pdfUri: Uri? = null,
        fallbackFileName: String? = null,
        fallbackDesc: String? = null
    ): Result<AiBreakdownResult> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY.trim()
        if (apiKey.isEmpty()) {
            return@withContext Result.failure(
                IllegalStateException(
                    "GEMINI_API_KEY belum diisi di local.properties. Dapatkan API key gratis di aistudio.google.com."
                )
            )
        }

        val cleanTitle = taskTitle.trim()
        if (cleanTitle.isEmpty() && pdfUri == null && fallbackFileName.isNullOrBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("Isi judul tugas atau pilih file PDF terlebih dahulu.")
            )
        }

        try {
            val parts = JSONArray()

            if (pdfUri != null) {
                val pdfBytes = context.contentResolver.openInputStream(pdfUri)?.use { input ->
                    readBoundedBytes(input, MAX_PDF_BYTES)
                } ?: throw IllegalStateException("Gagal membaca file PDF yang dipilih.")

                val encoded = Base64.encodeToString(pdfBytes, Base64.NO_WRAP)
                parts.put(
                    JSONObject().apply {
                        put(
                            "inline_data",
                            JSONObject().apply {
                                put("mime_type", "application/pdf")
                                put("data", encoded)
                            }
                        )
                    }
                )
            }

            val promptText = buildString {
                appendLine("Kamu adalah asisten produktivitas mahasiswa.")
                if (cleanTitle.isNotEmpty()) appendLine("Judul tugas: $cleanTitle")
                if (pdfUri == null && !fallbackFileName.isNullOrBlank()) {
                    appendLine("Topik dokumen: $fallbackFileName (${fallbackDesc.orEmpty()})")
                }
                appendLine()
                appendLine(
                    "Pecah tugas/dokumen di atas menjadi 3 sampai 6 langkah kerja kecil yang konkret dalam Bahasa Indonesia. " +
                        "Berikan estimasi sesi Pomodoro (integer 1 sampai 4, di mana 1 sesi = 25 menit) per langkah."
                )
                appendLine(
                    "Balas HANYA JSON valid dengan struktur: " +
                        "{\"title\": \"judul ringkas\", \"subtasks\": [{\"title\": \"langkah\", \"pomodoroEstimate\": 1}]}"
                )
            }

            parts.put(JSONObject().put("text", promptText))

            val payload = JSONObject().apply {
                put(
                    "contents",
                    JSONArray().put(
                        JSONObject().apply {
                            put("parts", parts)
                        }
                    )
                )
                put(
                    "generationConfig",
                    JSONObject().apply {
                        put("temperature", 0.3)
                        put("responseMimeType", "application/json")
                    }
                )
            }

            val url = URL("$ENDPOINT_BASE/$MODEL:generateContent")
            val connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                doOutput = true
                setRequestProperty("x-goog-api-key", apiKey)
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
            }

            try {
                OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                    writer.write(payload.toString())
                }

                val status = connection.responseCode
                val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                val rawResponse = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()

                if (status !in 200..299) {
                    val errorMsg = runCatching {
                        JSONObject(rawResponse).optJSONObject("error")?.optString("message")
                    }.getOrNull()?.takeIf { it.isNotBlank() } ?: "HTTP $status"
                    throw IllegalStateException("Gagal menghubungi Gemini AI: $errorMsg")
                }

                val textContent = JSONObject(rawResponse)
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                Result.success(AiBreakdownParser.parseBreakdownJson(textContent))
            } finally {
                connection.disconnect()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun readBoundedBytes(input: InputStream, maxBytes: Int): ByteArray {
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        val out = ByteArrayOutputStream()
        var total = 0
        while (true) {
            val read = input.read(buffer)
            if (read == -1) break
            total += read
            require(total <= maxBytes) {
                "Ukuran PDF maksimal 4 MB agar dapat diproses cepat oleh AI."
            }
            out.write(buffer, 0, read)
        }
        return out.toByteArray()
    }
}
