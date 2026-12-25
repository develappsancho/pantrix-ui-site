---
title: Sayılar ve tutarlar
description: Bu rehber bir sayının kişi için yazılmasını anlatır: bir tutar, bir yüzde, bir adet, bir dosyanın boyutu. İşaretlerin ve rakamların nereden geldiğini, bir tablonun ve bir grafiğin kendiliğinden ne yazdığını, uygulamanın parayla ne yaptığını söyler.
---

## 1. Sorun {#problem}

- **Bir sayının dili yoktur.** `"\(1234567.891)"` her ekranda `1234567.891`'dir. Türkçe okuyan biri `1.234.567,89`
  bekler.
- **Foundation'ın biçimleyicileri cihazı okur.** `total.formatted()` cihazın bölgesini ve "Sayı Biçimi" ayarını izler.
  Dilin uygulamanın içinde seçildiği bir uygulamada Türkçe bir ekranın sayıları böylece cihazın bölgesine göre yazılır.
- **İşaretler sistemin dil verisinden gelir.** iOS'un bir güncellemesi bir boşluğu ya da bir kısaltmayı değiştirebilir;
  metinleri karşılaştıran bir test de başarısız olur.
- **Yarım, çift rakama yuvarlanır.** Foundation 2,5'i kesirsiz `2`, 3,5'i `4` yazar.
- **Bir `Double` 1,005'i tutamaz.** Ondan kıl payı küçük bir sayı tutar. Foundation onu iki haneyle `1.00` yazar; kişi
  `1.01` bekler.

:::sketch number-format
:::

## 2. Kütüphanenin cevabı {#the-library-s-answer}

Sayıları da temanın sözleri, `theme.strings`, yazar. Rakamları kendileri hesaplar ve sisteme bir şey sormazlar; bir
değer böylece her cihazda ve her testte aynı metindir.

- **İşaretler dilindir.** Ondalık işareti, üçlü grupların arasındaki işaret, on rakam, eksi, yüzdenin ve kısa yazımın
  kalıpları, sözlerin yanında, `PantrixStrings`'in alanlarıdır.
- **Yarım sıfırdan uzağa gider.** 2,5 3 olur, -2,5 -3.
- **Yuvarlanan, yazıldığı hâliyle sayıdır.** 1,005 iki haneyle `1.01`'dir.

```swift
struct Totals: View {
    let revenue: Double
    let followers: Int
    let done: Double
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        let strings = theme.strings
        PantrixText(strings.decimal(revenue))
        PantrixText(strings.compact(Double(followers)))
        PantrixText(strings.percent(done))
    }
}
```

:::table
| Çağrı | İngilizce | Türkçe | Arapça |
| :--- | :--- | :--- | :--- |
| `decimal(1_234_567.891)` | `1,234,567.89` | `1.234.567,89` | `١٬٢٣٤٬٥٦٧٫٨٩` |
| `decimal(2.5, minFractionDigits: 2)` | `2.50` | `2,50` | `٢٫٥٠` |
| `decimal(1_234_567.5, grouped: false)` | `1234567.5` | `1234567,5` | `١٢٣٤٥٦٧٫٥` |
| `compact(1234)` | `1.2K` | `1,2 B` | `١٫٢ ألف` |
| `compact(2_500_000)` | `2.5M` | `2,5 Mn` | `٢٫٥ مليون` |
| `percent(0.256)` | `26%` | `%26` | `٢٦٪` |
| `percent(-0.05)` | `-5%` | `-%5` | `-٥٪` |
| `number(2026)` | `2026` | `2026` | `٢٠٢٦` |
| `fileSize(1_234)` | `1.2 KB` | `1,2 KB` | `١٫٢ كيلوبايت` |
:::

- **`decimal`** bir miktarı yazar. `fractionDigits` ile `minFractionDigits` başka bir şey söylemedikçe işaretinden sonra
  en çok iki hanesi olur, sonunda sıfır kalmaz.
- **`compact`** bin, milyon, milyar ve trilyonla sayar. Yuvarlanınca bir basamağın binine varan sayı bir sonrakiyle
  yazılır: 999.950 `1M`'dir, `1000K` değil.
