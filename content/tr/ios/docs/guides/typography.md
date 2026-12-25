---
title: Tipografi
description: Bu rehber bir uygulamanın yazısını anlatır: temanın metinlerini yazdığı ölçek, PantrixText, uygulamanın kendi yazı tipi ve kişi iPhone'unun yazısını büyüttüğünde ne olduğu. Satırların yüksekliğini, alt alta duran rakamları, tek satırda kalması gereken metni ve bir parçası farklı görünen bir cümleyi de kapsar.
---

## 1. Sorun {#problem}

SwiftUI'da fontlar vardır, uygulamanın kendi yazı ölçeği yoktur:

- Bir `Font` bir boyut ve bir ağırlıktır. Satırın yüksekliği ve harflerin arası onun yanında ayrı düzenleyicilerdir;
  tasarımcının "16'ya 24" dediği şey her metinde yeniden yazılır.
- Bir `Font`'a ne olduğu sorulamaz. İki satır metin kadar yüksek olması gereken bir görünüm bunu öğrenemez.
- Sistemin metin stilleri Dynamic Type ile büyür. Sayı olarak yazılan bir boyut büyümez; uygulamanın kendi fontu da
  `Info.plist`'te adını ve her kullanıldığı yerde doğru yazılmasını ister.
- Elli yerdeki `.font(.system(size: 28, weight: .bold))`, marka değişince değiştirilecek elli yerdir.

:::sketch typography
:::

## 2. Ölçek {#the-scale}

`theme.typography`'nin dokuz rolü vardır. Bir metin rolünü ne işe yaradığına göre ister, onun nasıl göründüğünü tema
söyler:

:::table
| Rol | Boyut / satır | Ağırlık | Harf aralığı | Ne için |
| :--- | :--- | :--- | :--- | :--- |
| `display` | 36 / 42 | Bold | -0,75 | Sayfanın başlığı, çoğunlukla ekranda bir tane |
| `headline` | 28 / 34 | Bold | -0,5 | Bir bölümün başlığı |
| `title` | 22 / 28 | Semibold | -0,2 | Bir kartın, bir panelin, bir dialog'un başlığı |
| `callout` | 18 / 26 | Medium | 0 | Bir giriş paragrafı, boş bir ekranın açıklaması |
| `body` | 16 / 24 | Medium | 0 | Bir paragraf ve bir alana yazılan |
| `label` | 14 / 20 | Medium | 0 | Bir kontrolün etiketi ve stili verilmeyen her metin |
| `footnote` | 12 / 16 | Medium | 0 | Bir formun yardım metni, bir hatanın açıklaması |
| `caption` | 11 / 14 | Medium | 0,1 | Bir zaman, bir sayaç, bir tablodaki ayrıntı |
| `code` | 14 / 20 | Medium, eş aralıklı | 0 | Bir sipariş numarası, bir kod parçası |
:::

Sayılar, alışılmış yazı boyutunda puntodur. Her rol bir `PantrixTextStyle`'dır: aileyi, ağırlığı, boyutu, satır
yüksekliğini, harf aralığını, eğikliği ve rengi tutar. Bir stil vermediğini başka birinden alır:

```swift
let heavy = theme.typography.body.merged(with: PantrixTextStyle(weight: .bold))
let small = theme.typography[.caption]
```

`PantrixTypeRole`, bir stilin okunmadığı, seçildiği yerde rolü adlandırır: `theme.typography[.caption]`,
`theme.typography.caption`'dır.

## 3. Bir metni yazmak {#setting-a-text}

```swift
struct OrderHeader: View {
    @Environment(\.pantrixTheme) private var theme
    let order: Order

    var body: some View {
        VStack(alignment: .leading, spacing: theme.spacing.xs) {
            PantrixText(
                String(localized: "Siparişin"),
                style: theme.typography.headline,
                role: .heading(level: 1)
            )
            PantrixText(order.summary, style: theme.typography.body)
            PantrixText(order.updated, style: theme.typography.caption, color: theme.colors.textSecondary)
        }
    }
}
```

