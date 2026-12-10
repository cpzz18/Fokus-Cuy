package com.example.fokus_cuy.data.remote

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader
import com.tom_roush.pdfbox.pdmodel.PDDocument
import com.tom_roush.pdfbox.text.PDFTextStripper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class ExtractedPdfContent(
    val fileName: String,
    val text: String
)

/**
 * Mengekstrak teks dari file PDF lokal (maksimal 5 halaman / 4.000 karakter) di Dispatchers.IO.
 */
object PdfTextExtractor {

    private const val MAX_PAGES = 5
    private const val MAX_CHARS = 4_000

    suspend fun extract(context: Context, uri: Uri): Result<ExtractedPdfContent> =
        withContext(Dispatchers.IO) {
            runCatching {
                PDFBoxResourceLoader.init(context.applicationContext)
                val fileName = resolveFileName(context, uri)
                val extracted = context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    PDDocument.load(inputStream).use { document ->
                        val stripper = PDFTextStripper().apply {
                            startPage = 1
                            endPage = minOf(document.numberOfPages, MAX_PAGES)
                        }
                        stripper.getText(document)
                    }
                }.orEmpty().trim().take(MAX_CHARS)

                ExtractedPdfContent(
                    fileName = fileName,
                    text = extracted
                )
            }
        }

    private fun resolveFileName(context: Context, uri: Uri): String {
        context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (idx >= 0) {
                        val name = cursor.getString(idx)
                        if (!name.isNullOrBlank()) return name
                    }
                }
            }
        return uri.lastPathSegment?.substringAfterLast('/')?.ifBlank { "dokumen.pdf" } ?: "dokumen.pdf"
    }
}
