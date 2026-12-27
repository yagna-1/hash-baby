package app.hashbaby

import org.junit.Assert.assertEquals
import org.junit.Test

class LogicTest {
    @Test fun ageIsClamped() {
        assertEquals(6, ageMonths(monthIndex(2026, 6), monthIndex(2026, 12)))
        assertEquals(MAX_MONTHS, ageMonths(monthIndex(2000, 1), monthIndex(2026, 12)))
    }

    @Test fun tryAnotherMovesOn() {
        val all = listOf("a", "b").map { Play(0, 5, "Senses", it, "", "") }
        assertEquals("a", ideasFor(all, 3, 0, emptyMap()).single().title)
        assertEquals("b", ideasFor(all, 3, 0, mapOf("Senses" to 1)).single().title)
    }
}
