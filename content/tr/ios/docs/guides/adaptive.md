---
title: Pencereye uyum
description: iPhone ve iPad için yazılan bir uygulama çok farklı boyutlarda pencerelerde çizilir ve pencerenin boyutu uygulama çalışırken değişir. Bu rehber Pantrix'in bir görünüme penceresi hakkında ne söylediğini, hangi bileşenlerin kendini ona göre dizdiğini ve bir ürünün kendi sınırlarını nasıl koyduğunu anlatır.
---

## 1. Sorun {#problem}

Bir düzen üç şeyi bilmek ister: ne kadar yer var, bir kat yeri onu bölüyor mu, bunlar ne zaman değişiyor. SwiftUI tek
başına parça parça cevap verir:

- `horizontalSizeClass`'ın iki değeri vardır. Dik tutulan, 744 punto genişliğindeki iPad mini'de de, yatay duran, 1366
  punto genişliğindeki 13 inç iPad'de de `.regular`'dır. Birinde bir listeye yer vardır, ötekinde listeye, ayrıntıya ve
  üçüncü bir panele.
- `GeometryReader` tek bir görünümü ölçer ve kendisine sunulan yerin tamamını alır. Pencerenin boyutunu söylemez.
- `UIScreen.main` ve `userInterfaceIdiom` cihazı anlatır. iPad'deki bir uygulamanın penceresi bir telefonunki kadar dar
  olabilir.
- iPhone Duo'nun kat yeri, iOS 27.1'den itibaren var olan çağrılarla okunur ve her görünümün onu kendisi sorması
  gerekir.

Pantrix pencereyi temada bir kez okur ve her görünüme tek bir değer olarak verir: bir `PantrixWindow`.

:::sketch adaptive
:::

## 2. Temanın verdiği pencere {#the-window-the-theme-gives}

Kurulacak bir şey yoktur. En dıştaki `PantrixTheme`, yani `WindowGroup`'un içeriğini saran tema, içinde çizildiği
pencereyi okur. İçerideki bir görünüm onu ortamdan alır:

```swift
struct OrderCards: View {
    @Environment(\.pantrixTheme) private var theme
    @Environment(\.pantrixWindow) private var window
    let orders: [Order]

    var body: some View {
        let gutter = theme.layout(for: window).gutter
        let columns = window.byWidth(compact: 1, medium: 2, expanded: 3)
        LazyVGrid(columns: Array(repeating: GridItem(spacing: gutter), count: columns), spacing: gutter) {
            ForEach(orders) { OrderCard(order: $0) }
        }
    }
}
```

:::table
| Özellik | Ne söyler |
| :--- | :--- |
| `widthClass`, `heightClass` | Pencerenin ne kadar geniş ve ne kadar yüksek olduğu, basamak basamak |
| `isNarrow`, `isShort` | Genişlik ya da yükseklik sınıfının `compact` olup olmadığı |
| `size` | Punto cinsinden boyut, durum çubuğunun ve ana ekran göstergesinin altındaki yer dahil |
| `isSizeKnown` | Boyutun okunup okunmadığı |
| `posture` | Ekranın nasıl katlandığı (6. bölüm) |
| `verticalBar` | Sistemin bir kenarda bar'lar için ayırdığı sütun, ya da nil (6. bölüm) |
| `breakpoints` | Sınıfların başladığı genişlikler ve yükseklikler (10. bölüm) |
:::

Boyut ilk görüntü çizilmeden bellidir. Ama SwiftUI içeriği ondan önce bir kez kurar; o anda `isSizeKnown` false'tur ve
iki sınıf da `compact` okunur. Bir düzen bundan etkilenmez. Bir kez verilip saklanan bir karar, uygulamanın açılacağı
sayfa gibi, `isSizeKnown`'ı bekler.

## 3. Sınıflar {#the-classes}

