package com.pantrixui.site.feature.android

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.clearText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.components.data.diffview.DiffLayout
import com.pantrixui.components.data.diffview.DiffViewColors
import com.pantrixui.components.data.diffview.DiffViewStyle
import com.pantrixui.components.data.diffview.PantrixDiffView
import com.pantrixui.components.data.tag.PantrixTag
import com.pantrixui.components.data.tag.TagStyle
import com.pantrixui.components.data.tag.TagTone
import com.pantrixui.components.elements.button.ButtonColors
import com.pantrixui.components.elements.button.ButtonSize
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.iconbutton.IconButtonSizeStyle
import com.pantrixui.components.elements.iconbutton.IconButtonStyle
import com.pantrixui.components.elements.iconbutton.PantrixIconButton
import com.pantrixui.components.elements.selection.ControlPosition
import com.pantrixui.components.elements.switchbutton.PantrixSwitchButton
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.components.inputs.textarea.PantrixTextArea
import com.pantrixui.components.inputs.textfield.PantrixTextField
import com.pantrixui.foundation.icons.PantrixIcons
import com.pantrixui.foundation.platform.PlatformType
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.foundation.token.iconsize.IconSizeSpec
import com.pantrixui.foundation.token.shape.ShapeRole
import com.pantrixui.foundation.token.shape.ShapeSpec
import com.pantrixui.site.core.designsystem.SiteLayout
import com.pantrixui.site.core.designsystem.SiteTheme
import com.pantrixui.site.core.designsystem.content.Hairline
import com.pantrixui.site.core.designsystem.content.LandingBand
import com.pantrixui.site.core.designsystem.content.OnPlatform
import com.pantrixui.site.core.designsystem.content.PhoneFrame
import com.pantrixui.site.core.designsystem.content.SmallCode
import com.pantrixui.site.core.designsystem.content.dotted
import com.pantrixui.site.core.designsystem.content.landingCard
import com.pantrixui.site.core.designsystem.content.landingHeading
import com.pantrixui.site.core.designsystem.content.live
import com.pantrixui.site.core.designsystem.content.siteName
import com.pantrixui.site.core.designsystem.sized
import com.pantrixui.site.core.i18n.LocalLanguage
import com.pantrixui.site.core.model.Library

/** The line that installs the library, dark in both themes, and its copy button. */
@Composable
internal fun InstallLine(
    copied: Boolean,
    onAction: (AndroidAction) -> Unit,
    modifier: Modifier
) {
    val code = SiteTheme.colors.code
    Row(
        modifier
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(code.background)
            .border(1.dp, code.line, RoundedCornerShape(12.dp))
            .padding(start = 14.dp, end = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PantrixText(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = code.annotation)) { append("implementation") }
                append("(")
                withStyle(SpanStyle(color = code.literal)) { append("\"${AndroidSay.COORDINATES}\"") }
                append(")")
            },
            style = SiteTheme.type.code.copy(fontSize = if (SiteTheme.layout == SiteLayout.Tablet) 13.sp else 12.sp),
            color = code.text,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())
        )
        PantrixIconButton(
            imageVector = if (copied) PantrixIcons.Check else PantrixIcons.Copy,
            contentDescription = (if (copied) AndroidSay.Copied else AndroidSay.CopyInstall).of(LocalLanguage.current),
            onClick = { onAction(AndroidAction.CopyInstall) },
            size = ButtonSize.Medium,
            shape = RoundedCornerShape(9.dp),
            colors = ButtonColors(container = code.selectedTab, content = code.onSelectedTab),
            style = IconButtonStyle(
                medium = IconButtonSizeStyle(size = 36.dp, iconSize = IconSizeSpec.Fixed(14.dp))
            ),
            tagKey = "androidCopyInstall"
        )
    }
}

/**
 * The live stage: a phone with a review being written, drawn by Pantrix's own components as Android draws them, its
 * code beside it where there is room, and what Android's conventions are.
 */
