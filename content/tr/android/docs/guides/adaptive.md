---
title: Pencereye uyum
description: PantrixTheme'in içeriğine verdiği pencere bilgisi: ne olduğu, nereden geldiği, nasıl okunduğu ve testte nasıl sabitlendiği.
---

Bir ekran ya da bileşen yazarken hangi yardımcının nasıl kullanılacağı, çalışan üç örnek vakayla [Hangi pencere yardımcısı, ne zaman](/docs/guides/adaptive-usage) belgesindedir. Bir arayüzün pencereye uyarken tutacağı kurallar [Uyarlanabilir arayüzün kuralları](/docs/guides/adaptive-rules) belgesindedir.

## 1. Ne veriyor? {#what-does-it-give}

`PantrixTheme` kullanan her ekran, çizildiği pencereyi hazır bulur. Ayrı bir sarmalayıcı ya da kurulum yoktur:

```kotlin
PantrixTheme {
    val window = PantrixTheme.window

    window.widthClass                 // Compact, Medium, Expanded, Large, ExtraLarge
    window.heightClass                // Compact, Medium, Expanded
    window.size                       // DpSize
    window.posture.isBook             // yarı açık, menteşe dikey
    window.posture.isTabletop         // yarı açık, menteşe yatay
    window.posture.separatingFold     // içeriğin üstünden geçmemesi gereken menteşe, yoksa null
    window.paneCount()                // yan yana kaç panele yer var: 1, 2 ya da 3 (10. bölüm)
    window.breakpoints                // sınıfların başladığı sınırlar

    PantrixTheme.layout.margin        // sayfanın kenar boşluğu, pencerenin sınıfına göre
    PantrixTheme.layout.gutter        // sütunların ve panellerin arası
}
```

Türler `com.pantrixui.android.foundation.adaptive` paketindedir. Bakılan şey cihaz ya da ekran değil, **penceredir**: bölünmüş ekrandaki ya da bir tablette veya Chromebook'ta kendi penceresindeki uygulama o pencere kadar geniştir.

:::sketch adaptive
:::

## 2. Sınıflar ve sınırlar {#classes-and-breakpoints}

:::table
| Genişlik sınıfı | Genişlik (dp) | Nerede görülür |
| :--- | :--- | :--- |
| `Compact` | < 600 | Dikey telefon, katlanabilirin kapak ekranı |
| `Medium` | 600–839 | Açık katlanabilir, dikey tablet, bölünmüş ekran |
| `Expanded` | 840–1199 | Yatay tablet, yatay telefonların çoğu |
| `Large` | 1200–1599 | Büyük tablet, Chromebook penceresi |
| `ExtraLarge` | ≥ 1600 | Harici ekran, geniş Chromebook penceresi |
:::

:::table
| Yükseklik sınıfı | Yükseklik (dp) | Nerede görülür |
| :--- | :--- | :--- |
| `Compact` | < 480 | Yatay tutulan telefon |
| `Medium` | 480–899 | Dikey telefon, yatay tablet |
| `Expanded` | ≥ 900 | Dikey tablet |
:::

Sınırlar Android'in pencere boyutu sınıflarıdır ve `PantrixBreakpoints`'te durur. Sınıflar sıralıdır; "şu genişlikten itibaren" bir karşılaştırmadır:

```kotlin
if (window.widthClass >= WindowWidthClass.Expanded) ListBesideDetail() else ListAlone()
```

## 3. Yardımcılar: değer seçmek ve sormak {#helpers-choosing-a-value-and-asking}

Bir ekranın en sık yazdığı seçimler ve sorular için yardımcılar vardır. Hepsi `com.pantrixui.android.foundation.adaptive` paketindedir ve pencerenin zaten söylediği bir şeye ad verir.

```kotlin
val window = PantrixTheme.window

// Değer seçenler: verilmeyen sınıf bir küçüğünün, verilmeyen duruş `flat`'in değerini alır
val columns = window.byWidth(compact = 2, medium = 4)                    // 2, 4, 4, 4, 4
val barHeight = window.byHeight(compact = 44.dp, medium = 56.dp)
val panes = window.byPosture(flat = 1, book = 2, tabletop = 2)

// Sorular
window.isNarrow       // genişlik Compact: dikey telefon
window.isShort        // yükseklik Compact: yatay telefon

// Composable içinde kısa yazım
val cardPadding = responsive(compact = 12.dp, medium = 16.dp, large = 20.dp)  // PantrixTheme.window.byWidth(...) ile aynı
val threeColumns = rememberWindowIsAtLeast(1000.dp)                      // sınıfların başlamadığı bir genişlik

// Bileşenin kendi yeri: kutu, verilen yeri bir pencere gibi söyler
BoxWithPantrixWindow(modifier) { box -> if (box.isNarrow) OrderList() else OrderTable() }
```

:::table
| Yardımcı | Ne söyler | Ne zaman yeniden kurar |
| :--- | :--- | :--- |
| `byWidth(compact, medium, expanded, large, extraLarge)` | Genişlik sınıfının değeri | Sınıf değişince |
| `byHeight(compact, medium, expanded)` | Yükseklik sınıfının değeri | Sınıf değişince |
| `byPosture(flat, book, tabletop)` | Duruşun değeri: kitapta `book`, masada `tabletop`, öteki her durumda `flat` | Duruş değişince |
| `isNarrow` | Genişlik sınıfı `Compact` mı | Sınıf değişince |
| `isShort` | Yükseklik sınıfı `Compact` mı | Sınıf değişince |
| `responsive(...)` | Temanın penceresinin `byWidth`'i | Sınıf değişince |
| `rememberWindowIsAtLeast(width)` | Pencere en az `width` genişliğinde mi | Pencere o genişliği geçerken |
| `BoxWithPantrixWindow { box -> … }` | Bileşene verilen yer, bir pencere olarak (10. bölüm) | İçeriğin okuduğu sınıf değişince |
:::

Notlar:

*   **"Şu sınıftan itibaren" için yardımcı yok, çünkü gerekmiyor:** sınıflar sıralıdır. `window.widthClass >= WindowWidthClass.Expanded`, `<=` ve aralık (`in WindowWidthClass.Medium..WindowWidthClass.Expanded`) aynı işi görür.
*   **`responsive` yalnızca genişliğe bakar** ve yalnızca composable içinde çağrılır. Yükseklik için, ya da composable olmayan bir yerde (ölçüm, bir geri çağrı), pencerenin kendisine sor: `byHeight`, `byWidth`.
*   **`rememberWindowIsAtLeast` tek bir ekranın özel eşiği içindir.** Bütün düzenler aynı genişliklerde değişiyorsa sınırları değiştir (9. bölüm).
*   **Bir bloğu yalnızca bazı sınıflarda göstermek için düz `if` yeter.** Aynı içeriği sınıfa göre iki ayrı yerden çağırma: sınıf değişince içeriğin hatırladıkları (seçim, kaydırma, yazılan metin) sıfırlanır. Tek yerden çağır, değerleri sınıfa göre seç.

## 4. Yükseklik: yatay telefon {#height-a-landscape-phone}

Düzeni genişlik seçer. Yükseklik, üst üste dizmeye yer olup olmadığını söyler.

