---
title: Uygulamanın kendi sözleri
description: Okurunun dilini uygulamanın içinde seçtiği bir Android uygulamasında bileşenler seçilen dile geçerken uygulamanın kendi sözlerinin neden cihazın dilinde kaldığı ve onları da geçirmenin iki yolu. Sorun Pantrix'e özgü değildir: sözleri Android'in metin kaynaklarındayken temasına kendi bir dil veren her Jetpack Compose uygulamasında aynı biçimde görülür.
---

Android'in kaynakları ve uygulamaya özel dili hakkında söylenenler Android'in belgelediğidir; neyin nerede görüldüğü 6. bölümde yazılıdır.

## 1. Sorun {#problem}

:::aside language
### Belirti

*   Okur uygulamanın ayarlarında Türkçeyi seçer. Bileşenler hemen "Kapat" ve "Yükleniyor" der; uygulamanın kendi düğmeleri ve başlıkları cihazın dili olan İngilizcede kalır.
*   Uygulamanın bileşimin dışında okuduğu bir metin, bir view model'den ya da bir bildirimden, de İngilizce kalır.
*   Bir test ekranı Türkçe çizer (`PantrixTestTheme(locale = PantrixLocale.Turkish)`), içindeki uygulama sözleri yine İngilizcedir.
:::

### Neden

*   **Temanın dili bileşenlerindir.** `PantrixTheme(locale = …)` dili Pantrix'in kendisinin söylediklerine (`PantrixStrings`) ve yazının yönüne verir. Uygulamanın başka bir yerden okuduğuna ulaşmaz.
*   **Android'in kaynakları yapılandırmanın dilini okur.** `stringResource` ve `Context.getString` dili kaynakların yapılandırmasından alır: cihazın dilleri, ya da Android'in uygulamaya özel dili ona bir dil verdiyse uygulamanınki. `PantrixTheme.locale`'i görmezler.
*   **Dil verilmeyen tema aynı yapılandırmayı okur.** `systemPantrixLocale()` yapılandırmanın ilk dilidir: hiçbir şey verilmeyen tema ile metin kaynakları hep anlaşır; kendi dili verilen bir tema anlaşmayabilir.

## 2. Çözüm {#fix}

:::table
| # | Yol | Ne verir | Neye mal olur |
| :--- | :--- | :--- | :--- |
| A | **Uygulamanın sözleri Kotlin'de, temanın diliyle seçilir.** Her dil için bir söz nesnesi, `PantrixStrings` gibi | Dil hemen, etkinlik yeniden kurulmadan değişir; bir test onu temayla seçer; sistemin hiçbir şeyi değiştirilmez | Sözler Android'in metin kaynaklarından çıkar |
| B | **Android'in uygulamaya özel dili.** Uygulama kendi dilini sistemin API'siyle ayarlar, temaya dil verilmez | Sözler metin kaynaklarında kalır, sistemin ayarları uygulamanın dilini gösterir | Etkinlik yeniden kurulur; Android 13'ten önce AppCompat gerekir |
:::

## 3. Pantrix ile: sözler Kotlin'de {#with-pantrix-the-words-in-kotlin}

### 3.1. Sözler

Bir arayüz uygulamanın söylediklerini tutar; her dil için bir nesne onları söyler. Temanın dili nesneyi seçer:

```kotlin
interface AppWords {
    val save: String
    val ordersTitle: String
    fun ordersCount(count: Int): String
}

object EnglishWords : AppWords {
    override val save = "Save"
    override val ordersTitle = "Orders"
    override fun ordersCount(count: Int) = if (count == 1) "1 order" else "$count orders"
}

object TurkishWords : AppWords {
    override val save = "Kaydet"
    override val ordersTitle = "Siparişler"
    override fun ordersCount(count: Int) = "$count sipariş"
}

/** The words of the nearest theme's language. */
val appWords: AppWords
    @Composable @ReadOnlyComposable
    get() = if (PantrixTheme.locale.language == "tr") TurkishWords else EnglishWords
```

