---
title: iOS'ta
description: Temanın bir uygulamada nerede durduğu, sistemden kendiliğinden aldıkları, bir iOS sürümünden ötekine neyin değiştiği ve bir uygulamanın çizildiği pencereler: bir iPhone'unki, bir iPad'inki, katlanan iPhone'unki.
section: Başlarken
---

## Pencerenin çevresinde tek tema {#entry}

Tema bir `WindowGroup`'un gösterdiğinin çevresinde durur. Başka bir şey kurulmaz, `Info.plist` de kütüphane için bir anahtar istemez: tema içeriğe penceresini, dilini ve sistemin ayarlarını söyler.

```swift ShopApp.swift
@main
struct ShopApp: App {
    var body: some Scene {
        WindowGroup {
            PantrixTheme { AppFrame() }
        }
    }
}
```

:::rows
- **Kenarlara kadar**: `PantrixScaffold`'un ve çubukların dolguları durum çubuğunun ve ana ekran göstergesinin arkasına uzanır, tuttukları ise onlardan uzak durur. Hiçbir ekran bir güvenli alan yazmaz.
- **Durum çubuğu**: Yazısı en dıştaki temayı izler: açık bir uygulamada koyu, koyu bir uygulamada açık. Onu kendisi ayarlayan bir uygulama `followSystemBars: false` verir.
- **SwiftUI'ın kendi sheet'leri**: Bir `.sheet` ve bir `fullScreenCover` temayı yanında götürür. UIKit kodunun yaptığı bir `UIHostingController` baştan başlar; ona da uygulamanın teması verilir.
:::

## Temanın sistemden aldıkları {#conventions}

:::table Kendiliğinden
| Ne | Bileşenler onunla ne yapar |
| --- | --- |
| Dokunma hedefi | 44 punto, iPad'de de: sıkışık bir yoğunluk onu küçültmez |
| Koyu görünüm | Uygulama söylemedikçe cihaz gibi açık ya da koyu |
| Hareketi Azalt | Kütüphanenin hiçbir şeyi hareket etmez: `theme.motion.duration(_:)` sıfırdır |
| Kontrastı Artır | Klavye odağının çevresindeki halka 2 yerine 3 punto kalınlığındadır |
| Renk Kullanmadan Ayırt Et | Bir grafik serilerini desenlerle de çizer |
| Dynamic Type | Yazı ölçeğinin her stili, satırıyla birlikte, büyür |
| Dil | iOS'un uygulamayı çalıştırdığı dil, Ayarlar'da uygulama için seçileni de; onunla sağdan sola |
:::

Bir uygulama kendi çizdiği bir şey için aynı ayarları SwiftUI'ın ortamından okur: `accessibilityReduceMotion`, `colorSchemeContrast`, `dynamicTypeSize`.

:::callout
**Bir tema uygulamanın bildiği bir dili konuşur.** Projesi yalnızca İngilizce'yi listeleyen bir uygulama Türkçe bir iPhone'da İngilizce çalışır, içindeki bileşenler de: [Diller ve sözler](/docs/guides/language).
:::

## Sürüme göre {#versions}

Kütüphane iOS 18'den başlayarak çalışır, bir ekran onun için sürüm denetlemez. iOS'un kendisinin başka türlü davrandığı yerde bileşenler onu izler:

:::table Ne değişir
| iOS | Orada farklı olan |
| --- | --- |
| 18 | Sağdan sola okunan bir ekranda bir e-posta adresi ya da bir sayı, sistemin kendi alanlarındaki gibi, alanının solunda durur |
| 26 ve üstü | Yazılan, ekranın okunmaya başladığı yandan başlar. Ekranı doldurmayan bir iPad penceresinin düğmeleri bir köşesinde durur, çubuklar da onlardan uzak kalır |
| 27.1 ve üstü | Katlanan bir iPhone'un katı ve dış ekranının çubuklara ayırdığı sütun okunur, iskeletler ikisini de kullanır |
:::

## Bir uygulamanın çizildiği her pencere {#windows}

Bir uygulama her zaman bütün ekran değildir: Split View'daki bir iPad'in yarısı, daraltılmış bir pencere, katlanan bir iPhone'un iç ekranı. `@Environment(\.pantrixWindow)` bir görünümün penceresidir; boyut sınıfını ve duruşunu söyler.

:::rows
- **Bir iPad**: `PantrixListDetailScaffold` 840 puntodan başlayarak iki, altında tek panel gösterir; ikisinin arasında kenardan geri kaydırma vardır.
- **Katlanan bir iPhone**: Kitap gibi tutulunca ya da masaya konunca iskeletler katta kendiliğinden buluşur, ekranın üstünde açılanlar da onun bir yarısında kalır.
- **Bir klavye**: Bir kısayol odak nerede olursa olsun duyulur, uygulama da hepsini tek bir listede tutar: [Klavye kısayolları](/docs/guides/keyboard-shortcuts).
- **Bir imleç**: iOS bir uygulamaya kendi imleç biçimlerini vermez. Bir paneli boyutlandıran tutamaç, bir izleme dörtgenine SwiftUI'ın hover efektiyle yanıt verir.
:::

:::callout
**Bir düzen cihazı değil pencereyi okur.** Split View'daki bir iPad bir telefonun penceresini verir, yan duran bir iPhone da kısadır: [Pencereye uyum](/docs/guides/adaptive).
:::

## Bir testin cihazında {#automation}

Etiketler, XCUITest'in ve Maestro'nun hem simülatörde hem cihazda bulduğu erişilebilirlik kimlikleridir. `PantrixTheme(testTagPolicy: .off)` onları yayımlanan bir derlemeye koymaz.

## Sırada ne var {#next}

:::cards
- [Formlar](/docs/forms): Alanlar, kurallar ve bir formun gönderilmesi.
- [Test](/docs/testing): Her koşuda aynı ekran.
- [Pencereye uyum](/docs/guides/adaptive): Boyut sınıfları, paneller ve katlar.
- [Sistemin çubukları](/docs/guides/system-bars): Uygulamanın üstündeki saat ve ana ekran göstergesi.
:::