:::table
| Genişlik sınıfı | Başladığı yer | Nerede görülür |
| :--- | :--- | :--- |
| `compact` | 0 | Dik tutulan iPhone, iPhone Duo'nun dış ekranı, daraltılmış bir iPad penceresi |
| `medium` | 600 punto | Dik tutulan iPad mini, yatay duran 13 inç iPad'in yarısı |
| `expanded` | 840 punto | Yatay tutulan çoğu iPhone, yatay duran iPad mini, iPhone Duo'nun iç ekranı |
| `large` | 1200 punto | Yatay duran 13 inç iPad |
| `extraLarge` | 1600 punto | Harici bir ekrandaki pencere |
:::

:::table
| Yükseklik sınıfı | Başladığı yer | Nerede görülür |
| :--- | :--- | :--- |
| `compact` | 0 | Yatay tutulan iPhone |
| `medium` | 480 punto | Dik tutulan çoğu iPhone, yatay duran iPad mini |
| `expanded` | 900 punto | Dik tutulan iPad |
:::

Düzeni genişlik seçer. Yükseklik, bar'ları üst üste dizmeye yer olup olmadığını söyler. İkisinin de neden gerektiğini
yatay tutulan bir iPhone gösterir: 874 × 402 puntoluk bir pencerenin genişliği `expanded`, yüksekliği `compact`'tır.

Sınıflar sıralıdır; bu yüzden "şu genişlikten itibaren" bir karşılaştırmadır: `window.widthClass >= .expanded`.

## 4. Pencereye göre seçmek {#choosing-by-the-window}

Üç işlev bir değer seçer. Verilmeyen sınıf bir küçüğünün, verilmeyen duruş `flat`'in değerini alır. `paneCount` yan yana
kaç panele yer olduğunu söyler.

```swift
let columns = window.byWidth(compact: 2, medium: 4)  // 2, 4, 4, 4, 4
let barHeight = window.byHeight(compact: 44.0, medium: 56.0)
let halves = window.byPosture(flat: 1, book: 2, tabletop: 2)
let panes = window.paneCount(maxPanes: 3)  // 1, 1, 2, 3, 3; kitapta en az 2
```

Birkaç görünümün istediği bir değere `PantrixWindow`'un bir uzantısında ad verilir ve değer o adla okunur:

```swift
extension PantrixWindow {
    /// Bir formun kaç sütunu olduğu.
    var formColumns: Int { byWidth(compact: 1, medium: 2, large: 3) }

    /// Panoda üçüncü sütuna yer olup olmadığı. 1000 puntoda başlayan bir sınıf yok.
    var fitsThirdColumn: Bool { size.width >= 1000 }
}

struct AddressForm: View {
    @Environment(\.pantrixWindow.formColumns) private var formColumns

    var body: some View {
        LazyVGrid(columns: Array(repeating: GridItem(), count: formColumns)) { AddressFields() }
    }
}
```

Görünümün ne sıklıkta çizildiğini de bu ad belirler. `\.pantrixWindow`'u bütünüyle okuyan bir görünüm, bir iPad
penceresinin kenarı sürüklenirken her boyutta yeniden çizilir. `\.pantrixWindow.widthClass`'ı ya da
`\.pantrixWindow.formColumns`'u okuyan ise yalnızca o değer değişince.

## 5. Pencere cihaz değildir {#the-window-is-not-the-device}

iPad'de pencerenin ne kadar büyük olacağına uygulamayı kullanan karar verir: Split View'da, Stage Manager'da ya da
pencerenin köşesini sürükleyerek. Aynı iPad'in o zaman birkaç cevabı olur:

:::table
| Yatay duran 13 inç iPad | Pencerenin genişliği | Sınıf |
| :--- | :--- | :--- |
| Uygulama ekranın tamamında | 1366 punto | `large` |
| Uygulama ekranın yarısında | Yaklaşık 680 punto | `medium` |
| Uygulama başka bir uygulamanın yanındaki dar şeritte | 600 puntodan az | `compact` |
:::

Bunun sonuçları:

- **Cevap uygulama çalışırken değişir.** Tema pencereyi her boyutta izler, onu okuyan da yeniden çizilir. Ayrıca
  dinlenecek bir şey yoktur.
- **Her pencerenin kendi cevabı vardır.** `WindowGroup` içeriğini uygulamanın her penceresi için yeniden kurar, temayı
  da onunla birlikte. Aynı uygulamanın yan yana duran iki penceresi ayrı sınıflarda olabilir.
