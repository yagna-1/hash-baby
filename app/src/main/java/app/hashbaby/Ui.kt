package app.hashbaby

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt

private enum class Tab(val label: String, val icon: ImageVector) {
    Today("Today", Icons.Filled.Home), Foods("Foods", Icons.Filled.Search),
    Fixes("Mistakes", Icons.Filled.CheckCircle), Safety("Safety", Icons.Filled.Warning)
}

private val Big = RoundedCornerShape(28.dp)

@Composable
fun App(content: Content, savedAge: Int?, day: Long, saveAge: (Int) -> Unit) {
    var age by rememberSaveable { mutableStateOf(savedAge) }
    var editing by rememberSaveable { mutableStateOf(savedAge == null) }
    var tab by rememberSaveable { mutableStateOf(Tab.Today) }
    var openFood by rememberSaveable { mutableStateOf("") }

    if (editing) {
        BackHandler(enabled = age != null) { editing = false }
        AgePicker(age ?: 6) { age = it; saveAge(it); editing = false }
        return
    }
    val months = age ?: 6
    val food = content.foods.firstOrNull { it.name == openFood }
    if (food != null) {
        BackHandler { openFood = "" }
        FoodDetail(food, months) { openFood = "" }
        return
    }
    BackHandler(enabled = tab != Tab.Today) { tab = Tab.Today }
    Scaffold(bottomBar = {
        NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceContainer) {
            Tab.entries.forEach {
                NavigationBarItem(selected = tab == it, onClick = { tab = it },
                    icon = { Icon(it.icon, null) }, label = { Text(it.label) })
            }
        }
    }) { padding ->
        Crossfade(tab, Modifier.padding(padding), label = "tab") {
            when (it) {
                Tab.Today -> TodayScreen(content, months, day, { openFood = it }) { editing = true }
                Tab.Foods -> FoodsScreen(content.foods, months) { openFood = it }
                Tab.Fixes -> MistakesScreen(content.mistakes)
                Tab.Safety -> SafetyScreen()
            }
        }
    }
}

@Composable
private fun AgePicker(start: Int, done: (Int) -> Unit) {
    var value by rememberSaveable { mutableStateOf(start.toFloat()) }
    val haptics = LocalHapticFeedback.current
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.safeDrawingPadding().padding(28.dp), verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.size(132.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center) { Text("🥣", fontSize = 64.sp) }
            Spacer(Modifier.height(28.dp))
            Text("How old is your little one?", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(24.dp))
            Text("${value.roundToInt()}", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
            Text("months", style = MaterialTheme.typography.titleMedium)
            Slider(value, {
                if (it.roundToInt() != value.roundToInt()) haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                value = it
            }, valueRange = 0f..MAX_MONTHS.toFloat())
            Text("Stays on this phone. Born early? Ask your paediatrician which age to use.",
                style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(32.dp))
            Button({ done(value.roundToInt()) }, Modifier.fillMaxWidth().height(58.dp)) { Text("Continue") }
        }
    }
}

@Composable
private fun Page(content: LazyListScope.() -> Unit) =
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp), content = content)

