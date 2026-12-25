---
title: Bir grafiği dosya olarak dışa aktarma
description: Bu rehber bir grafiği uygulamadan dosya olarak çıkarmayı anlatır: bir mesaj için PNG, bir web sayfası için SVG, bir rapor için PDF. Bir grafiğin düğmesini nasıl aldığını, dosyada neyin olup neyin olmadığını, dosyanın ne kadar büyük ve hangi renklerde olduğunu ve kişiye nasıl ulaştığını söyler.
---

## 1. Sorun {#problem}

Bir grafik er ya da geç uygulamanın dışında istenir: bir sunumda, uygulaması olmayan birine yazılan bir e-postada.
Yalnızca SwiftUI ile bunun yolu ya ekranın kalanını da içeren bir ekran görüntüsüdür ya da bir görünümü yeniden çizen
`ImageRenderer`:

- Yeniden çizilen görünüm baştan başlar. Okuyanın hangi seriyi gizlediğini ya da ne kadar yakından baktığını, uygulama
  ona vermedikçe bilmez.
- Yalnızca ekrana ait olan da çizilir: düğmeler, tooltip, boyunca kaydırılan şerit.
- Piksel ya da PDF verir. Bir web sayfasının ve bir çizim programının aldığı SVG için bir şey yoktur.

Kütüphane bir grafiği çizgilerden, şekillerden ve sözlerden oluşan bir listeden çizer. Ekran, PNG, SVG ve PDF aynı
listeden yapılır; bu yüzden dosya, grafiğin okuyanın önündeki hâlidir.

:::sketch chart-export
:::

## 2. Düğme {#the-button}

Bir grafiğe dışa aktarma düğmesini `export` verir. `export` verilmeyen grafikte düğme yoktur.

```swift
struct RevenueChart: View {
    @Environment(\.pantrixFileSaver) private var saver
    let months: [Month]

    var body: some View {
        PantrixLineChart(
            data: months,
            x: { $0.name },
            values: [PantrixChartValue("revenue", String(localized: "Gelir")) { $0.revenue }],
            export: PantrixChartExport(fileName: "revenue") { file in
                Task { await saver?.save(PantrixFile(name: file.name, data: file.data, mimeType: file.mimeType)) }
            },
            accessibilityLabel: String(localized: "Aylara göre gelir"),
            tagKey: "revenue"
        )
    }
}
```

Okuyan düğmeye basar ve bir tür seçer. Grafik dosyayı yapar ve closure'a verir. Onu ne kaydeder ne paylaşır: bu, 7.
bölümdeki gibi, uygulamanın işidir.

:::table
| Parametre | Ne söyler | Verilmezse |
| :--- | :--- | :--- |
| `formats` | Aralarından seçilen türler, sıralarıyla. Tek tür verilirse seçim açılmaz: basınca o dosya yapılır | PNG, SVG ve PDF |
| `fileName` | Dosyanın uzantısız adı | `"chart"` |
| `scale` | Bir PNG'nin, grafiğin her puntosu için pikseli | `2` |
| `background` | Resmin üstünde durduğu zemin. `.clear` altına bir şey koymaz | Temanın `background`'u |
| `padding` | Grafiğin her yanındaki boşluk, punto olarak | `12` |
| `onExport` | Biten `PantrixChartExportFile`'ı alır: `name`, `mimeType`, `format`, `data` | Verilmesi zorunludur |
:::

### 2.1. Hangi grafiklerde var

- `PantrixCharts`'ın yirmi grafiği de onu `export` parametresiyle alır.
- `PantrixProgressCircle`, `PantrixComponents`'tedir; düğmesini `PantrixCharts`'tan, ardına yazılan bir çağrıyla alır:

```swift
PantrixProgressCircle(value: 62, accessibilityLabel: String(localized: "Depolama"), tagKey: "storage")
    .exporting(PantrixChartExport(fileName: "storage") { file = $0 })
```

### 2.2. Düğme nerede durur

Düğme grafiğin üstündeki bir satırda, satırların bittiği yanda durur; yakınlaştırma düğmeleri varsa onların yanındadır.

- Yüksekliği verilmeyen büyük bir grafik bu satır kadar uzar. Sabit yükseklikli bir çerçevedeki grafik çerçevesini
  korur, çizim alanı satır kadar alçalır.
- Küçük bir grafik, yani bir sparkline, bir ölçek, bir durum izleyici ya da bir halka boyutunu korur; satır üstüne
  eklenir.

