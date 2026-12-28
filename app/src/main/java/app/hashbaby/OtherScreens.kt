package app.hashbaby

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun PlayScreen(all: List<Play>, age: Age, day: Long) {
    var kind by rememberSaveable { mutableStateOf("All") }
    var offset by rememberSaveable { mutableStateOf(0) }
    var every by rememberSaveable { mutableStateOf(false) }
    val fit = all.filter { age.months in it.minMonths..it.maxMonths }
    val today = ideasFor(all, age.months, day, fit.map { it.kind }.distinct().associateWith { offset })
    val shown = (if (every) all else fit).filter { kind == "All" || it.kind == kind }
    Page {
        item { Header("Play", "Ideas for ${age.label}. No screens, mostly things you already have.") { Rings(64.dp) } }
        item { AgeFilter(age, every) { every = it } }
        item {
            LazyRow(contentPadding = PaddingValues(horizontal = Edge), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All") + fit.map { it.kind }.distinct()) {
                    FilterChip(kind == it, { kind = it }, { Text(it) }, shape = CircleShape)
                }
            }
        }
        if (kind == "All" && !every) {
            item {
                Row(Modifier.padding(horizontal = Edge), verticalAlignment = Alignment.CenterVertically) {
                    Text("Today's mix", Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
                    IconButton({ offset++ }) { Icon(Icons.Filled.Refresh, "Try others") }
                }
            }
            items(today) { PlayCard(it) }
            item { Section("Everything for this age") }
        }
        items(shown) { PlayCard(it) }
    }
}

@Composable
fun PlayToy(kind: String) = Box(Modifier.width(60.dp), contentAlignment = Alignment.Center) {
    when (kind) { "Senses" -> Rattle(34.dp); "Movement" -> Ball(50.dp); "Thinking" -> Blocks(56.dp); else -> Duck(56.dp) }
}

@Composable
private fun PlayCard(idea: Play) = Block(color = Pastel.of(idea.title.length)) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        PlayToy(idea.kind)
        Spacer(Modifier.width(12.dp))
        Column {
            Eyebrow(idea.kind, MaterialTheme.colorScheme.onSurfaceVariant)
            Text(idea.title, style = MaterialTheme.typography.titleMedium)
        }
    }
    Text(idea.how)
    Text(idea.safety, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

private fun cryMark(title: String) = when (title) {
    "Hungry" -> "🍼"; "Tired" -> "😴"; "Needs a change" -> "🧷"; "Wind" -> "💨"; "Too hot or too cold" -> "🌡️"
    "Wants to be held" -> "🤗"; "Too much going on" -> "🔔"; "Bored" -> "🎈"; else -> "🦷"
}

@Composable
fun CryScreen(cry: Cry, go: (String) -> Unit) {
    var open by rememberSaveable { mutableStateOf("") }
    val alarm = MaterialTheme.colorScheme.onErrorContainer
    Page {
        item { Header("Crying", cry.intro) { Teddy(70.dp, bow = Candy.grape) } }
        item {
            Block(color = MaterialTheme.colorScheme.errorContainer) {
                Eyebrow("Visit a doctor now", alarm)
                cry.urgent.forEach { CompositionLocalProvider(LocalContentColor provides alarm) { Bullet(it, alarm) } }
                Text("Go to a hospital or your doctor straight away.", style = MaterialTheme.typography.titleMedium, color = alarm)
            }
        }
        item { Section("Check these one by one") }
        items(cry.reasons, key = { it.title }) { reason ->
            Block(Modifier.animateContentSize(), color = Pastel.of(cry.reasons.indexOf(reason)),
                onClick = { open = if (open == reason.title) "" else reason.title }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Mark(cryMark(reason.title))
                    Spacer(Modifier.width(12.dp))
                    Text(reason.title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(if (open == reason.title) "−" else "+", style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.secondary)
                }
                if (open == reason.title) {
                    Eyebrow("You may notice")
                    Text(reason.signs)
                    Eyebrow("Try this")
                    Text(reason.tries)
                }
            }
        }
        item { Section("Ways to settle") }
        item { Block(color = Pastel.green) { cry.soothe.forEach { Bullet(it) } } }
        item { Block(color = MaterialTheme.colorScheme.secondaryContainer) {
            Eyebrow("For you")
            Text(cry.parent, color = MaterialTheme.colorScheme.onSecondaryContainer)
        } }
        item { Section("Talk to a doctor if") }
        item { Block(color = Pastel.orange) { cry.doctor.forEach { Bullet(it) } } }
        item { Block { Eyebrow("Colic"); Text(cry.colic) } }
        item { Block { Eyebrow("Can a cry tell you the reason?"); Text(cry.decoding) } }
        item { TextButton({ go(Route.SOURCES) }, Modifier.padding(horizontal = 8.dp)) { Text("Where this comes from") } }
    }
}

@Composable
fun JourneyScreen(stages: List<Stage>, age: Age) {
    val current = stageFor(stages, age.totalDays)
    var open by rememberSaveable { mutableStateOf(current.fromDay) }
    val list = androidx.compose.foundation.lazy.rememberLazyListState(stages.indexOf(current))
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        androidx.compose.foundation.lazy.LazyColumn(state = list, modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Header("Journey", "Day one to the third birthday. Every child has their own pace.") {
                    Row { Balloon(30.dp, Candy.coral); Balloon(26.dp, Candy.leaf) }
                }
            }
            items(stages, key = { it.fromDay }) { s ->
                val here = s.fromDay == current.fromDay
                Block(Modifier.animateContentSize(), onClick = { open = if (open == s.fromDay) -1 else s.fromDay },
                    color = Pastel.of(stages.indexOf(s))) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(28.dp).clip(CircleShape).background(
                            if (here) Candy.coral else if (s.fromDay < age.totalDays) Candy.leaf else Candy.grape),
                            contentAlignment = Alignment.Center) {
                            Text(if (here) "★" else if (s.fromDay < age.totalDays) "✓" else "${stages.indexOf(s) + 1}",
                                style = MaterialTheme.typography.labelMedium, color = androidx.compose.ui.graphics.Color.White)
                        }
                        Spacer(Modifier.width(10.dp))
                        Eyebrow(if (here) "${s.whenLabel}  ·  you are here" else s.whenLabel)
                    }
                    Text(s.title, style = MaterialTheme.typography.titleLarge)
                    if (open == s.fromDay) {
                        Text(s.intro)
                        Spacer(Modifier.height(4.dp))
                        Eyebrow("What you may see")
                        s.skills.forEach { Bullet(it) }
                        Spacer(Modifier.height(4.dp))
                        Eyebrow("Feeding")
                        Text(s.feeding)
                        Spacer(Modifier.height(4.dp))
                        Eyebrow("Care and play")
                        Text(s.care)
                        Spacer(Modifier.height(4.dp))
                        Eyebrow("Check with a doctor")
                        Text(s.watch)
                    }
                }
            }
        }
    }
}