- **iPadOS kendi düğmelerini uygulamanın üstüne koyar.** iPadOS 26'dan itibaren ekrandan küçük bir pencerenin, yazının
  başladığı üst köşesinde düğmeleri vardır. `PantrixTopBar`, `PantrixNavigationRail`, `PantrixSidebar`, sheet'ler ve
  komut paleti onlardan uzak durur. Kendi yazdığın bir bar'ın bunu kendisi yapması gerekir.
- **Uygulamanın buna izin vermesi gerekir.** Dört yönü de bildiren ve `Info.plist`'inde `UIRequiresFullScreen`
  bulunmayan bir iPad uygulamasının boyutu değiştirilebilir. iOS 27'den itibaren sistem, o anahtarı bildiren bir
  uygulamanın boyutunu da değiştirir.

## 6. iPhone Duo: kat yerleri ve duruşlar {#the-iphone-duo-folds-and-postures}

iPhone Duo'nun bir dış ekranı, bir de katlanan iç ekranı vardır. Tema kat yerini iOS 27.1'den itibaren okur. Daha eski
bir iOS'ta ve öteki bütün cihazlarda pencere düzdür; bu yüzden bir düzende sürüm denetimi gerekmez.

:::table
| Nasıl tutulduğu | `posture` | Bir düzen için anlamı |
| :--- | :--- | :--- |
| Kapalı | `folds` boş | Dar bir pencere, 466 × 678 punto, bar'lar için bir sütunla |
| Düz açık | Bir kat yeri, `separatingFold` nil | Tek parça, 951 × 669 punto. İçerik kat yerinin üstünde durabilir |
| Yarı açık, kat yeri dikey | `isBook` | Yan yana iki yarı |
| Yarı açık, kat yeri yatay | `isTabletop` | Üst yarıya bakılır, alt yarıya dokunulur |
:::

Bir `PantrixWindowFold` çizginin kendisini `bounds`'ta, çevresinde boş bırakılacak şeridi `clearance`'ta tutar. Şerit
iPhone Duo'da iki yanda 20'şer puntodur. `isSeparating` kat yerinin pencereyi bölüp bölmediğini, `isHalfOpened` ekranın
yarı açık tutulup tutulmadığını, `isOccluding` kat yerinin altına çizileni örtüp örtmediğini söyler.

`posture` pencerenin köşesinden ölçülür. Kat yerinin onu nereden kestiğini bilmek isteyen bir görünüm
`PantrixFoldsReader`'a sorar; o, görünümün kendi köşesinden ölçer ve görünümü kesmeyen bir kat yerini vermez:

```swift
struct RouteScreen: View {
    var body: some View {
        PantrixFoldsReader { folds in
            let fold = folds.first { $0.isSeparating && $0.orientation == .horizontal }
            VStack(spacing: fold?.clearance.height ?? 0) {
                RouteMap().frame(height: fold?.clearance.minY)
                RouteSteps().frame(maxHeight: .infinity)
            }
        }
    }
}
```

Sık görülen durumlar için bunu iki bileşen yapar: `PantrixTwoPane` iki paneli kat yerinde ayırır,
`PantrixTabletopLayout` bakılanı kat yerinin üstüne, denetimleri altına koyar. `keepClearOfFolds()` bir görünümü,
altındakini örten bir kat yerinin geniş yanına alır; hiçbir şeyi örtmeyen bir kat yerinde bir şey yapmaz.

**Bar'lar için sütun.** Dış ekranda sistem bir kenar boyunca bir sütun ayırır: tepesinde durum çubuğu durur, uygulamanın
bar'ları onun altına gelir. Pencere bunu `verticalBar` ile söyler, güvenli alan da içeriği sütundan uzak tutar.
`PantrixScaffold` gezinmesini ve içindeki bir `PantrixTopBar`'ın düğmelerini oraya koyar. Bunu, pencerenin yüksekliği
genişliğinden çoksa ve kat yeri yoksa yapar. Başka her pencerede sütunu durum çubuğuna bırakır. Kendi yazdığın bir
görünüm sütunu `PantrixVerticalBarReader` ile bulur.

