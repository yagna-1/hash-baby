package app.hashbaby

import androidx.compose.runtime.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import com.github.takahirom.roborazzi.captureRoboImage
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

private const val PHONE = "w393dp-h851dp-xhdpi"
private const val TALL = "w393dp-h2400dp-xhdpi"

/** Draws every screen to build/shots so a person can look at them. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(sdk = [35], qualifiers = PHONE)
class ScreenshotTest {
    @get:Rule val compose = createComposeRule()
    private val content by lazy { loadContent(RuntimeEnvironment.getApplication()) }
    private val today = LocalDate.of(2026, 12, 27)

    @Before fun photos() { loadPhotosAtOnce = true }

    private fun shot(name: String) {
        compose.waitForIdle()
        compose.onRoot().captureRoboImage("build/shots/$name.png")
    }

    private class Case(val name: String, val months: Int, val days: Int, val tab: Tab, val route: String)

    private fun draw(cases: List<Case>) {
        var at by mutableStateOf(cases.first())
        compose.setContent {
            key(at.name) {
                LittleTheme {
                    App(content, birthFor(at.months, at.days, today), today, at.tab, at.route) {}
                }
            }
        }
        for (c in cases) { at = c; shot(c.name) }
    }

    private fun pages() = Tab.entries.map { Case("tab-${it.name}", 8, 12, it, "") }

    @Test fun phone() = draw(pages() + listOf(
        Case("newborn-today", 0, 1, Tab.Today, ""),
        Case("newborn-journey", 0, 1, Tab.Journey, ""),
        Case("age", 8, 12, Tab.Today, Route.AGE),
        Case("food-detail", 8, 12, Tab.Today, Route.food("Ragi porridge"))))

    @Config(qualifiers = TALL)
    @Test fun full() = draw(pages().map { Case("full-${it.name}", 8, 12, it.tab, "") } + listOf(
        Case("full-today-3y", 36, 0, Tab.Today, ""),
        Case("full-play-newborn", 0, 3, Tab.Play, ""),
        Case("full-aid", 8, 0, Tab.Today, Route.AID),
        Case("full-mistakes", 8, 0, Tab.Today, Route.MISTAKES),
        Case("full-sources", 8, 0, Tab.Today, Route.SOURCES),
        Case("full-guide", 8, 0, Tab.Today, Route.GUIDE),
        Case("full-guide-newborn", 0, 2, Tab.Today, Route.GUIDE),
        Case("full-diary", 2, 0, Tab.Today, Route.DIARY)))

    @Test fun everyFood() = draw(content.foods.map {
        Case("food-${slug(it.name)}", 8, 0, Tab.Today, Route.food(it.name))
    })

    @Test fun oneTapLogsAFeed() {
        compose.setContent { LittleTheme { App(content, birthFor(2, 0, today), LocalDate.now(), startRoute = Route.DIARY) {} } }
        compose.onNodeWithText("Feed").performClick()
        compose.onNodeWithText("Feeds 1  ·  Wet 0  ·  Dirty 0").assertExists()
        shot("diary-logged")
    }

    @Config(qualifiers = TALL)
    @Test fun growthAndReactionsShowInTheDailyLog() {
        val saved = Diary().react("Egg", "A few red spots around the mouth", today.toEpochDay() - 3)
            .measure(today.toEpochDay() - 30, 7.6, 66.0).measure(today.toEpochDay(), 8.2, 68.5)
        compose.setContent {
            LittleTheme { App(content, birthFor(8, 0, today), today, startRoute = Route.DIARY, savedDiary = saved) {} }
        }
        shot("diary-filled")
    }

    @Test fun tappingOpensCryReason() {
        compose.setContent { LittleTheme { App(content, birthFor(2, 0, today), today, Tab.Crying) {} } }
        compose.onNodeWithText("Hungry").performClick()
        shot("cry-open")
    }
}
