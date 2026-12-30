---
title: Bir ekranı test etmek
description: Jetpack Compose'da yazılmış bir ekranın testinin neden makineden makineye değiştiği, bir bileşenin otomasyon etiketiyle nasıl bulunduğu, cihazın servislerinin yerine ne konduğu ve aynı etiketlerin cihaz otomasyonuna (Maestro) nasıl ulaştığı. Sorun Pantrix'e özgü değildir: otomasyon etiketi, tema, pano, dosya seçici ya da saat kullanan her Jetpack Compose uygulamasında aynı biçimde görülür.
---

Compose hakkında söylenen her şey Compose UI 1.13.0'ın ve ui-test'inin kaynaklarında okundu ya da bu depoda koşan bir testte görüldü; Maestro hakkında söylenenler Maestro'nun CLI'ıyla Android emülatöründe görüldü. Hangisinin nerede görüldüğü 7. ve 8. bölümlerde yazılıdır.

## 1. Sorun {#problem}

:::aside testing
### Belirti

*   Bir test bir düğmeyi `onNodeWithTag("Button_save draft")` diye arar ve bulamaz: anahtar etikete küçük harfle, harf olmayanın yerine `_` ile girer (`Button_save_draft`). Düğme bir `TestScope`'un içine taşınınca kapsamın adı etiketin başına gelir ve test yine kırılır.
*   Aynı ekran testi geliştiricinin makinesinde geçer, CI'da düşer: makinenin dili, karanlık modu, yazı ölçeği ve saat dilimi farklıdır.
*   "Kopyala"ya basan bir test, Robolectric'in bütün koşu boyunca tuttuğu panoya yazar ve sonraki test onu okur; "Dosya seç"e basan bir test sistemin seçicisini başlatır ve hiç gelmeyecek bir cevabı bekler.
*   Bir tarih seçicinin testi ayın ilk günü ya da gece yarısı düşer. Bir grafiğin zaman ekseni CI'da (UTC) geliştiricinin makinesinden (UTC+3) başka saatler söyler.
*   Erişilebilirliğe bakan bir test geçer, ama ekranda adı olmayan bir düğme vardır: tanılama onu bir sonraki karede bildirir, test o zamana çoktan bitmiştir.
*   `runComposeUiTest` "Unable to resolve activity for Intent … ComponentActivity" der: Robolectric bir manifestin bildirmediği etkinliği başlatmaz.
*   Bir Maestro akışı etiketi hiç bulamaz: erişilebilirlik ağacında düğmenin yazısı vardır, etiketi yoktur.
:::

### Neden

*   **Etiket bir kuralla kurulan bir metindir.** Pantrix'te `Scope.Component_key`'dir; anahtar `toTagSlug` ile küçültülür ve kısaltılır, bir kontrolün parçası kontrolün etiketinin içinde durur (`SegmentButton_sort.Segment_newest`). Kuralı bilmeyen bir test etiketi elle kurar ve kural değişince kırılır.
*   **Tema varsayılanlarını cihazdan okur.** Bir uygulama için doğrusu budur: sistemin dili, karanlık modu, yazı ölçeği, hareketi azaltma ayarı. Bir test için her biri makineye bağlı bir girdidir.
*   **Compose'un bir testteki panosu sistemindir.** `LocalClipboard` Robolectric'in bütün koşu boyunca tutulan panosunu verir; `rememberFilePicker()` sistemin seçicisini başlatır.
*   **Saat cihazınkidir.** Bugün `Clock.System`'dan ve cihazın UTC farkından (`systemUtcOffset`) okunur.
*   **Bazı bulgular geç gelir.** Tanılama sıkışan bir dokunma hedefini yarım saniye sürünce, iki düğümdeki aynı etiketi ve boş bir adı bir buçuk saniye sürünce bildirir: bir sayfa geçişi sürdüğü boyunca (700 ms) iki sayfayı birlikte gösterir.
*   **Robolectric yalnızca bir manifestin bildirdiği etkinliği başlatır.** androidx'in `ui-test-manifest`'i `ComponentActivity`'yi bildirir; onu almayan bir test modülü ilk `setContent`'inde düşer.
*   **Cihaz otomasyonu Android'in erişilebilirlik ağacını okur.** Bir etiket orada yalnızca `testTagsAsResourceId` açıkken `resource-id` olur; bir `Dialog` ya da `Popup` da kendi kökü olan ayrı bir penceredir.

## 2. Çözüm: beş parça {#fix}

:::table
| # | Parça | Ne kazandırır |
| :--- | :--- | :--- |
| 1 | **Etiketi bileşenin kuralıyla kurmak.** Test bileşenin adını ve anahtarını yazar; etiketi bileşenin kullandığı fonksiyon kurar | Kural tek yerdedir; anahtar ekranın kodundaki gibi yazılır |
| 2 | **Sabit bir tema.** Dil, karanlık mod, yoğunluk, yazı ölçeği ve hareket testin seçimidir | Test her makinede aynı ekranı görür |
| 3 | **Test eşdeğerleri.** Pano, dosya seçici, dosya kaydedici, paylaşım sayfası, analitik, dokunsal geri bildirim ve saat testin kendisinindir | Makineye dokunulmaz; ekranın söyledikleri kaydedilir |
| 4 | **Doğrulamalar.** Tanılamanın bulguları, ad, dokunma hedefi, kısayol, yapıştırma, metin | Erişilebilirlik ve Android'in kuralları tek satırda sınanır |
| 5 | **Cihaz otomasyonu.** Aynı etiketler Android'in erişilebilirlik ağacına ulaşır | Bir Maestro akışı da anahtarı ekranın kodundaki gibi arar; dil değişince kırılmaz |
:::