@Composable
private fun Tile(color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.surfaceContainer,
                 modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) =
    Surface(modifier.fillMaxWidth(), shape = Big, color = color, shadowElevation = 1.dp) {
        Column(Modifier.padding(20.dp).animateContentSize(), verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }

@Composable
private fun Title(text: String) = Text(text, style = MaterialTheme.typography.headlineLarge)

@Composable
private fun Label(text: String) = Text(text.uppercase(), style = MaterialTheme.typography.labelMedium,
    color = MaterialTheme.colorScheme.primary)

@Composable
private fun TodayScreen(content: Content, age: Int, day: Long, openFood: (String) -> Unit, changeAge: () -> Unit) {
    var offsets by remember { mutableStateOf(mapOf<String, Int>()) }
    val haptics = LocalHapticFeedback.current
    val ideas = ideasFor(content.play, age, day, offsets)
    val foods = content.foods.filter { it.minMonths <= age }
    Page {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Title("Today")
                    Text("One thing to taste, a few to play", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(changeAge) { Text("$age mo") }
            }
        }
        item {
            if (foods.isEmpty()) Tile(MaterialTheme.colorScheme.primaryContainer) {
                Label("Food")
                Text("Milk is enough for now", style = MaterialTheme.typography.titleLarge)
                Text("Breast milk or formula only until about 6 months.")
            } else {
                val food = foods[(day % foods.size).toInt()]
                Surface(Modifier.fillMaxWidth().clip(Big).clickable { openFood(food.name) }, shape = Big,
                    color = MaterialTheme.colorScheme.surfaceContainer, shadowElevation = 2.dp) {
                    Column {
                        FoodArt(food, 96.sp, Modifier.fillMaxWidth().height(190.dp))
                        Column(Modifier.padding(20.dp)) {
                            Label("Today's food")
                            Text(food.name, style = MaterialTheme.typography.headlineMedium)
                            Text(if (age < 9) food.prep else food.older)
                            if (food.allergen.isNotEmpty()) Text("Allergen: ${food.allergen}. Read Safety first.",
                                color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
        items(ideas, key = { it.kind }) { idea ->
            val mark = when (idea.kind) { "Senses" -> "✋"; "Movement" -> "🤸"; "Thinking" -> "🧩"; else -> "💬" }
            Tile {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center) { Text(mark, fontSize = 22.sp) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Label(idea.kind)
                        Text(idea.title, style = MaterialTheme.typography.titleLarge)
                    }
                    IconButton({
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        offsets = offsets + (idea.kind to (offsets[idea.kind] ?: 0) + 1)
                    }) { Icon(Icons.Filled.Refresh, "Try another") }
                }
                Text(idea.how)
                Text(idea.safety, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Text("Sources: WHO, NHS and CDC. Details at the end of Safety.", Modifier.fillMaxWidth(),
                style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun FoodsScreen(all: List<Food>, age: Int, openFood: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf("All") }
    val found = searchFoods(all, query).filter { group == "All" || it.group == group }
    val wide: androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }
    LazyVerticalGrid(GridCells.Adaptive(150.dp), Modifier.fillMaxSize(), contentPadding = PaddingValues(20.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item(span = wide) { Title("Foods") }
        item(span = wide) {
            TextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, shape = CircleShape,
                leadingIcon = { Icon(Icons.Filled.Search, null) }, placeholder = { Text("Search ${all.size} foods") },
                colors = TextFieldDefaults.colors(
                    focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent))
        }
        item(span = wide) {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (listOf("All") + all.map { it.group }.distinct()).forEach {
                    FilterChip(group == it, { group = it }, label = { Text(it) }, shape = CircleShape)
                }
            }
        }
        if (age < 6) item(span = wide) { Text("These are for later. Start solids at about 6 months.") }
        if (found.isEmpty()) item(span = wide) { Text("Not in the list yet. That does not mean it is safe or unsafe.") }
        items(found, key = { it.name }) { food ->
            Surface(Modifier.clip(Big).clickable { openFood(food.name) }, shape = Big,
                color = MaterialTheme.colorScheme.surfaceContainer, shadowElevation = 1.dp) {
                Column {
                    FoodArt(food, 58.sp, Modifier.fillMaxWidth().aspectRatio(1.15f))
                    Column(Modifier.padding(14.dp)) {
                        Text(food.name, style = MaterialTheme.typography.titleMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(food.local.ifEmpty { food.group }, style = MaterialTheme.typography.bodySmall, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun FoodDetail(food: Food, age: Int, back: () -> Unit) {
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(Modifier.fillMaxSize().navigationBarsPadding(), contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)) {
            item {
                Box {
                    FoodArt(food, 130.sp, Modifier.fillMaxWidth().height(320.dp)
                        .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp)))
                    FilledTonalIconButton(back, Modifier.statusBarsPadding().padding(12.dp)) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            }
            item {
                Column(Modifier.padding(horizontal = 24.dp)) {
                    Title(food.name)
                    Text(listOf(food.local, food.group, "from ${food.minMonths} months").filter { it.isNotEmpty() }.joinToString(" · "),
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            if (age < food.minMonths) item { Inset { Tile(MaterialTheme.colorScheme.errorContainer) { Text("Not yet. Wait until about ${food.minMonths} months.") } } }
            item { Inset { Tile { Label("6–8 months"); Text(food.prep) } } }
            item { Inset { Tile { Label("9 months and up"); Text(food.older) } } }
            if (food.allergen.isNotEmpty()) item { Inset { Tile(MaterialTheme.colorScheme.secondaryContainer) {
                Label("Allergen"); Text("${food.allergen}. Offer on its own the first time. Check Safety first.") } } }
            if (food.choking.isNotEmpty()) item { Inset { Tile(MaterialTheme.colorScheme.errorContainer) {
                Label("Choking risk"); Text(food.choking) } } }
        }
    }
}

@Composable
private fun Inset(content: @Composable () -> Unit) = Box(Modifier.padding(horizontal = 20.dp)) { content() }

@Composable
private fun MistakesScreen(all: List<Mistake>) {
    var open by rememberSaveable { mutableStateOf("") }
    Page {
        item { Title("Common mistakes") }
        item { Text("Tap one to see what to do instead.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
        items(all, key = { it.mistake }) {
            Tile(modifier = Modifier.clip(Big).clickable { open = if (open == it.mistake) "" else it.mistake }) {
                Text(it.mistake, style = MaterialTheme.typography.titleMedium)
                if (open == it.mistake) {
                    Text(it.why, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Label("Do this instead")
                    Text(it.fix)
                }
            }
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
            Button({ open(Intent.ACTION_DIAL, "tel:112") }, Modifier.fillMaxWidth().height(64.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError)) {
                Icon(Icons.Filled.Call, null); Spacer(Modifier.width(10.dp))
                Text("Call 112", style = MaterialTheme.typography.titleLarge)
            }
        }
        item {
            Tile(MaterialTheme.colorScheme.errorContainer) {
                Label("Choking: cannot cough, cry or breathe")
                Text("Shout for help and have someone call 112.")
                Text("Under 1 year", style = MaterialTheme.typography.titleMedium)
                Text("Up to 5 back blows, face down with head supported. Then up to 5 chest thrusts. Never abdominal thrusts.")
                Text("Over 1 year", style = MaterialTheme.typography.titleMedium)
                Text("Up to 5 back blows, leaning forward. Then up to 5 abdominal thrusts.")
                Text("Repeat until clear or help arrives. If the child stops responding, start CPR.")
                TextButton({ open(Intent.ACTION_VIEW,
                    "https://www.nhs.uk/baby/first-aid-and-safety/first-aid/how-to-stop-a-child-from-choking/") }) {
                    Text("Full NHS steps")
                }
            }
        }
        item { Tile { Label("Severe allergic reaction")
            Text("Breathing difficulty, swollen tongue or throat, or pale and floppy: call 112 now.") } }
        item { Tile { Label("Before trying allergens")
            Text("See a doctor first if your child has eczema or a food allergy, or your family has allergy, eczema, asthma or hay fever.")
            Text("Offer one allergen at a time.") } }
        item { Tile { Label("Avoid")
            Text("Honey and fruit juice before 12 months. Cow's milk as a drink before 12 months. Added salt and sugar. Tea and coffee.")
            Text("Whole nuts, popcorn, jelly cubes, marshmallows, hard or sticky sweets, chewing gum. Cut grapes into quarters lengthways.")
            Text("Soft mould-ripened or unpasteurised cheese, raw shellfish, pâté, shark, swordfish and marlin.") } }
        item { Tile { Label("At every meal")
            Text("Sit your child upright and watch them. No eating while lying down, walking, or in a car seat or stroller.") } }
        item {
            Column(Modifier.padding(top = 16.dp)) {
                Label("Where this comes from")
                Text("Food preparation applies NHS and CDC safety rules to each food. Play ideas are adapted from CDC's free Learn the Signs. Act Early. materials. These organisations do not endorse this app. General guidance: ask your doctor about your child.",
                    style = MaterialTheme.typography.bodySmall)
                listOf(
                    "WHO complementary feeding" to "https://www.who.int/publications/i/item/9789240081864",
                    "WHO activity, screens and sleep" to "https://www.who.int/publications/i/item/9789241550536",
                    "NHS foods to avoid" to "https://www.nhs.uk/baby/weaning-and-feeding/foods-to-avoid-giving-babies-and-young-children/",
                    "NHS food allergies" to "https://www.nhs.uk/baby/weaning-and-feeding/food-allergies-in-babies-and-young-children/",
                    "CDC choking hazards" to "https://www.cdc.gov/infant-toddler-nutrition/foods-and-drinks/choking-hazards.html",
                    "CDC milestones and activities" to "https://www.cdc.gov/act-early/"
                ).forEach { (name, url) -> TextButton({ open(Intent.ACTION_VIEW, url) }) { Text(name) } }
            }
        }
    }
}
