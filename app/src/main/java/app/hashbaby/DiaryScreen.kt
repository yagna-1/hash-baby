package app.hashbaby

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val time = DateTimeFormatter.ofPattern("EEE d MMM, h:mm a")
private val date = DateTimeFormatter.ofPattern("d MMM yyyy")
fun dayText(day: Long): String = LocalDate.ofEpochDay(day).format(date)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiaryScreen(diary: Diary, today: LocalDate, change: (Diary) -> Unit, back: () -> Unit,
                now: () -> Long = System::currentTimeMillis) {
    val haptics = LocalHapticFeedback.current
    var question by rememberSaveable { mutableStateOf("") }
    var kg by rememberSaveable { mutableStateOf("") }
    var cm by rememberSaveable { mutableStateOf("") }
    val zone = ZoneId.systemDefault()
    val midnight = today.atStartOfDay(zone).toInstant().toEpochMilli()
    SubPage("Daily log", back, art = { Rattle(40.dp) }) {
        item {
            FlowRow(Modifier.padding(horizontal = Edge), horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp), maxItemsInEachRow = 2) {
                Kind.entries.forEachIndexed { i, kind ->
                    Column(Modifier.weight(1f).clip(Round).background(Pastel.of(i)).clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        change(diary.log(kind, now()))
                    }.padding(vertical = 16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(kind.emoji, style = MaterialTheme.typography.displayMedium)
                        Text(kind.label, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
        item {
            Block {
                Eyebrow("Today")
                Text("Feeds ${diary.count(Kind.Feed, midnight)}  ·  Wet ${diary.count(Kind.Wet, midnight)}  ·  Dirty ${diary.count(Kind.Poo, midnight)}",
                    style = MaterialTheme.typography.titleMedium)
                Text("Handy to show your doctor. The last 7 days stay on this phone.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        item { Section("Weight and height") }
        item {
            Block(color = Pastel.blue) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Field(kg, "Weight, kg", Modifier.weight(1f)) { kg = it }
                    Field(cm, "Height, cm", Modifier.weight(1f)) { cm = it }
                }
                val w = reading(kg, KG)
                val h = reading(cm, CM)
                if ((kg.isNotBlank() && w == null) || (cm.isNotBlank() && h == null))
                    Text("Please check the number.", color = MaterialTheme.colorScheme.error)
                Button({ change(diary.measure(today.toEpochDay(), w, h)); kg = ""; cm = "" },
                    enabled = (w != null || h != null) && (kg.isBlank() || w != null) && (cm.isBlank() || h != null)) {
                    Text("Save for today")
                }
                diary.growth.forEach { m ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(listOfNotNull(m.kg?.let { "$it kg" }, m.cm?.let { "$it cm" }).joinToString("  ·  "),
                                style = MaterialTheme.typography.titleMedium)
                            Text(dayText(m.day), style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton({ change(diary.remove(m)) }) { Icon(Icons.Filled.Close, "Remove reading") }
                    }
                }
                Text("Your doctor can tell you if growth is on track.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (diary.reactions.isNotEmpty()) {
            item { Section("Food reactions") }
            items(diary.reactions) { r ->
                Block(color = Pastel.orange) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("${r.food}  ·  ${dayText(r.day)}", style = MaterialTheme.typography.titleMedium)
                            Text(r.note)
                        }
                        IconButton({ change(diary.remove(r)) }) { Icon(Icons.Filled.Close, "Remove reaction") }
                    }
                }
            }
        }
        item { Section("Ask the doctor") }
        item {
            Row(Modifier.padding(horizontal = Edge), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(question, { question = it }, Modifier.weight(1f), placeholder = { Text("Write it before you forget") })
                TextButton({ change(diary.ask(question)); question = "" }) { Text("Add") }
            }
        }
        items(diary.questions.size) { i ->
            Block {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(diary.questions[i], Modifier.weight(1f))
                    IconButton({ change(diary.answered(i)) }) { Icon(Icons.Filled.Close, "Remove question") }
                }
            }
        }
        if (diary.entries.isNotEmpty()) item { Section("History") }
        items(diary.entries) { e ->
            Row(Modifier.fillMaxWidth().padding(start = Edge, end = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${e.kind.emoji}  ${e.kind.label}", Modifier.weight(1f))
                Text(Instant.ofEpochMilli(e.at).atZone(zone).format(time), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                IconButton({ change(diary.remove(e)) }) { Icon(Icons.Filled.Close, "Remove entry") }
            }
        }
    }
}

@Composable
private fun Field(value: String, label: String, modifier: Modifier, set: (String) -> Unit) =
    OutlinedTextField(value, { set(it.take(6)) }, modifier, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