Birinci parça olmadan ötekiler kırılgandır: elle yazılan her etiket kuralın bir kopyasıdır. İkinci ve üçüncü olmadan bir test makineye bağlıdır.

## 3. Pantrix ile {#with}

Test modülü `ui/testing`, `com.pantrixui.android:testing` olarak yayımlanır; paketi `com.pantrixui.android.testing`'dir. Yalnızca `:ui:foundation`'a ve Compose'un ui-test'ine bağlıdır, `ui-test-manifest`'i de beraberinde getirir: bileşenler adlarıyla, metin olarak verilir. Temelde üç şey onunla birlikte durur: `pantrixTestTagOf`, `LocalPantrixClock` ve `LocalFilePicker`.

### 3.1. Kurulum

```kotlin
dependencies {
    testImplementation("com.pantrixui.android:testing:1.1.0")
    // The activity a test draws in: an app takes manifests from what its debug build has, and not from its tests.
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation(kotlin("test-junit"))
}

android {
    testOptions {
        // Kütüphanenin yazı tipleri, simgeleri ve sözleri Android kaynaklarıdır; bir Robolectric testi onları okur.
        unitTests.isIncludeAndroidResources = true
    }
}
```

*   **Yalnızca test kaynak kümesine.** Modül uygulamanın hiçbir derlemesine girmez.
*   **Testin içinde çizdiği etkinlik.** `ui-test-manifest`, `androidx.activity.ComponentActivity`'yi bildirir ve testin kendi manifestine gerek kalmaz. Modül onu beraberinde getirir; bir kütüphane modülüne bu yeter: Android bir kütüphanenin test bağımlılıklarının manifestlerini testlerinin manifestine katar. Bir uygulama modülünün testleri uygulamanın kendi manifestiyle koşar ve test bağımlılıkları ona girmez: orada `debugImplementation`'a yazılır, etkinlik yalnızca debug derlemesinde olur (paketleri bir Maven deposundan alan ayrı bir uygulamada görüldü, 2026-12-24).
*   **API düzeyi ve pencere.** Onları modülün `src/test/resources/robolectric.properties`'i verir: `sdk=34`, ve Robolectric'in kendi 320'ye 470dp'sinden geniş, bir testin bastığı her kontrolün içinde kaldığı bir oda için `qualifiers=w1024dp-h768dp-mdpi`.
*   **Deneysel bir API.** `ComposeUiTest` ve `runComposeUiTest` Compose'un ui-test'inde `@ExperimentalTestApi`'dir. Onu alan yardımcılar (`assertNoFindings`, `advanceTimeBy`, `advanceTimeByFrame`) da öyledir; bulma yardımcıları değildir.
*   **Testin koşucusu v2'ninkidir.** `runComposeUiTest`, ekranın coroutine'lerini bir `StandardTestDispatcher`'da koşturan `androidx.compose.ui.test.v2`'den import edilir. Pantrix'in yardımcıları iki koşucunun `ComposeUiTest`'ini de alır; Pantrix'in kendi testleri v2'yi kullanır.

### 3.2. Bir bileşeni bulmak

:::table
| API | Ne yapar |
| :--- | :--- |
| `hasPantrixTag(component, tagKey?, scope?)` | Bir `SemanticsMatcher`: bileşenin bu anahtarla ve bu kapsamda taşıdığı etiket |
| `onPantrixNode(component, tagKey?, scope?)` | O tek düğüm; hiç yoksa ya da birden çoksa ona yapılan düşer |
| `onAllPantrixNodes(component, tagKey?, scope?)` | Hepsi, ağacın sırasıyla |
| `pantrixTags()` | Ekranın taşıdığı Pantrix etiketleri, ağacın sırasıyla |
| `pantrixTestTagOf(component, tagKey, scope)` (foundation) | Ekran kurulmadan etiketin metni |
:::

```kotlin
onPantrixNode("Button", "Save draft").performClick()            // Button_save_draft
onPantrixNode("Button", "pay", scope = "Checkout.Payment")      // Checkout.Payment.Button_pay
onAllPantrixNodes("Button", scope = "Checkout").assertCountEquals(3)
onPantrixNode("Segment", "newest", scope = "SegmentButton_sort") // bir kontrolün parçası
```

*   **Anahtar ekranın kodundaki gibi yazılır.** Etiketi `pantrixTestTagOf` kurar; `rememberPantrixTestTag` da anahtarlı bir etiketi onunla kurar. `"Save draft"` ile `"save_draft"` aynı etikettir.
*   **Kapsam verilmezse etiketin kapsamı yoktur.** Bir `TestScope`'taki bileşen kapsamı yazılarak bulunur; kapsam bütün zincirdir (`Checkout.Payment`, `Checkout` değil).
*   **Bir sayfa bir kapsamdır.** `tagKey` verilen bir `PantrixPageScaffold`, uygulamanın ona verdiğini `TestScope(tagKey)`'in içine koyar: `orders` sayfasında `save` etiketli bir düğme `orders.Button_save` diye bulunur. Sayfanın kendi parçaları onun içinde değildir: çubuğu `TopBar_orders`, bir eylemi `PageScaffold_orders.Action_export`'tur. Bir sayfa ötekine yer verirken iki sayfa birlikte durur: her sayfanın çubuğundaki aynı düğme iki kez bulunur. Her sayfaya bir `tagKey` verin ya da her sayfanın taşıdığı düğmeleri durdukları sayfanın adıyla bir `TestScope`'a koyun: demo `clipboard.Button_language` der.
*   **Anahtar verilmezse** bileşenin o kapsamdaki bütün düğümleri bulunur, anahtarsız kurulan da (`Button#1k3z9`). Adı daha uzun bir bileşen (`ButtonGroup`) ve bir kontrolün içindeki parça sayılmaz.
*   **Parça kontrolün etiketinin içindedir.** Anahtarlı bir kontrolün parçası `Control_key.Part_key`'dir: `scope` kontrolün etiketidir. Anahtarsız bir kontrolün parçası yalnızca kendi etiketini taşır.
*   **`pantrixTags()`** yeni bir ekranın testi ya da bir Maestro akışı yazılırken neyin arandığını gösterir: `println(pantrixTags().joinToString("\n"))`. Uygulamanın kendi `Modifier.testTag("login")`'i gibi başka biçimde bir etiket listede yoktur. Varsayılanı her düğümün kendi ağacına bakar (`useUnmergedTree = true`): bir düğmenin birleştirdiği içerik de görünür.

