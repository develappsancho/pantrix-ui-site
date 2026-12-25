package com.pantrixui.site.core.designsystem.chrome

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.layout.layoutId
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.button.ButtonSize
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.iconbutton.IconButtonSizeStyle
import com.pantrixui.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.overlay.menu.PantrixMenu
import com.pantrixui.components.overlay.menu.PantrixMenuItem
import com.pantrixui.components.overlay.popover.PopoverAlignment
import com.pantrixui.foundation.icons.PantrixIcons
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.site.core.designsystem.SiteIcons
import com.pantrixui.site.core.designsystem.SiteLayout
import com.pantrixui.site.core.designsystem.SiteTheme
import com.pantrixui.site.core.designsystem.siteClickable
import com.pantrixui.site.core.i18n.LocalLanguage
import com.pantrixui.site.core.i18n.LocalSiteStrings
import com.pantrixui.site.core.i18n.ownName
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library

/**
 * One of the header's links: a part of the site.
 *
 * @property key what [SiteHeader]'s `onNavigate` is told, the same in every language.
 * @property label what it says.
 * @property current whether the page on show is in it.
 */
data class HeaderLink(
    val key: String,
    val label: String,
    val current: Boolean = false
)

/**
 * The site's header, across the window: the brand, the library the reader has chosen, the parts of the site, the
 * search, the language, the site's source on GitHub and the theme. On a desktop wide enough for all of them the parts
 * are links in it; on a narrower one, a tablet and a phone they are in the menu its first button opens, which takes
 * the links' place. It is laid out alike on every page, from the window's one edge to the other, so that nothing in it
 * moves as the reader goes from one part of the site to another.
 *
 * @param links the parts of the site, in order.
 * @param onNavigate what choosing a part does, given its key; the brand is the key "home", and the library for SwiftUI
 *   "ios".
 * @param library the library the reader has chosen.
 * @param onLibrary what choosing one does.
 * @param onSearch what the search box does: open the search.
 * @param onLanguage what choosing a language does.
 * @param addressIn the page's address in a language: the language menu writes it under the language's name.
 * @param dark whether the theme is dark: the theme button offers the other.
 * @param onToggleTheme what the theme button does.
 * @param onOpenMenu what the menu button does, where the links have no room.
 * @param onOpenRepository what the GitHub button does: open the site's repository.
 * @param modifier the header's modifier.
 */
@Composable
fun SiteHeader(
    links: List<HeaderLink>,
    onNavigate: (String) -> Unit,
    library: Library,
    onLibrary: (Library) -> Unit,
    onSearch: () -> Unit,
    onLanguage: (Language) -> Unit,
    addressIn: (Language) -> String,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenMenu: () -> Unit,
    onOpenRepository: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layout = SiteTheme.layout
    val strings = LocalSiteStrings.current
    Column(modifier.fillMaxWidth().background(PantrixTheme.colors.background)) {
        // A desktop's tools stand close together, so that the room they leave goes to the links.
        HeaderRow(
            gap = when (layout) {
                SiteLayout.Desktop -> 14.dp
                SiteLayout.Tablet -> 12.dp
                SiteLayout.Phone -> PHONE_GAP
            },
            toolGap = if (layout == SiteLayout.Tablet) 12.dp else TOOL_GAP,
            modifier = Modifier
                .height(if (layout == SiteLayout.Phone) 56.dp else 64.dp)
                .padding(layout.headerRoom)
                .fillMaxWidth()
        ) {
            Box(Modifier.layoutId(HeaderPart.Menu)) {
                HeaderIconButton(
                    icon = PantrixIcons.Menu,
                    description = strings.openTheMenu,
                    onClick = onOpenMenu,
                    tint = PantrixTheme.colors.textPrimary,
                    iconSize = 22.dp,
                    tag = "openMenu"
                )
            }
            Row(
                Modifier.layoutId(HeaderPart.Brand),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (layout == SiteLayout.Phone) 0.dp else 12.dp)
            ) {
                Brand(onClick = { onNavigate("home") })
                LibrarySwitch(library, onLibrary, onIos = { onNavigate("ios") })
            }
            if (layout == SiteLayout.Desktop) {
                // The links stand side by side: the room inside each keeps their words apart.
                Row(Modifier.layoutId(HeaderPart.Links)) {
                    links.forEachIndexed { index, link ->
                        HeaderLinkButton(link, narrow = index >= WIDE_LINKS, onNavigate)
                    }
                }
            }
            HeaderTools(onSearch, onLanguage, addressIn, dark, onToggleTheme, onOpenRepository)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(SiteTheme.colors.hairline))
    }
}