- **Stil bir görünüştür, `role` ise metnin ne olduğudur.** Büyük ve kalın bir metin VoiceOver için başlık değildir.
  `.heading(level:)` onu başlık yapar; başlıktan başlığa gezen kişi de ona uğrar. `.decorative`, başka bir şeyin zaten
  söylediği bir metni gizler.
- **Renk** verilen renktir; verilmediyse stilin kendi rengi, o da yoksa metnin durduğu yerde okunan renk: dolgulu bir
  kartta kartın içerik rengi, temanın kendi zeminlerinde `textPrimary`.
- **`tagKey`** metne, onu okuyan bir test için bir otomasyon etiketi verir: `Text_<tagKey>`.

SwiftUI'ın kendi `Text`'i de aynı stillerle, bir düzenleyiciyle yazılır. Sözlerin arasına bir ikon koymanın yolu budur:

```swift
Text("\(Image(systemName: "lock.fill")) \(String(localized: "Güvenle ödendi"))")
    .pantrixTextStyle(theme.typography.footnote)
    .foregroundStyle(theme.colors.textSecondary)
```

`pantrixTextStyle(_:)` fontu, satırları ve aralıkları koyar. Rengi ancak stilin bir rengi varsa koyar; bu yüzden bir
`Text`'e rengini buradaki gibi ver.

## 4. Stili verilmeyen metin {#a-text-that-is-given-no-style}

`style` verilmeyen bir `PantrixText`, bir `PantrixLink` ya da bir `PantrixAutoText`, durduğu yerin temel yazısıyla
yazılır. Tema onu `label`'la başlatır. Bir kartın, bir dialog'un ve bir popover'ın içinde `body`'dir. Ekranın bir bölümü
kendi temel yazısını aynı düzenleyiciyle verir:

```swift
VStack(alignment: .leading, spacing: theme.spacing.md) {
    PantrixText(String(localized: "Bu bölümün paragrafları body ile yazılır."))
    PantrixText(String(localized: "Bu daha kalındır, boyu ise ötekiler kadardır."))
        .pantrixTextStyle(PantrixTextStyle(weight: .bold))
}
.pantrixTextStyle(theme.typography.body)
```

Bir bölümün verdiği, çevresindekinin üstüne parça parça gelir. Metnin kendisine verilen bir `style` ikisinin de
üstündedir. İçteki bir tema temel yazıyı yeniden, kendi `label`'ıyla başlatır.

Bileşenler de rolleri adıyla söyler, yazı tipi tutmaz. Bir metin alanı, stilinin `textRole`'üyle `body`'de, 16 puntoyla
yazar. Alanlarını daha küçük isteyen bir uygulama bunu bir kez söyler:

```swift
PantrixTheme(
    styles: PantrixStyles(PantrixTextFieldStyle(textRole: .label), PantrixFilledTextFieldStyle(textRole: .label))
) {
    ContentView()
}
```

## 5. Uygulamanın kendi yazı tipi {#a-typeface-of-the-app-s-own}

Ölçek, kütüphanenin lisansıyla birlikte getirdiği Plus Jakarta Sans ile yazılır. Bir markanın kendi yazı tipi font
dosyalarından kurulur; her dosya, çizildiği ağırlıkla verilir:

```swift
extension PantrixTypeface {
    static let brand = PantrixTypeface(
        fonts: [("Regular", Font.Weight.regular), ("Medium", .medium), ("SemiBold", .semibold), ("Bold", .bold)]
            .compactMap { name, weight in
                Bundle.main.url(forResource: "Brand-\(name)", withExtension: "ttf")
                    .map { PantrixFont(resource: $0, weight: weight) }
            }
    )
}
```

```swift
PantrixTheme(typography: PantrixTypography(typeface: .brand)) { ContentView() }
```

- **Dosyalar `Info.plist`'te bir satır istemez.** Her biri, bir metin onunla ilk çizildiğinde okunur ve kaydedilir.
- **Ölçeği üç ağırlık taşır:** medium, semibold ve bold. Yazı tipinin dosyası olmayan bir ağırlık, elindeki en yakın
  ağırlıkla çizilir; hiçbir şey zorla kalınlaştırılmaz. Değişken bir font tek dosyadır ve her ağırlık için bir kez
  verilir.
