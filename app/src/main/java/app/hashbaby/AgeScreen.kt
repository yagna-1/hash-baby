package app.hashbaby

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
private fun Stepper(label: String, value: Int, max: Int, set: (Int) -> Unit) {
    val haptics = LocalHapticFeedback.current
    fun change(to: Int) {
        if (to in 0..max) { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); set(to) }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$value", style = MaterialTheme.typography.displayMedium, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.titleMedium)
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalButton({ change(value - 1) }, contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(52.dp)) { Text("−", fontSize = 24.sp) }
            FilledTonalButton({ change(value + 1) }, contentPadding = PaddingValues(0.dp),
                modifier = Modifier.size(52.dp)) { Text("+", fontSize = 24.sp) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgeScreen(now: Age, known: Boolean, today: LocalDate, done: (LocalDate) -> Unit) {
    var months by rememberSaveable { mutableStateOf(if (known) now.months else 6) }
    var days by rememberSaveable { mutableStateOf(if (known) now.days else 0) }
    var calendar by rememberSaveable { mutableStateOf(false) }
    val birth = birthFor(months, days, today)
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(24.dp))
            Box(Modifier.size(112.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center) { Text("🧸", fontSize = 54.sp) }
            Spacer(Modifier.height(24.dp))
            Text("How old is your little one?", style = MaterialTheme.typography.headlineLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(32.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Stepper("months", months, MAX_MONTHS) { months = it }
                Stepper("days", days, 30) { days = it }
            }
            Spacer(Modifier.height(24.dp))
            Text("Born on ${birth.format(DateTimeFormatter.ofPattern("d MMMM yyyy"))}",
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton({ calendar = true }) { Text("Pick the birth date instead") }
            Text("Stays on this phone. Born early? Ask your doctor which age to use.",
                style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(32.dp))
            Button({ done(birth) }, Modifier.fillMaxWidth().height(56.dp)) { Text("Continue") }
        }
    }
    if (calendar) {
        val picker = rememberDatePickerState(initialSelectedDateMillis = birth.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli())
        DatePickerDialog(onDismissRequest = { calendar = false }, confirmButton = {
            TextButton({
                picker.selectedDateMillis?.let {
                    val age = ageOn(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate(), today)
                    months = age.months; days = age.days
                }
                calendar = false
            }) { Text("Use this date") }
        }) { DatePicker(picker) }
    }
}
