package app.hashbaby

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridItemSpanScope
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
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
        item(span = wide) { Text("Food", style = MaterialTheme.typography.headlineLarge) }
        item(span = wide) {
            TextField(query, { query = it }, Modifier.fillMaxWidth(), singleLine = true, shape = CircleShape,
                leadingIcon = { Icon(Icons.Filled.Search, null) }, placeholder = { Text("Search a food, or iron, calcium…") },
                colors = TextFieldDefaults.colors(focusedIndicatorColor = Color.Transparent,
                    unfocusedIndicatorColor = Color.Transparent,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer))
        }
        item(span = wide) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                items(listOf("All") + groups.keys.toList()) { name ->
                    val face = groups[name]?.first() ?: all.first()
                    Column(Modifier.clip(RoundedCornerShape(16.dp)).clickable { group = name },
                        horizontalAlignment = Alignment.CenterHorizontally) {
                        FoodArt(face, 24.sp, Modifier.size(62.dp).clip(CircleShape))
                        Text(name, Modifier.padding(top = 4.dp),
                            style = if (group == name) MaterialTheme.typography.labelLarge else MaterialTheme.typography.bodySmall,
                            color = if (group == name) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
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
fun FoodScreen(food: Food, age: Age, tried: Boolean, toggleTried: () -> Unit, back: () -> Unit, go: (String) -> Unit) {
    var older by rememberSaveable(food.name) { mutableStateOf(age.months >= 9) }
    Page {
        item {
            Box(Modifier.offset(y = (-16).dp)) {
                FoodArt(food, 120.sp, Modifier.fillMaxWidth().height(330.dp)
                    .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)))
                FilledTonalIconButton(back, Modifier.statusBarsPadding().padding(12.dp)) {
                    Icon(Icons.Filled.ArrowBack, "Back")
                }
            }
        }
        item { Heading(food.name, listOf(food.local, food.group, "from ${food.minMonths} months").filter { it.isNotEmpty() }.joinToString("  ·  ")) }
        if (food.icmr) item { Text("Named in ICMR-NIN's infant feeding guidance", style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary) }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = Edge),
                horizontalArrangement = Arrangement.spacedBy(8.dp)) { food.nutrients.forEach { Chip(it) } }
        }
        item { Text(food.about, Modifier.padding(horizontal = Edge)) }
        if (age.months < food.minMonths) item {
            Block(color = MaterialTheme.colorScheme.errorContainer) {
                Text("Not yet. Wait until about ${food.minMonths} months.", color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
        item {
            Box(Modifier.padding(horizontal = Edge)) {
                FilterChip(tried, toggleTried, { Text(if (tried) "✓ We have tried this" else "Mark as tried") }, shape = CircleShape)
            }
        }
        item { Section("How to serve") }
        item {
            Row(Modifier.padding(horizontal = Edge), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!older, { older = false }, { Text("6 to 8 months") }, shape = CircleShape)
                FilterChip(older, { older = true }, { Text("9 months and up") }, shape = CircleShape)
            }
        }
        item { Block { Text(if (older) food.older else food.prep) } }
        if (food.allergen.isNotEmpty()) item {
            Block(color = MaterialTheme.colorScheme.secondaryContainer) {
                Eyebrow("Allergen: ${food.allergen}")
                Text("Offer it on its own the first time, a small amount, early in the day.",
                    color = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        if (food.choking.isNotEmpty()) item {
            Block(color = MaterialTheme.colorScheme.errorContainer) {
                Eyebrow("Choking risk", MaterialTheme.colorScheme.onErrorContainer)
                Text(food.choking, color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
        item { TextButton({ go(Route.AID) }, Modifier.padding(horizontal = 8.dp)) { Text("Choking and allergy first aid") } }
    }
}
