package com.github.gezimos.inkos.helper.device

import android.content.Context
import android.content.res.Configuration
import android.os.Build

object DeviceHelper {

    fun isMuditaKompakt(): Boolean {
        return Build.BRAND.equals("Mudita", ignoreCase = true) ||
               Build.MODEL.equals("Kompakt", ignoreCase = true) ||
               Build.DEVICE.equals("Kompakt", ignoreCase = true) ||
               Build.PRODUCT.equals("Kompakt", ignoreCase = true)
    }

    fun hasWeatherSource(context: Context): Boolean {
        if (com.github.gezimos.inkos.helper.WeatherHelper.isInstalled(context)) return true
        return try {
            com.github.gezimos.inkos.helper.AppWidgetHelper.getInstance(context).hasSmartspace()
        } catch (_: Exception) {
            false
        }
    }

    fun isHiBreak(): Boolean {
        val brand = Build.BRAND.lowercase()
        val manufacturer = Build.MANUFACTURER.lowercase()
        val model = Build.MODEL.lowercase()
        return manufacturer == "hibreak" || brand == "hibreak" || model.contains("hibreak")
    }

    fun isEinkDevice(): Boolean {
        if (isMuditaKompakt()) return true

        val brand = Build.BRAND.lowercase()
        val manufacturer = Build.MANUFACTURER.lowercase()
        val model = Build.MODEL.lowercase()

        return when {
            // Onyx Boox
            manufacturer == "onyx" || brand == "boox" -> true
            // Hisense A-series e-ink phones
            manufacturer == "hisense" && model.startsWith("a") -> true
            // Bigme
            manufacturer == "bigme" || brand == "bigme" -> true
            // Dasung
            manufacturer == "dasung" || brand == "dasung" -> true
            // HiBreak
            isHiBreak() -> true
            // Vivwoods
            manufacturer == "vivwoods" || brand == "vivwoods" -> true
            // Minimal Phone
            brand == "minimal" || model.contains("minimal phone") -> true
            // TCL NXTPAPER (e-ink-like)
            manufacturer == "tcl" && model.contains("nxtpaper") -> true
            // Xiaomi InkPalm
            manufacturer == "xiaomi" && model.contains("inkpalm") -> true
            else -> false
        }
    }

    // Preferred check: Android reports the D-pad itself. Verified on the Qin F22, which returns
    // navigation=dpad. Note its T9 keypad reports as KEYBOARD_NOKEYS, so Configuration.keyboard
    // cannot be used to detect a keypad; only the navigation field is trustworthy.
    fun isDpadDevice(context: Context): Boolean {
        val reported = try {
            context.resources.configuration.navigation == Configuration.NAVIGATION_DPAD
        } catch (_: Exception) {
            false
        }
        return reported || isDpadDevice()
    }

