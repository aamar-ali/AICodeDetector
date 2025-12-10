package com.example.aidetector

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys

class MarkCopyPastedAction : AnAction("Mark as Copy Pasted") {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getRequiredData(CommonDataKeys.EDITOR)

        val selectedText = editor.selectionModel.selectedText ?: return

        val stats = project.getService(CodeStatsService::class.java)
        stats.recordCopyPasted(selectedText.length)
    }
}
