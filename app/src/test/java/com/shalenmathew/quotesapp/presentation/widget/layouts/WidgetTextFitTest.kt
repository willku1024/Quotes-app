package com.shalenmathew.quotesapp.presentation.widget.layouts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WidgetTextFitTest {

    @Test
    fun `short english quote keeps max font size and does not scroll`() {
        val result = estimateFallbackFit(
            text = "Stay hungry, stay foolish.",
            maxFontSizeSp = 15f,
            minFontSizeSp = 12.5f
        )

        assertEquals(15f, result.fontSizeSp, 0.01f)
        assertFalse(result.useScrollable)
    }

    @Test
    fun `medium quote scales down font size without scrolling`() {
        val result = estimateFallbackFit(
            text = "Keep going, everything will be okay in the end.\n继续前进，一切都会好起来。",
            maxFontSizeSp = 15f,
            minFontSizeSp = 12.5f
        )

        assertTrue(result.fontSizeSp < 15f)
        assertTrue(result.fontSizeSp >= 12.5f)
        assertFalse(result.useScrollable)
    }

    @Test
    fun `long bilingual quote triggers scrollable fallback at min font size`() {
        val longQuote = "After you get your luggage, you should go downstairs to the domestic transfer. " +
            "If still confused, there is an information center on the first floor.\n" +
            "拿到行李之后，您应该下楼去国内转机处。如果还不清楚，一楼有问询处。"

        val result = estimateFallbackFit(
            text = longQuote,
            maxFontSizeSp = 15f,
            minFontSizeSp = 12.5f
        )

        assertEquals(12.5f, result.fontSizeSp, 0.01f)
        assertTrue(result.useScrollable)
    }

    @Test
    fun `multiline quote accounts for newline penalty`() {
        val multiline = "Line 1\nLine 2\nLine 3\nLine 4\nLine 5\nLine 6\nLine 7"
        val result = estimateFallbackFit(
            text = multiline,
            maxFontSizeSp = 16f,
            minFontSizeSp = 13f
        )

        assertTrue(result.useScrollable)
        assertEquals(13f, result.fontSizeSp, 0.01f)
    }
}
