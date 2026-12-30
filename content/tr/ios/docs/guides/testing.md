---
title: Bir ekranı test etmek
description: Bu rehber Pantrix'le yazılmış ekranları sınamayı anlatır: bir test bir düğmeyi her dilde nasıl bulur, bir ekran her koşuda nasıl aynı kalır, panonun, dosyaların ve saatin yerine ne konur, aynı etiketler uygulamanın içindeki bir teste, bir arayüz testine ve bir Maestro akışına nasıl yarar.
---

## 1. Sorun {#problem}

Bir SwiftUI ekranının testi, ekranda olmayan nedenlerle kırılır:

- Düğmeyi yazısından arar, yazı ise hem sözcükler değişince hem dil değişince değişir.
- Simülatör koyu temadadır, Türkçedir ya da yazıları büyütülmüştür; ekran dünkü ekran değildir.
- "Kopyala"ya basmak cihazın panosuna yazar, sonraki test onu okur. "Dosya seç"e basmak iOS'un bir penceresini açar, o
  da bir insanı bekler.
- Bir takvim bugünü işaretler. Test ekimde geçer, kasımda düşer.
- Bir görünümü uygulamanın içinde gösteren test boş bir erişilebilirlik ağacı bulur, basacak bir şey bulamaz.

:::sketch testing
:::

## 2. Kütüphanenin verdiği {#what-the-library-gives}

:::table
| Ne | Modül | Ne işe yarar |
| :--- | :--- | :--- |
| Her bileşende `tagKey`, `PantrixTestScope`, `pantrixTestTagOf(_:tagKey:scope:)` | Bileşenler, `PantrixFoundation` | Her dilde aynı kalan bir ad ve o adın kuralı |
| `PantrixTestTheme` | `PantrixTesting` | Her koşuda aynı olan bir tema |
| `PantrixTestClock` ve hizmetlerin öteki sahteleri, `PantrixRecordingAnalytics`, `PantrixRecordingHaptics` | `PantrixTesting` | Testin ayarladıkları ve okudukları |
| `PantrixFindings` üstünde `settled()` | `PantrixTesting` | Denetimlere vakit tanındıktan sonra tanılamanın bulduğu |
| `hasPantrixTag(_:tagKey:scope:)` | `PantrixTesting` | XCUITest sorgusu için bir koşul |
:::

Uygulamanın içinde, Swift Testing ile koşan bir test, ekranın ne yaptığını, ne söylediğini ve ne bildirdiğini birçok
dilde ve boyutta gösterir. Bir parmağın düğmeye ulaşıp ulaşmadığını göstermez. Onu dışarıdan basan bir test gösterir,
XCUITest ya da Maestro ile; klavye ve sistemin kendi pencereleri de ondadır. O daha yavaştır, bildirileni de okuyamaz.

## 3. Kurulum {#setting-up}

- **Host Application**'ı uygulama olan bir birim testi hedefi aç. Uygulamasız koşan bir testin sahnesi, dolayısıyla
  ekranı gösterecek bir penceresi yoktur. Uygulama her koşuda açılır, açılırken yükledikleri o zaman da yüklenir.
- `PantrixTesting` ürününü yalnızca test hedeflerine ekle. Uygulamanın kendisi onu hiç almaz.
- Test türlerine `@MainActor` yaz ya da hedefin varsayılan yalıtımını ana aktör yap: görünümler, bulgular ve saat
  dışındaki sahteler onundur.

## 4. Etiketler {#tags}

`tagKey` verilen bir bileşen, erişilebilirlik tanımlayıcısı olarak `Bileşen_anahtar` etiketini taşır. Bileşenin adı
`Pantrix`'siz yazılır, `PantrixTestScope` da başına bölümün adını koyar.

```swift
struct CheckoutForm: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var acceptsTerms = false
    let pay: () -> Void

    var body: some View {
        PantrixTestScope("Checkout") {
            VStack(alignment: .leading, spacing: theme.spacing.lg) {
                // Checkout.Checkbox_terms
                PantrixCheckbox(checked: $acceptsTerms, label: String(localized: "Koşulları kabul ediyorum"), tagKey: "terms")
                // Checkout.Button_pay
                PantrixButton(String(localized: "Öde"), tagKey: "pay") { pay() }
            }
        }
    }
}
```

