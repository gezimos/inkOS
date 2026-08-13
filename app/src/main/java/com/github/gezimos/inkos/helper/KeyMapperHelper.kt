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
        // A number key's action runs on RELEASE, once the hold has been recognised. Running it
        // mid-hold means the screen it opens comes up with a key still physically down, and a soft
        // keyboard requested in that state is ignored. Releasing first makes it behave exactly
        // like a tap on the clock.
        if (event.action == KeyEvent.ACTION_UP) {
            val slot = slotForKeyCode(keyCode) ?: return HomeKeyAction.None
            return when (prefs.getKeyAction(slot)) {
                Action.Disabled -> HomeKeyAction.None
                else -> HomeKeyAction.RunSlot(slot)
            }
        }
        if (event.action != KeyEvent.ACTION_DOWN) return HomeKeyAction.None

        when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP ->
                return if (prefs.useVolumeKeysForPages) HomeKeyAction.PageUp else HomeKeyAction.None
            KeyEvent.KEYCODE_VOLUME_DOWN ->
                return if (prefs.useVolumeKeysForPages) HomeKeyAction.PageDown else HomeKeyAction.None
        }

        val slot = slotForKeyCode(keyCode) ?: return HomeKeyAction.None

        // A number key runs its action on a LONG press only. A short press types a phone number
        // and is handled on key-up in MainActivity, so a hold and a tap can be told apart.
        // Returning None here also leaves the key tracked, which is what makes the system report
        // isLongPress at all.
        // Number keys never act on press; both the hold action and the tap are resolved on release.
        if (isNumberKey(keyCode)) return HomeKeyAction.None

        // Unbound keys do nothing. Assign Search to a key to open the drawer search from it.
        return when (prefs.getKeyAction(slot)) {
            Action.Disabled -> HomeKeyAction.None
            else -> HomeKeyAction.RunSlot(slot)
        }
    }
}
