---
title: Pano
description: Bu rehber bir uygulamadan kopyalamayı ve ona yapıştırmayı anlatır: bağlantı kopyalayan bir düğme, yapıştırılan bir kod, panoda kalmaması gereken bir parola. Her biri için kütüphanenin ne verdiğini, iOS'un kişiden ne zaman izin istediğini ve bunların nasıl sınandığını söyler.
---

## 1. Sorun {#problem}

iOS'ta bir metni kopyalamak tek satırdır: `UIPasteboard.general.string = text`. Asıl iş o satırın çevresindedir:

- Bir uygulama kopyalayınca iOS bir şey söylemez. Kişiye uygulamanın kendisi söylemelidir, hem ekranda hem VoiceOver'a.
- Bir uygulama başka bir uygulamanın kopyaladığını okuyunca iOS önce kişiye sorar. Soru uygulamanın işinin ortasında
  çıkar ve kişi hayır diyebilir.
- Panodaki bir metin, başka bir şey kopyalanana kadar orada kalır ve kişinin yakındaki öteki cihazlarına da gider. Bir
  parola için bu yanlıştır.
- Düğmeye basan bir test cihazın kendi panosuna yazar, sonraki test de onu orada bulur.
- Kendi kopyalama düğmesi olan bir bileşen, uygulamanın kalanıyla aynı panoyu kullanmalıdır.

:::sketch clipboard
:::

## 2. Kütüphanenin verdiği {#what-the-library-gives}

Hepsi `PantrixFoundation`'dadır:

:::table
| Ad | Ne yapar |
| :--- | :--- |
| `@Environment(\.pantrixClipboard)` | Ekranın panosu: bir test ya da uygulama başkasını vermedikçe cihazınki |
| `copyText(_:)` | Panoya bir metin koyar ve metnin varıp varmadığını döndürür |
| `readText()` | Panodaki metni döndürür, metin yoksa `nil` |
| `traits` | Panonun neler yapabildiği, bir `PantrixClipboardTraits`: `writable`, `readable`, `announcedBySystem` |
| `PantrixSystemClipboard` | Cihazın kendi panosu, `UIPasteboard.general` üstünde |
| `PantrixClipboard` | Uygulamanın kendi panosu için protokol |
| `onPaste(enabled:perform:)` | Odak görünümde ya da içindeki bir şeydeyken klavyenin `⌘V`'sini duyar |
:::

`PantrixClipboard` düz metin içindir. Resimler, bağlantılar ve dosyalar doğrudan `UIPasteboard`'a gider: 7. bölüm.

## 3. Bir metni kopyalamak ve bunu söylemek {#copying-a-text-and-saying-so}

```swift
struct CopyLinkButton: View {
    @Environment(\.pantrixClipboard) private var clipboard
    @Environment(\.pantrixSnackbars) private var snackbars
    let link: String

    var body: some View {
        PantrixButton(String(localized: "Bağlantıyı kopyala"), tagKey: "copy_link") {
            Task {
                let isCopied = await clipboard.copyText(link)
                if isCopied, clipboard.traits.announcedBySystem { return }
                await snackbars?.show(
                    isCopied ? String(localized: "Bağlantı kopyalandı") : String(localized: "Bağlantı kopyalanamadı"),
                    tone: isCopied ? .success : .danger
                )
            }
        }
    }
}
```

- **Cevabı bekle.** Düğme kendisine basıldığını değil, ne olduğunu söyler. Cihazın panosu her zaman `true` der;
  uygulamanın ya da bir testin verdiği pano `false` diyebilir.
- **iOS'ta söyle.** Cihazın panosunda `announcedBySystem` `false`'tur, çünkü iOS kopyalamadan sonra bir şey göstermez.
  Bunu sormak tek satırdır; kişiye kendisi haber veren bir pano olursa aynı şey iki kez söylenmez.
- **Bir kez söyle.** Snackbar hem gösterilir hem VoiceOver'la okunur. Yanında uygulamanın ayrı bir duyurusu gerekmez.
  `pantrixSnackbars`, `snackbars`'ı verilmiş bir `PantrixScaffold`'un içinde vardır.
