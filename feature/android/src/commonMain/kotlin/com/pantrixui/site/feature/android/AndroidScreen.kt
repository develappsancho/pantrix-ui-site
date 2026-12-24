package com.pantrixui.site.feature.android

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.scrollbar.pantrixVerticalScroll
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.icons.PantrixIcons
import com.pantrixui.foundation.platform.PantrixWindowTitle
import com.pantrixui.foundation.platform.rememberPantrixClipboard
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.site.core.base.BaseScreen
import com.pantrixui.site.core.designsystem.SiteLayout
import com.pantrixui.site.core.designsystem.SiteTheme
import com.pantrixui.site.core.designsystem.WithSiteLayout
import com.pantrixui.site.core.designsystem.chrome.SiteFoot
import com.pantrixui.site.core.designsystem.content.CodeView
import com.pantrixui.site.core.designsystem.content.LandingBand
import com.pantrixui.site.core.designsystem.content.LandingButton
import com.pantrixui.site.core.designsystem.content.LandingButtonKind
import com.pantrixui.site.core.designsystem.content.LinkCard
import com.pantrixui.site.core.designsystem.content.RoundTag
import com.pantrixui.site.core.designsystem.content.landingCard
import com.pantrixui.site.core.designsystem.content.landingGutter
import com.pantrixui.site.core.designsystem.content.landingHeading
import com.pantrixui.site.core.designsystem.sized
import com.pantrixui.site.core.i18n.LandingHeads
import com.pantrixui.site.core.i18n.LocalLanguage
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.Words
import com.pantrixui.site.core.routing.SiteRoutes
import org.koin.compose.viewmodel.koinViewModel

/**
 * The start page of Pantrix UI Android, with its model: what the library for Jetpack Compose is, how it differs from
 * Compose Multiplatform's, and the way into it.
 *
 * @param onNavigate what opening a page of the site does, given its path.
 */
@Composable
fun AndroidRoute(onNavigate: (String) -> Unit) {
    val viewModel = koinViewModel<AndroidViewModel>()
    val uriHandler = LocalUriHandler.current
    val clipboard = rememberPantrixClipboard()
    BaseScreen(
        viewModel = viewModel,
        onEffect = { effect ->
            when (effect) {
                is AndroidEffect.Navigate -> onNavigate(effect.path)
                is AndroidEffect.OpenUrl -> uriHandler.openUri(effect.url)
                is AndroidEffect.Copy -> viewModel.onAction(AndroidAction.Copied(clipboard.copyText(effect.text)))
            }
        }
    ) { state, onAction -> AndroidScreen(state, onAction) }
}

/**
 * The start page of Pantrix UI Android, drawn from its [state]: its bands from the top, each in the layout the window
 * is wide enough for, and the site's foot under them.
 *
 * @param state what the page's model holds.
 * @param onAction where what the user does goes.
 * @param modifier the screen's modifier.
 */
@Composable
fun AndroidScreen(
    state: AndroidUiState,
    onAction: (AndroidAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val language = LocalLanguage.current
    val open: (Route) -> Unit = {
        onAction(AndroidAction.OpenLink(SiteRoutes.addressOf(it, language, Library.Android)))
    }
    PantrixWindowTitle(LandingHeads.Android.title.of(language))
    Column(modifier.fillMaxSize().pantrixVerticalScroll(rememberScrollState())) {
        Hero(state, onAction, open)
        Numbers()
        Compare()
        SameCode()
        Tools(onAction)
        WhereNext(open, onAction)
        SiteFoot()
    }
}

/** What the library is and the way into it, beside a form drawn as Android draws it, or over it where it is narrow. */
@Composable
private fun Hero(
    state: AndroidUiState,
    onAction: (AndroidAction) -> Unit,
    open: (Route) -> Unit
) {
    val padding = when (SiteTheme.layout) {
        SiteLayout.Desktop -> PaddingValues(start = 24.dp, end = 24.dp, top = 72.dp, bottom = 64.dp)
        SiteLayout.Tablet -> PaddingValues(start = 24.dp, end = 24.dp, top = 48.dp, bottom = 56.dp)
        SiteLayout.Phone -> PaddingValues(start = 16.dp, end = 16.dp, top = 28.dp, bottom = 44.dp)
    }
    LandingBand(padding) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (SiteTheme.layout == SiteLayout.Desktop && maxWidth >= INTRO_LEAST + HERO_GAP + STAGE_WIDTH) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(HERO_GAP),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Intro(state, onAction, open, Modifier.weight(1f))
                    Stage(Modifier.width(STAGE_WIDTH))
                }
            } else {
                // A desktop's window too narrow for the two columns takes the tablet's single one.
                val layout = if (SiteTheme.layout == SiteLayout.Phone) SiteLayout.Phone else SiteLayout.Tablet
                WithSiteLayout(layout) {
                    Column(verticalArrangement = Arrangement.spacedBy(36.dp)) {
                        Intro(state, onAction, open, Modifier.fillMaxWidth())
                        Stage(Modifier.fillMaxWidth())
                    }
                }
            }
        }
    }
}

