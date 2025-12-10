package com.example.aidetector

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.PathManager
import java.io.File
import java.nio.file.Paths

class AIGenerationParserAction : AnAction("Sync AI Generation") {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val ideaLog = Paths.get(PathManager.getLogPath(), "idea.log").toFile()
        val parser = GeminiLogParser(ideaLog)
        // Update your AI stats
        val statsService = project.getService(CodeStatsService::class.java)
        parser.updateAiStats(statsService)

    }
}
