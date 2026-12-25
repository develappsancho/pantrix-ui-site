---
title: Olayları analitiğe bağlamak
description: Bu rehber bir uygulamanın kullanım verisini anlatır: Pantrix'in bileşenleri bir basıştan ya da bir değişimden sonra ne bildirir, uygulama onları nasıl dinler ve hepsini tek bir yerden bir analitik ürününe nasıl bağlar. Neyin hiçbir zaman gönderilmemesi gerektiğini ve bu kararların her birinin nasıl sınandığını da söyler.
---

## 1. Sorun {#problem}

SwiftUI, kişinin ne yaptığını kimseye söylemez. Basışları sayan bir uygulama her düğmenin eylemine ürününün SDK'sına bir
çağrı yazar ve aynı sorular orada yeniden yeniden cevaplanır:

- **Hangi adla.** `Save button` mı, `profile_saved` mı? Ürünün raporları o adı yıllarca saklar. Düğmenin yazısıyla ya da
  uygulamanın diliyle birlikte değişmemelidir.
- **Neyle birlikte.** Kişinin yazdığı bir metin, anahtarı birinin adı olan bir satır. Bir kez gönderilen geri alınamaz.
- **Hiç gönderilsin mi.** Kişi evet demeden hiçbir şey, hayır dedikten sonra da hiçbir şey toplanamaz.
- **Ne zaman.** Her basışta bir istek pil harcar. Uygulama ekrandan ayrılırken bekleyenler ise kaybolabilir.

:::sketch analytics
:::

## 2. Kütüphanenin verdiği {#what-the-library-gives}

:::table
| Ad | Modül | Nedir |
| :--- | :--- | :--- |
| `PantrixUIEvent` | `PantrixFoundation` | Bir bileşenin bir basış ya da bir değişim için söylediği |
| `PantrixAnalytics` | `PantrixFoundation` | Dinleyenin uyduğu protokol. Tek bir metodu vardır, `track(_:)` |
| `PantrixTheme(analytics:)`, `theme.analytics` | `PantrixFoundation` | Olayların gittiği yer; uygulamanın kendi olayları için de aynı yer |
| Her bileşenin `tagKey`'i, `PantrixTestScope` | Bileşenler, `PantrixFoundation` | Bir düğmeyi ötekinden her dilde ayıran |
| `PantrixRecordingAnalytics` | `PantrixTesting` | Olayları bir testin okuması için saklar |
:::

Kütüphane hiçbir yere bir şey göndermez; gizlilik bildirimi de toplanan bir veri saymaz. `analytics` verilmezse olaylar
atılır. Bir olayla bir ürün arasındaki her şey uygulamanındır.
[`Samples/PantrixAnalytics`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Samples/PantrixAnalytics/README.md) bunun bütün bir uygulamasıdır: bir ödeme ekranı,
izleme planı, izin, kuyruk ve onların testleri.

## 3. Bir olay ne söyler {#what-an-event-says}

"Checkout" bölümündeki "Öde" düğmesine bir basış şu olaydır:

:::table
| Alan | Nedir | Burada |
| :--- | :--- | :--- |
| `component` | Bileşenin `Pantrix`'siz adı | `Button` |
| `action` | Ne olduğu | `click` |
| `testTag` | Bileşenin otomasyon etiketi, `tagKey` yoksa `nil` | `Checkout.Button_pay` |
| `screen` | İçinde durduğu `PantrixTestScope`, dışındaysa `nil` | `Checkout` |
| `props` | Söylenecek daha ne varsa, metin olarak | `["variant": "Solid"]` |
:::

- **Kimin ne yaptığını söyler, metin söylemez.** Düğmenin üstündeki söz de, bir alanda yazan da olayda yoktur. Zamanı da
  yoktur: onu dinleyen ekler.
- **Ana aktörde bildirilir.** `track(_:)` olayı alır ve döner. Düğme basışını, eylemini çalıştırmadan önce bildirir;
  `track(_:)`'te uzun süren bir iş parmağın altında hissedilir.
- **Sözcükler her dilde aynıdır.** Compose Multiplatform kütüphanesindeki adlar, etiketler ve seçenekler de aynıdır;
  ikisini birden kullanan bir uygulamaya tek bir plan yeter.

