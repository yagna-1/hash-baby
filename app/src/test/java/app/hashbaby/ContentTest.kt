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
            assertTrue("photo for ${f.name}", "${slug(f.name)}.jpg" in photos)
        }
    }

    @Test fun everyMonthHasPlayAndEveryDayHasAStage() {
        for (m in 0..MAX_MONTHS) assertTrue("month $m", ideasFor(content.play, m, 0, emptyMap()).isNotEmpty())
        assertEquals(0, content.journey.first().fromDay)
        assertEquals(content.journey.map { it.fromDay }, content.journey.map { it.fromDay }.sorted())
    }
}
