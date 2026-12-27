package app.hashbaby

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
private fun Stepper(label: String, value: Int, max: Int, tint: Color, modifier: Modifier, set: (Int) -> Unit) {
    val haptics = LocalHapticFeedback.current
    fun change(to: Int) {
        if (to in 0..max) { haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove); set(to) }
    }
    Column(modifier.clip(Round).background(tint).padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.titleMedium)
        Text("$value", style = MaterialTheme.typography.displayMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("−" to value - 1, "+" to value + 1).forEach { (sign, to) ->
                Button({ change(to) }, contentPadding = PaddingValues(0.dp), modifier = Modifier.size(52.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White,
                        contentColor = MaterialTheme.colorScheme.onSurface)) { Text(sign, fontSize = 24.sp) }
            }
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
    Surface(Modifier.fillMaxSize(), color = Pastel.orange, contentColor = MaterialTheme.colorScheme.onSurface) {
        Column(Modifier.safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Balloon(40.dp, Candy.coral); Teddy(150.dp, Modifier.padding(top = 24.dp)); Balloon(34.dp, Candy.sky)
            }
            Text("Little Days", style = MaterialTheme.typography.displayMedium)
            Text("Food and play, from day one to three years", textAlign = TextAlign.Center)
            Spacer(Modifier.height(18.dp))
            Surface(shape = Round, color = Color.White, shadowElevation = 2.dp) {
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("How old is your little one?", style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Stepper("months", months, MAX_MONTHS, Pastel.yellow, Modifier.weight(1f)) { months = it }
                        Stepper("days", days, 30, Pastel.blue, Modifier.weight(1f)) { days = it }
                    }
                    Spacer(Modifier.height(8.dp))
                    Text("Born on ${birth.format(DateTimeFormatter.ofPattern("d MMMM yyyy"))}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                    TextButton({ calendar = true }) { Text("Pick the birth date instead") }
                }
            }
            Spacer(Modifier.height(14.dp))
            Button({ done(birth) }, Modifier.fillMaxWidth().height(58.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Candy.coral)) {
                Text("Let's go", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(10.dp))
            Text("Stays on this phone. Born early? Ask your doctor which age to use.",
                style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.Center)
            Row(Modifier.fillMaxWidth().padding(top = 16.dp), horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom) { Blocks(78.dp); Duck(66.dp); Rings(58.dp) }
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
