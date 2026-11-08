package com.github.gezimos.inkos

import com.github.gezimos.inkos.ui.compose.dualColumnSplit
import com.github.gezimos.inkos.ui.compose.dualColumnWidths
import org.junit.Assert.assertEquals
import org.junit.Test

class DualColumnsTest {

    @Test
    fun evenPageSplitsInHalfForEveryAlignment() {
        assertEquals(3, dualColumnSplit(6, rightAligned = false))
        assertEquals(3, dualColumnSplit(6, rightAligned = true))
        assertEquals(2, dualColumnSplit(4, rightAligned = false))
        assertEquals(2, dualColumnSplit(4, rightAligned = true))
    }

    @Test
    fun oddPageLeavesTheGapOnTheOuterSide() {
        assertEquals(3, dualColumnSplit(5, rightAligned = false))
        assertEquals(2, 5 - dualColumnSplit(5, rightAligned = false))
        assertEquals(2, dualColumnSplit(5, rightAligned = true))
        assertEquals(3, 5 - dualColumnSplit(5, rightAligned = true))
    }

    @Test
    fun sixThenFivePagesKeepTheFullColumnOnTheAlignedSide() {
        val pages = listOf(6, 5)
        val leftAligned = pages.map { it to dualColumnSplit(it, rightAligned = false) }
        assertEquals(listOf(6 to 3, 5 to 3), leftAligned)
        val rightAligned = pages.map { n -> dualColumnSplit(n, rightAligned = true).let { n - it } }
        assertEquals(listOf(3, 3), rightAligned)
    }

    @Test
    fun pageWithFewerAppsUsesTheSameColumnWidths() {
        val widestLeftAcrossPages = maxOf(180, 120)
        val widestRightAcrossPages = maxOf(220, 90)
        val page1 = dualColumnWidths(widestLeftAcrossPages, widestRightAcrossPages, 1000)
        val page2 = dualColumnWidths(widestLeftAcrossPages, widestRightAcrossPages, 1000)
        assertEquals(page1, page2)
        assertEquals(180 to 220, page1)
    }

    @Test
    fun singleAppPageNeverSplits() {
        assertEquals(1, dualColumnSplit(1, rightAligned = false))
        assertEquals(0, dualColumnSplit(1, rightAligned = true))
    }

    @Test
    fun widthsFitWhenBothColumnsFit() {
        assertEquals(300 to 200, dualColumnWidths(300, 200, 1000))
    }

    @Test
    fun longColumnTakesTheRestWhenTheOtherIsShort() {
        assertEquals(800 to 200, dualColumnWidths(900, 200, 1000))
        assertEquals(200 to 800, dualColumnWidths(200, 900, 1000))
    }

    @Test
    fun bothLongColumnsShareTheWidthEqually() {
        assertEquals(500 to 500, dualColumnWidths(900, 900, 1000))
        assertEquals(500 to 501, dualColumnWidths(900, 900, 1001))
    }
}
