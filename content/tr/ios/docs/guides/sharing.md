---
title: Paylaşmak
description: Bu rehber bir uygulamadan ötekine bir şey vermeyi anlatır: bir mesaja giren bir bağlantı, bir nota giren bir adres, e-postayla gönderilen bir rapor. iOS'ta bunun için tek bir pencere vardır, paylaşım sayfası. Rehber kütüphanenin onu bir metin ve bir dosya için nasıl açtığını, sonrasında neyin bilindiğini, iPad'de nerede durduğunu ve bir testin bunu sayfa olmadan nasıl yaptığını söyler.
---

## 1. Sorun {#problem}

SwiftUI'da paylaşım sayfasını açan bir düğme vardır: `ShareLink`. Ekran çizilirken bilinen bir bağlantı için yeterlidir.
Üç şeyi açıkta bırakır:

- Kendi başına bir düğmedir. Koddan açılamaz: bağlantı sunucudan istendikten sonra, bir menünün satırından ya da bir
  `PantrixButton`'dan.
- Paylaşmanın nasıl bittiğini uygulamaya söylemez.
- Ona basan bir test sistemin sayfasını açar; sayfanın içeriği başka bir sürecin ve o cihazdaki uygulamalarındır.

Altında UIKit'in `UIActivityViewController`'ı vardır. İlk ikisini karşılar, ama üstünde duracağı bir görünüm
denetleyicisi, iPad'de de göstereceği bir yer ister. O yer verilmezse uygulama hatayla durur.

:::sketch sharing
:::

## 2. Kütüphanenin verdiği {#what-the-library-gives}

:::table
| Ad | Modül | Ne yapar |
| :--- | :--- | :--- |
| `@Environment(\.pantrixShareSheet)` | `PantrixFoundation` | Bir `PantrixTheme`'in içinde sistemin paylaşım sayfası; bir test ya da uygulama başkasını, ya da hiç olmaması için `nil` verebilir |
| `share(_:title:)` | `PantrixFoundation` | Bir metin için sayfayı gösterir ve nasıl bittiğini döndürür |
| `share(files:text:title:)` | `PantrixFoundation` | Aynısını dosyalar için, yanlarında bir metinle yapar |
| `PantrixShareResult` | `PantrixFoundation` | `.shared`, `.cancelled`, `.failed` |
| `PantrixShareSheet` | `PantrixFoundation` | Uygulamanın kendi sayfası için protokol |
| `PantrixTestShareSheet` | `PantrixTesting` | Paylaşılanı saklar, hiçbir şey açmaz |
:::

Bağlantı da bir metindir. Dosyalar 5. bölümde.

## 3. Bir metni ya da bağlantıyı paylaşmak {#sharing-a-text-or-a-link}

```swift
struct ShareOrderButton: View {
    @Environment(\.pantrixShareSheet) private var sheet
    @Environment(\.pantrixSnackbars) private var snackbars
    let order: Order

    var body: some View {
        PantrixButton(String(localized: "Siparişi paylaş"), tagKey: "share_order") {
            Task {
                let title = String(localized: "Sipariş \(order.number)")
                if await sheet?.share(order.link, title: title) == .failed {
                    await snackbars?.show(String(localized: "Sipariş paylaşılamadı"), tone: .danger)
                }
            }
        }
    }
}
```

- **Metin**, seçilen uygulamanın aldığı şeydir. Bir cümle ile bağlantısı tek bir metindir: `"\(sentence)\n\(link)"`.
- **Başlık** bunun ne olduğunu söyler. Sayfa onu uygulamaların üstünde gösterir, bir e-posta da konusu yapar. Öteki
  uygulamalara gitmez; bu yüzden önemli bir şey yalnızca başlıkta durmamalıdır. `nil` verilirse sayfa metnin kendisini
  gösterir.
- **Çağrı bekler**, sayfa kapanana kadar. Daha önce yapılacak iş aynı `Task`'ın içindedir: bağlantı sunucudan istenir,
  sonra paylaşılır.

### 3.1. Sonuç ne söyler

:::table
| `PantrixShareResult` | Ne oldu | Ne söylenir |
| :--- | :--- | :--- |
| `.shared` | Kişi sayfada bir şey seçti ve o iş yapıldı | Çoğu zaman hiçbir şey |
| `.cancelled` | Kişi sayfayı kapattı | Hiçbir şey |
| `.failed` | Seçilen uygulama hata verdi, ya da sayfanın üstünde açılacağı bir pencere yok | Paylaşılamadığı |
:::

`.shared` "gönderildi" demek değildir. Kopyalamak da sayfadadır, metni bir notta saklamak da. Kişinin bunlardan
hangisini seçtiği uygulamaya söylenmez. "Davetin gönderildi" gibi bir mesaj, uygulamanın bildiğinden fazlasını söyler.

