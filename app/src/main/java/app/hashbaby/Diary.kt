package app.hashbaby

import org.json.JSONArray
import org.json.JSONObject

enum class Kind(val label: String, val emoji: String) {
    Feed("Feed", "🍼"), Wet("Wet nappy", "💧"), Poo("Dirty nappy", "🧷"), Sleep("Fell asleep", "🌙"), Wake("Woke up", "☀️")
}

data class Entry(val at: Long, val kind: Kind)
/** What a parent noticed after a food. [day] is an epoch day. */
data class Reaction(val day: Long, val food: String, val note: String)
/** A weight and height reading; either one may be missing. */
data class Measure(val day: Long, val kg: Double?, val cm: Double?)

/** A typed number, or null if it is empty or outside what a child under four could be. */
fun reading(text: String, range: ClosedFloatingPointRange<Double>) =
    text.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in range }
val KG = 0.5..30.0
val CM = 25.0..125.0

/** The parent's own notes: a one-tap log and questions for the next visit. Kept on the phone only. */
data class Diary(val entries: List<Entry> = emptyList(), val questions: List<String> = emptyList(),
                 val reactions: List<Reaction> = emptyList(), val growth: List<Measure> = emptyList()) {
    /** Reaction notes and growth readings are kept until removed; only the daily log is trimmed. */
    fun react(food: String, note: String, day: Long) =
        if (note.isBlank()) this else copy(reactions = listOf(Reaction(day, food, note.trim())) + reactions)
    fun remove(reaction: Reaction) = copy(reactions = reactions - reaction)
    /** One reading a day: a second one on the same day fills in or corrects the first. */
    fun measure(day: Long, kg: Double?, cm: Double?): Diary {
        if (kg == null && cm == null) return this
        val old = growth.firstOrNull { it.day == day }
        val new = Measure(day, kg ?: old?.kg, cm ?: old?.cm)
        return copy(growth = (growth.filter { it.day != day } + new).sortedByDescending { it.day })
    }
    fun remove(measure: Measure) = copy(growth = growth - measure)

    /** Newest first; anything older than a week before [at] is dropped. */
    fun log(kind: Kind, at: Long) = copy(entries = (listOf(Entry(at, kind)) + entries).filter { at - it.at < WEEK }
        .sortedByDescending { it.at })
    fun remove(entry: Entry) = copy(entries = entries - entry)
    fun ask(question: String) = if (question.isBlank()) this else copy(questions = questions + question.trim())
    fun answered(index: Int) = copy(questions = questions.filterIndexed { i, _ -> i != index })
    fun count(kind: Kind, since: Long) = entries.count { it.kind == kind && it.at >= since }

    fun write(): String = JSONObject()
        .put("entries", JSONArray(entries.map { JSONObject().put("at", it.at).put("kind", it.kind.name) }))
        .put("questions", JSONArray(questions))
        .put("reactions", JSONArray(reactions.map { JSONObject().put("day", it.day).put("food", it.food).put("note", it.note) }))
        .put("growth", JSONArray(growth.map { JSONObject().put("day", it.day).putOpt("kg", it.kg).putOpt("cm", it.cm) }))
        .toString()

    companion object {
        const val WEEK = 7 * 24 * 60 * 60 * 1000L
        fun read(text: String?): Diary = runCatching {
            val o = JSONObject(text!!)
            val e = o.getJSONArray("entries")
            val q = o.getJSONArray("questions")
            Diary((0 until e.length()).map { e.getJSONObject(it).let { x -> Entry(x.getLong("at"), Kind.valueOf(x.getString("kind"))) } },
                (0 until q.length()).map(q::getString),
                o.optJSONArray("reactions").objects().map { Reaction(it.getLong("day"), it.getString("food"), it.getString("note")) },
                o.optJSONArray("growth").objects().map { x ->
                    Measure(x.getLong("day"), x.optDouble("kg").takeUnless(Double::isNaN), x.optDouble("cm").takeUnless(Double::isNaN))
                })
        }.getOrDefault(Diary())

        private fun JSONArray?.objects() = if (this == null) emptyList() else (0 until length()).map(::getJSONObject)
    }
}
