---
title: Bir liste nerede biter
description: iPhone'da bir liste bazı şeylerin arkasından kayar: uygulamanın bar'ları, ana ekran göstergesi, yüzen bir düğme, klavye. Kayarken istenen budur. Sonuna gelince değildir: son satır hepsinin üstünde durmalıdır, yoksa kimse ona basamaz. Bu rehber bir listeyi neyin örttüğünü, kütüphanenin scaffold'larının bunu içeriğe nasıl söylediğini ve kendi yazdığın kayan bir görünümde sana ne kaldığını anlatır.
---

## 1. Listenin sonunu ne örter {#what-covers-the-end}

:::table
| Ne | Listeye kim söyler | Sen ne yazarsın |
| :--- | :--- | :--- |
| Ana ekran göstergesi | iOS, güvenli alanla | Hiçbir şey |
| Bir `PantrixScaffold`'un alt ya da üst bar'ı | Scaffold, güvenli alanla | Hiçbir şey |
| Bir `PantrixPageScaffold`'un bar'ı | Listenin üstündedir, bir şey örtmez | Hiçbir şey |
| Çöken bir bar'ın büyük başlığı | Bar'ın durumu | Listede `topBarScroll(_:)`, sayfada `largeTitle` |
| Klavye | iOS, güvenli alanla | Hiçbir şey |
| Yüzen bir düğme, listenin üstüne koyduğun bir bar | Sen söylemedikçe hiç kimse | `safeAreaInset(edge:)` |
| Snackbar | Hiç kimse: görünürken içeriğin üstünde durur | Hiçbir şey |
:::

Hepsinin tek bir cevabı vardır: **güvenli alan**. `ScrollView` ve `List`, güvenli alanda ne varsa onun arkasına da çizer
ve iki uçlarında ona yer bırakır. Demek ki listeyi örten şeyin yeri güvenli alandır; oraya girdikten sonra bir
görünümden ötekine hiçbir sayı verilmez.

:::sketch scroll-padding
:::

## 2. Yalnızca SwiftUI ile sorun {#the-problem-with-swiftui-alone}

Bir ekranın üstüne `ZStack` ya da `overlay` ile konan bar güvenli alana girmez. Alışılmış çare, son satırın altına
bar'ın yüksekliği kadar boşluk koymaktır:

```swift
ZStack(alignment: .bottom) {
    ScrollView {
        LazyVStack { ForEach(orders) { OrderRow(order: $0) } }
            // YANLIŞ: bar bugün, bu telefonda, bu yazı boyutunda 64 punto.
            .padding(.bottom, 64)
    }
    TabsOfMyOwn()
}
```

Bu dört yerde bozulur. Yazı boyutu büyüyünce bar uzar, sayı uzamaz. Klavye bar'ı yukarı iter, bar da listeden geriye
kalanı örter. Kaydırma göstergesi bar'ın arkasına iner. Klavyenin odağı ya da VoiceOver bir satırı listenin kenarına
getirebilir; orası bar'ın arkasıdır.

`safeAreaInset(edge:)` bunları düzeltir, ama bir `NavigationStack`'in içinde düzeltmez. Yığın yalnızca pencerenin kendi
güvenli alanını duyar; çevresindeki bir görünümün eklediği yer sayfalarına ulaşmaz ve sayfa bar'ın arkasında biter.

## 3. Scaffold içeriğine ne söyler {#what-the-scaffold-tells-its-content}

`PantrixScaffold` üst ve alt bar'ını içeriğinin güvenli alanına koyar. Liste, bar yokmuş gibi yazılır:

```swift
struct OrdersScreen: View {
    let orders: [Order]
    @Binding var destination: String

    var body: some View {
        PantrixScaffold {
            List(orders) { OrderRow(order: $0) }
        } topBar: {
            PantrixTopBar(String(localized: "Siparişler"))
        } bottomBar: {
            PantrixNavigationBar(items: destinations, selected: $destination, tagKey: "main")
        }
    }
}
```

- İlk satır üst bar'ın altında başlar, satırlar iki bar'ın da altından geçer, son satır alt bar'ın üstünde biter.
  Kaymayan içerik bar'ların arasında durur.
