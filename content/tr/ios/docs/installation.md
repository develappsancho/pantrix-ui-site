---
title: Kurulum
description: Pantrix UI iOS'u bir uygulamaya Swift paketi olarak ekleyin, uygulamayı temasına sarın ve ilk bileşeni çizin. Paket doğrudan GitHub'dan gelir, hesap da jeton da istemez.
section: Başlarken
---

## Ne istediği {#requirements}

:::facts
- iOS: 18 ya da daha yeni
- Xcode: 27.3 ya da daha yeni
- Swift: 6
- Başka paket: yok
- Pantrix UI iOS: 1.0.0
:::

:::steps
## Paketi ekleyin {#package toc="Paket"}

Xcode'da: **File → Add Package Dependencies…**, `https://github.com/develappsancho/pantrix-ui-ios` adresiyle. Uygulamanın hedefine `PantrixFoundation` ile `PantrixComponents`'i, yalnızca test hedefine `PantrixTesting`'i ekleyin.

Ekranları kendi paketlerinde duran bir uygulama onu her `Package.swift`'te yazar:

```swift Package.swift
// swift-tools-version: 6.2
import PackageDescription

let package = Package(
    name: "Orders",
    defaultLocalization: "en",
    platforms: [.iOS(.v18)],
    products: [.library(name: "Orders", targets: ["Orders"])],
    dependencies: [
        .package(url: "https://github.com/develappsancho/pantrix-ui-ios", from: "1.0.0")
    ],
    targets: [
        .target(
            name: "Orders",
            dependencies: [
                .product(name: "PantrixFoundation", package: "pantrix-ui-ios"),
                .product(name: "PantrixComponents", package: "pantrix-ui-ios")
            ]
        ),
        .testTarget(
            name: "OrdersTests",
            dependencies: ["Orders", .product(name: "PantrixTesting", package: "pantrix-ui-ios")]
        )
    ]
)
```

:::table Hangi hedef hangi ürünü alır
- `PantrixFoundation`: Ekran çizen her hedef: tema, token'lar, pencere, hizmetler
- `PantrixComponents`: Ekran çizen her hedef. `PantrixFoundation`'ı kendisiyle getirmez: `PantrixTheme`'i anan bir dosya ikisini de içe aktarır
- `PantrixCharts`: Grafik çizen bir hedef, başkası değil
- `PantrixTesting`: Yalnızca test hedefleri
:::

## Uygulamayı temaya sarın {#theme toc="Tema"}

Tema `WindowGroup`'un içeriğinin çevresinde bir kez durur: uygulamanın her penceresinin böylece o pencereyi okuyan kendi teması olur. Açık ve koyuyu, Hareketi Azalt'ı, yazı boyutunu ve dili sistemden alır; altındaki her bileşen onları izler.

```swift ShopApp.swift
import PantrixComponents
import PantrixFoundation
import SwiftUI

@main
struct ShopApp: App {
    var body: some Scene {
        WindowGroup {
            PantrixTheme { StartScreen() }
        }
    }
}

struct StartScreen: View {
    @State private var isSaved = false

    var body: some View {
        PantrixScaffold {
            PantrixButton(isSaved ? String(localized: "Saved") : String(localized: "Save"), tagKey: "save") {
                isSaved = true
            }
            .frame(maxWidth: .infinity, maxHeight: .infinity)
        }
    }
}
```

:::callout
**Bir tema zemin çizmez.** `PantrixScaffold` temanın arka planını pencerenin kenarlarına kadar, saatin ve ana ekran göstergesinin arkasına boyar; tuttuklarını da onlardan uzak tutar.
:::

## Markanızı verin {#preset toc="Markanız" optional}

Bir `PantrixDesignPreset` bir markanın açık ve koyu renklerini, yazısını, şekillerini ve bileşenlerde değiştirdiklerini tutar. Yalnızca adı ve renkleri istenir. [Tema oluşturucu](/theme) sizin için bir tane yazar.

```swift Harbor.swift
import PantrixFoundation
import SwiftUI

struct Harbor: PantrixDesignPreset {
    let name = "Harbor"

    func colors(dark: Bool) -> PantrixColors {
        let teal = PantrixPalette.teal
        var colors = dark ? PantrixColors.dark : .light
        colors.primary =
            dark
            ? PantrixColor(
                color: teal.shade400,
                onColor: teal.shade950,
                container: teal.shade900,
                onContainer: teal.shade100
            )
            : PantrixColor(
                color: teal.shade700,
                onColor: .white,
                container: teal.shade100,
                onContainer: teal.shade900
            )
        return colors
    }
}
```

```swift ShopApp.swift
PantrixTheme(preset: Harbor()) { StartScreen() }
```
:::

## Önce görün {#demo}

[Demoda](/ios) her bileşen ve temel için, İngilizce ve Türkçe, bir sayfa var. [Deponun](https://github.com/develappsancho/pantrix-ui-ios/tree/1.0.0/Demo) `Demo/PantrixDemo.xcodeproj`'unu Xcode'da açın ve bir simülatörde çalıştırın.

## Sırada ne var {#next}

:::cards
- [İlk formunuz](/docs/forms): Metin alanları, kuralları ve PantrixFormState.
- [Tema](/docs/theming): Renk rolleri, yazı, şekiller ve hareket.
- [iOS'ta](/docs/platforms): Temanın sistemden aldıkları ve bir uygulamanın çizildiği pencereler.
- [Test](/docs/testing): Etiketler, PantrixTestTheme ve Maestro.
:::
