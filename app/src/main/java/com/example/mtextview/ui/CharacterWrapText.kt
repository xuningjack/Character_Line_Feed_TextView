package com.example.mtextview.ui

import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.text
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.isSpecified
import androidx.compose.ui.unit.sp
import com.example.mtextview.domain.CharacterLineBreaker
import com.example.mtextview.domain.GraphemeSegmenter
import com.example.mtextview.domain.HighlightRange
import com.example.mtextview.domain.MeasuredAtom

/**
 * Draws [text] one grapheme per line slot. System [Text] keeps a Latin word intact;
 * this wraps as soon as the next cluster does not fit, including in the middle of a word.
 * Emoji sequences stay one cluster, so they are never split across lines.
 */
@Composable
fun CharacterWrapText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = TextStyle.Default,
    lineSpacing: Dp = 5.dp,
    paragraphSpacing: Dp = 12.dp,
    highlights: List<HighlightRange> = emptyList(),
) {
    val graphemes = GraphemeSegmenter.segment(text)
    SubcomposeLayout(
        modifier.semantics { this.text = AnnotatedString(text) },
    ) { constraints ->
        val maxWidth = constraints.maxWidth
        val measurables = subcompose(Triple(text, style, highlights)) {
            graphemes.forEachIndexed { index, grapheme ->
                if (!grapheme.newline) {
                    key(index) {
                        val highlight = GraphemeSegmenter.highlightFor(grapheme, highlights)
                        val background = if (highlight != null) {
                            Modifier.background(Color(highlight))
                        } else {
                            Modifier
                        }
                        Text(
                            text = grapheme.text,
                            style = style,
                            maxLines = 1,
                            softWrap = false,
                            modifier = background.clearAndSetSemantics {},
                        )
                    }
                }
            }
        }
        var slot = 0
        val placeables = Array(graphemes.size) { index ->
            if (graphemes[index].newline) {
                null
            } else {
                measurables[slot++].measure(Constraints())
            }
        }
        val atoms = graphemes.mapIndexed { index, grapheme ->
            MeasuredAtom(
                text = grapheme.text,
                widthPx = placeables[index]?.width ?: 0,
                newline = grapheme.newline,
                highlightArgb = null,
            )
        }
        val lines = CharacterLineBreaker.breakLines(atoms, maxWidth.coerceAtLeast(0))
        val fallbackHeight = when {
            style.fontSize.isSpecified -> style.fontSize.roundToPx().coerceAtLeast(1)
            else -> 16.sp.roundToPx().coerceAtLeast(1)
        }
        val lineHeights = IntArray(lines.size) { lineIndex ->
            val line = lines[lineIndex]
            var height = fallbackHeight
            for (index in line.fromInclusive until line.toExclusive) {
                val measured = placeables[index]?.height ?: 0
                if (measured > height) height = measured
            }
            height
        }
        val lineSpacingPx = lineSpacing.roundToPx()
        val paragraphSpacingPx = paragraphSpacing.roundToPx()
        var height = 0
        var contentWidth = 0
        lines.forEachIndexed { index, line ->
            height += lineHeights[index]
            if (line.contentWidthPx > contentWidth) contentWidth = line.contentWidthPx
            if (index != lines.lastIndex) {
                height += if (line.endsParagraph) paragraphSpacingPx else lineSpacingPx
            }
        }
        val width = if (constraints.hasBoundedWidth) {
            maxWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
        } else {
            contentWidth.coerceIn(constraints.minWidth, constraints.maxWidth)
        }
        val layoutHeight = if (constraints.hasBoundedHeight) {
            height.coerceIn(constraints.minHeight, constraints.maxHeight)
        } else {
            height.coerceAtLeast(constraints.minHeight)
        }
        layout(width, layoutHeight) {
            var top = 0
            lines.forEachIndexed { lineIndex, line ->
                val lineHeight = lineHeights[lineIndex]
                var left = 0
                for (index in line.fromInclusive until line.toExclusive) {
                    val placeable = placeables[index] ?: continue
                    val dy = (lineHeight - placeable.height).coerceAtLeast(0) / 2
                    placeable.placeRelative(left, top + dy)
                    left += placeable.width
                }
                top += lineHeight
                if (lineIndex != lines.lastIndex) {
                    top += if (line.endsParagraph) paragraphSpacingPx else lineSpacingPx
                }
            }
        }
    }
}