## 4. Dinlemek {#listening}

Dinleyici, `PantrixAnalytics`'e uyan bir sınıftır. Şu dinleyici, uygulama geliştirilirken her olayı konsola yazar:

```swift
import OSLog

final class EventLog: PantrixAnalytics {
    private let log = Logger(subsystem: "com.example.shop", category: "Analytics")

    func track(_ event: PantrixUIEvent) {
        let props = event.props.sorted { $0.key < $1.key }.map { "\($0.key)=\($0.value)" }.joined(separator: ", ")
        log.debug("\(event.component) \(event.action) \(event.testTag ?? "-") \(event.screen ?? "-") \(props)")
    }
}
```

Uygulama bir tane yapar, onu saklar ve temasına verir:

```swift
@main
struct ShopApp: App {
    @State private var analytics = EventLog()

    var body: some Scene {
        WindowGroup {
            PantrixTheme(analytics: analytics) { ContentView() }
        }
    }
}
```

- **Tek nesne, saklanan.** `body`'de yapılan bir dinleyici her seferinde bir başkasıdır; tema da o zaman içindeki her
  şeyi yeniden çizer. Onu pencere değil uygulama saklar: iPad'deki iki pencere tek bir dinleyiciye bildirir.
- **İçteki bir tema**, kendisine ayrı bir dinleyici verilmedikçe dıştakininkine bildirir.
- **Sessiz kalması gereken bir bölüme** kendi teması verilir: `PantrixTheme(analytics: .noOp) { HealthQuestions() }`.

Uygulamanın kendi olayları da, ortamdaki `theme` üzerinden, aynı yere gider. Ödemenin yapıldığını düğme değil uygulama
bilir:

```swift
PantrixButton(String(localized: "Öde"), tagKey: "pay") {
    Task {
        try await pay()
        theme.analytics.track(PantrixUIEvent(component: "Checkout", action: "paid", screen: "Checkout"))
    }
}
```

## 5. Hangi düğme, hangi ekranda {#which-button-on-which-screen}

- **Sayılan şeye bir `tagKey` ver.** O olmadan `testTag` `nil`'dir ve bir ekranın iki düğmesi aynı olayı gönderir.
  Anahtarı olmayan kontrolleri `pantrix-lint` bulur: [lint rehberi](/docs/guides/lint).
- **Etiketi anahtar yapar.** `PantrixTestScope("Checkout")` içindeki `tagKey: "pay"`, `Checkout.Button_pay` olur.
- **Sürüm derlemesi etiketlerini gizleyebilir.** `PantrixTheme(testTagPolicy: .off)` onları erişilebilirlik ağacından
  çıkarır. Olaylar etiketlerini yine de taşır.

Bir `PantrixTestScope` bir ekranın adıdır. `tagKey` verilen bir `PantrixPageScaffold`, bir `PantrixLazyPageScaffold` ve
bir `PantrixShowcaseScaffold` da içindekileri aynı biçimde adlandırır, üstelik gösterildiklerini de bildirir:

:::table
| `PantrixPageScaffold(…, tagKey: "orders")`'da ne olur | `component` | `action` | `testTag` | `screen` |
| :--- | :--- | :--- | :--- | :--- |
| Sayfa görünür | `PageScaffold` | `show` | `PageScaffold_orders` | Sayfanın çevresindeki bölüm, ya da `nil` |
| İçindeki `"export"` düğmesine basılır | `Button` | `click` | `orders.Button_export` | `orders` |
:::

`show`, ürünlerin ekran görüntüleme dediği şeydir. Sayfa her göründüğünde gelir, yani kişi sayfaya geri döndüğünde de.

## 6. Her bileşen ne bildirir {#what-each-component-reports}

İkinci sütun başka bir ad söylemedikçe olayın `component`'i ilk sütundaki addır. Burada olmayan bir bileşenin kendisi
bir şey bildirmez. İçindeki bir düğme, her düğme gibi bildirir.