Sütunda bir ikon düğmesinin yeri vardır, yazılı bir düğme orada kesilir. Bir `PantrixTopBar`'a verilen, `\.pantrixBarUpright`'ı
okuyup orada ikonunu verir; bir `PantrixPageScaffold`'un eylemleri bunu kendiliğinden yapar.

## 7. Sayfanın ölçüleri {#the-measures-of-a-page}

`theme.layout(for: window)` pencerenin sınıfına göre bir sayfanın ölçülerini verir:

:::table
| Sınıf | `margin` | `gutter` | `columns` | `maxContentWidth` |
| :--- | :--- | :--- | :--- | :--- |
| `compact` | 16 | 16 | 4 | nil |
| `medium` | 24 | 16 | 8 | nil |
| `expanded` | 24 | 24 | 12 | nil |
| `large`, `extraLarge` | 32 | 24 | 12 | 1040 |
:::

```swift
ScrollView {
    ArticleText()
        .maxContentWidth(alignment: .center)
        .padding(.horizontal, theme.layout(for: window).margin)
}
```

- `margin` sayfanın yanlarındaki boşluk, `gutter` sütunların ve panellerin arasındaki boşluktur. Temanın yoğunluğu
  ikisini de ölçekler. Sütun sayısını ve içeriğin en fazla genişliğini ölçeklemez.
- `maxContentWidth()` yazının büyük bir ekranı boydan boya geçmesini önler. Sınıfın bir sınırı yoksa bir şey
  değiştirmez.
- Düzenin `spanWidth(available:span:)`'ı, birkaç sütuna yayılan bir parçanın aradaki boşluklarla birlikte genişliğidir.
- `PantrixPageScaffold` ve `PantrixLazyPageScaffold` kenar boşluğunu kendileri alır. Başka bir şey söylenmedikçe sayfa
  kadar geniştirler: `width: .content` ya da `width: .centered` onları `maxContentWidth`'te tutar.

## 8. Ekranın bir parçasının kendi yeri vardır {#a-part-of-the-screen-has-its-own-room}

Bir bileşen nerede duracağını bilmez. Geniş bir pencerenin dar panelindeki tablonun yeri azdır, pencere ne derse desin.
`PantrixWindowReader` içeriğine verilen yeri bir `PantrixWindow` olarak söyler; böylece bir ekran pencereye ne soruyorsa
bileşen de kendi yerine onu sorar:

```swift
struct OrdersTable: View {
    let orders: [Order]

    var body: some View {
        PantrixWindowReader { room in
            if room.isNarrow {
                OrderRows(orders: orders)
            } else {
                OrderGrid(orders: orders, showsDate: room.widthClass >= .expanded)
            }
        }
    }
}
```

- Yer, çevredeki pencerenin sınırlarıyla sınıflanır; `PantrixWindowReader`'a kendi `breakpoints`'i verilirse onunla.
- Altında bir `GeometryReader` vardır: kendisine sunulan yeri doldurur. Bir `ScrollView`'ın içinde ona yükseklik
  verilir.
- Yerin kat yeri de bar'lar için sütunu da yoktur. Kat yeri `PantrixFoldsReader`'a sorulur.
- İçeride `\.pantrixWindow` yine penceredir. Oradaki her şey yere uyacaksa yer aşağıya
  `.environment(\.pantrixWindow, room)` ile verilir.

`PantrixListDetailScaffold`, `PantrixSupportingPaneScaffold`, `PantrixTwoPane` ve `PantrixTabletopLayout`'un panelleri bu
son adımı kendileri atar: bir panelin içindekiler panelin boyutunu pencere olarak okur. Duruş bütün pencerenin duruşu
olarak kalır.

## 9. Kendini dizen bileşenler {#the-components-that-arrange-themselves}

Bunlar için uygulamada bir `if` gerekmez. İkinci sütun, bileşenin neye baktığını söyler.