- **Anahtarsız bileşenin etiketi yoktur.** Anahtarı olmayan kontrolleri `pantrix-lint` bulur:
  [lint rehberi](/docs/guides/lint). Forma bağlı bir alanın anahtarı, form alanının `id`'sidir.
- **Anahtar küçük harflerle ve rakamlarla yazılır.** Kalan her şey `_` olur ve 32 harften sonrası kesilir.
  `"Save draft"` ile `"save_draft"` anahtarları aynı etikettir. Anahtarları İngilizce yaz: `"Ödeme"`den `deme` kalır.
- **Bölümler birleşir.** İç içe iki bölümdeki düğme `Checkout.Payment.Button_pay` olur. Bölümün adı olduğu gibi yazılır.
- **Sayfa bir bölümdür.** `tagKey: "orders"` verilen bir `PantrixPageScaffold`'un içindekiler `orders.Button_save` diye
  etiketlenir. Bir sayfa yerini ötekine bırakırken ikisi bir an yan yana durur; düğmelerini bölümler ayırır.

Bir bileşenin parçasının, bileşeninkinin altında, bir noktadan sonra kendi etiketi vardır:

:::table
| Parça | Etiket |
| :--- | :--- |
| Bir segment düğmesinin seçeneği; anahtarı yoksa sıfırdan başlayan yeri | `SegmentButton_sort.Segment_newest`, `SegmentButton_sort.Segment_0` |
| Bir sekme, gezinme çubuğunun bir öğesi, bir sayfanın eylemi | `Tabs_orders.Tab_open`, `NavigationBar_main.Item_home`, `PageScaffold_orders.Action_export` |
| Bir tablonun satırı, satırın bir hücresi | `DataTable_guests.Row_Ada`, `DataTable_guests.Cell_Ada/city` |
| Bir takvimin günü | `DatePicker_arrival.Day_2026_10_24` |
| Bir grafiğin bir yeri, çizim alanının kendisi | `Chart_visits.Point_2`, `Chart_visits.Plot` |
:::

Bir tablonun satırı verinin kendi anahtarıyla, yazıldığı gibi adlanır: `Row_Ada`, `Row_ada` değil. Onu tanımlayıcının
bütünüyle ara. Öteki etiketleri test, bileşenlerin kendi işleviyle kurar:

```swift
let pay = pantrixTestTagOf("Button", tagKey: "pay", scope: "Checkout")
let express = pantrixTestTagOf("Segment", tagKey: "express", scope: "Checkout.SegmentButton_shipping")
#expect(pay == "Checkout.Button_pay")
#expect(express == "Checkout.SegmentButton_shipping.Segment_express")
```

Uygulamanın kendi görünümü etiketini nasıl alır, [erişilebilirlik ağacı rehberinde](/docs/guides/accessibility-tree).

## 5. Test teması {#the-test-theme}

`PantrixTestTheme` ekranın çevresine konur, uygulamanın kendi teması da istenirse onun içine. İçteki bir tema, kendisine
verilmeyen her şeyi dıştakinden alır.

:::table
| Parametre | Verilmezse | Neyi ayarlar |
| :--- | :--- | :--- |
| `dark` | `false` | Simülatör nasıl ayarlı olursa olsun açık ya da koyu tema |
| `locale` | `.english` | Bileşenlerin kendi sözleri ve satırın başladığı yan |
| `density` | `.comfortable` | Arayüzün ne kadar ferah olduğu |
| `dynamicTypeSize` | `.large` | Kişinin yazı boyutu |
| `window` | Ekranın çizildiği pencere | Ekrana içinde olduğu söylenen pencere: boyutu ve kat yerleri |
| `findings` | Bulgular günlüğe gider | Tanılamanın bulduklarını toplar |
| `analytics`, `haptics` | Kimse duymaz | Olayları ve titreşimleri alır |
| `clipboard`, `filePicker`, `fileSaver`, `shareSheet` | Temanın kendi sahteleri | 7. bölüm |
| `clock` | Cihazın saati | Ekranın okuduğu zaman: 8. bölüm |
:::

