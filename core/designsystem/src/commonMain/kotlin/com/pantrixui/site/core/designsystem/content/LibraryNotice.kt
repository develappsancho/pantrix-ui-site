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
import com.pantrixui.site.core.model.Span
import com.pantrixui.site.core.model.Words

/** What a page of Compose Multiplatform's alone tells a reader who has chosen another library. */
enum class LibraryNote {
    /** It is a copy of files of Compose Multiplatform's repository; the other libraries have their own. */
    Files,

    /** What it solves is not met in the reader's app: a guide about a browser, or a desktop's window. */
    Elsewhere
}

/**
 * The line at the top of a page that is Compose Multiplatform's alone, for a reader who has chosen another library in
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
    val library = LocalLibrary.current
    if (library == Library.Multiplatform) return
    val language = LocalLanguage.current
    val shape = RoundedCornerShape(12.dp)
    val say = said(note, library)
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

private val TITLE = Words("This page is Compose Multiplatform’s.", "Bu sayfa Compose Multiplatform'undur.")

private fun text(
    english: String,
    turkish: String
): (Language) -> Span = { Span.Text(Words(english, turkish).of(it)) }

private fun link(
    english: String,
    turkish: String,
    href: String
): (Language) -> Span =
    { Span.Link(listOf(Span.Text(Words(english, turkish).of(it))), href) }

/** What the line says after its first sentence, a part at a time, to a reader of [library]. */
private fun said(
    note: LibraryNote,
    library: Library
): List<(Language) -> Span> = when (note) {
    LibraryNote.Files -> if (library == Library.Ios) SwiftRules else AndroidFiles
    LibraryNote.Elsewhere -> if (library == Library.Ios) NotInSwift else NotOnAndroid
}

private val AndroidFiles = listOf(
    text("Pantrix UI Android has files of its own: ", "Pantrix UI Android'in kendi dosyaları var: "),
    link("its config/detekt", "config/detekt klasörü", "${Library.Android.repository}/tree/main/config/detekt"),
    text(".", ".")
)

private val SwiftRules = listOf(
    text(
        "The rules for an app in Swift are pantrix-lint’s: ",
        "Swift'le yazılan bir uygulamanın kuralları pantrix-lint'in: "
    ),
    link("Lint rules for your app", "Uygulamanız için lint kuralları", "/docs/guides/lint"),
    text(".", ".")
)

private val NotOnAndroid = listOf(
    text(
        "What it solves is a browser’s or a desktop window’s: an Android app on Jetpack Compose does not meet it.",
        "Çözdüğü sorun bir tarayıcının ya da masaüstü penceresinindir: Jetpack Compose'la yazılan bir Android " +
            "uygulaması onunla karşılaşmaz."
    )
)

private val NotInSwift = listOf(
    text(
        "What it solves is a browser’s, a desktop window’s or Material’s: an app in SwiftUI does not meet it.",
        "Çözdüğü sorun bir tarayıcının, bir masaüstü penceresinin ya da Material'ındır: SwiftUI ile yazılan bir " +
            "uygulama onunla karşılaşmaz."
    )
)
