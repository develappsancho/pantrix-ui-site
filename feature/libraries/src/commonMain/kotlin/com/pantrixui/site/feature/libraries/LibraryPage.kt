package com.pantrixui.site.feature.libraries

import androidx.compose.ui.graphics.vector.ImageVector
import com.pantrixui.foundation.platform.PlatformType
import com.pantrixui.site.core.i18n.LandingHead
import com.pantrixui.site.core.model.Block
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.Words

/**
 * What the start page of a library for one platform says, in each language: its page is one design ([LibraryStart]),
 * and each library fills it in, [AndroidSay] and [IosSay].
 *
 * @property key the library's key, `android`: what the page's tags start with.
 * @property title what the library is written on, by its own name in every language: `Jetpack Compose`.
 * @property release its latest release.
 * @property library the library whose pages the page's links open, or null for the one the reader has chosen, where
 *   the site has none of this library's yet.
 * @property say what its bands say, from the top.
 */
internal class LibraryPage(
    val key: String,
    val title: String,
    val release: String,
    val library: Library?,
    say: Bands
) {
    val head: LandingHead = say.head
    val hero: Hero = say.hero
    val stage: Stage = say.stage
    val numbers: List<Pair<String, Words>> = say.numbers
    val setup: List<Step>? = say.setup
    val rows: List<Difference> = say.rows
    val moving: Moving = say.moving
    val demo: Demo = say.demo
    val assistant: Assistant = say.assistant
    val next: List<Next> = say.next
}

/** What each band of a [LibraryPage] says: an object of the library's own words. */
internal interface Bands {
    /** The page's title and what it is about, as its window and a search engine say them. */
    val head: LandingHead
    val hero: Hero
    val stage: Stage

    /** The library in five numbers, each with what it counts. */
    val numbers: List<Pair<String, Words>>

    /** How an app starts with it, a card for each step; null where the library has an Installation on the site. */
    val setup: List<Step>?

    /** What it and Compose Multiplatform's library differ in, a row each. */
    val rows: List<Difference>
    val moving: Moving
    val demo: Demo
    val assistant: Assistant

    /** The four ways on from the page's end. */
    val next: List<Next>
}

/**
 * The page's top.
 *
 * @property title the second line of its title, after "The same Pantrix."
 * @property lead what the library is.
 * @property getStarted where "Get started" leads.
 * @property install the line that installs it, a call, as its button copies it.
 * @property repository where that line takes it from.
 */
internal class Hero(
    val title: Words,
    val lead: Words,
    val getStarted: Way,
    val install: String,
    val repository: Words
)

/**
 * The live form and its code.
 *
 * @property platform the platform whose conventions the form is drawn in.
 * @property conventions what those are.
 * @property file the file its code is from.
 * @property code its code.
 */
internal class Stage(
    val platform: PlatformType,
    val conventions: Words,
    val file: String,
    val code: Block.Code
)

/** A step of starting with the library: its [title], what is done and its [code]. */
internal class Step(
    val title: Words,
    val text: Words,
    val code: Block.Code
)

/**
 * What the two libraries differ in, a row of the page's table.
 *
 * @property name what it is.
 * @property own the page's own library's.
 * @property multiplatform Compose Multiplatform's.
 * @property code whether the two are names of the code.
 */
internal class Difference(
    val name: Words,
    val own: Words,
    val multiplatform: Words,
    val code: Boolean = false
)

/**
 * What moves with a screen from Compose Multiplatform's library to this one.
 *
 * @property title the band's heading.
 * @property lead what it says under it.
 * @property changes what changes, each with its name and what it says of it, code between backticks.
 * @property diffTitle what the two sides of the shown change are.
 * @property after the screen in this library: [LibrarySay.Before] is it in Compose Multiplatform's.
 */
internal class Moving(
    val title: Words,
    val lead: Words,
    val changes: List<Pair<Words, Words>>,
    val diffTitle: Words,
    val after: String
)

/** The library's demo: what it is, the button that leads to it, by its [way], and what stands beside the button. */
internal class Demo(
    val title: Words,
    val text: Words,
    val button: Words,
    val icon: ImageVector?,
    val way: Way,
    val facts: Words
)

/** What the library gives a coding assistant, and the code that gives it, for a narrow window or a wide one. */
internal class Assistant(
    val text: Words,
    val code: (narrow: Boolean) -> Block.Code
)

/** One of the ways on from the page's end: its [key], its [title], what its card says and where it leads. */
internal class Next(
    val key: String,
    val title: Words,
    val text: Words,
    val way: Way
)

/** Where a button or a card of the page leads. */
internal sealed interface Way {
    /** A page of the site, in the page's library. */
    class Page(val route: Route) : Way

    /** An address outside the site, in the reader's language where there is one in each. */
    class Address(val url: Words) : Way {
        constructor(url: String) : this(Words(url, url))
    }

    /** A part of this page, by its anchor. */
    class Section(val anchor: String) : Way
}
