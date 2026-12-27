package app.hashbaby

import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

@Composable
fun HashBabyTheme(content: @Composable () -> Unit) {
    val dark = isSystemInDarkTheme()
    val context = LocalContext.current
    val colors = if (Build.VERSION.SDK_INT >= 31) {
        if (dark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else if (dark) {
        darkColorScheme(primary = Color(0xFF95D5B8))
    } else {
        lightColorScheme(primary = Color(0xFF2F6B55), background = Color(0xFFFFFBF5), surface = Color(0xFFFFFBF5))
    }
    MaterialTheme(colorScheme = colors, content = content)
}

private enum class Tab(val label: String, val mark: String) {
    Today("Today", "☀"), Foods("Foods", "🥣"), Fixes("Mistakes", "✓"), Safety("Safety", "✚")
}

@Composable
fun App(content: Content, savedAge: Int?, day: Long, saveAge: (Int) -> Unit) {
    var age by rememberSaveable { mutableStateOf(savedAge) }
    var editing by rememberSaveable { mutableStateOf(savedAge == null) }
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }

    BackHandler(enabled = !editing && tab != Tab.Today) { tab = Tab.Today }
    BackHandler(enabled = editing && age != null) { editing = false }

    if (editing) {
        AgePicker(age ?: 6) { age = it; saveAge(it); editing = false }
        return
    }
    val months = age ?: 6
    Scaffold(bottomBar = {
        NavigationBar {
            Tab.entries.forEach {
                NavigationBarItem(selected = tab == it, onClick = { tab = it },
                    icon = { Text(it.mark) }, label = { Text(it.label) })
            }
        }
    }) { padding ->
        Crossfade(tab, Modifier.padding(padding), label = "tab") {
            when (it) {
                Tab.Today -> TodayScreen(content, months, day) { editing = true }
                Tab.Foods -> FoodsScreen(content.foods, months)
                Tab.Fixes -> MistakesScreen(content.mistakes)
                Tab.Safety -> SafetyScreen()
            }
        }
    }
}

@Composable
private fun AgePicker(start: Int, done: (Int) -> Unit) {
    var value by rememberSaveable { mutableStateOf(start.toFloat()) }
    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.safeDrawingPadding().padding(28.dp), verticalArrangement = Arrangement.Center) {
            Text("How old is your child?", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(32.dp))
            Text("${value.roundToInt()} months", style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.primary)
            Slider(value, { value = it }, valueRange = 0f..MAX_MONTHS.toFloat(), steps = MAX_MONTHS - 1)
            Text("Stays on this phone. For babies born early, ask your paediatrician which age to use.",
                style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(32.dp))
            Button({ done(value.roundToInt()) }, Modifier.fillMaxWidth().height(56.dp)) { Text("Continue") }
        }
    }
}

@Composable
private fun Page(content: androidx.compose.foundation.lazy.LazyListScope.() -> Unit) =
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp), content = content)

@Composable
private fun Tile(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    ElevatedCard(modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(20.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(6.dp),
            content = content)
    }

@Composable
private fun Title(text: String) = Text(text, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)

@Composable
private fun Label(text: String) = Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)

