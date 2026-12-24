package com.pantrixui.site.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.site.core.designsystem.SiteLayout
import com.pantrixui.site.core.designsystem.SiteTheme
import com.pantrixui.site.core.designsystem.chrome.LocalChooseLibrary
import com.pantrixui.site.core.designsystem.content.LandingBand
import com.pantrixui.site.core.designsystem.content.RoundTag
import com.pantrixui.site.core.designsystem.content.landingCard
import com.pantrixui.site.core.i18n.LocalLanguage
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.Words

/**
 * "Which project is yours?": the design in a library for each kind of project, and the way into each. Choosing one
 * that is out chooses it for the whole site, as the header's switch does.
 */
@Composable
internal fun ProjectChoice(open: (Route) -> Unit) {
    val layout = SiteTheme.layout
    val language = LocalLanguage.current
    val choose = LocalChooseLibrary.current
    val padding = when (layout) {
        SiteLayout.Desktop -> PaddingValues(start = 24.dp, end = 24.dp, top = 72.dp)
        SiteLayout.Tablet -> PaddingValues(start = 24.dp, end = 24.dp, top = 56.dp)
        SiteLayout.Phone -> PaddingValues(start = 16.dp, end = 16.dp, top = 40.dp)
    }
    val cards: List<@Composable (Modifier) -> Unit> = listOf(
        { modifier ->
            ProjectCard(Library.Multiplatform, HomeSay.MultiplatformProject, HomeSay.GetStarted, modifier) {
                choose(Library.Multiplatform)
                open(Route.Doc("installation"))
            }
        },
        { modifier ->
            ProjectCard(Library.Android, HomeSay.AndroidProject, HomeSay.SeeAndroid, modifier) {
                choose(Library.Android)
                open(Route.Android)
            }
        },
        { modifier ->
            ProjectCard(null, HomeSay.SwiftProject, HomeSay.FollowSwift, modifier) { open(Route.Roadmap) }
        }
    )
    LandingBand(padding, gap = if (layout == SiteLayout.Phone) 20.dp else 28.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionHeading(HomeSay.WhichProject.of(language))
            SectionLead(HomeSay.WhichProjectLead.of(language), modifier = Modifier.widthIn(max = 720.dp))
        }
        if (layout == SiteLayout.Desktop) {
            Row(Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                cards.forEach { card -> card(Modifier.weight(1f).fillMaxHeight()) }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                cards.forEach { card -> card(Modifier.fillMaxWidth()) }
            }
        }
    }
}

/**
 * A kind of project: what its library is written on, its release or that it is being built, what it is for, its line
 * in Gradle where it is out, and the way into it.
 */
@Composable
private fun ProjectCard(
    library: Library?,
    text: Words,
    action: Words,
    modifier: Modifier,
    onClick: () -> Unit
) {
    val language = LocalLanguage.current
    val desktop = SiteTheme.layout == SiteLayout.Desktop
    val colors = PantrixTheme.colors
    val code = SiteTheme.colors.code
    Column(
        modifier.landingCard(colors.surface, colors.border, corner = 18.dp).padding(if (desktop) 24.dp else 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PantrixText(
                text = library?.title ?: SWIFT,
                style = display(19.sp, line = 1.25f, spacing = -0.02f),
                color = colors.textPrimary,
                modifier = Modifier.weight(1f).semantics { heading() }
            )
            if (library != null) {
                RoundTag(library.release, colors.success.container, colors.success.onContainer)
            } else {
                RoundTag(HomeSay.BeingBuilt.of(language), colors.warning.container, colors.warning.onContainer)
            }
        }
        PantrixText(
            text = text.of(language),
            style = SiteTheme.type.body,
            color = colors.textSecondary,
            // Side by side the cards are as tall as the tallest, their ways in on one line.
            modifier = if (desktop) Modifier.weight(1f) else Modifier
        )
        if (library != null) {
            PantrixText(
                text = "${library.packageName}:components:${library.release}",
                style = SiteTheme.type.code.copy(fontSize = 12.5.sp),
                color = code.literal,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(code.background)
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            )
        }
        ArrowLink(action.of(language), "homeProject_${library?.key ?: "swiftui"}", onClick)
    }
}

/** What the library being built is written on. */
private const val SWIFT = "SwiftUI"
