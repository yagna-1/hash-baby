package app.hashbaby

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class Content(val foods: List<Food>, val play: List<Play>, val mistakes: List<Mistake>)

private fun <T> JSONArray.map(f: (JSONObject) -> T) = (0 until length()).map { f(getJSONObject(it)) }

private fun load(context: Context): Content {
    val root = JSONObject(context.assets.open("content.json").bufferedReader().use { it.readText() })
    return Content(
        root.getJSONArray("foods").map {
            Food(it.getString("name"), it.getString("local"), it.getInt("minMonths"), it.getString("prep"),
                it.getString("older"), it.getString("allergen"), it.getString("choking"),
                it.getString("group"), it.getString("emoji"))
        },
        root.getJSONArray("play").map {
            Play(it.getInt("minMonths"), it.getInt("maxMonths"), it.getString("kind"), it.getString("title"),
                it.getString("how"), it.getString("safety"))
        },
        root.getJSONArray("mistakes").map {
            Mistake(it.getString("mistake"), it.getString("why"), it.getString("fix"))
        })
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val content = load(this)
        val prefs = getSharedPreferences("child", MODE_PRIVATE)
        val today = LocalDate.now()
        val now = monthIndex(today.year, today.monthValue)
        val saved = if (prefs.contains("birth")) ageMonths(prefs.getInt("birth", now), now) else null
        setContent {
            HashBabyTheme {
                App(content, saved, today.toEpochDay()) { age ->
                    prefs.edit().putInt("birth", now - age).apply()
                }
            }
        }
    }
}
