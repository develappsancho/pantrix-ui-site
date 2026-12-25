---
title: Bir ekranın üstünde açılanlar
description: Bu rehber bir süreliğine sayfanın üstünde duranları anlatır: dialog, sheet, popover, menü, tooltip, snackbar ve bir uygulamanın kendi çizdiği katman. Hangisinin ne zaman kullanıldığını, nerede çizildiklerini, SwiftUI'ın kendi sheet'i ve fullScreenCover'ıyla nasıl bir arada durduklarını, nasıl kapandıklarını, bu sırada klavyeye ve VoiceOver'a ne olduğunu ve bunların nasıl sınandığını söyler.
---

## 1. Sorun {#problem}

SwiftUI'da `alert`, `sheet`, `popover` ve `Menu` vardır. Görünüşleri iOS'undur; kendi tasarımı olan bir uygulama kısa
sürede onların vermediği bir şey ister:

- Bir `alert` bir başlık, bir mesaj, düğmeler ve metin alanları taşır. Bir seçenek listesi ya da bir resim içine girmez.
- Bir `popover` iPhone'da, başka türlüsü söylenmedikçe sheet'tir.
- Uygulamanın bir `ZStack`'te çizdiği katman o görünümün bittiği yerde biter: sekme çubuğu ve açık bir sheet onun
  üstünde kalır.
- Katmanı çizen kalanını da yazmak zorundadır: scrim'i, gelişini ve gidişini, Escape'i, VoiceOver'ı içeride tutmayı,
  klavyeyi sayfadan alıp geri vermeyi.

:::sketch modal
:::

## 2. Hangisi, ne zaman {#which-one-and-when}

:::table
| Bileşen | Ne için | Altındaki sayfa | Onu ne kapatır |
| :--- | :--- | :--- | :--- |
| `pantrixDialog` | Bir karar ya da görmeden geçilmemesi gereken bir haber | Ulaşılamaz, bir scrim'in altında | Düğmeleri, scrim, Escape |
| `pantrixSheet` | Bu ekranın kısa bir işi: sıralama, bir iki alan, ayrıntılar | Ulaşılamaz, bir scrim'in altında | Aynıları, sürüklemek ve yan sheet'in çarpısı |
| `pantrixModal` | Uygulamanın çizdiği bir katman: bir arama, büyük bir resim | Ulaşılamaz, bir scrim'in altında | Scrim, Escape ve uygulamanın içine koyduğu |
| `pantrixCommandPalette` | Uygulamanın bütün komutları, adlarıyla bulunur | Ulaşılamaz, bir scrim'in altında | Aynıları |
| `PantrixPopover` | Tek bir şey hakkında daha fazlası, onun yanında | Görünür. Dışarıya ilk basış yalnızca kapatır | Dışına basmak, Escape |
| `PantrixMenu` | Tek bir şeyin eylemleri | Görünür. Dışarıya ilk basış yalnızca kapatır | Bir seçim, dışına basmak, Escape |
| `PantrixTooltip` | Yalnızca ikon gösteren bir kontrolün adı | Çalışmaya devam eder | Bir sonraki basış, Escape, imlecin ayrılması |
| `PantrixSnackbarHost` | Uygulamanın az önce yaptığı, en çok tek eylemle | Çalışmaya devam eder | Süresi, eylemi, kaydırıp atmak |
:::

- **Yalnızca karar verilecek bir şey varsa sor.** "Kaydedildi" bir snackbar'dır. Bunun için açılan bir dialog kişiyi boş
  yere durdurur.
- **Geri alınabilen bir şey soru istemez.** Yap ve "Geri al" olan bir snackbar göster.
- **Sayfadaki bir yanlış sayfada kalır.** Onun yeri bir katman değil, içerikteki bir `PantrixAlert`'tir.
- **Dar bir pencerede** menü, `presentation` başka bir şey söylemedikçe, alttan bir sheet'tir. Popover popover kalır,
  `presentation: .adaptive` ile sheet olur. `edge: .adaptive` verilen bir sheet telefonu doldurur, daha geniş bir
  pencerede yanda durur.
- **SwiftUI'ın `sheet`'i ile `fullScreenCover`'ı** kendi `NavigationStack`'i olan ayrı bir ekran ve sistemin
  gösterdikleri içindir. İkisinin bir arada kullanımı 5. bölümde.

## 3. Birini açmak {#opening-one}

Bir katmanın açık olup olmadığı uygulamanın durumudur ve bir bağ olarak verilir. Bütün ekranın olan bir katman, açıldığı
görünümün değiştiricisidir:

```swift
struct DeleteOrder: View {
    @State private var isAsking = false
    let order: Order

    var body: some View {
        PantrixButton(String(localized: "Sil"), variant: .outline, tagKey: "delete") { isAsking = true }
            .pantrixDialog(
                visible: $isAsking,
                title: String(localized: "Bu sipariş silinsin mi?"),
                message: String(localized: "Geri getirilemez."),
                tagKey: "delete"
            ) {
                PantrixButton(String(localized: "Vazgeç"), variant: .text, tagKey: "cancel") { isAsking = false }
                PantrixButton(String(localized: "Sil"), variant: .destructive, tagKey: "confirm") {
                    isAsking = false
                    delete(order)
                }
            }
    }
}
```

Bir kontrolün yanında duran ise kontrolü içine alan bir görünümdür: `PantrixPopover`, `PantrixTooltip` ve 4. bölümde
görülen `PantrixMenu`. Bir snackbar çizilmez, istenir; nasıl gittiğini de söyler:

```swift
struct ArchiveButton: View {
    @Environment(\.pantrixSnackbars) private var snackbars
    let order: Order

    var body: some View {
        PantrixButton(String(localized: "Arşivle"), variant: .outline, tagKey: "archive") {
            order.isArchived = true
            Task {
                let result = await snackbars?.show(String(localized: "Arşivlendi"), actionLabel: String(localized: "Geri al"))
                if result == .actionPerformed { order.isArchived = false }
            }
        }
    }
}
```

`snackbars`'ı verilmiş bir `PantrixScaffold` onları gösteren host'u sayfanın üstüne, sırayı da ortama koyar.

## 4. Nerede çizilirler {#where-they-are-drawn}

Her katman, uygulamanın penceresinde, açıldığı anda orada olan her şeyin üstünde duran ayrı bir görünümdür. Onu UIKit
sunmaz, ayrı bir `UIWindow` da değildir. Snackbar bunun dışındadır: sayfanın parçası olan host'unda durur.

- **Sayfadaki hiçbir şey onun üstünde değildir.** Açanın çevresindeki sekme çubuklarının, gezinme çubuklarının,
  `clipped()` ile `zIndex`'in etkisi yoktur.
- **Ortam onunla gider.** Katmanda, açıldığı görünümün teması, dili, etiketlerinin bölümü ve uygulamanın kendi nesneleri
  vardır. Açık bir sayfanın koyu bir bölümünden açılan dialog koyudur.
- **Açan kullanılamazken de kullanılır.** Altındaki devre dışı bir düğme katmanı devre dışı bırakmaz.
- **Açanla birlikte yaşar.** Bağıyla kapatılan katman temanın hareketiyle çıkar. Onu taşıyan görünüm ekrandan alınırsa
  katman bir anda gider.
- **`dismiss` onun değildir.** Bir katmanın içindeki SwiftUI `@Environment(\.dismiss)`'i sayfanınkidir ve sayfayı
  kapatır. Onun yerine bağı değiştir.

Bu yüzden bir katman, yerinde kalan bir görünüme yazılır: ekrana; kayıp gidebilen tembel bir listenin satırına ya da
seçilince giden bir menü satırına değil. Menünün satırı durumu değiştirir, dialog menünün dışında durur (ikinci düğmesi
burada yazılmadı):

```swift
struct OrderMenu: View {
    @State private var isOpen = false
    @State private var isAsking = false

    var body: some View {
        PantrixMenu(visible: $isOpen, tagKey: "order") {
            PantrixIconButton(.moreHorizontal, accessibilityLabel: String(localized: "Daha fazla"), tagKey: "more") {
                isOpen = true
            }
        } content: {
            PantrixMenuItem(String(localized: "Sil"), destructive: true, tagKey: "delete") { isAsking = true }
        }
        .pantrixDialog(visible: $isAsking, title: String(localized: "Bu sipariş silinsin mi?"), tagKey: "delete") {
            PantrixButton(String(localized: "Vazgeç"), variant: .text, tagKey: "cancel") { isAsking = false }
        }
    }
}
```

## 5. SwiftUI'ın kendi sheet'leriyle birlikte {#together-with-swiftui-s-own-sheets}

Sonra açılan, orada olanın üstünde durur:

:::table
| Ne açık | Sonra ne açılıyor | Ne görünür |
| :--- | :--- | :--- |
| SwiftUI'ın bir `sheet`'i | Sheet'ten ya da sayfadan bir Pantrix katmanı | Katman sheet'in üstünde, scrim'i bütün pencerede |
| Bir Pantrix katmanı | SwiftUI'ın bir `sheet`'i ya da paylaşma penceresi | Sistemin sheet'i katmanın üstünde |
:::

SwiftUI ortamı kendi sheet'lerine verir; tema ve dil orada, ikinci bir `PantrixTheme` olmadan vardır. Eksik olan tek
şey, kütüphanenin böyle bir sheet'in açık olduğunu bilmemesidir. Bunu ona `PantrixModalLayer` söyler.

```swift
struct AddressButton: View {
    @State private var isPicking = false

    var body: some View {
        PantrixButton(String(localized: "Adres seç"), tagKey: "address") { isPicking = true }
            .sheet(isPresented: $isPicking) {
                PantrixModalLayer {
                    NavigationStack { AddressPage() }
                }
            }
    }
}
```

- Onunla, sheet'in altında duran odak halkası çizmez, tooltip göstermez ve `isUnderPantrixModal`'ı true okur. Bir sayfa
  kendi kısayollarını buna bakarak kapatır: [Klavye kısayolları](/docs/guides/keyboard-shortcuts), 9. bölüm.
- `sheet`'i bir Pantrix katmanının içindekine değil, sayfanın bir görünümüne yaz. Bir katmanın içeriği, başka hiçbir
  controller'ın içinde olmayan bir controller'da durur; oradan bir şey sunmaya hiçbir test bakmaz.
- iPad'de bir sheet pencereden dardır. İçindeki `pantrixWindow` yine penceredir. Sheet'in kendi genişliğine uyması
  gereken bir `PantrixWindowReader` ile ölçülür: [Pencereye uyum](/docs/guides/adaptive).

## 6. Kapatmak ve kapatmadan önce sormak {#closing-and-asking-before-it}

Kapatılabilen bir katman bağını `false` yapar. İçindeki yalnızca kendi eylemini yapar: katmanı bitiren bir düğme bağı
kendisi değiştirir.

- `dismissible: false` scrim'i, Escape'i, sürüklemeyi ve VoiceOver'ın kapatma hareketini birlikte kapatır. O zaman her
  çıkış katmandaki bir kontroldür, biri de "hayır" içindir. `pantrixModal`'da ikisi ayrıdır: `dismissOnScrimClick` ve
  `dismissOnBack`.
- Kişinin bir katmanı kapattığını duymak için ona, `set`'inde bunu söyleyen bir bağ ver. `onDismiss` yoktur.
- Aynı bağ hayır da diyebilir. İçinde kaydedilmemiş bir şey olan sheet yerinde kalır ve sorar:

```swift
struct EditNote: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var isEditing = false
    @State private var isAsking = false
    @State private var draft = ""
    @State private var saved = ""

    /// Bir şey kaybolmayacaksa sheet'i kapatır, yoksa sorar.
    private var isShown: Binding<Bool> {
        Binding {
            isEditing
        } set: { isShown in
            if isShown || draft == saved { isEditing = isShown } else { isAsking = true }
        }
    }

    var body: some View {
        PantrixButton(String(localized: "Notu düzenle"), tagKey: "edit") { isEditing = true }
            .pantrixSheet(visible: isShown, title: String(localized: "Not"), tagKey: "note") {
                VStack(alignment: .leading, spacing: theme.spacing.md) {
                    PantrixTextArea(text: $draft, label: String(localized: "Not"), tagKey: "note")
                    PantrixButton(String(localized: "Kaydet"), tagKey: "save") {
                        saved = draft
                        isEditing = false
                    }
                }
                .padding(.horizontal, theme.spacing.lg)
            }
            .pantrixDialog(visible: $isAsking, title: String(localized: "Değişiklikler atılsın mı?"), tagKey: "discard") {
                PantrixButton(String(localized: "Düzenlemeye dön"), variant: .text, tagKey: "keep") { isAsking = false }
                PantrixButton(String(localized: "At"), variant: .destructive, tagKey: "discard") {
                    draft = saved
                    isAsking = false
                    isEditing = false
                }
            }
    }
}
```

Aşağı sürüklenen ama kapanmayan bir sheet yerine döner. Dialog daha sonra açılır ve sheet'in üstünde durur. Aynı soru
bir sayfada `swipeBackDisabled(_:)`, SwiftUI'ın bir sheet'inde `interactiveDismissDisabled(_:)` ile sorulur.

## 7. Klavye {#the-keyboard}

