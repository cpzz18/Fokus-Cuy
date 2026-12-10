package com.example.fokus_cuy.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class GroqTaskBreakdownParserTest {

    @Test
    fun `parseBreakdownJson parses valid subtasks and clamps pomodoro estimates to 1-4`() {
        val raw = """
            ```json
            {
              "title": "Laporan Praktikum Basis Data",
              "subtasks": [
                { "title": "Baca modul bab 1", "pomodoroEstimate": 0 },
                { "title": "Buat skema ERD", "pomodoroEstimate": 2 },
                { "title": "Implementasi SQL & uji query", "pomodoroEstimate": 9 }
              ]
            }
            ```
        """.trimIndent()

        val result = GroqTaskBreakdownService.parseBreakdownJson(raw)

        assertEquals("Laporan Praktikum Basis Data", result.suggestedTitle)
        assertEquals(3, result.subtasks.size)
        assertEquals("Baca modul bab 1" to 1, result.subtasks[0])
        assertEquals("Buat skema ERD" to 2, result.subtasks[1])
        assertEquals("Implementasi SQL & uji query" to 4, result.subtasks[2])
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parseBreakdownJson throws when subtasks array is empty`() {
        val raw = """{"title": "Kosong", "subtasks": []}"""
        GroqTaskBreakdownService.parseBreakdownJson(raw)
    }
}
