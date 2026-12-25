package com.pantrixui.site.feature.libraries

import com.pantrixui.foundation.platform.PlatformType
import com.pantrixui.site.core.i18n.LandingHeads
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.Words
import com.pantrixui.site.feature.libraries.LibrarySay.same

/**
 * What the start page of Pantrix UI iOS says, in each language, and the Swift it shows, which was compiled with the
 * release it names. The site has no page of this library's own yet: how an app starts with it stands on the page
 * itself, and its guides and its changelog are read in its repository.
 */
internal object IosSay : Bands {
    private const val COMPONENTS = LibraryFacts.COMPONENTS
    private const val RELEASE = LibraryFacts.IOS_RELEASE
    private const val REPOSITORY = LibraryFacts.IOS_REPOSITORY

    /** The release's own files in the repository, as they were when it came out. */
    private const val FILES = "$REPOSITORY/blob/$RELEASE"

    override val head = LandingHeads.Ios

    override val hero = Hero(
        title = Words("For iOS alone.", "Yalnızca iOS."),
        lead = Words(
            "Pantrix UI iOS is the design system for an app written in Swift and SwiftUI: $COMPONENTS components on " +
                "Apple’s frameworks alone, for the iPhone, the iPad and the folding iPhone. Their names, the tokens " +
                "and the automation tags are Pantrix UI’s.",
            "Pantrix UI iOS, Swift ve SwiftUI ile yazılan bir uygulamanın tasarım sistemidir: yalnızca Apple'ın " +
                "çatıları üstünde $COMPONENTS bileşen; iPhone, iPad ve katlanan iPhone için. Adları, tokenları ve " +
                "otomasyon etiketleri Pantrix UI'ınkilerdir."
        ),
        getStarted = Way.Section(SETUP),
        install = ".package(url: \"$REPOSITORY\", from: \"$RELEASE\")",
        repository = Words(
            "A Swift package straight from GitHub: no account and no token.",
            "Doğrudan GitHub'dan bir Swift paketi: hesap da jeton da istemez."
        )
    )

    override val stage = Stage(
        platform = PlatformType.Ios,
        conventions = Words(
            "touch targets of 44pt, buttons that shrink a little under a finger, fields 44pt tall.",
            "44pt dokunma hedefleri, parmağın altında biraz küçülen düğmeler, 44pt yüksekliğinde alanlar."
        ),
        file = "ReviewScreen.swift",
        code = LibrarySay.code(
            """
            PantrixTextField(
                text: ${'$'}title,
                label: String(localized: "Title"),
                tagKey: "title"
            )
            PantrixTextArea(
                text: ${'$'}comment,
                label: String(localized: "Comment"),
                tagKey: "comment"
            )
            PantrixButton(
                String(localized: "Send"),
                tagKey: "send"
            ) { onSend() }
            """,
            "swift"
        )
    )

    override val numbers: List<Pair<String, Words>> = listOf(
        "$COMPONENTS" to Words("components, with Pantrix UI’s names", "bileşen, Pantrix UI'ın adlarıyla"),
        "${LibraryFacts.IOS_MIN}" to Words("the lowest iOS it runs on", "çalıştığı en düşük iOS"),
        "${LibraryFacts.IOS_GUIDES}" to Words("guides of its own", "kendi rehberi"),
        "3" to Words("languages: English, Turkish, Arabic", "dil: İngilizce, Türkçe, Arapça"),
        "0" to Words("dependencies beyond Apple’s own", "Apple'ınkiler dışında bağımlılık")
    )

    override val setup = listOf(
        Step(
            title = Words("Add the package", "Paketi ekleyin"),
            text = Words(
                "In Xcode ${LibraryFacts.IOS_XCODE} or newer: File → Add Package Dependencies…, with the " +
                    "repository’s address. Add PantrixComponents to the app, and PantrixCharts where it draws " +
                    "charts. A Swift package names it itself:",
                "Xcode ${LibraryFacts.IOS_XCODE} ya da daha yenisinde: File → Add Package Dependencies…, deponun " +
                    "adresiyle. Uygulamaya PantrixComponents'i, grafik çiziyorsa PantrixCharts'ı da ekleyin. Bir " +
                    "Swift paketi onu kendisi yazar:"
            ),
            code = LibrarySay.code(
                """
                dependencies: [
                    .package(
                        url: "$REPOSITORY",
                        from: "$RELEASE"
                    )
                ]
                """,
                "swift",
                "Package.swift"
            )
        ),
        Step(
            title = Words("Wrap the app in its theme", "Uygulamayı temasına sarın"),
            text = Words(
                "The theme gives what is inside it the colours, the type, the window and the language. Every " +
                    "component under it is ready to draw.",
                "Tema, içindekilere renkleri, yazıyı, pencereyi ve dili verir. Altındaki her bileşen çizilmeye " +
                    "hazırdır."
            ),
            code = LibrarySay.code(
                """
                import PantrixComponents
                import PantrixFoundation
                import SwiftUI

                @main
                struct ShopApp: App {
                    var body: some Scene {
                        WindowGroup {
                            PantrixTheme { ContentView() }
                        }
                    }
                }
                """,
                "swift",
                "ShopApp.swift"
            )
        )
    )