Yatay tutulan telefon genişliğiyle `Medium` ya da `Expanded` çıkar (411 dp'lik bir telefon: 891 × 411 dp), ama yüksekliği `Compact`'tır: enine uzanan her çubuk ekranın yedide birini alır. Yüksekliği `Compact` olan pencerenin kuralı:

*   Düzeni yine genişlik seçer: navigasyon yanda durur, 840 dp'den genişse liste ve detay yan yana gelir.
*   Yandaki navigasyon kısa pencereye sığan kadar öğe taşır.
*   Altta sabit çubuk olmaz: ana aksiyon başlıktadır.
*   Alttan açılan sheet olmaz: menüler popover, formlar yan sheet'tir.
*   Masa duruşu bu kuralın dışındadır: orada alt yarı kontrollerin yeridir.

Bugün bu kuralın bileşenlerde karşılığı olan tek maddesi ilki: `PantrixScaffold` navigasyonu 600 dp'den itibaren yana alır, yatay telefonda da. Öteki maddeler için kütüphane yalnızca sorulacak değeri (`heightClass`) veriyor; bileşenler geldikçe kuralı kendileri uygulayacak.

## 5. Boyut nereden geliyor? {#where-does-the-size-come-from}

Tema ölçüm yapmaz; boyutu Compose'un kendi pencere bilgisinden (`LocalWindowInfo`) okur:

:::table
| Platform | Okunan boyut | İlk kompozisyon |
| :--- | :--- | :--- |
| Android | Etkinliğin penceresi, sistem çubukları dahil; bölünmüş ekranda ve kendi penceresinde o pencere | Doğru boyutla başlar |
:::

Android'de ilk kompozisyon pencerenin boyutunu, etkinliğinkini, zaten bilir. `remember` ya da `rememberSaveable` ile saklanan bir sınıf yine de pencere değişince, bölünmüş ekranda, çevrilen ya da katlanan bir telefonda, bayatlar: sınıfı her seferinde `PantrixTheme.window`'dan oku ve ilk kompozisyonda bir kez çalışan bir kararı (başlangıç sayfası gibi) ona bağlama.

## 6. Duruş nereden geliyor? {#where-does-the-posture-come-from}

*   **Android:** Jetpack WindowManager'ın `FoldingFeature`'ından. Uygulamaya yeni kütüphane girmez: Compose UI, Android'de WindowManager'a zaten bağlıdır. Window extensions 9 ve sonrası olan cihazda menteşe ilk kompozisyonda hazırdır; daha eskisinde ilk kompozisyon düzdür ve menteşe hemen ardından gelir.

Menteşeyi kendi okuyan bir uygulama duruşunu verir:

```kotlin
PantrixTheme(window = rememberPantrixWindow(posture = myPosture)) { … }
```

:::table
| Duruş | Nasıl anlaşılır | `posture` |
| :--- | :--- | :--- |
| Düz açık | Menteşe var, ekran tek parça | `folds` dolu, `separatingFold` null |
| Kitap | Yarı açık, menteşe dikey | `isBook` |
| Masa | Yarı açık, menteşe yatay | `isTabletop` |
| Kapalı | Kapak ekranı | `WindowPosture.Flat`, pencere `Compact` |
:::

Menteşenin yeri `separatingFold.bounds`'tadır: piksel cinsinden, pencerenin koordinatlarında. Çevresinde dokunulanların boş bıraktığı şerit `clearance`'tır: Android'de `bounds`'un kendisidir.

## 7. Yeniden kurulma (recomposition) {#recomposition}

`PantrixTheme.window` tema durdukça aynı nesnedir; değerleri sorulduğunda okunur.

*   `widthClass` ya da `heightClass` okuyan, **yalnızca sınıf değişince** yeniden kurulur. Yardımcılar da böyledir (3. bölümdeki tablo).
*   `size` okuyan **her değişimde** kurulur: kendi penceresi büyütülerek sürüklenirken her pikselde.

Bu yüzden düzenler sınıfı okur. Sınıflara uymayan bir genişlik soracaksan `window.size.width >= 1000.dp` yazma, `rememberWindowIsAtLeast(1000.dp)` kullan: yalnızca pencere o genişliği geçerken yeniden kurar. Boyutun kendisi gerekiyorsa onu küçük, kendi composable'ında oku; demo'daki `AdaptiveWindowSamples` böyle yapar.

## 8. Pencereyi sabitlemek {#fixing-the-window}

Gerçek pencerenin doğru cevap olmadığı yerler:

```kotlin
// Test ve önizleme: düzeni belli bir boyutta görmek
PantrixTheme(window = PantrixWindow(DpSize(700.dp, 900.dp))) { … }

// Ekranın bir parçası: içeriği pencereye değil kendi paneline uysun
CompositionLocalProvider(LocalPantrixWindow provides PantrixWindow(DpSize(360.dp, 900.dp))) { … }
```

*   **Gömülü Compose:** View'lardan bir ekranın bir bölümüne yerleştirilen `ComposeView`'da pencere o bölümden geniştir. Bölümün boyutunu `PantrixWindow(...)` ile ver.
*   **İç içe tema:** kendisine pencere verilmeyen bir tema, dıştakinin penceresini kullanır. Testin sabitlediği pencere, içerideki koyu temada kaybolmaz. Yalnızca pencere değil: içteki tema, verilmeyen her ayarı dıştakinden alır (aşağıda).
*   **Tema yokken:** `PantrixTheme.window` yine cevap verir: Compose'un penceresi, varsayılan sınırlarla, düz.

**Testlerde pencere Robolectric'inkidir:** bir test `robolectric.properties`'in verdiği odada çizer (`qualifiers`; Robolectric'in kendisininki 320 × 470 dp'dir, `Compact`). Sınıfa bağlı bir davranışı deneyen test penceresini yukarıdaki gibi sabitlemeli; yoksa aynı test başka bir yapılandırmada başka sonuç verir.

### İç içe tema: ekranın bir bölümü farklıysa

Açık bir ekranın koyu bir paneli ya da ferah bir sayfadaki sıkışık bir tablo, temanın içinde ikinci bir temadır. İçteki tema, **kendisine verilmeyen her ayarı dıştakinden alır**; verdiği onun olur:

```kotlin
PantrixTheme(
    locale = PantrixLocale.Turkish,
    analytics = myAnalytics,
    platform = PantrixPlatform.of(highContrast = true)
) {
    Page()
    PantrixTheme(darkTheme = true) {        // koyu panel: yalnızca renkler değişir
        PantrixSurface {                    // koyu zemini tema değil, içindeki surface çizer
            PantrixButton(text = "Kaydet", onClick = save)
            // kalın odak halkası, "Yükleniyor" Türkçe, tıklama myAnalytics'e gider
        }
    }
    PantrixTheme(density = PantrixDensity.Compact) {   // sıkışık tablo: yalnızca yoğunluk değişir
        OrdersTable()
    }
}
```

Örnek uygulamada bunun sayfası var: **İç içe tema** (`pantrixui-android://page/theme-inside-another`). Koyu bölümü, sıkışık bölümü ve başka dilde bölümü gösterir; her birinde temanın değerleri yazar ve sayfanınkinden farklı olan satır "(değişti)" diye işaretlenir.

*   **Tema zemin çizmez.** İçteki tema yalnızca değerleri değiştirir; koyu zemini içine konan `PantrixSurface` ya da kart çizer. Zemin olmadan koyu temanın açık renkli metni açık sayfanın üstünde kalır.
*   **Tema düzen de değildir.** İçteki temanın içeriğini, temanın içinde durduğu düzen (`Column`, `Row`) yerleştirir; içteki tema araya kutu koymaz. Test etiketlerini otomasyona açan kutu en dıştaki temanındır.
*   **Devralınanlar:** platform, yoğunluk, boşluk ve düzen ölçüleri, şekiller, tipografi, hareket, yükseklik (elevation), dil ve metinler, stiller, bileşen override'ları, test etiketi politikası, analytics, haptics ve pencere.
*   **Renkler:** içteki tema dıştaki kadar koyudur ve onun renklerini korur (bir markanınkileri de). `darkTheme` ile tersi söylenirse o türdeki seti alır: dıştaki görünüm bir preset ile kurulduysa preset'in koyu (ya da açık) setini, kurulmadıysa Pantrix'in kendi setini. Preset'siz bir markanın koyu seti `colors` ile verilir.
*   **Yoğunlukla ölçeklenenler** (boşluk, düzen ölçüleri, dokunma hedefi) içteki temanın kendi yoğunluğuyla bir kez ölçeklenir; dıştakinin üstüne ikinci kez değil.
*   **Dil değişirse** metinler o dilinkilerdir; dıştaki temaya elle verilmiş metinler yalnızca dil aynıyken korunur.
*   **Preset'li tema** (`PantrixTheme(preset = …)`) preset'in söylediği dört şeyi (renk, tipografi, şekil, bileşen override'ları) preset'ten, gerisini dıştakinden alır. O da dıştaki tema kadar koyudur: koyu bir temanın içinde, sistem açık olsa bile preset'in koyu renkleriyle çizilir. Kökte, yani hiçbir temanın içinde değilken sistemi izler.
*   **Arada `ProvidePantrixStyles` varsa** içteki tema o noktada geçerli olan stilleri alır: dıştaki temanınkileri ve aradaki her sağlayıcınınkileri.

## 9. Kendi sınırların {#your-own-breakpoints}

```kotlin
PantrixTheme(window = rememberPantrixWindow(breakpoints = PantrixBreakpoints(medium = 640.dp))) { … }
```

Genişlikler ve yükseklikler küçükten büyüğe sıralı olmalıdır; değilse `PantrixBreakpoints` hata fırlatır.

Pencere, sınıflandığı sınırları söyler: `PantrixTheme.window.breakpoints`. Bileşenler de onlarla sınıflanır: `BoxWithPantrixWindow` sınırları etkin pencereden alır. Bir boyutu elle sınıflayan kod aynısını yapar:

```kotlin
val pane = PantrixWindow(paneSize, breakpoints = PantrixTheme.window.breakpoints)
```

## 10. Panel olan bileşen pencereye sormaz {#a-component-that-is-a-pane-does-not-ask-the-window}

Pencere, sayfa düzeyindeki kararlar içindir. Kendisi bir panel olan bileşen (scaffold, iki panel, ileride sheet'ler) pencereye sormaz, kendisine verilen yeri ölçer: dar bir panelin içindeki bileşen için pencere hâlâ geniştir. `PantrixScaffold` böyledir: navigasyonu kendi genişliği 600 dp'ye varınca yana alır.

Bir bileşen kendisine verilen yeri `BoxWithPantrixWindow` ile öğrenir. Kutu `BoxWithConstraints`'in üstüne kuruludur ve alabileceği en fazla yeri bir `PantrixWindow` olarak verir: ekranın pencereye sorduğu her şey (`isNarrow`, `byWidth`, `widthClass >= …`) kutuya sorulur.

```kotlin
@Composable
fun OrdersTable(orders: List<Order>, modifier: Modifier = Modifier) {
    BoxWithPantrixWindow(modifier) { box ->
        if (box.isNarrow) OrderList(orders) else OrderGrid(orders, showDate = box.widthClass >= WindowWidthClass.Expanded)
    }
}
```

*   **Sınırlar pencereninkilerdir.** Kutu, etkin pencere hangi sınırlarla sınıflanıyorsa onlarla sınıflanır; bileşenin kendi eşikleri varsa `breakpoints` parametresiyle verilir.
*   **İçerik her boyutta yeniden kurulmaz.** `BoxWithConstraints`'in içeriği kutu her boyut değiştirdiğinde yeniden kurulur. Buradaki içerik, okuduğu sınıf değişince kurulur; `box.size` okuyan her değişimi izler. Kutu, yeri değişirken aynı nesnedir.
*   **Kaydırılan sayfada yükseklik sınırsızdır.** Kutunun yükseklik sınıfı `Expanded` okunur, `isShort` hiç `true` olmaz: genişliği kutuya, yüksekliği pencereye sor.
*   **Kutu düzdür.** Menteşe pencerenindir: duruşu pencereye sor. Kutunun neresinden geçtiğini `rememberFoldsInNode()` söyler (aşağıda).
*   **`PantrixTheme.window` ve `responsive` kutunun içinde de pencereye sorar.** İçindeki her şey kutuya sorsun isteniyorsa (içeriği kendi başına bir ekran olan bir panel) kutu elden verilir: `CompositionLocalProvider(LocalPantrixWindow provides box) { … }`.
*   **İç ölçüsü sorulamaz.** `BoxWithConstraints` gibi içeriğini ölçülürken kurar; `IntrinsicSize` ile boyutlanan bir satırın ya da sütunun içine konmaz.

Duruş bunun dışındadır, çünkü pencerenin özelliğidir. **Masa duruşunda** (yarı açık, menteşe yatay) scaffold navigasyonu genişlik ne olursa olsun altta tutar: alt yarı ellerin olduğu yerdir ve yandaki bir sütun menteşenin üstünden geçerdi.

*   Kural, menteşe scaffold'un içinden geçiyorsa geçerlidir. Pencerenin iki yarısından da uzun olan bir scaffold bir yarıya sığamaz, yani menteşe içinden geçer; bir yarıya sığan scaffold oradaki bir panel sayılır ve genişliğine uyar.
*   Uygulamanın kendi koyduğu `sideBar` yerinde kalır; yalnızca yer değiştiren `navigation` taşınır.
*   Navigasyon ve içerik taşınırken tek bir kompozisyon olarak kalır: hatırladıkları yerindedir.

### İki panel ve menteşe

Kaç panel gösterileceği sayfa düzeyinde bir karardır ve pencereye sorulur. Panellerin nerede ayrılacağı ise panellerin durduğu yere bağlıdır ve oraya sorulur.

```kotlin
val panes = PantrixTheme.window.paneCount()      // Compact ve Medium 1, Expanded 2, Large'dan itibaren 3 (maxPanes ile sınırlı)

if (panes >= 2) {
    PantrixTwoPane(
        first = { Inbox(onOpen = { opened = it }) },
        second = { Message(opened) },
        modifier = Modifier.fillMaxSize(),
        firstSize = PaneSize.Fixed(360.dp)       // ya da PaneSize.Fraction(0.4f); varsayılanı yarı yarıya
    )
} else {
    if (opened == null) Inbox(onOpen = { opened = it }) else Message(opened)
}
```

*   **`paneCount(maxPanes = 2)`:** genişliğe göre 1, 2 ya da 3; kitap duruşunda (ya da iki ekranı ayıran dikey menteşede) her genişlikte en az 2. Masa duruşunda menteşe yataydır ve yan yana panelleri ayırmaz: sayı genişliğe göredir.
*   **`PantrixTwoPane` hep iki paneli çizer.** Yan yana (`TwoPaneOrientation.SideBySide`) ya da alt alta (`Stacked`). Birincinin payı `firstSize`, aradaki boşluk `gap`'tir; varsayılanı `PantrixTheme.layout.gutter`.
*   **Menteşede buluşur.** Panellerin durduğu yönde yeri ayıran bir menteşe (yan yana paneller için dikey, alt alta paneller için yatay) yerin içinden geçiyorsa paneller tam orada ayrılır ve aradaki boşluk menteşenin `clearance`'ıdır. Pay da boşluk da o zaman geçmez.
*   **Okuma yönü.** Sağdan sola bir dilde yan yana panellerin birincisi sağdadır. Menteşe ekranda olduğu yerde kalır.
*   **Tutamaç.** `onFirstSizeChange` verilince boşlukta bir tutamaç durur: parmak, işaretçi, ok tuşları ve ekran okuyucu birinci paneli onunla büyütür ve küçültür, boyut `firstSize`'ın türünde bildirilir ve uygulama onu geri verir. Çubuğu `handleColors`'la (`PaneHandleColors`) kendi renklerini alır. Boşluktan geniş şeridin bölmelerin kenarına taşmasını aşağıdaki liste-ayrıntı tutamacı anlatır; ikisi aynı parçadır. Yeri ayıran bir menteşe varsa tutamaç yoktur.
*   **Her panel bir pencere.** Çift, her panelin içeriğine panelin yerini pencere olarak verir, aşağıdaki iskeletler gibi: dar bir paneldeki `PantrixTheme.window` ve `PantrixTheme.layout` panelin genişliğini söyler. Duruş pencerenindir. Pencereyi dolduran bir çift panellerine yerlerini hemen söyler; pencerenin bir bölümünü alan bir çiftte panel yerini yerleştirildikten bir kare sonra öğrenir: panelin sınıfı okunduğu yerde kullanılır, ilk değeri saklanmaz.
*   **Yer.** Bölünme yönünde yer sınırlı olmalıdır (kaydırılan bir sütunun içinde alt alta iki panel olmaz). Öteki yönde sınırsızsa çift uzun olan panel kadardır.
*   **Durum.** Panel sayısı değişince bir panelin içeriği başka bir yerden çağrılır ve yeniden kurulur. Kalması gereken (kaydırma yeri, seçim) panelin üstünde hatırlanır ve ona verilir: `val scroll = rememberScrollState()`.

Kendi düzenini menteşeye göre yazan, menteşeyi düğümünün kendi koordinatlarında okur:

```kotlin
val folds = rememberFoldsInNode()
Layout(content, modifier.then(folds.modifier)) { measurables, constraints ->
    val fold = folds.separatingFold          // bu düğümü kesen ve ayıran menteşe, yoksa null
    // fold.bounds ve fold.clearance pikseldir ve düğümün sol üst köşesinden ölçülür
    …
}
```

`folds` düğüm yer değiştirdikçe (sayfa kaydırılırken de), pencere değiştikçe ve cihaz katlandıkça yeniden okunur ve ölçen düzen yeniden ölçülür. Düğümü kesmeyen menteşe listede yoktur; düğümün kenarından geçen bir çizgi onu kesmez.

**Önizleme ve testte katlanan bir pencere:** `PantrixWindowFrame(window, modifier) { … }` bir kutuyu kendi başına pencere yapar. İçindekiler `PantrixTheme.window` ile verilen pencereyi okur; menteşesi kutunun sol üst köşesinden ölçülür, kutu ekranda nerede olursa olsun. Kutu ölçeklenmiş bir katmanda küçük çizilse de menteşe içerikle birlikte ölçeklenir. `window = null` kutunun içinde durduğu pencereyi geçirir: gerçek pencereyi uydurulmuş pencerelerle birlikte sunan bir seçici, içeriği her seçimde aynı yerden çağırır ve durumu kaybolmaz. Örnek uygulamanın kartlarındaki "Kitap" (951 × 669, dikey menteşe) ve "Masa" (669 × 951, yatay menteşe) pencereleri böyle çizilir; iPhone Duo'nun iç ekranının ölçüleridir.

```kotlin
val book = with(LocalDensity.current) {
    val x = 475.5.dp.toPx(); val h = 669.dp.toPx(); val pad = 20.dp.toPx()
    PantrixWindow(
        DpSize(951.dp, 669.dp),
        posture = WindowPosture(listOf(WindowFold(
            bounds = Rect(x, 0f, x, h), orientation = FoldOrientation.Vertical,
            isHalfOpened = true, isSeparating = true, isOccluding = false,
            clearance = Rect(x - pad, 0f, x + pad, h)
        )))
    )
}
PantrixWindowFrame(book, Modifier.size(951.dp, 669.dp)) { InboxScreen() }
```

### Liste ve ayrıntı: `PantrixListDetailScaffold`

Bir liste ve listede açılan öğenin ayrıntısı en sık görülen uyarlanan düzendir: gelen kutusu, ayarlar, kişiler, dosyalar. Yukarıdaki `if (panes >= 2) … else …` kodunu her ekran yeniden yazmasın diye `PantrixListDetailScaffold` panel sayısını, tek paneldeki geçişi ve geri hareketini, odağı, menteşeyi ve listenin genişliğini kendisi yönetir.

```kotlin
val inbox = rememberListDetailState()                    // açık öğe, ekstra panel, listenin genişliği; kaydedilir

PantrixListDetailScaffold(
    state = inbox,
    list = { Messages(onOpen = { id -> inbox.select(id) }) },
    detail = { id ->
        // Tek panelde ayrıntı listenin yerindedir: geri düğmesi yalnızca o zaman durur.
        Message(id, onBack = if (isSinglePane) ({ inbox.back() }) else null)
    },
    modifier = Modifier.fillMaxSize(),
    emptyDetail = { PantrixText("Bir ileti seç") },           // iki panelde, açık öğe yokken
    listTitle = "Gelen kutusu",                               // ekran okuyucuya panellerin adı
    detailTitle = { id -> subjectOf(id) },
    extra = { id -> History(id, showHeader = !isExtraInSheet) },  // isteğe bağlı üçüncü panel
    extraTitle = "Geçmiş",
    resizable = true                                          // listenin genişliği sürüklenir
)
```

*   **Panel sayısı kendi yerine göre.** Scaffold pencereye değil kendi kutusuna sorar (yukarıdaki kural): `Compact` ve `Medium` bir panel, `Expanded`'dan itibaren iki, `Large`'dan itibaren `extra` verilmişse üç. Stilin `besideFrom`'u ikisini başka bir sınıftan başlatır: `Medium` dik tutulan bir tablette de yan yana tutar, `Large` geniş bir yere kadar tek panelde bırakır. Kutuyu dikey kesen ve ayıran bir menteşe her genişlikte iki panel yapar. Kutunun içinden geçen ama düz duran dikey bir kat yeri, sonuna kadar açılmış bir katlanabilir, listeye ve ayrıntıya en az genişlikleri (`minListWidth`, `minDetailWidth`) kalıyorsa iki panel yapar: yanında bir ray duran böyle bir ekran scaffold'a `Expanded`'dan az yer bırakır. Kat yeri o zaman hiçbir şeyi ayırmaz; liste kendi genişliğindedir, tutamaç da durur.
*   **Tek panel.** Açık öğe yokken liste görünür. `select(key)` ayrıntıyı listenin yerinde açar, sondan kayarak gelir. Geri tuşu ve geri hareketi `back()`'i çağırır. Bunlar `androidx.navigationevent`'ten gelir: Compose geri hareketini oradan verir, Android'in öngörülü geri hareketini ilerleyişiyle birlikte. Ayrıntı parmağı izleyerek kayar, yarıda bırakılırsa yerine döner.
*   **Birkaç scaffold, bir geri.** Bir ekranda birden çok scaffold tek panelde ayrıntı gösteriyorsa (bir katalog sayfası, bir ekranın birkaç kartı) geri en son açılan ayrıntıyı kapatır: scaffold'un geri dinleyicisi her açılan öğede yeniden kaydedilir ve geri olayını en son kaydedilen dinleyici alır. Ekrandan kaydırılmış bir scaffold'un açık ayrıntısı da sırası gelince geriyi alır.
*   **İki panelde geri uygulamanındır.** Scaffold'un geri dinleyicisi yalnızca tek panelde ve bir öğe açıkken çalışır; öteki durumlarda geri, sayfanın kendi gezinmesine (Navigation 3'ün geri yığınına) gider.
*   **Odak gösterilen panelle gider.** Klavyeyle listeden açılan bir öğede odak ayrıntıya geçer; geri dönülünce açılan öğeye döner (`focusRestorer`). Dokunmayla açılınca odağa dokunulmaz: yazı alanına geçen odak klavyeyi açardı.
*   **Gösterilmeyen panel yerleştirilmez.** Tek panelde gizli olan liste kompozisyonda kalır ama yerleştirilmez: klavye de ekran okuyucu da onu atlar, kaydırma yeri ve hatırladığı her şey yerindedir. Bir panelden ikiye geçince liste ve ayrıntı aynı yerden çağrılır, durumları kaybolmaz.
*   **Anahtarlar.** Öğeler kaydedilebilen, her dilde aynı `String` anahtarlarla anılır. Ayrıntı her anahtar için yeniden kurulur: ayrıntının düzenlediğini (bir ayarın değeri, bir taslak) uygulamanın durumunda tut, ayrıntının içinde değil.
*   **Ekstra panel.** `showExtra()` onu üç panele yer varsa ayrıntının yanında, sonda (`extraWidth`) açar. Yoksa scaffold'un kendi yerinde çizilen bir yan sheet'te ayrıntının üstüne sondan kayarak gelir: başlığı `extraTitle`, yanında bir kapatma düğmesi, altında yalnızca scaffold'u örten bir scrim. Scrim'e basmak, geri tuşu ve Escape onu kapatır (geri önce sheet'i, sonra ayrıntıyı kapatır). Klavyenin odağı sheet'e girer, o açıkken arkadaki panellere geçmez ve ekran okuyucu onları okumaz; kapanınca odak ayrıntıda geldiği yere döner. Sheet ayrı bir pencere değildir: ekstra panel iki yerde de aynı kompozisyondur ve yer değişince hatırladığı (`remember` da) kalır. Genişliği `extraWidth`'tir, scrim'den başta bir dokunma hedefi kadar yer kalacak kadar daralır; görünüşü (köşeler, gölge, renkler, scrim) `SheetStyle` ve sheet'in renkleridir. `isExtraInSheet` sheet'te kendi başlığını çizmemeyi seçtirir; `back()` ekstra paneli de kapatır.
*   **Her panel bir pencere.** Scaffold her panelin içeriğine panelin yerini pencere olarak verir (yukarıdaki "kutuyu elden ver" kuralı): paneldeki `PantrixTheme.window`, `isNarrow`, `byWidth`, `responsive` ve `PantrixTheme.layout` panelin genişliğine göre cevap verir. 900 dp'lik bir yerde 360 dp'lik liste de 524 dp'lik ayrıntı da `Compact`'tır. Duruş pencerenin kalır: paneldeki bir `PantrixTwoPane` kat yerini yine bulur.
*   **Ekran okuyucu.** Her panel tek bir grup olarak okunur. `listTitle`, `detailTitle` ve `extraTitle` panellere ad verir (`paneTitle`); Android'de TalkBack görünür olan panelin adını söyler.
*   **Tutamaç.** `resizable = true` panellerin arasına bir tutamaç koyar: parmakla ve işaretçiyle sürüklenir, odaktayken ok tuşları 16 dp'lik adımlarla, Home ve End en dar ve en geniş hâline götürür; ekran okuyucu onu "Liste genişliği" ve yerin yüzdesi olarak okur ve değerini değiştirebilir. Liste `minListWidth` ile ayrıntıya `minDetailWidth` bırakan genişlik arasında kalır; genişlik `ListDetailState.listWidth`'tedir (`Dp.Unspecified` stilinkine döndürür). Menteşe panelleri kendisi yerleştirdiği için orada tutamaç yoktur.
*   **Tutamacın şeridi ve renkleri.** Çubuk `handleColors`'la (`PaneHandleColors`) kendi renklerini alır: dururken (varsayılanı `textSecondary`'nin %40'ı), işaretçinin altında ve sürüklenirken (`textSecondary`), odakta (`focusRing`); verilmeyen renk temanınkidir. Parmağın tuttuğu şerit boşluktan genişse (telefonda 48/44 dp, varsayılan sütun arası 16 dp) bölmelerin kenarına taşar. Oradaki bir dokunuş alttaki bölmeye de gider: kenardaki bir düğmeye dokunulur, tutamacı yalnızca bölünmenin yönünde giden bir sürükleme taşır, aynı yönde kayan bir bölmenin üstünde bile. Fare şeritteyken yalnızca tutamacındır; alttaki bölme kendi imlecini tutamacın üstünde bırakmasın diye. Dokunarak gezen bir ekran okuyucu şeridin bölmeye taşan birkaç dp'sinde alttaki satırı değil tutamacı bulur; satıra kaydırarak ya da şeridin dışından gelinir.
*   **Menteşede buluşur.** Liste menteşenin baş tarafında, ayrıntı öbür tarafındadır; aradaki boşluk menteşenin `clearance`'ıdır. Şeridin kısmen kapladığı piksel de boş kalır, ortadaki bir menteşe iki yanı eşit bırakır (`PantrixTwoPane` da böyle böler).
*   **Okuma yönü ve hareket.** Sağdan sola bir dilde liste sağdadır, ayrıntı soldan kayar. Sistem daha az hareket istiyorsa ayrıntı kaymadan açılır ve kapanır. Kayarken ayrıntının altına temanın arka zemini boyanır, listeyi örtsün diye.
*   **Yer.** Scaffold kendisine verilen yeri alır ve yer iki yönde de sınırlı olmalıdır: bir ekranda `Modifier.fillMaxSize()`.
*   **Stil.** `ListDetailScaffoldStyle`: `listWidth` 360 dp, `minListWidth` 240 dp, `minDetailWidth` 320 dp, `extraWidth` 360 dp, `gap` (verilmezse düzenin sütun arası), tutamacın çubuğu ve yakalandığı şerit (48 dp, Android'in dokunma hedefi). Marka kendi değerlerini `listDetailScaffold.*` anahtarlarıyla verir.
*   **Otomasyon.** `ListDetailScaffold_<tagKey>`, panelleri `ListDetailList_…`, `ListDetailDetail_…`, `ListDetailExtra_…`, tutamaç `ListDetailHandle_…`, yan sheet'in scrim'i `ListDetailScrim_…`, kapatma düğmesi `ListDetailClose_…`.

Örnek uygulamanın "Liste ve ayrıntı" sayfasında beş vaka kartlarıyla durur: gelen kutusu, ayarlar (iki panelde ilk bölüm açık), ekstra panelli kişiler, genişliği sürüklenen dosyalar, katlanan cihazda kat yerinde buluşma.

### Ana içerik ve destek paneli: `PantrixSupportingPaneScaffold`

Bir ekranın asıl içeriği ve onu destekleyen bir panel: belge ve yorumları, grafik ve filtreleri, harita ve sonuçları. Liste-ayrıntıdan farkı, ana içeriğin hep orada olmasıdır: destek paneli ya yanında durur ya da üstünde açılır.

```kotlin
val comments = rememberSupportingPaneState()             // yanda gösterilip gösterilmediği, üstte açık olup olmadığı, genişliği

PantrixSupportingPaneScaffold(
    state = comments,
    main = { Document(onComments = { if (isSupportingShown) comments.hide() else comments.show() }) },
    supporting = {
        // Yanda panel kendi başlığını ve gizle düğmesini çizer; sheet'te başlık ve kapatma düğmesi iskelenindir.
        Comments(onHide = if (supportingPlace == SupportingPanePlace.Beside) ({ comments.hide() }) else null)
    },
    modifier = Modifier.fillMaxSize(),
    mainTitle = "Rapor",                                     // ekran okuyucuya panellerin adı
    supportingTitle = "Yorumlar",                            // sheet'in başlığı da
    presentation = SupportingPanePresentation.Sheet,         // dar yerde sheet (varsayılan) ya da Pane: ana içeriğin yerinde
    resizable = true                                         // destek panelinin genişliği sürüklenir
)
```

*   **Yanda.** Scaffold kendi kutusuna sorar: `Expanded`'dan itibaren ve ana içerik `minMainWidth`'in altına inmeyecekse destek paneli sonda, `supportingWidth` (360 dp) genişliğinde durur; ana içerik kalanı alır, geri uygulamanındır. Destek paneli baştan açıktır, `hide()` kaldırır ve ana içerik bütün yeri alır.
*   **Dar yerde sheet.** Yanda yer yoksa destek paneli `show()`'a kadar kapalıdır. `Sheet` sunumunda scaffold'un kendi yerinde, ana içeriğin üstünde bir sheet'te açılır: telefonda (`Compact`) alttan gelir, üstünde `SheetStyle.margin` kadar scrim kalır ve tutamacından aşağı sürüklenince kapanır; daha geniş bir yerde (`Medium`) sondan gelir, `supportingWidth` genişliğinde. İkisinde de başlık `supportingTitle`, yanında bir kapatma düğmesi; scrim'e basmak ve geri tuşu kapatır. Klavyenin odağı sheet'e başlığından girer, o açıkken içinde kalır, kapanınca ana içerikte geldiği yere döner.
*   **Dar yerde ana içeriğin yerinde.** `Pane` sunumunda destek paneli ana içeriğin yerine sondan kayarak gelir, liste-ayrıntının tek paneli gibi: geri hareketi ilerledikçe parmakla gider, yarıda bırakılırsa yerine döner. Destek panelinin barındaki geri düğmesi `hide()`'ı çağırır; düğme yalnızca `supportingPlace == InPlaceOfMain` iken durur.
*   **İki yarı, ayrı tutulur.** `isShownBeside` geniş bir yerde, `isOpenOver` dar bir yerde ne gösterildiğidir; `isShown`, `show()` ve `hide()` scaffold'un o anki yerine bakar. Pencere daralınca sheet kendiliğinden açılmaz, ana içeriği örtmez. Üstte açık olan destek paneli pencere genişleyince yanda kalır. Scaffold yerini ölçmeden çağrılan `show()` (bir ekranın başında) paneli yer onu nereye koyarsa orada gösterir.
*   **Panellere söylenen.** `SupportingPaneScope`: `supportingPlace` (`Beside`, `Sheet`, `InPlaceOfMain`) ve `isSupportingShown`. Bir göster/gizle düğmesinin yazısı `isSupportingShown`'dan okunur.
*   **Kat yeri.** Kitap gibi tutulan bir katlanabilir her genişlikte iki panel yapar, kat yerinde buluşurlar. Masaya konmuş olanda ana içerik kat yerinin üstünde, destek paneli altındadır (denetimler aşağıda). Kat yeri panelleri kendisi yerleştirir; tutamaç yoktur.
*   **Tutamaç.** Liste-ayrıntınınkiyle aynı tutamaç: sürüklenir, ok tuşlarıyla (ana içeriği gösteren ok destek panelini genişletir), Home ve End ile ayarlanır, ekran okuyucu onu "Destek paneli genişliği" olarak okur, üstünde boyutlandırma imleci durur. Genişlik `SupportingPaneState.supportingWidth`'tedir.
*   **Durum korunur.** Destek paneli gizliyken de, yanda ile sheet arasında geçerken de aynı kompozisyondur: yazılan bir yorum, seçilen bir filtre kalır. Gösterilmeyen panel yerleştirilmez; klavye ve ekran okuyucu onu atlar.
*   **Her panel bir pencere, ekran okuyucu, okuma yönü, hareket.** Liste-ayrıntıdaki gibi: her panel kendi yerini pencere olarak okur; `mainTitle` ve `supportingTitle` panellerin adıdır; sağdan sola bir dilde destek paneli soldadır; "hareketi azalt" kayma ve açılmayı kaldırır.
*   **Stil.** `SupportingPaneScaffoldStyle`: `supportingWidth` 360 dp, `minSupportingWidth` 240 dp, `minMainWidth` 360 dp, `gap`, tutamacın çubuğu ve şeridi. Marka `supportingPaneScaffold.*` anahtarlarıyla verir. Sheet'in görünüşü `SheetStyle`'dır.
*   **Otomasyon.** `SupportingPaneScaffold_<tagKey>`, panelleri `SupportingPaneMain_…` ve `SupportingPaneSupporting_…`, tutamaç `SupportingPaneHandle_…`, sheet'in scrim'i `SupportingPaneScrim_…`, kapatma düğmesi `SupportingPaneClose_…`.

Örnek uygulamanın "Destek paneli" sayfasında beş vaka durur: belge ve yorumlar, genişliği sürüklenen grafik ve filtreler, dar yerde haritanın yerinde açılan sonuçlar, yanda gizleyip göstermek, katlanan cihazda kat yerinde ayrılma.

### Masa duruşu: `PantrixTabletopLayout`

Bakılan bir içerik ve dokunulan denetimler: video ve oynatıcının düğmeleri, görüntülü görüşme ve düğmeleri, kameranın görüntüsü ve deklanşörü. Katlanabilir masaya yarı açık konunca (menteşe yatay) bakılan yukarıda, eller aşağıda olmalıdır.

```kotlin
PantrixTabletopLayout(
    content = { Video(player) },
    controls = {
        // Masada alt yarının tamamı denetimlerindir: büyük çizilebilirler.
        PlayerControls(player, large = arrangement == TabletopArrangement.Tabletop)
    },
    modifier = Modifier.fillMaxSize(),
    flatControls = TabletopControls.Below                    // düzken: Below (varsayılan) ya da Overlay
)
```

*   **Masada.** İçerik kat yerinin üstündeki yarıyı, denetimler alttaki yarıyı doldurur; kat yerinin şeridi (`clearance`) boş kalır. Denetimler alt yarının tamamını alır, kendilerini nasıl dizeceklerine kendileri karar verir.
*   **Kitap gibi.** İçerik kat yerinin başında, denetimler öbür yanında; sağdan sola bir dilde içerik sağdadır.
*   **Düzken.** `Below`: denetimler kendi yüksekliklerinde altta, içerik kalan yeri alır. `Overlay`: içerik bütün yeri alır, denetimler onun altına, üstüne biner (bir video oynatıcısındaki gibi). Düzken denetimlere düzenin bütün yeri pencere olarak söylenir: ne kadar uzun olacaklarını kendileri seçer.
*   **Kendi yerine bakar.** Kat yerini pencerede değil, düzenin yerini kestiği yerde arar (`rememberFoldsInNode`): tamamen bir yarıda kalan düzen düz yerleşir. İki ekranı ayıran bir menteşe (Surface Duo gibi) düzken de masa ya da kitap düzeni yapar: ayıran her menteşe sayılır.
*   **Kapsam.** `TabletopScope.arrangement`: `Flat`, `Tabletop`, `Book`. Denetimler masada büyür, videonun üstündeki denetimler kendi zeminini çizer.
*   **Durum korunur.** Duruş değişirken iki parça kompozisyonda yerinde kalır, bir anda ve hareketsiz: video kaldığı yerden sürer.
*   **Her parça bir pencere, ekran okuyucu.** Her parça kendi yerini pencere olarak okur; ikisi birer grup olarak okunur, önce içerik. Parçalara ad verilmez: tek bir ekranın iki parçasıdır.
*   **Navigasyon.** `PantrixScaffold` masa duruşunda navigasyonu zaten alta alır; düzen iskelenin içeriğine konur.
*   **Otomasyon.** `TabletopLayout_<tagKey>`, parçaları `TabletopContent_…` ve `TabletopControls_…`.

Örnek uygulamanın "Masa duruşu" sayfasında dört vaka durur: video oynatıcı, denetimleri videonun üstünde olan oynatıcı, görüntülü görüşme, ölçülerini yazan parçalar.

### Menteşede katmanlar

Bir katlanabilir yarı açık tutulduğunda ya da iki ekranın arasında bir menteşe olduğunda, kat yerinin üstüne düşen bir dialog ya da popover ikiye bölünür. Pantrix'in katmanları kat yerinin bir yarısında kalır; kural katmanların ortak kodundadır, bileşenlere bir parametre gerekmez:

:::table
| Katman | Kitap gibi (menteşe dik) | Masada (menteşe yatay) |
| :--- | :--- | :--- |
| Dialog | açıldığı yarının ortası; bilinmiyorsa başlangıç yarısı | açıldığı yarının ortası; bilinmiyorsa alt yarı |
| Alttan sheet | açıldığı yarı, o yarının genişliğinde | alt yarı; tam ekran sheet alt yarının tamamı |
| Yan sheet | tam son yarı: kat yerinin şeridinden pencerenin sonuna | alt yarı |
| Komut paleti | dialog gibi | üst yarı, yüksekliği o yarıyla sınırlı |
| Popover, menü, tooltip, select'in listesi | bağlandığı denetimin yarısı | bağlandığı denetimin yarısı |
| Snackbar | bir yarı: son köşedeki son yarı, ötekiler başlangıç yarısı | yerinde |
:::

*   **Nereden açıldı.** "Açıldığı yarı", son basılan yerin yarısıdır; ondan sonra bir tuşa basıldıysa odaktaki denetimin yarısı. Bunu tema kökü ve katmanların kökleri dinler (`pantrixTransientsRoot`); katman açılırken bir kez sorar ve kapanana kadar o yarıda kalır.
*   **Bağlı katmanlar.** Bağlandığı denetimin çoğunun durduğu yarıda kalır: o yarıda sığmazsa önce öbür yana geçer, sonra kayar, en son küçülür ve içi kayar. Kat yerini hiçbir zaman aşmaz.
*   **Sistem çubukları.** İçerik yalnızca eriştiği kenarların boşluğunu (inset) bırakır. Masada alt yarıdaki tam ekran sheet durum çubuğunun altına girmez; köşeleri yuvarlak kalır.
*   **Çerçevede açılan katmanlar.** `PantrixWindowFrame` içinde açılan bir katman çerçeveyi kendi penceresi sayar: scrim çerçeveyi örter, sheet çerçevenin kenarından gelir, kat yeri çerçevenin kat yeridir; çerçevenin dışına basmak scrim'e basmaktır. Küçültülmüş bir çerçevede katman da o kadar küçük çizilir. Katmanın içindekilere çerçevenin penceresi söylenir: liste-ayrıntı iskelesinin panelinden açılan bir dialog panelin değil pencerenin genişliğini okur.
*   **Açılırken karar verilir.** Katman yerini açılırken seçer; altında çerçeve kayar ya da küçülürse bir sonraki açılış yeni yere göre yerleşir. Pencerenin kendisi ya da duruş değişirse katman ona uyar.

Kendi `Dialog`'unu ya da `Popup`'ını gösteren bir uygulama aynı bilgiyi `rememberOverlayWindow()` ile alır:

```kotlin
val overlay = rememberOverlayWindow()
// Açılırken bir kez: nereden açıldığı, ve pencereyi ikiye bölen kat yeri.
val openedFrom = remember { overlay.openedFrom() }
val fold = overlay.folds.firstOrNull { it.isSeparating }
val onTheLeft = fold != null && openedFrom != null && openedFrom.x < fold.bounds.center.x
```

`OverlayWindow`'un yerleri uygulamanın penceresinin koordinatlarında ve pikseldir: pencereyi dolduran bir `Dialog` içindekileri oraya yerleştirir. `window` katmanın penceresidir (çerçevenin ya da en dıştaki temanın), `frame` çerçevenin pencerede çizildiği yer, `scale` çerçevenin çizildiği ölçek.

### Örten menteşe: `Modifier.keepClearOfFolds()`

İki ekranlı bir cihazda menteşe ekranın bir şeridini örter: altına çizilen görünmez. Menteşenin üstünden biraz taşan bir düğüm (bir ekrandan biraz geniş bir liste, bütün kenar boyunca bir çubuk) içindekileri çoğunun durduğu ekranda tutmalıdır:

```kotlin
Box(Modifier.fillMaxSize()) {
    Inbox()
    // Bütün alt kenar boyunca bir çubuk iki ekrandan birinde kalır.
    Toolbar(Modifier.align(Alignment.BottomCenter).fillMaxWidth().keepClearOfFolds())
}
```

*   Yalnızca ekranı gerçekten örten bir menteşe sayılır (`WindowFold.isOccluding`). Katlanan bir telefonun kat yeri tek bir ekrandır; üstüne çizilen görünür, ondan uzak durulmaz.
*   Düğümün daha az yeri olan yanı ve menteşenin şeridi boş kalır; düğüm kendi boyutunu korur. Menteşe düğümün tam ortasından geçiyorsa düğüm başlangıç yanında kalır: orada içeriği iki yana yaymak `PantrixTwoPane`'in işidir.
*   Düğüm son yerleştiği yere göre ölçülür: başka bir yere yerleşince yeniden ölçülür.

Örnek uygulamanın "Menteşede katmanlar" sayfasında bunların hepsi durur: iki köşeden açılan dialog, kat yerinin yanında popover ve menü, sheet'ler, komut paleti ve snackbar, iki ekranlı bir cihazda `keepClearOfFolds`. Örnekler "Kitap" ve "Masa" pencerelerinde, kartın içinde çerçeveyi pencere sayarak açılır.

## 11. Girdi: parmak mı, fare mi? {#input-a-finger-or-a-mouse}

Pencerenin boyutu uygulamanın neyle kullanıldığını söylemez: 600 dp'lik bir pencere elde tutulan bir tablet de, masada fareyle kullanılan bir tablet de olabilir. Android ikisi için tek bir ölçü tutar, onu tema verir:

```kotlin
val platform = PantrixTheme.platform

platform.minTouchTarget   // 48 dp; bileşenler onu temadan kendileri alır
platform.focusRingWidth   // 2 dp, sistem yüksek kontrasttayken 3 dp
```

*   **Dokunma hedefi Android'inkidir, 48 dp,** bir fare takılıyken de: fareli bir tablete yine parmakla dokunulur.
*   **Dokunma hedefi iki şeydir:** bileşenin yerleşimde ayırdığı yer ve çizilen parçanın ne kadar çevresinde bir parmağın isabet sayıldığı.
*   **Yüksek kontrast** odak halkasını kalınlaştırır; tema, uygulama açıkken sistemin ayarını izler.
*   **Başka alışkanlıkları olan bir tema** kendisininkini verir: `PantrixTheme(platform = PantrixPlatform(minTouchTarget = 44.dp)) { … }`.

## 12. Düzen ölçüleri: kenar boşluğu, sütun arası, sütunlar ve içeriğin genişliği {#layout-measures-the-margin-the-gutter-the-columns-and-the-content-s-width}

Sayfanın dört ölçüsü pencerenin sınıfıyla değişir ve temadan okunur:

```kotlin
val layout = PantrixTheme.layout

Column(Modifier.padding(horizontal = layout.margin)) { … }             // sayfanın yanlardaki boşluğu
Row(horizontalArrangement = Arrangement.spacedBy(layout.gutter)) { … }  // sütunların ve panellerin arası
layout.columns                                                         // ızgaranın sütun sayısı
Column(Modifier.maxContentWidth()) { … }                               // içerik en fazla layout.maxContentWidth
```

:::table
| Sınıf | Genişlik (dp) | `margin` | `gutter` | `columns` | `maxContentWidth` |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `Compact` | < 600 | 16 | 16 | 4 | sınırsız |
| `Medium` | 600–839 | 24 | 16 | 8 | sınırsız |
| `Expanded` | 840–1199 | 24 | 24 | 12 | sınırsız |
| `Large` | 1200–1599 | 32 | 24 | 12 | 1040 |
| `ExtraLarge` | ≥ 1600 | 32 | 24 | 12 | 1040 |
:::

Telefonun verecek genişliği azdır, bir tabletin fazladır: kenar boşluğu ve sütun arası pencereyle büyür. İkisinin değerleri boşluk ölçeğinin adımlarıdır (`lg`, `xl`, `xxl`). Sütun sayısı Material'ın duyarlı ızgarasıdır; 1040, geniş ekranda içeriğin genişliğidir.

*   **`margin`** pencerenin ya da panelin kenarı ile içerik arasındaki boşluktur: sayfa içeriğini yanlardan onunla içeri alır.
*   **`gutter`** bir ızgaranın sütunları ve yan yana duran paneller arasındaki boşluktur.
*   **`columns`** sayfanın ızgarasının kaç sütun olduğudur. Bir parçanın kaç sütuna yayıldığını sayfa seçer; genişliğini `layout.spanWidth(available, span)` verir: parçanın sütunları ve aralarındaki sütun araları. `available` sütunların paylaştığı yerdir, sayfanın kenar boşluklarının içi:

    ```kotlin
    BoxWithConstraints {
        val layout = PantrixTheme.layout
        val (article, links) = PantrixTheme.window.byWidth(compact = 4 to 4, medium = 5 to 3, expanded = 8 to 4)
        Row(horizontalArrangement = Arrangement.spacedBy(layout.gutter)) {
            Article(Modifier.width(layout.spanWidth(maxWidth, article)))
            Links(Modifier.width(layout.spanWidth(maxWidth, links)))
        }
    }
    ```

    Yan yana iki parça ve aralarındaki sütun arası satırı tam doldurur. Kütüphanede bir ızgara bileşeni yoktur; sayfa onu `Row` ve `spanWidth` ile kurar.
*   **`maxContentWidth`** içeriğin en fazla genişliğidir: yatay bir tablet boyunca uzanan bir satır okunmaz. `Modifier.maxContentWidth(alignment)` içeriği o genişlikte tutar ve yerin geri kalanını yanında boş bırakır; içerik başa (varsayılan) ya da ortaya hizalanır. Sınırın olmadığı sınıfta içerik verilen bütün yeri alır. `PantrixPageScaffold` sayfanın bütün genişliğini varsayılan olarak kullanır; `width = PageWidth.Content` okunan bir sayfayı bu sınırda tutar. Örnek uygulamanın sayfaları geniş pencerede bütün yeri alır, paragrafları bu sınırda kalır.
*   **Yeniden kurulma:** okuyan, pencerenin sınıfı değişince yeniden kurulur; pencere sınıfın içinde boyut değiştirirken kurulmaz.
*   **Yoğunluk:** kenar boşluğu ve sütun arası boşluktur, temanın yoğunluğu (`Compact`, `Spacious`) onları boşluk ölçeğiyle birlikte ölçekler. Sütun sayısı bir sayı, en fazla genişlik içeriğin ölçüsüdür: yoğunluk ikisini de değiştirmez.
*   **Bileşenin kendi kutusu:** yerine göre davranan bileşen, kutusunun ölçülerini sorar: `PantrixTheme.layout(box)`. Dar bir paneldeki bileşen, geniş pencerede de telefonun kenar boşluğunu alır. Kutu elden verildiyse (`LocalPantrixWindow provides box`) `PantrixTheme.layout` zaten kutuya göredir.
*   **Kütüphane bunları kendiliğinden uygulamaz:** hiçbir bileşen içeriğine kenar boşluğu eklemez. Sayfa kendi içeriğini kendisi içeri alır; örnek uygulamanın sayfa çerçevesi (`DemoPage`) böyle yapar.

Ürün, tasarladığı sınıfların ölçülerini temaya verir; vermedikleri olduğu gibi kalır:

```kotlin
PantrixTheme(layouts = PantrixLayouts(compact = PantrixLayout(margin = 20.dp, gutter = 12.dp))) { … }
```

Kendi ölçüleri verilen bir sınıfın sütun sayısı ve en fazla genişliği de verilendir; verilmezse bir telefonunkilerdir, 4 sütun ve sınırsız. Daha geniş bir sınıfı veren ürün onları da verir:

```kotlin
PantrixLayouts(large = PantrixLayout(margin = 40.dp, gutter = 24.dp, columns = 12, maxContentWidth = 1200.dp))
```

`ExtraLarge` verilmezse `Large`'ın ölçülerini alır.

## 13. Testler {#testing}

:::table
| Dosya | Ne tutuyor |
| :--- | :--- |
| `ui/foundation` · `WindowSizeClassTest`, `WindowPostureTest`, `PantrixWindowTest`, `WindowHelpersTest` | Sınırlar, sınıfların sırası, kendi sınırların; kitap, masa, düz ve açık, iki ekranlı menteşe; temanın verdiği pencere, boyut değişimi, yeniden kurulma, sabitleme; yardımcıların cevapları ve ne zaman yeniden kurdukları |
| `ui/foundation` · `PanesTest`, `BoxWithPantrixWindowTest`, `KeepClearOfFoldsTest`, `OverlayWindowTest` | Panel sayısı, çerçevenin penceresi, bir düğümdeki menteşe; bileşenin kutusu; örten menteşe; overlay'lerin penceresi ve nereden açıldıkları |
| `ui/foundation` · `LayoutColumnsTest`, `PantrixLayoutTest`, `PantrixPlatformTest`, `NestedThemeTest` | Sınıfa göre sütunlar ve içeriğin genişliği, kenar boşluğu ve sütun arası; dokunma hedefi ve odak halkası; iç içe tema |
| `ui/components` · `TwoPaneTest`, `TwoPaneHandleTest`, `PaneHandleTouchTest`, `PaneHandleColorsTest` | İki panel, menteşede buluşma, parmakla, tuşlarla ve TalkBack'le tutamaç, renkleri |
| `ui/components` · `ListDetailScaffoldTest`, `SupportingPaneScaffoldTest`, `TabletopLayoutTest` | İskeletlerin yerlerine göre panelleri, geri, odak, tutamaç, kat yeri; masa düzeni |
| `ui/components` · `FoldOverlaysTest`, `FoldingTest`, `ScaffoldTest`, `NestedThemeTest` | Kat yerinin bir yarısındaki overlay'ler, katlanırken korunan durum, masa duruşunda gezinme, iç içe temadaki kontroller |
| `app` · `AdaptiveSamplesTest`, `NestedThemeSamplesTest` | Demo'nun uyarlanır vakaları ([kullanım rehberi](/docs/guides/adaptive-usage)) ve iç içe tema sayfası |
:::

Testler Robolectric altında koşar:

```bash
./gradlew :ui:foundation:testDebugUnitTest --tests 'com.pantrixui.android.foundation.adaptive.*'
```

## 14. Henüz olmayanlar {#what-is-not-there-yet}

*   Menteşeye göre davranan bileşenler `PantrixScaffold` (masa duruşu), `PantrixTwoPane`, `PantrixListDetailScaffold`, `PantrixSupportingPaneScaffold`, `PantrixTabletopLayout` (menteşede bölünme) ve bütün overlay'lerdir (menteşenin bir yarısında). Kısa bir pencerenin kuralının (4. bölüm) iskeletin yan gezinmesinden başka bileşenlerde karşılığı yoktur.
*   Katlanabilir telefonun duruşları testlerde, elle verilen pencerelerle denendi; bu deponun emülatöründe, bir telefonda, görülmedi.
