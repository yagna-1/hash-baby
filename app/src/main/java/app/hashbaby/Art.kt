package app.hashbaby

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.TextUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val cache = LruCache<String, ImageBitmap>(48)

/** Screenshot tests set this so that photos are on screen in the first frame. */
var loadPhotosAtOnce = false

private fun decode(context: Context, key: String): ImageBitmap? = runCatching {
    context.assets.open("photos/$key.jpg").use { BitmapFactory.decodeStream(it).asImageBitmap() }
}.getOrNull()?.also { cache.put(key, it) }

private fun tint(group: String): List<Color> = when (group) {
    "Grains" -> listOf(Color(0xFFFFF0CC), Color(0xFFF6D58E))
    "Vegetables" -> listOf(Color(0xFFE3F3D6), Color(0xFFB9DDA0))
    "Fruits" -> listOf(Color(0xFFFFE4D6), Color(0xFFFFBFA3))
    "Pulses" -> listOf(Color(0xFFF6E7D3), Color(0xFFE3C29A))
    "Dairy" -> listOf(Color(0xFFE6F0FB), Color(0xFFBDD6F2))
    "Nuts & seeds" -> listOf(Color(0xFFF3E2CF), Color(0xFFD9B48C))
    "Dishes" -> listOf(Pastel.yellow, Pastel.orange)
    "Protein" -> listOf(Color(0xFFFBE3E6), Color(0xFFF0B6BE))
    else -> listOf(Color(0xFFEFE6DC), Color(0xFFD5C2AA))
}

/** The food's photo from assets, with a tinted tile while loading or if there is none. */
@Composable
fun FoodArt(food: Food, emojiSize: TextUnit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val key = slug(food.name)
    val photo by produceState(cache.get(key) ?: if (loadPhotosAtOnce) decode(context, key) else null, key) {
        if (value == null) value = withContext(Dispatchers.IO) { decode(context, key) }
    }
    Box(modifier.background(Brush.linearGradient(tint(food.group))), contentAlignment = Alignment.Center) {
        val image = photo
        if (image != null) Image(image, food.name, Modifier.matchParentSize(), contentScale = ContentScale.Crop)
        else Text(food.emoji, fontSize = emojiSize)
    }
}
