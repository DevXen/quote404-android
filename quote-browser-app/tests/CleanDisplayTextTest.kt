package com.quotebrowser.app.tests

import com.quotebrowser.app.data.DisplayPrefs
import com.quotebrowser.app.ui.QuoteCleanOptions
import com.quotebrowser.app.ui.cleanDisplayText
import com.quotebrowser.app.ui.normalizeLineEndings
import com.quotebrowser.app.ui.paragraphizeBody
import com.quotebrowser.app.ui.stripTimestamps
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * v1.90.1: the display choke point itself (ui/QuoteClean.kt). Runs with
 * DisplayPrefs uninitialized, i.e. the default "Small" break setting
 * (one blank line between turns) — the same default a fresh install has.
 */
class CleanDisplayTextTest {

    private fun clean(
        text: String,
        irc: Boolean = false,
        dialogue: Boolean = false,
        opts: QuoteCleanOptions = QuoteCleanOptions()
    ) = cleanDisplayText(text, irc, dialogue, opts)

    @Test fun crlfNormalizedAndParagraphized() {
        assertEquals("a\n\nb", clean("a\r\nb"))
    }

    @Test fun loneCrNormalized() {
        assertEquals("a\n\nb", clean("a\rb"))
    }

    @Test fun replacementCharsStripped() {
        assertEquals("ab", clean("a\uFFFDb"))
    }

    @Test fun timestampsStrippedByDefault() {
        assertEquals("<nick> hi", clean("[12:34] <nick> hi"))
    }

    @Test fun timestampsKeptWhenOptionOn() {
        val opts = QuoteCleanOptions(showTimestamps = true)
        assertEquals("[12:34] <nick> hi", clean("[12:34] <nick> hi", opts = opts))
    }

    @Test fun stripTimestampsDirect() {
        assertEquals("hello", stripTimestamps("[9:05 PM] hello"))
        // Bracketed non-times are never touched.
        assertEquals("[SJR] a tag", stripTimestamps("[SJR] a tag"))
    }

    @Test fun ircBreaksOnlyWhenEnabled() {
        assertEquals("turn one \\ turn two", clean("turn one \\ turn two"))
        assertEquals(
            "turn one\n\nturn two",
            clean("turn one \\ turn two", irc = true)
        )
    }

    @Test fun slashBreaksFollowNormalizeOption() {
        assertEquals("he said\n\n<nick> hi", clean("he said / <nick> hi"))
        val opts = QuoteCleanOptions(normalizeBreaks = false)
        assertEquals("he said / <nick> hi", clean("he said / <nick> hi", opts = opts))
    }

    @Test fun blankRunsCollapseToSetting() {
        assertEquals("a\n\nb", clean("a\n\n\n\nb"))
    }

    @Test fun leadingAndTrailingBlanksDropped() {
        assertEquals("a", clean("\n\na\n\n"))
    }

    @Test fun singleLineUnchanged() {
        assertEquals("just one line", clean("just one line"))
    }

    @Test fun normalizeLineEndingsDirect() {
        assertEquals("a\nb\nc", normalizeLineEndings("a\r\nb\rc"))
        assertEquals("plain", normalizeLineEndings("plain"))
    }

    @Test fun paragraphizeDirect() {
        // Default (Small) = one blank line between non-blank lines.
        assertEquals("x\n\ny", paragraphizeBody("x\ny"))
        assertEquals("", paragraphizeBody("\n\n"))
    }

    @Test fun blanksForMapping() {
        assertEquals(0, DisplayPrefs.blanksFor(DisplayPrefs.BREAK_OFF))
        assertEquals(1, DisplayPrefs.blanksFor(DisplayPrefs.BREAK_SMALL))
        assertEquals(2, DisplayPrefs.blanksFor(DisplayPrefs.BREAK_MEDIUM))
        assertEquals(3, DisplayPrefs.blanksFor(DisplayPrefs.BREAK_LARGE))
        assertEquals(0, DisplayPrefs.blanksFor("bogus"))
    }
}