/** The library's name and version, the page's title, what the library is, the way in and the line that installs it. */
@Composable
private fun Intro(
    state: AndroidUiState,
    onAction: (AndroidAction) -> Unit,
    open: (Route) -> Unit,
    modifier: Modifier
) {
    val language = LocalLanguage.current
    val layout = SiteTheme.layout
    val phone = layout == SiteLayout.Phone
    val colors = PantrixTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(if (phone) 18.dp else 22.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            RoundTag(Library.Android.title, colors.primary.container, colors.primary.onContainer)
            RoundTag(LibraryFacts.ANDROID_RELEASE, SiteTheme.colors.hover, colors.textSecondary)
        }
        val size = when (layout) {
            SiteLayout.Desktop -> 52.sp
            SiteLayout.Tablet -> 56.sp
            SiteLayout.Phone -> 40.sp
        }
        PantrixText(
            text = buildAnnotatedString {
                append(AndroidSay.TitleFirst.of(language) + "\n")
                withStyle(SpanStyle(color = colors.primary.onContainer)) {
                    append(AndroidSay.TitleSecond.of(language))
                }
            },
            style = landingHeading(size, line = TITLE_LINE, spacing = TITLE_SPACING),
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() }
        )
        PantrixText(
            text = AndroidSay.Lead.of(language),
            style = SiteTheme.type.body.sized(if (phone) 17.sp else 19.sp),
            color = colors.textSecondary,
            modifier = Modifier.widthIn(max = 620.dp)
        )
        WayIn(open)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            InstallLine(state.copied, onAction, Modifier.widthIn(max = 520.dp).fillMaxWidth())
            PantrixText(
                text = AndroidSay.Repository.of(language),
                style = SiteTheme.type.bodySmall.sized(13.5.sp),
                color = SiteTheme.colors.muted
            )
        }
    }
}

/** "Get started" and "Browse … components": beside each other, or one over the other filling a phone. */
@Composable
private fun WayIn(open: (Route) -> Unit) {
    val language = LocalLanguage.current
    val fill = SiteTheme.layout == SiteLayout.Phone
    val buttons: @Composable () -> Unit = {
        LandingButton(
            text = AndroidSay.GetStarted.of(language),
            onClick = { open(Route.Doc("installation")) },
            tag = "androidGetStarted",
            arrow = true,
            fill = fill
        )
        LandingButton(
            text = AndroidSay.Browse.of(language),
            onClick = { open(Route.Components) },
            tag = "androidBrowse",
            kind = LandingButtonKind.Outline,
            fill = fill
        )
    }
    if (fill) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { buttons() }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) { buttons() }
    }
}

