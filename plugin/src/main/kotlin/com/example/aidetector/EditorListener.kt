package com.example.aidetector

import com.example.aidetector.aistats.AiCodeMarker
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.diagnostic.Logger
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.actionSystem.EditorActionManager
import com.intellij.openapi.editor.event.DocumentEvent
import com.intellij.openapi.editor.event.DocumentListener
import com.intellij.openapi.editor.event.EditorFactoryEvent
import com.intellij.openapi.editor.event.EditorFactoryListener
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.util.Disposer
import com.intellij.ui.components.JBLabel
import java.awt.FlowLayout
import java.util.concurrent.Executors
import javax.swing.JButton
import javax.swing.JPanel

class EditorListener : EditorFactoryListener {

    private val exec = Executors.newSingleThreadExecutor()
    private val engine = LocalOrRemoteEngine()
    private val typedChars = mutableMapOf<String, Int>()
    private val pastedChars = mutableMapOf<String, Int>()
    private val aiChars = mutableMapOf<String, Int>()
    private val disposable = Disposer.newDisposable()
    private val actionManager = EditorActionManager.getInstance()
    private val LOG = Logger.getInstance(EditorListener::class.java)


    override fun editorCreated(event: EditorFactoryEvent) {
        val editor = event.editor
        val project = editor.project ?: return


        setupTypingInterceptor(project, disposable)

        val listener = object : DocumentListener {
            override fun documentChanged(e: DocumentEvent) {
                // Heuristic: large insertion (paste)
                if (!isRealCodeFile(editor)) {
                    LOG.info("Not a Code file")
                    return
                }

                val text = e.newFragment.toString()

                // If user pressed Enter: don't show popup, don't count as paste
                if (text == "\n" || text == "\r") return

                // Ignore blank, newline, or just indentation
                if (text.isBlank()) return

                // Ignore auto-indentation inserted by IDE
                if (text.all { it.isWhitespace() }) return


                if (e.newLength > 150) {
                    val text = e.newFragment.toString()
                    analyzeSnippet(text, editor, project)
                }

                if (e.newFragment.length > 1 && e.oldLength == 0) {
                    // Heuristic: If multiple characters added at once, assume paste
                    val insertedText = e.newFragment.toString()
                    showPopup(editor, insertedText.chars().toArray().size, project)
                }

                codeStatsListen(e)
            }
        }
        editor.document.addDocumentListener(listener, disposable)
        editor.putUserData(EditorDisposables.KEY, disposable)


    }


    private fun showPopup(editor: Editor, pastedLines: Int, project: Project) {
        if (!isRealCodeFile(editor)) {
            LOG.info("Not a Code file")
            return
        }

        val panel = JPanel(FlowLayout())
        val label = JBLabel("Code pasted. Mark source:")

        val popup = JBPopupFactory.getInstance()
            .createComponentPopupBuilder(panel, label)
            .setFocusable(true)
            .setRequestFocus(true)
            .setResizable(true)
            .setMovable(true)
            .createPopup()

        val aiButton = JButton("AI Generated?")
        val copyButton = JButton("Copy Pasted?")

        val statsService = project.getService(CodeStatsService::class.java)

        aiButton.addActionListener {
            statsService.recordAiGenerated(pastedLines)
            println("Marked as AI Generated")
            LOG.info("Marked as AI Generated")
            popup.cancel() // hide popup after click
        }

        copyButton.addActionListener {
            statsService.recordCopyPasted(pastedLines)
            println("Marked as Copy Pasted")
            LOG.info("Marked as Copy Pasted")
            popup.cancel()
        }

        panel.add(label)
        panel.add(aiButton)
        panel.add(copyButton)

        popup.showInBestPositionFor(editor)
    }

    fun analyzeSnippet(snippet: String, editor: Editor, project: Project) {
        exec.submit {
            val result = engine.classify(snippet, project)
            ApplicationManager.getApplication().invokeLater {
                AnnotationRenderer.render(editor, result)
            }
        }
    }

    fun codeStatsListen(event: DocumentEvent) {
        val fileName = event.document.toString() // Replace with VirtualFile path for real usage
        val newLength = event.newFragment.length

        when {
            newLength > 5 -> {
                pastedChars[fileName] = (pastedChars[fileName] ?: 0) + newLength
            }

            AiCodeMarker.isAiInsertion(event) -> {
                aiChars[fileName] = (aiChars[fileName] ?: 0) + newLength
            }

            else -> {
                typedChars[fileName] = (typedChars[fileName] ?: 0) + newLength
            }
        }

        val total = (typedChars[fileName] ?: 0) + (pastedChars[fileName] ?: 0) + (aiChars[fileName] ?: 0)
        println("File: $fileName, Typed: ${typedChars[fileName] ?: 0}, Pasted: ${pastedChars[fileName] ?: 0}, AI: ${aiChars[fileName] ?: 0}, Total: $total")

    }


    private fun setupTypingInterceptor(project: Project, parentDisposable: com.intellij.openapi.Disposable) {
        val typedAction = actionManager.typedAction
        val originalHandler = typedAction.handler

        typedAction.setupHandler(object : com.intellij.openapi.editor.actionSystem.TypedActionHandler {
            override fun execute(
                editor: Editor,
                charTyped: Char,
                dataContext: com.intellij.openapi.actionSystem.DataContext
            ) {

                val statsService = project.getService(CodeStatsService::class.java)

                // Only count meaningful manual typing
                if (!charTyped.isISOControl()) {
                    statsService.recordManualTyped(1)
                }

                originalHandler.execute(editor, charTyped, dataContext)
            }
        })

//        // Auto-reset handler when disposable is destroyed
//        Disposer.register(parentDisposable) {
//            typedAction.setupHandler(originalHandler)
//        }
    }


    override fun editorReleased(event: EditorFactoryEvent) {
        //val disposable = event.editor.getUserData(EditorDisposables.KEY)
        if (disposable != null && !Disposer.isDisposed(disposable)) {
            //Disposer.dispose(disposable)
        }
    }


    private fun isRealCodeFile(editor: Editor): Boolean {
        val file = com.intellij.openapi.fileEditor.FileDocumentManager.getInstance()
            .getFile(editor.document) ?: return false

        val fileType = file.fileType

        // Exclude logcat, console, plaintext console windows
        val blocked = setOf(
            "Log", "Console", "PLAIN_TEXT", "TEXT", "Diff"
        )
        if (blocked.contains(fileType.name)) return false

        // Exclude scratch files
        if (file.path.contains("scratches", ignoreCase = true)) return false

        // Exclude build outputs or external tools
        if (file.path.contains("/build/", ignoreCase = true)) return false

        // Exclude binary or read-only file types
        if (fileType.isBinary) return false
        if (fileType.isReadOnly) return false

        return true
    }


    fun extractSelectedContent(log: String): String? {
        val regex = Regex("""selected_content:\s*"([^"]*)"""", RegexOption.DOT_MATCHES_ALL)
        return regex.find(log)?.groups?.get(1)?.value
    }
}

object EditorDisposables {
    val KEY = com.intellij.openapi.util.Key.create<com.intellij.openapi.Disposable>("editor_disposable_key")
}

