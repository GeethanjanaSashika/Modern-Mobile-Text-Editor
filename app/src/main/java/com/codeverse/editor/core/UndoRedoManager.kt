package com.codeverse.editor.core

import java.util.ArrayDeque

data class EditSnapshot(
    val text: String,
    val cursorPosition: Int = 0
)

class UndoRedoManager(private val maxStackSize: Int = 100) {

    private val undoStack = ArrayDeque<EditSnapshot>()
    private val redoStack = ArrayDeque<EditSnapshot>()

    private var isPerformingUndoRedo = false

    fun pushState(text: String, cursorPosition: Int = 0) {
        if (isPerformingUndoRedo) return

        if (undoStack.isNotEmpty() && undoStack.peek().text == text) {
            return // Skip duplicate text states
        }

        undoStack.push(EditSnapshot(text, cursorPosition))
        if (undoStack.size > maxStackSize) {
            undoStack.removeLast()
        }
        redoStack.clear()
    }

    fun canUndo(): Boolean = undoStack.size > 1

    fun canRedo(): Boolean = redoStack.isNotEmpty()

    fun undo(): EditSnapshot? {
        if (!canUndo()) return null

        isPerformingUndoRedo = true
        val currentState = undoStack.pop()
        redoStack.push(currentState)

        val previousState = undoStack.peek()
        isPerformingUndoRedo = false

        return previousState
    }

    fun redo(): EditSnapshot? {
        if (!canRedo()) return null

        isPerformingUndoRedo = true
        val stateToRedo = redoStack.pop()
        undoStack.push(stateToRedo)
        isPerformingUndoRedo = false

        return stateToRedo
    }

    fun clear(initialText: String = "", cursorPosition: Int = 0) {
        undoStack.clear()
        redoStack.clear()
        undoStack.push(EditSnapshot(initialText, cursorPosition))
    }
}
