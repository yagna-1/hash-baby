package app.hashbaby

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class LogicTest {
    private val today = LocalDate.of(2026, 12, 27)

    @Test fun ageCountsMonthsAndDays() {
        assertEquals("0 days", ageOn(today, today).label)
        assertEquals("1 day", ageOn(today.minusDays(1), today).label)
        assertEquals("3 months 12 days", ageOn(birthFor(3, 12, today), today).label)
        assertEquals("6 months", ageOn(LocalDate.of(2026, 6, 27), today).label)
    }

    @Test fun ageStaysInRange() {
        assertEquals(MAX_MONTHS, ageOn(LocalDate.of(2000, 1, 1), today).months)
        assertEquals(0, ageOn(today.plusDays(5), today).totalDays)
    }

    @Test fun everyMonthAndDayRoundTrips() {
        for (start in listOf(today, LocalDate.of(2027, 3, 1), LocalDate.of(2028, 2, 29)))
            for (m in 0..35) for (d in 0..27) {
                val age = ageOn(birthFor(m, d, start), start)
                assertEquals("$start $m $d", m * 31 + d, age.months * 31 + age.days)
            }
    }

    @Test fun diaryKeepsAWeek() {
        val d = Diary().log(Kind.Feed, 0).log(Kind.Wet, Diary.WEEK - 1).log(Kind.Feed, Diary.WEEK)
        assertEquals(listOf(Kind.Feed, Kind.Wet), d.entries.map { it.kind })
        assertEquals(1, d.count(Kind.Feed, 1))
    }

    @Test fun tryAnotherMovesOn() {
        val all = listOf("a", "b").map { Play(0, 5, "Senses", it, "", "") }
        assertEquals("a", ideasFor(all, 3, 0, emptyMap()).single().title)
        assertEquals("b", ideasFor(all, 3, 0, mapOf("Senses" to 1)).single().title)
    }
}
