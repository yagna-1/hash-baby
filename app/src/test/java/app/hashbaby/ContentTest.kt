package app.hashbaby

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ContentTest {
    private val app get() = RuntimeEnvironment.getApplication()
    private val content by lazy { loadContent(app) }

    @Test fun everyFoodIsCompleteAndHasItsOwnPhoto() {
        val photos = app.assets.list("photos")!!.toSet()
        assertEquals(content.foods.size, content.foods.map { slug(it.name) }.toSet().size)
        for (f in content.foods) {
            assertTrue(f.name, f.prep.isNotBlank() && f.older.isNotBlank() && f.about.isNotBlank() && f.nutrients.isNotEmpty())
        }
        // We found no correct, openly licensed photo for these four; they show a picture card instead.
        assertEquals(listOf("Jowar", "Raw papaya", "Watermelon", "Wood apple"),
            content.foods.filter { "${slug(it.name)}.jpg" !in photos }.map { it.name }.sorted())
        assertEquals(photos.size, content.credits.size)
    }

    @Test fun everyFoodSaysWhyItStartsWhenItDoes() {
        for (f in content.foods) {
            assertTrue(f.name, f.basis.isNotBlank() && f.why.isNotBlank() && f.minMonths >= 6)
            if (f.basis == "Family food from 1 year") assertTrue("${f.name} must wait", f.minMonths >= 12)
        }
        for (name in listOf("Egg", "Fish", "Chicken", "Mutton", "Prawns", "Rohu"))
            assertTrue(name, content.foods.first { it.name == name }.minMonths >= 8)
    }

    @Test fun everyMonthHasPlayAndEveryDayHasAStage() {
        for (m in 0..MAX_MONTHS) assertTrue("month $m", ideasFor(content.play, m, 0, emptyMap()).isNotEmpty())
        assertEquals(0, content.journey.first().fromDay)
        assertEquals(content.journey.map { it.fromDay }, content.journey.map { it.fromDay }.sorted())
    }

    @Test fun reactionsAndGrowthAreKeptAndReadBack() {
        val d = Diary().react("Egg", "  small rash ", 100).react("Egg", " ", 101)
            .measure(100, 8.2, null).measure(100, null, 70.0).measure(130, 8.9, 72.5).log(Kind.Feed, Diary.WEEK * 3)
        assertEquals(listOf(Reaction(100, "Egg", "small rash")), d.reactions)
        assertEquals(listOf(Measure(130, 8.9, 72.5), Measure(100, 8.2, 70.0)), d.growth)
        assertEquals(d, Diary.read(d.write()))
    }

    @Test fun anOlderSavedDiaryStillOpens() {
        val d = Diary.read("""{"entries":[],"questions":["Iron drops?"]}""")
        assertEquals(listOf("Iron drops?"), d.questions)
        assertEquals(emptyList<Measure>(), d.growth)
    }

    @Test fun impossibleReadingsAreRefused() {
        assertEquals(8.4, reading(" 8,4 ", KG))
        assertEquals(null, reading("84", KG))
        assertEquals(null, reading("abc", CM))
    }
}
