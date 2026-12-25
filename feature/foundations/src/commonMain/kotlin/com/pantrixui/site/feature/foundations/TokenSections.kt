package com.pantrixui.site.feature.foundations

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.icons.PantrixIcons
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.density.PantrixDensity
import com.pantrixui.foundation.token.shadow.pantrixShadow
import com.pantrixui.foundation.token.shape.PantrixShapes
import com.pantrixui.site.core.designsystem.PantrixPreset
import com.pantrixui.site.core.designsystem.SiteLayout
import com.pantrixui.site.core.designsystem.SiteTheme
import com.pantrixui.site.core.designsystem.chrome.LocalLibrary
import com.pantrixui.site.core.designsystem.chrome.orOfAndroid
import com.pantrixui.site.core.designsystem.chrome.orOfIos
import com.pantrixui.site.core.i18n.LocalLanguage
import com.pantrixui.site.core.model.FoundationSection
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.entryName
import com.pantrixui.site.core.model.measuredIn
import com.pantrixui.site.core.model.unit
import kotlin.math.roundToInt

/** The type: each of the theme's roles saying something in itself, with its size, its line and its weight. */
@Composable
internal fun TypeSection(modifier: Modifier) {
    val language = LocalLanguage.current
    val layout = SiteTheme.layout
    val type = PantrixTheme.typography
    val roles = listOf(
        "display" to type.display,
        "headline" to type.headline,
        "title" to type.title,
        "callout" to type.callout,
        "body" to type.body,
        "label" to type.label,
        "footnote" to type.footnote,
        "caption" to type.caption,
        "code" to type.code
    )
    Section(FoundationSection.Type.title.of(language), modifier) {
        if (layout != SiteLayout.Phone) {
            val lead = if (layout == SiteLayout.Desktop) {
                FoundationsSay.TypeLead.orOfAndroid(FoundationsSay.TypeLeadOnAndroid)
                    .orOfIos(FoundationsSay.TypeLeadOnIos)
            } else {
                FoundationsSay.TypeLeadShort.orOfAndroid(FoundationsSay.TypeLeadShortOnAndroid)
                    .orOfIos(FoundationsSay.TypeLeadShortOnAndroid)
            }
            Lead(lead.of(language))
        }
        Framed {
            roles.forEachIndexed { index, (name, style) ->
                if (index > 0) Hairline()
                TypeRow(name, style, large = index < LARGE_ROLES)
            }
        }
    }
}

