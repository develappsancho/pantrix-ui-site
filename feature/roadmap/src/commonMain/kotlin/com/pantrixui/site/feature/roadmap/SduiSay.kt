package com.pantrixui.site.feature.roadmap

import com.pantrixui.site.core.designsystem.BySize
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.Words

/** The words of the part about server-driven UI, in each language and each size. */
internal object SduiSay {
    val Pill = BySize(
        Words(
            "Building · ${LibraryFacts.PLANNED_VERSION} · Server-driven UI",
            "Yapılıyor · ${LibraryFacts.PLANNED_VERSION} · Sunucu güdümlü UI"
        ),
        phone = Words(
            "Building · ${LibraryFacts.PLANNED_VERSION}",
            "Yapılıyor · ${LibraryFacts.PLANNED_VERSION}"
        )
    )
    val Title = BySize(
        Words(
            "Screens a server describes, drawn safely with Pantrix",
            "Bir sunucunun tarif ettiği ekranlar, Pantrix'le güvenle çizilir"
        ),
        phone = Words(
            "Screens a server describes, drawn safely",
            "Bir sunucunun tarif ettiği ekranlar, güvenle çizilir"
        )
    )
    val Lead = BySize(
        Words(
            "Change a form, a campaign card or a settings page without shipping a new version, with the app's own " +
                "components and in its own look: a description says what stands where, never a colour or a size. It " +
                "is data the app checks, never code it runs.",
            "Bir formu, bir kampanya kartını ya da bir ayar sayfasını yeni bir sürüm çıkarmadan, uygulamanın kendi " +
                "bileşenleriyle ve kendi görünüşüyle değiştir: tarif neyin nerede durduğunu söyler, rengi ya da " +
                "ölçüyü asla. Uygulamanın denetlediği veridir; asla çalıştırdığı kod değil."
        ),
        tablet = Words(
            "Change a form or a campaign card without shipping a new version. The description is data the app " +
                "checks, never code it runs.",
            "Bir formu ya da bir kampanya kartını yeni bir sürüm çıkarmadan değiştir. Tarif, uygulamanın " +
                "denetlediği veridir; asla çalıştırdığı kod değil."
        ),
        phone = Words(
            "The description is data the app checks, never code it runs.",
            "Tarif, uygulamanın denetlediği veridir; asla çalıştırdığı kod değil."
        )
    )

    /** What each sample is called on its tab. */
    fun sampleName(sample: Sample): Words = when (sample) {
        Sample.Campaign -> Words("A campaign card", "Bir kampanya kartı")
        Sample.Form -> Words("A form", "Bir form")
    }

    /** What each sample's screen is called in its bar. */
    fun screenTitle(sample: Sample): Words = when (sample) {
        Sample.Campaign -> Words("Offers", "Kampanyalar")
        Sample.Form -> Words("Delivery", "Teslimat")
    }

    val FromServer = Words("From the server", "Sunucudan")
    val Sketch = BySize(
        Words(
            "The contract of ${LibraryFacts.PLANNED_VERSION}, still open",
            "${LibraryFacts.PLANNED_VERSION}'ın sözleşmesi, henüz açık"
        ),
        tablet = Words("Still open", "Henüz açık")
    )
    val CheckedThenDrawn = Words("checked, then drawn", "denetlenir, sonra çizilir")
    val Checks = listOf(
        Words("✓ signed", "✓ imzalı"),
        Words("✓ allowed", "✓ izinli"),
        Words("✓ data only", "✓ yalnızca veri")
    )

    // The campaign card.
    val EndsSunday = Words("Ends Sunday", "Pazar biter")
    val CardTitle = Words("Free delivery on every order", "Her siparişte ücretsiz teslimat")
    val CardText = Words("For orders over €40 until Sunday night.", "Pazar gecesine kadar 40 € üzeri siparişlerde.")
    val ShopNow = Words("Shop now", "Alışverişe başla")
    val NotNow = Words("Not now", "Şimdi değil")

    // The form.
    val Name = Words("Name on the parcel", "Paketteki ad")
    val NamePlaceholder = Words("As on your ID", "Kimliğindeki gibi")
    val Neighbour = Words("Leave with a neighbour", "Komşuya bırak")
    val NobodyAnswers = Words("If nobody answers", "Kimse açmazsa")
    val Note = Words("Note to the courier", "Kuryeye not")
    val NotePlaceholder = Words("The bell is broken…", "Zil bozuk…")
    val Save = Words("Save", "Kaydet")
    val Signed = Words(
        "// signed with ES256, and checked before it is drawn",
        "// ES256 ile imzalı, çizilmeden önce denetlenir"
    )

