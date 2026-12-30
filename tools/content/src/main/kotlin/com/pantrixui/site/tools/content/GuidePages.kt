package com.pantrixui.site.tools.content

import com.pantrixui.site.core.model.GuideCatalogue
import com.pantrixui.site.core.model.GuideEntry
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.tools.content.GuideText.CODE_SPAN
import com.pantrixui.site.tools.content.GuideText.LINK
import com.pantrixui.site.tools.content.GuideText.capitalised
import com.pantrixui.site.tools.content.GuideText.collapsed
import com.pantrixui.site.tools.content.GuideText.lower
import com.pantrixui.site.tools.content.GuideText.nominal
import com.pantrixui.site.tools.content.GuideText.pieces
import com.pantrixui.site.tools.content.GuideText.plain
import com.pantrixui.site.tools.content.GuideText.symptomOf

/**
 * A library's guides as the site's guide pages, `content/<language>/docs/guides/<key>.md`, Pantrix UI Android's under
 * `content/<language>/android/` and Pantrix UI iOS's under `content/<language>/ios/`: the site's head, with the site's
 * title and a lead cut from the guide's first paragraph; numbered sections whose ids are the same in both languages;
 * headings in sentence case; tables as the site's table piece; links to the site's own guide pages; and the guide's
 * live sketch, beside its symptom or under it.
 *
 * @param library the library whose guides they are.
 * @param guides the keys of the site's guides of [library]: a link to one of them leads to its page on the site.
 */