*   **Bir ekran `appWords`'ü okur**, bir bileşenin `PantrixTheme.strings`'i okuduğu gibi: `PantrixButton(text = appWords.save, onClick = onSave, tagKey = "save")`.
*   **Otomasyon etiketi hiçbir zaman söz değildir.** Bir kontrolün `tagKey`'i her dilde aynı kalır: bir test ve bir Maestro akışı onu dil ne olursa olsun bulur.

### 3.2. Seçilen dil

Okurun seçimini uygulama tutar ve en dıştaki temaya verir:

```kotlin
@Composable
fun App(settings: Settings) {
    val chosen by settings.language.collectAsState() // null: cihazınki
    PantrixTheme(locale = chosen ?: systemPantrixLocale()) { Home() }
}
```

Pantrix'in bileşenleri ve uygulamanın sözleri böylece aynı dili konuşur, yazının yönü de onu izler.

### 3.3. Test

`PantrixTestTheme(locale = PantrixLocale.Turkish)` uygulamanın sözlerini de Türkçe çizer, çünkü onlar temanın diliyle seçilir. Bir sözün testi onu bir dilde arar, kontrolü herhangi bir dilde etiketiyle bulur.

## 4. Pantrix'in sözleri olmadan: uygulamaya özel dil {#without}

Android'in metin kaynakları yapılandırmayı izler; bu yüzden uygulama okurun seçimini yapılandırmaya verir ve temanın dilini ona bırakır:

:::table
| Android | Dilin ayarlandığı yer |
| :--- | :--- |
| 13 ve sonrası | `context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags("tr")`; manifest dillerini adlandırınca (`android:localeConfig`) sistemin ayarları uygulamanın dilini listeler |
| 7.0'dan 12'ye | AppCompat'in `AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("tr"))`'i, bir `AppCompatActivity`'de, seçimi tutan `AppLocalesMetadataHolderService` ile |
:::

Etkinlik o dilde yeniden kurulur ve `locale` verilmeyen `PantrixTheme` onu yapılandırmadan okur: bileşenler ile uygulamanın sözleri anlaşır. Ayrıca kendi dili verilen bir temaya aynısı verilir.

## 5. Tuzaklar {#pitfalls}

*   **İki kez verilen dil.** Uygulamanın sözleri metin kaynaklarından gelirken `locale = …` verilen bir tema bir dil, ekran başka bir dil konuşur (1. bölüm): B yolunda temaya bir şey verilmez.
*   **Yeniden kurulan etkinlik.** B yolu etkinliği yeniden kurar: bir ekranın onun boyunca tuttuğu `rememberSaveable` ya da bir view model ile tutulur.
*   **Sayıdan yapılan söz.** "1 order", "2 orders": her dil kendi biçiminde sayar; bunu söz nesnesindeki bir fonksiyon, ya da `pluralStringResource` ile bir `plurals` kaynağı söyler, ekranın doldurduğu bir kalıp değil.

## 6. Doğrulama {#verification}

### Elle bakılan

*   **Bu depoda A yolu:** Pantrix'in demo'su metinlerini Kotlin'de, Türkçe ve İngilizce tutar (`Bilingual`, `LocalDemoLanguage` ile seçilir; onun `locale`'ini temasına verir). Ayarları dili hemen değiştirir: kabuğun metinleri, sayfalar, örnekler ve bileşenler birlikte. `DemoPagesTest` her sayfayı Robolectric'te iki dilde çizer, kabuğun `settings.yaml` Maestro akışı dili Android emülatöründe değiştirdi (2026-11-27).

### Doğrulanmayan

*   B yolu: tablosu Android'in belgelediğini aktarır; bu depodaki hiçbir uygulama kendi dilini ayarlamaz.

## 7. Bu depoda nerede {#repository toc="7. Depoda"}

*   Pantrix'in sözleri: `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/l10n/` (`PantrixStrings`, `PantrixLocale`).
*   Demo'nun A yolu: `app/src/main/kotlin/com/pantrixui/android/demo/catalog/DemoLanguage.kt`; demo'nun "Dil ve sözcükler" sayfası, `app/src/main/kotlin/com/pantrixui/android/demo/samples/`.
