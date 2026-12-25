---
title: Bütün ekranlar için tarifler
description: Bu rehber, yazılacak bir ekranın olduğu an içindir: ekran iPhone'da da, penceresi sürüklenip daraltılan bir iPad'de de, katlanan bir iPhone'da da çalışmalıdır. Her bölüm bir ekran türünü alır, onu kütüphanenin hangi parçasının dizdiğini söyler ve kodunu gösterir.
---

## 1. Hangi tarif {#which-recipe}

Önce ne yazdığına karar ver:

- **Bir ekran** pencerenin tamamını ya da bir scaffold'un ona verdiği yeri kullanır. Pencereye sorar: `\.pantrixWindow`.
- **Bir bileşen** nereye konacağını bilmez. Kendi yerini `PantrixWindowReader` ile sorar.

:::table
| Ekran | Kullanılan | Bölüm |
| :--- | :--- | :--- |
| Uygulamanın çerçevesi ve ana hedefleri | `navigation` alan `PantrixScaffold` | 2 |
| Bir liste ve listede açılan öğe | `PantrixListDetailScaffold` | 3 |
| Ana içerik ve ona yardım eden bir şey | `PantrixSupportingPaneScaffold` | 4 |
| İkisi de hep görünen iki şey | `PantrixTwoPane` | 5 |
| Yanında bir resim ya da karşılama duran form | `PantrixShowcaseScaffold` | 6 |
| Kolonlar hâlinde kayıtlar | `PantrixDataTable` | 7 |
| Yalnızca bazı pencerelerde görünen bir parça | bir `if` ya da pencereye göre bir değer | 8 |
| Bakılan bir şey ve onun denetimleri | `PantrixTabletopLayout` | 9 |
:::

Yalnızca SwiftUI ile bu ekranların her biri, iki ayrı görünüm ağacını seçen bir `if` olur. Bunun iki bedeli vardır. Bir
ağaçtaki görünümler ötekindekiler değildir; pencere değişince yazılan metin ve listenin kaydırıldığı yer gider. iPhone
Duo'nun kat yeri de her ekrana bir dal daha ekler. Yukarıdaki bileşenler her düzende aynı görünümleri tutar ve kat
yerini kendileri bilir.

:::sketch adaptive-usage
:::

## 2. Uygulamanın çerçevesi {#the-app-s-frame}

Gezinmenin nerede duracağına `PantrixScaffold` karar verir ve bunu `placement` ile söyler. Sen her yer için aynı
hedefleri çizersin:

```swift
struct AppFrame: View {
    @Environment(\.pantrixWindow.widthClass) private var widthClass
    @State private var destination: String? = "orders"
    @State private var openSections: Set<String> = []

    var body: some View {
        PantrixScaffold {
            DestinationScreen(key: destination)
        } navigation: { placement in
            switch placement {
            case .bottom:
                PantrixNavigationBar(items: destinations, selected: $destination, tagKey: "main")
            case .start where widthClass >= .large:
                PantrixSidebar(groups: groups, selected: $destination, expanded: $openSections, tagKey: "main")
            case .start:
                PantrixNavigationRail(items: destinations, selected: $destination, tagKey: "main")
            case .verticalBar:
                PantrixNavigationBar(
                    items: destinations,
                    selected: $destination,
                    orientation: .vertical,
                    tagKey: "main"
                )
            }
        }
    }
}
```

:::table
| `placement` | Ne zaman |
| :--- | :--- |
| `.bottom` | Scaffold 600 puntodan darken ya da masada duran bir cihazın kat yeri içinden geçerken |
| `.start` | Scaffold 600 punto ya da daha genişken |
| `.verticalBar` | Scaffold, iOS'un iPhone Duo'nun dış ekranında bar'lara ayırdığı sütuna uzanırken |
:::

- Bakılan genişlik scaffold'un kendisininkidir. Gezinme başka bir genişlikte yer değiştirsin diye scaffold'a
  `PantrixScaffoldStyle(sideNavigationMinWidth: 700)` ver ya da stili bütün scaffold'lar için temaya koy.
- Rayın yerinde tek başına bir `PantrixSidebar` da durabilir. Yanında scaffold'un 840 puntosundan azı kaldıkça
  kendiliğinden ikonlardan bir ray olur; 248 puntoluk olağan genişliğiyle, 1088 puntoluk bir scaffold'dan itibaren
  açıktır.