### 3.3. Sabit bir tema

`PantrixTestTheme` bir ekranı her makinede aynı gösterir. Varsayılanlar:

:::table
| Parametre | Varsayılan | Neden |
| :--- | :--- | :--- |
| `dark` | `false` | |
| `locale` | `PantrixLocale.English` | Yazının yönü onunla gelir |
| `density` | `PantrixDensity.Comfortable` | |
| `fontScale` | `1f` | Yalnızca yazı büyür; ekranın pikselleri aynı kalır |
| `window` | `null`: testin çizdiği pencere | Verilirse `PantrixWindowFrame`'in içinde: katlar ve katmanlar onu izler, içinde açılan bir overlay testin bütün odasını örter |
| hareket | Azaltılmış | Hiçbir şey yarı yolda yakalanmaz; bir snackbar tek karede gelip gider |
| `findings` | `null`: tanılama açık, bulgular Logcat'e | Verilirse bulgular orada toplanır (3.5) |
| `analytics`, `haptics` | `NoOp` | Bir kaydedici verilirse ekranın söyledikleri tutulur (3.4) |
| `clipboard` | Temanın kendi `TestClipboard`'u | Robolectric'in panosuna hiç yazılmaz |
| `filePicker` | Temanın hiç cevap vermeyen kendi seçicisi | Sistemin hiçbir penceresi açılmaz |
| `clock` | `null`: cihazın saati | Bir tarih ya da saat gösteren her test kendi `TestClock`'unu vermeli |
:::

```kotlin
@OptIn(ExperimentalTestApi::class)
@Test
fun pay_is_told_and_the_screen_has_no_findings() = runComposeUiTest {
    val findings = PantrixFindings()
    val analytics = RecordingAnalytics()
    setContent { PantrixTestTheme(findings = findings, analytics = analytics) { CheckoutScreen() } }
    onPantrixNode("Button", "pay").performClick()
    assertEquals(listOf("click"), analytics.eventsOf("Button").map { it.action })
    assertNoFindings(findings)
}
```

**Pencere ekrana söylenendir, çizildiği boyut değil.** Test `robolectric.properties`'in verdiği odada çizer (Robolectric'in kendisininki 320'ye 470dp'dir). `PantrixWindow(DpSize(1280.dp, 800.dp))` söylenen bir ekran o odaya yerleşir, düğmeleri için fazla dar bir araç çubuğu da. Bir genişliğin yerleşimi o boyutta sınanır: testte `@Config(qualifiers = "w1280dp-h800dp-mdpi")` ile ya da ekranı temanın içinde o boyutta bir kutuya koyarak. Testin odasının dışında kalan çizilmez, oraya bir basış da boşa gider. Kutu odanın sol üstünden başlar ve sağa ve aşağı ondan taşar (`wrapContentSize(Alignment.TopStart, unbounded = true)`): `requiredSize` odasından büyük bir kutuyu ortalar, başını ve tepesini keserdi.

```kotlin
val window = PantrixWindow(DpSize(1280.dp, 800.dp))
setContent {
    PantrixTestTheme(window = window) {
        Box(Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).size(window.size)) { TableScreen() }
    }
}
```

### 3.4. Test eşdeğerleri

:::table
| Eşdeğer | Ne tutar, nasıl cevap verir |
| :--- | :--- |
| `TestClipboard(traits)` | Ekranın kopyaladığını, sırayla. `text()` ve `texts()` Android'in yapıştırdığı gibi okur: `ClipData`'nın ilk öğesi. `traits` ekrana cihazın huyları olarak söylenir: `ClipboardTraits(announcedBySystem = true)` Android 13'tür, `ClipboardTraits(writable = false)` yazılamayan bir pano. `putText(text)` bir metni panoya başka bir uygulamanın kopyası gibi koyar: ekranın `readText()`'i onu okur, Ctrl+V'si de. `nativeClipboard`'u fırlatır, cihazın panosu onunla okunmasın diye |
| `RecordingAnalytics()` | Bileşenlerin bildirdiği olayları, sırayla: `events`, `eventsOf("Button")` |
| `RecordingHaptics()` | Çalınan dokunsal geri bildirimi, sırayla: `played` |
| `TestFilePicker(files)` | Her seçime `files` ile cevap verir: yalnızca seçicinin gösterdiği türlerle, tek dosya istendiyse ilkiyle; hiçbiri uymazsa seçiciyi kapatan bir kullanıcı gibi cevap vermez. `requests` her seçimin ne istediğini tutar |
| `TestClock(now, utcOffset)` | Testin kurduğu anı gösterir; yalnızca test onu ilerletince ilerler (`advanceBy`, `now = …`). `utcOffset` verilmezse UTC'nin saatidir |
| `TestFileSaver(result)` | Ekranın kaydettiği dosyaları sırayla tutar (`files`), her kayda `result` ile cevap verir: verilmezse kaydedildi. Tema her zaman kendisininkini verir, kaydetme penceresi açılmaz; kaydedileni okuyan test kendisininkini temanın içinde `LocalFileSaver` ile verir |
| `TestShareSheet(result)` | Ekranın başka bir uygulamaya gönderdiği metinleri (`shared`, `SharedText` olarak) ve dosyaları (`sharedFiles`, `SharedFiles` olarak) tutar. Tema her zaman kendisininkini verir; test kendisininkini `LocalShareSheet` ile, ya da sayfası yokmuş gibi gösterilen bir ekran için `null` verir |
:::