@Composable
internal fun Stage(modifier: Modifier) {
    val language = LocalLanguage.current
    val phone = SiteTheme.layout == SiteLayout.Phone
    val colors = PantrixTheme.colors
    val shape = RoundedCornerShape(if (phone) 24.dp else 28.dp)
    Column(
        modifier
            .clip(shape)
            .background(SiteTheme.colors.canvas)
            .dotted(colors.border)
            .border(1.dp, colors.border, shape)
            .padding(horizontal = if (phone) 14.dp else 22.dp, vertical = if (phone) 20.dp else 22.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Its dark edge is of the ground's own shade in the dark theme: a line around it keeps the phone's shape.
            PhoneFrame(Modifier.live().border(1.dp, colors.borderStrong, PHONE_SHAPE)) {
                OnPlatform(PlatformType.Android) { ReviewForm() }
            }
            if (!phone) {
                CodeCard(AndroidSay.REVIEW_FILE, Modifier.weight(1f, fill = false).widthIn(max = 360.dp)) {
                    SmallCode(AndroidSay.ReviewCode, textSize = 12.sp, line = CODE_LINE, corner = 0.dp)
                }
            }
        }
        PantrixText(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = colors.textPrimary, fontWeight = FontWeight.Bold)) {
                    append("${PlatformType.Android.siteName}: ")
                }
                append(AndroidSay.Conventions.of(language))
            },
            style = SiteTheme.type.bodySmall.sized(13.sp),
            color = colors.textSecondary
        )
    }
}

/** A review being written on the phone's screen: its title, its comment, whether it carries a name, its buttons. */
@Composable
private fun ReviewForm() {
    val language = LocalLanguage.current
    // The words are the page's language's: another language starts the form again in its words.
    val title = remember(language) { TextFieldState(AndroidSay.TitleValue.of(language)) }
    val comment = remember(language) { TextFieldState(AndroidSay.CommentValue.of(language)) }
    var named by rememberSaveable { mutableStateOf(true) }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // The phone's camera, over its screen.
        Box(Modifier.fillMaxWidth().height(22.dp), contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.size(9.dp).background(SiteTheme.colors.sketch.frame, CircleShape))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            PantrixText(
                text = AndroidSay.WriteReview.of(language),
                style = landingHeading(16.sp, line = 1.4f, spacing = -0.02f),
                color = PantrixTheme.colors.textPrimary,
                modifier = Modifier.weight(1f)
            )
            PantrixTag(
                text = AndroidSay.Verified.of(language),
                tone = TagTone.Success,
                style = TagStyle(shape = ShapeRole.Full),
                tagKey = "androidVerified"
            )
        }
        PantrixTextField(
            state = title,
            label = AndroidSay.Title.of(language),
            modifier = Modifier.fillMaxWidth(),
            tagKey = "androidTitle"
        )
        PantrixTextArea(
            state = comment,
            label = AndroidSay.Comment.of(language),
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            maxLines = 3,
            resizable = false,
            tagKey = "androidComment"
        )
        PantrixSwitchButton(
            checked = named,
            onCheckedChange = { named = it },
            modifier = Modifier.fillMaxWidth(),
            label = AndroidSay.PostWithName.of(language),
            controlPosition = ControlPosition.End,
            tagKey = "androidNamed"
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            PantrixButton(
                text = AndroidSay.Cancel.of(language),
                onClick = { comment.clearText() },
                variant = ButtonVariant.Outline,
                modifier = Modifier.weight(1f),
                tagKey = "androidCancel"
            )
            PantrixButton(
                text = AndroidSay.Send.of(language),
                onClick = {},
                modifier = Modifier.weight(SEND_SHARE),
                tagKey = "androidSend"
            )
        }
        // The bar at the screen's foot, by which the system's gestures are made.
        Box(Modifier.fillMaxWidth().weight(1f).padding(bottom = 8.dp), contentAlignment = Alignment.BottomCenter) {
            Box(Modifier.size(92.dp, 4.dp).background(PantrixTheme.colors.borderStrong, CircleShape))
        }
    }
}