- **Neyin kopyalandığını söyle.** Kopyalanacak birkaç şeyi olan bir ekranda "Bağlantı kopyalandı", "Kopyalandı"dan çok
  şey söyler.

## 4. Kütüphanenin kendi bileşenlerinden kopyalamak {#copying-from-the-library-s-own-components}

`PantrixCodeBlock` ile `PantrixJsonView`'un bir kopyalama düğmesi vardır. Düğme, ne kadarı görünüyor olursa olsun kodun
ya da belgenin tamamını kopyalar ve ortamın panosuna yazar.

```swift
PantrixCodeBlock(
    "swift package resolve",
    language: "Shell",
    tagKey: "install",
    onCopy: { isCopied in
        if !isCopied { problem = String(localized: "Komut kopyalanamadı") }
    }
)
```

- Kopyalamadan sonra düğme iki saniye onay işareti gösterir, VoiceOver da okuyanın dilinde "Kopyalandı" der. Uygulamanın
  ekleyeceği bir şey yoktur. Kopyalama başarısız olursa düğme bir şey göstermez: `onCopy` uygulamaya söyler, uygulama da
  kişiye.
- `copyable: false` düğmeyi kaldırır.
- Düğmenin otomasyon etiketi `CodeBlock_<tagKey>.Button_copy` ya da `JsonView_<tagKey>.Button_copy`'dir. Her basış
  analitiğe `copy` eylemi olarak, kopyalanıp kopyalanmadığıyla (`copied`) bildirilir. Metnin kendisi bildirilmez.

Bir metin, üstüne uzun basılınca iOS'un kendi menüsüyle de kopyalanabilir: `selectable: true` verilen bir `PantrixText`,
ve `selectable: false` verilmedikçe bir kod bloğunun, bir JSON görünümünün ya da bir `PantrixDiffView`'un satırı. O menü
sistemindir. Ortamın panosuna değil cihazınkine yazar ve uygulamaya haber vermez.

## 5. Yapıştırmak {#pasting}

### 5.1. iOS ne zaman sorar

iOS 16'dan beri sistem, bir uygulama **başka** bir uygulamanın kopyaladığını okumadan önce kişiye sorar; kişi
yapıştırmak istediğini kendisi gösterdiyse sormaz. Kişi Ayarlar'da her uygulama için hep sorulmasını, hep reddedilmesini
ya da hep izin verilmesini de seçebilir.

:::table
| Metin nasıl okunuyor | iOS sorar mı |
| :--- | :--- |
| Kişi bir metin alanına, `PantrixTextField` de olabilir, iOS'un menüsüyle ya da `⌘V` ile yapıştırır | Hayır |
| Kişi SwiftUI'ın kendi `PasteButton`'ına basar | Hayır |
| Kişi `⌘V`'ye basar ve `onPaste` duyar | Apple'ın belgesi `⌘V`'yi kişinin yapıştırma isteği sayar, iOS bunun için sormaz |
| Uygulamanın bir düğmesi `readText()` çağırır | Evet, metin başka bir uygulamadan geliyorsa |
| Uygulama bir ekran açılırken `readText()`'i kendiliğinden çağırır | Evet, ve kişi bunun nedenini bilmez |
:::

Kişi izin vermezse `readText()`, boş bir panoda olduğu gibi `nil` döndürür. İkisine aynı davran: "Yapıştırılacak bir
metin yoktu" her ikisinde de doğrudur.

Bu yüzden panoyu yalnızca bir basıştan sonra oku; metnin başka bir uygulamadan gelmesinin beklendiği yerde kişiye bir
metin alanı ya da bir `PasteButton` ver. Bu uygulamanın kendi kopyaladığı metin sorulmadan okunur.

### 5.2. Sordurmayan bir düğme

`PasteButton`'ı iOS çizer; sistem, kişinin ona gerçekten bastığını böyle bilir:

```swift
PasteButton(payloadType: String.self) { texts in
    code = texts.first ?? ""
}
.buttonBorderShape(.capsule)
.tint(theme.colors.primary.color)
```

- Sözü ve ikonu sistemindir, cihazın dilindedir. Rengi, şekli ve `labelStyle(_:)`'ı uygulama verir.
- Panoda aldığı türden bir şey yokken iOS onu devre dışı bırakır.
- `pantrixClipboard`'ı değil cihazın panosunu okur. Bir test metnini ona başka yoldan verir: 9. bölüm.

### 5.3. Uygulamanın kendi düğmesi

Sistemin görünüşünün uymadığı yerde bir `PantrixButton` panoyu `readText()` ile okur, iOS da sorar:

```swift
struct PasteCodeButton: View {
    @Environment(\.pantrixClipboard) private var clipboard
    @Binding var code: String

    var body: some View {
        PantrixButton(String(localized: "Kodu yapıştır"), variant: .outline, tagKey: "paste_code") {
            Task {
                if let text = await clipboard.readText() { code = text }
            }
        }
        .disabled(!clipboard.traits.readable)
    }
}
```

`readable`, bu panonun hiç okunup okunamayacağını söyler, üstünde bir şey olup olmadığını değil. Bunu sordurmadan
öğrenmek için iOS'a orada ne tür bir şey olduğu sorulur: `UIPasteboard.general.hasStrings`, `hasURLs` ve `hasImages`
içeriği okumaz, bu yüzden kişiye soru çıkmaz.

### 5.4. Klavyeyle yapıştırmak, metin alanı olmayan yerde

`onPaste`, yapıştırılanı alan ama metin alanı olmayan bir görünüm içindir: bir çizim tahtası, bir dosya listesi, bir
tuval.

```swift
struct PasteZone: View {
    @FocusState private var isFocused: Bool
    @State private var pasted = ""

    var body: some View {
        PantrixCard(variant: .outlined, tagKey: "paste_zone") {
            PantrixText(pasted.isEmpty ? String(localized: "Bas, sonra ⌘V") : pasted)
        }
        .focusable()
        .focused($isFocused)
        .onPaste { pasted = $0 }
        .onTapGesture { isFocused = true }
    }
}
```

- Tuş, odağı taşıyan görünüme ve onu saran görünümlere gider. Dokunmak bir karta odağı vermez: örnekte odağı veren kodun
  kendisidir.
- Odağın çevresindeki iki `onPaste`'ten metni içteki alır. `enabled: false` verilen, metni dıştakine bırakır.
- Panoda metin yokken çağrılmaz.
- Yalnızca bir klavyenin `⌘V`'sini duyar. Klavyesi olmayan bir telefonda kişiye bir düğme de gerekir.
- `readText()` üstünden okur, bu yüzden ortamın panosuyla, bir testinkiyle de çalışır.

iOS 27'den başlayarak SwiftUI'da `onPasteCommand(of:perform:)` ve `pasteDestination(for:action:)` vardır; resim ve dosya
da alırlar. `onPaste` iOS 18'den beri çalışır ve düz metin verir.

## 6. Parolalar ve kodlar {#passwords-and-codes}

Cihazın panosunda `copyText(_:)` metni oraya süresiz koyar, iOS da onu kişinin yakındaki öteki cihazlarına taşır. Bir
parola, bir kurtarma kodu ya da bir kart numarası için, ekranın onu gösteren bölümüne kendi panosunu ver; bu pano metni
bu cihazda tutar ve bir süre sonra kaldırır:

```swift
import UIKit

/// Bir metni yalnızca bu cihazın panosuna, iki dakikalığına koyar.
struct SecretClipboard: PantrixClipboard {
    static let seconds: TimeInterval = 120

    let traits = PantrixClipboardTraits()

    func copyText(_ text: String) async -> Bool {
        UIPasteboard.general.setItems(
            [[UIPasteboard.typeAutomatic: text]],
            options: [.localOnly: true, .expirationDate: Date.now.addingTimeInterval(Self.seconds)]
        )
        return true
    }

    func readText() async -> String? { UIPasteboard.general.string }
}
```