- Bir katman açılırken sayfadaki alan klavyesini kapatır. Katman kapanınca alan odağı geri alır. Bir tooltip ve bir
  snackbar bir şey değiştirmez.
- Bir dialog'daki, sheet'teki ya da modaldaki hiçbir alan odağı kendiliğinden almaz. Katmanın tamamı o alandan ibaretse
  bunu uygulamanın değiştirdiği bir `@FocusState` yapar.
- İçerik klavyenin altında kalmaz. Yarım açık bir sheet, içindeki bir şeye yazılınca tam açılır.
- Escape, iPad'de `⌘.` de, en üstteki katmanı kapatır. Bir menüde ve bir seçim listesinde oklar satırları gezer.
- Bir katmanın içinde klavyeyi neyin kapattığı [Klavyeyi kapatma](/docs/guides/keyboard-dismissal) rehberinin 8.
  bölümündedir.

## 8. VoiceOver {#voiceover}

- **İçeride tutulur.** VoiceOver katman açılınca içine geçer ve sayfaya ulaşmaz. Popover ve menü için de böyledir.
- **Bir ad duyar.** `title` katmanın adı ve bir başlıktır. `pantrixModal`'ın başlığı yoktur, adını `paneTitle`'dan alır.
- **Bir çıkış yolu vardır.** Scrim, içerikten sonra okunan tek bir "Kapat" düğmesidir. Popover ile menünün scrim'i
  yoktur: onları kapatma hareketi, iki parmakla çizilen bir Z, kapatır; ötekileri de kapatır.
- **Sıra, yazıldığı sıradır.** "Vazgeç"i "Sil"den önce yaz.
- **Bir tooltip okunmaz.** Aynı sözcükleri kontrolün `accessibilityLabel`'ı söylemelidir.
- **Kapandıktan sonra.** VoiceOver, katman açılırken üstünde durduğu şeye döner; bu, katmanı açan düğmedir. Düğme o sırada
  gitmişse ekranın başından başlar.

## 9. Biri ötekinin üstünde {#one-over-another}

- **Önce en üstteki.** Escape ve dışarıya bir basış en üstteki katmanı kapatır. Bir dialog'da açılan menü dialog'dan
  önce kapanır.
- **Her biri üstünde bir şey olup olmadığını bilir.** `isUnderPantrixModal` en üstteki katmanda false, altında
  kalanlarda true'dur.
- **Snackbar katmanların altında kalır.** Host'u sayfanındır, bir dialog'un scrim'i onu örter. Önce katmanı kapat,
  snackbar'ı sonra göster. Katmanın içinde yanlış olan içinde söylenir: bir alanın hatasıyla ya da bir
  `PantrixAlert`'le.
- **Bir anda tek tooltip.** Yenisi öncekini kaldırır. Uygulamanın, çıktığını `pantrixTransient` ile söyleyen kendi ipucu
  da öyle yapar.
- **İki kat yeter.** Bir dialog'da bir menü, ya da bir sheet'in üstünde bir soru. Üçüncü katman, ikincisinin bir sayfa
  olması gerektiğini gösterir.

## 10. Uygulamanın kendi katmanı {#a-layer-of-the-app-s-own}

`pantrixModal` dialog'un ve paletin üstünde durduğu katmandır. Scrim'i, hareketi, kapanışı, klavyeyi ve VoiceOver'ı
getirir, içeriğin çevresine bir şey çizmez: dolgu, köşeler ve genişlik uygulamanındır.

```swift
struct PageSearch: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var isSearching = false

    var body: some View {
        PantrixButton(String(localized: "Ara"), variant: .outline, tagKey: "search") { isSearching = true }
            .pantrixModal(
                visible: $isSearching,
                position: .top,
                paneTitle: String(localized: "Ara"),
                tagKey: "search"
            ) {
                PantrixSurface(shape: theme.shapes.lg, elevation: 8) {
                    SearchPanel { isSearching = false }
                }
                .frame(maxWidth: 560)
            }
    }
}
```

- `position: .top`, altındaki sonuçlar uzayıp kısalırken arama alanını yerinde tutar. `.center` dialog'un yeridir.
- `margin` içerikle pencerenin güvenli alanı arasındaki boşluktur, verilmezse temanın `xl`'ı. Scrim'in parçasıdır: oraya
  basmak modalı kapatır.
- `margin: EdgeInsets()`, kendini dolduran içerik ve `scrimColor: theme.colors.background` onu telefonda bir sayfa
  yapar.
