package com.github.gezimos.inkos.data

import androidx.annotation.StringRes
import com.github.gezimos.inkos.R

object DateRowMode {
    const val ITEMS = 0
    const val EVENT = 1
    const val USAGE = 2
}

enum class DateStyle(@StringRes val labelRes: Int) {
    NONE(R.string.date_row_items_none),
    ONE_LINE(R.string.date_row_one_line),
    TWO_LINES(R.string.date_row_two_lines),
    NEXT_EVENT(R.string.date_row_next_event),
    SCREEN_TIME(R.string.date_row_screen_time);

    companion object {
        fun of(showDateRow: Boolean, twoLines: Boolean, mode: Int): DateStyle = when {
            !showDateRow -> NONE
            mode == DateRowMode.EVENT -> NEXT_EVENT
            mode == DateRowMode.USAGE -> SCREEN_TIME
            twoLines -> TWO_LINES
            else -> ONE_LINE
        }
    }
}

object ClockModule {
    const val NONE = -2
    const val WIDGET = -3

    val ORDER: List<Int> = ClockStyles.CLOCK_ONLY.toList() + ClockStyles.DATE_BUILT_IN.toList() + NONE + WIDGET

    fun isValid(module: Int) = module == NONE || module == WIDGET || module in 0..10
    fun hasClock(module: Int) = module != NONE && module != WIDGET
    fun effectiveStyle(module: Int) = if (module >= 0) module else 0

    @StringRes
    fun nameRes(module: Int): Int = when (module) {
        NONE -> R.string.clock_module_no_clock
        WIDGET -> R.string.clock_module_widget
        else -> ClockStyles.nameRes(module)
    }

    fun fromLegacy(showClock: Boolean, clockStyle: Int): Int = if (showClock) clockStyle else NONE
}

object ClockStyles {
    const val LEGACY_COMBO = 11

    val CLOCK_ONLY = intArrayOf(0, 2, 6, 1, 8, 9, 7, 10)
    val DATE_BUILT_IN = intArrayOf(3, 4, 5)
    val SECONDS = listOf(0, 2, 6, 5)
    val SECOND_CLOCK = listOf(0, 2, 6)

    fun hasBuiltInDate(style: Int) = style in DATE_BUILT_IN
    fun supportsSeconds(style: Int) = style in SECONDS
    fun supportsSecondClock(style: Int) = style in SECOND_CLOCK

    @StringRes
    fun nameRes(style: Int): Int = when (style) {
        1 -> R.string.option_flip
        2 -> R.string.option_box_solid
        3 -> R.string.option_round
        4 -> R.string.option_split
        5 -> R.string.option_horizontal
        6 -> R.string.option_box_outline
        7 -> R.string.option_stacked
        8 -> R.string.option_analog
        9 -> R.string.option_digital
        10 -> R.string.option_matrix
        else -> R.string.option_default
    }

    fun clockHeightDp(style: Int, size: Float, fontScale: Float): Float {
        val text = size * fontScale
        val small = maxOf(14f, size * 0.35f) * fontScale
        return when (style) {
            1 -> size * 1.35f + 8f
            3, 8 -> size * 4f + 16f
            4 -> text * 1.1f + small * 0.9f + 28f
            5 -> maxOf(text, small * 2f + 10f) + 16f
            7 -> text * 2f + 8f
            9 -> size * 1.8f + 16f
            10 -> size * 1.1f + 12f
            else -> text + 8f
        }
    }

    fun fittingClockSize(style: Int, cap: Int, availableDp: Float, scale: Float, fontScale: Float, dateRowDp: Float): Int {
        var size = cap
        while (size > Constants.MIN_CLOCK_SIZE && clockHeightDp(style, size * scale, fontScale) + 10f + dateRowDp > availableDp) size--
        return size
    }
}
