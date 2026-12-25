package com.pantrixui.site.server.ios

import kotlin.math.ln

/**
 * A search by the words of a question, in English or in Turkish, as Pantrix UI iOS's own server searches.
 *
 * A word counts once, by the best text it is found in: whole, it weighs twice what the text weighs, and as the start of
 * a word once. A word that few things have says more than one that most of them do. What holds more of the question's
 * words comes before what holds fewer of them, and a text that has them side by side, `bottom sheet`, before one that
 * has them apart.
 */
internal object IosSearch {
    /**
     * A text of a thing, read once: the words of each of its phrases, a list of keywords being a phrase for each, or
     * [whole], a long text of which only the words are kept.
     */
    class Text(
        phrases: List<String>,
        private val weight: Int,
        whole: Boolean = false
    ) {
        private val phrases: List<List<String>> = if (whole) emptyList() else phrases.map(::words)

        // In order, and each word kept once for every text that has it: the documents hold a third of a million.
        private val words: Array<String> =
            (if (whole) phrases.flatMap(::words) else this.phrases.flatten()).distinct().map { it.intern() }.sorted()
                .toTypedArray()

        constructor(text: String, weight: Int, whole: Boolean = false) : this(listOf(text), weight, whole)

        fun score(word: String): Int = when {
            has(word) || (word.length >= PLURAL && word.endsWith('s') && has(word.dropLast(1))) -> weight * 2
            word.isShorterThan(START) -> 0
            isStart(word) || hasStartOf(word) -> weight
            else -> 0
        }

        private fun has(word: String): Boolean = words.binarySearch(word) >= 0

        /** Whether one of the words begins with [word]: in their order it stands where [word] itself would. */
        private fun isStart(word: String): Boolean {
            val place = words.binarySearch(word)
            return words.getOrNull(if (place < 0) -place - 1 else place)?.startsWith(word) == true
        }

        /** Whether [word] begins with one of the words that is long enough to say something by itself. */
        private fun hasStartOf(word: String): Boolean =
            (1 until word.length).map { word.substring(0, it) }.any { !it.isShorterThan(PLURAL) && has(it) }

        /** Whether this has fewer than [count] bytes: two letters of another script are as good as four of this one. */
        private fun String.isShorterThan(count: Int): Boolean = encodeToByteArray().size < count

        /** What it adds for the [asked] words side by side: all of them in it, or a keyword of several among them. */
        fun together(asked: List<String>): Int = phrases.sumOf { phrase ->
            when {
                phrase == asked -> weight * (asked.size + 1)
                asked.size > 1 && phrase.holds(asked) -> weight * 2
                phrase.size > 1 && asked.holds(phrase) -> weight * phrase.size
                else -> 0
            }
        }
    }

    /** The things a search looks through, each with its texts. */
    class Shelf<T>(
        val items: List<T>,
        texts: (T) -> List<Text>
    ) {
        private val texts = items.map(texts)

        /** What holds a word of [question], the best first; of two that hold it alike, the one the shelf has first. */
        fun find(
            question: String,
            where: (T) -> Boolean = { true }
        ): List<T> {
            val asked = words(question).filterNot { it in Empty }
            if (asked.isEmpty()) return emptyList()
            val scores = texts.map { of -> asked.map { word -> of.maxOf { it.score(word) } } }
            val rarity = asked.indices.map { word ->
                1 + ln(items.size.toDouble() / maxOf(1, scores.count { it[word] > 0 }))
            }
            return items.indices
                .filter { place -> where(items[place]) && scores[place].any { it > 0 } }
                .map { place -> place to scoreOf(place, scores[place], rarity, asked) }
                .sortedByDescending { (_, score) -> score }
                .map { (place, _) -> items[place] }
        }

        private fun scoreOf(
            place: Int,
            scores: List<Int>,
            rarity: List<Double>,
            asked: List<String>
        ): Double {
            val apart = scores.zip(rarity).fold(0.0) { sum, (score, rare) -> sum + score * rare }
            val together = texts[place].sumOf { it.together(asked) }
            return (apart + together) * scores.count { it > 0 } / asked.size
        }
    }