`TestFileSaver` ve `TestShareSheet` dışında sayılan eşdeğerler `PantrixTestTheme`'in parametreleridir. Temasız, temelin kendi yerlerinden de verilebilirler:

```kotlin
// Bütün ekranın seçicisi: rememberFilePicker() ve PantrixFileDrop'un varsayılanı bunu alır.
CompositionLocalProvider(LocalFilePicker provides picker) { OfferScreen() }

// Ekranın kaydedicisi: rememberFileSaver() bunu verir. PantrixTestTheme'in içinde verilir.
CompositionLocalProvider(LocalFileSaver provides saver) { ThemeBuilderScreen() }

// Ekranın saati: rememberToday(), saat alanının seçicisi, elastic date picker ve grafiklerin anları bunu okur.
CompositionLocalProvider(LocalPantrixClock provides PantrixClock(clock) { 3.hours }) { BookingScreen() }
```

*   **`TestClock` ekranın okuduğu saattir, testin kareleri değil.** Gece yarısını bekleyen bir ekran testin kendi saatini de bekler: `clock.advanceBy(1.minutes)` ile birlikte `mainClock.advanceTimeBy(60_000)`.
*   **Ekranın saati cihazınki değildir.** `PantrixDate.today()` ve `PantrixTime.now()` `LocalPantrixClock`'u değil cihazın saatini okur; bir ekranda `rememberToday()` ya da `LocalPantrixClock.current.today()` ([tarih rehberi](/docs/guides/date-time)).

### 3.5. Doğrulamalar

:::table
| API | Neyi doğrular |
| :--- | :--- |
| `assertNoFindings(findings)` | Tanılama hiçbir şey bulmadı: adı olmayan bir kontrol, okunmayan bir renk, sıkışan bir dokunma hedefi, iki düğümde tek etiket. Önce testin saatini bir buçuk saniyenin ötesine taşır, sonra bakar; düşerse her bulguyu adıyla söyler |
| `assertHasName(name)` | TalkBack'in düğüme verdiği ad: içerik açıklaması, yoksa yazısı |
| `assertTouchTargetOf()` | Bir parmağın basabileceği alan Android'in istediği kadar büyüktür, 48dp; başka alışkanlıkları olan bir tema için `assertTouchTargetOf(PantrixPlatform.of(…))`. Ölçülen çizilen değil, basışı alan bölgedir |
| `performShortcut(shortcut)` | Kısayola bir donanım klavyesinin bastığı gibi basar: kısayolun dediği gibi Ctrl, Alt ve Shift basılı, sonra tuşu |
| `performPaste(text, clipboard)` | Metni testin panosuna koyar, sonra düğümde Ctrl+V'ye basar: `Modifier.onPaste`'in duyduğu o metindir. Bir metin alanına `performTextInput` ile yazılır |
| `readText()` | Düğümün gösterdiği metin: bir metin alanının tuttuğu, yoksa yazıları ve birleştirdiklerinin yazıları, satır satır |
| `advanceTimeBy(milliseconds)`, `advanceTimeByFrame()` | Tutulan testin saatini (`mainClock.autoAdvance = false`) ilerletir ve Compose'un ana iş parçacığına gönderdiğini onunla teslim eder: Robolectric onu ancak döngüsü boşaltılınca koşturur |
:::

Bir overlay kendi penceresidir; Robolectric ise hiçbir pencereyi çizmez, hiçbirine odağı vermez ve yanındaki bir basışı hiçbirine söylemez. Android'in bir cihazda böyle bir pencereye söylediğini testte bunlar söyler:

:::table
| API | Ne yapar |
| :--- | :--- |
| `untilShown()` | Testin son adımının açtığı bir dialog'un ya da sheet'in gelmesini bekler: penceresinin ilk çizimini yarım saniye bekler, o çizim testte hiç gelmez ve kontrolleri o zamana kadar yoktur. Bir menü, bir popover ve bir liste açılır açılmaz oradadır |
| `pressOutsideThePopup()` | En yeni popup'a, yani bir menüye, bir popover'a ya da bir listeye, dışına basıldığını söyler: kapanmayı ister, başka hiçbir şeye basılmaz |
| `pressBesideThePopup(tag, at)` | En yeni popup'ın yanındaki `tag` etiketli düğüme basar, popup da duyar: basışı geçiren bir popover için (`passesPresses`) |
| `pressAsTheWindowDoes(tag, keyCode)` | `tag` etiketli düğümün penceresinde bir tuşa Android'in kendi penceresinin adımlarıyla basar; `performKeyInput` bu adımların yanından geçer. Escape bir menüyü ve bir dialog'u böyle kapatır, bir tuş ekranı dokunma kipinden böyle çıkarır |
| `leaveTouchModeAsAKeyDoes()` | Kullanılmaya başlanan bir klavyenin yaptığı gibi bütün pencereleri dokunma kipinden çıkarır: yalnızca basılan bir şey de o zaman odağı alabilir ve halka çizilir |
:::

`pressAsTheWindowDoes` ve `leaveTouchModeAsAKeyDoes` yalnızca Robolectric içindir; cihazdaki bir test tuşa orada basar.