İçinde kütüphanenin hiçbir şeyi hareket etmez: bir dialog bir anda oradadır. Verilen dil bileşenlerindir. Uygulamanın
kendi metinleri, `String(localized: "Öde")`, koşunun dilindedir. Her şeyi etiketiyle bul, dilin önemi kalmaz. O sözleri
okuyan bir test dili test planında ya da `xcodebuild test -testLanguage en -testRegion US` ile söyler.

## 6. Uygulamanın içinde bir test {#a-test-inside-the-app}

Ekran bir pencerede gösterilir ve ona VoiceOver'ın bastığı gibi, erişilebilirlik ağacından basılır. SwiftUI bu ağacı
yalnızca bir ekran okuyucu ya da bir otomasyon aracı için kurar. Kütüphanenin kendi testleri böyle bir aracın açtığı,
Apple'ın herkese açmadığı bir anahtarı açar: [`HostedView.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Tests/Support/HostedView.swift). O dosyayı test
hedefine kopyala; analitik örneğinin testleri de onu alır. Hiçbir uygulama anahtarı yayımlamasın diye dosya
`PantrixTesting`'in parçası değildir. Bir iOS sürümü anahtarı kaldırabilir: o zaman `HostedView` daha başlarken hata
verir, sınadıkları arayüz testlerine kalır.

```swift
import PantrixTesting
import Testing

@MainActor
struct CheckoutTests {
    @Test func `paying is told, and nothing is wrong with the screen`() async throws {
        let analytics = PantrixRecordingAnalytics()
        let findings = PantrixFindings()
        let screen = try await HostedView {
            PantrixTestTheme(findings: findings, analytics: analytics) { CheckoutScreen() }
        }
        #expect(await findings.settled().isEmpty)
        try await screen.activate("Checkout.Button_pay")
        #expect(analytics.events(of: "Button").map(\.action) == ["click"])
        try await screen.settle { screen.elements.contains { $0.tag == "Text_receipt" } }
    }
}
```

:::table
| `HostedView`'un üyesi | Ne yapar |
| :--- | :--- |
| `elements`, `element(tagged:)` | Bir ekran okuyucunun bulacakları; her birinin `tag`'i, `label`'ı, `value`'su, `traits`'i ve `frame`'i vardır |
| `activate(_:)` | Etiketi taşıyan öğeye basar ve SwiftUI'ın çizmesini bekler |
| `settle()` | SwiftUI'ın değişeni çizmesini bekler: yazılan her metinden sonra, yoksa sonraki basış eski değeri bulur |
| `settle(until:)` | Bir şey doğru olana kadar bekler, en çok iki saniye: basıştan sonra bir `Task`'ın yaptığı için |
| `adjust(_:larger:)`, `act(_:on:)`, `escape()` | Bir kaydırıcının adımı, bir öğenin eylemlerinden biri, açılan bir şeyden çıkış |
| `fields`, `inputs` | Metin alanları, tek satırlık olanlar ve hepsi: `becomeFirstResponder()`, `insertText("ada@example.com")`, `settle()` |
| `resize(to:)` | Pencereye başka bir boyut verir |
:::

- **Kütüphanenin dialog'ları, menüleri ve sheet'leri** de `elements`'tedir. Ekranın üstünde, pencerede dururlar.
- **`activate` bir dokunuş değildir.** Üstünü başka bir şeyin örttüğü düğmeye de ulaşır. Parmağın ulaşıp ulaşmadığını
  bir arayüz testi gösterir.
- **Ekranı elinde tut.** Pencere, `screen`'in son kullanıldığı yerde gider. Test başka bir şeyle bitiyorsa son satırına
  `withExtendedLifetime(screen) {}` yaz.
- **Bir etiket bulunmuyorsa.** `pantrixTags(in: screen.elements.map(\.tag))` ekrandaki Pantrix etiketlerini sıralar.

## 7. Hizmetlerin sahteleri {#what-stands-in-for-the-services}

