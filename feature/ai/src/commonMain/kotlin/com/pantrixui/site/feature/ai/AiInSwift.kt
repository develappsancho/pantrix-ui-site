package com.pantrixui.site.feature.ai

import com.pantrixui.site.core.designsystem.BySize
import com.pantrixui.site.core.model.AssistantFiles
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Words

/**
 * What the pages for coding assistants say to a reader of Pantrix UI iOS where it is not what they say of the Kotlin
 * libraries: its documents are one zip on its release, its server is written in Swift, and its rules name SwiftUI.
 */
internal object AiInSwift {
    /** The checkout of the package an app that is a Swift package has, and the server's folder in the repository. */
    const val CHECKOUT = ".build/checkouts/pantrix-ui-ios"
    const val SERVER = "ai/mcp"

    // The page's opening and its conversation.
    val Title = Words("Your assistant writes Pantrix, not a guess.", "Asistanın tahmin değil, Pantrix yazar.")
    val Lead = BySize(
        desktop = Words(
            "Pantrix UI iOS writes its own documents for coding assistants from its sources: an MCP server, a skill, ",
            "Pantrix UI iOS kodlama asistanları için belgelerini kendi kaynaklarından yazar: bir MCP sunucusu, bir " +
                "beceri, "
        ) to Words(
            " and the whole library as JSON. An assistant asks for what it needs and gets this library's Swift, not " +
                "a guess from SwiftUI or from Kotlin.",
            " ve bütün kütüphane JSON olarak. Asistan gerekeni sorar ve SwiftUI'dan ya da Kotlin'den bir tahmin " +
                "değil, bu kütüphanenin Swift'ini alır."
        ),
        tablet = Words("An MCP server, a skill, ", "Bir MCP sunucusu, bir beceri, ") to Words(
            " and the library as JSON, written from its sources. The assistant asks for what it needs and gets this " +
                "library's Swift.",
            " ve JSON olarak kütüphane; kaynaklarından yazılır. Asistan gerekeni sorar ve bu kütüphanenin Swift'ini " +
                "alır."
        ),
        phone = Words("An MCP server, a skill and ", "Bir MCP sunucusu, bir beceri ve ") to Words(
            ", written from the library's sources.",
            "; kütüphanenin kaynaklarından yazılır."
        )
    )

    /** The conversation's tools: the first two get what the server gives, and the third its rules. */
    val ToolCalls = AiSay.ToolCalls.take(2) + ToolCall(
        "get_rules()",
        BySize(
            Words(
                "Pantrix's views · text through Pantrix · values from the theme · a tagKey on every control",
                "Pantrix'in görünümleri · metin Pantrix'ten · değerler temadan · her kontrolde bir tagKey"
            )
        )
    )
    val Checks = listOf(BySize(Words("Pantrix's view, not SwiftUI's", "SwiftUI'ınki değil, Pantrix'in görünümü"))) +
        AiSay.Checks[1] +
        BySize(Words("The label from the String Catalog", "Etiket String Catalog'dan")) +
        BySize(Words("Parameters in their order", "Parametreler sırasıyla"))

    // The ways in.
    val WaysLead = BySize(
        Words(
            "All four are written from the library's sources: its documentation comments, the demo's pages and the " +
                "guides. They cannot drift from the code: a test stops them when they would.",
            "Dördü de kütüphanenin kaynaklarından yazılır: belge yorumlarından, demonun sayfalarından ve " +
                "rehberlerden. Koddan ayrılamazlar: ayrılacakları an bir test durdurur."
        ),
        tablet = Words(
            "All four come from the library's sources: its documentation comments, the demo's pages and the guides.",
            "Dördü de kütüphanenin kaynaklarından gelir: belge yorumları, demonun sayfaları ve rehberler."
        )
    )

    /** The four ways in, as the Kotlin libraries have them but for what each says. */
    fun ways(files: AssistantFiles): List<Way> = AiSay.ways(Library.Android).zip(said(files)).map { (way, own) ->
        val (body, where, link) = own
        Way(way.mark, if (way.mark == DATA) Words(where, where) else way.title, body, where, link)
    }

