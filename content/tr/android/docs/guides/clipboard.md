---
title: Panoya metin kopyalama
description: Jetpack Compose'da bir metni panoya kopyalamanın neden artık tek bir çağrı olmadığı, kütüphanenin bunun için ne verdiği, bir kopyalama düğmesinin neyi ne zaman söylemesi gerektiği, panodaki metnin nasıl okunduğu, bir yapıştırmanın nasıl duyulduğu ve bunların nasıl test edildiği. Sorun Pantrix'e özgü değildir: "kopyala" düğmesi olan her Jetpack Compose uygulamasında aynı biçimde görünür.
---

Burada Compose hakkında söylenenler Compose UI 1.13.0'ın kaynaklarında okundu: `ClipboardManager.kt`, `Clipboard.kt`, `CompositionLocals.kt`, `AndroidClipboard.android.kt` ve `AndroidClipboardManager.android.kt`. Neyin bir testte ya da emülatörde görüldüğü ve neyin doğrulanamadığı 8. bölümde ayrıca yazılıdır.

## 1. Sorun {#problem}

:::aside clipboard
### Belirti

*   Eskiden tek satırdı: `LocalClipboardManager.current.setText(AnnotatedString(text))`. Bu arayüz kullanımdan kaldırıldı; derleyici "Use LocalClipboard instead which supports suspend functions" der.
*   Yerine gelen `LocalClipboard`'un "bu metni kopyala" diye bir çağrısı yoktur. Tek yazma çağrısı `setClipEntry(clipEntry: ClipEntry?)`'dir; bir `ClipEntry` Android'in `ClipData`'sını sarar, o da kullanıcının görebileceği bir etiket ister.
*   Çağrı askıya alınır (`suspend`): bir düğmenin `onClick`'inden doğrudan çağrılamaz, bir coroutine ister.
*   Android 13'ten başlayarak sistem kopyalananı ekranın altında kendi önizlemesiyle gösterir. Orada "kopyalandı" diyen bir düğme bunu ikinci kez söyler; her yerde susan bir düğme de Android 12'nin okurunu kuşkuda bırakır.
:::

### Neden

Compose'un Android'de pano için verdikleri:

:::table
| Parça | Compose 1.13'te | Uygulamadan istediği |
| :--- | :--- | :--- |
| `LocalClipboard` | `suspend fun setClipEntry(clipEntry: ClipEntry?)` ve `suspend fun getClipEntry(): ClipEntry?` olan bir `Clipboard` | Bir coroutine |
| `ClipEntry` | `ClipEntry(val clipData: ClipData)` ya da `clipData.toClipEntry()` | Android'in `ClipData`'sı: `ClipData.newPlainText(label, text)` |
| Yazma | `ClipboardManager.setPrimaryClip(clipData)`; `null` için API 28'den başlayarak `clearPrimaryClip()` | Sistem servisinin fırlattığına hazır olmak |
| Okuma | `ClipboardManager.primaryClip`, bir `ClipEntry` olarak | Metni klibin ilk öğesinden çıkarmak |
:::

İşi büyüten üç ayrıntı vardır:

1.  **Yazma bir sistem servisine çağrıdır.** `setPrimaryClip` sistemin pano servisine gider; oradaki hata çağrıdan bir `RuntimeException` olarak fırlatılır (`rethrowFromSystemServer`, Android SDK'nın kaynağı), servise taşınamayacak kadar büyük bir metinde olduğu gibi. Onu yakalamayan bir düğme coroutine'inden fırlatır.
2.  **Android 13'ten başlayarak kopyayı sistem kendisi söyler.** Android'in belgeleri uygulamadan orada kendi onayını göstermemesini ister. 13'ten önce sistem bir şey söylemez, söyleyecek olan uygulamadır.
3.  **Okuma izlenir.** Android 12'den başlayarak sistem, bir uygulama başka bir uygulamanın kopyaladığını okuyunca bir ileti gösterir; Android 10'dan başlayarak bir uygulama panoyu yalnızca pencerelerinden biri odaktayken okur (Android'in belgeleri).

## 2. Çözüm: üç parça {#fix}

:::table
| # | Parça | Ne kazandırır |
| :--- | :--- | :--- |
| 1 | **Klibi tek yerde kurmak.** Bir fonksiyon, düz bir metnin `ClipData`'sını çağıranın verdiği etiketle kurar | Çağıran "bu metin, adı bu" der; Android'in türünü kurmaz |
| 2 | **Sonucu bir cevap yapmak.** Yazmayı saran, askıya alınan bir fonksiyon: kopyalandı mı | Düğme basıldığını değil, olanı söyler. Sistemin fırlattığı her şey tek cevaptır: kopyalanamadı. Tek istisna iptaldir, o yeniden fırlatılır |
| 3 | **Panonun huylarını önceden bilmek.** Sistem kopyalananı kendisi gösteriyor mu; yazılacak ve okunacak bir pano var mı | Düğme Android 13'te susar, bir test yazılamayan bir panoyu dener |
:::

Üçüncü parça olmadan ilk ikisi bir yerde yanılır: Android 13'te cevap doğrudur, ama uygulama sistemin az önce gösterdiğini bir kez daha söyler.

## 3. Pantrix ile {#with}

Kütüphane üç parçayı da verir (`com.pantrixui.android.foundation.platform`):

:::table
| API | Ne yapar |
| :--- | :--- |
| `rememberPantrixClipboard()` | Düz metin için bir pano: `LocalClipboard`'un verdiği panonun üstünde, `LocalClipboardTraits`'in huylarıyla. Yeniden çizimlerde aynı nesnedir; pano ya da huylar değişince yenisi verilir |
| `PantrixClipboard.copyText(text, label)` | Metni panoya koyar ve konup konmadığını söyler (`suspend`, `Boolean`). Yazılacak bir pano yoksa panoya hiç gitmez ve `false` der |
| `PantrixClipboard.readText()` | Panodaki düz metni, klibin ilk öğesinin metnini okur (`suspend`, `String?`). Panoda metin yoksa, okunacak bir pano yoksa ya da sistem okumayı reddettiyse `null` der; okunacak bir pano yokken panoya hiç gitmez |
| `PantrixClipboard.traits` | Bu panonun huyları |
| `ClipboardTraits(writable, announcedBySystem, readable)` | Üç huy: yazılacak bir pano var mı; sistem kopyalananı kendisi gösteriyor mu; okunacak bir pano var mı |
| `currentClipboardTraits()` | Cihazın huyları: API 33'ten başlayarak `announcedBySystem`; bir cihazda yazılacak ve okunacak bir pano hep vardır |
| `LocalClipboardTraits` | `rememberPantrixClipboard()`'un baktığı huylar. Verilmezse cihazınkiler; bir test başkalarını buradan verir |
| `Modifier.onPaste(enabled, onPaste)` | Okurun yapıştırmasını, klavyede Ctrl+V'yi, odak düğümün üstünde ya da içindeyken duyar ve `onPaste`'i metniyle çağırır; içerideki bir metin alanı yapıştırmayı kendisi almadıkça |
:::

### 3.1. Kopyalama düğmesi

```kotlin
@Composable
fun CopyLinkButton(link: String) {
    val clipboard = rememberPantrixClipboard()
    val snackbars = LocalPantrixSnackbars.current
    val scope = rememberCoroutineScope()
    val label = stringResource(R.string.link)
    val done = stringResource(R.string.link_copied)
    val failed = stringResource(R.string.link_not_copied)
    PantrixButton(
        text = stringResource(R.string.copy_link),
        onClick = {
            scope.launch {
                // Cevap basıldığını değil, olanı söyler.
                val copied = clipboard.copyText(link, label = label)
                val message = when {
                    !copied -> failed
                    // Android 13 ve sonrası: sistem kopyalananı kendisi gösterir.
                    clipboard.traits.announcedBySystem -> null
                    else -> done
                }
                message?.let { snackbars?.show(message = it) }
            }
        }
    )
}
```

Metinler `stringResource`'un çağrılabildiği composition'da okunur; coroutine yalnızca aralarından seçer. `rememberCoroutineScope()` düğmenin kendi kapsamıdır: ekrandan çıkılırsa yarıda kalan kopyalama da iptal olur, cevap gelmez.

### 3.2. Düğme ne söyler, ne zaman susar

:::table
| Durum | `copyText` | Huy | Düğme |
| :--- | :--- | :--- | :--- |
| Kopyalandı; sistem bir şey göstermez (Android 12L ve öncesi) | `true` | `announcedBySystem = false` | "Kopyalandı" der |
| Kopyalandı; sistem kendisi gösterir (Android 13 ve sonrası) | `true` | `announcedBySystem = true` | **Susar** |
| Sistem reddetti (servisi fırlattı) | `false` | — | "Kopyalanamadı" der |
| Yazılacak bir pano yok (bir testin `ClipboardTraits(writable = false)`'ı) | `false`; panoya gidilmez | `writable = false` | "Kopyalanamadı" der |
:::

*   **Başarısız bir kopyalama her zaman söylenir.** Sistem onu göstermez; Android 13'te de uygulama söyler.
*   **`writable` basılmadan önce bilinir.** Düğmeyi devre dışı çizmek ya da hiç çizmemek de bir seçimdir: `enabled = clipboard.traits.writable`.
*   **Kural uygulamanındır.** Kütüphane olanı söyler; ne söyleneceğine uygulama karar verir. Demo'da bu karar tek bir fonksiyondur ve ayrıca test edilir (`copyMessage`, `CopyMessageTest`).

### 3.3. Etiket

`label` panoya neyin konduğunu söyler: "Bağlantı", "Kod". `ClipData.newPlainText`'in belgeleri ona "User-visible label for the clip data" der; bu yüzden uygulamanın dilinde verilir. Verilmezse boştur.

### 3.4. Panoyu okumak ve bir yapıştırmayı duymak

Bir ekran panodakini iki yoldan alır: bir düğmeyle (`readText()`) ya da okurun kendi yapıştırmasıyla, klavyede Ctrl+V (`Modifier.onPaste`).

```kotlin
@Composable
fun StartScreen(open: (String) -> Unit) {
    val clipboard = rememberPantrixClipboard()
    val scope = rememberCoroutineScope()
    // Pencerenin her yerinde: kök, başka hiçbir şey tutmazken odağı tutar.
    Column(Modifier.shortcutRoot().onPaste { text -> open(text) }) {
        PantrixButton(
            text = stringResource(R.string.paste),
            onClick = { scope.launch { clipboard.readText()?.let(open) } },
            enabled = clipboard.traits.readable,
            tagKey = "paste"
        )
    }
}
```

*   **Metin alanı kendine yapıştırır.** Odak içerideki bir metin alanındaysa yapıştırma alanındır; `onPaste` bir şey duymaz.
*   **İçteki alır.** Odağın çevresindeki iki `onPaste`'ten yapıştırmayı içteki alır; `enabled = false` olan onu çevresindekine bırakır.
*   **Önce odak.** Tuş yalnızca odağın çevresindeki düğümlere gelir. Dokunmatik ekranda bir düğmeye ya da karta basmak ona odak vermez (7. bölüm); `shortcutRoot`, başka hiçbir şey tutmazken odağı tutar.
*   **Boş pano.** Panoda metin yoksa `readText()` `null` döner, `onPaste` çağrılmaz.

## 4. Pantrix olmadan {#without}

Aynı çözüm, yalnızca Compose'un kendi API'siyle. Aşağıdaki kod her projeye kopyalanabilir; kütüphanedekinin sadeleştirilmiş hâlidir.

### 4.1. Yardımcı

```kotlin
package com.example.clipboard

import android.content.ClipData
import android.os.Build
import androidx.compose.ui.platform.Clipboard
import androidx.compose.ui.platform.toClipEntry
import kotlin.coroutines.cancellation.CancellationException

/** Sistemin bir kopyayı kendisi gösterip göstermediği: Android 13 ve sonrası. */
val systemShowsACopy: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU

/** [text]'i [label] altında düz metin olarak panoya koyar ve oraya varıp varmadığını söyler. */
suspend fun Clipboard.copyText(text: String, label: String = ""): Boolean =
    try {
        setClipEntry(ClipData.newPlainText(label, text).toClipEntry())
        true
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Throwable) {
        false
    }

/** Klibin ilk öğesinin metni; yoksa ya da okuma reddedildiyse null. */
suspend fun Clipboard.readText(): String? =
    try {
        getClipEntry()?.clipData?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
    } catch (cancelled: CancellationException) {
        throw cancelled
    } catch (_: Throwable) {
        null
    }
```

### 4.2. Kullanım

```kotlin
@Composable
fun CopyLinkButton(link: String, snackbars: SnackbarHostState) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val label = stringResource(R.string.link)
    val done = stringResource(R.string.link_copied)
    val failed = stringResource(R.string.link_not_copied)
    Button(
        onClick = {
            scope.launch {
                val copied = clipboard.copyText(link, label = label)
                val message = when {
                    !copied -> failed
                    // Android 13 ve sonrası: sistem kopyalananı kendisi gösterir.
                    systemShowsACopy -> null
                    else -> done
                }
                message?.let { snackbars.showSnackbar(it) }
            }
        }
    ) {
        Text(stringResource(R.string.copy_link))
    }
}
```

## 5. Yardımcının yapmadıkları {#limits toc="5. Yapmadıkları"}

Yardımcı panoya düz bir metin koyar ve konup konmadığını söyler, panodaki düz metni okur ve okurun yapıştırmasını duyar. Şunları yapmaz:

*   **Yapıştırma menüsü çizmez.** Bir metin alanının menüsündeki "Yapıştır" alanındır; `onPaste` yalnızca tuşu duyar.
*   **Düz metinden başka bir şey koymaz.** Biçimli metin, HTML, adres (URI) ya da intent taşımaz.
*   **Panoyu boşaltmaz.** Compose'da bu `setClipEntry(null)`'dır.
*   **İçeriği hassas olarak işaretlemez.** Sistemden parola gibi bir içeriği önizlemesinde gizlemesini isteyen işaret `ClipDescription.EXTRA_IS_SENSITIVE`'dir (API 33; ondan önce anahtarı `"android.content.extra.IS_SENSITIVE"`); `ClipData.newPlainText` onu koymaz.
*   **Duyurmaz.** Snackbar'ı uygulama gösterir; yardımcı yalnızca olanı söyler.

Gerisi için Compose'un kaynaklarının verdikleri:

:::table
| Ne için | Compose 1.13'te |
| :--- | :--- |
| Herhangi bir `ClipData`: HTML, bir adres, bir intent | `ClipData.newHtmlText`, `newUri`, `newIntent` ile `ClipEntry(clipData)` ya da `clipData.toClipEntry()` |
| Kopyalanandaki ilk adres | `clipEntry.firstUriOrNull()`, `@ExperimentalComposeUiApi` |
| Panoda ne olduğunu okumadan sormak | `LocalClipboard.current.nativeClipboardManager.primaryClipDescription`: türü; metin okunmaz, sistem ileti göstermez |
| Hassas bir metin | `ClipData.newPlainText(label, text).apply { description.extras = PersistableBundle().apply { putBoolean(ClipDescription.EXTRA_IS_SENSITIVE, true) } }` |
:::

## 6. Test {#testing}

### 6.1. Sahte pano

Robolectric altında Compose'un kendi panosu Robolectric'inkidir, testin belleğinde tutulur; bir cihazda, bir enstrümantasyon testininki cihazınkidir. Kopyalananı inceleyen bir test kendi panosunu `LocalClipboard` ile ya da `com.pantrixui.android:testing`'in `PantrixTestTheme(clipboard = …)`'ıyla verir:

```kotlin
val clipboard = TestClipboard()
setContent { PantrixTestTheme(clipboard = clipboard) { InviteScreen() } }
onPantrixNode("Button", "copy_link").performClick()
waitForIdle()
assertEquals("https://example.com/invite/42", clipboard.text())
```

`TestClipboard` kendisine konanı sırayla tutar (`entries`, `texts()`), Android'in yapıştırdığı gibi okur ve cihazın kopyaladığı hiçbir şeye dokunmaz.

### 6.2. Başka bir Android sürümünün huyları

Android 13'ün davranışı her çalışma ortamında test edilir: huylar `LocalClipboardTraits` ile ya da `TestClipboard(traits = …)` ile verilir.

```kotlin
@Test
fun a_copy_the_system_shows_itself_is_not_told_twice() = runComposeUiTest {
    val clipboard = TestClipboard(traits = ClipboardTraits(announcedBySystem = true))
    val snackbars = PantrixSnackbarState()
    setContent {
        PantrixTestTheme(clipboard = clipboard) {
            CompositionLocalProvider(LocalPantrixSnackbars provides snackbars) {
                CopyLinkButton(link = "https://example.com")
            }
        }
    }
    onPantrixNode("Button", "copy_link").performClick()
    waitForIdle()
    assertEquals("https://example.com", clipboard.text())
    assertEquals(null, snackbars.current)
}
```

`ClipboardTraits(writable = false)` ile aynı test yazılamayan bir panoyu dener: ona bir şey gelmez, düğme "kopyalanamadı" der. Cihazın kendi huyları o sürümün çalışma ortamında test edilir: `@Config(sdk = [Build.VERSION_CODES.TIRAMISU])` ve `currentClipboardTraits()`.

### 6.3. Gelen metni okumak

`TestClipboard.text()` son klibin ilk öğesinin metnini verir. Compose'un panosunu yerinde bırakan bir testte Robolectric'inki okunur: `LocalClipboard.current.nativeClipboardManager.primaryClip`, ilk öğenin `text`'i ve `description.label`'ı.

### 6.4. Bir yapıştırmayı test etmek

Bir test panoya bir metni başka bir uygulamanın kopyalamış olacağı gibi koyar: `TestClipboard.putText(text)`. Ekranın `readText()`'i onu okur:

```kotlin
val clipboard = TestClipboard()
val opened = mutableListOf<String>()
setContent { PantrixTestTheme(clipboard = clipboard) { StartScreen(open = { opened += it }) } }
clipboard.putText("{\"a\": 1}")
onPantrixNode("Button", "paste").performClick()
waitForIdle()
assertEquals(listOf("{\"a\": 1}"), opened)
```

Tuşla bir yapıştırma `performPaste(text, clipboard)` ile denenir: metni panoya koyar ve düğümde Ctrl+V'ye basar.

```kotlin
onPantrixNode("Screen", "start").performPaste("{\"a\": 1}", clipboard)
assertEquals(listOf("{\"a\": 1}"), opened)
```

Bir metin alanına `performTextInput` ile yazılır.

## 7. Tuzaklar {#pitfalls}

:::table
| Tuzak | Ne olur | Ne yapılır | Nerede görüldü |
| :--- | :--- | :--- | :--- |
| **İki kez söylenen kopya** | Android 13 ve sonrasında sistem kopyalananı kendi önizlemesiyle gösterir; uygulama da söylerse aynı şey iki kez söylenir | `announcedBySystem` iken susmak; başarısız bir kopyayı yine söylemek | Emülatörde (8. bölüm) |
| **Odak vermeyen bir basış** | Dokunmatik ekranda Compose'un `clickable`'ı odak almaz (`Focusability.SystemDefined`: yalnızca dokunma kipinin dışında odaklanır). Basılınca odak isteyen bir kart onu alamaz, Ctrl+V onun `onPaste`'ine gelmez | Odağı her zaman alan bir düğüme, `Modifier.focusable()`'a vermek ya da yapıştırmayı `shortcutRoot`'tan sonra pencerenin kökünde duymak | Emülatörde, demo'nun örneğinde, düzeltilmeden önce; kaynak: `Focusability.kt`, `Clickable.kt` |
| **Yutulan iptal** | `catch (e: Throwable)` iptali de yakalar: ekrandan çıkılmış bir coroutine "kopyalanamadı" cevabıyla yoluna devam eder | Önce `CancellationException`'ı yakalayıp yeniden fırlatmak | Test: `a_copy_whose_coroutine_is_cancelled_is_cancelled_and_answers_nothing` |
| **Fırlatan bir sistem servisi** | Servisin hatası `setPrimaryClip`'ten bir `RuntimeException` olarak gelir; onu yakalamayan bir düğme coroutine'inden fırlatır | Fırlatılan her şeyi "kopyalanamadı" saymak | Kaynak: Android SDK'nın `ClipboardManager`'ı; test: `a_clipboard_that_throws_is_answered_false_whatever_it_throws` |
| **Başka bir uygulamanın kopyasını okumak** | Android 12'den başlayarak panonun içeriği okununca sistem bir ileti gösterir | Yalnızca okur isteyince okumak: bir düğme, Ctrl+V. Yalnızca ne olduğunu sormak için `primaryClipDescription` | Android'in belgeleri |
| **Odaksız okumak** | Android 10'dan başlayarak penceresi odakta olmayan bir uygulama bir şey okuyamaz: açılışta, pencere odağı almadan yapılan bir okuma klip vermez | Okumayı bir basışa ya da bir tuşa bağlamak | Android'in belgeleri |
| **Sahte panoda `nativeClipboard`** | Arayüzün `nativeClipboard`'u kullanımdan kalkmıştır; `TestClipboard` onun için `NotImplementedError` fırlatır, cihazın panosu onunla okunmasın diye | Metni `TestClipboard.text()` ile okumak | Kaynak: `TestClipboard.kt` |
| **Dil taşımayan etiket** | Etiket kullanıcının görebileceği bir metindir; koda gömülü bir etiket uygulamanın dili değişince eski dilde kalır | Etiketi çağıranın, uygulamanın dilinde vermesi | Android SDK'nın `ClipData.newPlainText` belgeleri |
:::

## 8. Doğrulama {#verification}

### Testler

:::table
| Test | Modül | Neye bakar |
| :--- | :--- | :--- |
| `PantrixClipboardTest` (16 test) | `ui/foundation` | Bir kopyalama panoya bir kayıt koyar ve `true` der; yazılacak pano yokken `false` der ve panoya hiç dokunmaz; pano ne fırlatırsa fırlatsın cevap `false`'tur; iptal edilen kopyalama iptal olur ve cevap vermez; hatırlanan pano yeniden çizimlerde aynıdır, pano ya da huylar değişince yenisidir; sistemin klibinin ilk öğesi verilen metindir, verilen etiketin altında, verilmeyince boş bir etiketle; satır sonları, ASCII dışı harfler ve emoji bütün gelir; `announcedBySystem` API 33 ve 34'te doğru, 32 ve 24'te yanlıştır |
| `PantrixClipboardReadTest` (6 test) | `ui/foundation` | Kopyalanan metin gittiği gibi geri okunur; son kopya okunur; boş pano metin vermez; okunacak pano yokken panoya hiç sorulmaz; okumayı reddeden pano metin vermez |
| `OnPasteTest` (7 test) | `ui/foundation` | Yapıştırma tuşu panodaki metni odağın çevresindeki düğüme ve zincirinde odaklı düğümden sonraki düğüme verir; odaktan uzaktaki bir düğüm bir şey duymaz; içerideki metin alanı kendine yapıştırır; içteki düğüm alır; `enabled = false` olan onu çevresindekine bırakır; boş pano bir şey yapıştırmaz |
| `TestDoublesTest`, `PantrixTestThemeTest`, `PantrixAssertionsTest` | `ui/testing` | Testin panosu her kopyayı tutar ve Android'in okuduğu gibi okur; yazılamayan bir pano bir şey almaz; ekran `putText` ile konan metni okur; `performPaste`'in metni duyulur, `shortcutRoot`'tan sonra pencerenin kökünde de |
| `CodeBlockTest`, `CopyMessageTest`, `JsonViewSamplesTest` | `app` | Demo'nun kopyalama düğmesi kodu panoya koyar ve söyler; reddeden bir panoda ve yazılamayan bir panoda "kopyalanamadı" der; sistemin gösterdiği bir kopyayı söylemez; ne söyleneceğinin kuralı |
:::

Testler Robolectric altında koşar (`testDebugUnitTest`). 32 için ayrı bir çalışma ortamı indirilmedi: Robolectric sürüm numarasını yazılabilir bir alanda tutar, test 33'ün çalışma ortamında bu alana 32 yazar ve geri koyar.

### Emülatörde görülenler

Android emülatöründe (API 34, 411dp'lik bir telefon, 2026-11-27), demo'nun Pano sayfasında:

*   "Bir metni kopyalamak": sistem IBAN'ın kendi önizlemesini ekranın altına çizdi, örneğin "Son olay" satırı boş kaldı: uygulama sustu.
*   "Panodan yapıştırmak": `readText()` yukarıda kopyalanan IBAN'ı okudu.
*   `adb shell input keycombination` ile gönderilen Ctrl+V, kart odaktayken kartın `onPaste`'ine IBAN'la geldi. Örnek düzeltilmeden önce karta basmak ona odak vermedi ve Ctrl+V hiçbir yere ulaşmadı; odak ancak Tab ile geldi.

### Doğrulanmayanlar

*   **Android 12'nin iletisi**, başka bir uygulamanın kopyası okununca, ve **Android 10'un odak kuralı**: Android'in belgelerinden; emülatörün okuduğu demo'nun kendi kopyasıydı.
*   **Çok büyük bir metin.** Sistemin taşıyamayacağı kadar büyük bir metnin reddedilmesi denenmedi. Kaynakta görülen, servisin hatasının bir `RuntimeException` olarak fırlatıldığıdır.
*   **Bir cihazda sessiz sürümler.** Sistemin Android 12L ve öncesinde bir kopyayı kendisi göstermediği, yalnızca huyun o çalışma ortamlarında ne dediğinde görüldü, bir cihazda değil.
*   **Sistemin önizlemesinde etiket.** Emülatörün önizlemesi metni gösterdi; etiketin gösterilip gösterilmediğine ve nerede gösterildiğine bakılmadı.
*   **Gerçek bir donanım klavyesi.** Ctrl+V `adb` ile gönderildi; bir cihaza takılı bir klavye denenmedi.
*   **TalkBack.** Bir kopyanın sesli nasıl duyurulduğu dinlenmedi.

## 9. Bu depoda nerede {#repository toc="9. Depoda"}

:::table
| Dosya | Ne |
| :--- | :--- |
| `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/PantrixClipboard.kt` | `ClipboardTraits`, `currentClipboardTraits`, `LocalClipboardTraits`, `PantrixClipboard`, `rememberPantrixClipboard` |
| `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/OnPaste.kt` | `Modifier.onPaste` |
| `ui/foundation/src/test/kotlin/com/pantrixui/android/foundation/platform/RecordingClipboard.kt` | Kütüphanenin testlerinin sahte panosu |
| `ui/foundation/src/test/kotlin/com/pantrixui/android/foundation/platform/PantrixClipboard*Test.kt`, `OnPasteTest.kt` | 8. bölümdeki testler |
| `ui/testing/src/main/kotlin/com/pantrixui/android/testing/TestClipboard.kt` | Bir uygulamanın testlerinin panosu |
| `ui/components/src/main/kotlin/com/pantrixui/android/components/data/common/CopyButton.kt` | Kod bloğunun ve JSON görünümünün kopyalama düğmesi |
| `app/src/main/kotlin/com/pantrixui/android/demo/page/CodeBlock.kt` | Demo'nun kopyalama düğmesi ve ne söylediğinin kuralı (`copyMessage`) |
| `app/src/main/kotlin/com/pantrixui/android/demo/samples/ClipboardSamples.kt` | Demo'nun Pano sayfası |
:::

## 10. Açık kalanlar {#open}

*   Yardımcı düz metinden başka bir şey taşımaz, yapıştırma menüsü çizmez ve bir metni hassas olarak işaretlemez (bkz. 5. bölüm).
*   Tek bir emülatörde görüldü: Android 12'nin iletisi, bir donanım klavyesi ve TalkBack denenmedi (bkz. 8. bölüm).
