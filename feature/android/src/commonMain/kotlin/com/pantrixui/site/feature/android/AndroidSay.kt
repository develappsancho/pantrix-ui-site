package com.pantrixui.site.feature.android

import com.pantrixui.site.core.model.Block
import com.pantrixui.site.core.model.Highlighter
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.SiteAddress
import com.pantrixui.site.core.model.Words

/** The page's words, in each language, and the code it shows. */
internal object AndroidSay {
    private const val COMPONENTS = LibraryFacts.COMPONENTS

    /** The library's package, group and version, as an app's build file names them. */
    const val COORDINATES = "com.pantrixui.android:components:${LibraryFacts.ANDROID_RELEASE}"

    /** The line that installs the library, as its button copies it. */
    const val INSTALL = "implementation(\"$COORDINATES\")"

    // The hero.
    val TitleFirst = Words("The same Pantrix.", "Aynı Pantrix.")
    val TitleSecond = Words("For Android alone.", "Yalnızca Android.")
    val Lead = Words(
        "Pantrix UI Android is the design system for an app on Google’s Jetpack Compose: $COMPONENTS components, " +
            "with no Material and none of Compose Multiplatform. Their names, the tokens and the presets are " +
            "Pantrix UI’s.",
        "Pantrix UI Android, Google'ın Jetpack Compose'uyla yazılan bir uygulamanın tasarım sistemidir: $COMPONENTS " +
            "bileşen, Material'sız ve Compose Multiplatform'suz. Adları, tokenları ve hazır ayarları Pantrix " +
            "UI'ınkilerdir."
    )
    val GetStarted = Words("Get started", "Başla")
    val Browse = Words("Browse $COMPONENTS components", "$COMPONENTS bileşene göz at")
    val CopyInstall = Words("Copy the dependency", "Bağımlılığı kopyala")
    val Copied = Words("Copied", "Kopyalandı")
    val Repository = Words(
        "From a Maven repository of its own: no account and no token.",
        "Kendi Maven deposundan: hesap da jeton da istemez."
    )

    // The stage: a review being written, and its code.
    val WriteReview = Words("Write a review", "Yorum yaz")
    val Verified = Words("Verified", "Onaylı")
    val Title = Words("Title", "Başlık")
    val TitleValue = Words("Soft, true to size", "Yumuşak, tam beden")
    val Comment = Words("Comment", "Yorum")
    val CommentValue = Words(
        "Softer than I expected, and the size guide was right.",
        "Beklediğimden yumuşak, beden tablosu da doğru."
    )
    val PostWithName = Words("Post with my name", "Adımla yayınla")
    val Cancel = Words("Cancel", "Vazgeç")
    val Send = Words("Send", "Gönder")
    val Conventions = Words(
        "touch targets of 48dp, pill buttons with a state layer, fields 48dp tall.",
        "48dp dokunma hedefleri, durum katmanlı hap düğmeler, 48dp yüksekliğinde alanlar."
    )
    const val REVIEW_FILE = "ReviewScreen.kt"
    val ReviewCode: Block.Code = kotlin(
        """
        PantrixTextField(
            state = title,
            label = stringResource(R.string.title),
            tagKey = "title"
        )
        PantrixTextArea(
            state = comment,
            label = stringResource(R.string.comment),
            tagKey = "comment"
        )
        PantrixButton(
            text = stringResource(R.string.send),
            onClick = onSend,
            tagKey = "send"
        )
        """
    )

    // The numbers.
    val Numbers: List<Pair<String, Words>> = listOf(
        "$COMPONENTS" to Words("components, with Pantrix UI’s names", "bileşen, Pantrix UI'ın adlarıyla"),
        "${LibraryFacts.ANDROID_MIN_API}" to Words("the lowest API: Android 7.0", "en düşük API: Android 7.0"),
        "${LibraryFacts.ANDROID_GUIDES}" to Words("guides of its own", "kendi rehberi"),
        "3" to Words("languages: English, Turkish, Arabic", "dil: İngilizce, Türkçe, Arapça"),
        "0" to Words("Material dependencies", "Material bağımlılığı")
    )

