package app.hashbaby

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

class Content(val foods: List<Food>, val play: List<Play>, val mistakes: List<Mistake>,
              val journey: List<Stage>, val cry: Cry, val guide: List<Topic>, val credits: List<String>)

private fun <T> JSONArray.map(f: (JSONObject) -> T) = (0 until length()).map { f(getJSONObject(it)) }
private fun JSONObject.strings(key: String) = getJSONArray(key).let { a -> (0 until a.length()).map(a::getString) }

private fun Context.json(name: String) = assets.open(name).bufferedReader().use { it.readText() }

fun loadContent(context: Context): Content {
    val root = JSONObject(context.json("content.json"))
    val cry = root.getJSONObject("cry")
    val credits = runCatching {
        JSONArray(context.json("credits.json")).map {
            "${it.getString("food")}: ${it.getString("author")}, ${it.getString("license")}\n${it.getString("page")}"
        }
    }.getOrDefault(emptyList())
    return Content(
        root.getJSONArray("foods").map {
            Food(it.getString("name"), it.getString("local"), it.getInt("minMonths"), it.getString("prep"),
                it.getString("older"), it.getString("allergen"), it.getString("choking"),
                it.getString("group"), it.getString("emoji"), it.getString("about"), it.strings("nutrients"), it.optBoolean("icmr"), it.getString("basis"), it.getString("why"))
        },
        root.getJSONArray("play").map {
            Play(it.getInt("minMonths"), it.getInt("maxMonths"), it.getString("kind"), it.getString("title"),
                it.getString("how"), it.getString("safety"))
        },
        root.getJSONArray("mistakes").map {
            Mistake(it.getString("mistake"), it.getString("why"), it.getString("fix"), it.getInt("min"), it.getInt("max"))
        },
        root.getJSONArray("journey").map {
            Stage(it.getInt("fromDay"), it.getString("whenLabel"), it.getString("title"), it.getString("intro"),
                it.strings("skills"), it.getString("feeding"), it.getString("care"), it.getString("watch"))
        },
        Cry(cry.getString("intro"),
            cry.getJSONArray("reasons").map { CryReason(it.getString("title"), it.getString("signs"), it.getString("tries")) },
            cry.strings("soothe"), cry.strings("urgent"), cry.strings("doctor"),
            cry.getString("colic"), cry.getString("parent"), cry.getString("decoding")),
        root.getJSONArray("guide").map {
            Topic(it.getString("title"), it.getString("emoji"), it.getInt("min"), it.getInt("max"),
                it.strings("points"), it.getString("doctor"))
        },
        credits)
}
