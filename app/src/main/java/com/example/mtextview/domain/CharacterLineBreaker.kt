package com.example.mtextview.domain

/**
 * A measured unit that must stay on one line: one grapheme, or a newline.
 * Width is in pixels already measured by the caller.
 */
data class MeasuredAtom(
    val text: String,
    val widthPx: Int,
    val newline: Boolean,
    val highlightArgb: Int?,
)

/**
 * A laid-out line. [fromInclusive] and [toExclusive] index into the atom list
 * and never include the newline atom that closed the paragraph.
 */
data class LineSlice(
    val fromInclusive: Int,
    val toExclusive: Int,
    val contentWidthPx: Int,
    val endsParagraph: Boolean,
)

/**
 * Greedy character line breaking. A cluster moves to the next line only when
 * it does not fit in the remaining width. Latin words are not kept intact,
 * which is the behavior the original `MTextView` implemented by measuring
 * one code point at a time.
 */
object CharacterLineBreaker {
    fun breakLines(atoms: List<MeasuredAtom>, maxWidthPx: Int): List<LineSlice> {
        if (atoms.isEmpty()) return emptyList()
        val limit = maxWidthPx.coerceAtLeast(0)
        val lines = ArrayList<LineSlice>()
        var lineStart = 0
        var lineWidth = 0
        var index = 0
        while (index < atoms.size) {
            val atom = atoms[index]
            if (atom.newline) {
                lines += LineSlice(
                    fromInclusive = lineStart,
                    toExclusive = index,
                    contentWidthPx = lineWidth,
                    endsParagraph = true,
                )
                index++
                lineStart = index
                lineWidth = 0
                continue
            }
            val atomWidth = atom.widthPx.coerceAtLeast(0)
            val lineEmpty = lineStart == index
            if (!lineEmpty && lineWidth + atomWidth > limit) {
                lines += LineSlice(
                    fromInclusive = lineStart,
                    toExclusive = index,
                    contentWidthPx = lineWidth,
                    endsParagraph = false,
                )
                lineStart = index
                lineWidth = 0
                continue
            }
            lineWidth += atomWidth
            index++
        }
        if (lineStart < atoms.size) {
            lines += LineSlice(
                fromInclusive = lineStart,
                toExclusive = atoms.size,
                contentWidthPx = lineWidth,
                endsParagraph = false,
            )
        }
        return lines
    }
}
