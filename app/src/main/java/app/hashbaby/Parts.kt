package app.hashbaby

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp


val Round = RoundedCornerShape(24.dp)
val Edge = 20.dp

/** A scrolling screen with even margins. */
@Composable
fun Page(content: LazyListScope.() -> Unit) = Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(top = 16.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
}

/** A full screen opened on top of the tabs, with a back button. */
@Composable
fun SubPage(title: String, back: () -> Unit, art: @Composable () -> Unit = {}, content: LazyListScope.() -> Unit) =
    Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        LazyColumn(Modifier.fillMaxSize().safeDrawingPadding(), contentPadding = PaddingValues(top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { FilledIconButton(back, Modifier.padding(start = 14.dp),
                colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White,
                    contentColor = MaterialTheme.colorScheme.onSurface)) { Icon(Icons.Filled.ArrowBack, "Back") } }
            item { Header(title, art = art) }
            content()
        }
    }

@Composable
fun Heading(text: String, sub: String = "") = Column(Modifier.padding(horizontal = Edge)) {
    Text(text, style = MaterialTheme.typography.headlineLarge)
    if (sub.isNotEmpty()) Text(sub, Modifier.padding(top = 4.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
}

/** A page title with a toy beside it. */
@Composable
fun Header(text: String, sub: String = "", art: @Composable () -> Unit = {}) =
    Row(Modifier.fillMaxWidth().padding(end = Edge), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.weight(1f)) { Heading(text, sub) }
        art()
    }

@Composable
fun Section(text: String) = Text(text, Modifier.padding(start = Edge, end = Edge, top = 12.dp),
    style = MaterialTheme.typography.titleLarge)

@Composable
fun Eyebrow(text: String, color: Color = MaterialTheme.colorScheme.secondary) =
    Text(text.uppercase(), style = MaterialTheme.typography.labelSmall, color = color)

@Composable
fun Block(modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.surfaceContainer,
          onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) =
    Surface(modifier.fillMaxWidth().padding(horizontal = Edge), shape = Round, color = color,
        contentColor = if (color == MaterialTheme.colorScheme.errorContainer) MaterialTheme.colorScheme.onErrorContainer
            else MaterialTheme.colorScheme.onSurface,
        shadowElevation = if (color == MaterialTheme.colorScheme.surfaceContainer) 2.dp else 0.dp) {
        Column((if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier).fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp), content = content)
    }

@Composable
fun Chip(text: String, color: Color = MaterialTheme.colorScheme.primaryContainer,
         ink: Color = MaterialTheme.colorScheme.onPrimaryContainer) =
    Text(text, Modifier.clip(CircleShape).background(color).padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelMedium, color = ink, maxLines = 1)

@Composable
fun Bullet(text: String, color: Color = MaterialTheme.colorScheme.secondary) = Row {
    Box(Modifier.padding(top = 9.dp).size(7.dp).clip(CircleShape).background(color))
    Spacer(Modifier.width(10.dp))
    Text(text, Modifier.weight(1f, fill = false))
}

@Composable
fun Mark(emoji: String, color: Color = Color.White) =
    Box(Modifier.size(44.dp).clip(CircleShape).background(color), contentAlignment = Alignment.Center) {
        Text(emoji, style = MaterialTheme.typography.titleLarge)
    }

fun playMark(kind: String) = when (kind) { "Senses" -> "✋"; "Movement" -> "🤸"; "Thinking" -> "🧩"; else -> "💬" }

/** "For my age" is the default; "All ages" keeps everything within reach. */
@Composable
fun AgeFilter(age: Age, all: Boolean, set: (Boolean) -> Unit) =
    Row(Modifier.padding(horizontal = Edge), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(!all, { set(false) }, { Text("For ${age.label}") }, shape = CircleShape)
        FilterChip(all, { set(true) }, { Text("All ages") }, shape = CircleShape)
    }
