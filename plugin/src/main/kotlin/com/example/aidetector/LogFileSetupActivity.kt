package com.example.aidetector

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileChooser.FileChooser
import com.intellij.openapi.fileChooser.FileChooserDescriptor
import com.intellij.openapi.project.Project
import com.intellij.openapi.startup.StartupActivity
import com.intellij.openapi.ui.Messages


class LogFileSetupActivity : StartupActivity {
    override fun runActivity(project: Project) {
        val settings = PluginSettings.getInstance()
        if (settings.ideaLogPath.isNullOrEmpty()) {
            ApplicationManager.getApplication().invokeLater {
                val chooser = FileChooserDescriptor(true, false, false, false, false, false)
                val file = FileChooser.chooseFile(chooser, project, null)
                if (file != null) {
                    settings.ideaLogPath = file.path
                    Messages.showInfoMessage(
                        project,
                        "Log file saved: ${file.path}",
                        "AI Detector Plugin"
                    )
                } else {
                    Messages.showWarningDialog(
                        project,
                        "Log file not selected. Some features may not work.",
                        "AI Detector Plugin"
                    )
                }
            }
        }
    }
}