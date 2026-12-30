package com.pantrixui.site.core.model

/**
 * What the site says of a guide of Pantrix UI iOS, where it is not what it says of Compose Multiplatform's guide of
 * the same subject: this library's guides are written apart, on SwiftUI's own ground.
 *
 * @property summary its card's line, or null where the other guide's holds for it too.
 * @property title what its card, its page and the menu call it, or null where both have one title.
 * @property key its own key, or null where both have one.
 */
internal class IosGuide(
    val summary: Words? = null,
    val title: Words? = null,
    val key: String? = null
)

/**
 * The guides of Pantrix UI iOS, by the keys of the guides they answer to in [GuideCatalogue]: one is not here where the
 * library has none of it, as it has none about a browser, Material 3 or a desktop's window.
 */
internal val IosGuides: Map<String, IosGuide> = mapOf(
    "adaptive" to IosGuide(
        Words(
            "What Pantrix tells a view about its window, on an iPhone, an iPad and a folding iPhone.",
            "Pantrix'in bir görünüme penceresi hakkında söyledikleri: iPhone'da, iPad'de ve katlanan iPhone'da."
        )
    ),
    "adaptive-usage" to IosGuide(
        Words(
            "One kind of screen at a time: which part of the library lays it out, with its code.",
            "Her seferinde bir ekran türü: onu kütüphanenin hangi parçası dizer, koduyla."
        ),
        Words("Recipes for whole screens", "Bütün ekranlar için tarifler")
    ),
    "adaptive-rules" to IosGuide(
        Words(
            "Twelve rules that keep an app right in every window, each with code that breaks it and that keeps it.",
            "Bir uygulamayı her pencerede doğru tutan on iki kural, her biri onu bozan ve ona uyan bir kodla."
        )
    ),
    "scroll-padding" to IosGuide(
        Words(
            "What covers the end of a list, bars, the keyboard, a floating button, and who tells the list of it.",
            "Bir listenin sonunu neyin örttüğü, bar'lar, klavye, yüzen bir düğme, ve bunu listeye kimin söylediği."
        ),
        Words("Where a list ends", "Bir liste nerede biter")
    ),
    "system-bars" to IosGuide(
        Words(
            "The clock and the home indicator over the app: what stays clear of them, and what they are read on.",
            "Uygulamanın üstündeki saat ve ana ekran göstergesi: onlardan ne uzak durur, neyin üstünde okunurlar."
        ),
        Words("The system’s bars", "Sistemin çubukları")
    ),
    "modal" to IosGuide(
        Words(
            "A dialog, a sheet, a popover, a menu or a layer of the app’s own: which one, when, and what closes it.",
            "Dialog, sheet, popover, menü ya da uygulamanın kendi katmanı: hangisi, ne zaman, ve onu ne kapatır."
        ),
        Words("What opens over a screen", "Bir ekranın üstünde açılanlar")
    ),
    "keyboard-dismissal" to IosGuide(
        Words(
            "How the keyboard leaves a screen: what iOS does, what the library does, and what is left to the app.",
            "Klavyenin bir ekrandan nasıl gittiği: iOS ne yapar, kütüphane ne yapar, uygulamaya ne kalır."
        )
    ),
    "number-keyboard" to IosGuide(
        Words(
            "Which keyboard a number asks for, how it is sent with no return key, and what the field lets in.",
            "Bir sayının hangi klavyeyi istediği, return tuşu olmadan nasıl gönderildiği ve alanın neyi içeri aldığı."
        ),
        Words("Fields for numbers", "Sayı alanları")
    ),
    "keyboard-shortcuts" to IosGuide(
        Words(
            "A shortcut heard wherever the focus is, and an app’s whole list of them in one place.",
            "Odak nerede olursa olsun duyulan bir kısayol, ve uygulamanın bütün kısayolları tek bir yerde."
        )
    ),
    "typography" to IosGuide(
        Words(
            "The scale a theme sets its texts in, an app’s own typeface, and what Dynamic Type does to both.",
            "Temanın metinlerini yazdığı ölçek, uygulamanın kendi yazı tipi ve Dynamic Type'ın ikisine yaptığı."
        )
    ),
    "text-order" to IosGuide(
        Words(
            "A phone number that stays whole in an Arabic line, and names in the order of their own alphabet.",
            "Arapça bir satırda bütün kalan bir telefon numarası, ve kendi alfabelerinin sırasıyla adlar."
        ),
        Words("The order of text", "Metnin sırası")
    ),
    "language" to IosGuide(
        Words(
            "The components’ words, the app’s and the system’s in one language, the one its reader chooses among them.",
            "Bileşenlerin, uygulamanın ve sistemin sözleri tek bir dilde; okurunun seçtiği dilde de."
        ),
        Words("Languages and words", "Diller ve sözler")
    ),
    "number-format" to IosGuide(
        Words(
            "An amount, a percentage or a file’s size, the same text on every device, in each language’s digits.",
            "Her cihazda aynı metin olan bir tutar, bir yüzde ya da bir dosya boyutu, her dilin kendi rakamlarıyla."
        ),
        Words("Numbers and amounts", "Sayılar ve tutarlar")
    ),
    "date-time" to IosGuide(
        Words(
            "An app’s days, times and moments: which types they are, and what a time zone does to them.",
            "Bir uygulamanın günleri, saatleri ve anları: hangi türlerdir, ve bir saat dilimi onlara ne yapar."
        )
    ),
    "clipboard" to IosGuide(
        Words(
            "Copying and pasting: what the app says of it, when iOS asks the person first, and how it is tested.",
            "Kopyalamak ve yapıştırmak: uygulama bunu nasıl söyler, iOS kişiye ne zaman sorar, nasıl sınanır."
        ),
        Words("The clipboard", "Pano")
    ),
    "sharing" to IosGuide(
        Words(
            "The share sheet from a button of the app’s own, for a text, a link or a file, and what is known after it.",
            "Uygulamanın kendi düğmesinden paylaşım sayfası, bir metin, bir bağlantı ya da bir dosya için; ve ondan " +
                "sonra ne bilindiği."
        ),
        Words("Sharing", "Paylaşmak")
    ),
    "files" to IosGuide(
        Words(
            "A document chosen, a photo added, a file dragged in on an iPad, and one the app made that is kept.",
            "Seçilen bir belge, eklenen bir fotoğraf, iPad'de sürüklenen bir dosya, ve uygulamanın yaptığı bir dosya."
        )
    ),
    "chart-export" to IosGuide(
        Words(
            "A chart as PNG, SVG or PDF: its button, its size and colours, and how the file reaches the person.",
            "PNG, SVG ya da PDF olarak bir grafik: düğmesi, boyutu ve renkleri, dosyanın kişiye nasıl ulaştığı."
        )
    ),
    "testing" to IosGuide(
        Words(
            "One tag for a test inside the app, a UI test and a Maestro flow, on a screen that is the same every run.",
            "Uygulamanın içindeki test, arayüz testi ve Maestro akışı için tek bir etiket, her koşuda aynı ekranda."
        )
    ),
    "previews" to IosGuide(
        Words(
            "A screen in Xcode’s canvas in the app’s theme, on a fixed day, in each of its states and windows.",
            "Xcode'un tuvalinde bir ekran: uygulamanın temasında, değişmeyen bir günde, her durumunda ve penceresinde."
        ),
        Words("Previews", "Önizlemeler")
    ),
    "diagnostics" to IosGuide(),
    "semantics-tree" to IosGuide(
        summary = Words(
            "What iOS knows of a screen without seeing it, and why something a test looks for is not there.",
            "iOS'un bir ekranı görmeden bildikleri, ve bir testin aradığının neden orada olmadığı."
        ),
        title = Words("The accessibility tree", "Erişilebilirlik ağacı"),
        key = "accessibility-tree"
    ),
    "detekt" to IosGuide(
        summary = Words(
            "A command that reads an app’s sources for three mistakes the compiler lets pass.",
            "Derleyicinin geçirdiği üç yanlış için bir uygulamanın kaynaklarını okuyan bir komut."
        ),
        title = Words("Lint rules for your app", "Uygulamanız için lint kuralları"),
        key = "lint"
    ),
    "analytics" to IosGuide(),
    "ai" to IosGuide(
        Words(
            "The documents, the skill and the MCP server that teach Pantrix to Claude, Copilot or Cursor.",
            "Pantrix'i Claude'a, Copilot'a ya da Cursor'a öğreten belgeler, beceri ve MCP sunucusu."
        )
    )
)