- **`percent`** bir pay alır, bütün için 1. Zaten 25,6 olan bir yüzde önce yüze bölünür.
- **`number`** bir şeyi adlandıran ya da sayan bir tam sayıyı ayırmadan yazar: bir yıl, bir sayfa. `decimal(2026)`
  İngilizcede `2,026` olurdu.
- **`fileSize`** iOS gibi binle sayar.

Sayı olmayan `NaN`, sonu olmayan `∞` yazılır. Sıfırın altında olup sıfıra yuvarlanan bir miktarın eksisi olmaz.

## 3. Para {#money}

Bir uygulama tutarı, 0,10'u olduğu gibi tutan bir `Decimal` olarak saklar. Kütüphane bir `Double` yazar; onun güvenilir
on beş hanesi vardır ve bir trilyona kadar her tutarı kuruşuyla yazmaya yeter.

```swift
extension PantrixStrings {
    /// İşaretinden sonra iki hanesi olan, para birimsiz bir tutar: Türkçede `1.250,50`.
    func money(_ amount: Decimal) -> String {
        decimal(NSDecimalNumber(decimal: amount).doubleValue, minFractionDigits: 2)
    }
}
```

Para birimi bunun parçası değildir, çünkü işareti bir dilde sayının önünde, başka birinde ardında durur. İki yol vardır:

- **Tek para birimi: uygulamanın bir metni.** `String(localized: "\(theme.strings.money(total)) TL")` içinde bir yer
  olan bir cümledir. İşareti her dilin çevirisi, o dilde nerede duruyorsa oraya koyar.
- **Herhangi bir para birimi: Foundation'ın biçimi.** İşareti, yerini ve bir para biriminin kaç hanesi olduğunu o bilir.
  Ona temanın dilini ver:

```swift
struct Price: View {
    let amount: Decimal
    /// ISO 4217'ye göre para birimi: `TRY`, `JPY`.
    let currency: String
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        let locale = Locale(identifier: theme.locale.languageTag)
        PantrixText(amount.formatted(.currency(code: currency).locale(locale)))
    }
}
```

Bir ekranda ikisinden birini kullan. Foundation yarımı çift rakama yuvarlar ve rakamlarını dilin verisinden alır:
bölgesiz `ar` için `1,250.50` yazar, kütüphanenin Arapçası ise `١٬٢٥٠٫٥٠`.

## 4. Bir tabloda {#in-a-table}

`PantrixDataTable` kendisine verileni yazar. Sayılardan oluşan bir kolon üç şey ister: metni, sırası ve kenarı.

```swift
struct OrderTable: View {
    let orders: [Order]
    @Environment(\.pantrixTheme) private var theme
    @State private var sort = [PantrixDataTableSort("total", descending: true)]

    var body: some View {
        let strings = theme.strings
        let columns: [PantrixDataTableColumn<Order>] = [
            .text(key: "customer", header: String(localized: "Müşteri"), sortable: true) { $0.customer },
            .text(
                key: "total",
                header: String(localized: "Tutar"),
                alignment: .trailing,
                comparator: { $0.total < $1.total }
            ) { strings.decimal($0.total, minFractionDigits: 2) }
        ]
        PantrixDataTable(rows: orders.sorted(by: sort.comparator(columns)), columns: columns, sort: $sort)
    }
}
```

- **`comparator` sayıları karşılaştırır.** O olmadan sıralanan bir metin kolonu metnine göre dizilir; orada 10, 9'dan
  önce gelir.
- **İşaretten sonra her satırda aynı sayıda hane.** `minFractionDigits: 2` ve `.trailing` ile işaretler alt alta gelir.

## 5. Bir grafikte {#in-a-chart}

Bir grafik değerlerini temanın dilinde kendisi yazar:

:::table
| Nerede | Ne yazar |
| :--- | :--- |
| Eksenin yanında | Eksen on binin altında bitiyorsa tam, oradan sonra kısa, `12K`; işaretleri o zaman aynı okunacaksa yine tam |
| Tooltip'te ve ekran okuyucuya | Tam, `decimal` ile |
| Bir işaretin yanında, `PantrixChartDataLabels` ile | Eksene ne söylendiyse öyle; bir şey söylenmediyse on binin altında tam, oradan sonra kısa |
:::

`PantrixChartAxis(format:)` bir eksene kendi yazımını verir; o yazım üç yerde de geçerlidir.
`PantrixChartTooltip(format:)` tooltip'e başka bir yazım verir:

```swift
struct SalesChart: View {
    let months: [Month]
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        let strings = theme.strings
        PantrixChart(
            series: [
                PantrixBarSeries(
                    key: "orders",
                    name: String(localized: "Siparişler"),
                    data: months,
                    x: { $0.name },
                    y: { $0.orders }
                ),
                PantrixLineSeries(
                    key: "returns",
                    name: String(localized: "İade oranı"),
                    data: months,
                    x: { $0.name },
                    y: { $0.returnRate },
                    axis: .second
                )
            ],
            yAxis: PantrixChartAxis(format: { strings.compact($0) }),
            secondYAxis: PantrixChartAxis(format: { strings.percent($0, fractionDigits: 1) })
        )
    }
}
```

Her değeri kendi ekseni yazar: siparişleri bir adet, oranı bir yüzde olarak. Böyle bir grafikte tooltip'e `format`
verme; tek bir closure ikisini de yazardı.

Grafik boyunca duran ve tam sayı olan bir yer, örneğin bir yıl, temanın rakamlarıyla ayrılmadan yazılır.

## 6. Bileşenlerin kendi saydıkları {#what-the-components-count-by-themselves}

Bunlar sayılarını temanın dilinde yazar, uygulamaya bir iş düşmez: bir `PantrixBadge`'in sayısı (`99+`, `compact` ile
`1,2 B`), bir metin alanının karakter sayacı, bir `PantrixPagination`'ın sayfaları, bir `PantrixFileItem`'daki dosyanın
boyutu, bir `PantrixGraph`'ın yakınlığı ve bir takvimin günleri. Bir `PantrixProgressCircle`'ın ekran okuyucuya
söylediği pay bir `percent`'tir.

Kendi yazdığın metni biçimlemek sana düşer: bir etiketteki `"\(count)"`, Arapça rakamlı bir rozetin yanında İngilizcenin
rakamlarıyla durur. `theme.strings.number(count)` kullan.

## 7. Başka bir dilin işaretleri ve rakamları {#marks-and-digits-of-another-language}

Kütüphanede İngilizcenin, Türkçenin ve Arapçanın işaretleri vardır. Başka bir dildeki tema, uygulama ona bir paket
verene kadar sayıları İngilizce gibi yazar:

```swift
extension PantrixStrings {
    static let german = english.copy { words in
        words.decimalSeparator = ","
        words.groupSeparator = "."
        words.percentTemplate = "{number}\u{00A0}%"
        words.thousandsTemplate = "{number}\u{00A0}Tsd."
        words.millionsTemplate = "{number}\u{00A0}Mio."
        words.billionsTemplate = "{number}\u{00A0}Mrd."
        words.trillionsTemplate = "{number}\u{00A0}Bio."
    }
}
```

`digits` on rakamı tutar, sıfır başta. Arapça pakette Arapçanın kendi rakamları vardır. Körfez'in bir bölümünde ve
Mağrip'te Arapça, İngilizcenin rakamlarıyla yazılır; oradaki okurlar için olan bir uygulama onları, yanlarındaki
işaretlerle birlikte alır:

```swift
extension PantrixStrings {
    /// 0–9 rakamlarıyla yazılan Arapça.
    static let arabicWithWesternDigits = arabic.copy { words in
        words.digits = PantrixStrings.english.digits
        words.decimalSeparator = "."
        words.groupSeparator = ","
        words.percentTemplate = "{number}\u{200E}%\u{200E}"
        words.minusSign = "\u{200E}-"
    }
}
```

