package org.vera20k

import android.view.InputDevice
import android.view.MotionEvent

/** Give the pen exclusive ownership until it lifts. A resting palm must
 * never become a fresh tap when the pen leaves the screen. */
internal class PenContacts {
    var penId = -1
        private set
    private var suppressed = false
    private var touching = false

    enum class Route { TOUCH, CANCEL_TOUCH, PEN, TAKE_OVER, IGNORE }

    fun reset() {
        penId = -1
        suppressed = false
        touching = false
    }

    fun route(action: Int, id: Int, tool: Int, cancelled: Boolean): Route {
        if (action == MotionEvent.ACTION_DOWN) reset()
        val starting = action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN
        if (starting && penId < 0 && isPen(tool)) {
            penId = id
            suppressed = true
            val takeover = touching
            touching = false
            return if (takeover) Route.TAKE_OVER else Route.PEN
        }
        if (penId >= 0) return Route.PEN
        if (suppressed) return Route.IGNORE
        if (cancelled || (starting && tool != MotionEvent.TOOL_TYPE_FINGER)) {
            suppressed = true
            return if (touching) Route.CANCEL_TOUCH else Route.IGNORE
        }
        touching = action != MotionEvent.ACTION_UP && action != MotionEvent.ACTION_CANCEL
        return Route.TOUCH
    }

    fun penAction(action: Int, changedId: Int, cancelled: Boolean): Int {
        val mapped = when {
            action == MotionEvent.ACTION_CANCEL -> MotionEvent.ACTION_CANCEL
            action == MotionEvent.ACTION_MOVE -> MotionEvent.ACTION_MOVE
            changedId != penId -> return -1
            cancelled -> MotionEvent.ACTION_CANCEL
            action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN -> MotionEvent.ACTION_DOWN
            action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_POINTER_UP -> MotionEvent.ACTION_UP
            else -> return -1
        }
        if (mapped == MotionEvent.ACTION_UP || mapped == MotionEvent.ACTION_CANCEL) penId = -1
        return mapped
    }

    companion object {
        fun isPen(tool: Int) = tool == MotionEvent.TOOL_TYPE_STYLUS || tool == MotionEvent.TOOL_TYPE_ERASER

        fun mouseOrPad(source: Int, tool: Int) = tool == MotionEvent.TOOL_TYPE_MOUSE ||
            source and InputDevice.SOURCE_MOUSE == InputDevice.SOURCE_MOUSE ||
            source and InputDevice.SOURCE_TOUCHPAD == InputDevice.SOURCE_TOUCHPAD
    }
}
