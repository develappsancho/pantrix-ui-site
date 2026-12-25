---
title: Giriş
description: Pantrix UI iOS, Swift ve SwiftUI ile yazılan bir uygulama için bir tasarım sistemi ve uyarlanabilir arayüz kütüphanesidir: iPhone, iPad ve katlanan iPhone, iOS 18'den başlayarak, yalnızca Apple'ın çatıları üstünde.
section: Başlarken
---

## Ne olduğu {#what}

:::facts
- Bileşenler: {{components}}, {{groups}} grupta
- Çalıştığı yer: iOS 18 ve üstü, iPhone ve iPad
- Üzerine kurulduğu: SwiftUI, Swift 6 ile
- Bağımlılık: yalnızca Apple'ın çatıları
- Diller: İngilizce, Türkçe, Arapça
- Lisans: Apache 2.0
:::

Tema iOS'un kendi alışkanlıklarını izler: 44 puntoluk dokunma hedefini, Dynamic Type'ı, Hareketi Azalt'ı, Kontrastı Artır'ı, uygulamanın okunduğu dili ve yönünü. Ekranın kodunda bunu söyleyen hiçbir şey yoktur.

```swift ShopApp.swift
import PantrixComponents
import PantrixFoundation
import SwiftUI

@main
struct ShopApp: App {
    var body: some Scene {
        WindowGroup {
            PantrixTheme {
                PantrixButton(String(localized: "Save"), tagKey: "save") { /* … */ }
            }
        }
    }
}
```

## İçinde ne var {#modules}

:::table Paketin ürünleri
- `PantrixComponents`: Düğmeler, metin alanları ve formlar, kaplar ve iskeletler, gezinme, bir ekranın üstünde açılanlar, tarihler ve veri
- `PantrixCharts`: Grafikler; yalnızca grafik çizen bir hedef için
- `PantrixFoundation`: Tema ve hazır ayarları, token'lar, pencere ve katları, diller ve sistemin hizmetleri: pano, dosyalar, paylaşım, kısayollar, dokunsal geri bildirim
- `PantrixTesting`: Bir uygulamanın testleri için: her koşuda aynı olan bir tema, sistem hizmetlerinin yerine geçenler, otomasyon etiketleri
:::

Aynı depoda iki komut da gelir, hiçbir şeyleri uygulamaya girmez: `pantrix-lint` derleyicinin geçirdiği yanlışları bulur, `pantrix-documents` kütüphaneyi bir kodlama asistanı için yazar.

## Nelere uyar {#principles}

:::rows
- **Yalnızca Apple'ın çatıları**: Paket başka hiçbir pakete dayanmaz. SwiftUI'ın düzeni, `NavigationStack` ve `ScrollView` olduğu gibi kalır, bileşenler onların arasında durur.
- **Cihaz değil pencere**: Bir düzen çizildiği pencereyi okur: boyut sınıfını, duruşunu, katlarını. Split View'daki bir iPad'in yarısı kendi başına bir penceredir.
- **Her kontrole bir etiket**: Her kontrol `tagKey`'inden `Component_key` diye etiketlenir, her dilde aynı: bir test, bir arayüz testi ve bir Maestro akışı onu bununla bulur.
- **Sesli okunur**: Her bileşen VoiceOver'a ne olduğunu, ne taşıdığını ve ne yaptığını söyler.
- **Sol ve sağ değil, baş ve son**: Her bileşen sağdan sola okunan bir dilde kendiliğinden döner.
:::

:::callout
**Adlar Pantrix UI'ınkilerdir.** Bileşenler, parametreleri, token'lar ve etiketler Compose Multiplatform kütüphanesindekilerdir, SwiftUI'ın kendi görünümleri gibi yazılmış hâlde. Kotlin'deki bir çağrı neye dönüşür: [ikisi yan yana](/docs/compatibility#moving).
:::

## Sırada ne var {#next}

:::cards
- [Kurulum](/docs/installation): Paket, ürünleri ve tema.
- [Tema](/docs/theming): Renk rolleri, yazı, şekiller ve bir markanın hazır ayarı.
- [iOS'ta](/docs/platforms): Temanın sistemden aldıkları ve bir uygulamanın çizildiği pencereler.
- [Rehberler](/docs/guides): Bir uygulamanın bir parçası sorundan teste nasıl yapılır.
:::