- `navigation` alan scaffold, gezinmeyi nereye koyarsa koysun aynısını yapar. Ray ya da yan menü yandayken dipte ana
  ekran göstergesinden başka bir şey yoktur.
- **Gezinme yığınları.** Scaffold, bar'larının yerini içindeki `NavigationStack`'e ya da `NavigationSplitView`'a da
  verir. Üste açılan bir sayfa, ilk sayfa gibi bar'ın üstünde biter.
- **Sistemin açtıkları.** Uygulamanın üstüne açılan bir `.sheet` ya da `fullScreenCover` bar'ları örter. Ona bar'lardan
  söz edilmez, gerekmez de.
- **Snackbar'lar** da bar'ların arasında, içeriğin üstünde durur ve ondan yer almaz.

Ne kadar yer alındığını görmek için oku: içerikteki bir `GeometryReader { place in … }` onu `place.safeAreaInsets`'te
bulur.

## 4. Bir sayfa {#a-page}

`PantrixPageScaffold` ve `PantrixLazyPageScaffold` içindekileri kaydırır ve çevresinde sayfanın kenar boşluklarını
tutar. Bir scaffold'un içinde onun bar'ının üstünde biterler; bunun için bir parametre yoktur:

```swift
PantrixLazyPageScaffold(String(localized: "Siparişler"), tagKey: "orders") {
    ForEach(orders) { OrderRow(order: $0) }
}
```

Sayfanın içeriği kendisi kayıyorsa, örneğin bir `List`, bir tablo ya da kendi yazdığın bir listeyse, sayfaya
`scroll: .none` ver:

```swift
PantrixPageScaffold(String(localized: "Siparişler"), scroll: .none, tagKey: "orders") {
    ScrollView {
        LazyVStack(spacing: 0) { ForEach(orders) { OrderRow(order: $0) } }
    }
}
```

O zaman sayfanın kenar boşlukları da güvenli alana girer. Liste sayfanın kenarlarına kadar uzanır, satırları ise
boşlukları korur; dipteki son satır da.

## 5. Kendi yazdığın kayan görünüm {#a-scroll-view-of-your-own}

Kayan görünümü yeri kadar büyük bırak, boşlukları ait oldukları yere koy:

:::table
| Değiştirici | Nerede | Listenin sonunda ne yapar |
| :--- | :--- | :--- |
| `.padding()` | Kayan görünümün içindeki içerikte | Son satırdan sonra yer bırakır. Gösterge kenara kadar iner |
| `.safeAreaPadding()` | Kayan görünümde | Son satırdan sonra ve gösterge için yer bırakır. Satırlar o yerden geçer |
| `.contentMargins(…, for: .scrollContent)` | Kayan görünümde | Son satırdan sonra yer bırakır, gösterge için bırakmaz |
| `.padding()` | Kayan görünümde | Kayan görünüm küçülür, satırlar onun kenarında kesilir |
| `.ignoresSafeArea()` | Kayan görünümde | Yeri geri alır: son satır bar'ın arkasında biter |
:::

```swift
struct Feed: View {
    @Environment(\.pantrixTheme) private var theme
    @Environment(\.pantrixWindow) private var window
    let orders: [Order]

    var body: some View {
        ScrollView {
            LazyVStack(spacing: theme.spacing.md) { ForEach(orders) { OrderRow(order: $0) } }
                .padding(.vertical, theme.spacing.lg)
        }
        // Satırlar sayfanın kenar boşluklarını korur, gösterge kenarda kalır.
        .contentMargins(.horizontal, theme.layout(for: window).margin, for: .scrollContent)
    }
}
```

Bar'ların arkasına uzanacak bir resim, kayan görünümün `background`'unda kendi `.ignoresSafeArea()`'sıyla durur. Kayan
görünüm güvenli alanını korur.

## 6. Yüzen düğme {#a-floating-button}

Kütüphanede bunun için bir bileşen yoktur: bir ikon düğmesidir, `safeAreaInset` de onu güvenli alana koyar. Liste
düğmenin altından geçer, son satırı onun üstünde biter:

```swift
PantrixLazyPageScaffold(String(localized: "Siparişler"), tagKey: "orders") {
    ForEach(orders) { OrderRow(order: $0) }
}
.safeAreaInset(edge: .bottom, alignment: .trailing, spacing: 0) {
    PantrixIconButton(
        .plus,
        accessibilityLabel: String(localized: "Yeni sipariş"),
        variant: .solid,
        size: .large,
        tagKey: "new_order"
    ) {
        startOrder()
    }
    .padding(theme.spacing.lg)
}
```

- Onu scaffold'a değil sayfaya koy. Sayfadayken alt bar'ın üstünde durur ve sayfayla birlikte gider.
- Düğmenin yanına yapılan basış listeye ulaşır: eklenen yer, düğme ve iç boşluğu kadar geniştir.
- Klavyeyle birlikte yükselir. Sayfada metin alanları varsa, biri odaktayken düğmeyi gösterme.
- Aynı düğme bir `overlay`'de son satırı örterdi.

Kendi yazdığın bir bar, örneğin bir toplam ve yanında ödeme düğmesi, `alignment: .center` ile aynı yoldan yazılır;
dolgusu ana ekran göstergesinin arkasına uzanır. Böyle bir dolgunun nasıl verildiği
[sistem çubukları rehberinde](/docs/guides/system-bars) anlatılır.

## 7. Klavye {#the-keyboard}

- iOS klavyeyi güvenli alana ekler. Kayan bir görünüm, kim yazmış olursa olsun, onun üstünde biter.
- Bir `PantrixScaffold`'da klavye alt bar'ın üstüne gelir ve içerik ikisinden hangisi yüksekse orada biter. Klavyenin
  üstünde bir de bar'ın yeri boş kalmaz. Ray ya da yan menü yerinde durur.
- `PantrixShowcaseScaffold` kendi `bottomBar`'ıyla aynısını yapar.
- SwiftUI yazılan satırı görünür yere getirir, ama klavye kutunun kenarını ve altındaki mesajı yine de örtebilir.
  Pantrix'in metin alanı, içinde durduğu kayan görünümü biraz daha kaydırır ve alanın tamamı görünür. Bunun için alanın
  kayan bir görünümün içinde durması gerekir.
- Hatayla gönderilen bir form odağı ilk yanlış alana koyar ve onu görünür yere getirir.

Klavyenin nasıl kapatıldığı [klavyeyi kapatma rehberinde](/docs/guides/keyboard-dismissal) anlatılır.

## 8. Üst uç {#the-top-end}

Başlığı çöken bir bar açıkken içeriğin üstünde durur; bu yüzden listenin ilk satırının üstünde yer gerekir. Bunu listeye
bar'ın durumu söyler:

```swift
struct OrderList: View {
    let orders: [Order]
    @State private var bar = PantrixTopBarState()

    var body: some View {
        VStack(spacing: 0) {
            PantrixTopBar(String(localized: "Siparişler"), state: bar)
            List(orders) { OrderRow(order: $0) }.topBarScroll(bar)
        }
    }
}
```

`topBarScroll(_:)` ilk satırın üstünde büyük başlığın yerini bırakır ve liste kaydıkça başlığı kapatır. Bir sayfa
ikisini de `largeTitle: true` ile yapar.

Çökmeyen bir bar'ı, altından geçen satırlardan bir çizgi ayırır: `PantrixTopBar`'da `scrolled: true`. Bir sayfa bu
çizgiyi kendisi çizer.

## 9. Bar'ın altında odak {#focus-beneath-a-bar}

Bağlı bir klavye varken ve Tam Klavye Erişimi açıkken Tab, odağı listede aşağı taşır. SwiftUI odağı alan öğeyi kayan
görünümün güvenli alanına getirir. Scaffold'un bar'ları o alana girer; odak bu yüzden bar'ın arkasında değil üstünde
durur.

Odak halkası denetimin dışına çizilir. İlk ve son satırda bir halkalık yer bırak, yoksa halka bar'da kesilir:

```swift
ScrollView {
    LazyVStack(spacing: theme.spacing.sm) {
        ForEach(orders) { order in
            PantrixButton(order.title, variant: .outline, tagKey: "order_\(order.id)") { open(order) }
        }
    }
    .padding(.vertical, theme.platform.focusRingReach)
}
```

