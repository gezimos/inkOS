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
        data class RunSlot(val slot: String) : HomeKeyAction()
    }

    fun slotForKeyCode(keyCode: Int): String? = when (keyCode) {
        in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> (keyCode - KeyEvent.KEYCODE_0).toString()
        KeyEvent.KEYCODE_STAR, KeyEvent.KEYCODE_NUMPAD_MULTIPLY -> Constants.KeySlot.STAR
        KeyEvent.KEYCODE_POUND -> Constants.KeySlot.POUND
        KeyEvent.KEYCODE_DPAD_LEFT -> Constants.KeySlot.DPAD_LEFT
        KeyEvent.KEYCODE_DPAD_RIGHT -> Constants.KeySlot.DPAD_RIGHT
        // Up and down are navigation only and deliberately have no slot.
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

        val slot = slotForKeyCode(keyCode) ?: return HomeKeyAction.None

        // Number keys act on a hold, mid-press. A tap types a phone number, handled in MainActivity
        if (isNumberKey(keyCode) && !event.isLongPress && event.repeatCount == 0) {
            return HomeKeyAction.None
        }

        // Unbound keys do nothing. Assign Search to a key to open the drawer search from it.
        return when (prefs.getKeyAction(slot)) {
            Action.Disabled -> HomeKeyAction.None
            else -> HomeKeyAction.RunSlot(slot)
        }
    }
}