Piksel ve renk yardımcıları modülde yoktur: piksellerde bir renk aramak bileşenin çizimine bağlıdır ve yalnızca Pantrix'in kendi testlerinde kalır.

### 3.6. Ekran görüntüleri

Modülde ekran görüntüsü testleri için bir yardımcı yoktur, modül Roborazzi'ye de bağlı değildir: hangi araçla ve nereye kaydedileceği uygulamanın seçimidir. Pantrix'in kendi kurulumu, bir uygulamanın modülü için yazılmış hâliyle:

```kotlin
// Uygulama modülünün build.gradle.kts'i.
plugins {
    id("io.github.takahirom.roborazzi") version "1.83.0"
}

roborazzi {
    outputDir.set(layout.projectDirectory.dir("screenshots"))
}

dependencies {
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.83.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.83.0")
}

tasks.withType<Test>().configureEach {
    // Robolectric, bir ekran görüntüsünün istediği gibi Android'in kendi çizicisiyle çizer.
    systemProperty("robolectric.graphicsMode", "NATIVE")
    // captureRoboImage'a verilen dosya adı build.gradle.kts'in yanına değil outputDir'e düşer.
    systemProperty("roborazzi.record.filePathStrategy", "relativePathFromRoborazziContextOutputDirectory")
}
```

```kotlin
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h800dp-mdpi")
class CheckoutScreenshotTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun checkout() = runComposeUiTest {
        setContent { PantrixTestTheme { CheckoutScreen() } }
        onRoot().captureRoboImage("Checkout.png") // com.github.takahirom.roborazzi.captureRoboImage
    }
}
```

Referanslar `./gradlew :app:recordRoborazziDebug` ile kaydedilir, `verifyRoborazziDebug` ile denetlenir. Pantrix'in bundan öğrendikleri:

*   **Sahneyi `PantrixTestTheme` kurar.** Tema, dil ve yazı ölçeği sabitlenmezse resim makineden makineye değişir. Bir tarih gösteren sahne bir `TestClock` almalı: almazsa resim her ay değişir.
*   **Açık ve koyu.** Pantrix'in kendi sahneleri iki kez çizilir, koyusu `…Dark` adıyla; bir kayıt ne çizerse çizsin başarılıdır, bu yüzden koyu resimlere de bakılır.
*   **Referanslar sürümlere bağlıdır.** Yeni bir Compose ya da Robolectric bir gölgeyi ya da bir çizgiyi bir piksel kaydırabilir: referanslar sürümü getiren değişiklikte yeniden kaydedilir ve resimler karşılaştırılır.

### 3.7. Cihaz otomasyonu: Maestro

Pantrix'in etiketleri Android'in erişilebilirlik ağacına `resource-id` olarak ulaşır: en dıştaki tema ve her modal ya da popup katmanının kökü `testTagsAsResourceId`'yi açar. Bir [Maestro](https://maestro.dev) akışı bir bileşeni `id:` ile, ekranın kodundaki anahtarla bulur; uygulama başka bir dilde açılınca akış kırılmaz.

Uygulamanın kendisinin açtığı bir pencere, kendi `Popup`'ı ya da `Dialog`'u, bu köklerin dışındadır: gösterdiğinin kökü `Modifier.pantrixAutomationRoot()`'u kendisi taşır.

```kotlin
Popup(onDismissRequest = onClose) {
    PantrixModalLayer {
        PantrixSurface(modifier = Modifier.pantrixTransientsRoot().pantrixAutomationRoot()) {
            PantrixButton(text = stringResource(R.string.close), onClick = onClose, tagKey = "close_layer")
        }
    }
}
```

```yaml
appId: ${APP_ID}
---
- launchApp:
    stopApp: true
- tapOn:
    id: "Button_browse"
- tapOn:
    id: "TextField_search"
- inputText: "PantrixSheet"
- tapOn:
    id: "Card_sheet"
```

**Demo'nun akışları** `app/maestro/` altındadır; kataloğun her sayfasının bir akışı vardır:

*   **`flows/shell/`:** uygulamanın kabuğu: genel bakış, katalog, bir bileşen sayfası ve ayarlar. `shell` etiketli.
*   **`flows/<bölüm>/<sayfa>.yaml`:** kataloğun her sayfası, bölümünün klasöründe (`flows/form/checkbox.yaml`). Bir akış sayfasını bağlantısıyla açar, `pantrixui-android://page/<anahtar>`; her örneğin kartını sayfanın sırasıyla görünüme getirir, koduna geçip örneğe döner; sonra sayfanın bileşeninin ne için olduğunu dener: basmak, yazmak, seçmek, açıp kapamak. `page` ve bölümün adıyla (`form`) etiketli.
*   **`flows/fold/`:** katlanabilir bir telefonun iç ekranında, kitap gibi tutulurken bakılan sayfalar. `fold` etiketli.
*   **`subflows/`:** ortak adımlar: bir sayfayı bağlantısıyla açmak, bir örneğin kartı, bir öğeyi ekranın ortasına getirmek, seçili olan ya da olmayan bir seçenek, bir bölümü açmak.

Demo'nun `MaestroFlowsTest`'i akışların kataloğa ayak uydurduğunu denetler: her sayfanın bölümünün klasöründe bir akışı vardır, akış sayfayı bağlantısıyla açar ve sayfanın örneklerine sırayla uğrar. Akışsız eklenen bir sayfa ya da örnek testi cihazsız düşürür.

:::table
| Nasıl | Komut |
| :--- | :--- |
| Elle | Debug derlemesinde `maestro test -e APP_ID=com.pantrixui.android.demo.debug -e LINK_SCHEME=pantrixui-android-debug app/maestro/flows/platform/clipboard.yaml` |
| Gradle | `./gradlew :app:maestroTest`: debug derlemesini yalnızca o cihaza kurar ve akışları koşturur |
| Tek bölüm | `./gradlew :app:maestroTest -Pmaestro.flows=flows/form` |
:::