:::table
| Bileşen | Neye bakar | Ne yapar |
| :--- | :--- | :--- |
| `navigation` verilen `PantrixScaffold` | Kendi genişliğine, kat yerine, sütuna | Scaffold 600 puntodan darsa gezinme altta, oradan itibaren baştaki kenarda; yatay bir kat yeri onu kesiyorsa her genişlikte altta; dış ekranda sütunda |
| `PantrixSidebar` | Pencerenin ya da içinde durduğu scaffold'un, panelin genişliğine | Yanında 840 puntodan az yer kalacaksa simgelerden bir ray olur |
| `PantrixPageScaffold` | Kendi genişliğine | Eylemler `compact`'ta simge, `medium`'dan itibaren yazılı; `titlePlacement: .adaptive` ile başlık `expanded`'dan itibaren içeriğin başında |
| `PantrixListDetailScaffold` | Kendi yerine, kat yerine | Bir panel, `expanded`'dan itibaren iki, `extra` verilmişse `large`'dan itibaren üç; kitapta kat yerinde ve düz açılan katlanan iPhone'da iki. `besideFrom` ikiyi daha dar bir sınıftan başlatır |
| `PantrixSupportingPaneScaffold` | Kendi yerine, kat yerine | Alttan bir sheet, `medium`'da yandan bir sheet, `expanded`'dan itibaren yanda bir panel; her kat yerinde ikiye ayrılır |
| `PantrixShowcaseScaffold` | Kendi genişliğine, kat yerine | Yalnızca form, `expanded`'dan itibaren tanıtımla birlikte, `large`'dan itibaren bir kartta |
| `PantrixTwoPane`, `PantrixTabletopLayout` | Kat yerine | Kat yerinde ayrılan iki parça |
| `PantrixDataTable` | Kendi genişliğine | 600 puntonun altında bir kayıt listesi |
| `PantrixDiffView` | Kendi genişliğine | `compact`'ta tek sütun, `medium`'dan itibaren iki metin yan yana |
| `PantrixMenu`, tarih ve saat alanları | Pencerenin genişliğine | `compact`'ta sheet, `medium`'dan itibaren popover |
:::

`PantrixPopover`, `PantrixSelect` ve `PantrixMultiSelect`, `presentation: .adaptive` verilene kadar her pencerede
popover'dır. `pantrixSheet(edge: .adaptive)` dar pencerede alttan, daha genişinde sondan gelir;
`pantrixCommandPalette(presentation: .adaptive)` dar pencereyi doldurur. Bunların hepsi pencereye açılırken bakar ve
kapanana kadar öyle kalır, o arada pencerenin boyutu değişse de.

Gezinmenin yerini scaffold seçer, orada ne duracağını uygulama söyler: `navigation` closure'una `.bottom`, `.start` ya
da `.verticalBar` verilir; o da bir `PantrixNavigationBar`, bir `PantrixNavigationRail` ya da dik duran bir bar çizer.
Bu bileşenlerle kurulmuş bütün ekranlar [kullanım rehberindedir](/docs/guides/adaptive-usage).

**Kat yerinde açılan katmanlar.** Bir kat yeri pencereyi böldüğü sürece açılan bir katman onun bir yarısında kalır.
Bunun için bir parametre gerekmez:

:::table
| Katman | Kat yeri dikey, kitap gibi | Kat yeri yatay, masada |
| :--- | :--- | :--- |
| Dialog | Son basılan yarı, yoksa yazının başladığı yarı | Son basılan yarı, yoksa alt yarı |
| Alttan sheet | Son basılan yarı, onun genişliğinde | Alt yarı |
| Yandan sheet | O yandaki yarının tamamı | Alt yarı |
| Komut paleti | Son basılan yarı, yoksa yazının başladığı yarı | Üst yarı |
| Popover, menü, tooltip, select'in listesi | Bağlandığı denetimin yarısı | Bağlandığı denetimin yarısı |
| Snackbar | `.bottomEnd` için sondaki yarı, ötekilerde baştaki yarı | Her zamanki yeri |
:::

Kendi yazdığın bir katman aynı bilgileri `\.pantrixOverlayWindow`'dan okur: `folds`'u ve son basılan yeri veren
`openedFrom()`'u.

## 10. Kendi sınırların {#limits-of-your-own}

