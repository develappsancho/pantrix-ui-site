package com.pantrixui.site.core.model

/**
 * What the site says of a guide of Pantrix UI Android, where it is not what it says of Compose Multiplatform's guide
 * of the same key: the two libraries write their guides apart, each on the ground its own apps stand on.
 *
 * @property summary its card's line, or null where the other guide's holds for it too.
 * @property title what its card, its page and the menu call it, or null where both have one title.
 */
internal class AndroidGuide(
    val summary: Words? = null,
    val title: Words? = null
)

/**
 * The guides of Pantrix UI Android, by their keys in [GuideCatalogue]: one is not here where the library has none of
 * it, as it has none about a browser or about a desktop's window.
 */
internal val AndroidGuides: Map<String, AndroidGuide> = mapOf(
    "adaptive" to AndroidGuide(),
    "adaptive-usage" to AndroidGuide(),
    "adaptive-rules" to AndroidGuide(),
    "scroll-padding" to AndroidGuide(),
    "pointer-icons" to AndroidGuide(
        Words(
            "The pointer that should change over a handle that resizes, for a mouse on a tablet or a Chromebook.",
            "Boyutlandıran bir tutamacın üstünde değişmesi gereken imleç: tablette ya da Chromebook'ta bir fare için."
        )
    ),
    "system-bars" to AndroidGuide(
        Words(
            "The status bar and the navigation bar in the app’s own light or dark, not the system’s.",
            "Durum çubuğu ve gezinme çubuğu, sistemin değil uygulamanın açık ya da koyu temasında."
        )
    ),
    "modal" to AndroidGuide(
        Words(
            "A scrim over the whole window and content the app draws over it, without what a Dialog decides by itself.",
            "Bütün pencerenin üstünde bir perde ve onun üstünde uygulamanın çizdiği içerik, bir Dialog'un kendi " +
                "başına verdiği kararlar olmadan."
        )
    ),
    "keyboard-dismissal" to AndroidGuide(
        Words(
            "Why a tap beside a field leaves its keyboard open, and how that tap is made to put it away.",
            "Bir alanın yanına dokunmak klavyesini neden açık bırakır, ve o dokunuş klavyeyi nasıl kapatır."
        )
    ),
    "number-keyboard" to AndroidGuide(
        Words(
            "A field that takes numbers alone, whatever its keyboard offers, and the action key that sends it.",
            "Klavyesi ne sunarsa sunsun yalnızca sayı alan bir alan, ve onu gönderen eylem tuşu."
        )
    ),
    "keyboard-shortcuts" to AndroidGuide(
        Words(
            "A shortcut for the whole window, Ctrl+K, that works while nothing has the focus too, and one by the " +
                "character typed.",
            "Bütün pencerenin kısayolu, Ctrl+K; hiçbir şey odakta değilken de çalışır. Bir de yazılan karakterle " +
                "kısayol."
        )
    ),
    "typography" to AndroidGuide(),
    "text-order" to AndroidGuide(),
    "language" to AndroidGuide(),
    "number-format" to AndroidGuide(
        Words(
            "An amount that comes out the same on every phone and in its tests, in each language’s digits.",
            "Her telefonda ve testlerinde aynı çıkan, her dilin kendi rakamlarıyla yazılan bir tutar."
        )
    ),
    "date-time" to AndroidGuide(
        Words(
            "A day and a time of day from API 24 without a date library, and how they become a moment.",
            "API 24'ten başlayarak tarih kütüphanesi olmadan bir gün ve bir saat, ve bir ana nasıl dönüştükleri."
        )
    ),
    "clipboard" to AndroidGuide(
        Words(
            "Copying is not one call: what a copy button should say, and when, now that Android 13 says it too.",
            "Kopyalamak tek bir çağrı değildir: Android 13 kopyayı kendisi gösterirken bir kopyalama düğmesi ne " +
                "zaman ne demeli."
        )
    ),
    "sharing" to AndroidGuide(
        Words(
            "The system’s chooser from a composable, for a text, a link or a file, and what the app learns of it.",
            "Bir composable'dan sistemin paylaşım penceresi, bir metin, bir bağlantı ya da bir dosya için; ve " +
                "uygulamanın ondan ne öğrendiği."
        )
    ),
    "files" to AndroidGuide(
        Words(
            "A file the user picks or drops, read by the app, and one the app makes, saved where the user says.",
            "Kullanıcının seçtiği ya da bıraktığı, uygulamanın okuduğu bir dosya; ve uygulamanın yaptığı, " +
                "kullanıcının dediği yere kaydedilen bir dosya."
        )
    ),
    "chart-export" to AndroidGuide(
        Words(
            "A chart as PNG, SVG or PDF, and how the file reaches the user.",
            "PNG, SVG ya da PDF olarak bir grafik, ve dosyanın kullanıcıya nasıl ulaştığı."
        )
    ),
    "testing" to AndroidGuide(
        Words(
            "Tests that answer the same on every machine: tags, a fixed theme and doubles of the device’s services.",
            "Her makinede aynı yanıtı veren testler: etiketler, sabit bir tema ve cihaz hizmetlerinin yerine geçenler."
        )
    ),
    "previews" to AndroidGuide(
        Words(
            "A preview drawn the same every day, in the theme, the window and the fold it is meant for.",
            "Her gün aynı çizilen bir önizleme: amaçlandığı temada, pencerede ve katta."
        )
    ),
    "diagnostics" to AndroidGuide(),
    "semantics-tree" to AndroidGuide(
        summary = Words(
            "Why TalkBack reads a row in pieces and a long screen fills its tree, and how the tree is kept small.",
            "TalkBack'in bir satırı neden parça parça okuduğu, uzun bir ekranın ağacı neden doldurduğu ve ağacın " +
                "nasıl küçük tutulduğu."
        ),
        title = Words("A small semantics tree", "Küçük bir semantik ağaç")
    ),
    "detekt" to AndroidGuide(),
    "analytics" to AndroidGuide(),
    "material3" to AndroidGuide(),
    "ai" to AndroidGuide()
)