`PantrixTestTheme`'in içinde iOS'un hiçbir penceresi açılmaz, cihazın panosuna dokunulmaz. Test kendi sahtesini verip
okur:

:::table
| Sahte | Ne yapar | Test ne okur |
| :--- | :--- | :--- |
| `PantrixTestClipboard` | Kopyalananı tutar ve geri verir. `putText(_:)` başka bir uygulamanın kopyalamasıdır | `texts`, `text` |
| `PantrixTestFilePicker` | `files`'ından isteğe uyanları verir, tek dosya istenmişse birini | `requests` |
| `PantrixTestFileSaver`, `PantrixTestShareSheet` | Verileni tutar ve `result`'larıyla cevap verirler | `files`; `shared`, `sharedFiles` |
| `PantrixRecordingAnalytics`, `PantrixRecordingHaptics` | Her olayı ve her titreşimi tutarlar, titreşimi çalmazlar | `events`, `played` |
:::

```swift
let picker = PantrixTestFilePicker(files: [PantrixFile(name: "receipt.pdf", data: Data())])
let saver = PantrixTestFileSaver(result: .failed)
let screen = try await HostedView {
    PantrixTestTheme(filePicker: picker, fileSaver: saver) { ReceiptScreen() }
}
try await screen.activate("Button_attach")
try await screen.settle { !picker.requests.isEmpty }
```

Cihazda seyrek görülen cevapları sına: dosyası olmayan bir seçici, pencereyi kapatan kişidir. Ortamdaki pano yerine
`UIPasteboard.general`'i kendisi çağıran bir ekran, testte de cihazın panosuna yazar. Her biri için ayrı rehber var:
[pano](/docs/guides/clipboard), [dosyalar](/docs/guides/files), [paylaşma](/docs/guides/sharing), [analitik](/docs/guides/analytics).

## 8. Duran bir saat {#a-clock-that-stands-still}

Tarih gösteren bir ekrana bir saat verilir. Bu saat 24 Ekim 2026'nın öğlesinde durur:

```swift
let clock = PantrixTestClock(now: Date(timeIntervalSince1970: 1_792_843_200))
let screen = try await HostedView { PantrixTestTheme(clock: clock) { BookingScreen() } }
#expect(try screen.element(tagged: "Text_today").label == "2026-10-24")

clock.advance(by: 24 * 60 * 60)
NotificationCenter.default.post(name: UIApplication.significantTimeChangeNotification, object: nil)
try await screen.settle { screen.elements.contains { $0.label == "2026-10-25" } }
```

- Tarih seçicilerin bugünü, `PantrixToday` ve `@Environment(\.pantrixClock)` bu saati okur. `PantrixDate.today()` ile
  `Date()` cihazınkini okur: sınanacak bir ekranda bulunmasınlar.
- Saati ilerletmek tek başına bir şey çizdirmez. `PantrixToday` saate, iOS zamanın değiştiğini söyleyince yeniden bakar;
  buradaki bildirim bunu yapar.
- Bir fark verilmedikçe saat UTC'dedir; farkı `utcOffset: { _ in 3 * 60 * 60 }` verir. Bilgisayarınınkinden başka bir
  farkla da dene, yoksa saat dilimiyle ilgili bir yanlış görünmez. Gerisi [tarih ve saat rehberinde](/docs/guides/date-time).

## 9. Aynı ekran başka koşullarda {#the-same-screen-in-other-conditions}

Düzen açık temada, İngilizce ve orta boy yazıyla seyrek bozulur. Swift Testing bir testi bütün koşullarda koşturur:

```swift
@Test(arguments: [DynamicTypeSize.large, .accessibility3], [PantrixLocale.english, .arabic]) @MainActor
func `the button is on the screen`(typeSize: DynamicTypeSize, locale: PantrixLocale) async throws {
    let screen = try await HostedView {
        PantrixTestTheme(dark: true, locale: locale, dynamicTypeSize: typeSize) { CheckoutScreen() }
    }
    let button = try screen.element(tagged: "Checkout.Button_pay")
    #expect(CGRect(x: 0, y: 0, width: 402, height: 874).contains(button.frame))
}
```