/** A type role's row: its name and measures, and a sentence in it; on a phone the measures beside a small one. */
@Composable
private fun TypeRow(
    name: String,
    style: TextStyle,
    large: Boolean
) {
    val language = LocalLanguage.current
    val layout = SiteTheme.layout
    val said = FoundationsSay.samples.getValue(name)
    val sample = when (name) {
        "display" -> said.orOfAndroid(FoundationsSay.DisplayOnAndroid).orOfIos(FoundationsSay.DisplayOnIos)
        "code" -> said.orOfIos(FoundationsSay.CodeInSwift)
        else -> said
    }.of(language)
    val spec = "$name · ${style.fontSize.value.roundToInt()}/${style.lineHeight.value.roundToInt()}" +
        if (layout == SiteLayout.Tablet) "" else weightName(style.fontWeight)?.let { " $it" }.orEmpty()
    val specStyle = mono(if (layout == SiteLayout.Desktop) 12.sp else 11.5.sp)
    val muted = SiteTheme.colors.muted
    val ink = PantrixTheme.colors.textPrimary
    when {
        layout != SiteLayout.Phone -> Row(
            Modifier.fillMaxWidth().padding(
                horizontal = if (layout == SiteLayout.Desktop) 20.dp else 18.dp,
                vertical = if (large) 18.dp else 14.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            PantrixText(
                text = spec,
                style = specStyle,
                color = muted,
                modifier = Modifier.width(if (layout == SiteLayout.Desktop) 156.dp else 120.dp)
            )
            PantrixText(text = sample, style = style, color = ink, modifier = Modifier.weight(1f))
        }

        large -> Column(
            Modifier.fillMaxWidth().padding(14.dp, 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            PantrixText(text = spec, style = mono(11.sp), color = muted)
            PantrixText(text = sample, style = style, color = ink)
        }

        else -> Row(Modifier.fillMaxWidth().padding(14.dp, 12.dp), verticalAlignment = Alignment.CenterVertically) {
            PantrixText(
                text = if (name == "code") "typography.code" else sample,
                style = style,
                color = ink,
                modifier = Modifier.weight(1f)
            )
            PantrixText(
                text = spec.substringBefore(" ·").let {
                    "$it · ${spec.substringAfter("· ")}"
                },
                style = mono(11.sp),
                color = muted
            )
        }
    }
}

/** What the design calls a weight beside a role's measures: none for the body's own. */
private fun weightName(weight: FontWeight?): String? = when (weight) {
    FontWeight.ExtraBold -> "ExtraBold"
    FontWeight.Bold -> "Bold"
    FontWeight.SemiBold -> "SemiBold"
    else -> null
}

/** The spacing: the theme's steps, each with its size and a bar as long as it. */
@Composable
internal fun SpacingSection(modifier: Modifier) {
    val language = LocalLanguage.current
    val layout = SiteTheme.layout
    val spacing = PantrixTheme.spacing
    val steps = listOf(
        "none" to spacing.none,
        "xs" to spacing.xs,
        "sm" to spacing.sm,
        "md" to spacing.md,
        "lg" to spacing.lg,
        "xl" to spacing.xl,
        "xxl" to spacing.xxl
    )
    Section(FoundationSection.Spacing.title.of(language), modifier) {
        when (layout) {
            SiteLayout.Desktop -> {
                Lead(
                    FoundationsSay.SpacingLeadStart.of(language),
                    if (LocalLibrary.current == Library.Ios) "theme.spacing" else "PantrixTheme.spacing",
                    FoundationsSay.SpacingLeadEnd.of(language)
                )
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    steps.forEach { (name, size) -> SpacingRow(name, size, nameWidth = 90.dp, valueWidth = 48.dp) }
                }
            }

            SiteLayout.Tablet -> {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Bottom) {
                    steps.forEach { (name, size) ->
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Bar(size, horizontal = false)
                            PantrixText(
                                text = name,
                                style = mono(12.sp, FontWeight.SemiBold),
                                color = PantrixTheme.colors.textPrimary
                            )
                            PantrixText(
                                text = "${size.value.roundToInt()}${LocalLibrary.current.unit}",
                                style = strong(12.sp, FontWeight.Medium),
                                color = SiteTheme.colors.muted
                            )
                        }
                    }
                }
                Note(FoundationsSay.SpacingTablet.measuredIn(LocalLibrary.current).of(language))
            }

            SiteLayout.Phone -> {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    steps.drop(1).forEach { (name, size) ->
                        SpacingRow(name, size, nameWidth = 48.dp, valueWidth = 40.dp)
                    }
                }
                Note(FoundationsSay.SpacingPhone.measuredIn(LocalLibrary.current).of(language))
            }
        }
    }
}

@Composable
private fun SpacingRow(
    name: String,
    size: Dp,
    nameWidth: Dp,
    valueWidth: Dp
) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
        PantrixText(
            text = name,
            style = mono(12.5.sp, FontWeight.SemiBold),
            color = PantrixTheme.colors.textPrimary,
            modifier = Modifier.width(nameWidth)
        )
        PantrixText(
            text = "${size.value.roundToInt()}${LocalLibrary.current.unit}",
            style = strong(13.sp, FontWeight.Medium),
            color = SiteTheme.colors.muted,
            modifier = Modifier.width(valueWidth)
        )
        Bar(size, horizontal = true)
    }
}

/** A step's bar: four times its size along a row, or its size across a tablet's column; nought is a thin line. */
@Composable
private fun Bar(
    size: Dp,
    horizontal: Boolean
) {
    if (size == 0.dp) {
        Box(Modifier.width(2.dp).height(if (horizontal) 20.dp else 32.dp).background(PantrixTheme.colors.borderStrong))
    } else {
        Box(
            Modifier
                .width(if (horizontal) size * BAR_SCALE else size)
                .height(if (horizontal) 20.dp else 32.dp)
                .background(SiteTheme.colors.accentLine, RoundedCornerShape(4.dp))
        )
    }
}

