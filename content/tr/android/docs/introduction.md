---
title: Giriş
description: Pantrix UI Android, Jetpack Compose'la yazılan bir Android uygulaması için bir tasarım sistemi ve uyarlanabilir arayüz kütüphanesidir: telefonlar, tabletler, katlananlar ve Chromebook'lar, Android 7.0'dan başlayarak; Compose Foundation üzerine kurulu, Material bağımlılığı yok.
section: Başlarken
---

## Ne olduğu {#what}

:::facts
- Bileşenler: {{components}}, {{groups}} grupta
- Çalıştığı yer: Android 7.0 ve üstü, API 24
- Üzerine kurulduğu: Google'ın Compose'u, BOM 2026.12.00
- Bağımlılık: yalnızca Compose Foundation
- Diller: İngilizce, Türkçe, Arapça
- Lisans: Apache 2.0
:::

Tema Android'in kendi alışkanlıklarını izler: 48dp'lik dokunma hedefini, yalnızca klavye için görünen odak halkasını, geri hareketini, sistemin yazı boyutunu ve azaltılmış hareketini. Ekranın kodunda bunu söyleyen hiçbir şey yoktur.

```kotlin App.kt
import androidx.compose.ui.res.stringResource
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.theme.PantrixTheme

@Composable
fun App() {
    PantrixTheme {
        PantrixButton(text = stringResource(R.string.save), onClick = { /* … */ }, tagKey = "save")
    }
}
```

## İçinde ne var {#modules}

:::table Modüller
- `com.pantrixui.android:components`: {{components}} bileşen: öğeler, girdiler, tarihler, kaplar, gezinme, katmanlar, veri ve grafikler. `foundation` ve `annotations`'ı da getirir
- `com.pantrixui.android:foundation`: Tema ve hazır ayarları, token'lar, pencere ve katları, diller ve cihazın hizmetleri: pano, dosyalar, paylaşım, kısayollar, dokunsal geri bildirim
- `com.pantrixui.android:testing`: Bir uygulamanın testleri için: etiketle bulmak, her makinede aynı olan bir tema, cihaz hizmetlerinin yerine geçenler
- `com.pantrixui.android:material3`: Material 3'e iki yönlü köprü, ekran ekran geçen bir uygulama için
- `com.pantrixui.android:detekt-rules`: Bir uygulamanın uyduğu kurallar, kendi detekt'i için
- `com.pantrixui.android:mcp`: Kütüphaneyi bir kodlama asistanına öğreten MCP sunucusu ve belgeler
:::

## Nelere uyar {#principles}

:::rows
- **Material yok**: Kütüphane yalnızca Compose Foundation'a dayanır. Material 3'ü tutan bir uygulama iki temayı `com.pantrixui.android:material3` ile köprüler.
- **Cihaz değil pencere**: Bir düzen çizildiği pencereyi okur: boyut sınıfını, duruşunu, katlarını. Bölünmüş ekranın yarısı kendi başına bir penceredir.
- **Her kontrole bir etiket**: Her kontrol `tagKey`'inden `Component_key` diye etiketlenir, her dilde aynı: bir test ve bir Maestro akışı onu bununla bulur.
- **Sesli okunur**: Her bileşen TalkBack'e ne olduğunu, ne taşıdığını ve ne yaptığını söyler.
- **Sol ve sağ değil, baş ve son**: Her bileşen sağdan sola okunan bir dilde kendiliğinden döner.
:::

:::callout
**Adlar Pantrix UI'ınkilerdir.** Bileşenler, parametreleri, token'lar ve etiketler Compose Multiplatform kütüphanesindekilerle aynıdır, kendi paketlerinde. Bir ekran birinden ötekine import'larıyla ve kaynaklarıyla taşınır: [neyin değiştiği](/docs/compatibility#moving).
:::

## Sırada ne var {#next}

:::cards
- [Kurulum](/docs/installation): Depo, bağımlılık ve tema.
- [Tema](/docs/theming): Renk rolleri, yazı, şekiller ve bir markanın hazır ayarı.
- [Android'de](/docs/platforms): Etkinlik, sistemin ayarları ve sürümden sürüme değişenler.
- [Rehberler](/docs/guides): Her uygulamanın karşılaştığı sorunlara yanıtlar.
:::