    @Suppress("LongMethod") // A list of the page's words: an entry a way in, each in two languages.
    private fun said(files: AssistantFiles): List<Triple<BySize<Words>, String, String?>> = listOf(
        Triple(
            BySize(
                Words(
                    "At this site's address, or built on your Mac from the package itself. The assistant chooses " +
                        "what to ask and takes only what it needs.",
                    "Bu sitenin adresinde ya da paketin kendisinden, Mac'inde derlenmiş hâlde. Asistan ne soracağını " +
                        "seçer ve yalnızca gerekeni alır."
                ),
                tablet = Words(
                    "At an address or built on your Mac; the assistant takes only what it needs.",
                    "Bir adreste ya da Mac'inde derlenmiş; asistan yalnızca gerekeni alır."
                ),
                phone = Words("An address; it takes only what it needs.", "Bir adres; yalnızca gerekeni alır.")
            ),
            files.mcp.substringAfter("://"),
            null
        ),
        Triple(
            BySize(
                Words(
                    "How to work with Pantrix: its rules, the steps of writing and reviewing a screen, SwiftUI's " +
                        "names in Pantrix.",
                    "Pantrix'le nasıl çalışılır: kuralları, bir ekranı yazmanın ve gözden geçirmenin adımları, " +
                        "SwiftUI'ın adlarının Pantrix'teki karşılıkları."
                ),
                tablet = Words(
                    "The rules, the steps of writing and reviewing a screen, SwiftUI's names in Pantrix.",
                    "Kurallar, bir ekranı yazmanın ve gözden geçirmenin adımları, SwiftUI'ın adlarının karşılıkları."
                ),
                phone = Words(
                    "The rules and the steps of writing a screen.",
                    "Kurallar ve bir ekranı yazmanın adımları."
                )
            ),
            "SKILL.md",
            files.skill
        ),
        Triple(
            BySize(
                Words(
                    "The index an assistant reads first, about 6,000 tokens. llms-full.txt holds everything in one " +
                        "file.",
                    "Asistanın önce okuduğu dizin, yaklaşık 6.000 token. llms-full.txt her şeyi tek dosyada tutar."
                ),
                tablet = Words(
                    "The index read first, about 6,000 tokens; llms-full.txt holds everything.",
                    "Önce okunan dizin, yaklaşık 6.000 token; llms-full.txt her şeyi tutar."
                ),
                phone = Words(
                    "The index read first, about 6,000 tokens.",
                    "Önce okunan dizin, yaklaşık 6.000 token."
                )
            ),
            files.llms.substringAfter("://"),
            files.llms
        ),
        Triple(
            BySize(
                Words(
                    "The library as data, with its JSON Schema: for tools, code generators and this site.",
                    "JSON Şeması'yla birlikte veri olarak kütüphane: araçlar, kod üreticileri ve bu site için."
                ),
                tablet = Words(
                    "The library as data with its JSON Schema, for tools and this site.",
                    "JSON Şeması'yla veri olarak kütüphane; araçlar ve bu site için."
                ),
                phone = Words("The library as data, with its schema.", "Şemasıyla birlikte veri olarak kütüphane.")
            ),
            files.jsonName,
            files.json
        )
    )

    // The setup.

    /** The setup's lead, with the server's [address] in it. */
    fun setupLead(address: String): BySize<Words> = BySize(
        Words(
            "The server answers at $address, so an assistant needs nothing but the address, on a Mac or on any other " +
                "machine. The package has a server of its own too, which runs on your Mac.",
            "Sunucu $address adresinde cevap verir; bir asistana, Mac'te ya da başka bir makinede, adresten başkası " +
                "gerekmez. Paketin kendi sunucusu da vardır; o Mac'inde çalışır."
        ),
        tablet = Words(
            "An assistant needs only the address; the package's own server runs on your Mac.",
            "Asistana yalnızca adres gerekir; paketin kendi sunucusu Mac'inde çalışır."
        ),
        phone = Words("The address is all an assistant needs.", "Bir asistana adres yeter.")
    )

    /** The note under the setup's steps: the command that builds the package's own server. */
    val OnYourMac = Words("The version your app has. ", "Uygulamanın aldığı sürüm. ")
    const val BUILD_SERVER = "swift build -c release --package-path $CHECKOUT/$SERVER"
    val OnYourMacEnd = Words(
        " builds a server that answers for the checkout itself.",
        " kopyanın kendisi için cevap veren bir sunucu derler."
    )

    /** What the card of the other clients says on the page that asks the server. */
    val Others = Words(
        "By the address; a client that takes none starts the package's server on a Mac.",
        "Adresle; adres almayan bir istemci paketin sunucusunu bir Mac'te başlatır."
    )

