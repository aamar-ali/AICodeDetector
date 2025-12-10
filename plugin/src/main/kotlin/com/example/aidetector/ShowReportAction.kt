package com.example.aidetector

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages

class ShowReportAction : AnAction("Show Report") {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val stats = project.getService(CodeStatsService::class.java)

        val report = """
            AI Generated: ${stats.state.aiGenerated} chars
            Copy Pasted: ${stats.state.copyPasted} chars
            Manual: ${stats.state.manualTyped} chars
            
            AI Generated: ${stats.getAIPercentage()}%
            Copy Pasted: ${stats.getCopyPercentage()}%
            Manual: ${stats.getManualPercentage()}%
        """.trimIndent()

        Messages.showInfoMessage(project, report, "Code Stats Report")
    }
}