package com.example.aidetector

import com.intellij.openapi.project.Project

object ModeSettings {
    private var _mode = "local"
    private val remoteConsent = mutableSetOf<String>()

    val modeValue: String get() = _mode
    fun setMode(m: String) { _mode = m }

    fun allowRemoteForProject(project: Project) { remoteConsent.add(project.locationHash()) }
    fun revokeRemoteForProject(project: Project) { remoteConsent.remove(project.locationHash()) }
    fun remoteAllowed(project: Project): Boolean = remoteConsent.contains(project.locationHash())

    private fun Project.locationHash(): String = this.basePath ?: this.name
}