    /** The files: the release's zip, the documents this site serves out of it, and the release itself last. */
    @Suppress("LongMethod") // A list of the page's words: an entry a file, each in two languages.
    fun files(files: AssistantFiles): List<FileRow> = listOf(
        FileRow(
            title = Words("Every document, in a zip", "Bütün belgeler, bir zip'te"),
            name = files.skillZip,
            size = Words("about 5 MB", "yaklaşık 5 MB"),
            how = Words(
                "The skill comes out of it into the project, where the team gets it through git: ",
                "Beceri onun içinden projeye çıkar, ekip onu git'ten alır: "
            ),
            code = files.unzipSkill,
            url = files.releaseFile(files.skillZip),
            download = true
        ),
        FileRow(
            title = Words("The skill, to read", "Beceri, okumak için"),
            name = "SKILL.md",
            size = Words("about 12 KB", "yaklaşık 12 KB"),
            how = Words(
                "Its rules, and the references beside it that it leads to.",
                "Kuralları ve yanında durup götürdüğü referanslar."
            ),
            url = files.skill
        ),
        FileRow(
            title = Words("The index", "Dizin"),
            name = "llms.txt",
            size = Words("about 25 KB", "yaklaşık 25 KB"),
            how = Words(
                "What an assistant reads first; its links lead to this site's pages.",
                "Bir asistanın önce okuduğu; bağlantıları bu sitenin sayfalarına gider."
            ),
            url = files.llms
        ),
        FileRow(
            title = Words("Every document", "Bütün belgeler"),
            name = "llms-full.txt",
            size = Words("about 4 MB", "yaklaşık 4 MB"),
            how = Words(
                "Every page, guide and API reference in one file, for a wide context.",
                "Her sayfa, rehber ve API başvurusu tek dosyada, geniş bir bağlam için."
            ),
            url = files.llmsFull
        ),
        FileRow(
            title = Words("The library as data", "Veri olarak kütüphane"),
            name = files.jsonName,
            size = Words("about 4.6 MB", "yaklaşık 4,6 MB"),
            how = Words(
                "Its pages, its components and every public declaration, for tools and code generators.",
                "Sayfaları, bileşenleri ve her genel bildirimi; araçlar ve kod üreticileri için."
            ),
            url = files.json
        ),
        FileRow(
            title = Words("Its JSON Schema", "JSON Şeması"),
            name = files.schemaName,
            size = Words("about 13 KB", "yaklaşık 13 KB"),
            how = Words("What ${files.jsonName} holds.", "${files.jsonName}'ın ne tuttuğu."),
            url = files.schema
        ),
        FileRow(
            title = Words("The release", "Sürüm"),
            name = Library.Ios.release,
            size = Words("the package", "paket"),
            how = Words(
                "The package itself, its documents and its notes, on GitHub.",
                "Paketin kendisi, belgeleri ve notları, GitHub'da."
            ),
            url = files.releasePage
        )
    )

    // What the server answers.

    /** What two of the server's tools give, which Swift names otherwise. */
    val Tools: Map<String, BySize<Words>> = mapOf(
        "get_component_metadata" to BySize(
            Words(
                "A component as data: its module, keywords, tags and every parameter in its order.",
                "Veri olarak bir bileşen: modülü, anahtar sözcükleri, etiketleri ve sırasıyla her parametresi."
            ),
            tablet = Words(
                "A component as data: module, keywords, tags, parameters.",
                "Veri olarak bir bileşen: modül, anahtar sözcükler, etiketler, parametreler."
            ),
            phone = Words("A component as data.", "Veri olarak bir bileşen.")
        ),
        "search_icons" to BySize(Words("The icons of PantrixVector.", "PantrixVector'ün simgeleri."))
    )
    val ResourceUris = listOf(
        "pantrix://components",
        "pantrix://icons",
        "pantrix://library",
        "pantrix://schema",
        "pantrix://llms.txt",
        "pantrix://llms-full.txt",
        "pantrix://skill",
        "pantrix://documents/{key}"
    )

    /** The skill's rules: the ones Swift writes otherwise in its own words, and the rest as every library has them. */
    val Rules: List<Pair<BySize<Words>, BySize<Words>>> = ServerSay.Rules.map { rule ->
        OwnRules[rule.first.desktop.english] ?: rule
    }