/** The shapes: each of the preset's roundings drawn, with Pantrix's own beside its measure. */
@Composable
internal fun ShapeSection(modifier: Modifier) {
    val language = LocalLanguage.current
    val layout = SiteTheme.layout
    val brand = PantrixPreset.shapes()
    val own = PantrixShapes()
    val roles = listOf(
        Triple("ExtraSmall", brand.xs, own.xs),
        Triple("Small", brand.sm, own.sm),
        Triple("Medium", brand.md, own.md),
        Triple("Large", brand.lg, own.lg),
        Triple("ExtraLarge", brand.xl, own.xl)
    )
    Section(FoundationSection.Shape.title.of(language), modifier) {
        if (layout == SiteLayout.Desktop) {
            Lead(
                FoundationsSay.ShapeLeadStart.of(language),
                roleName("ShapeRole"),
                FoundationsSay.ShapeLeadEnd.of(language)
            )
        }
        val columns = if (layout == SiteLayout.Phone) PHONE_SHAPES else roles.size + 1
        val pill = if (layout == SiteLayout.Desktop) FoundationsSay.APill else FoundationsSay.APillShort
        val library = LocalLibrary.current
        val tiles = roles.map { (name, shape, pantrix) ->
            val measure = when (layout) {
                SiteLayout.Desktop -> "${radius(shape)}${library.unit} · Pantrix ${radius(pantrix)}${library.unit}"
                else -> "${radius(shape)} · ${radius(pantrix)}${library.unit}"
            }
            Triple(library.entryName(name), measure, shape)
        } + Triple(library.entryName("Full"), pill.of(language), PantrixTheme.shapes.full)
        Grid(tiles, columns, gap = if (layout == SiteLayout.Desktop) 14.dp else 12.dp) { (name, measure, shape), tile ->
            ShapeTile(name, measure, shape, tile)
        }
        if (layout == SiteLayout.Tablet) Note(FoundationsSay.ShapeFoot.of(language), muted = true)
    }
}

@Composable
private fun ShapeTile(
    name: String,
    measure: String,
    shape: Shape,
    modifier: Modifier
) {
    val layout = SiteTheme.layout
    Column(modifier, verticalArrangement = Arrangement.spacedBy(if (layout == SiteLayout.Desktop) 8.dp else 6.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(
                    when (layout) {
                        SiteLayout.Desktop -> 84.dp
                        SiteLayout.Tablet -> 76.dp
                        SiteLayout.Phone -> 72.dp
                    }
                )
                .background(PantrixTheme.colors.primary.container, shape)
                .border(2.dp, PantrixTheme.colors.primary.color, shape)
        )
        PantrixText(
            text = name,
            style = strong(
                if (layout ==
                    SiteLayout.Desktop
                ) {
                    14.sp
                } else {
                    13.sp
                }
            ),
            color = PantrixTheme.colors.textPrimary
        )
        PantrixText(
            text = measure,
            style = strong(
                if (layout ==
                    SiteLayout.Desktop
                ) {
                    12.5.sp
                } else {
                    12.sp
                },
                FontWeight.Medium
            ),
            color = SiteTheme.colors.muted
        )
    }
}

/** A rounding's radius in dp, read from the shape as it is drawn at one pixel to a dp. */
private fun radius(shape: Shape): Int {
    val corner = (shape as? CornerBasedShape)?.topStart ?: return 0
    return corner.toPx(Size(SHAPE_PROBE, SHAPE_PROBE), Density(1f)).roundToInt()
}

/** The icon sizes: one icon at each of the scale's steps. */
@Composable
internal fun IconSizeSection(modifier: Modifier) {
    val language = LocalLanguage.current
    val layout = SiteTheme.layout
    val sizes = PantrixTheme.iconSizes
    val steps = listOf("xs" to sizes.xs, "sm" to sizes.sm, "md" to sizes.md, "lg" to sizes.lg, "xl" to sizes.xl)
    Section(FoundationSection.IconSize.title.of(language), modifier) {
        if (layout == SiteLayout.Desktop) {
            Lead(
                FoundationsSay.IconSizeLeadStart.of(language),
                roleName("IconSizeRole"),
                FoundationsSay.IconSizeLeadEnd.of(language)
            )
        }
        Steps(steps, onGround = false) { (name, size), tile ->
            StepCard(
                name = name,
                measure = "${size.value.roundToInt()}${LocalLibrary.current.unit}",
                modifier = tile.border(1.dp, PantrixTheme.colors.border, STEP_SHAPE)
            ) {
                PantrixIcon(
                    imageVector = PantrixIcons.Bell,
                    contentDescription = null,
                    tint = PantrixTheme.colors.primary.color,
                    size = size
                )
            }
        }
    }
}