- Gezinme yer değiştirirken scaffold'un içindeki ekran aynı görünüm olarak kalır. Yarım yazılmış bir metin yerinde
  durur.
- Scaffold'un içinde `\.pantrixWindow` hâlâ pencerenin tamamıdır, yan menünün yanında kalan yer değil. Aşağıdaki
  scaffold'lar kendi yerlerini kendileri ölçer. Kendi yazdığın bir düzen bunu `PantrixWindowReader` ile yapar.

Bir listenin alt bar'ın üstünde nasıl bittiği [listenin sonu rehberinde](/docs/guides/scroll-padding) anlatılır.

## 3. Liste ve ayrıntısı {#a-list-and-its-detail}

Gelen kutusu, ayarlar, kişiler, dosyalar. Yer varsa liste ile ayrıntı yan yana durur. Yoksa ayrıntı listenin üstüne
kayarak gelir.

```swift
struct InboxScreen: View {
    let mails: [Mail]
    @State private var inbox = PantrixListDetailState()

    var body: some View {
        PantrixListDetailScaffold(
            state: inbox,
            listTitle: String(localized: "Gelen kutusu"),
            detailTitle: { mail($0)?.subject ?? "" },
            tagKey: "inbox"
        ) { _ in
            PantrixLazyPageScaffold(String(localized: "Gelen kutusu")) {
                ForEach(mails) { mail in
                    PantrixListItem(
                        mail.from,
                        supportingText: mail.subject,
                        selected: mail.id == inbox.selectedKey,
                        tagKey: "mail_\(mail.id)"
                    ) {
                        inbox.select(mail.id)
                    }
                }
            }
        } detail: { id, scaffold in
            if let mail = mail(id) {
                // Geri düğmesi yalnızca ayrıntı listenin yerindeyken vardır.
                PantrixPageScaffold(mail.subject, onBack: scaffold.isSinglePane ? { inbox.back() } : nil) {
                    PantrixText(mail.body)
                }
            }
        } emptyDetail: { _ in
            PantrixEmptyState(String(localized: "Okumak için bir ileti seç"), icon: .inbox)
        }
    }

    private func mail(_ id: String) -> Mail? { mails.first { $0.id == id } }
}
```

:::table
| Scaffold'un yeri | Paneller |
| :--- | :--- |
| 840 puntodan dar | Bir: liste ya da onun üstünde ayrıntı |
| 840 puntodan itibaren | İki |
| 1200 puntodan itibaren, `extra` verilmişse | Üç |
| Kitap gibi tutulurken, her genişlikte | En az iki; kat yerinde buluşurlar |
:::

- Tek panelde, ayrıntının baştaki kenarından kaydırmak, Escape ve VoiceOver'ın kapatma hareketi listeye döndürür. İki
  panelde geri uygulamanın kendisinindir.
- `emptyDetail` yalnızca iki panel varken ve hiçbir öğe açık değilken kurulur. Bir ayarlar ekranı ilk bölümünü orada
  açar: `Color.clear.onAppear { settings.select("general") }`. Telefonda bu hiç çalışmaz, önce liste görünür.
- `extra`, açık öğenin üçüncü panelidir. Onu durumun `showExtra()`'sı açar: üç panele yer varsa ayrıntının yanında,
  yoksa ayrıntının üstünde bir sheet'te. Tek panelde ayrıntıyı kapatanlar önce sheet'i kapatır.
- `resizable: true` panellerin arasına bir tutamaç koyar. Genişlik durumun `listWidth`'inde durur.
- Bırakıldığı yerde açılacak bir uygulama anahtarı kendisi `@SceneStorage`'da saklar ve
  `PantrixListDetailState(initialSelectedKey:)` ile geri verir.

## 4. Ana içerik ve onu destekleyen panel {#main-content-and-what-supports-it}

Bir belge ve yorumları, bir grafik ve filtreleri. Ekran ana içeriktir; öteki panel gelir ve gider.

