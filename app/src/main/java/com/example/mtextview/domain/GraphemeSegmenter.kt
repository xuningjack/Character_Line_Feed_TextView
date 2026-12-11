package com.example.mtextview.domain

/**
 * One extended grapheme cluster, indexed in UTF-16 units of the original string.
 * A newline cluster is either `\n`, `\r`, or `\r\n`.
 */
data class Grapheme(
    val text: String,
    val start: Int,
    val endExclusive: Int,
    val newline: Boolean,
)

/**
 * Inclusive-exclusive highlight over the original string. Color is ARGB.
 * A cluster is highlighted when its range overlaps the highlight.
 */
data class HighlightRange(
    val start: Int,
    val endExclusive: Int,
    val argb: Int,
)

/**
 * Splits text into grapheme clusters with the same result on API 24 and API 37.
 *
 * [java.text.BreakIterator] follows the device ICU version, so emoji ZWJ sequences
 * and flags break differently on older system images. This walker only depends on
 * code points, which have been stable since the earliest mainstream devices.
 */
object GraphemeSegmenter {
    fun segment(text: String): List<Grapheme> {
        if (text.isEmpty()) return emptyList()
        val result = ArrayList<Grapheme>()
        var index = 0
        while (index < text.length) {
            val end = endOfCluster(text, index)
            val cluster = text.substring(index, end)
            result += Grapheme(
                text = cluster,
                start = index,
                endExclusive = end,
                newline = cluster == "\n" || cluster == "\r" || cluster == "\r\n",
            )
            index = end
        }
        return result
    }

    fun highlightFor(grapheme: Grapheme, ranges: List<HighlightRange>): Int? {
        for (range in ranges) {
            val overlaps = grapheme.start < range.endExclusive && grapheme.endExclusive > range.start
            if (overlaps) return range.argb
        }
        return null
    }

    private fun endOfCluster(text: String, start: Int): Int {
        if (text.startsWith("\r\n", start)) return start + 2
        if (text[start] == '\n' || text[start] == '\r') return start + 1

        var index = start
        val first = text.codePointAt(index)
        index += Character.charCount(first)
        if (isRegionalIndicator(first) && index < text.length && isRegionalIndicator(text.codePointAt(index))) {
            return index + Character.charCount(text.codePointAt(index))
        }

        while (index < text.length) {
            val codePoint = text.codePointAt(index)
            val size = Character.charCount(codePoint)
            if (isExtender(codePoint)) {
                index += size
                continue
            }
            if (codePoint == ZERO_WIDTH_JOINER && index + size < text.length) {
                index += size
                val joined = text.codePointAt(index)
                index += Character.charCount(joined)
                continue
            }
            break
        }
        return index
    }

    private fun isExtender(codePoint: Int): Boolean {
        if (codePoint in VARIATION_SELECTOR_START..VARIATION_SELECTOR_END) return true
        if (codePoint in VARIATION_SELECTOR_SUPPLEMENT_START..VARIATION_SELECTOR_SUPPLEMENT_END) return true
        if (codePoint in EMOJI_MODIFIER_START..EMOJI_MODIFIER_END) return true
        if (codePoint in TAG_START..TAG_END) return true
        if (codePoint == KEYCAP) return true
        return when (Character.getType(codePoint)) {
            Character.NON_SPACING_MARK.toInt(),
            Character.ENCLOSING_MARK.toInt(),
            Character.COMBINING_SPACING_MARK.toInt(),
            -> true
            else -> false
        }
    }

    private fun isRegionalIndicator(codePoint: Int): Boolean {
        return codePoint in REGIONAL_INDICATOR_START..REGIONAL_INDICATOR_END
    }

    private const val ZERO_WIDTH_JOINER = 0x200D
    private const val KEYCAP = 0x20E3
    private const val VARIATION_SELECTOR_START = 0xFE00
    private const val VARIATION_SELECTOR_END = 0xFE0F
    private const val VARIATION_SELECTOR_SUPPLEMENT_START = 0xE0100
    private const val VARIATION_SELECTOR_SUPPLEMENT_END = 0xE01EF
    private const val EMOJI_MODIFIER_START = 0x1F3FB
    private const val EMOJI_MODIFIER_END = 0x1F3FF
    private const val TAG_START = 0xE0020
    private const val TAG_END = 0xE007F
    private const val REGIONAL_INDICATOR_START = 0x1F1E6
    private const val REGIONAL_INDICATOR_END = 0x1F1FF
}