/** What the two libraries differ in, Jetpack Compose's column marked: a phone's rows have their name over the two. */
@Composable
internal fun Compare() {
    val language = LocalLanguage.current
    val phone = SiteTheme.layout == SiteLayout.Phone
    val colors = PantrixTheme.colors
    LandingBand(sectionPadding(), gap = 28.dp) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            SectionTitle(AndroidSay.CompareTitle)
            SectionLead(AndroidSay.CompareLead)
        }
        Column(Modifier.fillMaxWidth().landingCard(colors.surface, colors.border, corner = 16.dp)) {
            if (phone) {
                Row(Modifier.fillMaxWidth().background(colors.primary.container)) {
                    Cell(Library.Android.title, Modifier.weight(1f), colors.primary.onContainer, HEAD)
                    Cell(AndroidSay.Multiplatform.of(language), Modifier.weight(1f), colors.textPrimary, HEAD)
                }
                AndroidSay.Rows.forEachIndexed { index, row ->
                    if (index > 0) Hairline()
                    PhoneRow(row)
                }
            } else {
                WideRow(
                    name = "",
                    android = Library.Android.title,
                    multiplatform = Library.Multiplatform.title,
                    head = true
                )
                AndroidSay.Rows.forEach { row ->
                    WideRow(
                        name = row.name.of(language),
                        android = row.android.of(language),
                        multiplatform = row.multiplatform.of(language),
                        code = row.code
                    )
                }
            }
        }
    }
}

/** A row of a desktop's and a tablet's table: its name, then the two libraries', a hairline over it but the head. */
@Composable
private fun WideRow(
    name: String,
    android: String,
    multiplatform: String,
    head: Boolean = false,
    code: Boolean = false
) {
    val colors = PantrixTheme.colors
    Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
        listOf(
            Triple(name, NAME_SHARE, colors.textPrimary),
            Triple(android, ANDROID_SHARE, if (head) colors.primary.onContainer else colors.textPrimary),
            Triple(
                multiplatform,
                1f - NAME_SHARE - ANDROID_SHARE,
                if (head || code) colors.textPrimary else colors.textSecondary
            )
        ).forEachIndexed { index, (text, share, color) ->
            Column(
                Modifier
                    .weight(share)
                    .fillMaxHeight()
                    .background(if (index == 1) colors.primary.container else Color.Transparent)
            ) {
                if (!head) Hairline()
                val weight = when {
                    head || index == 0 -> HEAD
                    index == 1 -> FontWeight.Bold
                    else -> FontWeight.Medium
                }
                Cell(text, Modifier, color, weight, code = code && index > 0)
            }
        }
    }
}

/** A phone's row: its name, and the two libraries' side by side under it. */
@Composable
private fun PhoneRow(row: Difference) {
    val language = LocalLanguage.current
    val colors = PantrixTheme.colors
    Column(Modifier.fillMaxWidth()) {
        PantrixText(
            text = row.name.of(language),
            style = SiteTheme.type.bodySmall.sized(12.5.sp).copy(fontWeight = FontWeight.Bold),
            color = SiteTheme.colors.muted,
            modifier = Modifier.padding(start = 12.dp, end = 12.dp, top = 12.dp)
        )
        Row(Modifier.padding(bottom = 10.dp)) {
            Cell(row.android.of(language), Modifier.weight(1f), colors.textPrimary, FontWeight.Bold, row.code)
            Cell(
                row.multiplatform.of(language),
                Modifier.weight(1f),
                if (row.code) colors.textPrimary else colors.textSecondary,
                FontWeight.Medium,
                row.code
            )
        }
    }
}

