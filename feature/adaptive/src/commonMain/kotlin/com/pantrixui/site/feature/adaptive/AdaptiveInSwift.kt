package com.pantrixui.site.feature.adaptive

import com.pantrixui.site.core.designsystem.device.SimDevice
import com.pantrixui.site.core.model.Words

/** What the adaptive page says to a reader of Pantrix UI iOS where it is not what it says to one of Compose. */
internal object AdaptiveInSwift {
    val Lead = Words(
        "Pantrix reads the window, not the device: its width class, its height and how a folding iPhone is held. The " +
            "scaffolds move the navigation, split the panes and meet at the fold by themselves. Pick a window below " +
            "and watch one app lay itself out.",
        "Pantrix cihazı değil pencereyi okur: genişlik sınıfını, yüksekliğini ve katlanan bir iPhone'un nasıl " +
            "tutulduğunu. İskeletler gezinmeyi taşır, bölmeleri ayırır ve katlanma yerinde kendiliğinden buluşur. " +
            "Aşağıdan bir pencere seç ve bir uygulamanın kendini nasıl yerleştirdiğine bak."
    )
    val ClassesLead = Words(
        "The widths are the same in each of Pantrix's libraries. What is measured is the window: an app in Split " +
            "View, in an iPad window dragged narrower or on an external display is as wide as that window. The " +
            "marker is the window chosen above.",
        "Genişlikler Pantrix'in her kütüphanesinde aynıdır. Ölçülen pencerenin kendisidir: Split View'daki, " +
            "daraltılmış bir iPad penceresindeki ya da harici bir ekrandaki bir uygulama o pencere kadar geniştir. " +
            "İşaret, yukarıda seçilen penceredir."
    )

    /** What a window of the simulator is called. */
    fun device(device: SimDevice): Words = when (device) {
        SimDevice.Phone -> Words("iPhone", "iPhone")
        SimDevice.PhoneSide -> Words("iPhone on its side", "Yan duran iPhone")
        SimDevice.Book -> Words("iPhone Duo, book", "iPhone Duo, kitap")
        SimDevice.Table -> Words("iPhone Duo, table", "iPhone Duo, masa")
        SimDevice.Tablet -> Words("iPad", "iPad")
        SimDevice.Laptop -> Words("Large iPad window", "Büyük iPad penceresi")
        SimDevice.Desktop -> Words("External display", "Harici ekran")
    }

    /** The three heights: each with its measure and what has it. */
    val Heights: List<Triple<Words, Words, Words>> = listOf(
        Triple(
            Words("Height Compact", "Yükseklik Compact"),
            Words("under 480pt", "480pt altı"),
            Words(
                "An iPhone on its side: no bar at the bottom, the main action in the header.",
                "Yan duran iPhone: altta çubuk yok, asıl eylem başlıkta."
            )
        ),
        Triple(
            Words("Height Medium", "Yükseklik Medium"),
            Words("480–899pt", "480–899pt"),
            Words("An iPhone upright, an iPad on its side.", "Dik duran iPhone, yan duran iPad.")
        ),
        Triple(
            Words("Height Expanded", "Yükseklik Expanded"),
            Words("900pt and up", "900pt ve üstü"),
            Words("An iPad upright, an external display.", "Dik duran iPad, harici bir ekran.")
        )
    )

    /** Which helper answers which need. */
    val Helpers: List<Pair<Words, String>> = listOf(
        Words("A value by width", "Genişliğe göre bir değer") to "window.byWidth(compact: 2, medium: 4)",
        Words("The page’s margin and gutter", "Sayfanın kenar boşluğu ve aralığı") to
            "theme.layout(for: window).margin / .gutter",
        Words("A value by height", "Yüksekliğe göre bir değer") to "window.byHeight(compact: 44, medium: 56)",
        Words("A value by posture", "Duruşa göre bir değer") to "window.byPosture(flat: 1, book: 2, tabletop: 2)",
        Words("\"The phone layout?\"", "\"Telefon düzeni mi?\"") to "window.isNarrow",
        Words("\"A bar fits at the bottom?\"", "\"Altta çubuk sığar mı?\"") to "window.isShort",
        Words("From this class on", "Bu sınıftan itibaren") to "window.widthClass >= .expanded",
        Words("Limits of your own", "Kendi sınırların") to "PantrixTheme(breakpoints: .init(medium: 640))",
        Words("The component’s own room", "Bileşenin kendi yeri") to "PantrixWindowReader { room in … }",
        Words("The room a finger needs", "Bir parmağın istediği yer") to "theme.platform.minTouchTarget"
    )

    /** What not to do, and what to do in its place. */
    val Pitfalls: List<Pair<Words, Words>> = listOf(
        Words(
            "Writing the same view in both branches of an if",
            "Aynı görünümü bir if'in iki dalında da yazmak"
        ) to Words(
            "Write it once and change its arrangement: AnyLayout, or a value",
            "Bir kez yaz, dizilişini değiştir: AnyLayout ya da bir değer"
        ),
        Words("Asking the window inside a component", "Bir bileşenin içinde pencereye sormak") to
            Words("Ask its own room with PantrixWindowReader", "PantrixWindowReader ile kendi yerine sor"),
        Words("Reading window.size for a layout", "Bir düzen için window.size okumak") to
            Words(
                "Read the class; limits of your own go to the theme, breakpoints:",
                "Sınıfı oku; kendi sınırların temaya verilir, breakpoints:"
            ),
        Words(
            "Choosing the margin by hand: byWidth(compact: 16, medium: 24)",
            "Kenar boşluğunu elle seçmek: byWidth(compact: 16, medium: 24)"
        ) to Words("theme.layout(for: window).margin", "theme.layout(for: window).margin"),
        Words("Taking isNarrow for \"an iPhone\"", "isNarrow'u \"iPhone\" sanmak") to
            Words(
                "An iPhone on its side is Expanded: isShort tells it",
                "Yan duran bir iPhone Expanded'dır: isShort söyler"
            ),
        Words("Asking userInterfaceIdiom for an iPad", "iPad mi diye userInterfaceIdiom'a sormak") to
            Words(
                "Read the window: an iPad in Split View gives an iPhone's",
                "Pencereyi oku: Split View'daki bir iPad bir iPhone'unkini verir"
            )
    )

    /** One of the page's six patterns, by the names it has in Swift. */
    fun pattern(pattern: Pattern): Pattern = Pattern(
        api = Names[pattern.code] ?: pattern.api,
        title = pattern.title,
        body = if (pattern.code == "list-detail") ListDetail else pattern.body,
        code = pattern.code,
        sketches = pattern.sketches,
        minis = pattern.minis
    )

    private val Names = mapOf("columns" to "5 · theme.layout(for:)", "own-box" to "6 · PantrixWindowReader")

    private val ListDetail = Words(
        "An inbox, settings, contacts. In one pane the detail slides in over the list, and a swipe from the edge " +
            "brings the list again. VoiceOver goes with the pane, and the list's width can be dragged.",
        "Bir gelen kutusu, ayarlar, kişiler. Tek bölmede ayrıntı listenin üstüne kayar, kenardan bir kaydırma da " +
            "listeyi getirir. VoiceOver bölmeyle birlikte gider, listenin genişliği sürüklenebilir."
    )

    /** Why the simulator's call looks as it does in a flat window. */
    val WhyVideoFlat = Words(
        "Flat, the picture takes the whole window and the controls ride over its bottom: flatControls: .overlay.",
        "Düz dururken görüntü bütün pencereyi alır, denetimler altının üstünde durur: flatControls: .overlay."
    )
}