Düzenleri başka genişliklerde değişen bir ürün bunu birkaç yerde söyler. Bunlar birbirinden ayrıdır:

:::table
| Ne değişir | Nerede söylenir |
| :--- | :--- |
| Sınıfların başladığı yerler | `PantrixTheme(breakpoints:)`, bir `PantrixBreakpoints` |
| Sayfanın kenar boşlukları, sütun araları ve sütunları | `PantrixTheme(layouts:)` |
| Gezinmenin yana geçtiği genişlik | `PantrixScaffoldStyle`'ın `sideNavigationMinWidth`'i |
| Liste ile ayrıntının yan yana durmaya başladığı sınıf | `PantrixListDetailScaffoldStyle`'ın `besideFrom`'u |
| Altında tablonun liste olduğu genişlik | `PantrixDataTableStyle`'ın `compactWidth`'i |
:::

**Bir preset sınırları değiştirmez.** `PantrixDesignPreset` renkleri, yazıyı, köşeleri ve bileşenlerin stillerindeki
değişiklikleri taşır. Bir stilin parçası olan genişliklere yollarıyla ulaşır:

```swift
struct Brand: PantrixDesignPreset {
    let name = "Brand"

    func colors(dark: Bool) -> PantrixColors { dark ? .dark : .light }

    func componentOverrides() -> PantrixComponentTokenOverrides {
        PantrixComponentTokenOverrides(dimensions: ["scaffold.sideNavigationMinWidth": 640])
    }
}
```

**Onları tema değiştirir.** Uygulamanın kendi sınırlarını en dıştaki temaya ver:

```swift
struct RootView: View {
    var body: some View {
        PantrixTheme(preset: Brand(), breakpoints: PantrixBreakpoints(medium: 640, expanded: 900)) {
            AppFrame()
        }
    }
}
```

Boyut, kat yerleri ve sütun gerçek pencereninki olarak kalır. Genişlikler küçükten büyüğe sıralanmalıdır, yükseklikler
de: yoksa `PantrixBreakpoints` uygulamayı durdurur. `breakpoints` verilen daha içerideki bir tema onları ekranın kendi
bölümü için ve onun üstünde açılanlar için değiştirir. `PantrixTheme(window:)` başka bir şeydir: bütün bir pencere alır,
boyutunu da sabitler; onu yalnızca bir önizleme ya da bir test ister.

İçeride sınıfa soran her şey buna uyar: yardımcılar, `theme.layout(for:)`, `PantrixWindowReader`, paneller, sayfalar,
menüler, dialog'lar ve sheet'ler. İki şey kendi genişliğine bakar:

- **Scaffold'un gezinmesi**, stilindeki `sideNavigationMinWidth`'te yana geçer, 600 puntoda. Onu da değiştir, `Brand`'in
  yaptığı gibi.
- **Tablo**, stilindeki `compactWidth`'in altında liste olur, o da 600 puntodur.

Yalnızca tek bir ekranı ilgilendiren bir genişlik sınır değildir. Ona 4. bölümdeki gibi bir ad ver.

## 11. Önizlemeler ve testler {#previews-and-tests}

`PantrixWindow` bir değerdir; elde olmayan bir pencere elle yapılır:

```swift
extension PantrixWindow {
    /// iPhone Duo'nun iç ekranı, kitap gibi yarı açık.
    static var book: PantrixWindow {
        let size = CGSize(width: 951, height: 669)
        let line = CGRect(x: size.width / 2, y: 0, width: 0, height: size.height)
        let fold = PantrixWindowFold(
            bounds: line,
            orientation: .vertical,
            isHalfOpened: true,
            isSeparating: true,
            isOccluding: false,
            clearance: line.insetBy(dx: -20, dy: 0)
        )
        return PantrixWindow(size: size, posture: PantrixWindowPosture(folds: [fold]))
    }
}

#Preview("Kitap") {
    PantrixPreviewTheme(window: .book) { InboxScreen() }
        .frame(width: 951, height: 669)
}
```