- **Yazı tipinde olmayan bir harf**, iOS'un her yerinde olduğu gibi, sistemin fontuyla çizilir: Latin bir yazı tipindeki
  Arapça bir harf gibi.
- **Başlıkların ve kodun kendi ailesi olabilir:**
  `PantrixTypography(family: .typeface(.brand), headingFamily: .system)`. `codeFamily` ya da `typeface`'in yanındaki
  `codeTypeface` başkasını söylemedikçe `code` sistemin eş aralıklı fontuyla yazılır.
- **`.system` San Francisco'dur:** `PantrixTypography(family: .system)`, hiçbir font dosyası olmadan aynı ölçektir.

Boyutlar her yazı tipinde ölçeğinkilerdir. Başkasını isteyen bir uygulama istediği rolleri değiştirir; bir markanın
onları tuttuğu yer de preset'tir:

```swift
struct ShopBrand: PantrixDesignPreset {
    let name = "Shop"

    func colors(dark: Bool) -> PantrixColors { dark ? .dark : .light }

    func typography() -> PantrixTypography {
        var scale = PantrixTypography(typeface: .brand)
        scale.display = scale.display.merged(with: PantrixTextStyle(size: 32, lineHeight: 38))
        return scale
    }
}
```

## 6. Dynamic Type {#dynamic-type}

Her rol, kişinin iOS'ta seçtiği yazı boyutuyla büyür ve küçülür; kütüphanenin yazı tipinde de uygulamanınkinde de.
Boyut, satır yüksekliği ve harf aralığı birlikte, hepsi iOS'un gövde metni için kullandığı eğriyle değişir. Böylece bir
başlık, altındaki metinden hep ölçeğin söylediği kadar büyük kalır.

Erişilebilirlik boyutlarının en büyüğünde yazı yaklaşık üç katına çıkar. Kontroller etiketleriyle birlikte uzar.
Bozulabilecek olan, uygulamanın kendi yerleşimidir:

- **Bir metnin çevresine sabit bir yükseklik verme.** Bir `minHeight` ver ya da hiç verme.
- **Bir satır bir sütuna dönebilsin.** `ViewThatFits`, ya da `@Environment(\.dynamicTypeSize)` ve onun
  `isAccessibilitySize`'ı, yan yana artık sığmayanı alt alta koyar.
- **Kendi ölçülerin de büyüsün.** `@ScaledMetric private var height: CGFloat = 220`, başkası söylenmedikçe aynı eğriyi
  izler.

Kütüphane bir sınır koymaz. Bir haritanın üstündeki bir bar gibi daha fazla büyüyemeyecek bir bölümü SwiftUI'ın kendi
düzenleyicisi tutar:

```swift
MapToolbar().dynamicTypeSize(...DynamicTypeSize.accessibility1)
```

Bunu küçük bölümlerde tut, okunacak olanı sınırsız bırak. Bir avatarın baş harfleri büyümez, çünkü avatarın boyu
değişmez.

## 7. Satırların yüksekliği {#the-height-of-lines}

- **`lineHeight` bir satırdan ötekine olan uzaklıktır.** Tek satırlık bir metin, stil satırlar için ne derse desin,
  fontunun verdiği yüksekliktedir.
- **`minLines` yer tutar.** Adları biri bir, öteki iki satır olan yan yana iki kart, `minLines: 2, maxLines: 2` ile aynı
  boydadır.
- **Büyük başlıklar iOS 26'da daha sıktır.** `display`'in ve `headline`'ın satırları fontun kendi satırından alçaktır;
  SwiftUI onları ancak iOS 26'dan başlayarak öyle dizer. Daha eskisinde, birden çok satır süren bir başlığın satırları
  birkaç punto daha açık durur.

## 8. Alt alta duran rakamlar {#digits-that-stand-under-one-another}