### 3.2. Sayfanın olmadığı yerde

Ortamdaki değer isteğe bağlıdır. Her `PantrixTheme`'in dışında `nil`'dir; uygulamanın ya da bir testin bilerek vermediği
yerde de öyle: bir mağazanın tezgâhında duran uygulamanın, adına mesaj göndereceği kimse yoktur. Orada da açılabilecek
bir ekran kopyalamayı önerir:

```swift
struct ShareOrCopy: View {
    @Environment(\.pantrixShareSheet) private var sheet
    @Environment(\.pantrixClipboard) private var clipboard
    let link: String

    var body: some View {
        if let sheet {
            PantrixButton(String(localized: "Başka bir uygulamayla gönder"), tagKey: "send_link") {
                Task { _ = await sheet.share(link, title: nil) }
            }
        } else {
            PantrixButton(String(localized: "Bağlantıyı kopyala"), variant: .outline, tagKey: "copy_link") {
                Task { _ = await clipboard.copyText(link) }
            }
        }
    }
}
```

Uygulamanın bir bölümünü saran `.environment(\.pantrixShareSheet, nil)` sayfayı orada kaldırır. Kopyalamadan sonra ne
söyleneceği [pano rehberinde](/docs/guides/clipboard).

## 4. iPad'de {#on-an-ipad}

iPhone'da sayfa alttan gelir. iPad'de iOS onu bir popover olarak gösterir, popover da bir yeri gösterir. Kütüphane onu
hangi düğmenin açtığını bilmez; bu yüzden popover'ı oksuz olarak **pencerenin ortasında** gösterir. Bunun için bir şey
vermek gerekmez, uygulama da `UIActivityViewController`'ın tek başına orada verdiği hatayla durmaz.

Bir çubuktaki düğmeden kişinin beklediği, popover'ın o düğmenin yanında açılmasıdır. Bunun önemli olduğu yerde
`ShareLink` kullan: iOS onun sayfasını düğmenin kendisinde açar.

```swift
ShareLink(item: order.link, subject: Text("Sipariş \(order.number)")) {
    PantrixText(String(localized: "Paylaş"), color: theme.colors.primary.color)
}
```

Bununla kaybedilen, 1. bölümdeki listedir: koddan açılamaz, nasıl bittiğini söylemez, bir test de onun yerine geçemez.

## 5. Bir dosyayı paylaşmak {#sharing-a-file}

```swift
struct SendReportButton: View {
    @Environment(\.pantrixShareSheet) private var sheet
    let report: Report

    var body: some View {
        if let sheet, sheet.takesFiles {
            PantrixButton(String(localized: "Raporu gönder"), tagKey: "send_report") {
                Task {
                    let file = PantrixFile(name: "Ekim Raporu.pdf", data: report.pdf())
                    _ = await sheet.share(files: [file], text: String(localized: "Ekim ayının raporu ekte."))
                }
            }
        }
    }
}
```

- **Bir `PantrixFile`** uygulamanın yaptığı ya da diskteki bir dosyadır: `PantrixFile(url: url)`. Öteki uygulama adını görür;
  bu yüzden adı, dosyayı alacak kişi için ver: `tmp-4821.pdf` değil, `Ekim Raporu.pdf`.
- **Yanındaki metin** ikisini de alan uygulamalar içindir. Her uygulama, nasıl yapıldıysa, dosyaları, metni ya da ikisini alır:
  önemli bir şey yalnızca metinde durmamalıdır.
- **`takesFiles`** sistemin sayfası için doğrudur. Uygulamanın kendi sayfası yalnızca metin alabilir ve bir dosyaya `.failed`
  diye cevap verir.
- **Bir kopya**, bellekteki bir dosyadan geçici klasörde yapılır. Kütüphane onu kimse almadıysa hemen, biri aldıysa bir gün
  sonra kaldırır: bir uygulama onu sayfa kapandıktan sonra da okuyabilir.

`ShareLink` bunu kütüphanenin bir düğmesi olmadan yapar; kişi ekrana yalnızca bakarken hiçbir şeyin yapılmaması gereken yerde
de o kullanılır.

**İstendiğinde yapılan bir dosya**, nasıl yazılacağını söyleyen bir türdür. Kişi ekrana yalnızca bakarken hiçbir şey
yapılmaz:

```swift
import CoreTransferable
import UniformTypeIdentifiers

struct ReportFile: Transferable {
    let report: Report

    static var transferRepresentation: some TransferRepresentation {
        FileRepresentation(exportedContentType: .pdf) { file in
            let url = URL.temporaryDirectory.appending(path: "Report.pdf")
            try file.report.pdf().write(to: url)
            return SentTransferredFile(url)
        }
    }
}
```

