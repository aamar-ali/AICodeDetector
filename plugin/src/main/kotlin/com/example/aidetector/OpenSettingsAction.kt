package com.example.aidetector

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages

class OpenSettingsAction : AnAction() {
    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val allowed = ModeSettings.remoteAllowed(project)
        val mode = ModeSettings.modeValue
        val choice = Messages.showYesNoDialog(project, "AI Detector settings:\nMode: $mode\nRemote allowed: $allowed\n\nAllow remote analysis for this project?", "AI Detector Settings", Messages.getQuestionIcon())
        if (choice == Messages.YES) {
            ModeSettings.allowRemoteForProject(project)
        } else {
            ModeSettings.revokeRemoteForProject(project)
        }
    }
}
