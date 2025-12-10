package com.example.aidetector

import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.Service
import com.intellij.openapi.components.Service.Level
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@State(
    name = "CodeStats",
    storages = [Storage("codeStats.xml")]
)
@Service(Level.PROJECT)

class CodeStatsService : PersistentStateComponent<CodeStatsService.State> {

    data class State(
        var aiGenerated: Int = 0,
        var copyPasted: Int = 0,
        var manualTyped: Int = 0
    )

    private var state = State()

    override fun getState(): State = state

    override fun loadState(state: State) {
        this.state = state
    }

    fun recordAiGenerated(chars: Int) {
        state.aiGenerated += chars
    }

    fun recordCopyPasted(chars: Int) {
        state.copyPasted += chars
    }

    fun recordManualTyped(chars: Int) {
        state.manualTyped += chars
    }

    fun getStats(): String {
        val total = state.aiGenerated + state.copyPasted + state.manualTyped
        if (total == 0) return ""
        return "AI Generated : ${getAIPercentage()}\nCopy Pasted : ${getCopyPercentage()}\nManual Typed : ${getManualPercentage()}"
    }

    private fun total(): Int {
        return state.aiGenerated + state.copyPasted + state.manualTyped
    }

    fun getAIPercentage(): Int {
        val totalChars = total()
        if (totalChars == 0) return 0
        return (state.aiGenerated * 100) / totalChars
    }

    fun getCopyPercentage(): Int {
        val totalChars = total()
        if (totalChars == 0) return 0
        return (state.copyPasted * 100) / totalChars
    }

    fun getManualPercentage(): Int {
        val totalChars = total()
        if (totalChars == 0) return 0
        return (state.manualTyped * 100) / totalChars
    }
}

