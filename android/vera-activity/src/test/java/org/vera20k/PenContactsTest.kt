package org.vera20k

import android.view.InputDevice
import android.view.MotionEvent.*
import org.junit.Assert.*
import org.junit.Test
import org.vera20k.PenContacts.Route

class PenContactsTest {
    @Test fun penCapableScreenStillPinches() {
        val sources = InputDevice.SOURCE_TOUCHSCREEN or InputDevice.SOURCE_STYLUS
        assertFalse(PenContacts.mouseOrPad(sources, TOOL_TYPE_FINGER))
        assertTrue(PenContacts.mouseOrPad(InputDevice.SOURCE_TOUCHPAD, TOOL_TYPE_FINGER))
        assertTrue(PenContacts.mouseOrPad(InputDevice.SOURCE_MOUSE, TOOL_TYPE_MOUSE))
        val contacts = PenContacts()
        assertEquals(Route.TOUCH, contacts.route(ACTION_DOWN, 3, TOOL_TYPE_FINGER, false))
        assertEquals(Route.TOUCH, contacts.route(ACTION_POINTER_DOWN, 5, TOOL_TYPE_FINGER, false))
        assertEquals(Route.TOUCH, contacts.route(ACTION_POINTER_UP, 3, TOOL_TYPE_FINGER, false))
        assertEquals(Route.TOUCH, contacts.route(ACTION_UP, 5, TOOL_TYPE_FINGER, false))
    }

    @Test fun penTakesOverAndRestingFingerCannotClick() {
        val contacts = PenContacts()
        contacts.route(ACTION_DOWN, 4, TOOL_TYPE_FINGER, false)
        assertEquals(Route.TAKE_OVER, contacts.route(ACTION_POINTER_DOWN, 8, TOOL_TYPE_STYLUS, false))
        assertEquals(ACTION_DOWN, contacts.penAction(ACTION_POINTER_DOWN, 8, false))
        assertEquals(8, contacts.penId)
        assertEquals(ACTION_MOVE, contacts.penAction(ACTION_MOVE, 4, false))
        assertEquals(ACTION_UP, contacts.penAction(ACTION_POINTER_UP, 8, false))
        assertEquals(Route.IGNORE, contacts.route(ACTION_UP, 4, TOOL_TYPE_FINGER, false))
        assertEquals(Route.TOUCH, contacts.route(ACTION_DOWN, 4, TOOL_TYPE_FINGER, false))
    }

    @Test fun otherPointersCannotReleaseAnEraser() {
        val contacts = PenContacts()
        assertEquals(Route.PEN, contacts.route(ACTION_DOWN, 9, TOOL_TYPE_ERASER, false))
        assertEquals(-1, contacts.penAction(ACTION_POINTER_UP, 7, true))
        assertEquals(9, contacts.penId)
        assertEquals(ACTION_CANCEL, contacts.penAction(ACTION_POINTER_UP, 9, true))
        assertEquals(-1, contacts.penId)
    }

    @Test fun rejectUnidentifiedAndCancelledContacts() {
        val contacts = PenContacts()
        assertEquals(Route.IGNORE, contacts.route(ACTION_DOWN, 0, TOOL_TYPE_UNKNOWN, false))
        contacts.route(ACTION_DOWN, 1, TOOL_TYPE_FINGER, false)
        assertEquals(Route.CANCEL_TOUCH, contacts.route(ACTION_POINTER_UP, 1, TOOL_TYPE_FINGER, true))
        assertEquals(Route.IGNORE, contacts.route(ACTION_UP, 2, TOOL_TYPE_FINGER, false))
    }
}
