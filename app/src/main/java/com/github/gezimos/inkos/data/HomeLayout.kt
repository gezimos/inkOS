package com.github.gezimos.inkos.data

import androidx.annotation.StringRes
import com.github.gezimos.inkos.R

object HomeLayout {
    const val TOP = 0
    const val CLASSIC = 1
    const val THUMB = 2
    const val CENTERED = 3
    const val ALL_TOP = 4
    const val ALL_BOTTOM = 5

    val ORDER = listOf(CLASSIC, TOP, THUMB, ALL_TOP, CENTERED, ALL_BOTTOM)

    fun coerce(layout: Int) = layout.coerceIn(TOP, ALL_BOTTOM)

    @StringRes
    fun nameRes(layout: Int): Int = when (layout) {
        TOP -> R.string.home_layout_top
        THUMB -> R.string.home_layout_thumb
        CENTERED -> R.string.home_layout_centered
        ALL_TOP -> R.string.home_layout_all_top
        ALL_BOTTOM -> R.string.home_layout_all_bottom
        else -> R.string.home_layout_classic
    }

    fun appsAnchorTop(layout: Int) = layout == TOP || layout == CENTERED || layout == ALL_TOP
    fun appsAnchorBottom(layout: Int) = layout == THUMB || layout == ALL_BOTTOM
    fun widgetFollowsApps(layout: Int) = layout == CENTERED || layout == ALL_TOP
    fun headerFixedTop(layout: Int) = layout != CENTERED && layout != ALL_BOTTOM
    fun appsOffsetAdjustable(layout: Int) = layout == CLASSIC
    fun fitsClockAboveApps(layout: Int) = layout == CLASSIC || layout == THUMB
    fun pageDotsBeside(layout: Int) = layout == CLASSIC || layout == CENTERED

    class Positions(val headerTop: Float, val widgetTop: Float?)

    fun positions(
        layout: Int,
        homeHeight: Float,
        topOffset: Float,
        headerHeight: Float,
        appsHeight: Float,
        appsGap: Float,
        widgetHeight: Float,
        widgetGap: Float,
        widgetBottomPadding: Float
    ): Positions {
        val headerTop = when {
            homeHeight <= 0f -> topOffset
            layout == CENTERED -> topOffset + ((homeHeight - topOffset - widgetBottomPadding - headerHeight - appsGap - appsHeight - widgetGap - widgetHeight) / 2).coerceAtLeast(0f)
            layout == ALL_BOTTOM -> maxOf(topOffset, homeHeight - widgetBottomPadding - widgetHeight - appsGap - appsHeight - appsGap - headerHeight)
            else -> topOffset
        }
        val widgetTop = if (!widgetFollowsApps(layout)) null else {
            val belowApps = headerTop + headerHeight + appsGap + appsHeight + widgetGap
            if (homeHeight <= 0f) belowApps else minOf(belowApps, (homeHeight - widgetBottomPadding - widgetHeight).coerceAtLeast(0f))
        }
        return Positions(headerTop, widgetTop)
    }
}
