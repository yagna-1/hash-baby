package app.hashbaby

data class Food(val name: String, val local: String, val minMonths: Int, val prep: String,
                val older: String, val allergen: String, val choking: String,
                val group: String = "", val emoji: String = "")
data class Play(val minMonths: Int, val maxMonths: Int, val kind: String, val title: String,
                val how: String, val safety: String)

data class Mistake(val mistake: String, val why: String, val fix: String)

const val MAX_MONTHS = 36

fun monthIndex(year: Int, month: Int) = year * 12 + month - 1

fun ageMonths(birth: Int, now: Int) = (now - birth).coerceIn(0, MAX_MONTHS)

/** Photo file name for a food, e.g. "Sweet potato" -> "sweet-potato". */
fun slug(name: String) = name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

/** One idea per kind; the same all day, "offset" moves to the next one. */
fun ideasFor(all: List<Play>, age: Int, day: Long, offsets: Map<String, Int>): List<Play> =
    all.filter { age in it.minMonths..it.maxMonths }
        .groupBy { it.kind }
        .map { (kind, list) -> list[((day + (offsets[kind] ?: 0)) % list.size).toInt()] }

fun searchFoods(all: List<Food>, query: String): List<Food> {
    val q = query.trim()
    return all.filter {
        q.isEmpty() || it.name.contains(q, true) || it.local.contains(q, true) || it.allergen.contains(q, true)
    }
}
