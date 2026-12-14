package com.example.fokus_cuy.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class AppUpdateManagerTest {

    @Test
    fun `parseUpdateMetadata returns update info when remoteVersionCode is higher`() {
        val json = """
            {
              "versionCode": 12,
              "versionName": "1.0.12",
              "apkUrl": "https://github.com/cpzz18/Fokus-Cuy/releases/download/latest/FokusCuy-latest.apk",
              "releaseNotes": "Perbaikan logout & auto-update"
            }
        """.trimIndent()

        val result = AppUpdateManager.parseUpdateMetadata(
            versionJson = json,
            fallbackApkUrl = "",
            currentVersionCode = 5
        )

        assertNotNull(result)
        assertEquals(12, result?.versionCode)
        assertEquals("1.0.12", result?.versionName)
        assertEquals("Perbaikan logout & auto-update", result?.releaseNotes)
    }

    @Test
    fun `parseUpdateMetadata returns null when already on latest version`() {
        val json = """
            {
              "versionCode": 5,
              "versionName": "1.0.5",
              "apkUrl": "https://example.com/app.apk"
            }
        """.trimIndent()

        val result = AppUpdateManager.parseUpdateMetadata(
            versionJson = json,
            fallbackApkUrl = "",
            currentVersionCode = 5
        )

        assertNull(result)
    }

    @Test
    fun `parseReleaseFallback extracts versionCode from release tag`() {
        val releaseJson = """
            {
              "tag_name": "v1.0.15",
              "body": "Rilis fitur baru"
            }
        """.trimIndent()

        val result = AppUpdateManager.parseReleaseFallback(
            releaseJson = releaseJson,
            apkUrl = "https://example.com/FokusCuy-latest.apk",
            currentVersionCode = 10
        )

        assertNotNull(result)
        assertEquals(15, result?.versionCode)
        assertEquals("v1.0.15", result?.versionName)
    }
}
