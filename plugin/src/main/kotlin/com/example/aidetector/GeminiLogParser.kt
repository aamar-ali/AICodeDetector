package com.example.aidetector

import com.intellij.openapi.diagnostic.Logger
import java.io.File
import java.io.RandomAccessFile

class GeminiLogParser(private val logFile: File) {
    private val LOG = Logger.getInstance(EditorListener::class.java)
    private var lastReadPosition: Long = 0 // Tracks where we left off last time

    private val selectedContentRegex = Regex(
        """selected_content:\s*"((?:[^"\\]|\\.)*)"""",
        RegexOption.MULTILINE
    )

    /**
     * Reads only new lines added to the log file since the last read.
     */
    private fun readNewLogLines(): String {
        if (!logFile.exists()) {
            LOG.info("Log file does not exist: $logFile")
            return ""
        }

        RandomAccessFile(logFile, "r").use { raf ->
            raf.seek(lastReadPosition) // Move to last read position

            val newBytes = ByteArray((raf.length() - lastReadPosition).toInt())
            raf.readFully(newBytes) // Read the new content
            lastReadPosition = raf.filePointer // Update position for next read

            return String(newBytes, Charsets.UTF_8)
        }
    }

    /**
     * Parses only the new Gemini/AI code snippets.
     */
    fun parseNewAICodeSnippets(): List<String> {
        val rawLog = readNewLogLines()
        if (rawLog.isEmpty()) return emptyList()

        return selectedContentRegex.findAll(rawLog).map { match ->
            match.groups[1]?.value
                ?.replace("\\n", "\n")
                ?.replace("\\\"", "\"") ?: ""
        }.toList()
    }

    /**
     * Updates AI stats service with only new snippets.
     */
    fun updateAiStats(statsService: CodeStatsService) {
        val snippets = parseNewAICodeSnippets()
        snippets.forEach { snippet ->
            val charCount = snippet.length
            LOG.info("Adding $charCount chars to AI-generated stats")
            statsService.recordAiGenerated(charCount)
        }
    }
}
