package com.example.aidetector

import com.intellij.openapi.project.Project

data class DetectionResult(val score: Double, val reason: String)

class LocalOrRemoteEngine {
    private val settings = ModeSettings

    fun classify(text: String, project: Project): DetectionResult {
        val heur = heuristicsScore(text)

        return if (settings.modeValue == "local") {
            val mlScore = localModelScore(text)
            val final = (heur * 0.4) + (mlScore * 0.6)
            DetectionResult(final, "heuristics + local model")
        } else {
            if (!settings.remoteAllowed(project)) {
                return DetectionResult(heur, "heuristics (remote disabled)")
            }
            val remote = remoteCall(text)
            remote ?: DetectionResult(heur, "heuristics fallback")
        }
    }

    private fun heuristicsScore(t: String): Double {
        var s = 0.0
        val lines = t.lines().size
        if (lines > 50) s += 0.2
        if (t.contains("// TODO") || t.contains("// Generated") || t.contains("@Generated")) s += 0.2
        if (t.contains("Example:") || t.contains("Here's an example")) s += 0.1
        return s.coerceIn(0.0, 1.0)
    }

    private fun localModelScore(t: String): Double {
        val words = t.split("""\s+""".toRegex()).filter { it.isNotBlank() }
        val unique = words.toSet().size
        val ratio = if (words.isEmpty()) 0.0 else unique.toDouble() / words.size
        val score = (1.0 - ratio).coerceIn(0.0, 1.0) * 0.5
        return score
    }

    private fun remoteCall(t: String): DetectionResult? {
        // Placeholder for remote HTTP call
        return null
    }
}
