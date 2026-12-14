package com.example.fokus_cuy.data.remote

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.FileProvider
import com.example.fokus_cuy.BuildConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

data class AppUpdateInfo(
    val versionCode: Int,
    val versionName: String,
    val apkDownloadUrl: String,
    val releaseNotes: String
)

/**
 * Pengelola pembaruan APK mandiri melalui GitHub Releases tanpa Google Play Store.
 */
object AppUpdateManager {

    private const val LATEST_RELEASE_API =
        "https://api.github.com/repos/cpzz18/Fokus-Cuy/releases/latest"
    private const val TIMEOUT_MS = 15_000
    private const val DOWNLOAD_TIMEOUT_MS = 60_000

    suspend fun checkForUpdate(
        currentVersionCode: Int = BuildConfig.VERSION_CODE
    ): Result<AppUpdateInfo?> = withContext(Dispatchers.IO) {
        try {
            val releaseJson = fetchText(LATEST_RELEASE_API)
            val root = JSONObject(releaseJson)
            val assets = root.optJSONArray("assets")

            var versionJsonUrl: String? = null
            var apkUrl: String? = null
            if (assets != null) {
                for (i in 0 until assets.length()) {
                    val asset = assets.optJSONObject(i) ?: continue
                    val name = asset.optString("name")
                    val downloadUrl = asset.optString("browser_download_url")
                    when {
                        name.equals("version.json", ignoreCase = true) -> versionJsonUrl = downloadUrl
                        name.endsWith(".apk", ignoreCase = true) -> apkUrl = downloadUrl
                    }
                }
            }

            if (versionJsonUrl != null) {
                val versionRaw = fetchText(versionJsonUrl)
                val parsed = parseUpdateMetadata(
                    versionJson = versionRaw,
                    fallbackApkUrl = apkUrl.orEmpty(),
                    currentVersionCode = currentVersionCode
                )
                return@withContext Result.success(parsed)
            }

            val parsedFromRelease = parseReleaseFallback(
                releaseJson = releaseJson,
                apkUrl = apkUrl.orEmpty(),
                currentVersionCode = currentVersionCode
            )
            Result.success(parsedFromRelease)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    internal fun parseUpdateMetadata(
        versionJson: String,
        fallbackApkUrl: String,
        currentVersionCode: Int
    ): AppUpdateInfo? {
        val obj = JSONObject(versionJson)
        val remoteCode = obj.optInt("versionCode", 0)
        val remoteName = obj.optString("versionName").trim()
        val downloadUrl = obj.optString("apkUrl").trim().ifBlank { fallbackApkUrl }
        val notes = obj.optString("releaseNotes").trim()
        if (remoteCode <= currentVersionCode || downloadUrl.isBlank()) return null
        return AppUpdateInfo(
            versionCode = remoteCode,
            versionName = remoteName.ifBlank { "v$remoteCode" },
            apkDownloadUrl = downloadUrl,
            releaseNotes = notes
        )
    }

    internal fun parseReleaseFallback(
        releaseJson: String,
        apkUrl: String,
        currentVersionCode: Int
    ): AppUpdateInfo? {
        if (apkUrl.isBlank()) return null
        val root = JSONObject(releaseJson)
        val tagName = root.optString("tag_name").trim()
        val remoteCode = Regex("(\\d+)$").find(tagName)?.groupValues?.get(1)?.toIntOrNull() ?: 0
        if (remoteCode <= currentVersionCode) return null
        return AppUpdateInfo(
            versionCode = remoteCode,
            versionName = tagName.ifBlank { "v$remoteCode" },
            apkDownloadUrl = apkUrl,
            releaseNotes = root.optString("body").trim()
        )
    }

    suspend fun downloadAndInstall(
        context: Context,
        updateInfo: AppUpdateInfo,
        onProgress: (Int) -> Unit
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val updatesDir = File(context.cacheDir, "updates").apply { mkdirs() }
            val apkFile = File(updatesDir, "FokusCuy-latest.apk")

            val connection = (URL(updateInfo.apkDownloadUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = DOWNLOAD_TIMEOUT_MS
                instanceFollowRedirects = true
            }

            try {
                val status = connection.responseCode
                if (status !in 200..299) {
                    throw IllegalStateException("Gagal mengunduh APK (HTTP $status)")
                }
                val totalBytes = connection.contentLengthLong.coerceAtLeast(1L)
                var downloadedBytes = 0L
                val buffer = ByteArray(DEFAULT_BUFFER_SIZE)

                connection.inputStream.use { input ->
                    FileOutputStream(apkFile).use { output ->
                        while (true) {
                            val read = input.read(buffer)
                            if (read == -1) break
                            output.write(buffer, 0, read)
                            downloadedBytes += read
                            val pct = ((downloadedBytes * 100L) / totalBytes).toInt().coerceIn(0, 100)
                            withContext(Dispatchers.Main) { onProgress(pct) }
                        }
                    }
                }
            } finally {
                connection.disconnect()
            }

            withContext(Dispatchers.Main) {
                launchApkInstaller(context, apkFile)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun launchApkInstaller(context: Context, apkFile: File) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            !context.packageManager.canRequestPackageInstalls()
        ) {
            val settingsIntent = Intent(
                Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                Uri.parse("package:${context.packageName}")
            ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(settingsIntent)
            return
        }

        val apkUri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            apkFile
        )
        val installIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(apkUri, "application/vnd.android.package-archive")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(installIntent)
    }

    private fun fetchText(urlString: String): String {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = TIMEOUT_MS
            readTimeout = TIMEOUT_MS
            instanceFollowRedirects = true
            setRequestProperty("Accept", "application/vnd.github+json")
            setRequestProperty("User-Agent", "FokusCuy-Android/${BuildConfig.VERSION_NAME}")
        }
        return try {
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use(BufferedReader::readText).orEmpty()
            if (status !in 200..299) {
                throw IllegalStateException("GitHub API HTTP $status")
            }
            text
        } finally {
            connection.disconnect()
        }
    }
}
