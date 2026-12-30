package com.pantrixui.site.feature.roadmap

import com.pantrixui.site.core.designsystem.BySize
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Route
import com.pantrixui.site.core.model.Words

/** The roadmap's words, in each language, and in each size where the design shortens them. */
internal object RoadmapSay {
    val Kicker = Words("Roadmap", "Yol haritası")
    val Title = Words("What is built, and what comes next.", "Neyin yapıldığı, sırada ne olduğu.")
    val Lead = BySize(
        Words(
            "Every item starts as a design proposal: what it is for, a sketch of its API, the options weighed and " +
                "the questions still open. Code follows once it is agreed. Each item names the version it comes in; " +
                "a planned version is a plan, not a promise.",
            "Her madde bir tasarım önerisiyle başlar: ne için olduğu, API'sinin bir taslağı, tartılan seçenekler " +
                "ve hâlâ açık sorular. Kod, öneri kabul edilince gelir. Her madde geleceği sürümü söyler; " +
                "planlanan bir sürüm bir plandır, söz değil."
        ),
        tablet = Words(
            "Every item starts as a design proposal; code follows once it is agreed. Each item names the version it " +
                "comes in.",
            "Her madde bir tasarım önerisiyle başlar; kod, öneri kabul edilince gelir. Her madde geleceği sürümü " +
                "söyler."
        ),
        phone = Words(
            "Every item starts as a design proposal, and names the version it comes in.",
            "Her madde bir tasarım önerisiyle başlar ve geleceği sürümü söyler."
        )
    )
    val Suggest = Words("Suggest an item", "Bir madde öner")

    /** Where an item is suggested: the library's issues. */
    const val ISSUES = "${LibraryFacts.REPOSITORY}/issues"

    val All = Words("All", "Tümü")

