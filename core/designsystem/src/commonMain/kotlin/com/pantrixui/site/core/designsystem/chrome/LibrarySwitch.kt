package com.pantrixui.site.core.designsystem.chrome

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.button.ButtonSize
import com.pantrixui.components.elements.button.ButtonSizeStyle
import com.pantrixui.components.elements.button.ButtonStyle
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.overlay.menu.PantrixMenu
import com.pantrixui.components.overlay.menu.PantrixMenuItem
import com.pantrixui.components.overlay.popover.PopoverAlignment
import com.pantrixui.foundation.icons.PantrixIcons
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.site.core.designsystem.SiteLayout
import com.pantrixui.site.core.designsystem.SiteTheme
import com.pantrixui.site.core.i18n.LocalLanguage
import com.pantrixui.site.core.i18n.LocalSiteStrings
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Words

/**
 * The library the reader has chosen in the site's header: a page that has a text for each shows this one's. A page
 * drawn alone, in a test or a preview, is Compose Multiplatform's.
 */
val LocalLibrary: ProvidableCompositionLocal<Library> = staticCompositionLocalOf { Library.Multiplatform }

/**
 * What choosing a library does, from a page: the frame's own choice, as the header's switch makes it. A page drawn
 * alone chooses nothing.
 */
val LocalChooseLibrary: ProvidableCompositionLocal<(Library) -> Unit> = staticCompositionLocalOf { {} }

/**
 * The header's switch of the libraries and the menu it opens: each library that is out, with what project it is for
 * and its latest release, the chosen one ticked, and SwiftUI's, which leads to its start page: the site has no other of
 * its pages to choose yet. On a desktop and a tablet it stands beside the brand; on a phone it is the brand's own words, the library's name under the site's.
 *
 * @param library the library chosen.
 * @param onLibrary what choosing one does.
 * @param onIos what the library for SwiftUI does: open its start page.
 */
@Composable
internal fun LibrarySwitch(
    library: Library,
    onLibrary: (Library) -> Unit,
    onIos: () -> Unit
) {
    val strings = LocalSiteStrings.current
    val language = LocalLanguage.current
    var open by remember { mutableStateOf(false) }
    PantrixMenu(
        visible = open,
        onDismissRequest = { open = false },
        alignment = PopoverAlignment.Start,
        tagKey = "library",
        anchor = { SwitchButton(library) { open = !open } }
    ) {
        val version = SiteTheme.type.inlineCode.copy(fontSize = 12.sp)
        Library.entries.forEach { choice ->
            PantrixMenuItem(
                text = choice.title,
                onClick = { onLibrary(choice) },
                selected = choice == library,
                supportingText = choice.project.of(language),
                trailingText = choice.release,
                trailingTextStyle = version,
                tagKey = "library_${choice.key}"
            )
        }
        PantrixMenuItem(
            text = LibraryFacts.IOS_TITLE,
            onClick = onIos,
            supportingText = strings.iosProject,
            trailing = { PantrixIcon(PantrixIcons.ArrowForward, contentDescription = null, size = 16.dp) },
            tagKey = "library_ios"
        )
        PantrixText(
            text = strings.pagesFollowTheLibrary,
            color = SiteTheme.colors.muted,
            style = SiteTheme.type.factLabel.copy(fontSize = 12.sp, fontWeight = FontWeight.Medium),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp).width(NOTE_WIDTH)
        )
    }
}

/** What opens the menu: the chosen library's short name in a quiet frame, or under the site's name on a phone. */
@Composable
private fun SwitchButton(
    library: Library,
    onClick: () -> Unit
) {
    val description = LocalSiteStrings.current.libraryButton(library.title)
    val layout = SiteTheme.layout
    val desktop = layout == SiteLayout.Desktop
    val phone = layout == SiteLayout.Phone
    PantrixButton(
        onClick = onClick,
        contentDescription = description,
        variant = if (phone) ButtonVariant.Text else ButtonVariant.Outline,
        size = ButtonSize.Medium,
        style = ButtonStyle(
            medium = ButtonSizeStyle(height = if (desktop) 32.dp else 44.dp, horizontalPadding = 0.dp)
        ),
        shape = RoundedCornerShape(
            when (layout) {
                SiteLayout.Desktop -> 9.dp
                SiteLayout.Tablet -> 12.dp
                SiteLayout.Phone -> 8.dp
            }
        ),
        colors = ButtonColors(
            container = if (phone) Color.Transparent else PantrixTheme.colors.surface,
            content = PantrixTheme.colors.textSecondary,
            border = if (phone) Color.Transparent else PantrixTheme.colors.border
        ),
        tagKey = "library"
    ) {
        if (phone) {
            Column(Modifier.padding(end = 4.dp)) {
                SiteName(fontSize = 16.sp, lineHeight = 19.sp)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    LibraryName(library, fontSize = 12f)
                    PantrixIcon(PantrixIcons.ChevronDown, contentDescription = null, size = 12.dp)
                }
            }
        } else {
            Row(
                Modifier.padding(start = 11.dp, end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                LibraryName(library, fontSize = if (desktop) 13f else 14f)
                PantrixIcon(PantrixIcons.ChevronDown, contentDescription = null, size = 14.dp)
            }
        }
    }
}

@Composable
private fun LibraryName(
    library: Library,
    fontSize: Float
) {
    PantrixText(
        text = library.shortName,
        style = SiteTheme.type.nav.copy(
            fontSize = fontSize.sp,
            lineHeight = (fontSize * NAME_LINE).sp,
            fontWeight = FontWeight.Bold
        ),
        maxLines = 1
    )
}

/** How wide the menu's note is: the menu is as wide as it and its rows need. */
private val NOTE_WIDTH = 290.dp

/** A library's name's line, times its size. */
private const val NAME_LINE = 1.3f

/** What a page says of the library the reader has chosen: [android]'s words, or these. */
@Composable
@ReadOnlyComposable
fun Words.orOfAndroid(android: Words): Words = if (LocalLibrary.current == Library.Android) android else this
