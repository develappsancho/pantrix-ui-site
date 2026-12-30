package com.pantrixui.site.core.model

/**
 * A word or a sentence the site writes itself, in each language it is written in.
 *
 * @property english what it says in English.
 * @property turkish what it says in Turkish.
 */
data class Words(
    val english: String,
    val turkish: String
) {
    /** What it says in [language]. */
    fun of(language: Language): String = when (language) {
        Language.English -> english
        Language.Turkish -> turkish
    }
}

/**
 * The topics the guides page groups the library's guides by.
 *
 * @property title what the topic is called.
 */
enum class GuideTopic(
    val title: Words,
    private val note: Words,
    private val androidNote: Words = note,
    private val iosNote: Words = note
) {
    Layout(
        Words("Layout and windows", "Düzen ve pencereler"),
        Words(
            "Fitting a screen to its window, its panes and its bars.",
            "Bir ekranı penceresine, bölmelerine ve çubuklarına uydurmak."
        )
    ),
    Text(
        Words("Text and input", "Metin ve giriş"),
        Words("Fields, keyboards, type and the order of words.", "Alanlar, klavyeler, yazı ve sözcüklerin sırası.")
    ),
    Platform(
        Words("Platform services", "Platform hizmetleri"),
        Words("What common code cannot reach by itself.", "Ortak kodun kendi başına ulaşamadıkları."),
        Words("What a composable cannot reach by itself.", "Bir composable'ın kendi başına ulaşamadıkları."),
        Words("What a view asks of iOS.", "Bir görünümün iOS'tan istedikleri.")
    ),
    Quality(
        Words("Quality and tooling", "Kalite ve araçlar"),
        Words(
            "Tests, checks and the tools around an app.",
            "Testler, denetimler ve bir uygulamanın çevresindeki araçlar."
        )
    );

    /** The line under its heading: what its guides are about, in [library]. */
    fun note(library: Library): Words = when (library) {
        Library.Multiplatform -> note
        Library.Android -> androidNote
        Library.Ios -> iosNote
    }
}

/** A platform a guide's problem is seen on, where it is not seen on all of them. */
enum class GuidePlatform {
    Android,
    Ios,
    Desktop,
    Web
}

/**
 * What the site says of one of a library's guides, beside the guide itself: the guides come from the library's
 * documents, and what a card says of each is the site's own.
 *
 * @property key the guide's key, its address: `keyboard-dismissal` is `/docs/guides/keyboard-dismissal`.
 * @property topic the group the guides page lists it in.
 * @property title what its card, its page and the menu call it.
 * @property summary its card's line: what it answers.
 * @property menuTitle a shorter name for the narrow sidebar, where [title] is too long for it.
 * @property everyApp whether its problem is every app's that is written on [library]'s ground, not Pantrix's own.
 * @property seenOn the platforms its problem is seen on, or none where it is seen on every one.
 * @property withoutPantrix whether it gives its fix without the library too, for any project to copy.
 * @property library the library whose guide it is.
 * @property origin the key of Compose Multiplatform's guide it answers to, where the library calls its own otherwise:
 *   Pantrix UI iOS's `lint` is `detekt`.
 */