```swift
struct ReportScreen: View {
    @State private var comments = PantrixSupportingPaneState()
    // Ekranla birlikte tutulur: panel raporun yanından sheet'e geçerken yeniden kurulur.
    @State private var draft = ""

    var body: some View {
        PantrixSupportingPaneScaffold(
            state: comments,
            mainTitle: String(localized: "Üç aylık rapor"),
            supportingTitle: String(localized: "Yorumlar"),
            tagKey: "report"
        ) { scaffold in
            Report(areCommentsShown: scaffold.isSupportingShown) {
                if scaffold.isSupportingShown { comments.hide() } else { comments.show() }
            }
        } supporting: { scaffold in
            // Sheet'te başlık ve kapatma düğmesi scaffold'undur.
            Comments(draft: $draft, hasOwnTitle: scaffold.supportingPlace != .sheet)
        }
    }
}
```

:::table
| Scaffold'un yeri | `presentation: .sheet` | `presentation: .pane` |
| :--- | :--- | :--- |
| 600 puntodan dar | Alttan gelen bir sheet | Ana içeriğin yerinde |
| 600 ile 839 punto arası | Yandan gelen bir sheet | Ana içeriğin yerinde |
| 840 puntodan itibaren | Ana içeriğin yanında | Ana içeriğin yanında |
| Kitap gibi tutulurken | Kat yerinin öbür yanında | Kat yerinin öbür yanında |
| Masada yarı açıkken | Kat yerinin altında | Kat yerinin altında |
:::

- Geniş bir yerde panel baştan açıktır; durum `initiallyShownBeside: false` ile kurulursa kapalı başlar. Dar bir yerde
  `show()` çağrılana kadar kapalıdır.
- Daralan bir pencere sheet'i kendiliğinden açmaz. Açık duran bir sheet, pencere genişleyince içeriğin yanına geçer.
- Panelin hangi yanda (`side`), ne genişlikte ve hangi sınıftan itibaren yanda duracağını
  `PantrixSupportingPaneScaffoldStyle` söyler: `besideFrom: .medium` onu dik tutulan bir iPad'de de yanda tutar.

## 5. İki panel {#two-panes}

`PantrixTwoPane` iki paneli de her zaman çizer. Bir metin ve çevirisi, bir düzenleyici ve önizlemesi, öncesi ve sonrası
için. Nasıl duracaklarını pencereye seçtir, panelleri bir kez kur:

```swift
struct CompareScreen: View {
    @Environment(\.pantrixWindow) private var window
    @State private var share = PantrixPaneSize.fraction(0.5)

    var body: some View {
        PantrixTwoPane(
            // Tek çağrı, değişen bir değer: paneller aynı görünümler olarak kalır.
            orientation: window.paneCount() >= 2 ? .sideBySide : .stacked,
            firstSize: $share,
            tagKey: "compare"
        ) {
            DocumentText(.before)
        } second: {
            DocumentText(.after)
        }
    }
}
```

- `window.paneCount()` 840 puntonun altında 1, oradan itibaren 2'dir; kitap gibi tutulan bir cihazda en az 2'dir.
- İlk panel bir pay alır, `.fraction(0.4)`, ya da punto, `.fixed(320)`. Bir bağ verilirse araya sürüklenen bir tutamaç
  gelir; düz bir değerle gelmez.
- Panellerin arasından bir kat yeri geçiyorsa paneller onun iki yanını alır; o zaman ne boyut ne de aradaki boşluk
  geçerlidir.
- Bir panelin içindekiler, yukarıdaki scaffold'larda olduğu gibi, panelin boyutunu `\.pantrixWindow`'ları olarak okur.

## 6. Bir resmin yanında form {#a-form-beside-a-picture}

Giriş, kayıt, ilk açılış. `PantrixShowcaseScaffold` dar bir yerde yalnızca formu gösterir, 840 puntodan itibaren yanına
resmi koyar:

```swift
struct SignInScreen: View {
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        PantrixShowcaseScaffold(title: String(localized: "Giriş yap"), scrim: .full, tagKey: "signIn") { _ in
            SignInForm()
        } showcase: {
            PantrixText(String(localized: "Ekibinle aynı sayfada ol"), style: theme.typography.headline)
        } showcaseBackground: {
            Image(decorative: "Welcome").resizable().scaledToFill()
        } header: { showcaseShown in
            // Resim gösterildiğinde logo onun üstündedir.
            if !showcaseShown { Logo() }
        }
    }
}
```

1200 puntodan itibaren ikisi ortada bir kartta durur; `frame: .edge` onları pencerenin kenarlarında tutar. Form
sığmadığı yerde kayar ve klavyenin altında kalmaz.