    // The two libraries.
    val CompareTitle = Words("One design, two libraries.", "Tek tasarım, iki kütüphane.")
    val CompareLead = Words(
        "Both draw the same components from the same tokens. Take the one your project is.",
        "İkisi de aynı bileşenleri aynı tokenlardan çizer. Projeniz hangisiyse onu alın."
    )
    val Multiplatform = Words("Multiplatform", "Multiplatform")

    /** What the two libraries differ in: Jetpack Compose's first, then Compose Multiplatform's. */
    val Rows: List<Difference> = listOf(
        Difference(
            Words("For", "Proje"),
            Words("An app for Android alone", "Yalnızca Android uygulaması"),
            Words(
                "An app for Android, iOS, the desktop and the web",
                "Android, iOS, masaüstü ve web uygulaması"
            )
        ),
        Difference(
            Words("Built on", "Neyin üstünde"),
            Words(
                "Google’s Jetpack Compose, BOM ${LibraryFacts.ANDROID_COMPOSE_BOM}",
                "Google'ın Jetpack Compose'u, BOM ${LibraryFacts.ANDROID_COMPOSE_BOM}"
            ),
            Words(
                "Compose Multiplatform ${LibraryFacts.COMPOSE_VERSION}",
                "Compose Multiplatform ${LibraryFacts.COMPOSE_VERSION}"
            )
        ),
        Difference(
            Words("Package", "Paket"),
            same(Library.Android.packageName),
            same(Library.Multiplatform.packageName),
            code = true
        ),
        Difference(
            Words("Lowest Android", "En düşük Android"),
            same("API ${LibraryFacts.ANDROID_MIN_API}, Android 7.0"),
            same("API 30, Android 11")
        ),
        Difference(
            Words("Repository", "Depo"),
            Words("A Maven repository of its own, with no token", "Kendi Maven deposu, jetonsuz"),
            Words("GitHub Packages, with a token", "GitHub Packages, jetonla")
        ),
        Difference(
            Words("Components", "Bileşenler"),
            Words("The same $COMPONENTS, with the same names", "Aynı $COMPONENTS bileşen, aynı adlarla"),
            same("$COMPONENTS")
        ),
        Difference(Words("MCP server", "MCP sunucusu"), same("/mcp/android"), same("/mcp"), code = true),
        Difference(
            Words("Version", "Sürüm"),
            Words(
                "${LibraryFacts.ANDROID_RELEASE}, in numbers of its own",
                "${LibraryFacts.ANDROID_RELEASE}, kendi numaralarıyla"
            ),
            same(LibraryFacts.RELEASE)
        )
    )

    // The same code.
    val SameTitle = Words("The same code, another package.", "Aynı kod, başka paket.")
    val SameLead = Words(
        "What you read on this site holds for your app. Moving a screen from one library to the other changes its " +
            "imports and its resources.",
        "Bu sitede okuduğunuz, uygulamanız için de geçerlidir. Bir ekranı bir kütüphaneden ötekine taşımak " +
            "import'larını ve kaynaklarını değiştirir."
    )

    /** What changes with the library, each with its name and what it says of it, code between backticks. */
    val Changes: List<Pair<Words, Words>> = listOf(
        Words("The package", "Paket") to
            Words(
                "`com.pantrixui.android` in place of `com.pantrixui`.",
                "`com.pantrixui` yerine `com.pantrixui.android`."
            ),
        Words("The resources", "Kaynaklar") to
            Words("Android’s `R` in place of `Res`.", "`Res` yerine Android'in `R`'si."),
        Words("The parameters", "Parametreler") to Words(
            "The same but for three components: Link, Text Area and Filled Text Area.",
            "Üç bileşen dışında aynı: Link, Text Area ve Filled Text Area."
        )
    )
    val DiffTitle = Words(
        "From Compose Multiplatform to Jetpack Compose",
        "Compose Multiplatform'dan Jetpack Compose'a"
    )