*   **İsteğe bağlıdır** ve `check`'e girmez: bir akış bir cihaz ister, Maestro da derlemeden ayrı kurulan bir programdır.
*   `-Pmaestro.flows=<yol>,…` yalnızca adını verdiği akışları koşturur: `app/maestro` içindeki dosyalar ya da klasörler (`flows/form`, `flows/shell/overview.yaml`); bir klasör altındaki her akışı getirir.
*   `-Pmaestro.include=<etiket>,…` yalnızca o etiketlerden birini taşıyan akışları, `-Pmaestro.exclude=<etiket>,…` hiçbirini taşımayanları koşturur. `fold` etiketli akışlar yalnızca istendiklerinde koşar.
*   **Rapor:** `app/build/maestro/report/` (JUnit), her koşudan önce boşaltılır; bir akışın düştüğü ekranın görüntüsü ve görünüm hiyerarşisiyle.
*   `-Pmaestro.device=<seri>` birkaç cihaz varken birini seçer (`emulator-5554`); `-Pmaestro.executable=<yol>` programı gösterir, varsayılanı `~/.maestro/bin/maestro`.

**Bir uygulamada.** Yukarıdaki görev demo'nun kendisinindir, bu deponun derlemesinden; bir uygulama onu hiçbir eklentiden almaz. Aynısı, kopyalanacak iki görev olarak: `-Pmaestro.device` cihazı, `-Pmaestro.flows` akışları adlandırır, projenin kökünden, rapor da `build/maestro/report.xml`'dir.

```kotlin
// app/build.gradle.kts: debug derlemesini tek bir cihaza kurar, sonra akışları onda koşturur.
val maestroDevice = providers.gradleProperty("maestro.device")
val maestroFlows = providers.gradleProperty("maestro.flows").orElse("maestro")

val installForMaestro by tasks.registering(Exec::class) {
    dependsOn("assembleDebug")
    val apk = layout.buildDirectory.file("outputs/apk/debug/app-debug.apk").get().asFile
    commandLine(buildList {
        add("adb")
        maestroDevice.orNull?.let { addAll(listOf("-s", it)) }
        addAll(listOf("install", "-r", apk.path))
    })
}

val maestroTest by tasks.registering(Exec::class) {
    group = "verification"
    description = "Runs the Maestro flows on the device the debug build was installed on."
    dependsOn(installForMaestro)
    val report = layout.buildDirectory.file("maestro/report.xml").get().asFile
    commandLine(buildList {
        addAll(listOf("maestro", "test"))
        maestroDevice.orNull?.let { addAll(listOf("--device", it)) }
        addAll(listOf("-e", "APP_ID=com.example.app.debug", "--format", "junit", "--output", report.path))
        addAll(maestroFlows.get().split(',').map { rootProject.file(it).path })
    })
}
```

**Hangisi ne zaman:** bir ekranın davranışı, erişilebilirliği ve Android'in kuralları yerel testlerde (Robolectric'te `runComposeUiTest`) sınanır. Maestro bir cihazda gerçek bir uygulamanın kurulduğunu ve etiketlerin sisteme ulaştığını gösterir; klavyeyi, sistem çubuklarını, sistemin kendi pencerelerini ve gezinmeyi de içine alır.

## 4. Pantrix olmadan {#without}

Aşağıdakiler kütüphane olmadan bir projeye kopyalanabilecek en kısa biçimlerdir; Pantrix'in kodu (`ui/testing/src/`) aynısını testleri ve uç durumlarıyla yapar.

### 4.1. Etiketi tek yerde kurmak

```kotlin
// main: bileşen etiketini bununla kurar.
fun testTagOf(component: String, key: String, scope: String? = null): String {
    val slug = key.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(32).trimEnd('_')
    return listOfNotNull(scope, "${component}_$slug").joinToString(".")
}

// test: test de aynısını çağırır.
fun SemanticsNodeInteractionsProvider.onComponent(component: String, key: String, scope: String? = null) =
    onNode(hasTestTag(testTagOf(component, key, scope)))
```

### 4.2. Sabit bir tema ve testin panosu

```kotlin
class KeptClipboard : Clipboard {
    val entries = mutableListOf<ClipEntry?>()
    override suspend fun getClipEntry(): ClipEntry? = entries.lastOrNull()
    override suspend fun setClipEntry(clipEntry: ClipEntry?) { entries += clipEntry }
}

@Composable
fun FixedScreen(clipboard: Clipboard = remember { KeptClipboard() }, content: @Composable () -> Unit) {
    val drawn = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(drawn.density, fontScale = 1f),
        LocalLayoutDirection provides LayoutDirection.Ltr,
        LocalClipboard provides clipboard,
        content = content
    )
}
```

Temanın kendi varsayılanları da (dil, karanlık mod, hareket) aynı biçimde açıkça verilmelidir; hangileri olduğu temanın parametrelerinde okunur.

### 4.3. Etiketleri Android'in otomasyonuna açmak

```kotlin
// Kökte bir kez; bir Dialog ya da Popup ayrı bir pencere olduğundan onun kökünde de.
Modifier.semantics { testTagsAsResourceId = true }
```

## 5. Yardımcının yapmadıkları {#limits toc="5. Yapmadıkları"}

*   **Ekran görüntüsü yardımcısı.** Modül Roborazzi'ye bağlı değildir (3.6).
*   **Piksel ve renk yardımcıları.** Pantrix'in kendi testlerinde kalır.
*   **Pencereyi ve saati kendiliğinden sabitlemek.** `window` verilmezse ekran testin çizdiği penceredir; `clock` verilmezse cihazın saatidir.
*   **Bir bileşenin içini bilmek.** Modül bileşenleri adlarıyla bilir; bir bileşenin parçalarının adları (`Segment`, `Day_2026_10_24`) o bileşenin KDoc'undadır.