- **Koyu tema.** `dark: true`. Bir preset'in üstüne kurulmuş uygulama teması koyulaşır, `colors`'ını kendisi söyleyen
  koyulaşmaz.
- **Sağdan sola.** `.arabic` bileşenlerin sözlerini ve yönü değiştirir. Yalnızca yönü
  `PantrixLocale("en", layoutDirection: .rightToLeft)` değiştirir.
- **Başka bir pencere.** `HostedView(size: CGSize(width: 1180, height: 820))` ekrana o yeri verir, tema da onu okur.
  `resize(to:)` yazılanın kalıp kalmadığını gösterir. Genişlikle birlikte yüksekliği de değiştir: bir sahnenin
  boyutlandırmadığı pencere, temasına yalnızca bunu haber verir.
- **Kat yeri.** `PantrixTestTheme(window:)` ekrana yer vermeden bir pencere söyler; bir boyutun söylemediği içindir.
  [Önizleme rehberi](/docs/guides/previews) kitap gibi açık tutulan bir pencere kurar.

## 10. Resimler {#pictures}

Resimleri karşılaştıran bir test bir rengi, bir gölgeyi, kesilen bir yazıyı bulur. Resmi `ImageRenderer` çizer:

```swift
@Test(arguments: [false, true]) @MainActor func `an order's card`(dark: Bool) throws {
    let phone = PantrixWindow(size: CGSize(width: 402, height: 874))
    let card = PantrixTestTheme(dark: dark, window: phone) { OrderCard() }.frame(width: 360)
    let picture = try #require(ImageRenderer(content: card).uiImage?.pngData())
    Attachment.record(picture, named: dark ? "OrderCardDark.png" : "OrderCard.png")
}
```

- **Pencereyi söyle.** `ImageRenderer`'ın penceresi yoktur; boyut bilmeyen bir ekran kendini dar pencereye göre dizer.
- **Metin alanları ve kaydırılan görünümler pencere ister.** Onlar UIKit'indir, `ImageRenderer` onları çizmez.
- **Günü sabitle,** görünüm bir tarih gösteriyorsa. Tek bir simülatörde ve tek bir iOS sürümünde kal.
- **Karşılaştırmayı bir araca bırak.** `PantrixTesting`'de karşılaştıran bir şey yoktur. Kütüphaneninki
  [`Picture.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Tests/Screenshots/Picture.swift), renkte 256 adımdan ikisine izin verir.

## 11. XCUITest ile arayüz testleri {#ui-tests-with-xcuitest}

Bir arayüz testi uygulamaya bir nesne veremez. İstediğini açılışın argümanlarıyla söyler; iOS onları kullanıcı
ayarlarının arasına koyar, uygulama da oradan okur: temasının çevresinde `.environment(\.pantrixClock, .ofTheLaunch)`.

```swift
extension PantrixClock {
    /// Cihazın saati ya da hata ayıklama derlemesinde açılışın söylediği yerde duran saat: `-now 2026-10-24T12:00:00Z`.
    static var ofTheLaunch: PantrixClock {
        #if DEBUG
            let given = UserDefaults.standard.string(forKey: "now")
            if let moment = given.flatMap({ try? Date($0, strategy: .iso8601) }) {
                return PantrixClock(now: { moment }, utcOffset: { _ in 0 })
            }
        #endif
        return .system
    }
}
```

Test aynı etiketleri bulur:

```swift
import PantrixTesting
import XCTest

@MainActor
final class CheckoutUITests: XCTestCase {
    func testPayingEndsAtTheReceipt() {
        let app = XCUIApplication()
        app.launchArguments = ["-now", "2026-10-24T12:00:00Z"]
        app.launch()
        let terms = hasPantrixTag("Checkbox", tagKey: "terms", scope: "Checkout")
        app.descendants(matching: .any).matching(terms).firstMatch.tap()
        app.buttons["Checkout.Button_pay"].tap()
        XCTAssertTrue(app.staticTexts["Text_receipt"].waitForExistence(timeout: 5), app.debugDescription)
    }
}
```

- **Türü ne olursa olsun.** `descendants(matching: .any)` bir bileşeni, XCUITest onu ne sayarsa saysın bulur. `tagKey`
  verilmeyen koşul, o bölümde o türden bütün bileşenleri bulur.
