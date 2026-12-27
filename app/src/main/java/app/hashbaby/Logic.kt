package app.hashbaby

import java.time.LocalDate
import java.time.temporal.ChronoUnit

data class Food(val name: String, val local: String, val minMonths: Int, val prep: String,
                val older: String, val allergen: String, val choking: String,
                val group: String = "", val emoji: String = "",
                val about: String = "", val nutrients: List<String> = emptyList(),
                val icmr: Boolean = false, val basis: String = "", val why: String = "")
data class Play(val minMonths: Int, val maxMonths: Int, val kind: String, val title: String,
                val how: String, val safety: String)
data class Mistake(val mistake: String, val why: String, val fix: String,
                   val minMonths: Int = 0, val maxMonths: Int = MAX_MONTHS)
/** An "Is this normal?" topic. */
data class Topic(val title: String, val emoji: String, val minMonths: Int, val maxMonths: Int,
                 val points: List<String>, val doctor: String)

/** One stop on the birth-to-three timeline. It starts on day [fromDay] of life. */
data class Stage(val fromDay: Int, val whenLabel: String, val title: String, val intro: String,
                 val skills: List<String>, val feeding: String, val care: String, val watch: String)

data class CryReason(val title: String, val signs: String, val tries: String)
class Cry(val intro: String, val reasons: List<CryReason>, val soothe: List<String>,
          val urgent: List<String>, val doctor: List<String>, val colic: String, val parent: String, val decoding: String)

const val MAX_MONTHS = 36

/** Age as parents say it: completed months plus the days since. [totalDays] is 0 on the day of birth. */
data class Age(val months: Int, val days: Int, val totalDays: Int) {
    val label: String get() = when {
        months == 0 -> plural(days, "day")
        days == 0 -> plural(months, "month")
        else -> "${plural(months, "month")} ${plural(days, "day")}"
    }
}

private fun plural(n: Int, word: String) = if (n == 1) "1 $word" else "$n ${word}s"

fun ageOn(birth: LocalDate, today: LocalDate): Age {
    val b = if (birth.isAfter(today)) today else birth
    // Count back from today, so that this is the exact reverse of birthFor().
    var months = ChronoUnit.MONTHS.between(b, today).toInt()
    while (!today.minusMonths(months + 1L).isBefore(b)) months++
    while (months > 0 && today.minusMonths(months.toLong()).isBefore(b)) months--
    val days = ChronoUnit.DAYS.between(b, today.minusMonths(months.toLong())).toInt()
    return Age(months.coerceAtMost(MAX_MONTHS), if (months >= MAX_MONTHS) 0 else days,
        ChronoUnit.DAYS.between(b, today).toInt())
}

/** The birth date for "so many months and days old". */
fun birthFor(months: Int, days: Int, today: LocalDate): LocalDate =
    today.minusMonths(months.toLong()).minusDays(days.toLong())

/** Photo file name for a food, e.g. "Sweet potato" -> "sweet-potato". */
fun slug(name: String) = name.lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-')

/** One idea per kind; the same all day, "offset" moves to the next one. */
fun ideasFor(all: List<Play>, age: Int, day: Long, offsets: Map<String, Int>): List<Play> =
    all.filter { age in it.minMonths..it.maxMonths }
        .groupBy { it.kind }
        .map { (kind, list) -> list[((day + (offsets[kind] ?: 0)) % list.size).toInt()] }

/** Foods that have just opened up: those whose starting age is the latest one this child has reached. */
fun newFoods(all: List<Food>, months: Int): Pair<Int, List<Food>> {
    val latest = all.map { it.minMonths }.filter { it <= months }.maxOrNull() ?: return 0 to emptyList()
    return latest to all.filter { it.minMonths == latest }
}

/** How to feed at an age, from ICMR-NIN 2024 (meals, thickness) and the NHS (textures). */
data class Eating(val meals: String, val texture: String)
fun eatingAt(months: Int): Eating? = when {
    months < 6 -> null
    months < 7 -> Eating("Start with 2 or 3 teaspoons. Build up to 2 meals a day, along with breast milk.",
        "Thick and soft, mashed or pureed. Not watery.")
    months < 9 -> Eating("At least 2 meals a day, along with breast milk.",
        "Thick mashed food with some soft lumps. Soft finger foods when your baby is ready.")
    months < 12 -> Eating("At least 3 meals a day, along with breast milk.",
        "Mashed, chopped and soft finger foods.")
    else -> Eating("At least 3 meals a day. Keep breastfeeding if you can, up to 2 years.",
        "Soft family food, cut small. No added sugar before 2 years, and go very easy on salt.")
}

fun stageFor(all: List<Stage>, totalDays: Int): Stage = all.lastOrNull { totalDays >= it.fromDay } ?: all.first()

fun searchFoods(all: List<Food>, query: String): List<Food> {
    val q = query.trim()
    return all.filter {
        q.isEmpty() || it.name.contains(q, true) || it.local.contains(q, true) ||
            it.allergen.contains(q, true) || it.nutrients.any { n -> n.contains(q, true) }
    }
}