    override val rows: List<Difference> = listOf(
        Difference(
            Words("For", "Proje"),
            Words("An app for iOS alone", "Yalnızca iOS uygulaması"),
            Words(
                "An app for Android, iOS, the desktop and the web",
                "Android, iOS, masaüstü ve web uygulaması"
            )
        ),
        Difference(
            Words("Built on", "Neyin üstünde"),
            Words("SwiftUI and Apple’s frameworks alone", "Yalnızca SwiftUI ve Apple'ın çatıları"),
            same("Compose Multiplatform ${LibraryFacts.COMPOSE_VERSION}")
        ),
        Difference(Words("Language", "Dil"), same("Swift"), same("Kotlin")),
        Difference(
            Words("Import", "Import"),
            same("PantrixComponents"),
            same("com.pantrixui"),
            code = true
        ),
        Difference(
            Words("Repository", "Depo"),
            Words("A Swift package on GitHub, with no token", "GitHub'da bir Swift paketi, jetonsuz"),
            Words("GitHub Packages, with a token", "GitHub Packages, jetonla")
        ),
        Difference(
            Words("Components", "Bileşenler"),
            Words("The same $COMPONENTS, with the same names", "Aynı $COMPONENTS bileşen, aynı adlarla"),
            same("$COMPONENTS")
        ),
        Difference(
            Words("MCP server", "MCP sunucusu"),
            Words("In the package, run on your Mac", "Paketin içinde, Mac'inizde çalışır"),
            Words("On this site, and as a jar", "Bu sitede ve bir jar olarak")
        ),
        Difference(
            Words("Version", "Sürüm"),
            Words("$RELEASE, in numbers of its own", "$RELEASE, kendi numaralarıyla"),
            same(LibraryFacts.RELEASE)
        )
    )

    override val moving = Moving(
        title = Words("The same names, in Swift.", "Aynı adlar, Swift'te."),
        lead = Words(
            "A screen is written again, not moved: Kotlin becomes Swift. What you know of a component goes with you, " +
                "and so do its tests’ tags.",
            "Bir ekran taşınmaz, yeniden yazılır: Kotlin Swift olur. Bir bileşenden bildiğiniz sizinle gelir, " +
                "testlerinin etiketleri de."
        ),
        changes = listOf(
            Words("The names stay", "Adlar kalır") to Words(
                "The components, their parameters, the tokens and the tags: one Maestro flow tests both apps.",
                "Bileşenler, parametreleri, tokenlar ve etiketler: tek bir Maestro akışı iki uygulamayı da sınar."
            ),
            Words("SwiftUI’s own ways", "SwiftUI'ın kendi yolları") to Words(
                "`text: \$title` for a field’s state, `.disabled(true)` for `enabled = false`.",
                "Bir alanın durumu için `text: \$title`, `enabled = false` için `.disabled(true)`."
            ),
            Words("The words", "Sözler") to Words(
                "`String(localized:)` in place of `stringResource`.",
                "`stringResource` yerine `String(localized:)`."
            )
        ),
        diffTitle = Words("From Compose Multiplatform to SwiftUI", "Compose Multiplatform'dan SwiftUI'a"),
        after =
            """
            import PantrixComponents
            import PantrixFoundation

            PantrixTheme {
                PantrixButton(
                    String(localized: "Save"),
                    tagKey: "save"
                ) { onSave() }
            }
            """.trimIndent()
    )

    override val demo = Demo(
        title = Words("Try it in Xcode", "Xcode'da deneyin"),
        text = Words(
            "The demo has a page for each component and foundation, ${LibraryFacts.IOS_PAGES} in all, in English and " +
                "Turkish. Open its project and run it on a simulator.",
            "Demoda her bileşen ve temel için bir sayfa var: toplam ${LibraryFacts.IOS_PAGES}, İngilizce ve Türkçe. " +
                "Projesini açın ve bir simülatörde çalıştırın."
        ),
        button = Words("The demo on GitHub", "Demo GitHub'da"),
        icon = null,
        way = Way.Address("$REPOSITORY/tree/$RELEASE/Demo"),
        facts = Words(
            "Version $RELEASE · Xcode ${LibraryFacts.IOS_XCODE}",
            "Sürüm $RELEASE · Xcode ${LibraryFacts.IOS_XCODE}"
        )
    )

    override val assistant = Assistant(
        text = Words(
            "The package writes a skill for it out of its own sources: the rules, the components and examples that " +
                "compile. From an app that is a Swift package:",
            "Paket, ona kendi kaynaklarından bir beceri yazar: kurallar, bileşenler ve derlenen örnekler. Swift " +
                "paketi olan bir uygulamadan:"
        ),
        // The command stands on lines short enough for a phone's card as well.
        code = {
            LibrarySay.code(
                "swift run --package-path \\\n    .build/checkouts/pantrix-ui-ios/ai \\\n    " +
                    "pantrix-documents skill .claude/skills",
                "bash",
                LibrarySay.ASSISTANT
            )
        }
    )

    override val next = listOf(
        Next(
            "components",
            LibrarySay.Components,
            Words(
                "The same names and parameters. Their pages show Kotlin for now.",
                "Aynı adlar ve parametreler. Sayfaları şimdilik Kotlin gösterir."
            ),
            Way.Page(Route.Components)
        ),
        Next(
            "guides",
            Words("Its guides", "Rehberleri"),
            Words(
                "${LibraryFacts.IOS_GUIDES} of them, in its repository.",
                "${LibraryFacts.IOS_GUIDES} tane, deposunda."
            ),
            Way.Address(Words("$FILES/README.md#guides", "$FILES/README.tr.md#rehberler"))
        ),
        Next(
            "assistants",
            Words("For AI assistants", "Yapay zekâ asistanları için"),
            Words("The skill, the MCP server and llms.txt.", "Beceri, MCP sunucusu ve llms.txt."),
            Way.Address(Words("$FILES/docs/guides/ai.md", "$FILES/docs/guides/ai.tr.md"))
        ),
        Next("source", LibrarySay.Source, LibrarySay.SourceText, Way.Address(REPOSITORY))
    )

    /** The page: declared last, once everything it says is there. */
    val Page = LibraryPage(
        key = "ios",
        title = LibraryFacts.IOS_TITLE,
        release = RELEASE,
        library = null,
        say = this
    )
}