data class GuideEntry(
    val key: String,
    val topic: GuideTopic,
    val title: Words,
    val summary: Words,
    val menuTitle: Words? = null,
    val everyApp: Boolean = false,
    val seenOn: Set<GuidePlatform> = emptySet(),
    val withoutPantrix: Boolean = false,
    val library: Library = Library.Multiplatform,
    val origin: String = key
) {
    /**
     * Where the library keeps the guide in [language], on its repository: the text the site's page is written from,
     * `docs/guide/keyboard-dismissal/KEYBOARD_DISMISSAL_GUIDE.en.md` in English, and Pantrix UI iOS's
     * `docs/guides/keyboard-dismissal.md`.
     */
    fun source(language: Language): String {
        if (library == Library.Ios) {
            val file = if (language == Language.English) "$key.md" else "$key.${language.code}.md"
            return "${library.repository}/blob/main/docs/guides/$file"
        }
        val name = key.uppercase().replace('-', '_') + "_GUIDE"
        val suffix = when (language) {
            Language.English -> ".en.md"
            Language.Turkish -> ".md"
        }
        return "${library.repository}/blob/main/docs/guide/$key/$name$suffix"
    }

    /** What the site says of Pantrix UI Android's guide of the same key, or null where that library has none. */
    internal fun ofAndroid(): GuideEntry? = AndroidGuides[key]?.let { android ->
        copy(
            title = android.title ?: title,
            summary = android.summary ?: summary,
            // Every guide of a library for Android alone is seen on Android.
            seenOn = emptySet(),
            library = Library.Android
        )
    }

    /** The same of Pantrix UI iOS's, whose guides give what is done with the library and no fix without it. */
    internal fun ofIos(): GuideEntry? = IosGuides[key]?.let { ios ->
        copy(
            key = ios.key ?: key,
            title = ios.title ?: title,
            summary = ios.summary ?: summary,
            seenOn = emptySet(),
            withoutPantrix = false,
            library = Library.Ios,
            origin = key
        )
    }
}

/**
 * The guides of each library as the site lists them, in the order each topic shows them. A guide a library adds gets a
 * line here, one of Pantrix UI Android's in [AndroidGuides] too and one of Pantrix UI iOS's in [IosGuides], or the
 * content tool stops the build: the site lists every guide the documents hold.
 */
