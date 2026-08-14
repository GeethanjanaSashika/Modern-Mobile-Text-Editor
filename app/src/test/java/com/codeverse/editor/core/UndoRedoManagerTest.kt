package com.codeverse.editor.core

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class UndoRedoManagerTest {

    private lateinit var manager: UndoRedoManager

    @Before
    fun setUp() {
        manager = UndoRedoManager(maxStackSize = 5)
    }

    @Test
    fun testInitialStateCannotUndoOrRedo() {
        manager.clear("Initial Text", 0)
        assertFalse("Should not be able to undo initially", manager.canUndo())
        assertFalse("Should not be able to redo initially", manager.canRedo())
        assertNull("Undo should return null when canUndo is false", manager.undo())
        assertNull("Redo should return null when canRedo is false", manager.redo())
    }

    @Test
    fun testSingleEditAndUndo() {
        manager.clear("Hello", 0)
        manager.pushState("Hello World", 11)

        assertTrue("Should be able to undo after an edit", manager.canUndo())
        assertFalse("Should not be able to redo before undoing", manager.canRedo())

        val snapshot = manager.undo()
        assertNotNull("Undo snapshot should not be null", snapshot)
        assertEquals("Hello", snapshot!!.text)
        assertEquals(0, snapshot.cursorPosition)

        assertFalse("Should not be able to undo at root state", manager.canUndo())
        assertTrue("Should be able to redo after undoing", manager.canRedo())
    }

    @Test
    fun testUndoAndRedoCycle() {
        manager.clear("A", 0)
        manager.pushState("AB", 2)
        manager.pushState("ABC", 3)

        // Undo 1: ABC -> AB
        val undo1 = manager.undo()
        assertEquals("AB", undo1?.text)
        assertEquals(2, undo1?.cursorPosition)

        // Undo 2: AB -> A
        val undo2 = manager.undo()
        assertEquals("A", undo2?.text)
        assertEquals(0, undo2?.cursorPosition)

        assertFalse(manager.canUndo())
        assertTrue(manager.canRedo())

        // Redo 1: A -> AB
        val redo1 = manager.redo()
        assertEquals("AB", redo1?.text)
        assertEquals(2, redo1?.cursorPosition)

        // Redo 2: AB -> ABC
        val redo2 = manager.redo()
        assertEquals("ABC", redo2?.text)
        assertEquals(3, redo2?.cursorPosition)

        assertTrue(manager.canUndo())
        assertFalse(manager.canRedo())
    }

    @Test
    fun testNewEditClearsRedoStack() {
        manager.clear("A", 0)
        manager.pushState("AB", 2)
        manager.undo() // Now at "A", redo stack has "AB"

        assertTrue(manager.canRedo())

        // Push new state
        manager.pushState("AX", 2)

        assertFalse("Redo stack should be cleared on new edit", manager.canRedo())
        assertTrue(manager.canUndo())

        val undoSnapshot = manager.undo()
        assertEquals("A", undoSnapshot?.text)
    }

    @Test
    fun testDuplicateStateSuppression() {
        manager.clear("Hello", 0)
        manager.pushState("Hello", 5) // Same text

        assertFalse("Duplicate text should not be added to undo stack", manager.canUndo())
    }

    @Test
    fun testMaxStackSizeLimit() {
        // maxStackSize is set to 5 in setUp()
        manager.clear("State 0", 0)
        manager.pushState("State 1", 1)
        manager.pushState("State 2", 2)
        manager.pushState("State 3", 3)
        manager.pushState("State 4", 4)
        manager.pushState("State 5", 5) // 6th state pushed, limit is 5

        // Stack should hold at most 5 states: [State 5, State 4, State 3, State 2, State 1]
        // State 0 should be evicted, oldest remaining is State 1
        // From State 5, 4 undo steps exist (to 4, 3, 2, 1)
        repeat(3) {
            manager.undo()
        }
        val lastUndo = manager.undo() // 4th undo
        assertEquals("State 1", lastUndo?.text)
        assertFalse("Cannot undo past the oldest state in max stack limit", manager.canUndo())
    }
}