/** What a cell of the table says, in the code's type where it is a name of the code. */
@Composable
private fun Cell(
    text: String,
    modifier: Modifier,
    color: Color,
    weight: FontWeight,
    code: Boolean = false
) {
    val layout = SiteTheme.layout
    val size: TextUnit = if (layout == SiteLayout.Phone) 13.5.sp else 15.sp
    PantrixText(
        text = text,
        style = if (code) {
            SiteTheme.type.inlineCode.sized((size.value * CODE_SIZE).sp).copy(fontWeight = FontWeight.SemiBold)
        } else {
            SiteTheme.type.body.sized(size).copy(fontWeight = weight)
        },
        color = color,
        modifier = modifier.padding(
            horizontal = when (layout) {
                SiteLayout.Desktop -> 20.dp
                SiteLayout.Tablet -> 16.dp
                SiteLayout.Phone -> 12.dp
            },
            vertical = if (layout == SiteLayout.Phone) (if (weight == HEAD) 12.dp else 2.dp) else 14.dp
        )
    )
}

/** The same screen in the two libraries, the lines that change on the grounds of what goes and what comes. */
@Composable
internal fun ScreenDiff(
    title: String,
    modifier: Modifier
) {
    val code = SiteTheme.colors.code
    CodeCard(title, modifier) {
        PantrixDiffView(
            before = AndroidSay.Before,
            after = AndroidSay.After,
            layout = DiffLayout.Unified,
            context = null,
            softWrap = false,
            lineNumbers = false,
            style = DiffViewStyle(
                shape = ShapeSpec.Fixed(RoundedCornerShape(0.dp)),
                horizontalPadding = 14.dp,
                verticalPadding = 14.dp,
                borderWidth = 0.dp
            ),
            colors = DiffViewColors(
                container = code.background,
                text = code.text,
                border = code.line,
                removed = REMOVED,
                removedContent = code.text,
                removedWord = REMOVED_WORD,
                added = ADDED,
                addedContent = code.text,
                addedWord = ADDED_WORD
            ),
            tagKey = "androidScreen"
        )
    }
}

/** Code on its dark ground, under a header that names it: a file, or what the two sides of a change are. */
@Composable
private fun CodeCard(
    title: String,
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    val code = SiteTheme.colors.code
    val shape = RoundedCornerShape(14.dp)
    Column(modifier.clip(shape).background(code.background).border(1.dp, code.line, shape)) {
        PantrixText(
            text = title,
            style = SiteTheme.type.button.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold),
            color = code.comment,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        )
        Hairline(color = code.line)
        content()
    }
}

/** [text] with what stands between backticks in the site's code type, in the text's own colour. */
@Composable
internal fun withCodeIn(text: String): AnnotatedString {
    val span = SpanStyle(
        fontFamily = SiteTheme.type.inlineCode.fontFamily,
        fontSize = 12.75.sp,
        fontWeight = FontWeight.SemiBold,
        color = PantrixTheme.colors.textPrimary
    )
    return buildAnnotatedString {
        text.split('`').forEachIndexed { index, part ->
            if (index % 2 == 0) append(part) else withStyle(span) { append(part) }
        }
    }
}

/** How the table's width is shared between a row's name and Jetpack Compose's column; the rest is the other's. */
private const val NAME_SHARE = 0.2f
private const val ANDROID_SHARE = 0.42f

/** The weight of the table's head and of its rows' names. */
private val HEAD = FontWeight.ExtraBold

/** A name of the code's size, in the size of the words around it. */
private const val CODE_SIZE = 0.88f

/** The corners of the phone the form is drawn on. */
private val PHONE_SHAPE = RoundedCornerShape(36.dp)

/** How far apart the code's lines are, in their size. */
private const val CODE_LINE = 1.75f

/** How much wider the form's "Send" is than its "Cancel". */
private const val SEND_SHARE = 1.4f

/** The grounds of a line taken out and of one put in on the site's dark code, and of the words that changed in them. */
private val REMOVED = Color(0xFF4A2530)
private val REMOVED_WORD = Color(0xFF7A3548)
private val ADDED = Color(0xFF17392F)
private val ADDED_WORD = Color(0xFF23614B)
