package com.example.aidetector

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.Service.Level
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage


@State(name = "AiDetectorSettings", storages = [Storage("AiDetectorSettings.xml")])
@Service(Level.APP)
class PluginSettings : PersistentStateComponent<PluginSettings> {
    var ideaLogPath: String? = null

    companion object {
        fun getInstance(): PluginSettings =
            ApplicationManager.getApplication().getService(PluginSettings::class.java)
    }

    override fun getState(): PluginSettings? = this
    override fun loadState(state: PluginSettings) {
        this.ideaLogPath = state.ideaLogPath
    }
}