    /**
     * The words of [text], folded. A name is there whole and by its parts: `PantrixSnackbarState` is found by
     * `snackbar state` too.
     */
    fun words(text: String): List<String> {
        val words = mutableListOf<String>()
        val whole = StringBuilder()
        val part = StringBuilder()
        var last: Int? = null

        fun close() {
            if (whole.isEmpty()) return
            words += whole.toString()
            if (part.length < whole.length) words += part.toString()
            whole.clear()
            part.clear()
            last = null
        }

        fun keep(letter: Int) {
            if (last?.let { !Character.isUpperCase(it) } == true && Character.isUpperCase(letter)) {
                words += part.toString()
                part.clear()
            }
            fold(letter).let { whole.append(it).also { _ -> part.append(it) } }
            last = letter
        }
        text.codePoints().forEach { letter ->
            // The dot that İ leaves over an i is no letter, and ends no word.
            if (letter.isKept || letter == '+'.code) {
                keep(letter)
            } else if (letter != DOT_ABOVE) {
                close()
            }
        }
        close()
        return words
    }

    /** [name] by its letters alone, folded: `date-picker`, `Date Picker` and `DatePicker` are one. */
    fun letters(name: String): String = buildString {
        name.codePoints().filter { it.isKept }.forEach { append(fold(it)) }
    }

    /** Of [names] the ones nearest to [name], which nobody has, by their letters. */
    fun nearest(
        name: String,
        names: List<String>
    ): List<String> {
        val wanted = letters(name)
        val reach = maxOf(2, wanted.length / REACH)
        return names.map { it to distance(wanted, letters(it)) }
            .filter { (_, far) -> far <= reach }
            .sortedBy { (_, far) -> far }
            .take(NEAREST)
            .map { (near, _) -> near }
    }

    /** How many letters are put in, left out or changed between two words. */
    private fun distance(
        one: String,
        other: String
    ): Int {
        var row = List(other.length + 1) { it }
        one.forEachIndexed { index, letter ->
            val next = mutableListOf(index + 1)
            other.forEachIndexed { at, against ->
                val changed = row[at] + if (letter == against) 0 else 1
                next += minOf(changed, next[at] + 1, row[at + 1] + 1)
            }
            row = next
        }
        return row.last()
    }

    /** Whether a code point is a letter or a digit of any kind. */
    private val Int.isKept: Boolean
        get() = Character.isAlphabetic(this) || Character.getType(this).toByte() in Numbers

    /** A letter as it is typed on a keyboard without the Turkish ones, in small. */
    private fun fold(letter: Int): String = Turkish[letter] ?: Character.toString(letter).lowercase()

    /** Whether [words] stand in this side by side, in their order. */
    private fun List<String>.holds(words: List<String>): Boolean =
        words.isNotEmpty() && words.size <= size && windowed(words.size).any { it == words }

    private val Numbers = setOf(Character.DECIMAL_DIGIT_NUMBER, Character.LETTER_NUMBER, Character.OTHER_NUMBER)

    private val Turkish: Map<Int, String> = listOf(
        "çÇ" to "c",
        "ğĞ" to "g",
        "ıİîÎ" to "i",
        "öÖ" to "o",
        "şŞ" to "s",
        "üÜûÛ" to "u",
        "âÂ" to "a"
    ).flatMap { (letters, plain) -> letters.map { it.code to plain } }.toMap()

    /** The words that say nothing of what is looked for. */
    private val Empty: Set<String> = (
        "a an and are as at be by can do for from how i in is it my need of on or that the to want what when which " +
            "with bir bu da de icin ile ne nasil ve ya pantrix"
    ).split(' ').toSet()

    private const val DOT_ABOVE = 0x307

    /** A word this long that ends in `s` is looked for without it too, and one shorter than this not by its start. */
    private const val PLURAL = 4
    private const val START = 3

    /** A name is near another where a quarter of its letters differ at the most; so many of them are given. */
    private const val REACH = 4
    private const val NEAREST = 5
}