object GuideCatalogue {
    /** Compose Multiplatform's guides. */
    val entries: List<GuideEntry> = listOf(
        GuideEntry(
            key = "adaptive",
            topic = GuideTopic.Layout,
            title = Words("Fitting the window", "Pencereye uyum"),
            summary = Words(
                "The window’s size classes, posture and folds that PantrixTheme gives, and how a test fixes them.",
                "PantrixTheme'in verdiği pencere boyut sınıfları, duruş ve katlar, ve bir testin onları nasıl " +
                    "sabitlediği."
            )
        ),
        GuideEntry(
            key = "adaptive-usage",
            topic = GuideTopic.Layout,
            title = Words("Which window helper, when", "Hangi pencere yardımcısı, ne zaman"),
            summary = Words(
                "Three screens worked through: which helper answers which question, and how state survives a " +
                    "resize.",
                "Baştan sona üç ekran: hangi yardımcının hangi soruyu yanıtladığı ve durumun boyut değişiminden " +
                    "nasıl sağ çıktığı."
            )
        ),
        GuideEntry(
            key = "adaptive-rules",
            topic = GuideTopic.Layout,
            title = Words("The rules of an adaptive interface", "Uyarlanabilir arayüzün kuralları"),
            summary = Words(
                "What changes with the window and what stays: its classes, a page’s margins and columns, folds and " +
                    "touch.",
                "Pencereyle ne değişir, ne aynı kalır: sınıfları, sayfanın kenarları ve sütunları, katlar ve dokunma."
            )
        ),
        GuideEntry(
            key = "window-title",
            topic = GuideTopic.Layout,
            title = Words("The window’s title", "Pencerenin başlığı"),
            summary = Words(
                "One window and many screens: the window’s name kept in step with what is shown.",
                "Tek pencere, çok ekran: pencerenin adı gösterilenle birlikte değişir."
            ),
            everyApp = true,
            seenOn = setOf(GuidePlatform.Desktop, GuidePlatform.Web),
            withoutPantrix = true
        ),
        GuideEntry(
            key = "scroll-padding",
            topic = GuideTopic.Layout,
            title = Words("Focus beneath a bar", "Bir çubuğun altında kalan odak"),
            summary = Words(
                "Keyboard focus that slides behind a top or bottom bar, and the modifier that keeps it in view.",
                "Üst ya da alt çubuğun arkasına kayan klavye odağı ve onu görünür tutan değiştirici."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "pointer-icons",
            topic = GuideTopic.Layout,
            title = Words("Resize pointers", "Boyutlandırma imleçleri"),
            summary = Words(
                "The pointer that should change over a handle that resizes, on every platform but iOS.",
                "Boyutlandıran bir tutamacın üstünde değişmesi gereken imleç, iOS dışındaki her platformda."
            ),
            everyApp = true,
            seenOn = setOf(GuidePlatform.Android, GuidePlatform.Desktop, GuidePlatform.Web),
            withoutPantrix = true
        ),
        GuideEntry(
            key = "system-bars",
            topic = GuideTopic.Layout,
            title = Words("System bars that follow the theme", "Temayı izleyen sistem çubukları"),
            summary = Words(
                "The system’s bars, keyboard and controls in the app’s own light or dark, not the system’s.",
                "Sistemin çubukları, klavyesi ve kontrolleri, sistemin değil uygulamanın açık ya da koyu temasında."
            ),
            everyApp = true,
            seenOn = setOf(GuidePlatform.Android, GuidePlatform.Ios),
            withoutPantrix = true
        ),
        GuideEntry(
            key = "modal",
            topic = GuideTopic.Layout,
            title = Words("A modal layer of the app’s own", "Uygulamanın kendi modal katmanı"),
            summary = Words(
                "A scrim over the whole window and content the app draws over it, the same on every platform.",
                "Bütün pencerenin üstünde bir perde ve onun üstünde uygulamanın çizdiği içerik, her platformda aynı."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "keyboard-dismissal",
            topic = GuideTopic.Text,
            title = Words("Putting the keyboard away", "Klavyeyi kapatma"),
            summary = Words(
                "Why a field’s keyboard stays open on an iPhone, and the tap outside that puts it away.",
                "Bir alanın klavyesi iPhone'da neden açık kalır, ve onu kapatan dışarıya dokunuş."
            ),
            everyApp = true,
            seenOn = setOf(GuidePlatform.Ios, GuidePlatform.Android, GuidePlatform.Web),
            withoutPantrix = true
        ),
        GuideEntry(
            key = "number-keyboard",
            topic = GuideTopic.Text,
            title = Words("A number field and its action key", "Sayı alanı ve eylem tuşu"),
            summary = Words(
                "A number field that cannot be sent on an iPhone, and the action key that sends it.",
                "iPhone'da gönderilemeyen bir sayı alanı ve onu gönderen eylem tuşu."
            ),
            everyApp = true,
            seenOn = setOf(GuidePlatform.Ios),
            withoutPantrix = true
        ),
        GuideEntry(
            key = "keyboard-shortcuts",
            topic = GuideTopic.Text,
            title = Words("Keyboard shortcuts", "Klavye kısayolları"),
            summary = Words(
                "A shortcut for the whole window, Cmd+K or Ctrl+K, written once for each system, and one by the " +
                    "character typed.",
                "Bütün pencerenin kısayolu, Cmd+K ya da Ctrl+K, her sistem için bir kez yazılır; bir de yazılan " +
                    "karakterle kısayol."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "typography",
            topic = GuideTopic.Text,
            title = Words("Typography", "Tipografi"),
            summary = Words(
                "The type scale, what text with no style is set in, and the size of what is typed.",
                "Yazı ölçeği, stili verilmeyen yazının neyle yazıldığı ve yazılanın boyu."
            ),
            everyApp = true
        ),
        GuideEntry(
            key = "web-fonts",
            topic = GuideTopic.Text,
            title = Words("A typeface that arrives late on the web", "Web'de geç gelen yazı tipi"),
            summary = Words(
                "Why an app’s own typeface comes a moment late on the web, measured and cured.",
                "Bir uygulamanın kendi yazı tipi web'de neden bir an geç gelir, ölçülmüş ve giderilmiş hâliyle."
            ),
            menuTitle = Words("A typeface that arrives late", "Geç gelen yazı tipi"),
            everyApp = true,
            seenOn = setOf(GuidePlatform.Web),
            withoutPantrix = true
        ),
        GuideEntry(
            key = "text-order",
            topic = GuideTopic.Text,
            title = Words("Sorting by a language’s alphabet", "Bir dilin alfabesine göre sıralama"),
            summary = Words(
                "A list of names in the order of the language’s alphabet, not of character codes.",
                "Bir ad listesi, karakter kodlarının değil dilin alfabesinin sırasıyla."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "language",
            topic = GuideTopic.Text,
            title = Words("The app's own words", "Uygulamanın kendi sözleri"),
            summary = Words(
                "An app's words in the language its reader chooses, beside the library's, switched by the same locale.",
                "Uygulamanın sözleri, okurunun seçtiği dilde, kütüphanenin sözlerinin yanında, aynı locale ile değişir."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "number-format",
            topic = GuideTopic.Text,
            title = Words("Formatting numbers", "Sayıları biçimlendirme"),
            summary = Words(
                "An amount that comes out the same on every platform, in each language’s digits.",
                "Her platformda aynı çıkan, her dilin kendi rakamlarıyla yazılan bir tutar."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "date-time",
            topic = GuideTopic.Platform,
            title = Words("Date and time", "Tarih ve saat"),
            summary = Words(
                "A day and a time of day in common code without a date library, and how they become a moment.",
                "Ortak kodda tarih kütüphanesi olmadan bir gün ve bir saat, ve bir ana nasıl dönüştükleri."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "clipboard",
            topic = GuideTopic.Platform,
            title = Words("Copying text to the clipboard", "Panoya metin kopyalama"),
            summary = Words(
                "Copying is not one call: what a copy button should say, and when, on each platform.",
                "Kopyalamak tek bir çağrı değildir: bir kopyalama düğmesi her platformda ne zaman ne demeli."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "sharing",
            topic = GuideTopic.Platform,
            title = Words(
                "Sending a text or a file to another app",
                "Bir metni ya da dosyayı başka bir uygulamaya göndermek"
            ),
            summary = Words(
                "The platform's share sheet from common code, for a text, a link or a file, and what each platform " +
                    "says back.",
                "Ortak koddan platformun paylaşım sayfası, bir metin, bir bağlantı ya da bir dosya için; ve her " +
                    "platformun ne cevap verdiği."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "files",
            topic = GuideTopic.Platform,
            title = Words("Picking, dropping and saving files", "Dosya seçmek, bırakmak ve kaydetmek"),
            summary = Words(
                "A file the user picks or drops, read in common code, and one the app makes, saved where the user " +
                    "says.",
                "Kullanıcının seçtiği ya da bıraktığı bir dosya ortak kodda okunur; uygulamanın yaptığı bir dosya da " +
                    "kullanıcının dediği yere kaydedilir."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "chart-export",
            topic = GuideTopic.Platform,
            title = Words("Exporting a chart as a file", "Bir grafiği dosya olarak dışa aktarma"),
            summary = Words(
                "A chart as PNG, SVG or PDF, and how the file reaches the user on each platform.",
                "PNG, SVG ya da PDF olarak bir grafik, ve dosyanın her platformda kullanıcıya nasıl ulaştığı."
            )
        ),
        GuideEntry(
            key = "testing",
            topic = GuideTopic.Quality,
            title = Words("Testing a screen", "Bir ekranı test etmek"),
            summary = Words(
                "Tests that answer the same on every machine: tags, a fixed theme and doubles of the platform.",
                "Her makinede aynı yanıtı veren testler: etiketler, sabit bir tema ve platformun yerine geçenler."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "previews",
            topic = GuideTopic.Quality,
            title = Words("Previewing a screen's states", "Bir ekranın hâllerini önizlemek"),
            summary = Words(
                "A preview drawn on the platform, in the theme and at the window size it is meant for.",
                "Amaçlandığı platformda, temada ve pencere boyunda çizilen bir önizleme."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "diagnostics",
            topic = GuideTopic.Quality,
            title = Words("Runtime diagnostics", "Çalışma anı tanılaması"),
            summary = Words(
                "Flaws seen only on a running screen, caught in the app’s own debug build.",
                "Yalnızca çalışan bir ekranda görülen kusurlar, uygulamanın kendi hata ayıklama derlemesinde yakalanır."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "semantics-tree",
            topic = GuideTopic.Quality,
            title = Words("A small semantics tree for iOS", "iOS için küçük bir semantik ağaç"),
            summary = Words(
                "Why a long screen stalls on iOS while its accessibility tree is read, and how the tree is kept small.",
                "Uzun bir ekranın iOS'ta, erişilebilirlik ağacı okunurken, neden takıldığı ve ağacın nasıl küçük " +
                    "tutulduğu."
            ),
            everyApp = true,
            seenOn = setOf(GuidePlatform.Ios),
            withoutPantrix = true
        ),
        GuideEntry(
            key = "detekt",
            topic = GuideTopic.Quality,
            title = Words("detekt rules in your app", "Uygulamanızda detekt kuralları"),
            summary = Words(
                "The rules the library keeps, and the ones an app turns on.",
                "Kütüphanenin uyduğu kurallar ve bir uygulamanın açtıkları."
            )
        ),
        GuideEntry(
            key = "analytics",
            topic = GuideTopic.Quality,
            title = Words("Connecting events to analytics", "Olayları analitiğe bağlamak"),
            summary = Words(
                "The events the components report, what they never carry, and a connector to a product.",
                "Bileşenlerin bildirdiği olaylar, hiçbir zaman taşımadıkları ve bir ürüne bağlayan sınıf."
            ),
            everyApp = true,
            withoutPantrix = true
        ),
        GuideEntry(
            key = "material3",
            topic = GuideTopic.Quality,
            title = Words("The Material 3 bridge", "Material 3 köprüsü"),
            summary = Words(
                "Moving from Material 3 a screen at a time, both themes speaking the same colours.",
                "Material 3'ten ekran ekran geçmek, iki tema aynı renkleri konuşarak."
            ),
            everyApp = true
        ),
        GuideEntry(
            key = "ai",
            topic = GuideTopic.Quality,
            title = Words("Teaching Pantrix to an assistant", "Pantrix'i bir asistana öğretmek"),
            summary = Words(
                "The documents and the MCP server that teach Pantrix to Claude, Copilot or Cursor.",
                "Pantrix'i Claude'a, Copilot'a ya da Cursor'a öğreten belgeler ve MCP sunucusu."
            ),
            everyApp = true
        ),
        GuideEntry(
            key = "web-compatibility",
            topic = GuideTopic.Quality,
            title = Words("An app that opens in every browser", "Her tarayıcıda açılan uygulama"),
            summary = Words(
                "A web app that stays blank in an old browser or on a phone, and a JavaScript build that opens it.",
                "Eski bir tarayıcıda ya da telefonda boş kalan web uygulaması, ve onu açan JavaScript sürümü."
            ),
            menuTitle = Words("Every browser", "Her tarayıcı"),
            everyApp = true,
            seenOn = setOf(GuidePlatform.Web),
            withoutPantrix = true
        )
    )

    private val byLibrary: Map<Library, List<GuideEntry>> = mapOf(
        Library.Multiplatform to entries,
        Library.Android to entries.mapNotNull { it.ofAndroid() },
        Library.Ios to entries.mapNotNull { it.ofIos() }
    )

    /** The guides of [library]. */
    fun of(library: Library): List<GuideEntry> = byLibrary.getValue(library)

    /**
     * The guide of [library] that answers what [key], a guide of any of them, does: the one of the same key, or the one
     * that library calls otherwise, `lint` for `detekt`. Null where it has none.
     */
    fun answering(
        key: String,
        library: Library
    ): GuideEntry? {
        val origin = Library.entries.firstNotNullOfOrNull { of(key, it) }?.origin ?: return null
        return of(library).firstOrNull { it.origin == origin }
    }

    /** What the site says of the guide [key] of [library], or null where it lists no such guide. */
    fun of(
        key: String,
        library: Library = Library.Multiplatform
    ): GuideEntry? = of(library).firstOrNull { it.key == key }

    /** The guide listed before [key] in [library], which its page's foot leads back to, or null for the first. */
    fun previousOf(
        key: String,
        library: Library = Library.Multiplatform
    ): GuideEntry? = of(library).let { guides -> guides.getOrNull(guides.indexOfFirst { it.key == key } - 1) }

    /**
     * The guide listed after [key] in [library], which its page's foot leads on to, or null for the last and for no
     * guide.
     */
    fun nextOf(
        key: String,
        library: Library = Library.Multiplatform
    ): GuideEntry? {
        val guides = of(library)
        val index = guides.indexOfFirst { it.key == key }
        return if (index < 0) null else guides.getOrNull(index + 1)
    }
}
