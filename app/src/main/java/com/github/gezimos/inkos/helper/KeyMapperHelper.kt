package com.github.gezimos.inkos.helper

import android.view.KeyEvent
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Constants.Action
import com.github.gezimos.inkos.data.Prefs

object KeyMapperHelper {
    sealed class HomeKeyAction {
        object None : HomeKeyAction()
        object PageUp : HomeKeyAction()
        object PageDown : HomeKeyAction()
        object OpenQuickMenu : HomeKeyAction()
        data class RunSlot(val slot: String) : HomeKeyAction()
    }

    fun slotForKeyCode(keyCode: Int): String? = when (keyCode) {
        in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> (keyCode - KeyEvent.KEYCODE_0).toString()
        KeyEvent.KEYCODE_STAR, KeyEvent.KEYCODE_NUMPAD_MULTIPLY -> Constants.KeySlot.STAR
        KeyEvent.KEYCODE_POUND -> Constants.KeySlot.POUND
        KeyEvent.KEYCODE_DPAD_LEFT -> Constants.KeySlot.DPAD_LEFT
        KeyEvent.KEYCODE_DPAD_RIGHT -> Constants.KeySlot.DPAD_RIGHT
        KeyEvent.KEYCODE_DPAD_UP -> Constants.KeySlot.DPAD_UP
        KeyEvent.KEYCODE_DPAD_DOWN -> Constants.KeySlot.DPAD_DOWN
        else -> null
    }

    fun isNumberKey(keyCode: Int): Boolean =
        keyCode in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 ||
                keyCode == KeyEvent.KEYCODE_STAR ||
                keyCode == KeyEvent.KEYCODE_POUND ||
                keyCode == KeyEvent.KEYCODE_NUMPAD_MULTIPLY

    fun mapHomeKey(prefs: Prefs, keyCode: Int, event: KeyEvent): HomeKeyAction {
        if (event.action != KeyEvent.ACTION_DOWN) return HomeKeyAction.None

        when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP ->
                return if (prefs.useVolumeKeysForPages) HomeKeyAction.PageUp else HomeKeyAction.None
            KeyEvent.KEYCODE_VOLUME_DOWN ->
                return if (prefs.useVolumeKeysForPages) HomeKeyAction.PageDown else HomeKeyAction.None
        }

        // Holding 9 always opens the quick menu, whatever key 9 is bound to.
        if (keyCode == KeyEvent.KEYCODE_9 && event.isLongPress) return HomeKeyAction.OpenQuickMenu

        val slot = slotForKeyCode(keyCode) ?: return HomeKeyAction.None

        // Only Actions mode runs the per-key bindings. T9 Search and Phone Numbers hand the digits
        // to the forwarding block in MainActivity instead.
        if (isNumberKey(keyCode) && prefs.numberKeysMode != 0) return HomeKeyAction.None

        // Unbound, or bound to list navigation, means Compose should handle the key instead.
        return when (prefs.getKeyAction(slot)) {
            Action.Disabled, Action.NavigateUp, Action.NavigateDown -> HomeKeyAction.None
            else -> HomeKeyAction.RunSlot(slot)
        }
    }
}
