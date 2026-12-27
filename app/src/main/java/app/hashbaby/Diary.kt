package app.hashbaby

import org.json.JSONArray
import org.json.JSONObject

enum class Kind(val label: String, val emoji: String) {
    Feed("Feed", "🍼"), Wet("Wet nappy", "💧"), Poo("Dirty nappy", "🧷"), Sleep("Fell asleep", "🌙"), Wake("Woke up", "☀️")
}

data class Entry(val at: Long, val kind: Kind)

/** The parent's own notes: a one-tap log and questions for the next visit. Kept on the phone only. */
data class Diary(val entries: List<Entry> = emptyList(), val questions: List<String> = emptyList()) {
    /** Newest first; anything older than a week before [at] is dropped. */
    fun log(kind: Kind, at: Long) = copy(entries = (listOf(Entry(at, kind)) + entries).filter { at - it.at < WEEK }
        .sortedByDescending { it.at })
    fun remove(entry: Entry) = copy(entries = entries - entry)
    fun ask(question: String) = if (question.isBlank()) this else copy(questions = questions + question.trim())
    fun answered(index: Int) = copy(questions = questions.filterIndexed { i, _ -> i != index })
    fun count(kind: Kind, since: Long) = entries.count { it.kind == kind && it.at >= since }

    fun write(): String = JSONObject()
        .put("entries", JSONArray(entries.map { JSONObject().put("at", it.at).put("kind", it.kind.name) }))
        .put("questions", JSONArray(questions)).toString()

    companion object {
        const val WEEK = 7 * 24 * 60 * 60 * 1000L
        fun read(text: String?): Diary = runCatching {
            val o = JSONObject(text!!)
            val e = o.getJSONArray("entries")
            val q = o.getJSONArray("questions")
            Diary((0 until e.length()).map { e.getJSONObject(it).let { x -> Entry(x.getLong("at"), Kind.valueOf(x.getString("kind"))) } },
                (0 until q.length()).map(q::getString))
        }.getOrDefault(Diary())
    }
}