## 10. Bir sheet'te {#in-a-sheet}

`pantrixSheet` içindekileri kaydırır ve ana ekran göstergesinin de klavyenin de üstünde tutar. Bunun için bir şey
yazılmaz. Sheet'teki bir `List` kendisi kayar: `scrollContent: false` ona başlığın altında kalan yüksekliği verir.

```swift
struct CustomerChoice: ViewModifier {
    @Binding var isOpen: Bool
    let customers: [Customer]

    func body(content: Content) -> some View {
        content.pantrixSheet(
            visible: $isOpen,
            title: String(localized: "Müşteri seç"),
            fullScreen: true,
            scrollContent: false,
            tagKey: "customers"
        ) {
            List(customers) { CustomerRow(customer: $0) }
        }
    }
}
```

## 11. Tuzaklar {#pitfalls}

- **Sayfanın içindeki bar.** Kayan bir görünümü ve altında bir bar'ı olan bir `VStack` hiçbir şeyi örtmez; arkasını
  göstermeyen bir bar için doğrudur. O bar klavyenin de üstünde durur, scaffold'un bar'ı ise durmaz.
- **Bir renk için `ignoresSafeArea()`.** Kenarları bir renkle doldurmak için ekranın tamamına konursa içindeki her
  listenin yerini alır. Yalnızca rengi `background`'a ver ya da scaffold'a `containerColor` olarak ver.
- **İki kez bırakılan yer.** Scaffold'dan önceden kalan, bar'ın yüksekliği kadar bir boşluk, scaffold'un söylediğine
  eklenir. Onu kaldır.
- **Kayan bir sayfanın içinde liste.** Listenin orada yüksekliği yoktur ve bar'ların üstünde ikisinden yalnızca biri
  bitmelidir. Sayfaya `scroll: .none` ver ya da `PantrixLazyPageScaffold` ile satırları sayfanın parçası yap.

## 12. Sınamak {#testing-it}

Önemli olan son satırın var olması değil, nerede durduğudur. Bir arayüz testi listenin sonuna kaydırır ve iki çerçeveyi
karşılaştırır:

```swift
@MainActor
final class OrderListTests: XCTestCase {
    func testTheLastRowStandsAboveTheBar() {
        let app = XCUIApplication()
        app.launch()
        let last = app.staticTexts["Sipariş 1001"]
        for _ in 0..<20 where !last.isHittable { app.swipeUp(velocity: .fast) }
        app.swipeUp()
        let bar = app.descendants(matching: .any)
            .matching(hasPantrixTag("NavigationBar", tagKey: "main")).firstMatch
        XCTAssertLessThanOrEqual(last.frame.maxY, bar.frame.minY)
    }
}
```

Elle denerken her listenin sonuna en büyük yazı boyutuyla, klavye açıkken, ana ekran düğmesi olan ve olmayan bir
iPhone'da ve telefon yan çevrilmişken bak.

## 13. Bunu ne tutuyor {#verification}

- `ScaffoldStackTests`: bir `NavigationStack`'teki sayfaya, ilkine de üste açılana da, dipte yığınsız bir sayfayla aynı
  yer söylenir.
- `ContainerTests`: bir scaffold'un bar'ları ve içindekiler; `scroll: .none` ile içeriğine kalan yeri veren bir sayfa.
- `ContainerLogicTests`: içerik kaydıkça çöken bar'ın başlığı bandından satıra geçer.
- `ScreenshotTests`: iki ucunda güvenli alan olan bir scaffold ve bir sayfa.
- `UITests`'teki `TouchTests`: klavye bir scaffold'un altındaki bar'ın üstüne gelir, yazılan alan onun üstünde durur.

Kütüphanenin hiçbir testi odağı bir listede tuşlarla aşağı taşımaz. O, elle denenir: demo'nun "Scaffold" sayfasında "Bar'ın altından kayan listede odak" ve "Pencerenin güvenli alanı"
örnekleri, "Page Scaffold" sayfasında `scroll: .none` olan bir liste vardır.
