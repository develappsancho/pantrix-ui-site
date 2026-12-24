---
title: Bir ekranın hâllerini önizlemek
description: Android Studio'da bir ekranın önizlemesinin neden günden güne ve katlanabilir bir cihazdaki uygulamadan farklı çizildiği, bir ekranın hâllerinin kendi pencerelerinde, uygulamanın temasıyla, koyu ve açık nasıl önizlendiği ve bir ekran görüntüsü testinin aynı hâlleri nasıl çizdiği. Sorun Pantrix'e özgü değildir: ekranlarını önizleyen her Jetpack Compose uygulamasında aynı biçimde görülür.
---

Compose hakkında söylenenler Google'ın Compose UI 1.13'ünün kaynaklarında (`ui-tooling-preview`'daki `Preview.kt`, `PreviewParameter.kt`) okundu ya da bu depoda koşan bir testte görüldü; denenmeyenler 6. bölümde yazılıdır.

## 1. Sorun {#problem}

:::aside previews
### Belirti

*   Bugünün tarihini gösteren bir ekran her gün değişir; aynı hâlden çizilen ekran görüntüsü testi ay dönümünde düşer.
*   Bir ekranın koyu önizlemesi içine `uiMode` yazılmış ikinci bir fonksiyondur, ve koyu hâlin ekran görüntüsü testi onu açık çizer: test koyuluğu önizlemenin notundan değil, Robolectric'in yapılandırmasından okur.
*   Katlanabilir bir cihazın iki yarısının önizlemesi tek bölme gösterir: önizlemenin boyunda katlanma yoktur, ekrana pencerenin katlı olduğunu hiçbir şey söylemez.
*   Bir ekranın hâlleri iki kez sayılır, bir kez önizlemeler, bir kez ekran görüntüsü testleri için, ve iki liste ayrışır.
:::

### Neden

*   **Tema varsayılanlarını cihazdan okur.** Bir uygulama için doğrusu budur; önizlemede cihaz, önizlemenin yapılandırmasının söylediğidir: gece kipi ve IDE'nin çalıştığı makinenin saati.
*   **`@Preview` boyu ve yapılandırmayı söyler, pencerenin katlanmalarını söylemez.** `widthDp`, `heightDp`, `locale`, `fontScale` ve `uiMode` önizlemeye ulaşır; katlanma Jetpack WindowManager'ındır, önizlemede yoktur.
*   **Test teması bir testindir.** `PantrixTestTheme` bunların hepsini sabitler, ama yalnızca test kaynak kümesine giren `com.pantrixui.android:testing`'tedir: `main`'deki bir önizleme onu kullanamaz.

## 2. Çözüm {#fix}

:::table
| # | Parça | Ne verir |
| :--- | :--- | :--- |
| 1 | **Uygulamanın temasının çevresinde bir önizleme teması.** Koyu ya da açık, pencere ve saat önizlemenin seçimidir | Önizleme her gün aynıdır, ve söylediği penceredendir |
| 2 | **Hâller bir liste olarak.** Bir `PreviewParameterProvider` onları sayar | Her hâl bir önizlemedir, liste bir kez yazılır |
| 3 | **Pencereler boyut olarak.** `@Preview(widthDp, heightDp)`, ve bir boyutun söylemediği için pencere | Ekran yerleştiği yerde görülür: telefon, tablet, katlanma |
| 4 | **Aynı hâller bir ekran görüntüsü testinde.** Test aynı listeyi `PantrixTestTheme` içinde dolaşır | Önizlenen, denetlenendir |
:::

## 3. Pantrix ile {#with}

### 3.1. Önizlemenin teması

`PantrixPreviewTheme`, `com.pantrixui.android:foundation`'dadır (`com.pantrixui.android.foundation.theme`). Uygulamanın kendi teması onun içine konur: bir başkasının içindeki tema, kendisi vermedikçe dıştakinin verdiğini korur; kendi renkleri de dıştaki ne ise öyle koyu ya da açıktır.

:::table
| Parametre | Varsayılan | Neyi sabitler |
| :--- | :--- | :--- |
| `dark` | `false` | Önizlemenin gece kipi ne olursa olsun koyu ya da açık |
| `window` | `null`: önizlemenin kendisi | Ekrana içinde olduğu söylenen pencere, boyu ve katlarıyla; bütün önizlemenin üstünde durur |
| `clock` | `null`: cihazınki | Ekranın okuduğu an: `rememberToday()`, bir saat seçicinin saati, bir grafiğin anları |
| hareket | Azaltılmış | Hiçbir şey yarı yolda çizilmez |
:::

```kotlin
@Preview(widthDp = 411, heightDp = 891)
@Composable
private fun CheckoutDarkPreview() {
    PantrixPreviewTheme(dark = true, clock = PreviewClock) {
        AppTheme { CheckoutScreen(state = CheckoutState.Filled) }
    }
}

/** 24 Ekim 2026 öğlesi, UTC: her önizlemenin ve her ekran görüntüsünün gösterdiği an. */
val PreviewInstant: Instant = Instant.parse("2026-10-24T12:00:00Z")

val PreviewClock = PantrixClock(
    object : Clock {
        override fun now(): Instant = PreviewInstant
    }
) { Duration.ZERO }
```

*   **Dil sabitlenmez.** İçerideki uygulama teması bir dil vermedikçe, kendi dilini tutan bir uygulamanın yaptığı gibi (`PantrixTheme(locale = …)`), önizlemenin yapılandırmasınındır: `@Preview(locale = "tr")`.
*   **`AppTheme` uygulamanındır.** Bir preset üstüne kurulan tema (`PantrixTheme(preset = Brand)`) preset'in koyu ya da açık renklerini `dark`'a göre alır; renkleri doğrudan verilen bir tema onları korur.

### 3.2. Bir ekranın hâlleri

Bir `PreviewParameterProvider` hâlleri bir kez sayar; önizleme onları parametre olarak alır ve her biri ayrı bir önizleme olarak çizilir:

```kotlin
class CheckoutStates : PreviewParameterProvider<CheckoutState> {
    override val values = sequenceOf(CheckoutState.Empty, CheckoutState.Filled, CheckoutState.Failed)
}

@Preview(widthDp = 411, heightDp = 891)
@Composable
private fun CheckoutPreview(@PreviewParameter(CheckoutStates::class) state: CheckoutState) {
    PantrixPreviewTheme(clock = PreviewClock) { AppTheme { CheckoutScreen(state = state) } }
}
```

### 3.3. Pencereler

*   **Bir boyut bir `@Preview`'dur.** `widthDp` ve `heightDp` temanın okuduğu penceredir: 411×891 bir telefon, 800×1280 dik duran bir tablet, 1280×800 yan yatmış biri. Bir fonksiyonun üstünde birkaç `@Preview` durur.
*   **Boyutun söylemediğini pencere söyler.** Bir katlanma, bir duruş, bir bölme: `PantrixPreviewTheme(window = PantrixWindow(DpSize(841.dp, 701.dp), posture = WindowPosture(listOf(fold))))`, kitap gibi tutulan katlanabilir bir cihazın iç ekranı. Pencere bütün önizlemenin üstünde durur, içinde açılan bir katman onu örter.

### 3.4. Aynı hâller bir ekran görüntüsü testinde

Test aynı sağlayıcıyı Robolectric'te, aynı koyuluk ve saatle `PantrixTestTheme` içinde dolaşır; Roborazzi her hâlin görüntüsünü yazar:

```kotlin
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w411dp-h891dp-xxhdpi")
class CheckoutScreenshotTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun every_state() = CheckoutStates().values.forEachIndexed { index, state ->
        runComposeUiTest {
            setContent {
                PantrixTestTheme(dark = true, clock = TestClock(PreviewInstant)) {
                    AppTheme { CheckoutScreen(state = state) }
                }
            }
            onRoot().captureRoboImage("screenshots/Checkout_$index.png")
        }
    }
}
```

`PantrixTestTheme` bir `TestClock`, önizleme bir `PantrixClock` alır: ikisine aynı an verilir. Bir testin nasıl koştuğu [test rehberinde](/docs/guides/testing) yazılıdır.

## 4. Pantrix'siz {#without}

Kütüphanesiz bir projeye kopyalanabilecek en kısa hâl: bir temanın cihazdan okuyacağı değerler, uygulamanın temasının çevresinde doğrudan verilir.

```kotlin
@Composable
fun FixedPreview(dark: Boolean = false, content: @Composable () -> Unit) {
    CompositionLocalProvider(
        LocalAppDark provides dark,               // uygulamanın kendi yereli: teması isSystemInDarkTheme() yerine bunu okur
        LocalAppClock provides PreviewClock,      // uygulamanın kendi saati: ekranları Clock.System yerine bunu okur
        LocalLayoutDirection provides LayoutDirection.Ltr,
        content = content
    )
}
```

Uygulamanın temasının cihazdan okuduğu her değer uygulamanın kendi bir yerelini ister: `isSystemInDarkTheme()`'i ya da `Clock.System`'i kendisi çağıran bir tema dışarıdan sabitlenemez.

## 5. Tuzaklar {#pitfalls}

*   **Önizlemede `PantrixTestTheme`.** Yalnızca test kaynak kümesine giren `com.pantrixui.android:testing`'tedir: `main`'deki bir önizleme onu görmez, onu `implementation`'a ekleyen bir uygulama test etkinliğini de yayımlar. Önizleme `PantrixPreviewTheme`'i alır.
*   **`uiMode` ve test.** `@Preview(uiMode = UI_MODE_NIGHT_YES)` önizlemeyi koyulaştırır, aynı hâlin ekran görüntüsü testi bu notu okumaz: `dark = true` ikisine de söyler.
*   **Renkleri doğrudan verilen tema.** Önizlemenin temasının içindeki `PantrixTheme(colors = BrandLight)` koyu bir önizlemede açık kalır: uygulama renk takımını `dark`'a göre kendisi seçer ya da temasını bir preset üstüne kurar.

## 6. Doğrulama {#verification}

### Testler

:::table
| Ne | Nerede |
| :--- | :--- |
| Koyu ve açık, içerideki uygulama temasının koyuluğu koruması ve preset'inin koyu renklerini alması, saat ve bütün önizlemenin üstünde duran pencere | `ui/foundation/src/test/.../theme/PantrixPreviewThemeTest.kt` (Robolectric) |
:::

### Elle bakılanlar

*   **Demo'nun "Önizlemenin teması" örneği** iç içe tema sayfasında: koyu, 24 Ekim 2026'da, 412 × 915 dp'lik bir telefonun penceresinde, Harbor preset'inin koyu renkleriyle, demo'nun kendi temasının içinde çizilen bir bölüm; Maestro akışı Android emülatöründe geçti (2026-11-27).

### Doğrulanmayanlar

*   Android Studio'nun önizleme panosunda çizilen bir önizleme: `PantrixPreviewTheme` testlerde ve demo'da çizildi, bir IDE'de değil.
*   3.4'teki ekran görüntüsü testi yazıldığı gibi: test rehberinin söylediklerini bir araya getirir, koşturulmadı.

## 7. Bu depoda nerede {#repository toc="7. Depoda"}

*   `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/theme/PantrixPreviewTheme.kt`, ve testi `ui/foundation/src/test`'te.
*   Demo: `app/src/main/kotlin/com/pantrixui/android/demo/samples/NestedThemeSamples.kt` ("Önizlemenin teması").