    /** A screen of the one library, and the same screen of the other. */
    val Before: String = screen(Library.Multiplatform, resources = "Res")
    val After: String = screen(Library.Android, resources = "R")

    // The demo and the server.
    val ToolsTitle = Words("See it, then build with it.", "Önce görün, sonra kurun.")
    val DemoTitle = Words("Try it on your phone", "Telefonunuzda deneyin")
    val DemoText = Words(
        "The demo has a page for each component and foundation, ${LibraryFacts.ANDROID_PAGES} in all, in English and " +
            "Turkish.",
        "Demoda her bileşen ve temel için bir sayfa var: toplam ${LibraryFacts.ANDROID_PAGES}, İngilizce ve Türkçe."
    )
    val DemoButton = Words("Download the APK", "APK'yı indir")
    val DemoFacts = Words(
        "Version ${LibraryFacts.ANDROID_RELEASE} · ${megabytes(".")}\u00A0MB",
        "Sürüm ${LibraryFacts.ANDROID_RELEASE} · ${megabytes(",")}\u00A0MB"
    )
    val AssistantTitle = Words("Tell your assistant", "Asistanınıza söyleyin")
    val AssistantText = Words(
        "The library’s MCP server gives it the components, their parameters and examples that compile, with this " +
            "library’s packages.",
        "Kütüphanenin MCP sunucusu ona bileşenleri, parametrelerini ve derlenen örnekleri bu kütüphanenin " +
            "paketleriyle verir."
    )
    const val ASSISTANT = "Claude Code"

    /** The line that gives Claude Code the server, on two lines, or on three where the room is [narrow]. */
    fun assistantCode(narrow: Boolean): Block.Code {
        val name = if (narrow) "\\\n    pantrix-ui-android" else "pantrix-ui-android"
        val line = "claude mcp add -t http $name \\\n    ${SiteAddress.mcpAndroid}"
        return Block.Code(language = "bash", lines = Highlighter.lines(line, "bash"))
    }

    // Where next.
    val NextTitle = Words("Where next", "Sonra nereye")
    val Installation = Words("Installation", "Kurulum")
    val InstallationText = Words("The repository, the dependency and the theme.", "Depo, bağımlılık ve tema.")
    val Components = Words("Components", "Bileşenler")
    val ComponentsText = Words("Each one with its Android code.", "Her biri Android koduyla.")
    val Material = Words("The Material 3 bridge", "Material 3 köprüsü")
    val MaterialText = Words("For an app that moves a screen at a time.", "Ekran ekran taşınan bir uygulama için.")
    val Source = Words("The source on GitHub", "Kaynağı GitHub'da")
    val SourceText = Words(
        "Its releases, its changelog and its issues.",
        "Sürümleri, değişiklik günlüğü ve bildirimleri."
    )

    /** A text that is the same in every language. */
    private fun same(text: String): Words = Words(text, text)

    /** How large the demo is, `7.1`, with [point] before its tenths. */
    private fun megabytes(point: String): String =
        "${LibraryFacts.ANDROID_APK_TENTHS / TENTHS}$point${LibraryFacts.ANDROID_APK_TENTHS % TENTHS}"

    private fun screen(
        library: Library,
        resources: String
    ): String =
        """
        import ${library.packageName}.foundation.theme.PantrixTheme

        PantrixTheme {
            PantrixButton(
                text = stringResource($resources.string.save),
                onClick = onSave,
                tagKey = "save"
            )
        }
        """.trimIndent()

    private fun kotlin(code: String): Block.Code =
        Block.Code(language = "kotlin", lines = Highlighter.lines(code.trimIndent(), "kotlin"))

    private const val TENTHS = 10
}

/**
 * What the two libraries differ in, a row of the page's table.
 *
 * @property name what it is.
 * @property android the library for Jetpack Compose's.
 * @property multiplatform Compose Multiplatform's.
 * @property code whether the two are names of the code.
 */
internal class Difference(
    val name: Words,
    val android: Words,
    val multiplatform: Words,
    val code: Boolean = false
)
