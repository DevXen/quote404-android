package com.quotebrowser.app.tests

import com.quotebrowser.app.ui.AutoTagger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.90.1: heuristic auto-tagger for My Quotes (ui/AutoTagger.kt). */
class AutoTaggerTest {

    @Test fun linuxAndProgrammingInCategoryOrder() {
        val tags = AutoTagger.autoTagCategories(
            "my linux kernel won't boot and the code has a bug"
        )
        // Category order is fixed: Programming before Linux is wrong —
        // CATEGORY_ORDER lists Programming (2nd) before Linux (3rd).
        assertEquals(listOf("Programming", "Linux", "Short quotes"), tags)
    }

    @Test fun windowsKeyword() {
        val tags = AutoTagger.autoTagCategories("windows gave me a blue screen again")
        assertTrue("Windows" in tags)
        assertTrue("Short quotes" in tags)
    }

    @Test fun shortQuoteTag() {
        assertEquals(listOf("Short quotes"), AutoTagger.autoTagCategories("hello"))
    }

    @Test fun fallbackForKeywordlessMidLength() {
        // 120..400 chars with no keyword hits falls back to "Phone & chat".
        val text = "word ".repeat(30).trim() // 149 chars, no keywords
        assertEquals(listOf("Phone & chat"), AutoTagger.autoTagCategories(text))
    }

    @Test fun longQuoteTag() {
        val text = "story ".repeat(80).trim() // 479 chars, no keywords
        val tags = AutoTagger.autoTagCategories(text)
        assertEquals(listOf("Long quotes"), tags)
    }

    @Test fun gamingKeyword() {
        val tags = AutoTagger.autoTagCategories(
            "we played video games all night, best game ever"
        )
        assertTrue("Gaming" in tags)
    }

    @Test fun caseInsensitive() {
        val tags = AutoTagger.autoTagCategories("LINUX is great")
        assertTrue("Linux" in tags)
    }
}