İçindeki yön işaretleri yüzdeyi ve eksiyi rakamların doğru yanında tutar ([metnin sırası](/docs/guides/text-order)). Zamanı
sayan Arapça sözler ("آخر ١٥ دقيقة"), `digits` ne olursa olsun Arapçanın rakamlarını yazar. Onları böyle sayıların
yanında gösteren bir uygulama pakete kendi `timeWords`'ünü verir.

Okunamayacak bir paket uygulamayı kurulduğu yerde durdurur: ondalık işareti olmayan, ondalık işareti grubunkiyle aynı
olan, rakamları on tane olmayan ya da bir kalıbında `{number}` bulunmayan.

## 8. Kütüphanenin yapmadıkları {#limits toc="8. Yapmadıkları"}

- **Para birimleri.** 3. bölüm.
- **Başka boyda gruplar.** Hindistan'ın `12,34,567`'si `1,234,567` yazılır; dört haneli bir sayı her dilde gruplanır.
- **Birimler.** `12 km` uygulamanın bir metnidir ya da Foundation'ın `Measurement`'ıdır.
- **Çoğullar.** "1 dosya" ve "2 dosya" uygulamanın metinleridir: çoğullar [dil rehberinde](/docs/guides/language).
- **Okumak.** Buradaki hiçbir şey metinden sayıya dönmez. Yazılan bir tutarı
  [sayı klavyesi rehberi](/docs/guides/number-keyboard) okur.
- **Cihazın "Sayı Biçimi" ayarı.** Temanın dili karar verir.

## 9. Tuzaklar {#pitfalls}

- **Görünmeyen bir boşluk.** `1,2 B`'deki boşluk bölünmez boşluktur, U+00A0: sayı satır sonunda sözünden ayrılmasın
  diye. Düz bir boşlukla karşılaştıran test başarısız olur. `"1,2\u{00A0}B"` yaz.
- **Yön işaretleri.** Arapça yüzde görünmeyen bir U+061C ile biter, Arapça eksi onunla başlar.
- **On beş haneden uzun bir tam sayı.** Bir `Double`'dan geçerken son hanelerini kaybeder. Böyle bir sayı çoğu zaman bir
  kimliktir: metin olarak yaz.
- **`decimal` ile bir yıl.** Türkçede `2.026`. `number` kullan.
- **Bir ekranda iki biçimleyici.** Foundation'ınki ile kütüphaneninki her yarımda, boşlukta ve rakamda anlaşmaz. Her
  sayı türü için birini seç.
- **Yazılmış bir sayı gözler içindir.** Sunucuya sayının kendisini gönder, bir etiketten asla geri okuma.

## 10. Test etmek {#testing}

Bu işlevler bir görünüme de simülatörün diline de ihtiyaç duymaz:

```swift
@Test func `a total is written as Turkish writes it`() {
    #expect(PantrixStrings.turkish.decimal(1_234_567.891) == "1.234.567,89")
    #expect(PantrixStrings.turkish.compact(1_234_567) == "1,2\u{00A0}Mn")
    #expect(PantrixStrings.turkish.percent(0.256) == "%26")
}
```

Bir ekran bir dilde `PantrixTestTheme(locale: .turkish)` ile test edilir. Simülatörün bölgesi ne olursa olsun sayıları o
zaman her makinede Türkçedir. Yerel ayarı verilmeden `formatted()` ile yazılmış bir sayı orada kendini belli eder.

## 11. Bunları tutan {#verification}

- `NumbersTests`: üç dilin işaretleri ve rakamları, yuvarlama, iki bine kadar yüzde birliklerin geri yazılması, kısa
  yazım, yüzdeler, uygulamanın kendi paketleri.
- `LanguageTests`: bir dosyanın boyutu ve işaretlerin Compose Multiplatform kütüphanesininkilerle aynı oluşu.
- `ChartDrawingTests`: bir grafiğin eksenlerinin ve işaretlerinin yanına yazdıkları.

Demo'da "Dil ve sözler" sayfasındaki "Üç paket" bir sayıyı üç dilde yazar; grafiklerin sayfaları eksenlerine kendi
yazımlarını verir.
