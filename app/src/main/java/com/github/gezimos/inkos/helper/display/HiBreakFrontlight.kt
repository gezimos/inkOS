package com.github.gezimos.inkos.helper.display

import android.net.LocalSocket
import android.net.LocalSocketAddress

// EXPERIMENTAL - unverified on hardware.
// HiBreak e-ink panels have no backlight; brightness is a two-channel frontlight (cold + warm) that
// Android's SCREEN_BRIGHTNESS cannot control. The HiBreak patching service runs a privileged daemon
// listening on the abstract LocalSocket "a9_eink_socket". This is a second client of that daemon: send
// "br_co<0-254>" (cold) / "br_wm<0-254>" (warm), newline-terminated. Returns false if the daemon is absent.
object HiBreakFrontlight {
    private const val SOCKET_NAME = "a9_eink_socket"
    private var socket: LocalSocket? = null

    @Synchronized
    private fun connect(): Boolean {
        disconnect()
        return try {
            val s = LocalSocket()
            s.connect(LocalSocketAddress(SOCKET_NAME, LocalSocketAddress.Namespace.ABSTRACT))
            socket = s
            true
        } catch (_: Exception) {
            socket = null
            false
        }
    }

    @Synchronized
    private fun disconnect() {
        try { socket?.outputStream?.close() } catch (_: Exception) {}
        try { socket?.close() } catch (_: Exception) {}
        socket = null
    }

    private fun writeCommand(command: String): Boolean {
        val out = socket?.outputStream ?: return false
        out.write((command + "\n").toByteArray())
        out.flush()
        return true
    }

    @Synchronized
    private fun send(command: String): Boolean {
        if (socket?.isConnected != true && !connect()) return false
        return try {
            writeCommand(command)
        } catch (_: Exception) {
            if (connect()) {
                try { writeCommand(command) } catch (_: Exception) { false }
            } else false
        }
    }

    // cold/warm are 0-254; both must succeed for the call to report success.
    @Synchronized
    fun setBrightness(cold: Int, warm: Int): Boolean {
        val okCold = send("br_co${cold.coerceIn(0, 254)}")
        val okWarm = send("br_wm${warm.coerceIn(0, 254)}")
        return okCold && okWarm
    }
}
