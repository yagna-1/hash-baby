package app.hashbaby

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.unit.dp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val time = DateTimeFormatter.ofPattern("EEE d MMM, h:mm a")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DiaryScreen(diary: Diary, today: LocalDate, change: (Diary) -> Unit, back: () -> Unit,
                now: () -> Long = System::currentTimeMillis) {
    val haptics = LocalHapticFeedback.current
    var question by rememberSaveable { mutableStateOf("") }
    val zone = ZoneId.systemDefault()
    val midnight = today.atStartOfDay(zone).toInstant().toEpochMilli()
    SubPage("Daily log", back) {
        item {
            FlowRow(Modifier.padding(horizontal = Edge), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Kind.entries.forEach {
                    FilledTonalButton({
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        change(diary.log(it, now()))
                    }) { Text("${it.emoji}  ${it.label}") }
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
