---
title: Test
description: Bir uygulamanın arayüz testinin Pantrix'in bileşenlerini etiketleriyle nasıl bulduğu, ekranı Robolectric'te her makinede aynı nasıl çizdiği, cihazın hizmetlerini işin dışında nasıl tuttuğu ve aynı etiketlerle bir cihaza nasıl ulaştığı.
section: Başlarken
---

## Metin değil etiket {#tags}

Her bileşen, adından ve kendisine verilen `tagKey`'den kurulan, her dilde aynı bir etiket taşır. Bir test ya da bir Maestro akışı onu bununla bulur; bir sözcük çevrildiğinde bozulmaz.

:::table Bir etiket nasıl kurulur
- `PantrixButton(tagKey = "pay")`: `Button_pay`
- `TestScope("Checkout") { … }`: `Checkout.Button_pay`; bölümler iç içe geçer: `Checkout.Payment.Button_pay`
- `form.field("email", …)`: `TextField_email`: bağlı bir bileşen alanın `id`'siyle etiketlenir
- `PantrixSelect(tagKey = "country")`: `Select_country.SelectOption_tr`: bir kontrolün parçaları etiketinin içinde adlanır
:::

## Bir test {#test}

Yardımcılar `com.pantrixui.android:testing`'dedir. Bir test uygulamanın yerel testlerinden biridir: JVM'de, Robolectric'in Android'inde, `./gradlew :app:testDebugUnitTest` ile koşar.

```kotlin CheckoutScreenTest.kt
@RunWith(RobolectricTestRunner::class)
class CheckoutScreenTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun paying_reports_the_press_and_the_screen_has_no_findings() = runComposeUiTest {
        val findings = PantrixFindings()
        val analytics = RecordingAnalytics()
        setContent {
            PantrixTestTheme(findings = findings, analytics = analytics) { CheckoutScreen() }
        }
        onPantrixNode("TextField", "card_number").requestFocus().performTextInput("4242424242424242")
        onPantrixNode("Button", "pay").performClick()
        assertEquals(listOf("click"), analytics.eventsOf("Button").map { it.action })
        assertNoFindings(findings)
    }
}
```

:::rows
- **Koşturucu**: `runComposeUiTest`, eşyordamları bir testinki gibi koşan `androidx.compose.ui.test.v2`'den gelir.
- **Kaynaklar**: `unitTests.isIncludeAndroidResources = true` teste kütüphanenin yazı tiplerini, ikonlarını ve sözlerini verir.
- **Çizildiği Android**: `src/test/resources/robolectric.properties` seçer: `sdk=34`, bir de her kontrolün sığdığı bir ekran için `qualifiers=w1024dp-h768dp-mdpi`.
:::

## Her makinede aynı ekran {#theme}

`PantrixTestTheme` bir ekranın cihazdan alacaklarını sabitler: açık ya da koyu oluşu, dili, yoğunluğu, yazının ölçeğini, hareketi. Cihaz hizmetlerinin yerine geçenleri parametre olarak alır.

:::table Yerine geçenler
- `RecordingAnalytics()`: Bileşenlerin olayları, sırasıyla
- `RecordingHaptics()`: Çalınan dokunsal geri bildirimler
- `TestClipboard()`: Ekranın kopyaladıkları; Android 13'ün panosu ya da daha eski birininki
- `TestFilePicker(files)`: Her seçime verilen dosyalarla yanıt verir
- `TestClock(now, utcOffset)`: Ekranın saati; yalnızca test onu ilerlettiğinde ilerler
- `PantrixFindings()`: Tanılamanın buldukları, `assertNoFindings` için
:::

:::callout
**Bir tarih iki farkla okunur.** Tarih gösteren bir ekranın testi ona bir `TestClock` verir ve onu UTC'den iki farkla okur: tek bir fark makinenin kendisininki olabilir.
:::

## Bir testte başka bir pencere {#platforms}

Tema ekranı kendisine verilen pencerede çizer; bir tabletin iki paneli ve bir telefonun tek paneli aynı makinede iki testtir.

```kotlin InboxTest.kt
@OptIn(ExperimentalTestApi::class)
@Test
fun a_tablet_shows_the_list_beside_the_message() = runComposeUiTest {
    setContent {
        PantrixTestTheme(window = PantrixWindow(DpSize(1280.dp, 800.dp))) { InboxScreen() }
    }
    onPantrixNode("ListItem", "order_2048").assertIsDisplayed()
    onPantrixNode("Button", "reply").assertIsDisplayed().assertTouchTargetOf()
}
```

`assertTouchTargetOf()` Android'in 48dp'sini hem düzende hem parmak için denetler.

## Bir cihazda {#device}

Etiketler cihazın erişilebilirlik ağacına `resource-id` olarak ulaşır. Uygulamanın kendi `Popup`'ı ya da `Dialog`'u kökünde `Modifier.pantrixAutomationRoot()` taşır.

```yaml checkout.yaml
appId: ${APP_ID}
---
- launchApp
- tapOn:
    id: "Button_browse"
- tapOn:
    id: "TextField_search"
- inputText: "invoice"
```

## Sırada ne var {#next}

:::cards
- [Bir ekranı test etmek](/docs/guides/testing): Her yardımcı ve bir testin neden makineden makineye değiştiği.
- [Bir ekranın hâllerini önizlemek](/docs/guides/previews): Aynı hâller Android Studio'da ve bir ekran görüntüsü testinde.
- [Çalışma anı tanılaması](/docs/guides/diagnostics): Yalnızca çalışan bir ekranda görülen kusurlar.
- [Uygulamanızda detekt kuralları](/docs/guides/detekt): Bir makinenin tutabileceği kurallar.
:::
