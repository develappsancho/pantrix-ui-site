package com.pantrixui.site.tools.content

import com.pantrixui.site.core.model.Block
import com.pantrixui.site.core.model.ChangeEntry
import com.pantrixui.site.core.model.ChangeGroup
import com.pantrixui.site.core.model.ChangeKind
import com.pantrixui.site.core.model.ChangeSection
import com.pantrixui.site.core.model.Changelog
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Release
import com.pantrixui.site.core.model.Span

/**
 * The library's changelog as the site's [Changelog], from its document in Keep a Changelog's form: a title, a line
 * to the other language, a first paragraph, then a `## [version]` heading for each version, `###` for each kind of
 * change, `####` for each module, the names it is published under, and a list of lines under it, each with a bold
 * lead.
 *
 * The modules are named in the changelog's language; a module's key comes from the English changelog, which [english]
 * gives the Turkish one: the two have the same headings in the same order. A module that names no artifact of its own
 * takes the English one's.
 *
 * @param language the language the changelog is written in.
 * @param english the English changelog, read first, for the Turkish one; null for the English one itself.
 */
internal class ChangelogReader(
    private val language: Language,
    private val english: Changelog? = null
) {
    /** The changelog [source] says. A version still to come with nothing in it yet is none. */
    fun read(source: String): Changelog {
        val lines = source.trimEnd().lines()
        val title = lines.first { it.startsWith("# ") }.removePrefix("# ").trim()
        val head = lines.drop(lines.indexOfFirst { it.startsWith("# ") } + 1)
            .dropWhile { it.isBlank() || it.startsWith(OTHER_LANGUAGE.getValue(language)) }
        val description = MarkdownBlocks.spans(head.takeWhile { it.isNotBlank() }.joinToString(" ") { it.trim() })
        val releases = cut(head, "## ").filterNot { (heading, body) ->
            heading.substringAfter('[').substringBefore(']') in UNRELEASED && body.all { it.isBlank() }
        }.mapIndexed { index, (heading, body) ->
            release(heading, body, english?.releases?.getOrNull(index))
        }
        return Changelog(language, title, description, releases, source.trim())
    }

    private fun release(
        heading: String,
        body: List<String>,
        twin: Release?
    ): Release {
        val name = heading.substringAfter('[').substringBefore(']')
        val date = heading.substringAfter("] - ", missingDelimiterValue = "").trim().ifEmpty { null }
        val introLines = body.takeWhile { !it.startsWith("### ") }
        val intro = MarkdownBlocks.blocks(introLines.joinToString("\n"))
        val targets = intro.filterIsInstance<Block.ItemList>().firstOrNull()
        val afterTargets = intro.indexOfFirst { it === targets }.let { if (it < 0) intro.size else it + 1 }
        // A sentence that only leads into the list of targets, "Its targets:", is said by the site's own label.
        val opening = intro.take(afterTargets).filterNot { it === targets }
            .let { if (targets != null) it.dropLastWhile(::leadsIntoAList) else it }
        val sections = cut(body.drop(introLines.size), "### ").mapIndexed { index, (kindTitle, kindBody) ->
            val kind = kindOf(kindTitle)
            val twinGroups = twin?.sections?.getOrNull(index)?.groups
            ChangeSection(
                kind = kind,
                title = kindTitle.trim(),
                // Lines before the first module's heading are of none: Pantrix UI iOS's changelog has no modules.
                groups = (listOf("" to kindBody.takeWhile { !it.startsWith("#### ") }) + cut(kindBody, "#### "))
                    .filter { (module, lines) -> module.isNotEmpty() || lines.any { it.isNotBlank() } }
                    .mapIndexed { groupIndex, (module, groupBody) ->
                        group(module.trim(), groupBody, twinGroups?.getOrNull(groupIndex))
                    }
            )
        }
        return Release(
            version = name.takeUnless { it in UNRELEASED },
            date = date,
            intro = opening,
            targets = targets?.items.orEmpty().map { item ->
                item.filterIsInstance<Block.Paragraph>().flatMap { it.text }.trimmedEnd()
            },
            sections = sections,
            lead = intro.drop(afterTargets)
        )
    }

    private fun group(
        module: String,
        body: List<String>,
        twin: ChangeGroup?
    ): ChangeGroup {
        val key = twin?.key ?: module.lowercase().replace(' ', '-')
        val blocks = MarkdownBlocks.blocks(body.joinToString("\n"))
        val list = blocks.filterIsInstance<Block.ItemList>().firstOrNull()
        // The names the module is published under stand under its heading, before its lines.
        val named = blocks.takeWhile { it !is Block.ItemList }
            .filterIsInstance<Block.Paragraph>()
            .flatMap { it.text }
            .filterIsInstance<Span.Code>()
            .map { it.text }
            .filter { ARTIFACT.matches(it) }
        return ChangeGroup(
            module = module,
            key = key,
            artifacts = named.ifEmpty { twin?.artifacts.orEmpty() },
            entries = list?.items.orEmpty().map(::entry)
        )
    }

    /** A line of the changelog: its bold lead taken out of its first paragraph, and **Breaking:** before it. */
    private fun entry(blocks: List<Block>): ChangeEntry {
        val first = blocks.firstOrNull() as? Block.Paragraph ?: return ChangeEntry(blocks = blocks)
        var spans = first.text
        val breaking = spans.leadOrNull() in BREAKING
        if (breaking) spans = spans.drop(1).trimmedStart()
        val label = spans.leadOrNull()
        if (label != null) spans = spans.drop(1).trimmedStart()
        return ChangeEntry(
            label = label,
            blocks = listOf(Block.Paragraph(spans)) + blocks.drop(1),
            breaking = breaking
        )
    }

    private fun kindOf(title: String): ChangeKind {
        val name = title.trim().lowercase()
        return KINDS.entries.firstOrNull { (_, names) -> name in names }?.key
            ?: error("The changelog in ${language.code} has a kind of change it does not know: $title")
    }

    companion object {
        /** What the line that leads to the other language starts with, by the changelog's language. */
        private val OTHER_LANGUAGE = mapOf(Language.English to "Türkçesi:", Language.Turkish to "English:")

        /** What the version still to come is called in each language. */
        private val UNRELEASED = setOf("Unreleased", "Yayınlanmamış")

        /** What a breaking change's line starts with, in each language and library, without its colon. */
        private val BREAKING = setOf("Breaking", "Kırıcı", "Kıran")

        /** The kinds of change, by what each language calls them, Pantrix UI iOS's Turkish as "Eklendi", "Added". */
        private val KINDS = mapOf(
            ChangeKind.Added to setOf("added", "eklenenler", "eklendi"),
            ChangeKind.Changed to setOf("changed", "değişenler", "değişti"),
            ChangeKind.Deprecated to setOf("deprecated", "kullanımdan kalkacaklar", "kullanımdan kalkıyor"),
            ChangeKind.Removed to setOf("removed", "kaldırılanlar", "kaldırıldı"),
            ChangeKind.Fixed to setOf("fixed", "düzeltilenler", "düzeltildi"),
            ChangeKind.Security to setOf("security", "güvenlik")
        )

        /** A Maven artifact's group and name: `com.pantrixui:foundation`. */
        private val ARTIFACT = Regex("[a-z][a-z0-9.]*:[a-z0-9-]+")

        /** Whether [block] is a sentence that only leads into the list after it: it ends with a colon. */
        private fun leadsIntoAList(block: Block): Boolean =
            block is Block.Paragraph && block.text.plainText().trimEnd().endsWith(':')

        /** [lines] cut at each line that starts with [marker]: each such line's rest, and the lines up to the next. */
        private fun cut(
            lines: List<String>,
            marker: String
        ): List<Pair<String, List<String>>> {
            val parts = mutableListOf<Pair<String, MutableList<String>>>()
            lines.forEach { line ->
                if (line.startsWith(marker)) {
                    parts += line.removePrefix(marker) to mutableListOf()
                } else {
                    parts.lastOrNull()?.second?.add(line)
                }
            }
            return parts
        }

        /** The bold lead of a line, without its colon: "Theme" of "**Theme:** …". */
        private fun List<Span>.leadOrNull(): String? =
            (firstOrNull() as? Span.Text)?.takeIf { it.strong && it.text.trimEnd().endsWith(':') }
                ?.text?.trimEnd()?.removeSuffix(":")?.trim()

        private fun List<Span>.trimmedEnd(): List<Span> {
            val last = lastOrNull() as? Span.Text ?: return this
            val trimmed = last.text.trimEnd().removeSuffix(";").removeSuffix(".").trimEnd()
            return dropLast(1) + last.copy(text = trimmed)
        }
    }
}
