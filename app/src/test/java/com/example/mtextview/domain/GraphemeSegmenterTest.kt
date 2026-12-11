package com.example.mtextview.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GraphemeSegmenterTest {
    @Test
    fun latinAndCjkStayOneCodePointEach() {
        val text = "A你"
        val clusters = GraphemeSegmenter.segment(text)
        assertEquals(listOf("A", "你"), clusters.map { it.text })
        assertEquals(0, clusters[0].start)
        assertEquals(1, clusters[1].start)
    }

    @Test
    fun supplementaryEmojiIsOneCluster() {
        val text = "a👋b"
        val clusters = GraphemeSegmenter.segment(text)
        assertEquals(listOf("a", "👋", "b"), clusters.map { it.text })
    }

    @Test
    fun zwjFamilyStaysTogether() {
        val family = "👨‍👩‍👧‍👦"
        val clusters = GraphemeSegmenter.segment("前${family}后")
        assertEquals(listOf("前", family, "后"), clusters.map { it.text })
    }

    @Test
    fun flagAndSkinToneStayTogether() {
        val clusters = GraphemeSegmenter.segment("🇨🇳👍🏻")
        assertEquals(listOf("🇨🇳", "👍🏻"), clusters.map { it.text })
    }

    @Test
    fun combiningMarkStaysWithBase() {
        val clusters = GraphemeSegmenter.segment("e\u0301")
        assertEquals(1, clusters.size)
        assertEquals("e\u0301", clusters[0].text)
    }

    @Test
    fun crlfIsASingleNewline() {
        val clusters = GraphemeSegmenter.segment("a\r\nb")
        assertEquals(3, clusters.size)
        assertTrue(clusters[1].newline)
        assertEquals(1, clusters[1].start)
        assertEquals(3, clusters[1].endExclusive)
        assertEquals("b", clusters[2].text)
    }

    @Test
    fun highlightUsesOverlapOnUtf16Indices() {
        val clusters = GraphemeSegmenter.segment("abcd")
        val range = HighlightRange(start = 1, endExclusive = 3, argb = 0xFFFF0000.toInt())
        assertNull(GraphemeSegmenter.highlightFor(clusters[0], listOf(range)))
        assertEquals(0xFFFF0000.toInt(), GraphemeSegmenter.highlightFor(clusters[1], listOf(range)))
        assertEquals(0xFFFF0000.toInt(), GraphemeSegmenter.highlightFor(clusters[2], listOf(range)))
        assertNull(GraphemeSegmenter.highlightFor(clusters[3], listOf(range)))
    }
}