/** The library in five numbers: five columns, or two on a phone. */
@Composable
private fun Numbers() {
    val language = LocalLanguage.current
    val phone = SiteTheme.layout == SiteLayout.Phone
    val number: @Composable (Pair<String, Words>, Modifier) -> Unit = { (value, label), modifier ->
        Column(modifier) {
            PantrixText(
                text = value,
                style = landingHeading(32.sp, line = 1.2f, spacing = -0.03f),
                color = PantrixTheme.colors.textPrimary
            )
            PantrixText(
                text = label.of(language),
                style = SiteTheme.type.bodySmall.sized(14.sp),
                color = PantrixTheme.colors.textSecondary
            )
        }
    }
    LandingBand(
        PaddingValues(horizontal = landingGutter, vertical = if (phone) 24.dp else 28.dp),
        ground = SiteTheme.colors.surfaceAlt,
        gap = 24.dp
    ) {
        AndroidSay.Numbers.chunked(if (phone) 2 else AndroidSay.Numbers.size).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                row.forEach { number(it, Modifier.weight(1f)) }
                // The last number of a phone's keeps to its own column.
                if (phone && row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

/** What moves with a screen from the one library to the other, beside the same screen in both. */
@Composable
private fun SameCode() {
    val language = LocalLanguage.current
    LandingBand(sectionPadding()) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            if (SiteTheme.layout == SiteLayout.Desktop && maxWidth >= SAME_LEAST) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(48.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WhatChanges(Modifier.weight(1f))
                    ScreenDiff(AndroidSay.DiffTitle.of(language), Modifier.width(DIFF_WIDTH))
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(28.dp)) {
                    WhatChanges(Modifier.fillMaxWidth())
                    ScreenDiff(AndroidSay.DiffTitle.of(language), Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun WhatChanges(modifier: Modifier) {
    val language = LocalLanguage.current
    val colors = PantrixTheme.colors
    Column(modifier, verticalArrangement = Arrangement.spacedBy(22.dp)) {
        SectionTitle(AndroidSay.SameTitle)
        SectionLead(AndroidSay.SameLead)
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            AndroidSay.Changes.forEach { (name, says) ->
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Box(
                        Modifier.size(24.dp).background(colors.primary.container, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        PantrixIcon(
                            imageVector = PantrixIcons.Check,
                            contentDescription = null,
                            tint = colors.primary.onContainer,
                            size = 14.dp
                        )
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        PantrixText(
                            text = name.of(language),
                            style = SiteTheme.type.body.copy(fontWeight = FontWeight.ExtraBold),
                            color = colors.textPrimary
                        )
                        PantrixText(
                            text = withCodeIn(says.of(language)),
                            style = SiteTheme.type.body.sized(14.5.sp),
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

/** The demo app to try, and the server to give an assistant: side by side, or one over the other on a phone. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Tools(onAction: (AndroidAction) -> Unit) {
    val language = LocalLanguage.current
    val phone = SiteTheme.layout == SiteLayout.Phone
    val demo: @Composable (Modifier) -> Unit = { modifier ->
        ToolCard(AndroidSay.DemoTitle, AndroidSay.DemoText, modifier) {
            // The version goes under the button where the card has no room for it beside.
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                itemVerticalAlignment = Alignment.CenterVertically
            ) {
                LandingButton(
                    text = AndroidSay.DemoButton.of(language),
                    onClick = { onAction(AndroidAction.OpenLink(LibraryFacts.ANDROID_APK)) },
                    tag = "androidDemo",
                    kind = LandingButtonKind.Outline,
                    leading = PantrixIcons.Download,
                    padding = if (phone) 16.dp else 20.dp
                )
                PantrixText(
                    text = AndroidSay.DemoFacts.of(language),
                    style = SiteTheme.type.bodySmall.sized(13.5.sp),
                    color = SiteTheme.colors.muted
                )
            }
        }
    }
    val assistant: @Composable (Modifier) -> Unit = { modifier ->
        ToolCard(AndroidSay.AssistantTitle, AndroidSay.AssistantText, modifier) {
            val narrow = SiteTheme.layout != SiteLayout.Desktop
            val code = remember(narrow) { AndroidSay.assistantCode(narrow).copy(file = AndroidSay.ASSISTANT) }
            CodeView(code)
        }
    }
    LandingBand(sectionPadding(), gap = 24.dp) {
        SectionTitle(AndroidSay.ToolsTitle)
        if (phone) {
            demo(Modifier.fillMaxWidth())
            assistant(Modifier.fillMaxWidth())
        } else {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                demo(Modifier.weight(1f).fillMaxHeight())
                assistant(Modifier.weight(1f).fillMaxHeight())
            }
        }
    }
}

/** A card of the tools: its title, what it is, and [content] at its end. */
@Composable
private fun ToolCard(
    title: Words,
    text: Words,
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    val language = LocalLanguage.current
    val colors = PantrixTheme.colors
    Column(
        modifier
            .landingCard(colors.surface, colors.border, corner = 18.dp)
            .padding(if (SiteTheme.layout == SiteLayout.Phone) 18.dp else 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        PantrixText(
            text = title.of(language),
            style = landingHeading(20.sp, line = 1.25f, spacing = -0.02f),
            color = colors.textPrimary,
            modifier = Modifier.semantics { heading() }
        )
        PantrixText(
            text = text.of(language),
            style = SiteTheme.type.body,
            color = colors.textSecondary,
            // Beside another card, as tall as it: what the two hold at their ends stands on one line.
            modifier = if (SiteTheme.layout == SiteLayout.Phone) Modifier else Modifier.weight(1f)
        )
        content()
    }
}

/** The pages an Android app's reader goes on to: four cards in a row, two on a tablet and one on a phone. */
@Composable
private fun WhereNext(
    open: (Route) -> Unit,
    onAction: (AndroidAction) -> Unit
) {
    val language = LocalLanguage.current
    val gutter = landingGutter
    val room = sectionRoom()
    val cards: List<Next> = listOf(
        Next("installation", AndroidSay.Installation, AndroidSay.InstallationText) { open(Route.Doc("installation")) },
        Next("components", AndroidSay.Components, AndroidSay.ComponentsText) { open(Route.Components) },
        Next("material3", AndroidSay.Material, AndroidSay.MaterialText) { open(Route.Guide("material3")) },
        Next("source", AndroidSay.Source, AndroidSay.SourceText) {
            onAction(AndroidAction.OpenLink(LibraryFacts.ANDROID_REPOSITORY))
        }
    )
    val columns = when (SiteTheme.layout) {
        SiteLayout.Desktop -> cards.size
        SiteLayout.Tablet -> 2
        SiteLayout.Phone -> 1
    }
    LandingBand(PaddingValues(start = gutter, end = gutter, top = room, bottom = room), gap = 12.dp) {
        PantrixText(
            text = AndroidSay.NextTitle.of(language),
            style = landingHeading(22.sp, line = 1.25f, spacing = -0.02f),
            color = PantrixTheme.colors.textPrimary,
            modifier = Modifier.semantics { heading() }.padding(bottom = 4.dp)
        )
        cards.chunked(columns).forEach { row ->
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { next ->
                    LinkCard(
                        onClick = next.open,
                        tagKey = "androidNext_${next.key}",
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        PantrixText(
                            text = next.title.of(language),
                            style = SiteTheme.type.body.copy(fontWeight = FontWeight.ExtraBold),
                            color = PantrixTheme.colors.textPrimary
                        )
                        PantrixText(
                            text = next.text.of(language),
                            style = SiteTheme.type.bodySmall.sized(13.5.sp),
                            color = PantrixTheme.colors.textSecondary
                        )
                    }
                }
            }
        }
    }
}

/** One of the pages to go on to: its [key], its [title], what its card says and what opens it. */
private class Next(
    val key: String,
    val title: Words,
    val text: Words,
    val open: () -> Unit
)

/** A band's heading: 40 on a desktop, 34 on a tablet and 28 on a phone. */
@Composable
internal fun SectionTitle(title: Words) {
    val size = when (SiteTheme.layout) {
        SiteLayout.Desktop -> 40.sp
        SiteLayout.Tablet -> 34.sp
        SiteLayout.Phone -> 28.sp
    }
    PantrixText(
        text = title.of(LocalLanguage.current),
        style = landingHeading(size, line = 1.12f, spacing = -0.03f),
        color = PantrixTheme.colors.textPrimary,
        modifier = Modifier.semantics { heading() }
    )
}

/** The sentence under a band's heading. */
@Composable
internal fun SectionLead(lead: Words) {
    PantrixText(
        text = lead.of(LocalLanguage.current),
        style = SiteTheme.type.body.sized(if (SiteTheme.layout == SiteLayout.Phone) 16.sp else 17.sp),
        color = PantrixTheme.colors.textSecondary,
        modifier = Modifier.widthIn(max = 720.dp)
    )
}

/** The room over a band that has no ground of its own, which keeps it from the one before. */
@Composable
internal fun sectionRoom(): Dp = when (SiteTheme.layout) {
    SiteLayout.Desktop -> 96.dp
    SiteLayout.Tablet -> 72.dp
    SiteLayout.Phone -> 56.dp
}

@Composable
internal fun sectionPadding(): PaddingValues =
    PaddingValues(start = landingGutter, end = landingGutter, top = sectionRoom())

/** The hero's two columns: the words' least width, the room between them, and the stage's width. */
private val INTRO_LEAST = 440.dp
private val HERO_GAP = 40.dp
internal val STAGE_WIDTH = 686.dp

/** How wide the screen in both libraries is, and the least the band has for it beside its words. */
private val DIFF_WIDTH = 640.dp
private val SAME_LEAST = 1040.dp

private const val TITLE_LINE = 1.04f
private const val TITLE_SPACING = -0.035f