/** The elevation: a card at each of the theme's heights over the page's ground. */
@Composable
internal fun ElevationSection(modifier: Modifier) {
    val language = LocalLanguage.current
    val elevation = PantrixTheme.elevation
    val steps = listOf(
        "none" to elevation.none,
        "sm" to elevation.sm,
        "md" to elevation.md,
        "lg" to elevation.lg,
        "xl" to elevation.xl
    )
    Section(FoundationSection.Elevation.title.of(language), modifier) {
        Steps(steps, onGround = true) { (name, height), tile ->
            val flat = height == 0.dp
            val edge = if (flat) ", ${FoundationsSay.ABorder.of(language)}" else ""
            StepCard(
                name = name,
                measure = "${height.value.roundToInt()}${LocalLibrary.current.unit}$edge",
                modifier = tile.then(
                    if (flat) {
                        Modifier.border(1.dp, PantrixTheme.colors.border, STEP_SHAPE)
                    } else {
                        Modifier.shadow(height, STEP_SHAPE)
                    }
                )
            )
        }
    }
}

/** The shadows: a card under each of the theme's, over the page's ground, with how its widest layer falls. */
@Composable
internal fun ShadowSection(modifier: Modifier) {
    val language = LocalLanguage.current
    val shadows = PantrixTheme.shadows
    val steps = listOf(
        "xs" to shadows.xs,
        "sm" to shadows.sm,
        "md" to shadows.md,
        "lg" to shadows.lg,
        "xl" to shadows.xl
    )
    Section(FoundationSection.Shadow.title.of(language), modifier) {
        if (SiteTheme.layout == SiteLayout.Desktop) {
            Lead(
                FoundationsSay.ShadowLeadStart.of(language),
                roleName("ShadowRole"),
                FoundationsSay.ShadowLeadEnd.orOfAndroid(FoundationsSay.ShadowLeadEndOnAndroid)
                    .orOfIos(FoundationsSay.ShadowLeadEndOnAndroid)
                    .of(language)
            )
        }
        Steps(steps, onGround = true) { (name, shadow), tile ->
            val widest = shadow.layers.maxBy { it.blur }
            StepCard(
                name = name,
                measure = "y ${widest.offsetY.value.roundToInt()} · ${FoundationsSay.Blur.of(language)} " +
                    "${widest.blur.value.roundToInt()}${LocalLibrary.current.unit}",
                modifier = tile.pantrixShadow(shadow, STEP_SHAPE)
            )
        }
    }
}

/**
 * The five [steps] of a scale, a card each: side by side, and two to a row on a phone with the last across its own.
 *
 * @param onGround whether they stand on the page's ground, which a card lifts off, or on the page itself.
 */
@Composable
private fun <T> Steps(
    steps: List<T>,
    onGround: Boolean,
    card: @Composable (T, Modifier) -> Unit
) {
    val layout = SiteTheme.layout
    val ground = if (onGround) {
        Modifier.background(SiteTheme.colors.canvas, RoundedCornerShape(16.dp)).padding(
            when (layout) {
                SiteLayout.Desktop -> 28.dp
                SiteLayout.Tablet -> 24.dp
                SiteLayout.Phone -> 18.dp
            }
        )
    } else {
        Modifier
    }
    Box(Modifier.fillMaxWidth().then(ground)) {
        if (layout == SiteLayout.Phone) {
            Grid(steps.dropLast(1), columns = 2, gap = 14.dp, last = steps.last(), tile = card)
        } else {
            Grid(steps, columns = steps.size, gap = if (layout == SiteLayout.Desktop) 18.dp else 14.dp, tile = card)
        }
    }
}