## 6. Test etmek {#testing}

Modülün kendi testleri Robolectric altında koşar: bulma, tema, eşdeğerler ve doğrulamalar (`PantrixTagsTest`, `PantrixTestThemeTest`, `TestDoublesTest`, `PantrixAssertionsTest`). Kendi manifestleri yoktur: etkinlik `ui-test-manifest`'ten gelir.

Pantrix'in kendi testleri de modülü kullanır. Bileşenlerin testlerinin `TestTheme`'i `PantrixTestTheme`'in üstünde ince bir sarmalayıcıdır: renkler, hareket ve tanılama içindeki bir temadan gelir. Olaylar ve dokunsal geri bildirim `RecordingAnalytics` ve `RecordingHaptics` ile tutulur.

Saat iki farkla okunur: koştuğu makinenin farkıyla yazılan bir test, cihazın saatini okuyan bir bileşende de geçerdi.

## 7. Tuzaklar {#pitfalls}

*   **`waitForIdle` testin saatini ilerletir.** Saat kendiliğinden ilerlerken (`mainClock.autoAdvance`, varsayılan) bekleyen bir bulgu `waitForIdle`'da gelir. Saati elle süren bir testte gelmez: `assertNoFindings` saati kendisi ilerletir, elle yazılan bir bakış ilerletmez.
*   **Tutulan bir saat kendiliğinden bir şey teslim etmez.** Robolectric, Compose'un ana iş parçacığına gönderdiğini ancak döngüsü boşaltılınca koşturur: `mainClock.autoAdvance = false`'tan sonra `advanceTimeBy(milliseconds)` ve `advanceTimeByFrame()` saati ilerletir ve onunla değişeni teslim eder.
*   **Bir overlay'in penceresi bir kare geç gelir.** Bir dialog, bir sheet ya da bir popup kendi penceresidir ve içeriğini ilk karesinden sonra gösterir: test overlay'in düğümlerini bulmadan önce `untilShown()` çağırır.
*   **Cihazınkiyle aynı farkı kullanan bir saat testi bir şey göstermez.** UTC+3'teki bir makinede `{ 3.hours }` ile yazılan bir test, ekranın saatini okumayan bir grafikte de geçer. İki farkla okumak (İstanbul ve New York) bunu önler.
*   **Temanın dışından verilen bir local temanınkine yenilir.** `PantrixTestTheme` panoyu ve huylarını, yazı ölçeğini ve dosya seçiciyi kendisi verir; bunları temanın dışından veren bir test değerini ekrana ulaştıramaz (`CompositionLocalProvider(LocalClipboard provides …) { PantrixTestTheme { … } }`). Parametreyle ya da temanın içinden verilirler. Dışarıdan verilen bir ekran yoğunluğu ve bir saat geçer: tema yalnızca yazı ölçeğini, saati de yalnızca `clock` verildiğinde değiştirir.
*   **`setContent` bir testte bir kez çağrılır.** İkinci çağrı hata verir; değişen bir parametre `mutableStateOf` ile verilir.
*   **Dokunma kipinde bir basış odak vermez.** Bir cihazda bir `clickable`'a basmak ona odak vermez (`Focusability.SystemDefined`); bir testin `requestFocus()`'u verir. Bir basıştan sonra bir tuş bekleyen bir ekran bir cihazda da denenir ([pano rehberi](/docs/guides/clipboard), 7. bölüm).
*   **Maestro'da seçili bir seçenek iki ayrı özelliktir.** Android yalnızca sekme rolündeki bir düğümü (bir sekme, alt çubuğun ve yan menünün bir satırı) `selected`, ötekileri `checked` olarak verir. Demo'nun `subflows/assert_chosen.yaml` ve `assert_not_chosen.yaml`'ı `checked`'e bakar; bir sekmeye `selected: true` ile bakılır.
*   **Debug derlemesinin bağlantısı.** Debug derlemesi `pantrixui-android-debug://`'yı, sürüm derlemesi `pantrixui-android://`'yı dinler; ötekiyle verilen bir akış hiçbir şey açmaz, sonraki adım orada olmayan bir sayfayı arar (emülatörde görüldü).
*   **Android eklentisinin `installDebug`'ı bağlı her cihaza kurar.** `-Pmaestro.device`'a bakmaz: iki cihaz bağlıyken öbüründeki uygulama orada koşan bir akışın ortasında yeniden kurulur. Bu yüzden `maestroTest` ona bağlanmaz: debug derlemesinin APK'sını `adb -s <seri> install` ile yalnızca seçilen cihaza kendisi kurar.
*   **Ortalanamayan bir öğe.** `centerElement: true` sayfanın sonundaki bir öğeyi ortaya getiremez, zaman aşımına kadar kaydırır ve "No visible element found" der. Demo'nun `subflows/show.yaml`'ı onu önce kısa zaman aşımlı isteğe bağlı bir adımla ortalar, sonra öğenin ekranda olmasıyla yetinir.
*   **Bir kartın kodu açıklamasının altında, ekranın dışında kalabilir.** Açıklaması uzun bir örnekte koda geçmek kod bloğunu ekranın altına koyar: `assertVisible` düşer. Demo'nun `subflows/example.yaml`'ı kod bloğuna kadar aşağı kaydırır (`visibilityPercentage: 10`), sonra anahtara döner.
*   **Bir örneğin kendi kaydırıcısı kaydırmayı alabilir.** Maestro ekranın ortasından kaydırır; orada sabit yükseklikte uzun bir belge duruyorsa kaydırmayı o alır, sayfa yerinde kalır. Böyle sayfaların akışları sayfayı kaydıran adımları kartların yanındaki boşluktan atar (`subflows/*_gutter.yaml`).
*   **Bir koşul orada olan bir öğeyi yedi saniye bekler.** `when: notVisible` ya da `repeat: while: notVisible`, öğe ekrandayken zaman aşımına kadar bekler, sonra atlanır. Yedekler yalnızca onlara gerek duyan sayfalarda durur.
*   **Açıklaması olmayan bir öğe ağaçta yoktur.** Açıklama verilmeyen bir avatar, açıklamasız bir rozet ya da simge TalkBack'ten gizlenir; Maestro da onu görmez. Bir rozetin sayısı üstünde durduğu simgenin adındadır: akış ona bakar.
*   **`id:` bir düzenli ifadedir.** Pantrix'in etiketlerindeki `.` her karakterle eşleşir; zararsızdır. Yazıldığı gibi alınan anahtarlarda, bir JSON görünümünün satırları gibi, `$`, `[` ya da `(` olabilir: onlar kaçırılmalıdır.
*   **Anahtarsız bir bileşenin etiketi koddaki yerine bağlıdır.** Bir akışın bastığı her bileşen bir `tagKey` almalıdır.