## 3. Dosyada ne var {#what-is-in-the-file}

Dosya grafiği, düğmeye basıldığı anda ekranda durduğu gibi gösterir.

:::table
| Dosyada olan | Dosyada olmayan |
| :--- | :--- |
| Çizim alanı, eksenleri, işaretleri ve etiketleri | Gösterilen yer ve tooltip |
| Lejant; ekranda nerede olursa olsun hep çizim alanının **altında** | Grafiğin kendi düğmeleri |
| Bir ısı haritasının, ve varsa bir ağaç haritasının renk ölçeği, çizim alanının altında | Gezginin şeridi |
| Yakınlaştırılmış bir grafiğin görünen kısmı | O kısmın dışındaki yerler |
| Okuyanın gizlediği bir serinin yalnızca adı, lejantta soluk | O serinin çizgileri ya da çubukları |
| Bir göstergenin ortasına kendisinin yazdığı değer | Uygulamanın kendi görünümleri: bir pastanın ya da göstergenin `center`'ı, bir halkanın ortası, bir huninin `stageHead`'i ve `stageFoot`'u |
| Ekranda varsa, serileri renksiz ayıran desenler | Bir durum izleyicinin altındaki satır |
:::

- **Hareket.** Hâlâ yerine gelmekte olan bir grafik, geldiğindeki hâliyle dışa aktarılır.
- **Değer yoksa.** Dosya okuyanın dilinde "Veri yok" der. Uygulamanın bunun için verdiği `empty` yalnızca ekrandadır.
- **Başlık** grafiğin parçası değildir. Dosyanın ne gösterdiğini söylemesi gerekiyorsa bunu `fileName`'de ve yanındaki
  metinde söyle.

## 4. Üç tür {#the-three-kinds}

:::table
| Tür | Nedir | Sözleri | Neye uygun |
| :--- | :--- | :--- | :--- |
| PNG | Pikseller, `scale` kadar keskin | Ekrandaki gibi | Bir mesaj, bir belge, resim gösteren her şey |
| SVG | Çizgiler ve şekiller, her boyutta keskin | Metin, dosyayı açanın serifsiz bir yazı tipiyle | Bir web sayfası, bir çizim programı |
| PDF | Çizgilerden ve şekillerden tek bir sayfa, her boyutta keskin | Metin, uygulamanın kendi yazı tipiyle; yazı tipi dosyanın içindedir | Yazdırmak, bir rapor |
:::

SVG uygulamanın yazı tipini taşımaz. Başka bir yazı tipinin harfleri daha geniş ya da daha dardır; bu yüzden her metin
satırı ekranda kapladığı yerin ortasında durur. Bir eksenin yanındaki sayı eksene biraz daha yakın ya da uzak düşebilir.
Sözlerin tam uygulamadaki gibi görünmesi gereken yerde PNG ya da PDF öner:

```swift
PantrixChartExport(formats: [.pdf, .png], fileName: "revenue") { file = $0 }
```

## 5. Boyutu {#the-size}

Resim, ekrandaki çizim alanı kadardır; altında lejant, hepsinin çevresinde `padding` vardır.

- **Bir PNG'nin pikselleri** bu boyutun `scale` katıdır. 360 puntoluk bir çizim alanı her zamanki 12'lik `padding` ile
  384 punto genişliğindedir: `scale: 2` ile 768, `scale: 3` ile 1152 piksel.
- **SVG ve PDF** punto olarak bu boyuttadır ve kayıpsız her boyutta çizilir. `scale` onlara dokunmaz.
- **Dar ekran dar dosya verir.** Aynı grafik iPad'den ya da yan çevrilen bir iPhone'dan daha geniş çıkar.
- **Okuyanın yazı boyutu** da dosyadadır. Büyük yazıyla okuyan biri büyük yazılı bir dosya alır.
- **Çizim alanının yanındaki lejant** dosyada altına iner; bu yüzden dosya ekrandaki grafikten dardır.

`scale` bir PNG'yi keskinleştirir, yerleşimini büyütmez: aynı sayıda etiket için daha çok piksel verir. Daha çok etikete
yer olan bir dosya için grafiği daha büyük göster: kendi sayfasında ya da pencere kadar geniş bir sheet'te.

## 6. Renkler, açık ve koyu {#colours-light-and-dark}

Dosya ekranın renklerindedir. Koyu temada zemin koyu, sözler açıktır; bu bir mesaj için doğru, kâğıt için yanlıştır.