    /** The board's columns, a stage each, in the order a desktop and a tablet show them. */
    val Columns = listOf(
        Column(
            Stage.Shipped,
            Words("Shipped", "Yayımlandı"),
            Words(
                "From 0.1.0, the first release; the latest is ${LibraryFacts.RELEASE}.",
                "İlk sürüm 0.1.0'dan bu yana; en son sürüm ${LibraryFacts.RELEASE}."
            ),
            listOf(
                Item(
                    Area.Native,
                    BySize(Words("Pantrix for Jetpack Compose", "Jetpack Compose için Pantrix")),
                    BySize(
                        Words(
                            "For a native Android project: the same library, on Jetpack Compose.",
                            "Yerel bir Android projesi için: aynı kütüphane, Jetpack Compose üzerinde."
                        ),
                        phone = Words(
                            "For a native Android project, on Jetpack Compose.",
                            "Yerel bir Android projesi için, Jetpack Compose üzerinde."
                        )
                    ),
                    OWN_FIRST,
                    link = Link.Page(Route.Android)
                ),
                Item(
                    Area.Native,
                    BySize(Words("Pantrix for SwiftUI", "SwiftUI için Pantrix")),
                    BySize(
                        Words(
                            "For a native iOS project: the same library, in Swift and SwiftUI.",
                            "Yerel bir iOS projesi için: aynı kütüphane, Swift ve SwiftUI'da."
                        ),
                        phone = Words(
                            "For a native iOS project, in Swift and SwiftUI.",
                            "Yerel bir iOS projesi için, Swift ve SwiftUI'da."
                        )
                    ),
                    OWN_FIRST,
                    link = Link.Page(Route.Ios)
                ),
                Item(
                    Area.Components,
                    BySize(
                        Words("What apps on 1.0.0 asked for", "1.0.0'daki uygulamaların istedikleri"),
                        phone = Words("What apps asked for", "Uygulamaların istedikleri")
                    ),
                    BySize(
                        Words(
                            "A row that is a switch as a whole, files in the share sheet, a table’s rows in groups " +
                                "and a shortcut by the character typed.",
                            "Bütünüyle bir anahtar olan satır, paylaşım sayfasında dosyalar, tabloda gruplanan " +
                                "satırlar ve yazılan karakterle kısayol."
                        ),
                        tablet = Words(
                            "A row that is a switch, files to share, a table’s rows in groups.",
                            "Anahtar olan satır, paylaşılan dosyalar, tabloda gruplar."
                        ),
                        phone = Words("Rows that switch, files to share.", "Anahtar satırlar, dosya paylaşmak.")
                    ),
                    MINOR,
                    link = Link.Page(Route.Changelog)
                ),
                Item(
                    Area.Library,
                    BySize(
                        Words("The first stable version", "İlk kararlı sürüm"),
                        phone = Words("The stable version", "Kararlı sürüm")
                    ),
                    BySize(
                        Words(
                            "An app that compiles with one version of 1.x compiles with every later one as it is.",
                            "1.x'in bir sürümüyle derlenen uygulama, sonrakilerin hepsiyle olduğu gibi derlenir."
                        ),
                        tablet = Words(
                            "What compiles with one version of 1.x compiles with every later one.",
                            "1.x'in bir sürümüyle derlenen, sonrakilerin hepsiyle derlenir."
                        ),
                        phone = Words("Within 1.x no version breaks an app’s code.", "1.x'te sürümler kodu kırmaz.")
                    ),
                    STABLE,
                    link = Link.Page(Route.Changelog)
                ),
                Item(
                    Area.Components,
                    BySize(
                        Words(
                            "Sizes and slots for a product’s screens",
                            "Bir ürünün ekranları için boyutlar ve yuvalar"
                        ),
                        phone = Words("Sizes and slots", "Boyutlar ve yuvalar")
                    ),
                    BySize(
                        Words(
                            "Icon sizes and shadows of the theme’s own, sizes for tags and list items, slots on " +
                                "chips, segments and menus.",
                            "Temanın kendi ikon boyutları ve gölgeleri, etiketlere ve liste satırlarına boyutlar, " +
                                "çiplere, segmentlere ve menülere yuvalar."
                        ),
                        tablet = Words(
                            "Icon sizes and shadows of the theme’s, and slots on chips and menus.",
                            "Temanın ikon boyutları ve gölgeleri, çiplere ve menülere yuvalar."
                        ),
                        phone = Words("Icon sizes, shadows and new slots.", "İkon boyutları, gölgeler, yeni yuvalar.")
                    ),
                    FOURTH,
                    link = Link.Page(Route.Components)
                ),
                Item(
                    Area.Components,
                    BySize(Words("Components for documents and code", "Belgeler ve kod için bileşenler")),
                    BySize(
                        Words(
                            "A code editor, a lazy tree, keycaps, a graph, a toolbar, a status bar, a diff view and " +
                                "an empty state.",
                            "Bir kod editörü, tembel bir ağaç, tuş kapakları, bir çizge, bir araç çubuğu, bir durum " +
                                "çubuğu, bir fark görünümü ve boş bir durum."
                        ),
                        tablet = Words(
                            "A code editor, a lazy tree, a graph, a diff view and four more.",
                            "Bir kod editörü, tembel bir ağaç, bir çizge, bir fark görünümü ve dört bileşen daha."
                        ),
                        phone = Words(
                            "A code editor, a graph and six more.",
                            "Bir kod editörü, bir çizge ve altı bileşen daha."
                        )
                    ),
                    SECOND,
                    link = Link.Page(Route.Components)
                ),
                Item(
                    Area.Library,
                    BySize(
                        Words("Sharing, the clipboard and previews", "Paylaşım, pano ve önizlemeler"),
                        phone = Words("Sharing and previews", "Paylaşım ve önizlemeler")
                    ),
                    BySize(
                        Words(
                            "A share sheet, the clipboard’s text, a paste a node hears, and a theme that draws a " +
                                "preview as each platform would.",
                            "Bir paylaşım sayfası, panodaki metin, bir düğümün duyduğu yapıştırma ve bir önizlemeyi " +
                                "her platformun çizeceği gibi çizen bir tema."
                        ),
                        tablet = Words(
                            "A share sheet, the clipboard’s text and a theme for previews.",
                            "Bir paylaşım sayfası, panodaki metin ve önizlemeler için bir tema."
                        ),
                        phone = Words("A share sheet and a theme for previews.", "Paylaşım sayfası ve önizleme teması.")
                    ),
                    SECOND,
                    link = Link.Page(Route.Guide("sharing"))
                ),
                Item(
                    Area.Docs,
                    BySize(Words("This website", "Bu web sitesi")),
                    BySize(
                        Words(
                            "Built with Pantrix itself in Compose Multiplatform: the web, and desktop, Android and " +
                                "iOS apps from the same code. It speaks for the library chosen, in its own " +
                                "documents’ words.",
                            "Pantrix'in kendisiyle, Compose Multiplatform'da yapıldı: web ile masaüstü, Android ve " +
                                "iOS uygulamaları aynı koddan. Seçilen kütüphane için, onun belgelerinin sözleriyle " +
                                "konuşur."
                        ),
                        tablet = Words(
                            "In Compose Multiplatform with Pantrix: the web, desktop, Android and iOS from the same " +
                                "code.",
                            "Compose Multiplatform'da Pantrix'le: web, masaüstü, Android ve iOS aynı koddan."
                        )
                    ),
                    Words("With 0.1.0", "0.1.0'la"),
                    link = Link.Page(Route.Home)
                ),
                Item(
                    Area.Tooling,
                    BySize(
                        Words(
                            "Documents for coding assistants and an MCP server",
                            "Kodlama asistanları için belgeler ve bir MCP sunucusu"
                        ),
                        tablet = Words(
                            "Documents for assistants and an MCP server",
                            "Asistanlar için belgeler ve bir MCP sunucusu"
                        )
                    ),
                    BySize(
                        Words(
                            "llms.txt, a skill, pantrix-ui.json and its schema, and a server of twelve tools.",
                            "llms.txt, bir beceri, pantrix-ui.json ve şeması, on iki araçlı bir sunucu."
                        ),
                        tablet = Words(
                            "llms.txt, a skill, pantrix-ui.json and twelve tools.",
                            "llms.txt, bir beceri, pantrix-ui.json ve on iki araç."
                        ),
                        phone = Words("llms.txt, a skill and twelve tools.", "llms.txt, bir beceri ve on iki araç.")
                    ),
                    FIRST,
                    link = Link.Page(Route.Ai)
                ),
                Item(
                    Area.Library,
                    BySize(Words("A bridge to Material 3", "Material 3'e bir köprü")),
                    BySize(
                        Words(
                            "Each theme gives its colours, type and shapes to the other, both ways.",
                            "Her tema renklerini, yazısını ve şekillerini ötekine verir, iki yönde."
                        ),
                        tablet = Words(
                            "Each theme gives its colours, type and shapes to the other.",
                            "Her tema renklerini, yazısını ve şekillerini ötekine verir."
                        ),
                        phone = Words("Both themes, both ways.", "İki tema, iki yönde.")
                    ),
                    FIRST
                ),
                Item(
                    Area.Docs,
                    BySize(Words("An analytics sample", "Bir analitik örneği")),
                    BySize(
                        Words(
                            "The components’ events connected to an analytics product, with a tracking plan.",
                            "Bileşenlerin olayları bir analitik ürününe bağlı, bir izleme planıyla."
                        ),
                        tablet = Words(
                            "The components’ events connected to a product.",
                            "Bileşenlerin olayları bir ürüne bağlı."
                        ),
                        phone = Words("Events connected to a product.", "Olaylar bir ürüne bağlı.")
                    ),
                    FIRST
                ),
                Item(
                    Area.Library,
                    BySize(Words("Test helpers", "Test yardımcıları")),
                    BySize(
                        Words(
                            "com.pantrixui:testing: finding by tag, PantrixTestTheme and doubles of the platform’s " +
                                "services.",
                            "com.pantrixui:testing: etikete göre bulmak, PantrixTestTheme ve platformun " +
                                "servislerinin " +
                                "dublörleri."
                        ),
                        tablet = Words(
                            "Finding by tag, PantrixTestTheme, doubles of services.",
                            "Etikete göre bulmak, PantrixTestTheme, servislerin dublörleri."
                        ),
                        phone = Words("Finding by tag, PantrixTestTheme.", "Etikete göre bulmak, PantrixTestTheme.")
                    ),
                    FIRST
                ),
                Item(
                    Area.Library,
                    BySize(Words("Diagnostics", "Tanılama")),
                    BySize(
                        Words(
                            "Duplicate tags, unreadable colours, squeezed targets and blank names, on a running " +
                                "screen.",
                            "Çalışan bir ekranda yinelenen etiketler, okunmayan renkler, sıkışmış hedefler ve boş " +
                                "adlar."
                        ),
                        tablet = Words(
                            "What only a running screen shows.",
                            "Yalnızca çalışan bir ekranın gösterdikleri."
                        )
                    ),
                    FIRST
                ),
                Item(
                    Area.Tooling,
                    BySize(Words("Rules for detekt", "detekt kuralları")),
                    BySize(
                        Words(
                            "The library’s rules, and the ones an app keeps, published as com.pantrixui:detekt-rules.",
                            "Kütüphanenin kuralları ve bir uygulamanın tuttukları, com.pantrixui:detekt-rules olarak."
                        ),
                        tablet = Words(
                            "The library’s rules, and an app’s.",
                            "Kütüphanenin kuralları ve bir uygulamanınkiler."
                        )
                    ),
                    FIRST
                ),
                Item(
                    Area.Docs,
                    BySize(
                        Words("Changelog, contributing and security", "Değişiklik günlüğü, katkı ve güvenlik"),
                        tablet = Words("Changelog, contributing, security", "Değişiklik günlüğü, katkı, güvenlik")
                    ),
                    BySize(
                        Words(
                            "How a change comes in, what it carries, and how to report a vulnerability.",
                            "Bir değişikliğin nasıl geldiği, ne taşıdığı ve bir açığın nasıl bildirildiği."
                        ),
                        tablet = Words(
                            "How a change comes in and is checked.",
                            "Bir değişikliğin nasıl geldiği ve denetlendiği."
                        ),
                        phone = Words("How a change comes in.", "Bir değişikliğin nasıl geldiği.")
                    ),
                    FIRST
                )
            )
        ),
        Column(
            Stage.Building,
            Words("Building", "Yapılıyor"),
            Words(
                "Being made now, and not published yet.",
                "Şu an yapılıyor, henüz yayımlanmadı."
            ),
            listOf(
                Item(
                    Area.Library,
                    BySize(Words("Server-driven UI", "Sunucu güdümlü UI")),
                    BySize(
                        Words(
                            "Screens a server describes, checked and drawn with Pantrix’s components.",
                            "Bir sunucunun tarif ettiği ekranlar, Pantrix'in bileşenleriyle denetlenip çizilir."
                        ),
                        tablet = Words(
                            "Screens a server describes, checked and drawn with Pantrix.",
                            "Bir sunucunun tarif ettiği ekranlar, Pantrix'le denetlenip çizilir."
                        )
                    ),
                    Words(LibraryFacts.PLANNED_VERSION, LibraryFacts.PLANNED_VERSION),
                    link = Link.Section(SDUI),
                    progress = Progress(
                        SduiSay.STEPS_DONE * PERCENT / SduiSay.Steps.size,
                        Words(
                            "${SduiSay.STEPS_DONE} of ${SduiSay.Steps.size} steps",
                            "${SduiSay.Steps.size} adımdan ${SduiSay.STEPS_DONE}'ü"
                        )
                    )
                )
            )
        ),
        Column(
            Stage.Next,
            Words("Next", "Sırada"),
            Words("Decided, and waiting to start.", "Kararlaştırıldı, başlamayı bekliyor."),
            listOf(
                Item(
                    Area.Native,
                    BySize(
                        Words("The same screens in the native libraries", "Aynı ekranlar yerel kütüphanelerde"),
                        phone = Words("In the native libraries", "Yerel kütüphanelerde")
                    ),
                    BySize(
                        Words(
                            "Server-driven UI in Jetpack Compose and in SwiftUI: one description, drawn by each " +
                                "platform’s own Pantrix.",
                            "Jetpack Compose'da ve SwiftUI'da sunucu güdümlü UI: tek bir tarifi her platformun kendi " +
                                "Pantrix'i çizer."
                        ),
                        tablet = Words(
                            "One description, drawn in Jetpack Compose and in SwiftUI too.",
                            "Tek bir tarif, Jetpack Compose'da ve SwiftUI'da da çizilir."
                        ),
                        phone = Words(
                            "One description, in Compose and SwiftUI.",
                            "Tek bir tarif, Compose'da ve SwiftUI'da."
                        )
                    ),
                    Words(
                        "Each its own ${LibraryFacts.PLANNED_VERSION}",
                        "Her biri kendi ${LibraryFacts.PLANNED_VERSION}'ı"
                    ),
                    link = Link.Section(SDUI)
                )
            )
        ),
        Column(
            Stage.Later,
            Words("Later", "Sonra"),
            Words(
                "Being weighed; no version number yet.",
                "Tartılıyor; henüz sürüm yok."
            ),
            listOf(
                Item(
                    Area.Tooling,
                    BySize(Words("Design tokens as JSON", "JSON olarak tasarım tokenları")),
                    BySize(
                        Words(
                            "One file a brand’s look is written in, with Kotlin, Swift and CSS made from it.",
                            "Bir markanın görünüşünün yazıldığı tek dosya; Kotlin, Swift ve CSS ondan üretilir."
                        ),
                        tablet = Words(
                            "One file, with Kotlin, Swift and CSS made from it.",
                            "Tek dosya; Kotlin, Swift ve CSS ondan üretilir."
                        ),
                        phone = Words("Kotlin, Swift and CSS from one file.", "Tek dosyadan Kotlin, Swift ve CSS.")
                    ),
                    WEIGHED
                ),
                Item(
                    Area.Components,
                    BySize(Words("New components", "Yeni bileşenler")),
                    BySize(
                        Words(
                            "Slider, Stepper, a linear progress, FAB, Drawer, KeyValue.",
                            "Slider, Stepper, doğrusal bir ilerleme, FAB, Drawer, KeyValue."
                        ),
                        tablet = Words(
                            "Slider, Stepper, a linear progress, FAB, Drawer…",
                            "Slider, Stepper, doğrusal ilerleme, FAB, Drawer…"
                        )
                    ),
                    WEIGHED
                ),
                Item(
                    Area.Tooling,
                    BySize(Words("A BOM and benchmarks", "Bir BOM ve ölçümler")),
                    BySize(
                        Words(
                            "One version for every artifact, and measured performance.",
                            "Her yayın için tek sürüm ve ölçülmüş başarım."
                        ),
                        tablet = Words(
                            "One version for every artifact, and measured speed.",
                            "Her yayın için tek sürüm ve ölçülmüş hız."
                        )
                    ),
                    WEIGHED
                )
            )
        )
    )