Birçok yazı tipinde 1, 0'dan dardır. Plus Jakarta Sans'ta yarısı kadardır. Bir cümlede bu doğru görünür. Bir tutar
sütununda ya da işleyen bir sayaçta ise rakamlar zıplar. SwiftUI'ın kendi düzenleyicisi fonttan eş genişlikte rakamlar
ister:

```swift
VStack(alignment: .trailing, spacing: theme.spacing.sm) {
    ForEach(amounts, id: \.self) { PantrixText($0, style: theme.typography.body) }
}
.monospacedDigit()
```

- İçindeki her metne ulaşır; bir sütunun çevresine bir tane yeter.
- Gerisi fonta kalmıştır. Plus Jakarta Sans'ta ve San Francisco'da böyle rakamlar vardır. Bunları taşımayan bir yazı
  tipi önceki gibi çizilir: uygulamanınkiyle bir sütuna bak.
- Kütüphane bunu kendiliğinden koymaz, bir tabloda da.
- `code`'un bütün harfleri eş genişliktedir. Bir sipariş numarası içindir, bir tutar için değil.

Bir sayının işaretleriyle ve para birimiyle nasıl yazıldığı [sayı biçimi rehberindedir](/docs/guides/number-format).

## 9. Tek satır ve kesilen metin {#one-line-and-text-that-is-cut}

:::table
| İstenen | Nasıl |
| :--- | :--- |
| En çok iki satır, üç noktayla | `PantrixText(name, maxLines: 2)` |
| Uzantısı görünür kalan bir dosya adı | `PantrixText(file, maxLines: 1, overflow: .middle)` |
| Son klasörü görünür kalan bir yol | `PantrixText(path, maxLines: 1, overflow: .head)` |
| Genişlik nerede biterse bitsin tek satır | `PantrixText(name, softWrap: false)` |
| Kesilmeden önce küçülen bir tutar | `PantrixAutoText(total, style: theme.typography.display)` |
:::

`PantrixAutoText` sığdığı sürece stilinin boyutundadır, sığmayınca `minFontSize`'a kadar küçülür. Verilmezse bu, temanın
`footnote`'udur ve o da Dynamic Type ile büyür. Onun altında metin kesilir.

- **Biten bir yer ister.** Yana kayan bir `ScrollView`'da ya da `fixedSize()` altında önüne istediği kadar yer konur ve
  hiç küçülmez.
- **`maxLines` daha fazlasını söylemedikçe tek satırdır.** Söylerse önce satırlara bölünür, sonra küçülür.
  `maxLines: .max` onu bir yüksekliğe sığdırır.
- **Tutarlar ve adlar içindir.** Küçülen bir cümle, tam da yazısını büyütenler için zor okunur. Onu satırlara böl.

VoiceOver kesilen bir metnin tamamını okur. Geri kalan herkese ona giden başka bir yol gerekir: onu açan bir basış ya da
metnin basılı tutulup kopyalandığı `selectable: true`.

## 10. Farklı görünen bir parça {#a-part-that-looks-different}

İkinci bir `PantrixText` bir `AttributedString` alır. Bir parça söylemediğini stilden alır:

```swift
struct DueNotice: View {
    @Environment(\.pantrixTheme) private var theme

    private var notice: AttributedString {
        var warning = AttributedString(localized: "Kartının süresi dolmak üzere.")
        warning.foregroundColor = theme.colors.danger.color
        let due = AttributedString(localized: "Son gün **28 Ekim**, [koşullara](https://example.com/terms) göre. ")
        return due + warning
    }

    var body: some View { PantrixText(notice, style: theme.typography.body) }
}
```

- **Cümleyi bütün yaz.** `AttributedString(localized:)`, metindeki `**kalın**` ve `[bir bağlantı](…)` yazımını okur.
  Çevirmen tek bir cümle alır ve kalın parçayı kendi dilinde olması gereken yere koyar. Art arda eklenen parçalar ise
  İngilizcenin sırasında kalır.
