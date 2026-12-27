package app.hashbaby

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** A tall photo with the words laid over its darkened foot. */
@Composable
private fun PhotoHero(food: Food, eyebrow: String, open: () -> Unit) =
    Box(Modifier.fillMaxWidth().padding(horizontal = Edge).height(250.dp).clip(Round).clickable(onClick = open)) {
        FoodArt(food, 96.sp, Modifier.fillMaxSize())
        Box(Modifier.fillMaxSize().background(Brush.verticalGradient(0.35f to Color.Transparent, 1f to Color(0xD9000000))))
        Column(Modifier.align(Alignment.BottomStart).padding(18.dp)) {
            Eyebrow(eyebrow, Color(0xFFFFD9C4))
            Text(food.name, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(food.nutrients.joinToString("  ·  "), style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
    }

@Composable
fun FoodCard(food: Food, modifier: Modifier = Modifier, open: () -> Unit) =
    Column(modifier.clip(Round).clickable(onClick = open)) {
        FoodArt(food, 52.sp, Modifier.fillMaxWidth().aspectRatio(1f).clip(Round))
        Text(food.name, Modifier.padding(start = 4.dp, top = 8.dp), style = MaterialTheme.typography.titleMedium,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(food.nutrients.take(2).joinToString(" · "), Modifier.padding(start = 4.dp, bottom = 4.dp),
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1, overflow = TextOverflow.Ellipsis)
    }

@Composable
private fun Shelf(foods: List<Food>, go: (String) -> Unit) =
    LazyRow(contentPadding = PaddingValues(horizontal = Edge), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        items(foods, key = { it.name }) { FoodCard(it, Modifier.width(138.dp)) { go(Route.food(it.name)) } }
    }

@Composable
fun TodayScreen(content: Content, age: Age, day: Long, go: (String) -> Unit, open: (Tab) -> Unit) {
    val stage = stageFor(content.journey, age.totalDays)
    val foods = content.foods.filter { it.minMonths <= age.months }
    val ideas = ideasFor(content.play, age.months, day, emptyMap())
    Page {
        item {
            Row(Modifier.fillMaxWidth().padding(horizontal = Edge), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Eyebrow("Today, your little one is")
                    Text(age.label, style = MaterialTheme.typography.headlineMedium)
                }
                OutlinedButton({ go(Route.AGE) }) { Text("Edit") }
            }
        }
        item {
            Block(onClick = { go(Route.DIARY) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Mark("📝")
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Daily log", style = MaterialTheme.typography.titleMedium)
                        Text("Feeds, nappies, sleep and doctor questions", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        item {
            Block(color = MaterialTheme.colorScheme.primary, onClick = { open(Tab.Journey) }) {
                val ink = MaterialTheme.colorScheme.onPrimary
                Eyebrow(stage.whenLabel, ink.copy(alpha = 0.75f))
                Text(stage.title, style = MaterialTheme.typography.headlineMedium, color = ink)
                Text(stage.intro, color = ink)
                Text("See the journey  →", Modifier.padding(top = 4.dp), style = MaterialTheme.typography.labelLarge, color = ink)
            }
        }
        if (foods.isEmpty()) {
            item {
                Block(color = MaterialTheme.colorScheme.secondaryContainer) {
                    Eyebrow("Food")
                    Text("Milk is all your baby needs", style = MaterialTheme.typography.titleLarge)
                    Text(stage.feeding)
                }
            }
        } else {
            val pick = foods[(day % foods.size).toInt()]
            item { PhotoHero(pick, "Try today") { go(Route.food(pick.name)) } }
            listOf("Iron" to "Iron-rich foods", "Vitamin C" to "Vitamin C, helps iron soak in", "Calcium" to "For growing bones")
                .forEach { (nutrient, title) ->
                    item { Section(title) }
                    item { Shelf(foods.filter { nutrient in it.nutrients }, go) }
                }
        }
        item { Section("Play together") }
        items(ideas, key = { it.kind }) { idea ->
            Block(onClick = { open(Tab.Play) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Mark(playMark(idea.kind))
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Eyebrow(idea.kind)
                        Text(idea.title, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        item { Section("Good to know") }
        item {
            Block(onClick = { go(Route.GUIDE) }) {
                Text("Is this normal?", style = MaterialTheme.typography.titleMedium)
                Text("Feeding, poo, sleep, fever, teething and more", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Block(onClick = { go(Route.MISTAKES) }) {
                Text("Common mistakes", style = MaterialTheme.typography.titleMedium)
                Text("Easy slips at this age, and what to do instead", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item {
            Block(color = MaterialTheme.colorScheme.errorContainer, onClick = { go(Route.AID) }) {
                Text("Choking and allergy first aid", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onErrorContainer)
                Text("Read it once now, before you need it", color = MaterialTheme.colorScheme.onErrorContainer)
            }
        }
        item { TextButton({ go(Route.SOURCES) }, Modifier.padding(horizontal = 8.dp)) { Text("Where this comes from") } }
    }
}
