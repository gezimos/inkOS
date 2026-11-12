package com.github.gezimos.inkos.helper.input

import android.view.KeyEvent
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.data.Constants.Action
import com.github.gezimos.inkos.data.Prefs

object KeyMapperHelper {
    sealed class HomeKeyAction {
        object None : HomeKeyAction()
        data class RunSlot(val slot: String) : HomeKeyAction()
    }

    fun slotForKeyCode(keyCode: Int): String? = when (keyCode) {
        in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 -> (keyCode - KeyEvent.KEYCODE_0).toString()
        KeyEvent.KEYCODE_STAR, KeyEvent.KEYCODE_NUMPAD_MULTIPLY -> Constants.KeySlot.STAR
        KeyEvent.KEYCODE_POUND -> Constants.KeySlot.POUND
        KeyEvent.KEYCODE_DPAD_LEFT -> Constants.KeySlot.DPAD_LEFT
        KeyEvent.KEYCODE_DPAD_RIGHT -> Constants.KeySlot.DPAD_RIGHT
        KeyEvent.KEYCODE_VOLUME_UP -> Constants.KeySlot.VOLUME_UP
        KeyEvent.KEYCODE_VOLUME_DOWN -> Constants.KeySlot.VOLUME_DOWN
        // Up and down are navigation only and deliberately have no slot.
        else -> null
    }

    fun isNumberKey(keyCode: Int): Boolean =
        keyCode in KeyEvent.KEYCODE_0..KeyEvent.KEYCODE_9 ||
                keyCode == KeyEvent.KEYCODE_STAR ||
                keyCode == KeyEvent.KEYCODE_POUND ||
                keyCode == KeyEvent.KEYCODE_NUMPAD_MULTIPLY

    fun isVolumeKey(keyCode: Int): Boolean =
        keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN

    // -1 for previous page, 1 for next, null when the volume key is bound to anything else. Screens
    // other than home only honour the page actions; the rest are home slots.
    fun volumePageDelta(prefs: Prefs, keyCode: Int): Int? {
        if (!isVolumeKey(keyCode)) return null
        val slot = slotForKeyCode(keyCode) ?: return null
        return when (prefs.getKeyAction(slot)) {
            Action.PreviousPage -> -1
            Action.NextPage -> 1
            else -> null
        }
    }

    fun mapHomeKey(prefs: Prefs, keyCode: Int, event: KeyEvent): HomeKeyAction {
        if (event.action != KeyEvent.ACTION_DOWN) return HomeKeyAction.None

        val slot = slotForKeyCode(keyCode) ?: return HomeKeyAction.None

        // Number keys act on a hold, mid-press. A tap types a phone number, handled in MainActivity
        if (isNumberKey(keyCode) && !event.isLongPress && event.repeatCount == 0) {
            return HomeKeyAction.None
        }

        // Unbound keys do nothing. An unbound volume key falls through to the system volume.
        return when (prefs.getKeyAction(slot)) {
            Action.Disabled -> HomeKeyAction.None
            else -> HomeKeyAction.RunSlot(slot)
        }
    }
}
