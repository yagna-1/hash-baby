package app.hashbaby

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.graphics.vector.ImageVector
import java.time.LocalDate

enum class Tab(val label: String, val icon: ImageVector) {
    Today("Today", Icons.Filled.Home), Foods("Food", Icons.Filled.Search), Play("Play", Icons.Filled.Star),
    Crying("Crying", Icons.Filled.Favorite), Journey("Journey", Icons.Filled.DateRange)
}

/** Screens that cover the tabs. "" means none; a food is "food:<name>". */
object Route {
    const val AGE = "age"
    const val AID = "aid"
    const val MISTAKES = "mistakes"
    const val SOURCES = "sources"
    const val GUIDE = "guide"
    const val DIARY = "diary"
    fun food(name: String) = "food:$name"
}

@Composable
fun App(content: Content, savedBirth: LocalDate?, today: LocalDate, start: Tab = Tab.Today,
        startRoute: String = "",
        savedTried: Set<String> = emptySet(), saveTried: (Set<String>) -> Unit = {},
        savedDiary: Diary = Diary(), saveDiary: (Diary) -> Unit = {}, saveBirth: (LocalDate) -> Unit) {
    var birthDay by rememberSaveable { mutableStateOf(savedBirth?.toEpochDay()) }
    var route by rememberSaveable { mutableStateOf(if (savedBirth == null) Route.AGE else startRoute) }
    var tab by rememberSaveable { mutableStateOf(start) }
    var diary by remember { mutableStateOf(savedDiary) }
    var tried by remember { mutableStateOf(savedTried) }
    val toggleTried: (String) -> Unit = { tried = if (it in tried) tried - it else tried + it; saveTried(tried) }
    val birth = birthDay?.let(LocalDate::ofEpochDay) ?: birthFor(6, 0, today)
    val age = ageOn(birth, today)
    val day = today.toEpochDay()
    val go: (String) -> Unit = { route = it }
    val back = { route = "" }

    if (route.isNotEmpty()) {
        if (birthDay != null) BackHandler { back() }
        val food = content.foods.firstOrNull { Route.food(it.name) == route }
        when {
            route == Route.AGE -> AgeScreen(age, birthDay != null, today) {
                birthDay = it.toEpochDay(); saveBirth(it); back()
            }
            food != null -> FoodScreen(food, age, food.name in tried, { toggleTried(food.name) }, back, go)
            route == Route.AID -> FirstAidScreen(back)
            route == Route.MISTAKES -> MistakesScreen(content.mistakes, age, back)
            route == Route.GUIDE -> GuideScreen(content.guide, age, back)
            route == Route.DIARY -> DiaryScreen(diary, today, { diary = it; saveDiary(it) }, back)
            route == Route.SOURCES -> SourcesScreen(content.credits, back)
        }
        return
    }
    BackHandler(enabled = tab != Tab.Today) { tab = Tab.Today }
    Scaffold(bottomBar = {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
            Tab.entries.forEach {
                NavigationBarItem(selected = tab == it, onClick = { tab = it },
                    icon = { Icon(it.icon, null) }, label = { Text(it.label, maxLines = 1) },
                    colors = NavigationBarItemDefaults.colors(
                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedIconColor = MaterialTheme.colorScheme.primary,
                        selectedTextColor = MaterialTheme.colorScheme.primary))
            }
        }
    }) { padding ->
        Crossfade(tab, Modifier.padding(padding), label = "tab") {
            when (it) {
                Tab.Today -> TodayScreen(content, age, day, go) { t -> tab = t }
                Tab.Foods -> FoodsScreen(content.foods, age, tried, go)
                Tab.Play -> PlayScreen(content.play, age, day)
                Tab.Crying -> CryScreen(content.cry, go)
                Tab.Journey -> JourneyScreen(content.journey, age)
            }
        }
    }
}