```swift
ShareLink(
    item: ReportFile(report: report),
    preview: SharePreview(String(localized: "Rapor"))
) {
    PantrixText(String(localized: "Raporu paylaş"), color: theme.colors.primary.color)
}
```

- `preview`, başlığın bir metin için yaptığı gibi, sayfanın uygulamaların üstünde gösterdiğidir.
- Bir dosyayı göndermek yerine saklamak için `pantrixFileSaver` bunun penceresini açar, nasıl bittiğini söyler ve
  testlerde yerine geçeni vardır: [dosyalar rehberi](/docs/guides/files).
- Bir grafik dosyasını kendisi yapar: [grafik dışa aktarma rehberi](/docs/guides/chart-export).

## 6. Tuzaklar {#pitfalls}

- **"Gönderildi" demek.** 3.1. bölüm: uygulama bunu bilmez.
- **Paylaşmaya ödül vermek.** `.shared` panoya kopyalanınca da gelir; bir şey kanıtlamaz.
- **Özel bağlantılar.** Paylaşılan şey uygulamadan geri dönmemek üzere çıkar. Bir hesabı açan bir bağlantının paylaşım
  sayfasında yeri yoktur; süresi biten ya da karşısındakine kim olduğunu soran bir adres paylaş.
- **Metni analitiğe yazmak.** `ShareLink` de sayfa da kendiliğinden bir şey bildirmez. Uygulama bir
  paylaşmayı bildiriyorsa olduğunu bildirir, metni asla.
- **Aynı anda ikinci bir sayfa.** Bağlantı istenirken düğmeyi devre dışı tut; yoksa iki basış iki sayfa açar.

## 7. Sınamak {#testing}

`PantrixTestTheme` her ekrana hiçbir şey açmayan bir sayfa verir. Neyin paylaşıldığına bakan bir test kendininkini
verir:

```swift
let sheet = PantrixTestShareSheet()
let screen = PantrixTestTheme(shareSheet: sheet) {
    ShareOrCopy(link: "https://example.com/orders/4821")
}
```

Düğmeye basıldıktan sonra `sheet.shared`'da her metin başlığıyla birlikte, ilki başta olmak üzere durur:

```swift
#expect(sheet.shared == [PantrixSharedText("https://example.com/orders/4821")])
```

Dosyalar `sheet.sharedFiles`'tadır: bir sayfanınkiler bir arada, metinleri ve başlıklarıyla. Bir
`PantrixTestShareSheet(takesFiles: false)` hiç dosya almayan bir sayfadır.

Bir testin `screen`'i nasıl gösterdiği ve düğmeye nasıl bastığı [test rehberinde](/docs/guides/testing). Öteki iki sonucu
test verir: `PantrixTestShareSheet(result: .cancelled)` sayfayı kapatan bir kişi gibi, `.failed` ise gösterilemeyen bir
sayfa gibi cevap verir.

- **Sayfası olmayan ekran**, test temasının içinde tek bir `.environment(\.pantrixShareSheet, nil)`'dir. Test temasının
  kendisi her zaman bir sayfa verir.
- **Bir UI testi** uygulamayı bir argümanla başlatır ve ona `PantrixTheme`'in dışından kendi sayfasını verir;
  [pano rehberi](/docs/guides/clipboard) bunu pano için gösterir. Sistemin sayfası o cihazın uygulamalarını sıralar; onu
  okuyan bir test bir sonraki cihazda düşer.
- **`ShareLink`**'in yerine geçen yoktur. Dosyasını yapan kodu ve bağlantının ekranda olduğunu sına.

Bir test ya da önizleme için uygulamanın kendi sayfası tek bir fonksiyondur. `takesFiles` ile söyleyip bir
`share(files:text:title:)` yazana kadar dosya almaz:

```swift
struct SilentShareSheet: PantrixShareSheet {
    func share(_ text: String, title: String?) async -> PantrixShareResult { .shared }
}
```

## 8. Bunu ne tutuyor {#verification}

`TestingTests`, test temasının sayfasını ekrana verdiğini, metnin ve başlığın ona ulaştığını tutar. `ShareSheetTests`
sistemin kendi sayfasını açar; dosyaların adlarıyla verildiğini ve kimsenin almadığı bir kopyanın kaldırıldığını tutar.
iPad'deki popover'ı ve seçilen uygulamanın yaptığı kütüphanenin hiçbir testinde yoktur: elle denenirler.

Demo bunu "Pano" sayfasında, "Başka bir uygulamaya göndermek" başlığında gösterir: bir bağlantıyı paylaşıp nasıl
bittiğini söyleyen bir düğme, ve düğme onun yerine kopyalasın diye sayfayı kaldıran bir anahtar. "Bir dosya göndermek"
uygulamanın yaptığı küçük bir tabloyu gönderir. Sayfanın akışı `clipboard.yaml`, sayfası olmayan düğmeye basar.