:::table
| Bileşen | `component` | `action` | `props` |
| :--- | :--- | :--- | :--- |
| `PantrixButton`, `PantrixIconButton`, `PantrixCard` | | `click` | `variant` |
| `PantrixLink`, `PantrixListItem`, `PantrixTag` | | `click` | Bağlantı: `external` |
| `PantrixChip`, `PantrixChoiceChip` | `Chip` | `click`, `toggle`, `remove`; ikincisi `select` | `selected` |
| `PantrixCheckbox`, `PantrixTriStateCheckbox`, `PantrixSwitchButton` | İlk ikisi: `Checkbox` | `toggle` | `state`; anahtar `checked` |
| `PantrixRadioButton`, `PantrixRadioGroup`, `PantrixSegmentButton` | | `select` | Grup `index`, segmentler `segment` |
| Metin alanları, tek ve çok satırlı | | `focus`, `clear`, `submit`; parola ayrıca `toggle` | `revealed` |
| Tarih ve saat alanları | | Bir metin alanı gibi, ayrıca `open`, `select` | |
| `PantrixDatePicker`, `PantrixTimePicker`, `PantrixElasticDatePicker` | | `select`; ilki ayrıca `years`, sonuncusu `open`, `refresh`, `autoRefresh` | İlk ikisi: `part` |
| `PantrixFileDrop` | | `browse`, `drop`, `files` | `count`, `rejected`, `via` |
| `PantrixSelect`, `PantrixMultiSelect` | Arama alanları: `SelectSearch`, `MultiSelectSearch` | `open`, `select`; ikincisi `toggle` | `option`, `selected` |
| `pantrixDialog`, `pantrixSheet`, `pantrixModal` | `Dialog`, `Sheet`, `Modal` | `open`, `dismiss`; modal yalnızca `dismiss` | `via` |
| `PantrixMenu`, `PantrixPopover` | Bir öğe: `MenuItem` | `open`, `dismiss`; öğe `click` | Öğe: `destructive` |
| Bir snackbar | `Snackbar` | `open`, `action`, `dismiss` | `action`, `duration`, `tone`, `via` |
| `pantrixCommandPalette` | `CommandPalette` | `open`, `run`, `dismiss` | `command`, `via` |
| `PantrixAlert` | | `dismiss` | `tone`, `variant` |
| `PantrixAccordion` | | `expand`, `collapse` | `section` |
| `PantrixTabs` | | `select` | `index`, `via` |
| `PantrixBreadcrumb` | | `select` | `page`, `folded` |
| `PantrixNavigationBar`, `PantrixNavigationRail`, `PantrixSidebar` | | `select`; sonuncusu ayrıca `expand`, `collapse` | `destination`, `reselected`; sonuncusu `collapsed`, `section` |
| `PantrixCarousel` | | `change`, `pause`, `play` | `page`, `via` |
| `PantrixPagination`, `PantrixPageJump`, `PantrixPageSize` | | `select` | `page`, `via`; `page`; `size` |
| `PantrixDataTable` | | `sort`, `select`, `selectAll`, `expand`, `collapse`, `open` | `column`, `direction`, `row`, `selected`, `rows` |
| `PantrixTreeView`, `PantrixLazyTreeView` | | `select`, `check`, `uncheck`, `expand`, `collapse`, `action` | `node` |
| `PantrixGraph` | | `select`, `expand`, `collapse`, `zoom` | `node`, `to` |
| `PantrixJsonView`, `PantrixCodeBlock` | | `copy`; ilki ayrıca `select`, `expand`, `collapse` | `copied`, `level` |
| `PantrixDiffView` | | `expand`, `change` | `lines`, `index` |
| Eksenli grafikler | `Chart`, `ScatterChart` | `select`, `toggle`, `zoom`, `export` | `series`, `shown`, `to`, `format` |
| Öteki grafikler | `PieChart`, `Gantt` gibi | Aynıları, her birinde olduğu kadar | Parçanın anahtarı (7. bölüm), `shown`, `to`, `format` |
:::

Bazıları kimse bir şeye basmadan gelir: uygulamanın kendi açtığı bir katmanın `open`'ı, bir sayfanın `show`'u,
`via=auto` ile bir karuselin `change`'i, `via=timeout` ile bir snackbar'ın `dismiss`'i ve `autoRefresh`. Kişilerin ne
yaptığını anlatan bir rapora bunları katma.

## 7. Hiçbir zaman gönderilmemesi gereken {#what-must-never-be-sent}

