---
title: Android'de
description: Uygulamayı çizen etkinlik, temanın sistemden kendiliğinden aldıkları, bir Android sürümünden ötekine neyin değiştiği ve bir uygulamanın çizildiği pencereler: bir telefonunki, bir tabletinki, bir katlananınki.
section: Başlarken
---

## Tek etkinlik, tek tema {#entry}

Etkinlik uygulamayı kenardan kenara çizer, tema da kökünde durur. Başka bir şey kurulmaz: tema içeriğe penceresini, dilini ve sistemin ayarlarını söyler.

```kotlin MainActivity.kt
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { PantrixTheme { App() } }
    }
}
```

:::rows
- **Çubukların altında**: `enableEdgeToEdge()` uygulamanın durum çubuğunun ve gezinme çubuğunun arkasına çizmesine izin verir. `PantrixScaffold` içeriğini onlardan ve ekran çentiğinden uzak tutar.
- **Çubukların ikonları**: Sistemi değil uygulamanın temasını izler: açık bir uygulamada koyu, koyu bir uygulamada açık. Çubuklarını kendisi ayarlayan bir uygulama `followSystemBars = false` verir.
- **Yeniden yapılmak**: Ekran dönünce ya da pencere değişince, manifest başka türlü söylemedikçe, Android etkinliği yeniden yapar. Bir ekranın `rememberSaveable` ile tuttuğu geri gelir.
:::

## Temanın sistemden aldıkları {#conventions}

:::table Kendiliğinden
| Ne | Bileşenler onunla ne yapar |
| --- | --- |
| Dokunma hedefi | 48dp, fareyle de: sıkışık bir yoğunluk onu küçültmez |
| Odak | Yalnızca klavye için görünen bir halka; yüksek karşıtlıklı metin açıkken daha kalın |
| Koyu mod | Uygulama söylemedikçe sistem gibi açık ya da koyu |
| Animasyonları kaldır | `PantrixTheme.motion`'ın her süresi sıfır |
| Yazı boyutu | Yazı ölçeği sp'dir ve onunla büyür |
| Dil | Sisteminki ya da Android 13'ün ayarlarında uygulama için seçileni; onunla sağdan sola |
| Dokunma geri bildirimi | Sistemin kendi sabitleriyle bir titreşim, ayarı izin verdikçe |
:::

Bileşenler kendi titreşimlerini çalar ve kendi odaklarını alır. Bir uygulama kendi çizdiği bir şey için aynı ayarları okur: `systemReduceMotion()`, `systemIsInHighContrast()`, `systemDifferentiatesWithoutColor()`.

## Sürüme göre {#versions}

Kütüphane Android 7.0'dan, API 24'ten başlayarak çalışır; uygulamadan desugaring istemez. Android'in kendisinin başka türlü davrandığı yerde bileşenler onu izler:

:::table Ne değişir
| Android | Orada farklı olan |
| --- | --- |
| 7.0 ve 7.1 | Tek bir yazı tipi dosyası her ağırlığın yerini tutar, kalını Android kendisi çizer |
| 8.0 ve üstü | Değişken bir yazı tipinin ağırlıkları dosyasından çizilir |
| 10 ve altı | Resim seçmek, fotoğraf seçici yerine yalnızca resimleri gösteren belge seçiciyi açar |
| 12 ve üstü | Bir uygulama panoyu okuyunca sistem okura söyler |
| 13 ve üstü | Kopyalananı sistem gösterir, bir kopyalama düğmesi bir şey daha demez; yalnızca uygulama için bir dil seçilebilir |
| 15 ve üstü | Onun için derlenmiş bir uygulama her durumda kenardan kenara çizilir |
:::

## Bir uygulamanın çizildiği her pencere {#windows}

Bir uygulama her zaman bütün ekran değildir: bölünmüş ekranın yarısı, bir tabletin masaüstü modunda bir pencere, bir katlananın iç ekranı. `PantrixTheme.window` onun olduğu penceredir; boyut sınıfını ve duruşunu söyler.

:::rows
- **Bir tablet**: `PantrixListDetailScaffold` 840dp'den başlayarak iki, altında tek panel gösterir; ikisinin arasında sistemin geri hareketi vardır.
- **Bir katlanan**: Kitap gibi tutulunca ya da masaya konunca iskeletler katta kendiliğinden buluşur, katmanlar da onun bir yarısında kalır.
- **Bir klavye**: Bütün pencerenin kısayolu, Ctrl+K, bir kez yazılır: [Klavye kısayolları](/docs/guides/keyboard-shortcuts).
- **Bir fare**: Boyutlandıran bir tutamaç çift yönlü bir ok gösterir: [Boyutlandırma imleçleri](/docs/guides/pointer-icons).
:::

:::callout
**Bir düzen cihazı değil pencereyi okur.** Bölünmüş ekrandaki bir tablet bir telefonun penceresini verir, yan duran bir telefon da kısadır: [Pencereye uyum](/docs/guides/adaptive).
:::

## Bir testin cihazında {#automation}

En dıştaki tema etiketleri Maestro'nun ve UI Automator'ın bulduğu kaynak kimlikleri yapar. Uygulamanın kendi `Popup`'ı ya da `Dialog`'u kendi başına bir penceredir ve kökünde `Modifier.pantrixAutomationRoot()` taşır.

## Sırada ne var {#next}

:::cards
- [Formlar](/docs/forms): Alanlar, kurallar ve bir formun gönderilmesi.
- [Test](/docs/testing): Her makinede aynı ekran.
- [Pencereye uyum](/docs/guides/adaptive): Boyut sınıfları, paneller ve katlar.
- [Temayı izleyen sistem çubukları](/docs/guides/system-bars): Uygulamanın kendi açık ya da koyu temasında çubuklar.
:::
