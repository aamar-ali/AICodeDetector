package com.example.aidetector

import com.intellij.openapi.actionSystem.*
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.EditorFactory

class CodeStatsGroup : ActionGroup() {

    override fun update(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR)

        val hasSelection = editor?.selectionModel?.hasSelection() == true

        e.presentation.isEnabledAndVisible = hasSelection
    }

    override fun getChildren(e: AnActionEvent?): Array<AnAction> {
        return arrayOf(
            MarkAIAction(),
            MarkCopyPastedAction()
        )
    }
}