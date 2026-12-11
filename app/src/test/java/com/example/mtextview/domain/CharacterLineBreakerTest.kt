package com.example.mtextview.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CharacterLineBreakerTest {
    @Test
    fun emptyInputProducesNoLines() {
        assertTrue(CharacterLineBreaker.breakLines(emptyList(), 100).isEmpty())
    }

    @Test
    fun latinRunBreaksInsideTheWord() {
        val atoms = atoms("comeonbaby", width = 10)
        val lines = CharacterLineBreaker.breakLines(atoms, maxWidthPx = 40)
        assertEquals(listOf("come", "onba", "by"), lines.map { join(atoms, it) })
        assertTrue(lines.none { it.endsParagraph })
    }

    @Test
    fun wordWrapWouldHaveMovedTheWholeRun() {
        val cjk = atoms("一二三四五", width = 20)
        val latin = atoms("comeonbaby", width = 10)
        val tail = atoms("六", width = 20)
        val atoms = cjk + latin + tail
        val lines = CharacterLineBreaker.breakLines(atoms, maxWidthPx = 168)
        val first = join(atoms, lines.first())
        assertTrue(first.startsWith("一二三四五"))
        assertTrue(first.length > "一二三四五".length)
        assertTrue(first.contains("c"))
    }

    @Test
    fun newlineClosesAParagraphWithoutTakingWidth() {
        val atoms = atoms("ab\ncd", width = 10)
        val lines = CharacterLineBreaker.breakLines(atoms, maxWidthPx = 100)
        assertEquals(listOf("ab", "cd"), lines.map { join(atoms, it) })
        assertTrue(lines[0].endsParagraph)
        assertTrue(!lines[1].endsParagraph)
    }

    @Test
    fun consecutiveNewlinesProduceEmptyParagraphs() {
        val atoms = atoms("\n\n", width = 10)
        val lines = CharacterLineBreaker.breakLines(atoms, maxWidthPx = 100)
        assertEquals(2, lines.size)
        assertTrue(lines.all { it.fromInclusive == it.toExclusive && it.endsParagraph })
    }

    @Test
    fun clusterWiderThanTheLineStillOccupiesItsOwnLine() {
        val atoms = listOf(
            MeasuredAtom("宽", 200, newline = false, highlightArgb = null),
            MeasuredAtom("字", 10, newline = false, highlightArgb = null),
        )
        val lines = CharacterLineBreaker.breakLines(atoms, maxWidthPx = 50)
        assertEquals(2, lines.size)
        assertEquals(200, lines[0].contentWidthPx)
        assertEquals("字", join(atoms, lines[1]))
    }

    private fun atoms(text: String, width: Int): List<MeasuredAtom> {
        return text.map { character ->
            if (character == '\n') {
                MeasuredAtom("\n", 0, newline = true, highlightArgb = null)
            } else {
                MeasuredAtom(character.toString(), width, newline = false, highlightArgb = null)
            }
        }
    }

    private fun join(atoms: List<MeasuredAtom>, line: LineSlice): String {
        return atoms.subList(line.fromInclusive, line.toExclusive).joinToString("") { it.text }
    }
}