internal class GuidePages(
    private val library: Library = Library.Multiplatform,
    private val guides: Set<String> = GuideCatalogue.of(library).map { it.key }.toSet()
) {
    /**
     * The page of the guide [key] in [language].
     *
     * @param text the guide in [language], as the library's documents hold it.
     * @param english the guide in English, whose numbered headings name the sections' ids in both languages.
     * @param title what the site calls the guide in [language].
     */
    fun page(
        key: String,
        language: Language,
        text: String,
        english: String,
        title: String
    ): String = collapsed(withSketch(key, converted(key, language, text, headingsOf(english), title), language))

    /** The guide's text in the site's pieces, without its sketch. */
    private fun converted(
        key: String,
        language: Language,
        text: String,
        englishHeadings: List<String>,
        title: String
    ): String {
        val lines = text.split("\n")
        val rest = withoutDividers(withoutPicture(lines.drop(lines.indexOfFirst { it.startsWith("# ") } + 1)))
            .filterNot { OTHER_LANGUAGE.containsMatchIn(it) || BYLINE.containsMatchIn(it) }
            .dropWhile { it.isBlank() }
        val first = rest.takeWhile { it.isNotBlank() }.map { it.trim() }
        val description = leadOf(first.joinToString(" "), language, key)
        val out = mutableListOf("---", "title: $title", "description: $description", "---")
        val used = mutableSetOf<String>()
        var inCode = false
        var section = 0
        var table = false
        for (line in rest.drop(first.size)) {
            if (line.startsWith(FENCE) || inCode) {
                if (line.startsWith(FENCE)) inCode = !inCode
                out += line
                continue
            }
            val row = line.startsWith("|")
            if (row != table) {
                out += if (row) ":::table" else ":::"
                table = row
            }
            val numbered = SECTION.matchEntire(line)
            val heading = SUBHEADING.matchEntire(line)
            out += when {
                numbered != null -> {
                    val (number, words) = numbered.destructured
                    val english = englishHeadings[section++]
                    val toc = shortToc(number, english, language)?.let { " toc=\"$it\"" }.orEmpty()
                    "## $number. ${headingOf(words.trim(), language)} {#${sectionId(english, used)}$toc}"
                }

                heading != null -> {
                    "${heading.groupValues[1]} ${headingOf(heading.groupValues[2].trim(), language)}"
                }

                else -> {
                    links(line, language)
                }
            }
        }
        if (table) out += ":::"
        return collapsed(out.joinToString("\n").trimEnd() + "\n")
    }

    /** The page's lead, from the guide's [first] paragraph: Pantrix UI iOS's guides write theirs to be read alone. */
    private fun leadOf(
        first: String,
        language: Language,
        key: String
    ): String = if (library == Library.Ios) {
        wholeLead(first)
    } else {
        lead(plain(first), language, key, library).replace("yazıldıklarını", "yazıldıkları")
    }

    /** [words], a heading, as the site writes one: Pantrix UI iOS's guides write theirs in sentence case already. */
    private fun headingOf(
        words: String,
        language: Language
    ): String = if (library == Library.Ios) words else sentence(words, language)

    /**
     * [lines] without a picture of the guide's own and the paragraph after it, which says what file it is made from:
     * the library's documents hold their text alone, so the site has no picture to show, and its live sketch stands
     * in its place.
     */
    private fun withoutPicture(lines: List<String>): List<String> {
        val picture = lines.indexOfFirst { PICTURE.matches(it) }
        if (picture < 0) return lines
        val after = lines.drop(picture + 1).dropWhile { it.isBlank() }.dropWhile { it.isNotBlank() }
        return lines.take(picture) + after.dropWhile { it.isBlank() }
    }

    /** [lines] without the lines a guide draws between its sections: the site sets them apart by their headings. */
    private fun withoutDividers(lines: List<String>): List<String> {
        var inCode = false
        return lines.filter { line ->
            if (line.startsWith(FENCE)) inCode = !inCode
            inCode || line != DIVIDER
        }
    }

    /**
     * [text] with the guide's sketch: a phone's beside the first section's symptom, in an `:::aside`; a window's, or
     * any where the section has no symptom, as a `:::sketch` under it.
     */
    private fun withSketch(
        key: String,
        text: String,
        language: Language
    ): String {
        val lines = text.split("\n")
        val first = lines.indexOfFirst { it.startsWith("## 1.") }
        val end = (first + 1 until lines.size).firstOrNull { lines[it].startsWith("## ") } ?: lines.size
        val symptom = (first until end).firstOrNull { lines[it].trim() == symptomOf(language) }
        val placed = if (symptom != null) {
            var after = (symptom + 1 until end).firstOrNull { lines[it].startsWith("### ") } ?: end
            while (after > symptom && lines[after - 1].isBlank()) after--
            if (key in PHONE_SKETCHES) {
                lines.take(symptom) + ":::aside $key" + lines.subList(symptom, after) + ":::" + lines.drop(after)
            } else {
                lines.take(after) + listOf("", ":::sketch $key", ":::") + lines.drop(after)
            }
        } else {
            var at = end
            while (at > first && lines[at - 1].isBlank()) at--
            lines.take(at) + listOf("", ":::sketch $key", ":::") + lines.drop(at)
        }
        return placed.joinToString("\n")
    }

    /**
     * [line] with its links led to the site: a guide's to its page, an address as it is, a section's to its text. A
     * link whose words are code is one too; a link written inside code is code, and stays as it is. A link that calls a
     * guide by its file, or by its key, is given the title the site calls it by in [language].
     */
    private fun links(
        line: String,
        language: Language
    ): String = pieces(line, LINK_OR_CODE).joinToString("") { (part, matched) ->
        val link = if (matched) LINK.matchEntire(part) else null
        if (link == null) {
            part.replace(CUT_ADDRESS, "…")
        } else {
            val (words, target) = link.destructured
            targetOf(target)?.let { "[${titleOf(words, it, language) ?: words}]($it)" } ?: words
        }
    }

    /**
     * The site's title of the guide at [address], where [words] are its file's name, `MODAL_GUIDE.en.md`, or its key
     * where the library's guides call one another by it.
     */
    private fun titleOf(
        words: String,
        address: String,
        language: Language
    ): String? = GuideCatalogue.of(library)
        .firstOrNull { address == "/docs/guides/${it.key}" && (GUIDE_FILE.matches(words) || it.isCalledBy(words)) }
        ?.title
        ?.of(language)

    /**
     * Where a link of a guide leads on the site, or null where it is left as its text: a link within the guide, and
     * one to a file of the library's repository that the site holds no copy of while the repository is private. Pantrix
     * UI Android's repository is open, and a link to one of its files is one address as any other.
     */
    private fun targetOf(target: String): String? = when {
        target.startsWith(REPOSITORY_FILE) -> {
            val path = target.removePrefix(REPOSITORY_FILE)
            SITE_COPIES[path.substringBefore('#')] ?: target.takeIf { LibraryFacts.REPOSITORY_IS_OPEN }
        }

        "://" in target -> {
            target
        }

        target.startsWith("#") -> {
            null
        }

        else -> {
            val guide = GUIDE_LINK.find(target.substringBefore('#'))?.groupValues?.get(1)
            require(guide != null && guide in guides) { "A guide's link leads nowhere on the site: $target" }
            // A link of the site names no language: the site keeps the one it is read in.
            "/docs/guides/$guide"
        }
    }

    companion object {
        /** What the documents of Pantrix UI iOS write for `[a link](…)`, a link with its address left out, in code. */
        internal const val CUT_ADDRESS = "${LibraryFacts.IOS_REPOSITORY}/blob/main/docs/guides/…"

        /** The guides whose sketch is a phone's, which stands beside the symptom; the others' are windows or wider. */
        val PHONE_SKETCHES = setOf(
            "clipboard",
            "date-time",
            "diagnostics",
            "files",
            "keyboard-dismissal",
            "language",
            "modal",
            "number-format",
            "number-keyboard",
            "previews",
            "scroll-padding",
            "semantics-tree",
            "sharing",
            "system-bars",
            "testing",
            "text-order"
        )

        /** The numbered headings of [english], the guide in English, in their order. */
        fun headingsOf(english: String): List<String> =
            english.split("\n").mapNotNull { SECTION.matchEntire(it)?.groupValues?.get(2)?.trim() }

        /**
         * [text], a heading, in sentence case: its first word and its names keep their capitals, the rest are small.
         * A heading's number is not its first word, and code keeps its case.
         */
        fun sentence(
            text: String,
            language: Language
        ): String {
            val out = StringBuilder()
            var first = true
            pieces(text, CODE_SPAN).forEach { (part, code) ->
                if (code) {
                    out.append(part)
                    first = false
                    return@forEach
                }
                pieces(part, SPACE).forEach { (word, space) ->
                    // A name keeps its capitals with an ending on it too: `Kotlin's`, `Android'in`.
                    val bare = word.trim { it in BARE_EDGES }.substringBefore('\'')
                    out.append(
                        when {
                            space || word.isEmpty() -> word
                            first && NUMBER.matches(word) -> word
                            first -> word.also { first = false }
                            bare in KEEP || (bare.length > 1 && bare.uppercase() == bare) -> word
                            CAMEL.containsMatchIn(bare) -> word
                            else -> lower(word, language)
                        }
                    )
                }
            }
            return out.toString()
        }

        /** The id of a section, from its English heading: the same in both languages, and once in a page. */
        fun sectionId(
            english: String,
            used: MutableSet<String>
        ): String {
            val heading = english.lowercase()
            val id = when {
                heading == "the problem" -> "problem"
                heading.startsWith("the solution") || heading == "the fix" -> "fix"
                heading == "with pantrix" -> "with"
                heading.startsWith("without") -> "without"
                "not do" in heading -> "limits"
                heading == "testing" || heading == "tests" -> "testing"
                heading == "pitfalls" -> "pitfalls"
                heading == "verification" || "verified" in heading -> "verification"
                "repository" in heading -> "repository"
                "left open" in heading -> "open"
                heading.startsWith("what holds") -> "verification"
                else -> heading.replace("`", "").replace(NOT_ID, "-").trim('-')
            }
            var unique = id
            var n = 2
            while (unique in used) unique = "$id-${n++}"
            used += unique
            return unique
        }

        /** A shorter name in the list beside the page, for the headings that are long in every guide. */
        private fun shortToc(
            number: String,
            english: String,
            language: Language
        ): String? {
            val heading = english.lowercase()
            val words = when {
                "not do" in heading -> if (language == Language.English) "What it does not do" else "Yapmadıkları"
                "repository" in heading -> if (language == Language.English) "In the repository" else "Depoda"
                else -> return null
            }
            return "$number. $words"
        }

        /** The guide's first paragraph as the site's lead: what it answers, then whose problem it is, and no more. */
        private fun lead(
            text: String,
            language: Language,
            key: String,
            library: Library
        ): String {
            LEADS.getValue(library)[key to language]?.let { return it }
            val found = SENTENCE_END.split(text).map { it.trim() }.filter { it.isNotEmpty() }
            var first = found.first()
            val whose: String
            if (language == Language.English) {
                OPENINGS.firstOrNull { first.startsWith(it) }?.let { first = first.removePrefix(it).capitalised() }
                whose = "The problem is not Pantrix"
            } else {
                TURKISH_OPENING.matchEntire(first)?.let { first = (nominal(it.groupValues[1]) + ".").capitalised() }
                whose = "Sorun Pantrix"
            }
            return (listOf(first) + found.drop(1).take(1).filter { it.startsWith(whose) }).joinToString(" ")
        }

        /**
         * The first paragraph of a guide of Pantrix UI iOS, which says what the guide is about and what it answers,
         * without a sentence that leads to another guide: a lead has no links.
         */
        private fun wholeLead(text: String): String =
            SENTENCE_END.split(text).filterNot { LINK.containsMatchIn(it) }.joinToString(" ") { plain(it.trim()) }

        /** The words that keep their capitals inside a heading: names, and words that are capitals throughout. */
        private val KEEP = (
            "Pantrix Compose Multiplatform Android iOS JVM Wasm JS MCP Material Kotlin Maestro Gradle Kotlinter " +
                "Roborazzi Kover PNG SVG PDF API UI Cmd Ctrl Apple Chrome Skia Skiko AWT Robolectric Claude Copilot " +
                "Turkish Cursor Unicode ICU CLDR GitHub Xcode macOS Windows Linux Web " +
                "Detekt MVI SDK URL HTML CSS WCAG Safari Firefox Figma iPhone iPad Mac RTL LTR II III I"
        ).split(" ").toSet()

        /** Leads that the rules above do not cut well, written by hand. */
        private val MULTIPLATFORM_LEADS = mapOf(
            ("adaptive-rules" to Language.English) to
                "The rules by which an interface written with Pantrix fits its window: what to look at while writing " +
                "a screen or a component, what changes and what stays, and what the library does today.",
            ("adaptive-rules" to Language.Turkish) to
                "Pantrix ile yazılan bir arayüzün pencereye nasıl uyacağının kuralları: bir ekran ya da bileşen " +
                "yazarken neye bakılır, ne değişir, ne aynı kalır ve kütüphanenin bugün ne yaptığı.",
            ("adaptive-usage" to Language.English) to
                "Which window helper to use, and how, while writing a screen or a component, worked through three " +
                "sample cases.",
            ("adaptive" to Language.Turkish) to
                "PantrixTheme'in içeriğine verdiği pencere bilgisi: ne olduğu, nereden geldiği, nasıl okunduğu ve " +
                "testte nasıl sabitlendiği.",
            ("ai" to Language.Turkish) to
                "Kodlama asistanlarının (Claude, Copilot, Cursor…) Pantrix'i tahminle değil kütüphanenin kendi " +
                "kaynaklarından öğrenmesi için yazılan belgeler.",
            ("chart-export" to Language.Turkish) to
                "Bir Pantrix grafiğinin PNG, SVG ve PDF olarak nasıl dışa aktarıldığı, kütüphanenin neyi yapıp neyi " +
                "uygulamaya bıraktığı, üretilen dosyanın kullanıcıya her platformda nasıl ulaştırılacağı ve üç dosya " +
                "türünün sınırları.",
            ("detekt" to Language.Turkish) to
                "Projede detekt'in neyi denetlediği, nerede çalıştığı, projenin kendi kuralları, bir bulgunun nasıl " +
                "ele alındığı ve Pantrix UI'ı kullanan bir uygulamanın bu kuralları nasıl açacağı.",
            ("material3" to Language.Turkish) to
                "Material 3 kullanan bir uygulamanın Pantrix'e nasıl geçebileceği ya da ikisini bir arada nasıl " +
                "kullanabileceği: iki temanın aynı renkleri, yazıları ve şekilleri konuşması. Sorun Pantrix'e özgü " +
                "değildir.",
            ("web-fonts" to Language.Turkish) to
                "Compose Multiplatform'un web hedefinde bir uygulamanın kendi yazı tipinin neden bir an geç geldiği, " +
                "bunu nasıl ölçtüğümüz ve nasıl giderdiğimiz. Sorun Pantrix'e özgü değildir: web hedefi olan ve " +
                "kendi font dosyasını kullanan her Compose Multiplatform projesinde aynı şekilde görülür."
        )

        /** The same of Pantrix UI Android's guides. */
        private val ANDROID_LEADS = mapOf(
            ("adaptive-rules" to Language.Turkish) to
                "Pantrix UI Android ile yazılan bir arayüzün pencereye nasıl uyacağının kuralları: bir ekran ya da " +
                "bileşen yazarken neye bakılır, ne değişir, ne aynı kalır.",
            ("adaptive-usage" to Language.English) to
                "Which window helper to use, and how, while writing a screen or a component, worked through three " +
                "sample cases.",
            ("adaptive" to Language.Turkish) to
                "PantrixTheme'in içeriğine verdiği pencere bilgisi: ne olduğu, nereden geldiği, nasıl okunduğu ve " +
                "testte nasıl sabitlendiği.",
            ("ai" to Language.Turkish) to
                "Kodlama asistanlarının (Claude, Copilot, Cursor…) Pantrix UI Android'i tahminle değil kütüphanenin " +
                "kendi kaynaklarından öğrenmesi için yazılan belgeler.",
            ("chart-export" to Language.Turkish) to
                "Bir Pantrix grafiğinin PNG, SVG ve PDF olarak nasıl dışa aktarıldığı, kütüphanenin neyi yapıp neyi " +
                "uygulamaya bıraktığı, üretilen dosyanın kullanıcıya Android'de nasıl ulaştırılacağı ve üç dosya " +
                "türünün sınırları.",
            ("detekt" to Language.Turkish) to
                "Projede detekt'in neyi denetlediği, nerede çalıştığı, projenin kendi kuralları, bir bulgunun nasıl " +
                "ele alındığı ve Pantrix UI'ı kullanan bir uygulamanın bu kuralları nasıl açacağı.",
            ("files" to Language.Turkish) to
                "Jetpack Compose'da kullanıcının uygulamaya bir dosya vermesinin (sistemin seçicisinde seçerek ya da " +
                "bir alanın üstüne sürükleyip bırakarak) neden tek bir çağrıdan fazlasını istediği, kütüphanenin " +
                "bunun için ne verdiği, dosyanın nasıl okunduğu ve test edildiği; uygulamanın yaptığı bir dosyanın " +
                "kullanıcıya nasıl kaydettirildiği. Sorun Pantrix'e özgü değildir: kullanıcısından dosya alan ya da " +
                "ona dosya veren her Jetpack Compose uygulamasında aynı biçimde görünür.",
            ("language" to Language.Turkish) to
                "Okurunun dilini uygulamanın içinde seçtiği bir Android uygulamasında bileşenler seçilen dile " +
                "geçerken uygulamanın kendi sözlerinin neden cihazın dilinde kaldığı ve onları da geçirmenin iki " +
                "yolu. Sorun Pantrix'e özgü değildir: sözleri Android'in metin kaynaklarındayken temasına kendi bir " +
                "dil veren her Jetpack Compose uygulamasında aynı biçimde görülür.",
            ("material3" to Language.Turkish) to
                "Material 3 kullanan bir uygulamanın Pantrix'e nasıl geçebileceği ya da ikisini bir arada nasıl " +
                "kullanabileceği: iki temanın aynı renkleri, yazıları ve şekilleri konuşması. Sorun Pantrix'e özgü " +
                "değildir."
        )

        private val LEADS =
            mapOf(Library.Multiplatform to MULTIPLATFORM_LEADS, Library.Android to ANDROID_LEADS)

        private val OPENINGS = listOf("This document explains ", "This document describes ", "This document says ")
        private const val FENCE = "```"
        private const val BARE_EDGES = "():?,.!\"“”"
        private val OTHER_LANGUAGE = Regex("^(Türkçesi|English):")

        /** The line under a guide's title that says what it is for and its day: `**Compose Multiplatform** · …`. */
        private val BYLINE = Regex("""^\*\*(Compose Multiplatform|Jetpack Compose)\*\* · """)

        /** A picture on a line of its own, of the guide's own folder. */
        private val PICTURE = Regex("""!\[[^]]*]\((?!\w+://)[^)]+\)""")
        private const val DIVIDER = "---"
        private val SECTION = Regex("""## (\d+)\.\s+(.*)""")
        private val SUBHEADING = Regex("""(###+) (.*)""")
        private val GUIDE_FILE = Regex("""[A-Z0-9_]+_GUIDE(\.en)?\.md""")

        /** A link to a guide: by its folder, or beside the one it stands in. */
        private val GUIDE_LINK = Regex("""(?:^|(?:^|/)guides/|^\./)([a-z0-9-]+)\.md$""")

        /** A link or a span of code, whichever starts first: a link inside code is the code's. */
        private val LINK_OR_CODE = Regex("${LINK.pattern}|${CODE_SPAN.pattern}")

        /** Where a link to a file of the library's repository starts: the file's path in it follows. */
        private const val REPOSITORY_FILE = "${LibraryFacts.REPOSITORY}/blob/main/"

        /**
         * The repository's files the site holds a copy of, by their paths in it, and the page of the site that shows
         * each: a guide's link to one of them leads there, whether the repository is open or not. The copies are taken
         * by hand: when one of these files changes in the library, its page is written again.
         */
        val SITE_COPIES = mapOf(
            "config/detekt/detekt.yml" to "/docs/detekt-settings#detekt-yml",
            "config/detekt/demo.yml" to "/docs/detekt-settings#demo-yml"
        )
        private val SPACE = Regex("""(?U)\s+""")
        private val NUMBER = Regex("""\d+(\.\d+)*\.?""")
        private val CAMEL = Regex("[a-zçğıöşü][A-Z]")
        private val NOT_ID = Regex("[^a-z0-9]+")
        private val SENTENCE_END = Regex("""(?U)(?<=[.!?])\s+(?=[A-ZÇĞİÖŞÜ0-9])""")
        private val TURKISH_OPENING = Regex("""Bu belge,? (.*?)( açıklar| anlatır| söyler)\.""")
    }
}

/** Whether [words] call this guide by its key, as Pantrix UI iOS's guides call one another. */
private fun GuideEntry.isCalledBy(words: String): Boolean = library == Library.Ios && words == key