Böyle bir ekranı elle diziyorsan bir şey ölçülerden daha önemlidir. SwiftUI `@State`'i, görünümün kodda kurulduğu yere
bağlar:

```swift
VStack {
    // YANLIŞ: form iki ayrı yerde kuruluyor. Telefon çevrilince yazılan e-posta gider.
    if window.isNarrow {
        SignInForm()
    } else {
        HStack {
            Welcome()
            SignInForm()
        }
    }

    // DOĞRU: form her düzende tek bir görünüm. Gelip giden, onun yanında durur.
    HStack {
        if !window.isNarrow { Welcome() }
        SignInForm()
    }
}
```

## 7. Kartlara dönüşen tablo {#a-table-that-becomes-cards}

`PantrixDataTable` bunu kendiliğinden yapar. 600 puntodan darken bir kayıt listesidir, her değer kolonunun adından sonra
yazılır:

```swift
PantrixDataTable(
    rows: orders,
    columns: [
        .text(key: "number", header: String(localized: "Sipariş"), pin: .start) { "#\($0.id)" },
        .text(key: "customer", header: String(localized: "Müşteri")) { $0.customer },
        .text(key: "date", header: String(localized: "Tarih"), showInList: false) { $0.date },
        .text(key: "total", header: String(localized: "Toplam"), alignment: .trailing) { $0.total }
    ],
    rowKey: { $0.id },
    tagKey: "orders"
)
```

Tablo kendi genişliğine bakar; geniş bir pencerenin dar bir panelindeki tablo da listedir. Sınır, stilin
`compactWidth`'idir. `layout: .table` ya da `.list` onu ikisinden birinde tutar, `listContent` ile de bir kaydı
istediğin gibi çizersin.

Kendi yazdığın bir bileşen aynısını `PantrixWindowReader` ile yapar. İçeriğin arkasına konan okuyucu içeriğin
boyutundadır ve onu uzatmaz:

```swift
struct OrderOverview: View {
    let orders: [Order]
    // Aynı görünüm olmayan iki görünümün üstünde tutulur.
    @Binding var selection: String?
    @State private var widthClass = PantrixWindowWidthClass.compact

    var body: some View {
        Group {
            if widthClass == .compact {
                OrderCards(orders: orders, selection: $selection)
            } else {
                OrderGrid(orders: orders, selection: $selection, showsDate: widthClass >= .expanded)
            }
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .background {
            PantrixWindowReader { room in
                Color.clear.onChange(of: room.widthClass, initial: true) { widthClass = room.widthClass }
            }
        }
    }
}
```

## 8. Göstermek, gizlemek ve değiştirmek {#showing-hiding-and-changing}

Hatırlayacak bir şeyi olmayan bir ek, bir `if` ile gelir ve gider:

```swift
VStack {
    if window.isNarrow { AddToCartBar() }
    if window.widthClass >= .expanded { OrderSummary() }
    // Yan çevrilmiş telefon: genişliği yeter, yüksekliği yetmez.
    if !window.isShort { Benefits() }
    // İki düzende de var: tek bir düğme, değişen bir değer.
    PantrixButton(String(localized: "Devam et"), fullWidth: window.isNarrow, tagKey: "continue") { goOn() }
}
```

Gizlenen parça yer tutmaz, VoiceOver onu okumaz ve `@State`'i gider. Aynı içerik iki düzende de varsa hatırladıklarını
şu üç yoldan biriyle koru; önce ilkini dene:

:::table
| Yol | Ne zaman |
| :--- | :--- |
| Tek yerde kur, ona verilen değeri değiştir | Boyutu, etiketi ya da yanında duran değişiyorsa |
| Durumu `if`'in üstünde tut ve bağ olarak aşağıya ver | 7. bölümdeki gibi iki ayrı görünüm aynı şeyi gösteriyorsa |
| Çevresindeki dizilimi `AnyLayout` ile değiştir | İçerik alt alta dururken yan yana geçiyorsa |
:::

```swift
struct Totals: View {
    @Environment(\.pantrixTheme) private var theme
    @Environment(\.pantrixWindow.isNarrow) private var isNarrow

    var body: some View {
        let layout =
            isNarrow
            ? AnyLayout(VStackLayout(alignment: .leading, spacing: theme.spacing.sm))
            : AnyLayout(HStackLayout(spacing: theme.spacing.md))
        // İki dizilimde de aynı iki görünüm.
        layout {
            TotalCard(period: .week)
            TotalCard(period: .month)
        }
    }
}
```