- İçerik istediği kadar uzundur. Büyük yazıyla ya da yan tutulan bir telefonda pencereden uzun olabilecek bir içerik bir
  `ScrollView`'a konur.
- Bir kat yeri pencereyi bölüyorsa katman yarılardan birinde kalır. Kuralları [Pencereye uyum](/docs/guides/adaptive)
  rehberindedir.

Katmanı uygulama kendisi gösteriyorsa, bir `fullScreenCover`'da ya da her şeyin üstündeki bir `ZStack`'te, içeriği bir
`PantrixModalLayer`'a konur. O yalnızca katmanın orada olduğunu söyler: scrim, Escape ve kalanı uygulamanındır.

## 11. Sınamak {#testing}

Bir katman, nereden açılmış olursa olsun otomasyon etiketiyle bulunur:

:::table
| Etiket | Ne olduğu |
| :--- | :--- |
| `Dialog_delete`, `Sheet_note`, `Modal_search`, `Popover_…` | O `tagKey`'i taşıyan katman |
| `SheetClose_note` | Yan sheet'in çarpısı |
| `Menu_order.MenuItem_delete` | Menüsünün içinde adlandırılan bir satır |
| `Snackbar_…`, `SnackbarAction_…`, `SnackbarClose_…` | Bir snackbar, eylemi ve çarpısı |
:::

```swift
import XCTest

@MainActor
final class DeleteOrderTests: XCTestCase {
    func testAnOrderStaysUntilItsDeletionIsConfirmed() {
        let app = XCUIApplication()
        app.launch()
        let dialog = app.descendants(matching: .any)["Dialog_delete"]
        app.buttons["Button_delete"].tap()
        XCTAssertTrue(dialog.waitForExistence(timeout: 5))
        app.typeKey(".", modifierFlags: .command)
        XCTAssertTrue(dialog.waitForNonExistence(timeout: 5))
        app.buttons["Button_delete"].tap()
        app.buttons["Button_confirm"].tap()
        XCTAssertTrue(dialog.waitForNonExistence(timeout: 5))
    }
}
```

- Bir katmanın gelmesini de gitmesini de bekle: ikisini de bir hareketle yapar.
- XCUITest Escape'i iletmez. `⌘.` Escape'in yaptığını yapar.
- Scrim, adı temanın kapatma sözü olan bir düğmedir, Türkçede "Kapat".
- Bir katmanın nasıl kapandığı analitiktedir. `PantrixRecordingAnalytics` olayları saklar;
  `events(of: "Dialog").last?.props["via"]` `scrim` ya da `back`'tir. `back` Escape, `⌘.` ve VoiceOver'ın hareketidir.
  Bir sheet'te `drag` ile `close` da vardır. Olay, bir kişinin kapatmak istediğini söyler: katmanı açık tutan bir bağ
  onu geri almaz.

## 12. Bunu ne tutuyor {#verification}

:::table
| Ne | Nerede |
| :--- | :--- |
| Bir dialog, modal, sheet, menü, popover ve palet açılır, cevap verir ve gider; olaylarıyla | `OverlayTests` |
| Bir dialog kapanınca klavye alana geri gelir, bir seçim listesi kapanınca gelmez | `OverlayTests` |
| Bir katmanın kat yerinin hangi yarısında durduğu, popover'ın hangi yanda açıldığı, sürüklenen bir sheet'in ne zaman kapandığı, snackbar'ların sırası | `OverlayLogicTests` |
| Bir modalın altında duran bunu bilir, bir ipucu ötekini kaldırır | `InteractionTests` |
| `⌘.` bir dialog'u, bir sheet'i ve bir menüyü kapatır | `KeyTests` (`UITests`) |
| Bir sheet aşağı çekilir, yarım açık olan içeriğinden açılır | `TouchTests` (`UITests`) |
| Bir dialog, SwiftUI'ın kendi `sheet`'inin üstünde açılır | `TouchTests` (`UITests`) |
| VoiceOver bir dialog'u tek başına, sonunda çıkış yoluyla okur, sonra durduğu yere döner | `VoiceOverTests` (`UITests`) |
| Her birinin açık ve koyu temadaki görünüşü | `ScreenshotTests` |
:::

Demo'nun "Katmanlar" bölümünde her bileşenin bir
sayfası vardır. "Yapı taşları" sayfasındaki "Kendi katmanın", içeriği bir `PantrixModalLayer`'da duran bir
`fullScreenCover`'dır; Menu sayfasındaki "Dialog içinde" ise bir dialog'un üstündeki bir menüdür.