/**
 * The tools at the header's end, each a part of its row: the search, as a box and as an icon alone where the box has
 * no room, the language, GitHub, which a phone leaves to its menu, and the theme.
 */
@Composable
private fun HeaderTools(
    onSearch: () -> Unit,
    onLanguage: (Language) -> Unit,
    addressIn: (Language) -> String,
    dark: Boolean,
    onToggleTheme: () -> Unit,
    onOpenRepository: () -> Unit
) {
    val layout = SiteTheme.layout
    val strings = LocalSiteStrings.current
    // The buttons with an icon alone are of one colour and one size.
    val tint = if (layout == SiteLayout.Phone) {
        PantrixTheme.colors.textPrimary
    } else {
        PantrixTheme.colors.textSecondary
    }
    val iconSize = if (layout == SiteLayout.Desktop) 18.dp else 20.dp
    when (layout) {
        SiteLayout.Phone -> Unit

        SiteLayout.Tablet -> SearchBox(onSearch, Modifier.layoutId(HeaderPart.SearchBox).width(240.dp))

        SiteLayout.Desktop -> {
            SearchBox(onSearch, Modifier.layoutId(HeaderPart.SearchBox).width(152.dp), text = strings.search)
        }
    }
    Box(Modifier.layoutId(HeaderPart.SearchIcon)) {
        HeaderIconButton(
            icon = PantrixIcons.Search,
            description = strings.searchTheDocs,
            onClick = onSearch,
            tint = tint,
            iconSize = iconSize,
            tag = "search"
        )
    }
    Box(Modifier.layoutId(HeaderPart.Language)) { LanguageButton(onLanguage, addressIn) }
    if (layout != SiteLayout.Phone) {
        Box(Modifier.layoutId(HeaderPart.Repository)) {
            HeaderIconButton(
                icon = SiteIcons.GitHub,
                description = strings.theSiteOnGitHub,
                onClick = onOpenRepository,
                tint = tint,
                iconSize = iconSize,
                tag = "repository"
            )
        }
    }
    Box(Modifier.layoutId(HeaderPart.Theme)) {
        HeaderIconButton(
            icon = if (dark) SiteIcons.Sun else SiteIcons.Moon,
            description = if (dark) strings.switchToLight else strings.switchToDark,
            onClick = onToggleTheme,
            tint = tint,
            iconSize = iconSize,
            tag = "theme"
        )
    }
}

/** The parts of the header's row, which [HeaderRow] lays out by what they are. */
private enum class HeaderPart { Menu, Brand, Links, SearchBox, SearchIcon, Language, Repository, Theme }

/**
 * The header's row: the brand, then the links where they are given and there is room for them beside the brand and
 * the tools; where there is not, the menu button before the brand in their place. The tools stand at the row's end,
 * the theme's button last. The search is a box, and becomes its icon where the links have room beside that alone: the
 * box gives way before the links do. Each part is measured as wide as it is, so a language whose names are longer, or
 * a larger type, takes the box and the links away sooner; GitHub's button goes where even the menu's row has no room
 * for it. What is not placed is out of the reach of a screen reader and of the keyboard as well as out of sight:
 * Compose leaves a part that is not placed out of both.
 *
 * @param gap the room between the parts: the brand, the links and the tools.
 * @param toolGap the room between the tools.
 * @param modifier the row's modifier, which gives its height.
 * @param content the parts, each with its [HeaderPart] as its layout id.
 */