**Yazılan metin hiçbir olayda yoktur.** Bir alan kendisine girildiğini, temizlendiğini, gönderildiğini ya da
gösterildiğini bildirir, içinde ne yazdığını değil. Takvim hangi `part`'ın seçildiğini söyler, hangi günün seçildiğini
değil.

Uygulamanın kendi verdikleri ise olaylardadır ve kişisel veri olup olmadıklarını yalnızca uygulama bilir:

:::table
| Anahtar | Bileşen | Değeri |
| :--- | :--- | :--- |
| `row`, `column` | `PantrixDataTable` | Satırın ve kolonun anahtarı |
| `option` | `PantrixSelect`, `PantrixMultiSelect` | Seçeneğin anahtarı |
| `segment` | `PantrixSegmentButton` | Seçeneğin `tagKey`'i, yoksa yeri |
| `node` | Ağaçlar, `PantrixGraph`, `PantrixSankeyChart` | Düğümün anahtarı; bir akış `source>target`'tır |
| `command`, `destination`, `section` | Komut paleti, gezinme, akordeon | Her birinin anahtarı |
| `page` | `PantrixBreadcrumb` | Sayfanın anahtarı. Karuselde ve sayfalamada bir sayıdır |
| `series`, `slice`, `stage`, `task`, `tile` | Grafikler | Basılan parçanın anahtarı |
:::

- **Bir anahtar bir kişi olabilir.** Müşterilerini e-posta adresleriyle anahtarlayan bir tablo, bir satıra her basışta
  bir adres söyler. Onlara uygulamanın dışında bir şey anlatmayan bir numara ver, ya da `row`'u gönderilenin dışında tut
  (8. bölüm).
- **Bir `tagKey` de öyle.** O `testTag`'in içindedir, etiket de her raporda olayları birbirinden ayıran şeydir. Bir
  `tagKey`'i ya da bir bölümün adını bir kişinin verisinden yapma: `"call_\(customer.name)"` değil, `tagKey: "call"`.

Apple'ın istediği iki şeyi kütüphane uygulamanın yerine yapamaz:

- **Gizlilik bildirimi ve App Store'daki gizlilik ayrıntıları.** Olay gönderen bir uygulama, analitik için ürün
  etkileşimi verisi toplar. Bunu App Store Connect'te ve kendi `PrivacyInfo.xcprivacy` dosyasında söyler; türü
  `NSPrivacyCollectedDataTypeProductInteraction`, amacı `NSPrivacyCollectedDataTypePurposeAnalytics`'tir.
- **App Tracking Transparency.** iOS'un sorusu, bir kişinin başka şirketlerin uygulamalarında ve sitelerinde
  izlenmesiyle ilgilidir. Bunu yapmayan bir uygulama o soruyu sormaz; oradaki bir evet de 9. bölümdeki evet değildir.

## 8. Tek bir bağlayıcı, bir izleme planıyla {#one-connector-with-a-tracking-plan}

Bağlayıcı, ürünün SDK'sını çağıran tek sınıftır ve temaya verilen odur. Ne gönderdiğine bir izleme planı karar verir:
ürünün kendi adıyla bildiği olayların ve her biriyle giden değerlerin listesi.

```swift
struct PlannedEvent {
    let tag: String
    let action: String
    let name: String
    /// `props`'un onunla giden anahtarları. Buradakilerin her birine bakıldı: kişisel veri değil.
    var keeps: Set<String> = []
}

struct ProductEvent: Sendable {
    let name: String
    let properties: [String: String]
    let at: Date
}

struct TrackingPlan {
    let events: [PlannedEvent]

    func productEvent(of event: PantrixUIEvent, at moment: Date) -> ProductEvent {
        if let planned = events.first(where: { $0.tag == event.testTag && $0.action == event.action }) {
            let kept = event.props.filter { planned.keeps.contains($0.key) }
            return ProductEvent(name: planned.name, properties: kept, at: moment)
        }
        var properties = ["ui_component": event.component, "ui_action": event.action]
        properties["ui_screen"] = event.screen
        properties["ui_tag"] = event.testTag
        return ProductEvent(name: "ui_interaction", properties: properties, at: moment)
    }
}
```

