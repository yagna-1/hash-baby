package app.hashbaby

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import java.time.LocalDate

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The look is always light, so ask for dark status and navigation icons even in night mode.
        enableEdgeToEdge(SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT))
        val content = loadContent(this)
        val prefs = getSharedPreferences("child", Context.MODE_PRIVATE)
        val saved = if (prefs.contains("birthDay")) LocalDate.ofEpochDay(prefs.getLong("birthDay", 0)) else null
        setContent {
            LittleTheme {
                App(content, saved, LocalDate.now(),
                    savedTried = prefs.getStringSet("tried", emptySet()).orEmpty().toSet(),
                    saveTried = { prefs.edit().putStringSet("tried", it).apply() },
                    savedDiary = Diary.read(prefs.getString("diary", null)),
                    saveDiary = { prefs.edit().putString("diary", it.write()).apply() }) { prefs.edit().putLong("birthDay", it.toEpochDay()).apply() }
            }
        }
    }
}
