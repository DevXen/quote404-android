package com.quotebrowser.app.tests

import com.quotebrowser.app.data.Quote
import com.quotebrowser.app.ui.cleanSpokenNick
import com.quotebrowser.app.ui.formatQuotesForExport
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** v1.90.1: plain-text export format + TTS nick cleaning. */
class ExportFormatTest {

    private fun quote(number: Int, rating: Int?, text: String, url: String) =
        Quote(number = number, rating = rating, text = text, url = url)

    @Test fun emptyExportIsHeaderOnly() {
        val out = formatQuotesForExport(emptyList(), "My Title")
        assertEquals("My Title\nExported ${LocalDate.now()} · 0 quotes\n", out)
    }

    @Test fun singleQuoteFormat() {
        val out = formatQuotesForExport(
            listOf(quote(7, 42, "body text", "https://example.com/7")),
            "Title"
        )
        val expected = "Title\n" +
            "Exported ${LocalDate.now()} · 1 quotes\n" +
            "\n" +
            "------------------------\n" +
            "#7 (rating 42)\n" +
            "body text\n" +
            "https://example.com/7\n"
        assertEquals(expected, out)
    }

    @Test fun unratedLabelInExport() {
        val out = formatQuotesForExport(
            listOf(quote(3, null, "x", "")),
            "T"
        )
        assertTrue(out.contains("#3 (rating unrated)"))
    }

    @Test fun spokenNickStripsSymbols() {
        assertEquals("nick", cleanSpokenNick("nick!@#"))
        assertEquals("nick", cleanSpokenNick("<nick>"))
    }

    @Test fun spokenNickFallback() {
        assertEquals("someone", cleanSpokenNick("!!!"))
        assertEquals("someone", cleanSpokenNick(""))
    }

    @Test fun spokenNickPlainPassthrough() {
        assertEquals("alice", cleanSpokenNick("alice"))
    }
}