Bir ödeme ekranının planı; etiketleri, bileşenlerin yaptığı gibi yapılır:

```swift
extension TrackingPlan {
    static let checkout = TrackingPlan(events: [
        PlannedEvent(tag: tag("Button", "pay"), action: "click", name: "checkout_pay_tapped", keeps: ["variant"]),
        // `standard` ya da `express`: uygulamanın kendi sözcükleri, kimsenin verisi değil.
        PlannedEvent(tag: tag("SegmentButton", "shipping"), action: "select", name: "shipping_set", keeps: ["segment"])
    ])

    private static func tag(_ component: String, _ key: String) -> String {
        pantrixTestTagOf(component, tagKey: key, scope: "Checkout")
    }
}
```

- **Planın adlandırmadığı her şey tek bir olay olarak gider:** `ui_interaction`, `props`'u olmadan. Ürünler bir
  uygulamanın kaç ad kullanabileceğini sınırlar; geri kalan her şeye tek bir ad vermek o sınırı plana bırakır.
- **Bir değer, biri öyle dediği için gider.** `keeps`'te olmayan, uygulamada kalır. Kütüphanenin ya da bir tablonun
  sonraki sürümünde gelen yeni bir anahtar yanlışlıkla gönderilmez.
- **Örnek uygulamanın planı daha sıkıdır.** `variant` gibi kütüphanenin kendi sözcüklerini uygulamanın anahtarlarından
  ayırır, onları `ui_interaction`'la da gönderir ve ikisini karıştıran bir planın yazıldığı yerde uygulamayı durdurur:
  [`TrackingPlan.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Samples/PantrixAnalytics/PantrixAnalytics/TrackingPlan.swift).

Bağlayıcı izne bakar, ürünün olayını yapar ve onu verir. SDK'ların çoğu kendi kuyruğunu tutar; o zaman gereken bu
kadardır:

```swift
enum Consent { case unknown, granted, denied }

@Observable
final class ProductAnalytics: PantrixAnalytics {
    var consent = Consent.unknown { didSet { sdk.collects(consent == .granted) } }
    private let plan: TrackingPlan
    private let sdk: ProductSDK

    init(plan: TrackingPlan, sdk: ProductSDK) {
        self.plan = plan
        self.sdk = sdk
    }

    func track(_ event: PantrixUIEvent) {
        guard consent == .granted else { return }
        sdk.log(plan.productEvent(of: event, at: .now))
    }
}
```

`ProductSDK` burada ürünün kendi türünün yerini tutar. Adlarının ve değerlerinin en çok kaç harf olabileceğine bak: iç
içe birkaç bölümdeki bir etiket ürünün aldığından uzun olabilir; öyle bir bileşene planda bir ad verilir.

## 9. İzin, gönderim ve arka plan {#consent-sending-and-the-background}

- **Bilinmiyorsa hayırdır.** Kişi evet demeden hiçbir şey saklanmaz, sonrası için bile. Cevap, uygulamanın ayarlarında
  bir anahtar olarak durur.
- **Evetten sonra gelen bir hayır** bekleyenleri atar. O sırada yolda olan bir paket, ulaşamazsa yeniden denenmez.

Kendi sunucusuna gönderen bir uygulamanın, SDK'larda bulunan o kuyruğa ihtiyacı vardır. Örnek uygulamanınki
[`ProductAnalytics.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Samples/PantrixAnalytics/PantrixAnalytics/ProductAnalytics.swift) dosyasındadır.
Sayıları `SendPolicy`'si tutar; başkaları verilmedikçe şunlardır:

:::table
| Soru | Örnek uygulamanın cevabı |
| :--- | :--- |
| Bir paket ne zaman gider? | Dolunca (20 olay), ilk olayı 30 saniye bekleyince ve uygulama `flush()`'ı çağırınca |
| Hangi aktörde? | Kuyruk ana aktöründür. Gönderen onun dışında çağrılır, yalnızca değerlerle |
| Ağ yoksa ne olur? | Paket kuyruğun başına döner; 1 saniye sonra, ardından 2, 4 diye uzayan ve en çok 5 dakika olan aralıklarla yeniden denenir |
| Ne kadarı saklanır? | Bellekte 500 olay. Onu aşınca en eskisi atılır ve günlüğe yazılır |
| Hangi sırayla ulaşırlar? | Oldukları sırayla: aynı anda tek bir paket yoldadır |
:::

