package com.example.aidetector

import com.intellij.openapi.options.Configurable
import javax.swing.*

class PluginSettingsConfigurable : Configurable {

    private var panel: JPanel? = null
    private var textField: JTextField? = null

    override fun getDisplayName(): String = "AI Detector Settings"

    override fun createComponent(): JComponent? {
        panel = JPanel()
        panel!!.layout = BoxLayout(panel, BoxLayout.Y_AXIS)

        textField = JTextField()
        textField?.columns = 40
        textField?.text = PluginSettings.getInstance().ideaLogPath ?: ""

        val label = JLabel("Path to idea.log:")
        panel?.add(label)
        panel?.add(textField)

        return panel
    }

    override fun isModified(): Boolean {
        return textField?.text != (PluginSettings.getInstance().ideaLogPath ?: "")
    }

    override fun apply() {
        PluginSettings.getInstance().ideaLogPath = textField?.text
    }

    override fun reset() {
        textField?.text = PluginSettings.getInstance().ideaLogPath ?: ""
    }
}