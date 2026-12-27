package app.hashbaby

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private fun groupMark(group: String) = when (group) {
    "Grains" -> "🌾"; "Vegetables" -> "🥕"; "Fruits" -> "🍎"; "Pulses" -> "🥣"; "Dairy" -> "🥛"
    "Protein" -> "🥚"; "Nuts & seeds" -> "🥜"; "Dishes" -> "🍲"; else -> "🌈"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FoodsScreen(all: List<Food>, age: Age, tried: Set<String>, go: (String) -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var group by rememberSaveable { mutableStateOf("All") }
    var onlyNew by rememberSaveable { mutableStateOf(false) }
    val found = searchFoods(all, query).filter { (group == "All" || it.group == group) && !(onlyNew && it.name in tried) }
    val groups = all.groupBy { it.group }
    val wide: LazyGridItemSpanScope.() -> GridItemSpan = { GridItemSpan(maxLineSpan) }
    LazyVerticalGrid(GridCells.Adaptive(150.dp), Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Edge, end = Edge, top = 16.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item(span = wide) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Food", Modifier.weight(1f), style = MaterialTheme.typography.headlineLarge)
                Duck(62.dp)
            }
        }
        item(span = wide) {
            TextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, shape = CircleShape,
                leadingIcon = { Icon(Icons.Filled.Search, null) }, placeholder = { Text("Search a food, or iron, calcium…") },
                colors = TextFieldDefaults.colors(focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer))
        }
        item(span = wide) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (listOf("All") + groups.keys).forEachIndexed { i, name ->
                    FilterChip(group == name, { group = name }, { Text("${groupMark(name)} $name") }, shape = CircleShape,
                        border = null, colors = FilterChipDefaults.filterChipColors(containerColor = Pastel.of(i),
                            selectedContainerColor = Candy.grape, selectedLabelColor = Color.White))
                }
            }
        }
        item(span = wide) {
            Text(if (age.months < 6) "Start solids at about 6 months. Until then, this is for reading ahead."
                else "${found.size} foods. Tap one to see how to serve it.",
                color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        }
        item(span = wide) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Tried ${tried.size} so far", Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                FilterChip(onlyNew, { onlyNew = !onlyNew }, { Text("Only new ones") }, shape = CircleShape)
            }
        }
        if (found.isEmpty()) item(span = wide) { Text("Not in the list yet. That does not mean it is safe or unsafe.") }
        items(found, key = { it.name }) { food -> FoodCard(food) { go(Route.food(food.name)) } }
    }
}

@Composable
fun FoodScreen(food: Food, age: Age, tried: Boolean, toggleTried: () -> Unit, back: () -> Unit, go: (String) -> Unit,
               reactions: List<Reaction> = emptyList(), react: (String) -> Unit = {}) {
    var note by rememberSaveable(food.name) { mutableStateOf("") }
    Page {
        item {
            Box(Modifier.offset(y = (-16).dp)) {
                FoodArt(food, 120.sp, Modifier.fillMaxWidth().height(300.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)))
                FilledTonalIconButton(back, Modifier.statusBarsPadding().padding(12.dp)) {
                    Icon(Icons.Filled.ArrowBack, "Back")
                }
            }
        }
        item {
            Header(food.name, listOf(food.local, food.group, "from ${food.minMonths} months").filter { it.isNotEmpty() }
                .joinToString("  ·  ")) { Teddy(64.dp) }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Edge),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                food.nutrients.forEachIndexed { i, n -> Chip(n, Pastel.of(i), MaterialTheme.colorScheme.onSurface) }
            }
        }
        item { Text(food.about, Modifier.padding(horizontal = Edge)) }
        item {
            Block(color = Pastel.violet) {
                Eyebrow("Why from ${food.minMonths} months")
                Text(food.basis, style = MaterialTheme.typography.titleMedium)
                Text(food.why, style = MaterialTheme.typography.bodyMedium)
            }
        }
        if (age.months < food.minMonths) item {
            Block(color = MaterialTheme.colorScheme.errorContainer) {
                Text("Not yet. Wait until about ${food.minMonths} months.", style = MaterialTheme.typography.titleMedium)
            }
        }
        item { Section("How to serve") }
        item {
            Block(color = Pastel.green) {
                Text(when { food.minMonths < 8 -> "${food.minMonths} to 8 months"; food.minMonths == 8 -> "At 8 months"; else -> "Getting started" },
                    style = MaterialTheme.typography.titleMedium)
                if (age.months >= food.minMonths && age.months < 9) ForNow()
                Text(food.prep)
            }
        }
        item {
            Block(color = Pastel.blue) {
                Text(if (food.minMonths < 9) "9 months and up" else "Later on", style = MaterialTheme.typography.titleMedium)
                if (food.minMonths < 9 && age.months >= 9) ForNow()
                Text(food.older)
            }
        }
        if (food.allergen.isNotEmpty()) item {
            Block(color = Pastel.yellow) {
                Eyebrow("Allergen: ${food.allergen}")
                Text("Offer it on its own the first time, a small amount, early in the day.")
            }
        }
        if (food.choking.isNotEmpty()) item {
            Block(color = Pastel.orange) {
                Eyebrow("Choking risk", MaterialTheme.colorScheme.error)
                Text(food.choking)
            }
        }
        item {
            Button(toggleTried, Modifier.fillMaxWidth().padding(horizontal = Edge).height(54.dp),
                colors = ButtonDefaults.buttonColors(containerColor = if (tried) Candy.grape else MaterialTheme.colorScheme.secondary)) {
                Text(if (tried) "✓ We have tried this" else "★ Mark as tried", style = MaterialTheme.typography.titleMedium)
            }
        }
        item { Section("Noticed a reaction?") }
        item {
            Block(color = Pastel.pink) {
                Text("Rash, vomiting, loose motions or anything unusual: note it here and show your doctor.")
                Text("Trouble breathing, swelling of the tongue or throat, or pale and floppy: go to the nearest hospital now.",
                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.error)
                OutlinedTextField(note, { note = it }, Modifier.fillMaxWidth(), placeholder = { Text("What did you see?") })
                Button({ react(note); note = "" }, enabled = note.isNotBlank()) { Text("Save note") }
                reactions.forEach { Text("${dayText(it.day)}: ${it.note}") }
            }
        }
        item { TextButton({ go(Route.AID) }, Modifier.padding(horizontal = 8.dp)) { Text("Choking and allergy first aid") } }
    }
}

@Composable
private fun ForNow() = Chip("For your child now", Color.White, MaterialTheme.colorScheme.secondary)
