package com.pantrixui.site.feature.roadmap

import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Words

/** The words of the part about the versions: what each brought, the native libraries' first ones, and the next. */
internal object VersionsSay {
    val Title = Words("Versions", "Sürümler")
    val All = listOf(
        Version(
            Stage.Shipped,
            Words("0.1.0 · the first release", "0.1.0 · ilk sürüm"),
            Words("The whole library", "Bütün kütüphane"),
            Words(
                "${LibraryFacts.COMPONENTS} components on six targets, adaptive layouts and folds, three languages, " +
                    "the " +
                    "test helpers, diagnostics, the detekt rules, the Material 3 bridge and the documents for " +
                    "assistants. This website comes with it.",
                "Altı hedefte ${LibraryFacts.COMPONENTS} bileşen, uyarlanabilir düzenler ve katlanan ekranlar, üç " +
                    "dil, " +
                    "test yardımcıları, tanılama, detekt kuralları, Material 3 köprüsü ve asistanlar için belgeler. " +
                    "Bu web sitesi de onunla gelir."
            )
        ),
        Version(
            Stage.Shipped,
            Words("0.1.1 · fixes", "0.1.1 · düzeltmeler"),
            Words("Xcode 27.2 and the page’s language", "Xcode 27.2 ve sayfanın dili"),
            Words(
                "The shared iOS code builds with Xcode 27.2, a web page tells a screen reader the app’s language, " +
                    "and the klibs no longer carry the paths of the machine that built them.",
                "Ortak iOS kodu Xcode 27.2'yle derlenir, bir web sayfası ekran okuyucuya uygulamanın dilini söyler " +
                    "ve klib'ler onları derleyen makinenin yollarını artık taşımaz."
            )
        ),
        Version(
            Stage.Shipped,
            Words("0.2.0 · documents and code", "0.2.0 · belgeler ve kod"),
            Words("Eight components and their tools", "Sekiz bileşen ve araçları"),
            Words(
                "A code editor, a lazy tree, keycaps, a graph, a toolbar, a status bar, a diff view and an empty " +
                    "state; a share sheet, the clipboard's text, a theme for previews and a page in the middle.",
                "Bir kod editörü, tembel bir ağaç, tuş kapakları, bir çizge, bir araç çubuğu, bir durum çubuğu, bir " +
                    "fark görünümü ve boş bir durum; bir paylaşım sayfası, panodaki metin, önizlemeler için bir tema " +
                    "ve ortada duran bir sayfa."
            )
        ),
        Version(
            Stage.Shipped,
            Words("0.2.1 · fixes", "0.2.1 · düzeltmeler"),
            Words("A far drag of the scroll bar", "Kaydırma çubuğunda uzun bir sürükleme"),
            Words(
                "A long list goes straight where a drag of its scroll thumb asks, and the assistants’ documents " +
                    "carry the code editor’s examples whole.",
                "Uzun bir liste, kaydırma çubuğunun sürüklendiği yere doğrudan gider; asistanların belgeleri kod " +
                    "editörünün örneklerini bütün taşır."
            )
        ),
        Version(
            Stage.Shipped,
            Words("0.2.2 · marks in a comparison", "0.2.2 · karşılaştırmada işaretler"),
            Words("What is wrong on a diff’s lines", "Bir farkın satırlarında yanlış olan"),
            Words(
                "A diff view says what is wrong on either side of a line, as a code block does, and a marked line " +
                    "never folds away.",
                "Fark görünümü bir satırın iki yanında neyin yanlış olduğunu bir kod bloğu gibi söyler; işaretli bir " +
                    "satır hiç katlanmaz."
            )
        ),
        Version(
            Stage.Shipped,
            Words("0.2.3 · a palette that searches", "0.2.3 · arayan bir palet"),
            Words("The app’s own commands", "Uygulamanın kendi komutları"),
            Words(
                "A command palette hands what is typed to the app, lists the commands its own search finds and " +
                    "says so while that search has not answered.",
                "Komut paleti yazılanı uygulamaya verir, uygulamanın kendi aramasının bulduğu komutları listeler ve " +
                    "o arama yanıt vermemişken bunu söyler."
            )
        ),
        Version(
            Stage.Shipped,
            Words("0.3.0 · Compose 1.13", "0.3.0 · Compose 1.13"),
            Words("Kotlin 2.5 and Compose Multiplatform 1.13", "Kotlin 2.5 ve Compose Multiplatform 1.13"),
            Words(
                "Built with Kotlin 2.5.0 and Compose Multiplatform 1.13.0. Charts export again, and on iOS a " +
                    "checkbox and a switch are told to a screen reader as toggles.",
                "Kotlin 2.5.0 ve Compose Multiplatform 1.13.0 ile derlenir. Grafikler yine dışa aktarır; iOS'ta onay " +
                    "kutusu ve anahtar ekran okuyucuya bir aç/kapa denetimi olarak söylenir."
            )
        ),
        Version(
            Stage.Shipped,
            Words("0.4.0 · sizes and slots", "0.4.0 · boyutlar ve yuvalar"),
            Words("What a product’s screens ask for", "Bir ürünün ekranlarının istedikleri"),
            Words(
                "The theme’s icon sizes and shadows, four sizes of tags and list items, a chip that is one choice, a " +
                    "chart’s tooltip held open and a step funnel with its losses.",
                "Temanın ikon boyutları ve gölgeleri, etiketlerin ve liste satırlarının dört boyutu, tek seçimli bir " +
                    "çip, açık tutulan grafik ipucu ve kayıplarıyla bir adım hunisi."
            )
        ),
        Version(
            Stage.Shipped,
            Words("1.0.0 · stable", "1.0.0 · kararlı"),
            Words("The first stable version", "İlk kararlı sürüm"),
            Words(
                "The API’s last breaking changes, all at once: from here on an app that compiles with one version of " +
                    "1.x compiles with every later one. Arrow keys walk the navigation, and dense charts draw " +
                    "several times faster.",
                "API'nin son kırıcı değişiklikleri, hepsi bir arada: bundan sonra 1.x'in bir sürümüyle derlenen " +
                    "uygulama sonrakilerin hepsiyle derlenir. Ok tuşları navigasyonda gezer, yoğun grafikler birkaç " +
                    "kat hızlı çizilir."
            )
        ),
        Version(
            Stage.Shipped,
            Words("Jetpack Compose · its own 1.0.0", "Jetpack Compose · kendi 1.0.0'ı"),
            Words("The library for native Android", "Yerel Android için kütüphane"),
            Words(
                "The same library for an Android-only app, on Jetpack Compose: its ${LibraryFacts.COMPONENTS} " +
                    "components, tokens and tags, from Android 7.0 (API 24), in a Maven repository that asks for no " +
                    "token.",
                "Yalnızca Android'de çalışan bir uygulama için aynı kütüphane, Jetpack Compose üzerinde: " +
                    "${LibraryFacts.COMPONENTS} bileşeni, token'ları ve etiketleriyle, Android 7.0'dan (API 24) " +
                    "başlayarak, jeton istemeyen bir Maven deposunda."
            )
        ),
        Version(
            Stage.Shipped,
            Words("SwiftUI · its own 1.0.0", "SwiftUI · kendi 1.0.0'ı"),
            Words("The library for native iOS", "Yerel iOS için kütüphane"),
            Words(
                "The same library for an iOS-only app, in Swift and SwiftUI on Apple’s frameworks alone: its " +
                    "${LibraryFacts.COMPONENTS} components, tokens and tags, from iOS ${LibraryFacts.IOS_MIN}, as a " +
                    "Swift package that asks for no token.",
                "Yalnızca iOS'ta çalışan bir uygulama için aynı kütüphane, Swift ve SwiftUI'da, yalnızca Apple'ın " +
                    "çatıları üstünde: ${LibraryFacts.COMPONENTS} bileşeni, token'ları ve etiketleriyle, iOS " +
                    "${LibraryFacts.IOS_MIN}'den başlayarak, jeton istemeyen bir Swift paketi olarak."
            )
        ),
        Version(
            Stage.Shipped,
            Words("1.1.0 · what apps asked for", "1.1.0 · uygulamaların istedikleri"),
            Words("Rows that switch, files to share", "Anahtar satırlar, paylaşılan dosyalar"),
            Words(
                "A list’s row that is a switch or a checkbox as a whole, a share sheet that takes files, a data " +
                    "table’s rows in groups under headings and a shortcut that is the character typed; half a date " +
                    "keeps its form from being sent. The native libraries have the same, each in its own 1.1.0.",
                "Bütünüyle bir anahtar ya da onay kutusu olan bir liste satırı, dosya alan bir paylaşım sayfası, bir " +
                    "veri tablosunda başlıkların altında gruplanan satırlar ve yazılan karakter olan bir kısayol; " +
                    "yarım bir tarih formunun gönderilmesini engeller. Yerel kütüphanelerde de aynısı var, her " +
                    "birinin kendi 1.1.0'ında."
            )
        ),
        Version(
            Stage.Building,
            Words("${LibraryFacts.PLANNED_VERSION} · being made", "${LibraryFacts.PLANNED_VERSION} · yapılıyor"),
            Words("Server-driven UI", "Sunucu güdümlü UI"),
            Words(
                "Screens a server describes, checked and drawn with Pantrix’s components, in all three libraries.",
                "Bir sunucunun tarif ettiği ekranlar, Pantrix'in bileşenleriyle denetlenip çizilir; üç kütüphanede de."
            )
        ),
        Version(
            Stage.Later,
            WEIGHED,
            Words("Design tokens as JSON", "JSON olarak tasarım tokenları"),
            Words(
                "One file a brand’s look is written in, with Kotlin, Swift and CSS made from it: weighed with the " +
                    "two native libraries.",
                "Bir markanın görünüşünün yazıldığı tek dosya; Kotlin, Swift ve CSS ondan üretilir: iki yerel " +
                    "kütüphaneyle birlikte tartılıyor."
            )
        )
    )
}