    // Name-based fallback for devices that misreport their navigation hardware.
    fun isDpadDevice(): Boolean {
        if (isMuditaKompakt()) return true

        val brand = Build.BRAND.lowercase()
        val manufacturer = Build.MANUFACTURER.lowercase()
        val model = Build.MODEL.lowercase()

        return when {
            // Duoqin / Qin: F21, F21 Pro, F22, F22 Pro, Qin 3 Ultra, Qin 1s+
            manufacturer == "duoqin" || brand == "duoqin" -> true
            manufacturer == "qin" || brand == "qin" || model.startsWith("qin ") ||
                model.startsWith("f21") || model.startsWith("f22") -> true
            // Cat S22 Flip
            (brand == "cat" || manufacturer == "cat") && model.contains("s22") -> true
            // Doov
            manufacturer == "doov" || brand == "doov" -> true
            // TCL Flip
            manufacturer == "tcl" && model.contains("flip") -> true
            // Dumber Mini / Dumbphone Factory
            brand == "dumber" || model.contains("dumber") -> true
            // Sonim XP3 / XP3plus / XP5s / XP5plus rugged keypad
            manufacturer == "sonim" || brand == "sonim" -> true
            // Kyocera keypad lines: DuraXV / DuraXE / Gratina / Kantan. Not a blanket Kyocera
            // match, since they also ship touchscreen handsets.
            (manufacturer == "kyocera" || brand == "kyocera") &&
                (model.contains("dura") || model.startsWith("e48") ||
                    model.contains("gratina") || model.contains("kantan")) -> true
            // AGM M-series rugged keypad
            (manufacturer == "agm" || brand == "agm") && model.startsWith("m") -> true
            // Punkt MP02
            manufacturer == "punkt" || brand == "punkt" || model.startsWith("mp02") -> true
            // Energizer Hardcase / Energy keypad models
            (manufacturer == "energizer" || brand == "energizer") &&
                (model.contains("hardcase") || model.startsWith("e24")) -> true
            // Schok Classic
            manufacturer == "schok" || brand == "schok" -> true
            // RugGear keypad models
            manufacturer == "ruggear" || brand == "ruggear" -> true
            // Sunbeam F1 Orbit / Pico
            manufacturer == "sunbeam" || brand == "sunbeam" -> true
            // Maxcom keypad models
            manufacturer == "maxcom" || brand == "maxcom" -> true
            // Ulefone Armor Mini
            (manufacturer == "ulefone" || brand == "ulefone") && model.contains("mini") -> true
            // TTfone
            manufacturer == "ttfone" || brand == "ttfone" || model.startsWith("ttfone") -> true
            // Ruio Joy
            manufacturer == "ruio" || brand == "ruio" || model.contains("ruio") -> true
            // Sharp AQUOS Keitai flip phones. Deliberately narrow: Sharp also ships AQUOS
            // touchscreen smartphones, which must not match.
            (manufacturer == "sharp" || brand == "sharp") &&
                (model.contains("keitai") || model.contains("flip")) -> true
            // Korean folder phones: Alt, Mive, Style Folder, Samsung Galaxy Folder, LG Folder.
            // "folder" is the Korean name for this whole class and does not collide with the
            // Galaxy Z Fold, which reports "fold".
            manufacturer == "alt" || brand == "alt" -> true
            manufacturer == "mive" || brand == "mive" -> true
            model.contains("folder") -> true
            (manufacturer == "lge" || manufacturer == "lg" || brand == "lge") &&
                model.contains("wine") -> true
            else -> false
        }
    }

    fun isQwertyDevice(): Boolean {
        val brand = Build.BRAND.lowercase()
        val manufacturer = Build.MANUFACTURER.lowercase()
        val model = Build.MODEL.lowercase()

        return when {
            // Unihertz Titan / Titan Pocket / Titan Slim / Titan 2
            (manufacturer == "unihertz" || brand == "unihertz") && model.contains("titan") -> true
            // Clicks Communicator
            manufacturer == "clicks" || brand == "clicks" || model.contains("clicks communicator") -> true
            // Minimal PH-1
            (brand == "minimal" || manufacturer == "minimal") && model.contains("ph-1") -> true
            model.contains("ph-1") && (brand.contains("minimal") || manufacturer.contains("minimal")) -> true
            // Zinwa Q25 / Q26 / Q27
            manufacturer == "zinwa" || brand == "zinwa" -> true
            model.startsWith("q25") || model.startsWith("q26") || model.startsWith("q27") -> true
            // BlackBerry Passport / Key series (Key2, KeyOne, Key2 LE)
            manufacturer == "blackberry" || brand == "blackberry" -> true
            model.contains("passport") -> true
            model.startsWith("key") && (brand.contains("bb") || manufacturer.contains("tcl") || manufacturer.contains("blackberry")) -> true
            // F(x)tec Pro1 / Pro1 X
            manufacturer.contains("fxtec") || brand.contains("fxtec") || model.startsWith("pro1") -> true
            // Planet Computers Cosmo Communicator / Astro Slide
            manufacturer == "planet" || brand == "planet" ||
                model.contains("cosmo communicator") || model.contains("astro slide") -> true
            else -> false
        }
    }

    fun isQwertyDevice(context: Context): Boolean {
        val reported = try {
            context.resources.configuration.keyboard == Configuration.KEYBOARD_QWERTY
        } catch (_: Exception) {
            false
        }
        return reported || isQwertyDevice()
    }
}