@Composable
private fun HeaderRow(
    gap: Dp,
    toolGap: Dp,
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    Layout(content, modifier) { measurables, constraints ->
        // Every part as wide as it is, which no window's width limits: what decides whether it has room.
        val loose = constraints.copy(minWidth = 0, minHeight = 0, maxWidth = Constraints.Infinity)
        val (brand, others) = measurables.partition { it.layoutId == HeaderPart.Brand }
        val parts = others.associateTo(mutableMapOf()) { it.layoutId as HeaderPart to it.measure(loose) }
        val row = HeaderRoom(constraints.maxWidth, gap.roundToPx(), toolGap.roundToPx(), MENU_GAP.roundToPx())
        // The brand alone gives way where a narrow phone has no room even for the fewest: its words are cut.
        brand.firstOrNull()?.let { parts[HeaderPart.Brand] = it.measure(loose.copy(maxWidth = row.brandAtMost(parts))) }
        layout(constraints.maxWidth, constraints.maxHeight) {
            row.place(parts).forEach { (part, x) ->
                // Centred as a row centres what it holds, its half pixel rounded the same way.
                part.placeRelative(x, Alignment.CenterVertically.align(part.height, constraints.maxHeight))
            }
        }
    }
}

/**
 * The header's row [width] wide, its parts [gap] apart and its tools [toolGap] apart, the brand no more than [menuGap]
 * from the menu's button: which of the parts it shows, and where.
 */
private class HeaderRoom(
    private val width: Int,
    private val gap: Int,
    private val toolGap: Int,
    menuGap: Int
) {
    private val besideMenu = minOf(gap, menuGap)

    /** The widest the brand may be beside the menu's button and the fewest tools of [parts]. */
    fun brandAtMost(parts: Map<HeaderPart, Placeable>): Int =
        (width - (parts[HeaderPart.Menu]?.width ?: 0) - besideMenu - gap - parts.wide(FEWEST, toolGap)).coerceAtLeast(0)

    /**
     * The parts shown, each with where it starts: the links with as many tools as fit beside them, the search's box
     * giving way to its icon first; where not even those do, the menu's button in the links' place, with as many.
     */
    fun place(parts: Map<HeaderPart, Placeable>): List<Pair<Placeable, Int>> {
        val beside = if (HeaderPart.Links !in parts) {
            null
        } else {
            listOf(WITH_BOX, WITH_ICON).firstOrNull { fits(parts, LINKED, gap, it) }
        }
        val start = if (beside != null) LINKED else WITH_MENU
        val startGap = if (beside != null) gap else besideMenu
        val end = beside
            ?: listOf(WITH_BOX, WITH_BOX - HeaderPart.Repository, WITH_ICON).firstOrNull { tools ->
                // A phone has no box, and takes its icon for it.
                (HeaderPart.SearchBox in parts || HeaderPart.SearchBox !in tools) &&
                    fits(parts, WITH_MENU, besideMenu, tools)
            }
            ?: FEWEST
        return parts.inRow(start, from = 0, room = startGap) +
            parts.inRow(end, from = width - parts.wide(end, toolGap), room = toolGap)
    }

    private fun fits(
        parts: Map<HeaderPart, Placeable>,
        start: List<HeaderPart>,
        startGap: Int,
        end: List<HeaderPart>
    ): Boolean = parts.wide(start, startGap) + gap + parts.wide(end, toolGap) <= width

    /** How wide those of [of] there are stand side by side, [room] apart. */
    private fun Map<HeaderPart, Placeable>.wide(
        of: List<HeaderPart>,
        room: Int
    ): Int = of.mapNotNull(::get).let { shown -> shown.sumOf { it.width } + room * (shown.size - 1) }

    /** Those of [of] there are, side by side [from] a place, [room] apart. */
    private fun Map<HeaderPart, Placeable>.inRow(
        of: List<HeaderPart>,
        from: Int,
        room: Int
    ): List<Pair<Placeable, Int>> {
        var x = from
        return of.mapNotNull(::get).map { part -> (part to x).also { x += part.width + room } }
    }

    private companion object {
        val LINKED = listOf(HeaderPart.Brand, HeaderPart.Links)
        val WITH_MENU = listOf(HeaderPart.Menu, HeaderPart.Brand)
        val WITH_BOX =
            listOf(HeaderPart.SearchBox, HeaderPart.Language, HeaderPart.Repository, HeaderPart.Theme)
        val WITH_ICON =
            listOf(HeaderPart.SearchIcon, HeaderPart.Language, HeaderPart.Repository, HeaderPart.Theme)

        /** The tools a row keeps whatever its width: GitHub's button is the first to go, which the menu has too. */
        val FEWEST = WITH_ICON - HeaderPart.Repository
    }
}