    /** What each area of the library is called on an item's tag. */
    fun areaName(area: Area): Words = when (area) {
        Area.Library -> Words("Library", "Kütüphane")
        Area.Tooling -> Words("Tooling", "Araçlar")
        Area.Docs -> Words("Docs", "Belgeler")
        Area.Native -> Words("Native", "Yerel")
        Area.Components -> Words("Components", "Bileşenler")
    }
}

/** Where an item stands: what its column is and the colour of its dot. */
enum class Stage { Shipped, Building, Next, Later }

/** The part of the library an item is about, which says its tag's colours. */
internal enum class Area { Library, Tooling, Docs, Native, Components }

/**
 * A column of the board: the items at one [stage].
 *
 * @property stage where its items stand.
 * @property name what it is called.
 * @property note what a desktop says under its name.
 * @property items its items, in order.
 */
internal class Column(
    val stage: Stage,
    val name: Words,
    val note: Words,
    val items: List<Item>
)

/**
 * An item of the board.
 *
 * @property area the part of the library it is about.
 * @property title what it is.
 * @property body what it does.
 * @property version the version it comes in.
 * @property link where its card leads, if anywhere.
 * @property progress how far it has come, for one being made or about to be.
 */
internal class Item(
    val area: Area,
    val title: BySize<Words>,
    val body: BySize<Words>,
    val version: Words,
    val link: Link? = null,
    val progress: Progress? = null
)