/** A step of a scale: its name and its measure on a card, with what [mark] draws beside them. */
@Composable
private fun StepCard(
    name: String,
    measure: String,
    modifier: Modifier,
    mark: (@Composable () -> Unit)? = null
) {
    val layout = SiteTheme.layout
    val words: @Composable () -> Unit = {
        PantrixText(text = name, style = mono(12.5.sp, FontWeight.SemiBold), color = PantrixTheme.colors.textPrimary)
        PantrixText(text = measure, style = strong(12.5.sp, FontWeight.Medium), color = SiteTheme.colors.muted)
    }
    val card = modifier
        .height(
            when (layout) {
                SiteLayout.Desktop -> 96.dp
                SiteLayout.Tablet -> 86.dp
                SiteLayout.Phone -> 72.dp
            }
        )
        .background(PantrixTheme.colors.surface, STEP_SHAPE)
        .padding(horizontal = 14.dp, vertical = 12.dp)
    if (mark != null) {
        Row(card, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.SpaceBetween) { words() }
            mark()
        }
    } else if (layout == SiteLayout.Phone) {
        Row(card, horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) { words() }
    } else {
        Column(card, verticalArrangement = Arrangement.SpaceBetween) { words() }
    }
}

/** The motion: a dot for each of the theme's durations, sent along its track when the button plays them. */
@Composable
internal fun MotionSection(
    state: FoundationsUiState,
    onAction: (FoundationsAction) -> Unit,
    modifier: Modifier
) {
    val language = LocalLanguage.current
    val layout = SiteTheme.layout
    val phone = layout == SiteLayout.Phone
    val motion = PantrixTheme.motion
    val durations = listOf("fast" to motion.fast, "normal" to motion.normal, "slow" to motion.slow)
    val play: @Composable (Modifier) -> Unit = { buttonModifier ->
        PantrixButton(
            onClick = { onAction(FoundationsAction.Play) },
            contentDescription = FoundationsSay.Play.of(language),
            modifier = buttonModifier,
            variant = ButtonVariant.Outline,
            tagKey = "playMotion"
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                PantrixIcon(imageVector = PantrixIcons.Play, contentDescription = null, size = 14.dp)
                PantrixText(text = FoundationsSay.Play.of(language), style = SiteTheme.type.button)
            }
        }
    }
    val title = if (phone) FoundationsSay.MotionTitlePhone else FoundationSection.Motion.title
    Section(title.of(language), modifier, aside = if (phone) null else ({ play(Modifier) })) {
        if (layout == SiteLayout.Desktop) Lead(FoundationsSay.MotionLead.of(language))
        val shape = RoundedCornerShape(16.dp)
        Column(
            Modifier
                .fillMaxWidth()
                .border(1.dp, PantrixTheme.colors.border, shape)
                .padding(if (phone) 16.dp else 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            durations.forEach { (name, millis) -> Track("$name · ${millis}ms", millis, state.moved) }
            if (phone) play(Modifier.fillMaxWidth())
        }
        if (phone) DensityButtons()
    }
}

/** A duration's track, its dot at one end or the other, moving between them in that duration. */
@Composable
private fun Track(
    label: String,
    millis: Int,
    moved: Boolean
) {
    val phone = SiteTheme.layout == SiteLayout.Phone
    val easing = PantrixTheme.motion.standardEasing.curve
    val share by animateFloatAsState(if (moved) 1f else 0f, tween(millis, easing = easing), label = "motion")
    val track: @Composable (Modifier) -> Unit = { trackModifier ->
        BoxWithConstraints(
            trackModifier.height(28.dp).background(SiteTheme.colors.hover, RoundedCornerShape(percent = 50))
        ) {
            val travel = maxWidth - DOT - DOT_INSET * 2
            Box(
                Modifier
                    .offset(x = DOT_INSET + travel * share, y = DOT_INSET)
                    .size(DOT)
                    .background(PantrixTheme.colors.primary.color, RoundedCornerShape(percent = 50))
            )
        }
    }
    val name: @Composable (Modifier) -> Unit = { nameModifier ->
        PantrixText(
            text = label,
            style = mono(if (phone) 12.sp else 12.5.sp, FontWeight.SemiBold),
            color = PantrixTheme.colors.textPrimary,
            modifier = nameModifier
        )
    }
    if (phone) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            name(Modifier)
            track(Modifier.fillMaxWidth())
        }
    } else {
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            name(Modifier.width(120.dp))
            track(Modifier.weight(1f))
        }
    }
}

