---
title: Temayı izleyen sistem çubukları
description: Kendi koyu tema düğmesi olan bir Android uygulamasında sistemin çizdiği parçaların, durum çubuğunun ve gezinme çubuğunun, neden sistemin koyu modunda kaldığı, kütüphanenin bunun için ne verdiği ve nasıl test edildiği. Sorun Pantrix'e özgü değildir: kendi temasını seçtiren ve kenardan kenara çizen her Jetpack Compose uygulamasında aynı biçimde görünür.
---

Burada Android hakkında söylenenler androidx.activity'nin `EdgeToEdge.kt`'sinde ve androidx.core'un `WindowInsetsControllerCompat`'ında okundu. Doğrulanamayanlar 7. bölümde sayılır.

## 1. Sorun {#problem}

:::aside system-bars
### Belirti

*   Uygulamanın kendi düğmesiyle koyu temaya geçilir; sistem açık modda kalır. Durum çubuğunun saati ve simgeleri koyu kalır ve koyu zeminde okunmaz; gezinme çubuğunun düğmeleri de öyle.
*   Tersi de olur: sistem koyu modda, uygulama açık temada. Simgeler açık renkte kalır ve beyaz zeminde kaybolur.
:::

### Neden

Çubukların görünüşü uygulamanın temasında değil, penceresindedir:

:::table
| Ne | Ne belirler | Varsayılan |
| :--- | :--- | :--- |
| Durum çubuğunun simgeleri | `WindowInsetsControllerCompat.isAppearanceLightStatusBars` (koyu simgeli çubuğa "açık çubuk" denir) | `enableEdgeToEdge()` bunu sistemin gece moduna göre ayarlar (`SystemBarStyle.auto`) |
| Gezinme çubuğunun simgeleri | `WindowInsetsControllerCompat.isAppearanceLightNavigationBars` | Aynısı |
| Yazılım klavyesi | Giriş yönteminin kendi teması | Sistemin modu |
:::

Compose'un hiçbir API'si bunlara ulaşmaz: `isSystemInDarkTheme()` yalnızca sistemin modunu okur, uygulamanın seçimini pencereye söylemez.

## 2. Çözüm {#fix}

Ekranın koyu mu açık mı olduğunu bilen tek yer en dıştaki temadır. Her bileşimden sonra pencerenin çubuk simgelerini ayarlar. İçindeki bir tema (açık ekranda koyu bir kart) çubuklara dokunmaz: pencerenin çubukları bütün ekranındır.

## 3. Pantrix ile {#with}

`PantrixTheme` bunu kendiliğinden yapar; uygulama bunun için bir şey yazmaz. Okurun seçtiği koyuluk temaya verilir, çubuklar onu izler:

```kotlin
val dark = settings.dark ?: isSystemInDarkTheme()
PantrixTheme(preset = Brand, colors = rememberPantrixColors(Brand, darkTheme = dark)) {
    App()
}
```

*   **Kenardan kenara:** uygulama yine `enableEdgeToEdge()`'i çağırır; çubuklar saydamdır, uygulama arkalarına çizer. Tema, `enableEdgeToEdge`'in sistemin moduna göre seçtiği simgeleri her değişiklikte kendi zeminine göre yeniden ayarlar.
*   **Koyuluk** temanın zemininden okunur: `background`'ı beyazdan çok siyaha yakın olan tema koyudur.
*   **Klavye uygulamanın değildir.** Giriş yöntemi onu sistemin modunu izleyen kendi temasıyla çizer: koyu bir uygulama açık bir klavye açabilir.

### 3.1. Çubuklarını kendisi ayarlayan uygulama

Çubuklarını kendi renklerine boyayan (ve kenardan kenara çizmeyen) ya da simgelerini kendisi seçen bir uygulama temaya onlara dokunmamasını söyler:

```kotlin
PantrixTheme(preset = Brand, followSystemBars = false) {
    App()
}
```

Pantrix'in kendi katmanları (sheet, dialog) pencerelerinin simgelerini yine uygulamanın penceresinden okur: uygulamanın seçimi onlara da ulaşır.

## 4. Pantrix olmadan {#without}

### 4.1. Composable