@Composable
private fun TodayScreen(content: Content, age: Int, day: Long, changeAge: () -> Unit) {
    var offsets by remember { mutableStateOf(mapOf<String, Int>()) }
    val haptics = LocalHapticFeedback.current
    val ideas = ideasFor(content.play, age, day, offsets)
    val foods = content.foods.filter { it.minMonths <= age }
    Page {
        item { Title("Today") }
        item { AssistChip(changeAge, label = { Text("$age months · change") }) }
        item { Text("Draft content, not yet checked by a specialist. Not medical advice.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error) }
        item {
            Tile {
                Label("Food")
                if (foods.isEmpty()) Text("Breast milk or formula only until about 6 months.")
                else {
                    val food = foods[(day % foods.size).toInt()]
                    Text(food.name, style = MaterialTheme.typography.titleLarge)
                    Text(if (age < 9) food.prep else food.older)
                    if (food.allergen.isNotEmpty()) Text("Allergen: ${food.allergen}. Read Safety first.",
                        color = MaterialTheme.colorScheme.error)
                }
            }
        }
        items(ideas, key = { it.kind }) { idea ->
            Tile {
                Label(idea.kind)
                Text(idea.title, style = MaterialTheme.typography.titleLarge)
                Text(idea.how)
                Text(idea.safety, style = MaterialTheme.typography.bodySmall)
                TextButton({
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    offsets = offsets + (idea.kind to (offsets[idea.kind] ?: 0) + 1)
                }) { Text("Try another") }
            }
        }
        item { Text("Now put the phone down and play.", style = MaterialTheme.typography.bodyMedium) }
    }
}

@Composable
private fun FoodsScreen(all: List<Food>, age: Int) {
    var query by rememberSaveable { mutableStateOf("") }
    var open by rememberSaveable { mutableStateOf("") }
    val found = searchFoods(all, query)
    Page {
        item { Title("Foods") }
        item { OutlinedTextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true,
            shape = RoundedCornerShape(50), placeholder = { Text("Search a food") }) }
        if (age < 6) item { Text("These are for later. Start solids at about 6 months.") }
        if (found.isEmpty()) item { Text("Not in the list yet. That does not mean it is safe or unsafe.") }
        items(found, key = { it.name }) { food ->
            Tile(Modifier.clickable { open = if (open == food.name) "" else food.name }) {
                Text(food.name, style = MaterialTheme.typography.titleLarge)
                Label(listOf(food.local, "from ${food.minMonths} months").filter { it.isNotEmpty() }.joinToString(" · "))
                if (open == food.name) {
                    Text("6–8 months: ${food.prep}")
                    Text("9 months and up: ${food.older}")
                    if (food.allergen.isNotEmpty()) Text("Allergen: ${food.allergen}")
                    if (food.choking.isNotEmpty()) Text("Choking risk: ${food.choking}")
                }
            }
        }
    }
}

@Composable
private fun MistakesScreen(all: List<Mistake>) = Page {
    item { Title("Common mistakes") }
    items(all, key = { it.mistake }) {
        Tile {
            Text(it.mistake, style = MaterialTheme.typography.titleMedium)
            Text(it.why, style = MaterialTheme.typography.bodySmall)
            Label("Do this instead")
            Text(it.fix)
        }
    }
}

@Composable
private fun SafetyScreen() {
    val context = LocalContext.current
    fun open(action: String, uri: String) = context.startActivity(Intent(action, Uri.parse(uri)))
    Page {
        item { Title("Safety") }
        item {
            Button({ open(Intent.ACTION_DIAL, "tel:112") }, Modifier.fillMaxWidth().height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text("Call 112")
            }
        }
        item {
            Tile {
                Label("Choking: cannot cough, cry or breathe")
                Text("Shout for help and have someone call 112.")
                Text("Under 1 year", fontWeight = FontWeight.Bold)
                Text("Up to 5 back blows, face down with head supported. Then up to 5 chest thrusts. Never abdominal thrusts.")
                Text("Over 1 year", fontWeight = FontWeight.Bold)
                Text("Up to 5 back blows, leaning forward. Then up to 5 abdominal thrusts.")
                Text("Repeat until clear or help arrives. If the child stops responding, start CPR.")
                TextButton({ open(Intent.ACTION_VIEW,
                    "https://www.nhs.uk/baby/first-aid-and-safety/first-aid/how-to-stop-a-child-from-choking/") }) {
                    Text("Full NHS steps")
                }
            }
        }
        item {
            Tile {
                Label("Severe allergic reaction")
                Text("Breathing difficulty, swollen tongue or throat, or pale and floppy: call 112 now.")
            }
        }
        item {
            Tile {
                Label("Before trying allergens")
                Text("See a doctor first if your child has eczema or a food allergy, or your family has allergy, eczema, asthma or hay fever.")
                Text("Offer one allergen at a time.")
            }
        }
        item {
            Tile {
                Label("Avoid")
                Text("Honey before 12 months. Added salt and sugar. Whole nuts under 5 years. Cut grapes into quarters lengthways.")
            }
        }
    }
}
