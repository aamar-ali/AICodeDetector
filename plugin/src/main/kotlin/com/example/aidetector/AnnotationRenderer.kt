package com.example.aidetector

import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.editor.markup.HighlighterLayer
import com.intellij.openapi.editor.markup.HighlighterTargetArea
import java.awt.Font

object AnnotationRenderer {
    fun render(editor: Editor, result: DetectionResult) {
        val markup = editor.markupModel
        val doc = editor.document

        if (result.score > 0.6) {
            val start = 0
            val end = doc.getLineEndOffset(minOf(9, doc.lineCount - 1))
            val attrs = TextAttributes(null, null, null, null, Font.PLAIN)
            markup.addRangeHighlighter(start, end, HighlighterLayer.WARNING, attrs, HighlighterTargetArea.EXACT_RANGE)
        }
    }

    fun render(result: DetectionResult, editor: Editor) {
        if (result.score < 0.6) return

        val doc = editor.document
        val mm = editor.markupModel

        val end = doc.getLineEndOffset(0).coerceAtMost(doc.textLength)

        mm.addRangeHighlighter(
            0,
            end,
            HighlighterLayer.WARNING,
            TextAttributes(null, null, null, null, Font.BOLD),
            HighlighterTargetArea.EXACT_RANGE
        )
    }
}