```kotlin
/** Sistemin çubuklarını [dark] temaya uydurur; en dıştaki temanın içinde bir kez çağrılır. */
@Composable
fun FollowSystemBars(dark: Boolean) {
    val view = LocalView.current
    if (view.isInEditMode) return
    SideEffect {
        val window = view.context.activity()?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            // Android koyu simgeli çubuğa açık çubuk der.
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}

private tailrec fun Context.activity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.activity()
    else -> null
}
```

### 4.2. Uygulamanın kökünde

Uygulamanın kökünde, temasının hemen içinde:

```kotlin
MyTheme(dark = dark) {
    FollowSystemBars(dark)
    App()
}
```

## 5. Test {#testing}

Çubukların durumu Robolectric altında okunur: bir test temayı koyu ve açık yapar ve etkinliğin penceresine simgelerini sorar.

```kotlin
@Test
fun the_bars_icons_follow_the_theme_as_it_changes() = runComposeUiTest {
    var dark by mutableStateOf(true)
    var activity: Activity? = null
    setContent {
        activity = LocalActivity.current
        PantrixTheme(darkTheme = dark) { Box(Modifier.size(8.dp)) }
    }
    val window = checkNotNull(activity).window
    val bars = WindowCompat.getInsetsController(window, window.decorView)
    assertFalse(bars.isAppearanceLightStatusBars)
    dark = false
    waitForIdle()
    assertTrue(bars.isAppearanceLightStatusBars)
}
```

Önizleme sistem çubuğu çizmez: simgelerin nasıl göründüğü bir cihazda ya da emülatörde görülür.

## 6. Tuzaklar {#pitfalls}

*   **İç içe temalar.** Açık bir ekranın içindeki koyu bir kart çubukları değiştirmemelidir. Onları yalnızca en dıştaki tema ayarlar.
*   **`enableEdgeToEdge`'in sırası.** `enableEdgeToEdge()` simgeleri sistemin moduna göre ayarlar. Bileşimden sonra çağrılırsa temanınkini ezer: `onCreate`'te, `setContent`'ten önce çağrılır.
*   **`ContextWrapper`.** `LocalView.current.context` her zaman bir `Activity` değildir; etkinliğe sarmalayıcıların içinden ulaşılır.
*   **Bir dialog'un penceresi.** `Dialog` kendi çubukları olan ayrı bir penceredir; Pantrix'in katmanları onlara uygulamanın simgelerini verir, uygulamanın kendi `Dialog`'u bunları kendisi ayarlar.
*   **Renkli çubuklar.** Kenardan kenara çizmeyen ve çubuklarını kendi rengine boyayan bir uygulamada simgeler temanın zeminine değil o renge göre seçilir: `followSystemBars = false`.

## 7. Doğrulama {#verification}

### Testler

*   `ui/foundation`'ın testleri (`SystemBarsTest`, Robolectric): simgeler temanın koyuluğunu izler ve o değişince değişir; `followSystemBars = false` uygulamanın ayarına dokunmaz; iç içe bir tema çubuklardan hiçbir şeyi değiştirmez.

### Emülatörde görülenler

*   Android emülatöründe (API 34, 411dp'lik bir telefon, sistem açık, 2026-11-27), demo'da: açık temasında durum çubuğunun saati ve simgeleri koyuydu; kendi düğmesiyle koyu temaya geçilince koyu zeminde beyaz oldular. Bir alanın klavyesi sistemin modunda, açık kaldı.
*   Gerçek bir telefonda (Galaxy S10e, Android 12, üç düğmeli gezinme çubuğu, sistem açık, 2026-12-24), demo'da: açık temada düğmeler açık zeminde koyuydu, uygulamanın kendi düğmesiyle koyu temaya geçilince koyu zeminde açık renkte oldular ve geri dönünce yine koyulaştılar. Düğmelerin arkasında Android'in kendi perdesi durur (`enableEdgeToEdge`): koyu temada uygulamanın barından biraz koyudur.

### Elle bozulan davranışlar

*   Bu depoda yok: testler ayar çıkarılarak denenmedi.

### Doğrulanmayanlar

*   Bir cihazda tersi: sistem koyu, uygulamanın düğmesi açık.

## 8. Bu depoda nerede {#repository toc="8. Depoda"}

*   `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/SystemBars.kt`.
*   `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/theme/PantrixTheme.kt`: en dıştaki tema ve `followSystemBars`.
*   `ui/foundation/src/test/kotlin/com/pantrixui/android/foundation/platform/SystemBarsTest.kt`.