## 8. Doğrulama {#verification}

### Testler

:::table
| Ne | Nerede |
| :--- | :--- |
| Bulma: anahtar ve kesilişi, kapsam zinciri, anahtarsız bulma, parçalar, ekranın etiketleri ve birleşik ağaç | `ui/testing/src/test/.../PantrixTagsTest.kt` |
| Tema: varsayılanlar, verilenler, pencere ve durumun korunması, pano ve onun üstünde odak alan bir metin alanı, seçici, saat, tanılama, bekleyen bulgu | `PantrixTestThemeTest` |
| Eşdeğerler: analitik, dokunsal geri bildirim, seçicinin cevapları, saat, pano ve yazılamayan bir pano | `TestDoublesTest` |
| Doğrulamalar: ad, metin, dokunma hedefi, kısayol, yapıştırma ve `shortcutRoot`'tan sonra pencerenin kökünde duyulan yapıştırma | `PantrixAssertionsTest` |
| Overlay'lerin pencereleri: dışına basış, geçirilen bir basış, bir tuş, dokunma kipi | `WindowsTest` |
| Etiketin metni | `ui/foundation/src/test/.../testing/TestTagTest.kt` |
| Ekranın saati ve onu okuyanlar | `PantrixClockTest`, `TimeTextFieldTest`, `ElasticDatePickerTest`, `ChartScreenClockTest` |
| Ekranın seçicisi | `FilePickerTest` |
| Akışlar kataloğa ayak uydurur | `app`, `MaestroFlowsTest` |
:::

Test modülünün 40 testi 2026-12-24'te Robolectric altında geçti.

### Emülatörde görülenler

*   **Android emülatörü (API 34, 411dp'lik bir telefon, 2026-11-27):** Analytics Connector, Pano ve Dosyalar sayfalarının akışları, debug derlemesinin `APP_ID`'si ve `LINK_SCHEME`'i verilerek Maestro'nun CLI'ıyla geçti. `uiautomator dump`'ta etiketler `resource-id` olarak görünür, bir sayfanın kapsamındakiler de (`clipboard.Button_language`).
*   **Gerçek bir telefon (Galaxy S10e, Android 12, 360dp, 2026-12-24):** 32 sayfanın akışları Maestro'nun CLI'ıyla geçti. Emülatörden kısa ekranında biri düştü: aranan seçenek açık bir listenin altında kalıyordu, akış artık listeyi kaydırıyor. Kayan bir listeye basmak yalnızca kaymayı durdurur: basıştan önce `waitForAnimationToEnd` gerekir.

### Doğrulanmayanlar

*   Maestro Cloud.
*   3.6'nın ekran görüntüsü kurulumu ve 3.7'nin Maestro görevleri, bir uygulama için yazıldıkları hâliyle: bu deponun kurulumunu yeniden söylerler, bir uygulamanın derlemesinde koşturulmadılar.
*   Testin panosuyla açılan bir metin alanının menüsü ya da seçim araç çubuğu.

## 9. Bu depoda nerede {#repository toc="9. Depoda"}

*   Test modülü: `ui/testing/src/main/kotlin/com/pantrixui/android/testing/` (`PantrixTags.kt`, `PantrixTestTheme.kt`, `TestClipboard.kt`, `RecordingAnalytics.kt`, `RecordingHaptics.kt`, `TestFilePicker.kt`, `TestFileSaver.kt`, `TestShareSheet.kt`, `TestClock.kt`, `PantrixAssertions.kt`, `MainClock.kt`, `Windows.kt`).
*   Temelin eklemeleri: `testing/TestTag.kt` (`pantrixTestTagOf`), `date/PantrixClock.kt`, `files/FilePicker.kt` (`LocalFilePicker`); otomasyon köprüsü `testing/AutomationBridge.kt`'dir (`pantrixAutomationRoot`).
*   Maestro: akışlar `app/maestro/`'da; görev `build-logic/src/main/kotlin/com/pantrixui/android/plugins/maestro/`'da (`pantrix.demo.maestro`, `app`'te uygulanır).
*   Demo: `app/src/main/kotlin/com/pantrixui/android/demo/samples/TestTagsSamples.kt`, `FilesSamples.kt`, `DatePickerSamples.kt`.

## 10. Açık kalanlar {#open}

Testin panosuyla açılan bir metin alanının menüsü ve akışların gerçek bir cihazda bütün bir koşusu.