- **Bir bağlantı**, kendi öznitelikleri yoksa temanın `primary`'siyle ve altı çizili yazılır. Bir basış SwiftUI'ın
  `openURL`'üne gider; ekran ona `.environment(\.openURL, …)` ile kendisi cevap verebilir.
- **Bir parçanın kendi fontu**, o parçada stilinkinin yerine geçer, boyutuyla birlikte. Bir stil bunun için fontunu
  verir: `number.font = theme.typography.code.font(for: typeSize)`; `typeSize`, `@Environment(\.dynamicTypeSize)`'tan
  gelir ve parça çevresindeki metinle birlikte büyür. Satırların yüksekliği ve harflerin arası metninki olarak kalır.
- **Sabit bir boyut**, büyüyen bir metnin içinde küçük kalır. Ölçeğin olmayan bir font `.system(.callout, design:
  .monospaced)`'dır ya da boyutu `@ScaledMetric`'ten gelir.
- **`PantrixAutoText`** de bir `AttributedString` alır. Kendi fontu olan bir parça geri kalanla birlikte küçülür.

## 11. Tuzaklar {#pitfalls}

- **Bulunamayan bir dosyadan haber gelmez.** İçinde yazım yanlışı olan bir ad için `Bundle.main.url(…)` `nil` verir ve o
  ağırlık komşusuyla çizilir. Hiçbiri bulunamazsa uygulama durur: bir yazı tipi en az bir fonttan kurulur. `fonts`'un
  sayısını sına.
- **Bir `PantrixText`'teki `.font(_:)` bir şey yapmaz.** İçerideki stil metne daha yakındır. `style` ver.
- **Bir fontun lisansı onunla birlikte gider.** Çoğu, metninin uygulamada bulunmasını ister. Plus Jakarta Sans, SIL Open
  Font License altındadır; metni kütüphanenin kaynaklarındadır.
- **Başka yönde yazılan bir metin** bir satırın içindeyse, örneğin Arapça bir ekrandaki bir adres:
  [metin sırası rehberi](/docs/guides/text-order).

## 12. Sınamak {#testing}

Her ekrana en büyük boyutlarda ve en uzun dilde bak. Simülatörde ne ayarlı olursa olsun boyutu `PantrixTestTheme` verir:

```swift
@Test(arguments: [DynamicTypeSize.large, .accessibility3]) @MainActor
func `the total is on the screen`(size: DynamicTypeSize) async throws {
    let screen = try await HostedView {
        PantrixTestTheme(dynamicTypeSize: size) { CartScreen() }
    }
    let total = try screen.element(tagged: "AutoText_total")
    #expect(CGRect(x: 0, y: 0, width: 402, height: 874).contains(total.frame))
}
```

```swift
@Test func `every weight of the brand's typeface is in the app`() {
    #expect(PantrixTypeface.brand.fonts.count == 4)
}
```

- `HostedView` [test rehberinde](/docs/guides/testing), bir önizlemede büyük bir yazı boyutu
  [önizleme rehberindedir](/docs/guides/previews).
- Bir metni ölçen test fontu ister. Uygulaması olmayan bir testte `Bundle.main` uygulamanınki değildir ve dosyalar orada
  yoktur.

## 13. Bunu ne tutuyor {#verification}

- `TokenTests`: dokuz rol, sayı sayı, Compose Multiplatform kütüphanesininkilerdir; bir markanın aileleri yerlerini
  alır; bir stil ötekinin üstüne parça parça gelir.
- `TextStyleTests`: her rolde satırların uzaklığı, metnin yazı boyutuyla büyümesi, ağırlıklar, eğiklik ve harf aralığı;
  hepsi çizilenin üstünde ölçülür.
- `ElementTests`: `role`, bir metnin kesildiği ve yerini tuttuğu satırlar, sığmak için küçülen metin. `ThemeTests`:
  temel yazı. `StyleAndLayoutTests`: kontroller yazı boyutuyla uzar.
- `ScreenshotTests`: `PantrixText`'in ve `PantrixAutoText`'in resimleri, açık ve koyu.
- Demo'nun "Tipografi", "Text" ve "Auto Text" sayfaları.
