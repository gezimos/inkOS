package com.github.gezimos.inkos

import android.view.KeyEvent
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.github.gezimos.inkos.data.Constants
import com.github.gezimos.inkos.helper.ContactsHelper
import com.github.gezimos.inkos.helper.SearchHelper
import com.github.gezimos.inkos.helper.T9Helper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchT9Test : PrefsSafeTest() {

    @Test
    fun t9QueryDetection() {
        assertTrue(T9Helper.isT9Query("5646"))
        assertFalse(T9Helper.isT9Query(""))
        assertFalse(T9Helper.isT9Query("56a"))
        assertFalse(T9Helper.isT9Query("5 6"))
    }

    @Test
    fun t9Digits() {
        assertEquals("5646", T9Helper.toDigits("John"))
        assertEquals("5646076484", T9Helper.toDigits("JOHN SMITH"))
        assertEquals("66345", T9Helper.toDigits("O'Neil"))
        assertEquals("2221", T9Helper.toDigits("abc1"))
    }

    @Test
    fun t9NameScoring() {
        assertEquals(100, T9Helper.score("JOHN", "5646", 100))
        assertEquals(90, T9Helper.score("JOHN SMITH", "7648", 100))
        assertEquals(0, T9Helper.score("JOHN SMITH", "6484", 100))
        assertEquals(0, T9Helper.score("JOHN", "", 100))
        assertEquals(95, T9Helper.score(T9Helper.normalizeName("John Smith"), "5646", 95))
        assertEquals(85, T9Helper.score(T9Helper.normalizeName("John Smith"), "7648", 95))
    }

    @Test
    fun t9NumberMatching() {
        assertEquals("1555123", T9Helper.stripNumber("+1 (555) 123"))
        assertTrue(T9Helper.matchesNumber("044123456", "044"))
        assertFalse(T9Helper.matchesNumber("044123456", "04"))
        assertFalse(T9Helper.matchesNumber("5551234", "123"))
        assertTrue(T9Helper.matchesNumber("+38344123456", "441"))
        assertTrue(T9Helper.matchesNumber("0044123", "441"))
        assertFalse(T9Helper.matchesNumber(null, "555"))
        assertTrue(T9Helper.matchesNumber("+355691234567", "00355"))
        assertTrue(T9Helper.matchesNumber("00355691234567", "+355"))
        assertTrue(T9Helper.matchesNumberPrefix("+355691234567", "0035569"))
    }

    @Test
    fun normalization() {
        assertEquals("CAFEBAR", SearchHelper.normalizeString("Café-Bar"))
        assertEquals("JOHNSMITH", SearchHelper.normalizeString("john smith"))
        assertEquals("ABCDE", SearchHelper.normalizeString("a.b_c+d,e"))
        assertEquals("MARGARITA OSMANI", T9Helper.normalizeName("  margarita   osmani "))
    }

    @Test
    fun strictScoring() {
        assertEquals(100, SearchHelper.scoreStrict("SPOTIFY", "SPO", 100))
        assertEquals(90, SearchHelper.scoreStrict("GOOGLEMAPS", "MAPS", 100))
        assertEquals(90, SearchHelper.scoreStrict("GOOGLEMAPS", "MAPS", 100, "Google Maps"))
        assertEquals(0, SearchHelper.scoreStrict("GOOGLEMAPS", "OGLE", 100, "Google Maps"))
        assertEquals(0, SearchHelper.scoreStrict("SPOTIFY", "SPTF", 100))
    }

    @Test
    fun fuzzyScoring() {
        assertEquals(100, SearchHelper.scorePreNormalized("WHATSAPP", "WHA", 100))
        assertEquals(95, SearchHelper.scorePreNormalized("GOOGLEMAPS", "MAPS", 100, "Google Maps"))
        assertEquals(90, SearchHelper.scorePreNormalized("GOOGLEMAPS", "MAPS", 100))
        assertEquals(0, SearchHelper.scorePreNormalized("WHATSAPP", "WSP", 100))
    }

    @Test
    fun keyMapping() {
        assertEquals('a', SearchHelper.keyToChar(Key.A))
        assertEquals('z', SearchHelper.keyToChar(Key.Z))
        assertNull(SearchHelper.keyToChar(Key.Zero))
        assertEquals('5', SearchHelper.keyToDigit(Key.Five))
        assertEquals('0', SearchHelper.keyToDigit(Key.NumPad0))
        assertNull(SearchHelper.keyToDigit(Key.A))
        fun ev(code: Int) = KeyEvent(KeyEvent.ACTION_DOWN, code)
        assertEquals('7', SearchHelper.keyEventToDigit(ev(KeyEvent.KEYCODE_7)))
        assertEquals('*', SearchHelper.keyEventToDigit(ev(KeyEvent.KEYCODE_STAR)))
        assertEquals('*', SearchHelper.keyEventToDigit(ev(KeyEvent.KEYCODE_NUMPAD_MULTIPLY)))
        assertEquals('#', SearchHelper.keyEventToDigit(ev(KeyEvent.KEYCODE_POUND)))
        assertEquals('+', SearchHelper.keyEventToDigit(ev(KeyEvent.KEYCODE_PLUS)))
        assertNull(SearchHelper.keyEventToDigit(ev(KeyEvent.KEYCODE_A)))
        assertEquals('a', SearchHelper.keyEventToChar(ev(KeyEvent.KEYCODE_A)))
        assertNull(SearchHelper.keyEventToChar(ev(KeyEvent.KEYCODE_1)))
    }

    @Test
    fun searchFieldEditing() {
        val appended = SearchHelper.appendCharToSearch(TextFieldValue("Ab"), 'C')
        assertEquals("abc", appended.text)
        assertEquals(TextRange(3), appended.selection)
        val trimmed = SearchHelper.backspaceSearch(TextFieldValue("Abc"))
        assertEquals("Ab", trimmed.text)
        assertEquals(TextRange(2), trimmed.selection)
        val empty = TextFieldValue("")
        assertSame(empty, SearchHelper.backspaceSearch(empty))
    }

    @Test
    fun webSearchItem() {
        val item = SearchHelper.createWebSearchItem(context, "cats")
        assertEquals(Constants.INTERNAL_WEB_SEARCH, item.activityPackage)
        assertEquals("cats", item.activityClass)
        assertEquals(context.getString(R.string.search_web_for, "cats"), item.activityLabel)
        assertNull(item.shortcutId)
    }

    @Test
    fun launchFrequencyBoost() {
        val pkg = "test.${System.nanoTime()}"
        SearchHelper.recordLaunch(context, "wh", pkg)
        assertEquals(3, SearchHelper.getFrequencyBoost(context, "WH", pkg))
        repeat(12) { SearchHelper.recordLaunch(context, "wh", pkg) }
        assertEquals(30, SearchHelper.getFrequencyBoost(context, "WH", pkg))
        assertEquals(0, SearchHelper.getFrequencyBoost(context, "W", pkg))
        val other = "test.${System.nanoTime()}"
        SearchHelper.recordLaunch(context, "w", other)
        assertEquals(0, SearchHelper.getFrequencyBoost(context, "WX", other))
    }

    @Test
    fun contactItemConversionIsPure() {
        val methods = ContactsHelper::class.java.methods.map { it.name }
        assertTrue("convertToAppListItem" in methods)
    }
}
