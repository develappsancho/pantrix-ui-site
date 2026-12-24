package com.pantrixui.site.core.designsystem.content

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.site.core.designsystem.SiteTheme
import com.pantrixui.site.core.designsystem.chrome.LocalLibrary
import com.pantrixui.site.core.designsystem.sized
import com.pantrixui.site.core.i18n.LocalLanguage
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Span
import com.pantrixui.site.core.model.Words

/** What a page written for Compose Multiplatform tells a reader who has chosen Jetpack Compose. */
enum class LibraryNote {
    /** Its code holds but for its packages and its resources: a guide, the foundations, the theme builder. */
    Code,

    /** The other library's assistants have a server and a skill of their own, on another page. */
    Assistants,

    /** The other library's changes are in a changelog of its own. */
    Changes
}

/**
 * The line at the top of a page that is Compose Multiplatform's alone, for a reader who has chosen Jetpack Compose in
 * the header: what of it holds for their app, or where theirs is. With Compose Multiplatform chosen it draws nothing.
 *
 * @param note what the line says.
 * @param onLink what a link in it does, given where it leads.
 * @param modifier the line's modifier.
 * @param room the room around it, there with the line alone.
 */
@Composable
fun LibraryNotice(
    note: LibraryNote,
    onLink: (String) -> Unit,
    modifier: Modifier = Modifier,
    room: PaddingValues = PaddingValues(bottom = 24.dp)
) {
    if (LocalLibrary.current == Library.Multiplatform) return
    val language = LocalLanguage.current
    val shape = RoundedCornerShape(12.dp)
    val say = Say.getValue(note)
    Box(
        modifier
            .padding(room)
            .fillMaxWidth()
            .background(PantrixTheme.colors.primary.container, shape)
            .border(1.dp, SiteTheme.colors.accentLine, shape)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        RichText(
            spans = listOf(Span.Text(TITLE.of(language) + " ", strong = true)) + say.map { it(language) },
            onLink = onLink,
            style = SiteTheme.type.body.sized(14.sp),
            strongColor = PantrixTheme.colors.textPrimary,
            codeSize = 12.5.sp
        )
    }
}

/** [LibraryNotice] at the top of a page of bands, no wider than what they hold. */
@Composable
fun LibraryNoticeBand(
    note: LibraryNote,
    onLink: (String) -> Unit
) {
    if (LocalLibrary.current == Library.Multiplatform) return
    LandingBand(PaddingValues(start = landingGutter, end = landingGutter, top = 20.dp)) {
        LibraryNotice(note, onLink, room = PaddingValues())
    }
}

private val TITLE = Words("This page is Compose Multiplatform’s.", "Bu sayfa Compose Multiplatform'undur.")

private fun text(
    english: String,
    turkish: String
): (Language) -> Span = { Span.Text(Words(english, turkish).of(it)) }

private fun code(text: String): (Language) -> Span = { Span.Code(text) }

private fun link(
    english: String,
    turkish: String,
    href: String
): (Language) -> Span =
    { Span.Link(listOf(Span.Text(Words(english, turkish).of(it))), href) }

/** What each line says after its first sentence, a part at a time. */
private val Say: Map<LibraryNote, List<(Language) -> Span>> = mapOf(
    LibraryNote.Code to listOf(
        text(
            "In an Android app on Jetpack Compose the package is ",
            "Jetpack Compose'la yazılan bir Android uygulamasında paket "
        ),
        code(Library.Android.packageName),
        text(", and ", "'dir ve "),
        code("R"),
        text(" stands for ", ", "),
        code("Res"),
        text(".", "'in yerini tutar.")
    ),
    LibraryNote.Assistants to listOf(
        text(
            "The library for Jetpack Compose has a server and a skill of its own: ",
            "Jetpack Compose kütüphanesinin kendi sunucusu ve kendi becerisi var: "
        ),
        link("set them up", "onları kurun", "/docs/ai-assistants"),
        text(".", ".")
    ),
    LibraryNote.Changes to listOf(
        text(
            "The library for Jetpack Compose has numbers and a changelog of its own: ",
            "Jetpack Compose kütüphanesinin kendi numaraları ve kendi değişiklik günlüğü var: "
        ),
        link("its releases", "sürümleri", "${LibraryFacts.ANDROID_REPOSITORY}/releases"),
        text(".", ".")
    )
)