iOS, ekrandan ayrılan bir uygulamayı saniyeler içinde durdurur. Örnek uygulama bekleyenleri, `App`'inin `scenePhase`'i
`.background` olunca gönderir; bu, bütün pencereler arka plana geçince olur. Gereken süreyi
`beginBackgroundTask(withName:)` ile ister, `flush()` dönünce geri verir:
[`AnalyticsSampleApp.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Samples/PantrixAnalytics/PantrixAnalytics/AnalyticsSampleApp.swift).

## 10. Sınamak {#testing}

Planın bir ekrana ihtiyacı yoktur. Bir değerden ötekine giden bir fonksiyondur:

```swift
@Test func `a customer's key stays in the app`() {
    let press = PantrixUIEvent(component: "DataTable", action: "open", props: ["row": "ada@example.com"])
    let sent = TrackingPlan.checkout.productEvent(of: press, at: .now)
    #expect(sent.name == "ui_interaction")
    #expect(!sent.properties.values.contains("ada@example.com"))
}
```

Bir ekranın bildirdikleri `PantrixRecordingAnalytics`'ten okunur. Ekranı gösteren ve ona basan `HostedView`,
[test rehberinde](/docs/guides/testing) anlatılır:

```swift
@Test @MainActor func `paying is told under the tag the plan names`() async throws {
    let analytics = PantrixRecordingAnalytics()
    let screen = try await HostedView {
        PantrixTestTheme(analytics: analytics) { CheckoutScreen() }
    }
    try await screen.activate("Checkout.Button_pay")
    let press = try #require(analytics.events(of: "Button").first)
    #expect(TrackingPlan.checkout.productEvent(of: press, at: .now).name == "checkout_pay_tapped")
}
```

- **Bir sözcük yaz ve onu ara.** Ekranın altına bağlayıcıyı koy, her alana başka kimsenin yazmayacağı bir sözcük yaz,
  her şeye bas ve gönderilenlerin hiçbirinde o sözcüğün olmadığına bak.
- **Bir zamanlayıcıyı bekleme.** Saati dışarıdan verilen bir kuyruk, duran bir zamanda sınanır:
  [`TestTime.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/main/Samples/PantrixAnalytics/PantrixAnalyticsTests/TestTime.swift).

## 11. Tuzaklar {#pitfalls}

- **Bir basış, ondan çıkan sonuç değildir.** Düğme basışını, eylemi çalışmadan önce bildirir; içinde hatalar olan bir
  `form` verilmiş düğme ise eylemini hiç çalıştırmaz. `checkout_pay_tapped` bir ödeme değildir: ödemeyi uygulamanın
  kendisi bildirir (4. bölüm).
- **Adı değişen bir anahtar planı susturur.** `pay`, `pay_now` olur ve ürün `ui_interaction` duyar. Planın adlandırdığı
  şeylere basan bir test bunu bulur.
- **`track(_:)`'in içindeki iş.** Basışın içinde, ana aktörde çalışır. Kodlamayı ve göndermeyi ayrı bir göreve bırak.

## 12. Bunu ne tutuyor {#verification}

- `ButtonTests`, `SelectionTests`, `TextFieldTests`, `DatePickerTests`, `ContainerTests`, `NavigationTests`,
  `OverlayTests` ve `DataTests` bileşenlere basar ve bildirdiklerini karşılaştırır. `DatePickerTests`, seçilen bir günün
  hiçbir olayda olmadığına da bakar, `TextFieldTests` de yazılan hiçbir şeyin olmadığına.
- `ThemeTests`: içteki bir tema dıştakinin dinleyicisine bildirir. `TestingTests`: `PantrixRecordingAnalytics`.
- Örnek uygulamanın `ProductAnalyticsTests`'i ve `TrackingPlanTests`'i kararları tek tek tutar; `SampleScreenTests`'i
  bir promosyon kodu yazar ve gönderilen hiçbir şeyde olmadığına bakar.
- Demo'nun "Olaylar" ve "Analitik bağlayıcı" sayfaları, ve `Demo/Maestro/flows/platform`'daki akışları.
