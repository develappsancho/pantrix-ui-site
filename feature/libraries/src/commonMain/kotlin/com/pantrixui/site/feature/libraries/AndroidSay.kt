package com.pantrixui.site.feature.libraries

import com.pantrixui.foundation.icons.PantrixIcons
import com.pantrixui.foundation.platform.PlatformType
import com.pantrixui.site.core.i18n.LandingHeads
import com.pantrixui.site.core.model.Block
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.SiteAddress
import com.pantrixui.site.core.model.Words
import com.pantrixui.site.feature.libraries.LibrarySay.same

/** What the start page of Pantrix UI Android says, in each language, and the code it shows. */
internal object AndroidSay : Bands {
    private const val COMPONENTS = LibraryFacts.COMPONENTS

    /** The library's package, group and version, as an app's build file names them. */
    const val COORDINATES = "com.pantrixui.android:components:${LibraryFacts.ANDROID_RELEASE}"

    override val head = LandingHeads.Android

    override val hero = Hero(
        title = Words("For Android alone.", "Yalnızca Android."),
        lead = Words(
            "Pantrix UI Android is the design system for an app on Google’s Jetpack Compose: $COMPONENTS components, " +
                "with no Material and none of Compose Multiplatform. Their names, the tokens and the presets are " +
                "Pantrix UI’s.",
            "Pantrix UI Android, Google'ın Jetpack Compose'uyla yazılan bir uygulamanın tasarım sistemidir: " +
                "$COMPONENTS bileşen, Material'sız ve Compose Multiplatform'suz. Adları, tokenları ve hazır " +
                "ayarları Pantrix UI'ınkilerdir."
        ),
        getStarted = Way.Page(Route.Doc("installation")),
        install = "implementation(\"$COORDINATES\")",
        repository = Words(
            "From a Maven repository of its own: no account and no token.",
            "Kendi Maven deposundan: hesap da jeton da istemez."
        )
    )

    override val stage = Stage(
        platform = PlatformType.Android,
        conventions = Words(
            "touch targets of 48dp, pill buttons with a state layer, fields 48dp tall.",
            "48dp dokunma hedefleri, durum katmanlı hap düğmeler, 48dp yüksekliğinde alanlar."
        ),
        file = "ReviewScreen.kt",
        code = LibrarySay.code(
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
            """,
            "kotlin"
        )
    )

    override val numbers: List<Pair<String, Words>> = listOf(
        "$COMPONENTS" to Words("components, with Pantrix UI’s names", "bileşen, Pantrix UI'ın adlarıyla"),
        "${LibraryFacts.ANDROID_MIN_API}" to Words("the lowest API: Android 7.0", "en düşük API: Android 7.0"),
        "${LibraryFacts.ANDROID_GUIDES}" to Words("guides of its own", "kendi rehberi"),
        "3" to Words("languages: English, Turkish, Arabic", "dil: İngilizce, Türkçe, Arapça"),
        "0" to Words("Material dependencies", "Material bağımlılığı")
    )

    override val setup: List<Step>? = null

    override val rows: List<Difference> = listOf(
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
            same("Compose Multiplatform ${LibraryFacts.COMPOSE_VERSION}")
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

    override val moving = Moving(
        title = Words("The same code, another package.", "Aynı kod, başka paket."),
        lead = Words(
            "What you read on this site holds for your app. Moving a screen from one library to the other changes " +
                "its imports and its resources.",
            "Bu sitede okuduğunuz, uygulamanız için de geçerlidir. Bir ekranı bir kütüphaneden ötekine taşımak " +
                "import'larını ve kaynaklarını değiştirir."
        ),
        changes = listOf(
            Words("The package", "Paket") to Words(
                "`com.pantrixui.android` in place of `com.pantrixui`.",
                "`com.pantrixui` yerine `com.pantrixui.android`."
            ),
            Words("The resources", "Kaynaklar") to
                Words("Android’s `R` in place of `Res`.", "`Res` yerine Android'in `R`'si."),
            Words("The parameters", "Parametreler") to Words(
                "The same but for three components: Link, Text Area and Filled Text Area.",
                "Üç bileşen dışında aynı: Link, Text Area ve Filled Text Area."
            )
        ),
        diffTitle = Words(
            "From Compose Multiplatform to Jetpack Compose",
            "Compose Multiplatform'dan Jetpack Compose'a"
        ),
        after = LibrarySay.Before
            .replace("${Library.Multiplatform.packageName}.", "${Library.Android.packageName}.")
            .replace("Res.string", "R.string")
    )

    override val demo = Demo(
        title = Words("Try it on your phone", "Telefonunuzda deneyin"),
        text = Words(
            "The demo has a page for each component and foundation, ${LibraryFacts.ANDROID_PAGES} in all, in English " +
                "and Turkish.",
            "Demoda her bileşen ve temel için bir sayfa var: toplam ${LibraryFacts.ANDROID_PAGES}, İngilizce ve " +
                "Türkçe."
        ),
        button = Words("Download the APK", "APK'yı indir"),
        icon = PantrixIcons.Download,
        way = Way.Address(LibraryFacts.ANDROID_APK),
        facts = Words(
            "Version ${LibraryFacts.ANDROID_RELEASE} · ${megabytes(".")}\u00A0MB",
            "Sürüm ${LibraryFacts.ANDROID_RELEASE} · ${megabytes(",")}\u00A0MB"
        )
    )

    override val assistant = Assistant(
        text = Words(
            "The library’s MCP server gives it the components, their parameters and examples that compile, with this " +
                "library’s packages.",
            "Kütüphanenin MCP sunucusu ona bileşenleri, parametrelerini ve derlenen örnekleri bu kütüphanenin " +
                "paketleriyle verir."
        ),
        code = ::assistantCode
    )

    override val next = listOf(
        Next(
            "installation",
            Words("Installation", "Kurulum"),
            Words("The repository, the dependency and the theme.", "Depo, bağımlılık ve tema."),
            Way.Page(Route.Doc("installation"))
        ),
        Next(
            "components",
            LibrarySay.Components,
            Words("Each one with its Android code.", "Her biri Android koduyla."),
            Way.Page(Route.Components)
        ),
        Next(
            "material3",
            Words("The Material 3 bridge", "Material 3 köprüsü"),
            Words("For an app that moves a screen at a time.", "Ekran ekran taşınan bir uygulama için."),
            Way.Page(Route.Guide("material3"))
        ),
        Next("source", LibrarySay.Source, LibrarySay.SourceText, Way.Address(LibraryFacts.ANDROID_REPOSITORY))
    )

    /** The page: declared last, once everything it says is there. */
    val Page = LibraryPage(
        key = Library.Android.key,
        title = Library.Android.title,
        release = LibraryFacts.ANDROID_RELEASE,
        library = Library.Android,
        say = this
    )

    /** The line that gives Claude Code the server, on two lines, or on three where the room is [narrow]. */
    private fun assistantCode(narrow: Boolean): Block.Code {
        val name = if (narrow) "\\\n    pantrix-ui-android" else "pantrix-ui-android"
        return LibrarySay.code(
            "claude mcp add -t http $name \\\n    ${SiteAddress.mcpAndroid}",
            "bash",
            LibrarySay.ASSISTANT
        )
    }

    /** How large the demo is, `7.1`, with [point] before its tenths. */
    private fun megabytes(point: String): String =
        "${LibraryFacts.ANDROID_APK_TENTHS / TENTHS}$point${LibraryFacts.ANDROID_APK_TENTHS % TENTHS}"

    private const val TENTHS = 10
}
