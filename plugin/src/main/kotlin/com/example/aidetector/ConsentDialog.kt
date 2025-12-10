package com.example.aidetector

import com.intellij.openapi.ui.Messages
import com.intellij.openapi.project.Project

object ConsentDialog {
    fun ask(project: Project): Boolean {
        val res = Messages.showYesNoDialog(
            project,
            "AI Detector can send code snippets to a remote analysis service.\nDo you allow remote analysis for this project?",
            "AI Detector — Remote Analysis Consent",
            "Allow",
            "Deny",
            Messages.getWarningIcon()
        )
        return res == Messages.YES
    }
}