- **Animasyonları beklemek.** Bir süreyi değil, geleni bekle: `waitForExistence(timeout:)`,
  `waitForNonExistence(timeout:)` ya da bir yazıya bakan `XCTNSPredicateExpectation` ile. Böyle bir açılışta temasına
  `PantrixMotion(reduceMotion: true)` verilen bir uygulamada kütüphanenin bekletecek bir hareketi kalmaz. iOS'un kendi
  hareketleri sürer, bir snackbar da her zamanki kadar durur.
- **Başka koşullar.** Açılıştan önce `XCUIDevice.shared.appearance = .dark` ve `orientation = .landscapeLeft`. Argüman
  olarak dil `["-AppleLanguages", "(tr)", "-AppleLocale", "tr_TR"]`, yazı boyutu
  `["-UIPreferredContentSizeCategoryName", "UICTContentSizeCategoryAccessibilityL"]`.

## 12. Maestro akışları {#flows-for-maestro}

Bir akış bileşeni `id` ile bulur; iOS'ta bu erişilebilirlik tanımlayıcısıdır, yani etiket.

```yaml
appId: com.example.shop
---
- launchApp:
    arguments:
      now: "2026-10-24T12:00:00Z"
- scrollUntilVisible:
    element:
      id: "Checkout\\.Button_pay"
    centerElement: true
- waitForAnimationToEnd
- tapOn:
    id: "Checkout\\.Button_pay"
- extendedWaitUntil:
    visible:
      id: "Text_receipt"
    timeout: 5000
```

- **`id` bir düzenli ifadedir.** Bölümün noktasını `\\.` diye yaz.
- **Açık olan.** Seçili bir segment, çip ya da sekme `selected: true`'dur. Bir anahtar ve bir onay kutusu bunu değeriyle
  söyler: `id`'nin yanında `text: "1|On"`, uygulamanın sınandığı her dilin sözüyle.
- **Dokunmadan önce.** Hâlâ kayan bir sayfaya ilk dokunuş onu yalnızca durdurur, bir çubuğun arkasında kalan da görünür
  sayılır. `waitForAnimationToEnd` ile `centerElement` bu ikisi içindir. Demo'nun akışları böyle adımları paylaşır:
  [`Demo/Maestro`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Demo/Maestro/config.yaml).

## 13. Tuzaklar {#pitfalls}

- **Uygulamanın kendi teması önce gelir.** `PantrixTestTheme`'in içindeki bir temaya verilen `analytics`, `diagnostics`
  ya da `testTagPolicy: .off`, testinkinin önüne geçer. Uygulamanın teması onları parametre olarak alsın.
- **Test temasının dışında verilen kaybolur.** Panoyu, dosyaları, paylaşmayı ve yazı boyutunu parametreyle ver.
- **Aynı etiketli iki öğe.** `element(tagged:)` ve `firstMatch` ilkini alır; `findings.settled()` onu bildirir.
- **Bir bulgu zaman ister.** Ekran açılır açılmaz okunan `findings.all`'da geç gelenler eksiktir. `settled()` bir buçuk
  saniyeyi biraz aşar.

## 14. Bunu ne tutar {#verification}

- `TestingTests`: test teması, sahteler, saat, koşul ve etiketlerin listesi. `HostedViewTests`: bir görünümü etiketinden
  bulmak, okumak ve ona basmak.
- `InteractionTests` ve `ServiceTests`: politika, bölümler ve bir anahtarın etikete nasıl yazıldığı. `DiagnosticsTests`:
  denetimler. `ScreenshotTests`: her bileşenin açık ve koyu resmi.
- `UITests`'teki `TouchTests`, `KeyTests`, `PointerTests` ve `VoiceOverTests`: kütüphaneye dışarıdan basmak.
- Analitik örneğindeki `SampleScreenTests`: `PantrixTestTheme` içinde, etiketleriyle basılan bütün bir ekran.
- Demo'nun "Test etiketleri" sayfası ve akışı `Demo/Maestro/flows/platform/test-tags.yaml`.