    /** What keeps a description safe: a title, then how. */
    val Principles = listOf(
        BySize(Words("Its sender is known", "Göndereni bellidir")) to BySize(
            Words(
                "The app draws what is signed with a key it carries, for this app and this screen, and refuses what " +
                    "has expired or is older than what it holds. Each platform's own cryptography checks it, the " +
                    "browser's too.",
                "Uygulama, taşıdığı bir anahtarla bu uygulama ve bu ekran için imzalananı çizer; süresi geçeni ya da " +
                    "elindekinden eskisini geri çevirir. Her platformda onun kendi şifrelemesi denetler, tarayıcıda " +
                    "da."
            ),
            tablet = Words(
                "Signed for this app and this screen, and checked before it is drawn.",
                "Bu uygulama ve bu ekran için imzalı; çizilmeden önce denetlenir."
            ),
            phone = Words("Signed, and checked before it is drawn.", "İmzalıdır, çizilmeden önce denetlenir.")
        ),
        BySize(Words("It runs no code", "Kod çalıştırmaz")) to BySize(
            Words(
                "A press is an event with a name and its data, and the app decides what it does: a navigation, a " +
                    "request, a new screen. What a description works out itself is a small, closed set: a field left " +
                    "empty, a price written in the reader's way.",
                "Bir düğmeye basmak, adı ve verisi olan bir olaydır; ne yapacağına uygulama karar verir: bir " +
                    "gezinme, bir istek, yeni bir ekran. Tarifin kendisinin yapabildikleri küçük ve kapalı bir " +
                    "kümedir: boş kalan bir alan, okuyanın diliyle yazılan bir fiyat."
            ),
            tablet = Words(
                "A press is a named event the app decides on.",
                "Basmak, uygulamanın karar verdiği adlı bir olaydır."
            ),
            phone = Words("A press is a named event.", "Basmak adlı bir olaydır.")
        ),
        BySize(
            Words("Only what the app allows", "Yalnızca uygulamanın izin verdiği"),
            tablet = Words("Only what is allowed", "Yalnızca izin verilen")
        ) to BySize(
            Words(
                "$OPEN of the ${LibraryFacts.COMPONENTS} components may be described; the app's shell, its dialogs " +
                    "and its password fields may not. Addresses come from the app's own list. What cannot be drawn " +
                    "whole is not drawn: the app's own screen stands there.",
                "${LibraryFacts.COMPONENTS} bileşenin $OPEN'u tarif edilebilir; uygulamanın kabuğu, dialogları ve " +
                    "şifre alanları edilemez. Adresler uygulamanın kendi listesinden gelir. Bütünüyle çizilemeyen " +
                    "çizilmez: yerinde uygulamanın kendi ekranı durur."
            ),
            tablet = Words(
                "Components and addresses from the app's own list; whole, or not at all.",
                "Bileşenler ve adresler uygulamanın listesinden; ya bütün ya hiç."
            ),
            phone = Words("From the app's own list.", "Uygulamanın kendi listesinden.")
        )
    )

    // A desktop's steps and what assistants may get.
    val StepsTitle = Words("The steps", "Adımlar")

    /** The steps of the library's plan for it, its part 11 in order. */
    val Steps = listOf(
        Words("Measure the cryptography on all six targets", "Şifrelemeyi altı hedefin hepsinde ölçmek"),
        Words("A design proposal, and the answers to its questions", "Bir tasarım önerisi ve sorularının yanıtları"),
        Words("The contract: the envelope, the catalogue, shared samples", "Sözleşme: zarf, katalog, ortak örnekler"),
        Words("The reader, which checks a description", "Tarifi denetleyen okuyucu"),
        Words("The renderer: layout, text, lists, forms", "Çizici: yerleşim, metin, listeler, formlar"),
        Words("The rest of it: dates, data, charts", "Çizicinin kalanı: tarihler, veri, grafikler"),
        Words("The server's writer, and a sample", "Sunucunun yazıcısı ve bir örnek"),
        Words("The demo, the guide, and what assistants need", "Demo, rehber ve asistanların gerekenleri"),
        Words("Compose Multiplatform $PLANNED", "Compose Multiplatform $PLANNED"),
        Words("Jetpack Compose $PLANNED", "Jetpack Compose $PLANNED"),
        Words("SwiftUI $PLANNED", "SwiftUI $PLANNED")
    )

    /** How many of the [Steps] are done, counted from the first. */
    const val STEPS_DONE = 3
    val AssistantsTitle = Words("For assistants", "Asistanlar için")
    val AssistantsStart = Words(
        "What a description may say is a catalogue of A2UI 1.0, an open format agents already write, made from ",
        "Bir tarifin söyleyebilecekleri, ajanların zaten yazdığı açık bir biçimin, A2UI 1.0'ın bir kataloğudur; "
    )
    val AssistantsEnd = Words(
        ". The MCP server gets two tools for it:",
        "'dan üretilir. MCP sunucusuna onun için iki araç gelir:"
    )
    val Tools = listOf(
        "validate_screen" to Words(
            " checks a description against the catalogue",
            " bir tarifi kataloğa karşı denetler"
        ),
        "get_screen_component" to Words(
            " says what a component takes in a description",
            " bir bileşenin tarifte neyi aldığını söyler"
        )
    )

    private const val PLANNED = LibraryFacts.PLANNED_VERSION

    /** How many of the library's components a description may name unless an app says otherwise. */
    private const val OPEN = 79
}
