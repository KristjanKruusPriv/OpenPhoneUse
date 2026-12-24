package com.phoneuse.service

import com.phoneuse.screen.Bounds
import com.phoneuse.screen.UiNode
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class NodeMatchTest {
    private val button = UiNode(
        1, listOf(0, 2), "android.widget.Button", "보내기", null, null, "com.app:id/send", Bounds(800, 2000, 1000, 2100),
    )
    private val destination = UiNode(
        1, listOf(0, 1), "android.widget.EditText", "Destination", null, "Destination", "row",
        Bounds(0, 100, 600, 180), editable = true, showingHint = true,
    )

    @Test fun aReusedRowCanMatchThePathButNoLongerBeTheSelectedEditor() {
        for (id in listOf(null, "row")) {
            val field = destination.copy(viewId = id)
            assertTrue(NodeMatch.atPath(field, field.className, id, "Paris", null, field.bounds))
            assertFalse(NodeMatch.editor(field, id, "Origin", null, "Paris", false))
            assertFalse(NodeMatch.editor(field, id, "Origin", null, "Origin", true))
            assertFalse(NodeMatch.editor(field, id, "Destination", null, "Paris", false))
            assertTrue(NodeMatch.editor(field, id, "Destination", null, "Destination", true))
        }
    }

    @Test fun typingThePlaceholderIsAnEditEvenWhenTheVisibleTextIsUnchanged() {
        assertFalse(NodeMatch.editor(destination, "row", "Destination", null, "Destination", false))
        val filled = destination.copy(showingHint = false)
        assertTrue(NodeMatch.editor(filled, "row", "Destination", null, "Destination", false))
        assertFalse(NodeMatch.editor(filled, "row", "Destination", null, "Destination", true))
    }

    @Test fun aDescriptionCanBeTheOnlyLabel() {
        val field = destination.copy(text = null, hint = null, showingHint = false, contentDescription = "Destination")
        assertTrue(NodeMatch.editor(field, "row", null, "Destination", "", false))
        assertFalse(NodeMatch.editor(field, "row", null, "Origin", "", false))
    }

    @Test fun anExpandedEditorCanExposeTheSameHintAsADescription() {
        assertTrue(NodeMatch.editor(destination, "expanded", null, "Destination", "", false, expanding = true))
        assertFalse(NodeMatch.editor(destination, "expanded", null, "Origin", "", false, expanding = true))
    }

    @Test fun anExpandedEditorCanExposeTheSameDescriptionAsAHint() {
        val field = destination.copy(text = null, hint = null, showingHint = false, contentDescription = "Destination")
        assertTrue(NodeMatch.editor(field, "row", "Destination", null, "", false, expanding = true))
        assertFalse(NodeMatch.editor(field, "row", "Origin", null, "", false, expanding = true))
    }

    @Test fun verificationAllowsALostHintButNotAChangedLabel() {
        val field = destination.copy(contentDescription = "City")
        assertTrue(NodeMatch.compatibleLabel(field, null, "City"))
        assertTrue(NodeMatch.compatibleLabel(field, "Destination", null))
        assertFalse(NodeMatch.compatibleLabel(field, "Origin", "City"))
        assertFalse(NodeMatch.compatibleLabel(field, "Destination", "Country"))
    }

    @Test fun aDiscardedWriteCanLeaveAnEmptyEditorWithoutItsPlaceholder() {
        assertTrue(NodeMatch.editor(destination, "row", null, null, "", false, expanding = true))
        assertFalse(NodeMatch.editor(destination, "row", "Origin", null, "", false, expanding = true))
        assertFalse(NodeMatch.editor(destination, "row", "Destination", null, "Destination", false, expanding = true))
    }

    @Test fun aRefusedWriteCanOpenAnotherEmptyEditorButCannotOverwriteADraft() {
        assertFalse(NodeMatch.editor(destination, "expanded", "Destination", null, "", false))
        assertTrue(NodeMatch.editor(destination, "expanded", "Destination", null, "", false, expanding = true))
        assertTrue(NodeMatch.editor(destination, "expanded", null, null, "", false, expanding = true))
        assertFalse(NodeMatch.editor(destination, "expanded", "Origin", null, "", false, expanding = true))
        assertFalse(NodeMatch.editor(destination, "expanded", "Destination", null, "Paris", false, expanding = true))
    }

    @Test fun aFilledFieldCanAlsoExpandOrClearItselfWhenTapped() {
        val filled = destination.copy(text = "Paris", showingHint = false)
        fun match(viewId: String, hint: String?, text: String, showingHint: Boolean = false) =
            NodeMatch.editor(filled, viewId, hint, null, text, showingHint, expanding = true)
        assertTrue(match("expanded", "Destination", "Paris"))
        assertTrue(match("row", null, "Paris"))
        assertTrue(match("row", "Destination", ""))
        assertTrue(match("row", "Destination", "Destination", showingHint = true))
        assertFalse(match("row", "Destination", "Rome"))
        assertFalse(match("expanded", "Origin", "Paris"))
        assertFalse(match("row", "Origin", ""))
        // Without a tap the same field must still hold the same text.
        assertFalse(NodeMatch.editor(filled, "expanded", "Destination", null, "Paris", false))
        assertFalse(NodeMatch.editor(filled, "row", "Destination", null, "", false))
    }

    @Test fun pathNodeThatMovedIsStillTheSameElement() {
        // The keyboard pushed it up: same class, id and text.
        assertTrue(NodeMatch.atPath(button, "android.widget.Button", "com.app:id/send", "보내기", null, Bounds(800, 1200, 1000, 1300)))
        assertTrue(NodeMatch.atPath(button, "android.widget.Button", null, null, null, button.bounds))
    }

    @Test fun pathNodeWithOtherTextOrClassIsNot() {
        assertFalse(NodeMatch.atPath(button, "android.widget.Button", "com.app:id/send", "삭제", null, Bounds(0, 0, 10, 10)))
        assertFalse(NodeMatch.atPath(button, "android.widget.TextView", "com.app:id/send", "보내기", null, button.bounds))
        val anonymous = button.copy(text = null, viewId = null)
        assertFalse(NodeMatch.atPath(anonymous, "android.widget.Button", null, null, null, Bounds(800, 1200, 1000, 1300)))
    }

    @Test fun positionMatchNeedsTheSameClassAndSize() {
        assertTrue(NodeMatch.byPosition(button, "android.widget.Button", Bounds(802, 2001, 1002, 2101)))
        // A list row that shares the centre is a different, larger element.
        assertFalse(NodeMatch.byPosition(button, "android.widget.Button", Bounds(0, 1900, 1800, 2200)))
        assertFalse(NodeMatch.byPosition(button, "android.widget.LinearLayout", button.bounds))
    }
}