@Composable
fun MistakesScreen(all: List<Mistake>, age: Age, back: () -> Unit) {
    var every by rememberSaveable { mutableStateOf(false) }
    val shown = all.filter { every || age.months in it.minMonths..it.maxMonths }
    SubPage("Common mistakes", back, art = { Blocks(64.dp) }) {
        item { AgeFilter(age, every) { every = it } }
        items(shown, key = { it.mistake }) {
            Block(color = Pastel.of(shown.indexOf(it))) {
                Text(it.mistake, style = MaterialTheme.typography.titleMedium)
                Text(it.why, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("✅ ${it.fix}")
            }
        }
    }
}

@Composable
fun FirstAidScreen(back: () -> Unit) = SubPage("First aid", back, art = { Duck(58.dp) }) {
    item {
        Block(color = MaterialTheme.colorScheme.errorContainer) {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onErrorContainer) {
                Eyebrow("Choking: cannot cough, cry or breathe", MaterialTheme.colorScheme.onErrorContainer)
                Text("Start at once and shout for help. Get medical help immediately.", style = MaterialTheme.typography.titleMedium)
                Text("Under 1 year", style = MaterialTheme.typography.titleLarge)
                Text("Up to 5 back blows, face down with the head low and supported. Then up to 5 chest thrusts. Never press on the tummy of a baby.")
                Text("Over 1 year", style = MaterialTheme.typography.titleLarge)
                Text("Up to 5 back blows, leaning forward. Then up to 5 abdominal thrusts.")
                Text("Repeat until the airway is clear or help arrives. If your child stops responding, start CPR.")
                Text("Visit a doctor afterwards, even if it comes out.")
            }
        }
    }
    item { Block(color = Pastel.orange) { Eyebrow("Severe allergic reaction")
        Text("Trouble breathing, swollen tongue or throat, or pale and floppy: this cannot wait. Go to the nearest hospital now.") } }
    item { Block(color = Pastel.yellow) { Eyebrow("Before trying allergens")
        Text("See a doctor first if your child has eczema or a food allergy, or your family has allergy, eczema, asthma or hay fever.")
        Text("Offer one new allergen at a time.") } }
    item { Block(color = Pastel.violet) { Eyebrow("Keep off the menu")
        Bullet("Before 12 months: honey, fruit juice, cow's milk as a drink")
        Bullet("Added salt and sugar, tea and coffee")
        Bullet("Whole nuts, popcorn, jelly cubes, marshmallows, hard or sticky sweets, chewing gum")
        Bullet("Unpasteurised or soft mould-ripened cheese, raw shellfish, pâté, shark, swordfish, marlin") } }
    item { Block(color = Pastel.green) { Eyebrow("At every meal")
        Text("Sit your child upright and watch them. No eating while lying down, walking, or in a car seat or stroller.") } }
}