/** Where an item's card leads. */
internal sealed interface Link {
    /** A page of the site. */
    data class Page(val route: Route) : Link

    /** A part of this page, by its anchor. */
    data class Section(val anchor: String) : Link
}

/**
 * How far an item has come.
 *
 * @property percent the share done, out of a hundred.
 * @property label what is done and what is next.
 */
internal class Progress(
    val percent: Int,
    val label: Words
)

/**
 * A version on the timeline.
 *
 * @property stage where it stands, which says the colour of its dot.
 * @property name the version and what it is.
 * @property title what it brings.
 * @property body what is in it.
 */
internal class Version(
    val stage: Stage,
    val name: Words,
    val title: Words,
    val body: Words
)

/** The first release. */
private val FIRST = Words("0.1.0", "0.1.0")

/** The release of the components for documents and code. */
private val SECOND = Words("0.2.0", "0.2.0")

/** The release of the theme's icon sizes and shadows, and of the sizes and slots a product's screens ask for. */
private val FOURTH = Words("0.4.0", "0.4.0")

/** The first stable release. */
private val STABLE = Words("1.0.0", "1.0.0")

/** The release of what the first apps on 1.0.0 asked for. */
private val MINOR = Words("1.1.0", "1.1.0")

/** The first version of a library of its own, with numbers of its own, as the native libraries have. */
private val OWN_FIRST = Words("Its own 1.0.0", "Kendi 1.0.0'ı")

/** An item being weighed: out of the plan until the owner asks for it (the library's ROADMAP.md, part 14). */
internal val WEIGHED = Words("Considered", "Tartılıyor")

/** A whole, in the shares a [Progress] counts in. */
private const val PERCENT = 100

/** The part of the page about server-driven UI. */
internal const val SDUI = "sdui"

/** The part of the page about the native libraries. */
internal const val NATIVE = "native"