- `.localOnly` metni kişinin öteki cihazlarına göndermez.
- `.expirationDate` ile iOS metni o saatte kaldırır, uygulama çalışsa da çalışmasa da. Uygulamanın kendi zamanlayıcısı
  uygulamayla birlikte dururdu.

Bu pano, gereken bölüme verilir. İçindeki bileşenler de ona kopyalar; burada bir kod bloğunun düğmesi:

```swift
PantrixCodeBlock(recoveryCodes, title: String(localized: "Kurtarma kodları"), selectable: false, tagKey: "recovery")
    .environment(\.pantrixClipboard, SecretClipboard())
PantrixText(String(localized: "Burada kopyaladığın, iki dakika sonra panodan silinir."))
```

`selectable: false` burada önemlidir: iOS'un kendi menüsü bir satırı panoya süresiz koyardı (4. bölüm). Metnin
silineceğini kişiye söyle; yoksa bir şey bulamayan bir yapıştırma hata gibi görünür.

Bir parola alanına yapıştırmayı engelleme. Bir parola yöneticisinin buna ihtiyacı olabilir; `PantrixSecureTextField` de
her metin alanı gibi yapıştırılanı alır.

## 7. Metinden fazlası {#more-than-text}

Geri kalan her şey için uygulama `UIPasteboard`'ı kendisi çağırır:

:::table
| Ne | Kopyalamak | Yapıştırmak |
| :--- | :--- | :--- |
| Bir bağlantı | `UIPasteboard.general.url = link` | `PasteButton(payloadType: URL.self)` |
| Bir resim | `UIPasteboard.general.image = picture` | `PasteButton(supportedContentTypes: [.image])` |
| Birkaç biçimiyle tek bir şey | `setItems(_:options:)`, her tür için bir değer | Her uygulama bildiği biçimi alır |
:::

Bir nota metin, bir hesap tablosuna hücre olarak giden bir tablo, iki biçimi olan tek bir öğedir:

```swift
import UniformTypeIdentifiers

UIPasteboard.general.setItems([[
    UTType.utf8PlainText.identifier: report.text,
    UTType.commaSeparatedText.identifier: Data(report.csv.utf8)
]])
```

`PantrixClipboard`'ın metin için yaptığı gibi, böyle bir çağrıyı da uygulamanın kendi protokolünün arkasına koy; bir
test o zaman onun yerine geçebilir. Bir grafiğin resminin nasıl üretildiği
[grafik dışa aktarma rehberinde](/docs/guides/chart-export). Saklanacak bir dosyayı panoya koymaktansa bir pencereyle vermek
daha iyidir: [dosyalar rehberi](/docs/guides/files).

## 8. Tuzaklar {#pitfalls}

- **Ekran açılırken okumak.** Panoda bir kod var mı diye bakmak için uygulama panoyu her açılışta okur, kişiye de her
  açılışta soru çıkar. Bunun yerine `hasStrings`'e bak ve bir `PasteButton` göster.
- **"Kopyalandı"yı cevaptan önce göstermek.** Bunu `copyText(_:)` döndükten sonra söyle.
- **Tek kopyalamaya iki bildirim.** Kod bloğunun kopyalama düğmesi bunu zaten söyler. Başarılı bir kopyalama için
  `onCopy`'den gösterilen bir snackbar ikinci kez söylemiş olur.
- **Kişinin metnini analitiğe yazmak.** Bir şeyin kopyalandığını bildir, neyin kopyalandığını asla.
- **Düz metin için `UIPasteboard.general`'ı çağırmak.** Cihazda çalışır, ama yerine ne bir testin panosu ne de
  `SecretClipboard` geçebilir.

## 9. Sınamak {#testing}

`PantrixTesting`'de cihazın hiçbir şeyine dokunmayan bir pano vardır. `PantrixTestTheme` her ekrana böyle bir pano
verir; neyin kopyalandığına bakan bir test kendininkini verir:

```swift
let clipboard = PantrixTestClipboard()
let screen = PantrixTestTheme(clipboard: clipboard) { InviteScreen() }
```

Bir testin `screen`'i nasıl gösterdiği ve düğmeye nasıl bastığı [test rehberinde](/docs/guides/testing). Basıştan sonra
`clipboard.texts`'te kopyalanan bütün metinler, ilki başta olmak üzere, `clipboard.text`'te de sonuncusu vardır.

Görünümden ayrı tutulan mantık panoyu parametre olarak alır, testi de ekran istemez:

```swift
import Testing

/// Bir bağlantıyı kopyalar ve kişiye ne söyleneceğini verir.
@MainActor
func copyMessage(for link: String, to clipboard: any PantrixClipboard) async -> String {
    await clipboard.copyText(link)
        ? String(localized: "Bağlantı kopyalandı") : String(localized: "Bağlantı kopyalanamadı")
}

@MainActor
struct CopyTests {
    @Test func `a link is copied and told of`() async {
        let clipboard = PantrixTestClipboard()
        let message = await copyMessage(for: "https://example.com/invite/42", to: clipboard)
        #expect(clipboard.texts == ["https://example.com/invite/42"])
        #expect(message == String(localized: "Bağlantı kopyalandı"))
    }

    @Test func `a clipboard that takes nothing is told of too`() async {
        let closed = PantrixTestClipboard(traits: PantrixClipboardTraits(writable: false))
        let message = await copyMessage(for: "https://example.com/invite/42", to: closed)
        #expect(closed.texts.isEmpty)
        #expect(message == String(localized: "Bağlantı kopyalanamadı"))
    }
}
```

- **Yapıştırmak.** `clipboard.putText("4821")` oraya, başka bir uygulamanın yapacağı gibi bir metin koyar. `readText()`
  ve `onPaste` onu sonra ekrana verir.
- **`PasteButton`.** Cihazın panosunu okur; testin panosu ona ulaşmaz. Metinle ne yaptığını bir fonksiyonda tut ve o
  fonksiyonu sına.
- **UI testleri.** Kendi uygulamalarında koşarlar. Cihazın panosuna koydukları, başka bir uygulamanın metnidir; sınanan
  uygulama onu okumadan önce iOS sorar. Bunun yerine uygulamayı bir argümanla başlat ve ona kendi panosunu ver:

```swift
struct SampleClipboard: PantrixClipboard {
    let traits = PantrixClipboardTraits()

    func copyText(_ text: String) async -> Bool { true }

    func readText() async -> String? { "4821" }
}

@main
struct ShopApp: App {
    private var clipboard: any PantrixClipboard {
        ProcessInfo.processInfo.arguments.contains("-sample_clipboard") ? SampleClipboard() : PantrixSystemClipboard()
    }

    var body: some Scene {
        WindowGroup {
            PantrixTheme { ContentView() }
                .environment(\.pantrixClipboard, clipboard)
        }
    }
}
```

Bir önizlemeye panosunu veren de aynı satırdır.

## 10. Bunu ne tutuyor {#verification}

:::table
| Ne | Nerede |
| :--- | :--- |
| Test panosu: kopyalanan saklanır, kapalı olan ne alır ne verir, test teması onu ekrana verir | `TestingTests` |
| Bir kod bloğunun kopyalama düğmesi: kodun tamamı, cevap, olay, onay işaretinin adı | `DataTests` |
:::

Kütüphanenin hiçbir testi `onPaste` için `⌘V`'ye basmaz, başka bir uygulamanın metnini okumaz ve iOS'un sorusuna bakmaz:
bunlar sistemindir, elle denenir.

Demo'nun "Pano" sayfasında kopyalayan bir düğme, okuyan bir düğme, `⌘V`'yi duyan bir kart ve hiçbir şey almayan bir
panoya bağlı bir kod bloğu vardır. Sayfanın akışı `clipboard.yaml` bir metni bir basışla kopyalar, bir başkasıyla geri
okur.
