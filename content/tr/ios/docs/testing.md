---
title: Test
description: Bir uygulamanın testlerinin Pantrix'in bileşenlerini etiketleriyle nasıl bulduğu, bir ekranı her koşuda aynı nasıl çizdiği, sistemin hizmetlerini işin dışında nasıl tuttuğu ve aynı etiketlerle uygulamaya dışarıdan nasıl ulaştığı.
section: Başlarken
---

## Metin değil etiket {#tags}

Her bileşen, adından ve kendisine verilen `tagKey`'den kurulan, her dilde aynı bir etiket taşır: erişilebilirlik kimliği. Bir test ya da bir Maestro akışı onu bununla bulur; bir sözcük çevrildiğinde bozulmaz.

:::table Bir etiket nasıl kurulur
| Yazılan | Etiketi |
| --- | --- |
| `PantrixButton("Pay", tagKey: "pay") { … }` | `Button_pay` |
| `PantrixTestScope("Checkout") { … }` | `Checkout.Button_pay`; bölümler iç içe geçer: `Checkout.Payment.Button_pay` |
| `form.field("email", …)` | `TextField_email`: bağlı bir bileşen alanın `id`'siyle etiketlenir |
| `PantrixSelect(…, tagKey: "country")` | `Select_country.SelectOption_tr`: bir kontrolün parçaları etiketinin içinde adlanır |
:::

## Bir test {#test}

Yardımcılar, yalnızca test hedefleri için olan `PantrixTesting` ürünündedir. SwiftUI bir testin okuduğu ağacı yalnızca bir ekran okuyucu ya da bir otomasyon aracı için kurar; bu yüzden bir teste onu açan bir pencere gerekir: [`HostedView.swift`](https://github.com/develappsancho/pantrix-ui-ios/blob/1.0.0/Tests/Support/HostedView.swift), kütüphanenin kendi testlerinden tek bir dosya; uygulama onu birim testi hedefine kopyalar.

```swift CheckoutScreenTests.swift
import PantrixFoundation
import PantrixTesting
import Testing

@MainActor
struct CheckoutScreenTests {
    @Test func `paying reports the press and the screen has no findings`() async throws {
        let findings = PantrixFindings()
        let analytics = PantrixRecordingAnalytics()
        let screen = try await HostedView {
            PantrixTestTheme(findings: findings, analytics: analytics) { CheckoutScreen() }
        }
        #expect(await findings.settled().isEmpty)

        try await screen.activate("Button_pay")
        #expect(analytics.events(of: "Button").map(\.testTag) == ["Button_pay"])
    }
}
```

:::rows
- **Hedef**: Birim testi hedefinin **Host Application**'ı uygulama, **Default Actor Isolation**'ı `MainActor`'dır; yeni bir Xcode projesinde öyledir. Test uygulamanın içinde, bir simülatörde koşar.
- **Bir basış**: `activate(_:)`, VoiceOver gibi, etiketle basar. Bir parmağın düğmeye ulaşıp ulaşmadığını bir arayüz testi söyler.
- **Beklemek**: `settle(until:)` bir basıştan sonra bir `Task`'ın yaptığını en çok iki saniye bekler.
:::

## Her koşuda aynı ekran {#theme}

`PantrixTestTheme` bir ekranın cihazdan alacaklarını sabitler: açık ya da koyu oluşu, dili, yoğunluğu, yazı boyutunu, hareketi. Sistem hizmetlerinin yerine geçenleri parametre olarak alır.

:::table Yerine geçenler
| Verilen | Ne yapar |
| --- | --- |
| `PantrixRecordingAnalytics()` | Bileşenlerin olayları, sırasıyla |
| `PantrixRecordingHaptics()` | Çalınan dokunsal geri bildirimler |
| `PantrixTestClipboard()` | Ekranın kopyaladıkları ve okudukları |
| `PantrixTestFilePicker(files:)` | Her seçime verilen dosyalarla yanıt verir |
| `PantrixTestFileSaver()`, `PantrixTestShareSheet()` | Neyin kaydedildiği ve neyin paylaşıldığı, sistemin hiçbir penceresi açılmadan |
| `PantrixTestClock(now:utcOffset:)` | Ekranın saati; yalnızca test onu ilerlettiğinde ilerler |
| `PantrixFindings()` | Tanılamanın buldukları |
:::

:::callout
**Bir tarih iki farkla okunur.** Tarih gösteren bir ekranın testi ona bir `PantrixTestClock` verir ve onu UTC'den iki farkla okur: tek bir fark bilgisayarın kendisininki olabilir.
:::

## Bir testte başka bir pencere {#platforms}

`HostedView` ekranı verilen boyutta bir pencerede gösterir; bir iPad'in iki paneli ve bir iPhone'un tek paneli aynı simülatörde iki testtir.

```swift InboxTests.swift
@Test func `an iPad shows the list beside the message`() async throws {
    let screen = try await HostedView(size: CGSize(width: 1376, height: 1032)) {
        PantrixTestTheme { InboxScreen() }
    }
    _ = try screen.element(tagged: "ListItem_order_2048")
    _ = try screen.element(tagged: "Button_reply")
}
```

## Dışarıdan {#device}

XCUITest aynı etiketleri kimlik olarak bulur, `app.buttons["Button_pay"]`; bir Maestro akışı da `id` olarak. Orada bir `id` bir düzenli ifadedir: bir bölümden sonraki nokta `\\.` diye yazılır.

```yaml checkout.yaml
appId: ${APP_ID}
---
- launchApp
- tapOn:
    id: "Button_browse"
- tapOn:
    id: "TextField_search"
- inputText: "invoice"
- tapOn:
    id: "Checkout\\.Button_pay"
```

## Sırada ne var {#next}

:::cards
- [Bir ekranı test etmek](/docs/guides/testing): Her yardımcı ve bir testin neden koşudan koşuya değiştiği.
- [Önizlemeler](/docs/guides/previews): Aynı hâller Xcode'un tuvalinde ve bir testte.
- [Çalışma anı tanılaması](/docs/guides/diagnostics): Yalnızca çalışan bir ekranda görülen kusurlar.
- [Uygulamanız için lint kuralları](/docs/guides/lint): Bir makinenin bulabildiği yanlışlar.
:::