Pencere ekrana nerede olduğunu söyler, `frame` ona o yeri verir. İkisi de gerekir: scaffold'lar kendi yerini ölçer.
`PantrixPreviewTheme` ve `PantrixTestTheme` ekranı bir `PantrixWindowFrame`'in içine koyar; o, bir ekranın bir
parçasının çevresinde tek başına da durabilir. Kat yeri o zaman çerçevenin köşesinden ölçülür, içeride açılan bir katman
da çerçeveyi örter.

Uygulamanın pencereye göre seçtiği şey, çizmeden test edilir. `boardColumns` 4. bölümdeki gibi uygulamanın kendi adıdır:

```swift
@Test func `the board has two columns in half of an iPad`() {
    let half = PantrixWindow(size: CGSize(width: 678, height: 1024))
    #expect(half.boardColumns == 2)
}
```

Bütün bir ekranın testi, penceresini test temasına verir, `PantrixTestTheme(window:)`, ve üstünde çalıştığı simülatöre
bağlı kalmaz. Gerisi [test rehberinde](/docs/guides/testing) ve [önizleme rehberindedir](/docs/guides/previews).

## 12. Tuzaklar {#pitfalls}

Bunlar bir değerin nereden geldiğiyle ilgilidir. Bir düzenin onunla ne yapacağı
[uyarlanabilir kurallardadır](/docs/guides/adaptive-rules).

- **Yatay tutulan bir iPhone'da pencere ile yer ayrıdır.** 874 puntoluk pencere `expanded`'dır ve `paneCount()` iki der.
  Liste ve ayrıntı scaffold'u güvenli alanların arasındaki yeri sayar; o yer 840 puntodan azdır ve tek panel gösterir.
  Bir panelde, scaffold'un söylediğine bak: `isSinglePane`, `supportingPlace`.
- **Paneldeki duruş.** Bir panelde `\.pantrixWindow`, panelin boyutunu ve pencerenin kat yerlerini taşır. Kitapta
  `paneCount()` orada iki der, oysa panel yarılardan yalnızca biridir. Bir panelde `PantrixFoldsReader` kullan.
- **Bir scaffold'un sheet'i.** Sheet'te gösterilen bir ekstra panel ya da destek paneli sheet'in yerini okur.
  `pantrixSheet`'te okunan penceredir: o sheet pencerenin tamamının üstünde durur.
- **SwiftUI'ın çevresinde UIKit.** Ekranın bir parçasını alan bir `UIHostingController`'da ve iPad'de sistemin kendi
  `.sheet`'inde pencere içerikten büyüktür. İçeriğin çevresine bir `PantrixWindowReader` koy ve yerini aşağıya ver.

## 13. Bunu ne tutuyor {#verification}

:::table
| Testler | Ne tutarlar |
| :--- | :--- |
| `WindowTests` | Sınıflar ve sınırları, sınıfa ve duruşa göre değerler, panel sayısı, sayfanın ölçüleri |
| `ThemeTests` | Bir temanın verdiği pencere ve temaya verilen pencere |
| `InteractionTests` | Bir görünümün kendi köşesinden ölçülen kat yeri ve sütun, `keepClearOfFolds()`, `maxContentWidth()`, `PantrixWindowReader`'ın söylediği yer |
| `ContainerLogicTests` | Yan yana ve kat yerinde paneller, destek panelinin durduğu yer, iPad penceresinin düğmelerine ayrılan yer |
| `ContainerTests` | Scaffold'un gezinmesinin yeri, bir ve iki panel, destek panelinin sheet'i, sayfanın başlığı |
| `ResizeTests` | Penceresi büyüyüp küçülürken bir ekranın hatırladıkları yerinde kalır |
| `OverlayLogicTests` | Bir kat yerinin iki yarısı ve bir modalın durduğu yarı |
:::

Bu testler pencereyi görünüme kendileri verir. Kat yerinin ve sütunun sistemden okunmasının kendi testi yoktur.

Demo'da Uyarlanabilir başlığının altındaki sayfalar bunları çalışırken gösterir: `Demo/PantrixDemo/Samples/Adaptive`.
Örneklerin çoğunda bir pencere seçicisi vardır; geniş bir pencere, bir kitap ya da bir masa her cihazda görülebilir.
