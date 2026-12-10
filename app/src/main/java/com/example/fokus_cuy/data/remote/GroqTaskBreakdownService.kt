package com.example.fokus_cuy.data.remote

import com.example.fokus_cuy.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class AiBreakdownResult(
    val suggestedTitle: String?,
    val subtasks: List<Pair<String, Int>>
)

/**
 * Klien ringan Groq Chat Completions API (Llama 3) untuk memecah tugas/PDF menjadi daftar subtask.
 * Menggunakan HttpURLConnection + org.json bawaan Android tanpa overhead dependency tambahan.
 */
object GroqTaskBreakdownService {

    private const val ENDPOINT = "https://api.groq.com/openai/v1/chat/completions"
    private const val MODEL = "llama-3.1-8b-instant"
    private const val TIMEOUT_MS = 20_000

    suspend fun breakdownTask(
        taskTitle: String,
        pdfFileName: String? = null,
        pdfText: String? = null
    ): Result<AiBreakdownResult> = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GROQ_API_KEY.trim()
        if (apiKey.isEmpty()) {
            return@withContext Result.failure(
                IllegalStateException(
                    "GROQ_API_KEY belum diisi di local.properties. Tambahkan key dari console.groq.com."
                )
            )
        }

        val cleanTitle = taskTitle.trim()
        val cleanPdf = pdfText?.trim().orEmpty()
        if (cleanTitle.isEmpty() && cleanPdf.isEmpty() && pdfFileName.isNullOrBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("Isi judul tugas atau pilih file PDF terlebih dahulu.")
            )
        }

        runCatching {
            val userPrompt = buildString {
                if (cleanTitle.isNotEmpty()) appendLine("Judul tugas: $cleanTitle")
                if (!pdfFileName.isNullOrBlank()) appendLine("Nama file modul/tugas: $pdfFileName")
                if (cleanPdf.isNotEmpty()) {
                    appendLine("Isi ringkas dokumen:")
                    appendLine(cleanPdf.take(3500))
                }
                appendLine()
                appendLine(
                    "Pecah tugas di atas menjadi 3 sampai 6 langkah kerja kecil yang konkret dan mudah dikerjakan mahasiswa dalam Bahasa Indonesia. " +
                        "Berikan estimasi sesi Pomodoro (1..4, di mana 1 sesi = 25 menit) per langkah."
                )
            }

            val payload = JSONObject().apply {
                put("model", MODEL)
                put("temperature", 0.3)
                put("response_format", JSONObject().put("type", "json_object"))
                put(
                    "messages",
                    JSONArray().apply {
                        put(
                            JSONObject().apply {
                                put("role", "system")
                                put(
                                    "content",
                                    "Kamu adalah asisten produktivitas mahasiswa. Selalu balas HANYA JSON valid dengan format: " +
                                        "{\"title\": \"string opsional\", \"subtasks\": [{\"title\": \"string\", \"pomodoroEstimate\": 1}]}. " +
                                        "pomodoroEstimate wajib integer 1 sampai 4."
                                )
                            }
                        )
                        put(
                            JSONObject().apply {
                                put("role", "user")
                                put("content", userPrompt)
                            }
                        )
                    }
                )
            }

            val connection = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                doOutput = true
                setRequestProperty("Authorization", "Bearer $apiKey")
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
                    throw IllegalStateException("Gagal menghubungi Groq AI: $errorMsg")
                }

                val contentJson = JSONObject(rawResponse)
                    .getJSONArray("choices")
                    .getJSONObject(0)
                    .getJSONObject("message")
                    .getString("content")

                parseBreakdownJson(contentJson)
            } finally {
                connection.disconnect()
            }
        }
    }

    internal fun parseBreakdownJson(jsonContent: String): AiBreakdownResult {
        val cleaned = jsonContent
            .trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()

        val root = JSONObject(cleaned)
        val suggestedTitle = root.optString("title").trim().takeIf { it.isNotEmpty() }
        val array = root.optJSONArray("subtasks") ?: JSONArray()

        val steps = mutableListOf<Pair<String, Int>>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val stepTitle = item.optString("title").trim().take(255)
            if (stepTitle.isEmpty()) continue
            val estimate = item.optInt("pomodoroEstimate", 1).coerceIn(1, 4)
            steps.add(stepTitle to estimate)
        }

        require(steps.isNotEmpty()) { "AI tidak mengembalikan daftar langkah kerja yang valid." }
        return AiBreakdownResult(suggestedTitle = suggestedTitle, subtasks = steps)
    }
}