Bunun için `background: .white` vermek yetmez. Yalnızca zemini değiştirir, koyu temanın açık renkli sözleri de onun
üstünde okunmaz. Grafiği bunun yerine açık bir temaya koy; zemin, sözler ve serilerin hepsi ona uyar:

```swift
struct PrintPreview: View {
    let months: [Month]
    let onExport: (PantrixChartExportFile) -> Void

    var body: some View {
        PantrixTheme(darkTheme: false) {
            PantrixCard {
                PantrixLineChart(
                    data: months,
                    x: { $0.name },
                    values: [PantrixChartValue("revenue", String(localized: "Gelir")) { $0.revenue }],
                    export: PantrixChartExport(formats: [.pdf], fileName: "revenue", onExport: onExport),
                    tagKey: "print"
                )
            }
        }
    }
}
```

Grafik ekranda da açık renktedir; okuyan böylece ne alacağını görür. Başka bir temanın içindeki tema, kendisine
verilmeyen her şeyi çevresindekinden alır: yazı, sıklık ve dil aynı kalır.

`background: .clear` zemini çizmez; rengi henüz bilinmeyen bir şeyin üstüne konacak bir dosya içindir. Sözleri yine
temanındır: açık renkli olanlar koyu bir sayfa ister. PNG'de ve SVG'de altlarında ne varsa görünür.

Siyah beyaz bir baskı için `PantrixChartStyle(patterns: true)` serileri dokularla ve kesik çizgilerle ayırır. Ekranda
nasıllarsa dosyada da öyledirler.

## 7. Kaydetmek ya da paylaşmak {#saving-it-or-sharing-it}

### 7.1. Kaydetmek

Ortamın kaydedicisi, 2. bölümdeki gibi, iOS'un dosya kaydetme penceresini açar. Ne döndürdüğü
[dosyalar rehberinde](/docs/guides/files).

### 7.2. Paylaşmak

iOS'un paylaşım sayfası bir dosyayı adresiyle alır. Dosyayı geçici klasöre yaz ve bir `ShareLink` ile sun:

```swift
struct SharedChart: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var url: URL?
    let months: [Month]

    var body: some View {
        PantrixBarChart(
            data: months,
            x: { $0.name },
            values: [PantrixChartValue("orders", String(localized: "Siparişler")) { $0.orders }],
            export: PantrixChartExport(formats: [.png], fileName: "orders", scale: 3) { file in
                let place = URL.temporaryDirectory.appending(path: file.name)
                do {
                    try file.data.write(to: place)
                    url = place
                } catch {
                    url = nil
                }
            },
            tagKey: "orders"
        )
        if let url {
            ShareLink(item: url) {
                PantrixText(String(localized: "Resmi paylaş"), color: theme.colors.primary.color)
            }
        }
    }
}
```

Bunun üstüne daha fazlası [paylaşma rehberinde](/docs/guides/sharing).

### 7.3. Göstermek, kopyalamak, göndermek

`data` dosyanın tamamıdır; uygulama onunla ne yaparsa yapsın:

```swift
import UIKit
import UniformTypeIdentifiers

// Yeniden göstermek: bir PNG, grafikten daha büyük olmadan.
let picture = UIImage(data: file.data, scale: 3)

// Panoda, bir mesajın ya da bir notun aldığı bir resim olarak.
UIPasteboard.general.setData(file.data, forPasteboardType: UTType.png.identifier)

// Bir SVG, UTF-8 ile yazılmış metindir.
let svg = String(decoding: file.data, as: UTF8.self)
```

`UIImage(data:scale:)`'in `scale`'i dışa aktarmaya verilenin aynısıdır. Verilmezse resim ekranda üç kat büyük durur.

## 8. Basmadan dosya {#a-file-without-a-press}

Kütüphanede dosyayı koddan yapan bir çağrı yoktur. Dosya, ekrandaki bir grafikten, orada sahip olduğu boyutta ve
okuyanın basışıyla yapılır. Bu yüzden gece yazılan bir rapor ya da bir widget'ın resmi `export`'tan istenemez.

Uygulamanın koddan belirlediği, dosyada ne olacağıdır. Bir grafiğin `state`'i hangi kısmın göründüğünü ve hangi
serilerin gizli olduğunu söyler, dosya da ona uyar:

```swift
struct LastQuarter: View {
    @State private var state = PantrixChartState()
    let months: [Month]
    let onExport: (PantrixChartExportFile) -> Void

    var body: some View {
        PantrixLineChart(
            data: months,
            x: { $0.name },
            values: [PantrixChartValue("revenue", String(localized: "Gelir")) { $0.revenue }],
            zoom: PantrixChartZoom(),
            export: PantrixChartExport(fileName: "last-quarter", onExport: onExport),
            state: state,
            tagKey: "last_quarter"
        )
        .onAppear { state.zoom(to: 0.75...1) }
    }
}
```

## 9. Tuzaklar {#pitfalls}

- **Dosya ana iş parçacığında yapılır**, düğmeye basıldığı anda. Birkaç düzine yeri olan bir grafik hemen biter. On
  binlerce noktalı bir çizgi ekrandaki gibi önce seyreltilir; `decimation` olmadan her nokta SVG'ye ve PDF'e girer,
  dosya da o kadar büyür.
- **Koyu temadan beyaz kâğıt.** 6. bölüm: `background` tek başına bunu yapmaz.
- **Eğik çizgili ya da tarihli bir ad.** `fileName` dosyanın adına olduğu gibi girer. `revenue 10/2026` değil,
  `revenue-2026-10` yaz.
- **Uzantıyı iki kez yazmak.** `fileName: "revenue.png"`, `revenue.png.png` verir.
- **Kimsenin adını bilmediği bir grafik.** `accessibilityLabel` bir ekran okuyucu içindir ve dosyaya girmez. Resmi alan
  kişiye yanında bir açıklama gerekir.

## 10. Otomasyon, olaylar ve sınama {#automation-events-and-testing}

- Düğmenin otomasyon etiketi, grafiğinkinin ardına gelen `.Export`'tur: `Chart_revenue.Export`,
  `PieChart_sources.Export`. Seçimin satırları `.Export_png`, `.Export_svg` ve `.Export_pdf`'tir.
- VoiceOver düğmeyi okuyanın dilinde "Dışa aktar" diye okur. Söz, temanın sözlerindeki `exportChart`'tır.
- Her dosya analitiğe grafiğin `export` eylemi olarak, `format`'ıyla bildirilir. Adı ve içeriği bildirilmez.

Uygulamanın dosyayla ne yaptığı grafiksiz sınanır, çünkü bir dosya elle yapılabilir:

```swift
import Testing

/// Dosya, uygulamanın kaydedicisinin aldığı biçimde.
func kept(_ file: PantrixChartExportFile) -> PantrixFile {
    PantrixFile(name: file.name, data: file.data, mimeType: file.mimeType)
}

struct ExportTests {
    @Test func `the file keeps its name and its kind`() {
        let svg = PantrixChartExportFile(
            name: "revenue.svg",
            mimeType: "image/svg+xml",
            format: .svg,
            data: Data("<svg/>".utf8)
        )
        #expect(kept(svg).name == "revenue.svg")
        #expect(kept(svg).mimeType == "image/svg+xml")
    }
}
```

Bütün yolu sınayan bir test ekranı `PantrixTestTheme` içinde bir `PantrixTestFileSaver` ile gösterir, düğmeye otomasyon
etiketiyle basar ve kaydedicinin `files`'ına bakar. `formats`'ta tek tür varsa tek basış yeter. Bir testin bir ekranı
nasıl gösterdiği [test rehberinde](/docs/guides/testing).

## 11. Bunu ne tutuyor {#verification}

:::table
| Ne | Nerede |
| :--- | :--- |
| Üç tür için tek bir çizim, bir PNG'nin piksel boyutu, zemin, çizim alanının altındaki lejant, kurallı bir SVG | `ChartDrawingTests` |
| Düğme, tek türlü bir dosya, adı, türü ve sözleri, bir halkanın düğmesi | `ChartViewTests` |
| Düğmenin birkaç tür grafiğin üstündeki görünüşü | `ChartZoomScene` ile `ChartExportKindsScene`; resimlerini `ScreenshotTests` karşılaştırır |
:::

Hiçbir test bir PDF'i ya da SVG'yi başka bir programda açmaz, hiçbiri de yazdırmaz.

Demo'da dışa aktarma örneği olan her grafik sayfası, yaptığı dosyayı adıyla, türüyle ve boyutuyla, bir PNG'nin resmini
ve kaydeden bir düğmeyi gösterir. "Chart" sayfasında ayrıca yakınlaştırılmış bir grafiğin, puntosuna üç pikselle, tek
türlü örneği vardır.