@Composable
fun SourcesScreen(credits: List<String>, back: () -> Unit) {
    val context = LocalContext.current
    SubPage("Where this comes from", back, art = { Rings(56.dp) }) {
        item { Block(color = Pastel.blue) {
            Text("Each food page says why it starts at that age: named by a health body (ICMR-NIN's 2024 guidelines for Indians, the NHS, CDC, US dietary guidance, or health departments in Singapore, Hong Kong and Michigan), part of a family they name, a dish made from named foods, or else held until 1 year. Where advice differs we use the later age. No doctor has reviewed this app.")
            Text("Food safety follows NHS and CDC guidance, applied to each food. Vitamin and mineral notes are general, and were checked against India's ICMR-NIN food tables (2017) where the food is listed. Milestones follow CDC's Learn the Signs. Act Early. Crying advice follows the NHS.")
            Text("These organisations do not endorse this app. It is general guidance and cannot replace your own doctor.")
        } }
        items(listOf(
            "ICMR-NIN Dietary Guidelines for Indians 2024" to "https://nin.res.in/dietaryguidelines/pdfjs/locale/DGI_2024.pdf",
            "WHO complementary feeding" to "https://www.who.int/publications/i/item/9789240081864",
            "NHS foods to avoid" to "https://www.nhs.uk/baby/weaning-and-feeding/foods-to-avoid-giving-babies-and-young-children/",
            "NHS food allergies" to "https://www.nhs.uk/baby/weaning-and-feeding/food-allergies-in-babies-and-young-children/",
            "NHS choking first aid" to "https://www.nhs.uk/baby/first-aid-and-safety/first-aid/how-to-stop-a-child-from-choking/",
            "NHS soothing a crying baby" to "https://www.nhs.uk/conditions/baby/caring-for-a-newborn/soothing-a-crying-baby/",
            "NHS urgent help for babies" to "https://www.nhs.uk/baby/health/is-your-baby-or-toddler-seriously-ill/",
            "NHS fever in children" to "https://www.nhs.uk/conditions/fever-in-children/",
            "NHS colic" to "https://www.nhs.uk/conditions/colic/",
            "Cry study, Communications Psychology 2023" to "https://www.nature.com/articles/s44271-023-00022-z",
            "CDC milestones" to "https://www.cdc.gov/act-early/"
        )) { (name, url) ->
            TextButton({ context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) },
                Modifier.padding(horizontal = 8.dp)) { Text(name) }
        }
        if (credits.isNotEmpty()) item { Section("Pictures: Wikimedia Commons") }
        items(credits) { Text(it, Modifier.padding(horizontal = Edge), style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
fun GuideScreen(all: List<Topic>, age: Age, back: () -> Unit) {
    var open by rememberSaveable { mutableStateOf("") }
    var every by rememberSaveable { mutableStateOf(false) }
    SubPage("Is this normal?", back, art = { Teddy(64.dp, bow = Candy.sky) }) {
        item { AgeFilter(age, every) { every = it } }
        items(all.filter { every || age.months in it.minMonths..it.maxMonths }, key = { it.title }) { t ->
            Block(Modifier.animateContentSize(), color = Pastel.of(all.indexOf(t)),
                onClick = { open = if (open == t.title) "" else t.title }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Mark(t.emoji)
                    Spacer(Modifier.width(14.dp))
                    Text(t.title, style = MaterialTheme.typography.titleMedium)
                }
                if (open == t.title) {
                    t.points.forEach { Bullet(it) }
                    Spacer(Modifier.height(6.dp))
                    Eyebrow("See a doctor", MaterialTheme.colorScheme.error)
                    Text(t.doctor)
                }
            }
        }
    }
}