/** The density: the same button in each of the theme's densities, drawn by Pantrix in a theme of that density. */
@Composable
internal fun DensitySection(modifier: Modifier) {
    val language = LocalLanguage.current
    val layout = SiteTheme.layout
    // A phone shows the buttons in its motion's section.
    if (layout == SiteLayout.Phone) return
    Section(FoundationSection.Density.title.of(language), modifier) {
        val lead = if (layout == SiteLayout.Desktop) {
            FoundationsSay.DensityLead.orOfAndroid(FoundationsSay.DensityLeadOnAndroid)
                .orOfIos(FoundationsSay.DensityLeadOnIos)
        } else {
            FoundationsSay.DensityLeadShort.orOfAndroid(FoundationsSay.DensityLeadShortOnAndroid)
                .orOfIos(FoundationsSay.DensityLeadShortOnIos)
        }
        Lead(lead.of(language))
        DensityButtons()
    }
}

@Composable
private fun DensityButtons() {
    val language = LocalLanguage.current
    val phone = SiteTheme.layout == SiteLayout.Phone
    val ground = Modifier
        .fillMaxWidth()
        .background(SiteTheme.colors.canvas, RoundedCornerShape(16.dp))
        .padding(if (phone) 16.dp else 24.dp)
    val each: @Composable (PantrixDensity) -> Unit = { density ->
        PantrixTheme(density = density) {
            PantrixButton(
                text = FoundationsSay.AddToCart.of(language),
                onClick = {},
                tagKey = "density_${density.name.lowercase()}"
            )
        }
    }
    val caption: @Composable (PantrixDensity) -> Unit = { density ->
        PantrixText(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = PantrixTheme.colors.textPrimary, fontWeight = FontWeight.ExtraBold)) {
                    append(LocalLibrary.current.entryName(density.name))
                }
                append(" · ${PantrixTheme.strings.decimal(density.scale, fractionDigits = 2)}")
            },
            style = strong(12.5.sp, FontWeight.Medium),
            color = SiteTheme.colors.muted
        )
    }
    if (phone) {
        Column(ground, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            PantrixDensity.entries.forEach { density ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    each(density)
                    caption(density)
                }
            }
        }
    } else {
        Row(ground, horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
            PantrixDensity.entries.forEach { density ->
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    each(density)
                    caption(density)
                }
            }
        }
    }
}

/** A role's type as the library's code names it: `ShapeRole`, with the prefix every type has in Swift. */
@Composable
private fun roleName(name: String): String = if (LocalLibrary.current == Library.Ios) "Pantrix$name" else name

/** A frame around rows: a line around them and the room's corners. */
@Composable
private fun Framed(content: @Composable () -> Unit) {
    val shape = RoundedCornerShape(if (SiteTheme.layout == SiteLayout.Phone) 14.dp else 16.dp)
    Column(Modifier.fillMaxWidth().clip(shape).border(1.dp, PantrixTheme.colors.border, shape)) { content() }
}

@Composable
private fun Hairline() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(SiteTheme.colors.hairline))
}

/** A short note under a section's tokens. */
@Composable
private fun Note(
    text: String,
    muted: Boolean = false
) {
    PantrixText(
        text = text,
        style = strong(if (muted) 13.sp else 14.sp, FontWeight.Medium),
        color = if (muted) SiteTheme.colors.muted else PantrixTheme.colors.textSecondary
    )
}

/** [items] drawn by [tile] in rows of [columns], each [gap] apart, and [last] across the whole of a row of its own. */
@Composable
private fun <T> Grid(
    items: List<T>,
    columns: Int,
    gap: Dp,
    last: T? = null,
    tile: @Composable (T, Modifier) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
        items.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { item -> tile(item, Modifier.weight(1f)) }
                repeat(columns - row.size) { Box(Modifier.weight(1f)) }
            }
        }
        if (last != null) tile(last, Modifier.fillMaxWidth())
    }
}

/** How many of the type roles are shown large on a phone, their sentence under their measures. */
private const val LARGE_ROLES = 5
private const val PHONE_SHAPES = 3
private const val BAR_SCALE = 4
private const val SHAPE_PROBE = 1000f
private val STEP_SHAPE = RoundedCornerShape(14.dp)
private val DOT = 20.dp
private val DOT_INSET = 4.dp