/**
 * The site's mark and name, which lead home. On a phone the mark alone does: the name beside it is the switch of the
 * libraries, with the one chosen under it.
 */
@Composable
private fun Brand(onClick: () -> Unit) {
    val phone = SiteTheme.layout == SiteLayout.Phone
    Row(
        Modifier
            .siteClickable("home", Role.Button, RoundedCornerShape(8.dp), onClick = onClick)
            .then(if (phone) Modifier.semantics { contentDescription = SITE_NAME } else Modifier)
            // A phone's mark is pressed over the room after it too, so that a finger finds it.
            .padding(
                if (phone) {
                    PaddingValues(top = 9.dp, bottom = 9.dp, end = 8.dp)
                } else {
                    PaddingValues(vertical = 4.dp)
                }
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            Modifier
                .size(if (phone) 26.dp else 30.dp)
                .background(BrandBlue, RoundedCornerShape(if (phone) 8.dp else 9.dp)),
            contentAlignment = Alignment.Center
        ) {
            PantrixText(
                text = "P",
                color = Color.White,
                style = SiteTheme.type.nav.copy(
                    fontSize = if (phone) 14.sp else 16.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            )
        }
        if (!phone) SiteName(fontSize = 17.sp)
    }
}

/** The site's name, as its brand writes it. */
@Composable
internal fun SiteName(
    fontSize: TextUnit,
    lineHeight: TextUnit = TextUnit.Unspecified
) {
    PantrixText(
        text = SITE_NAME,
        color = PantrixTheme.colors.textPrimary,
        style = SiteTheme.type.nav.copy(
            fontSize = fontSize,
            lineHeight = if (lineHeight == TextUnit.Unspecified) SiteTheme.type.nav.lineHeight else lineHeight,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = (-0.34).sp
        ),
        maxLines = 1
    )
}

@Composable
private fun HeaderLinkButton(
    link: HeaderLink,
    narrow: Boolean,
    onNavigate: (String) -> Unit
) {
    val primary = PantrixTheme.colors.primary
    PantrixButton(
        onClick = { onNavigate(link.key) },
        contentDescription = link.label,
        variant = ButtonVariant.Text,
        size = ButtonSize.Medium,
        style = ButtonStyle(medium = ButtonSizeStyle(height = 39.dp, horizontalPadding = if (narrow) 10.dp else 12.dp)),
        shape = RoundedCornerShape(8.dp),
        colors = if (link.current) {
            ButtonColors(container = primary.container, content = primary.onContainer)
        } else {
            ButtonColors(container = Color.Transparent, content = PantrixTheme.colors.textSecondary)
        },
        tagKey = "nav_${link.key}"
    ) {
        // The label in the current link's weight, unseen, holds every link as wide as it is when it is the current one:
        // marking another part of the site moves none of the links after it.
        Box(contentAlignment = Alignment.Center) {
            PantrixText(
                text = link.label,
                modifier = Modifier.alpha(0f).clearAndSetSemantics {},
                style = SiteTheme.type.nav.copy(fontWeight = FontWeight.Bold)
            )
            PantrixText(
                text = link.label,
                style = SiteTheme.type.nav.copy(fontWeight = if (link.current) FontWeight.Bold else FontWeight.SemiBold)
            )
        }
    }
}

/**
 * One of the header's buttons that show an icon alone: 38 square with a desktop's pointer, 44 under a finger.
 *
 * @param icon what it shows.
 * @param description what a screen reader says of it.
 * @param onClick what pressing it does.
 * @param tint the icon's colour.
 * @param iconSize how large the icon is.
 * @param tag its automation key.
 */
@Composable
private fun HeaderIconButton(
    icon: ImageVector,
    description: String,
    onClick: () -> Unit,
    tint: Color,
    iconSize: Dp,
    tag: String
) {
    val desktop = SiteTheme.layout == SiteLayout.Desktop
    PantrixIconButton(
        imageVector = icon,
        contentDescription = description,
        onClick = onClick,
        size = ButtonSize.Medium,
        shape = RoundedCornerShape(if (desktop) 10.dp else 12.dp),
        colors = ButtonColors(container = Color.Transparent, content = tint),
        style = IconButtonStyle(
            medium = IconButtonSizeStyle(
                size = if (desktop) 38.dp else 44.dp,
                iconSize = IconSizeSpec.Fixed(iconSize)
            )
        ),
        tagKey = tag
    )
}

/**
 * The box that opens the search, with the shortcut that opens it from anywhere: in the header, and on the page for
 * an address with no page.
 *
 * @param onSearch what pressing it does: open the search.
 * @param modifier the box's modifier: its width.
 * @param tall whether it is as tall as a finger needs, 44 or more, rather than the desktop header's 38.
 * @param height how tall it is when [tall].
 * @param tag its automation tag.
 * @param text what it says before anything is typed.
 */
@Composable
fun SearchBox(
    onSearch: () -> Unit,
    modifier: Modifier = Modifier,
    tall: Boolean = SiteTheme.layout != SiteLayout.Desktop,
    height: Dp = 44.dp,
    tag: String = "search",
    text: String = LocalSiteStrings.current.searchTheDocs
) {
    val shape = RoundedCornerShape(if (tall) 12.dp else 10.dp)
    val interactions = remember { MutableInteractionSource() }
    val hovered by interactions.collectIsHoveredAsState()
    Row(
        modifier
            .height(if (tall) height else 38.dp)
            .siteClickable(tag, Role.Button, shape, interactions, onClick = onSearch)
            .background(SiteTheme.colors.surfaceAlt, shape)
            .border(1.dp, if (hovered) PantrixTheme.colors.borderHover else PantrixTheme.colors.border, shape)
            .padding(start = if (tall) 14.dp else 12.dp, end = if (tall) 10.dp else 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        PantrixIcon(
            imageVector = PantrixIcons.Search,
            contentDescription = null,
            tint = SiteTheme.colors.muted,
            size = if (tall) 17.dp else 16.dp
        )
        PantrixText(
            text = text,
            color = SiteTheme.colors.muted,
            style = SiteTheme.type.nav.copy(fontWeight = FontWeight.Medium, fontSize = if (tall) 15.sp else 14.sp),
            maxLines = 1,
            modifier = Modifier.weight(1f)
        )
        PantrixText(
            text = "\u2318K",
            color = PantrixTheme.colors.textSecondary,
            style = SiteTheme.type.button.copy(fontSize = 12.sp, fontWeight = FontWeight.SemiBold),
            modifier = Modifier
                .background(PantrixTheme.colors.surface, RoundedCornerShape(6.dp))
                .border(1.dp, PantrixTheme.colors.border, RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 1.dp)
        )
    }
}

/**
 * The language button and the menu it opens: each language by its own name, with the page's address in it under the
 * name, the one on show ticked.
 */
@Composable
private fun LanguageButton(
    onLanguage: (Language) -> Unit,
    addressIn: (Language) -> String
) {
    val strings = LocalSiteStrings.current
    val language = LocalLanguage.current
    val layout = SiteTheme.layout
    var open by remember { mutableStateOf(false) }
    val code = language.code.uppercase()
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        alignment = PopoverAlignment.End,
        tagKey = "language",
        anchor = {
            val desktop = layout == SiteLayout.Desktop
            PantrixButton(
                onClick = { open = !open },
                contentDescription = strings.languageButton(code, language.ownName),
                variant = ButtonVariant.Text,
                size = ButtonSize.Medium,
                style = ButtonStyle(
                    medium = ButtonSizeStyle(height = if (desktop) 38.dp else 44.dp, horizontalPadding = 0.dp)
                ),
                shape = RoundedCornerShape(if (desktop) 10.dp else 12.dp),
                colors = ButtonColors(
                    container = Color.Transparent,
                    content = if (layout ==
                        SiteLayout.Phone
                    ) {
                        PantrixTheme.colors.textPrimary
                    } else {
                        PantrixTheme.colors.textSecondary
                    }
                ),
                tagKey = "language"
            ) {
                Row(
                    Modifier.padding(start = 10.dp, end = if (layout == SiteLayout.Phone) 10.dp else 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PantrixIcon(
                        imageVector = SiteIcons.Globe,
                        contentDescription = null,
                        size = if (desktop) 17.dp else 19.dp
                    )
                    PantrixText(
                        text = code,
                        style = SiteTheme.type.nav.copy(
                            fontSize = if (desktop) 13.sp else 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = (if (desktop) 0.26 else 0.28).sp
                        )
                    )
                    if (layout != SiteLayout.Phone) {
                        PantrixIcon(imageVector = PantrixIcons.ChevronDown, contentDescription = null, size = 14.dp)
                    }
                }
            }
        }
    ) {
        Language.entries.forEach { choice ->
            PantrixMenuItem(
                text = choice.ownName,
                onClick = { onLanguage(choice) },
                selected = choice == language,
                tagKey = "language_${choice.code}",
                supportingText = addressIn(choice),
                // The design writes the address as code, smaller than the menu's footnote.
                supportingTextStyle = SiteTheme.type.inlineCode.copy(fontSize = 11.5.sp)
            )
        }
        PantrixText(
            text = strings.eachPageInBothLanguages,
            color = SiteTheme.colors.muted,
            style = SiteTheme.type.factLabel.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp).width(220.dp)
        )
    }
}

/** The room at the header's two ends in [this] layout. */
private val SiteLayout.headerRoom: PaddingValues
    get() = when (this) {
        SiteLayout.Desktop -> PaddingValues(horizontal = 24.dp)
        SiteLayout.Tablet -> PaddingValues(start = 12.dp, end = 16.dp)
        SiteLayout.Phone -> PaddingValues(horizontal = 6.dp)
    }

/** The room between a desktop's tools and a phone's: the room inside each keeps them apart. */
private val TOOL_GAP = 4.dp

/** The room between a phone's parts. */
private val PHONE_GAP = 4.dp

/** The room after the menu button: a tablet's, on a desktop too, and a phone's own closer one on a phone. */
private val MENU_GAP = 12.dp

/** How many of the header's first links have the wider room on each side; the later ones are set closer. */
private const val WIDE_LINKS = 3

/** The site's name, as its brand writes it. */
private const val SITE_NAME = "Pantrix UI"

/** The brand's own blue: the mark is the same in both themes. */
private val BrandBlue = Color(0xFF2264FF)