    private val OwnRules: Map<String, Pair<BySize<Words>, BySize<Words>>>
        get() = mapOf(
            "No Material" to rule(
                Words("Pantrix’s views", "Pantrix'in görünümleri"),
                Words(
                    "PantrixButton and the rest, not SwiftUI’s Button, inside one PantrixTheme.",
                    "SwiftUI'ın Button'ı değil, PantrixButton ve ötekiler; tek bir PantrixTheme'in içinde."
                ),
                Words("Not SwiftUI’s Button or TextField.", "SwiftUI'ın Button'ı ya da TextField'ı değil.")
            ),
            "Text through Pantrix" to rule(
                Words("Text through Pantrix", "Metin Pantrix'ten"),
                Words(
                    "PantrixText and Pantrix’s fields, not SwiftUI’s Text or TextEditor.",
                    "PantrixText ve Pantrix'in alanları; SwiftUI'ın Text'i ya da TextEditor'ı değil."
                ),
                Words("Not SwiftUI’s Text.", "SwiftUI'ın Text'i değil.")
            ),
            "Values from the theme" to rule(
                Words("Values from the theme", "Değerler temadan"),
                Words(
                    "Colours, type, gaps and corners from \\.pantrixTheme, not written into a screen.",
                    "Renkler, yazı, boşluklar ve köşeler \\.pantrixTheme'den; bir ekrana yazılmaz."
                ),
                Words("Colours, type, gaps and corners.", "Renkler, yazı, boşluklar ve köşeler.")
            ),
            "An image says what it shows" to rule(
                Words("An image says what it shows", "Bir görsel ne gösterdiğini söyler"),
                Words(
                    "An accessibilityLabel, or nil for decoration; never empty.",
                    "Bir accessibilityLabel, süs içinse nil; asla boş değil."
                ),
                Words("Or nil for decoration.", "Ya da süs için nil.")
            ),
            "Start and end, not left and right" to rule(
                Words("Leading and trailing", "Baş ve son"),
                Words(
                    ".leading and .trailing, so that a screen turns round in a language read from right to left.",
                    ".leading ve .trailing; böylece bir ekran sağdan sola okunan bir dilde döner."
                ),
                Words("Never left and right.", "Asla sol ve sağ değil.")
            ),
            "Imports from the documents" to rule(
                Words("A binding for a value", "Bir değer için bir bağ"),
                Words(
                    "selected: \$country holds a value and its change; an overlay is shown by one.",
                    "selected: \$country bir değeri ve değişimini tutar; bir katman da onunla gösterilir."
                ),
                Words("A value and its change are one.", "Bir değer ve değişimi birdir.")
            ),
            "Parameters from the documents" to rule(
                Words("Parameters from the documents", "Parametreler belgelerden"),
                Words(
                    "Looked up before a call and given in their order: Swift takes no other.",
                    "Bir çağrıdan önce bakılır ve sırasıyla verilir: Swift başkasını almaz."
                ),
                Words("In their order, as documented.", "Belgelendiği sırayla.")
            ),
            "Words from resources" to rule(
                Words("Words from the String Catalog", "Sözler String Catalog'dan"),
                Words(
                    "What the app shows is String(localized:); Pantrix's components say their own.",
                    "Uygulamanın gösterdiği String(localized:)'dir; Pantrix'in bileşenleri kendi sözlerini söyler."
                ),
                Words("String(localized:), not a literal.", "Düz metin değil, String(localized:).")
            )
        )

    private fun rule(
        title: Words,
        asks: Words,
        inShort: Words
    ) = BySize(title) to BySize(asks, tablet = inShort)

    val DriftLead = Words(
        "The documents are written from the library's sources, and its tests stop on any of these:",
        "Belgeler kütüphanenin kaynaklarından yazılır ve testleri bunlardan herhangi birinde durur:"
    )
    val Drift = BySize(
        listOf(
            Words("A public name with no documentation", "Belgesi olmayan genel bir ad"),
            Words(
                "A declaration, or a parameter of one, without its Turkish",
                "Türkçesi olmayan bir bildirim ya da parametre"
            ),
            Words(
                "The skill or a guide naming what the library does not have",
                "Becerinin ya da bir rehberin kütüphanede olmayanı anması"
            ),
            Words(
                "A call in them whose arguments are not the library's, in its order",
                "İçlerindeki bir çağrının argümanlarının kütüphanenin sırasıyla onunkiler olmaması"
            ),
            Words("A component without keywords", "Anahtar sözcüksüz bir bileşen"),
            Words("A guide whose English has parted from its Turkish", "İngilizcesi Türkçesinden ayrılmış bir rehber")
        ),
        tablet = listOf(
            Words("A public name with no documentation stops them", "Belgesi olmayan genel bir ad onları durdurur"),
            Words("So does a component without keywords", "Anahtar sözcüksüz bir bileşen de"),
            Words("And the skill naming what the library does not have", "Kütüphanede olmayanı anan beceri de"),
            Words(
                "And a guide whose English has parted from its Turkish",
                "İngilizcesi Türkçesinden ayrılmış bir rehber de"
            )
        )
    )
    val DriftPhone = Words(
        " the library's tests stop on a public name with no documentation, a call that is not the library's, or a " +
            "skill naming what the library does not have.",
        " kütüphanenin testleri belgesi olmayan genel bir adda, kütüphanenin olmayan bir çağrıda ya da kütüphanede " +
            "olmayanı anan bir beceride durur."
    )

    /** The mark of the card of the library as data, whose title is its file's name. */
    private const val DATA = "{ }"
}