## 9. Masada {#on-a-table}

iPhone Duo masada yarı açık, kat yeri yatay durur. Bakılan şeyin yeri kat yerinin üstü, dokunulanın yeri altıdır:

```swift
PantrixTabletopLayout(flatControls: .overlay, tagKey: "player") { _ in
    Film()
} controls: { arrangement in
    // Masada alt yarının tamamı denetimlerindir.
    PlayerControls(isLarge: arrangement == .tabletop)
}
```

- `arrangement` masada `.tabletop`, kitap gibi tutulan cihazda `.book`'tur; kitapta içerik kat yerinden önce, denetimler
  sonra durur. Başka her yerde `.flat`'tir.
- Düzken denetimler içeriğin altında, `flatControls: .overlay` ile de onun alt kenarının üstünde durur.
- Duruş değişirken iki parça da aynı görünümler olarak kalır: film kaldığı yerden sürer.
- Düzen kat yerini kendi yerinde arar. Kat yerinin geçtiği yere ihtiyacı vardır: ona ekranın tamamını ver.

Masada bir scaffold'un gezinmesi kendiliğinden alta iner, bir destek paneli de kat yerinin altına geçer.

## 10. Kat yerinin yanında açılanlar {#what-opens-near-a-fold}

Pantrix'in katmanları, söylenmesine gerek kalmadan kat yerinden uzak durur. Yarı açık bir cihaz pencereyi ikiye
ayırdığında bir dialog, alttan gelen bir sheet ya da bir popover yarılardan birinde açılır: son basılan yarıda ya da
bağlı olduğu denetimin yarısında. Masada sheet alt yarıyı, komut paleti üst yarıyı alır. Listenin tamamı
[uyarlanabilir düzenler rehberindedir](/docs/guides/adaptive).

Kendi yazdığın bir katman aynı bilgilere göre yerleşir; onları `\.pantrixOverlayWindow` verir:

```swift
/// Uygulamanın kendi panelinin pencerenin hangi parçasında açılacağı. Panel açılırken bir kez sorulur.
@MainActor
func part(of window: CGRect, for overlay: PantrixOverlayWindow) -> CGRect {
    guard let fold = overlay.folds.first(where: { $0.isSeparating && $0.orientation == .vertical }) else {
        return window
    }
    // clearance, iOS'un kat yerinin çevresinde boş bırakılmasını istediği şerittir.
    let (left, right) = window.divided(atDistance: fold.clearance.minX - window.minX, from: .minXEdge)
    let isOnTheLeft = (overlay.openedFrom()?.x ?? 0) < fold.bounds.midX
    return isOnTheLeft ? left : right.divided(atDistance: fold.clearance.width, from: .minXEdge).remainder
}
```

Kat yerleri ve `openedFrom()` SwiftUI'ın `global` uzayındadır, bu yüzden doğrudan karşılaştırılır. Altını örten bir kat
yerinin üstüne düşen bir sayfa görünümünü `.keepClearOfFolds()` oradan uzak tutar.

## 11. Denemek {#trying-it}

:::table
| Nerede | Ne yapılır | Neye bakılır |
| :--- | :--- | :--- |
| Device Hub'da bir iPhone | **Controls → Rotate Left** | Alt bar'ın yerine ray gelir; önceden yazılan bir metin yerinde durur |
| Device Hub'da bir iPad | Cihazın Ayarlar'ında, **Multitasking & Gestures** altında pencereli uygulamaları aç, pencerenin köşesini sürükle | Her sınır: 600, 840 ve 1200 punto |
| iOS 27.1 ya da sonrasıyla bir iPhone Duo | Cihazın altındaki **Closed**, **Partially Open** ve **Open**; yarı açıkken cihazı bir de çevir | Dışta bar'ların sütunu, içte kat yerindeki paneller |
| Xcode'da bir önizleme | `PantrixPreviewTheme(window:)`, aynı boyutta bir çerçevede | Cihazı elinde olmayan bir pencere |
| Kütüphanenin demo'su | Bir örneğin kartındaki pencere seçicisi | Telefonda geniş bir pencere, her cihazda bir kat yeri |
:::

Demo bir sayfasını bağlantısıyla açar:

```bash
xcrun simctl openurl booted "pantrixui-ios://page/adaptive-list-detail"
```

Bir önizlemeye hem pencere hem çerçeve gerekir. Pencere ekranın nasıl katlandığını söyler, scaffold'lar ise gerçekten
sahip oldukları yeri ölçer. Elle kurulan bir pencere, katlanmış olanı da,
[uyarlanabilir düzenler rehberinde](/docs/guides/adaptive); önizlemelerin geri kalanı [önizleme rehberinde](/docs/guides/previews)
durur.

## 12. Sınamak {#testing-it}

Pencereye göre verilen bir karar bir değerdir ve ekran olmadan sınanır: `window.paneCount()` ya da bir `byWidth`'e
verdiğin ad. Bütün bir ekrana penceresini, o boyutta bir çerçevede, `PantrixTestTheme(window:)` söyler; ekranın nasıl
gösterilip okunduğu [test rehberinde](/docs/guides/testing) anlatılır.

Telefonu çevirmenin bir metne ne yaptığı dışarıdan, XCUITest ile sınanır. Formu olan her ekran için böyle bir test
yazmaya değer:

```swift
@MainActor
final class SignInTests: XCTestCase {
    func testWhatIsTypedStaysAsThePhoneIsTurned() {
        let app = XCUIApplication()
        app.launch()
        let email = app.descendants(matching: .any)
            .matching(hasPantrixTag("TextField", tagKey: "email", scope: "signIn")).firstMatch
        email.tap()
        email.typeText("ada@example.com")
        XCUIDevice.shared.orientation = .landscapeLeft
        XCTAssertEqual(email.value as? String, "ada@example.com")
        XCUIDevice.shared.orientation = .portrait
    }
}
```

## 13. Tuzaklar {#pitfalls}

- **`ScrollView` içinde bir scaffold.** Scaffold'lar kendilerine verilen yeri doldurur, bir `ScrollView`'un ise verecek
  yüksekliği yoktur. Scaffold'a ekranı ver, içindeki paneller kaysın.
- **Yan çevrilmiş telefon.** Panelli iki scaffold güvenli alanların arasındaki yeri sayar. 874 puntoluk bir pencere
  `expanded`'dır ama onlara 840 puntodan az yer bırakır: tek panel. Pencereye değil `isSinglePane`'e ve
  `supportingPlace`'e bak.
- **Yeniden kurulan paneldeki durum.** Ayrıntı, açılan her öğe için yenidir. Destek paneli ve `extra`, ötekilerin
  yanından sheet'e geçerken de geri dönerken de yeniden kurulur. Hatırlayacaklarını ekranla birlikte tut.
- **Yalnızca dar pencerede bir gezinme yığını.** Dar pencerede `NavigationStack`'i olan, geniş pencerede olmayan bir
  uygulama, pencere sınırı geçtikçe ekranlarını yeniden kurar. Açık sayfayı ve seçimi o `if`'in üstünde tut.

## 14. Bunu ne tutuyor {#verification}

Kütüphanenin testlerinde:

- `WindowTests` sınıfları ve panel sayısını, `InteractionTests` kat yerlerini, dikey bar'ı ve `keepClearOfFolds()`'u
  tutar.
- `ContainerLogicTests` ve `OverlayLogicTests` panellerin ve katmanların nerede durduğunu tutar, kat yerinde de.
- `ContainerTests` uygulamanın çerçevesini, liste ve ayrıntıyı ve vitrini dar ve geniş pencerede, destek panelini
  sheet'inde, masa düzenini de masada tutar.
- `ResizeTests`: yukarıdaki scaffold'larda ve masa düzeninde, pencere büyüyüp küçülürken ekranın hatırladıkları yerinde
  kalır.
- `TouchTests`, dışarıdan: bir panel sürüklenerek genişletilir; sayfadan çıkılmadan önce ayrıntıdan kaydırılarak listeye
  dönülür.

Demo'da her tarifin, kodu yanında duran bir sayfası vardır. Uyarlanabilir başlığının altında: "Liste ve ayrıntı",
"Destek paneli", "İki panel", "Giriş ekranı", "Tablo", "Göster ve gizle", "Masa duruşu" ve "Kat yerinde katmanlar".
Uygulama çerçevesi "Scaffold" sayfasında, hazır giriş ekranı "Showcase Scaffold" sayfasındadır.
