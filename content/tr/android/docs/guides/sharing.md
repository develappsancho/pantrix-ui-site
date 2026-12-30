---
title: Bir metni ya da dosyayı başka bir uygulamaya göndermek
description: Jetpack Compose'la yazılmış bir Android uygulamasında bir metni, bir bağlantıyı, bir resmi ya da bir dosyayı başka bir uygulamaya, bir mesaja, bir e-postaya, bir nota göndermenin neden bileşimden çıkıp sistemin seçicisine geçmek olduğu, bunun için kütüphanenin ne verdiği ve nasıl sınandığı. Sorun Pantrix'e özgü değildir: "Başka bir uygulamayla gönder" diyen her Jetpack Compose uygulamasında aynı biçimde görülür.
---

Android hakkında söylenenler `Intent.createChooser`'ın ve `Intent.ACTION_SEND`'in belgelerine dayanır ya da bu depoda koşan bir testte görüldü; neyin nerede görüldüğü 6. bölümde yazılıdır.

## 1. Sorun {#problem}

:::aside sharing
### Belirti

*   Bir "Gönder" düğmesinin seçiciyi başlatacağı bir `Context`'e ihtiyacı vardır, bir composable ona ancak `LocalContext` ile ulaşır.
*   Seçici okurun neyi seçtiğini uygulamaya söylemez: "Gönderildi" diyen bir ekran bilmediğini söyler.
*   Bir etkinliğin olmayan bir bağlamdan başlatılan seçici `FLAG_ACTIVITY_NEW_TASK` ister, yoksa Android onu reddeder.
*   Bir dosya bir `content://` adresiyle verilir: uygulama manifestinde bir `FileProvider` ve bir yol dosyası tanımlamadan onu kimseye okutamaz.
*   Bir test düğmeye bastığında ya sistemin seçicisi açılır ya da hiçbir şey sınanamaz.
:::

### Neden

*   **Seçici sistemindir.** Compose'un çizdiğinin dışında, bir `Context`'ten başlatılan bir `Intent`'tir: bir composable onu çizemez, bileşimin testi onu görmez.
*   **Döndürdüğü azdır.** `startActivity` hemen döner; uygulama seçicinin başladığını ya da başlayamadığını bilir, neyin seçildiğini bilmez.

## 2. Çözüm {#fix}

:::table
| # | Parça | Ne verir |
| :--- | :--- | :--- |
| 1 | **Tek bir arayüz, ekranın sayfası, ve arkasında Android'in seçicisi** | Düğme bir kez yazılır, sayfasını bileşimden okur |
| 2 | **Bir testin ya da önizlemenin vermediği yerde hiç** | Ekran gönderme yerine kopyalamayı önerir |
| 3 | **Tek bir sonuç türü** | Gösterildi, kapatıldı, gönderildi ya da gösterilemedi: ekran bilinebileni okur |
| 4 | **Testin kendi sayfası** | Sistemin seçicisi açılmaz, gönderilen okunur |
| 5 | **Kütüphanenin kendi sağlayıcısı** | Bir dosya, uygulama manifestine hiçbir şey yazmadan ödünç verilir |
:::

## 3. Pantrix ile {#with}

### 3.1. Sayfa

`rememberShareSheet()`, `com.pantrixui.android:foundation`'dadır (`com.pantrixui.android.foundation.platform`). Bir `ShareSheet` verir, bir test ya da önizleme hiç vermediyse `null`:

```kotlin
val sheet = rememberShareSheet()
val clipboard = rememberPantrixClipboard()
val scope = rememberCoroutineScope()
if (sheet != null) {
    PantrixButton(
        text = appWords.sendWithAnotherApp,
        onClick = { sheet.share(link, title = documentName) { result -> onShared(result) } },
        tagKey = "send"
    )
} else {
    // Sayfa verilmeyen yerde: bağlantıyı kopyalamak.
    PantrixButton(text = appWords.copyLink, onClick = { scope.launch { clipboard.copyText(link) } }, tagKey = "copy")
}
```

:::table
| Ne | Android nasıl yapar |
| :--- | :--- |
| Sayfa | Sistemin seçicisi, `text/plain` ile `Intent.ACTION_SEND`, bileşimin bağlamından başlatılır |
| Başlık | Bir e-postanın aldığı konu (`EXTRA_SUBJECT`) ve seçicinin başlığı |
| `ShareResult` | `Started`: seçici okurun neyi seçtiğini söylemez; hiçbir uygulama metin almıyorsa ya da sistem reddettiyse `Failed` |
:::

*   **Bağlantı metni olarak gönderilir.** Seçicinin listelediği her uygulama onu böyle alır.
*   **Sonuç `Started`'dır.** "Gönderildi" denmez: okur seçiciyi kapatmış olabilir. `Shared` ve `Cancelled`, uygulamanın kendi sayfasının diyebileceğidir.

### 3.2. Bir resim ya da dosya

`share`'in dosya alan biçimi `PantrixFile`'lar alır, yanlarında bir metin ve bir başlıkla: uygulamanın bellekte yaptığı bir resim, bir grafiğin dışa aktardığı dosya, kullanıcının seçtiği bir dosya.

```kotlin
val sheet = rememberShareSheet()
val saver = rememberFileSaver()
val card = PantrixFile(name = "result.png", bytes = png)
if (sheet != null && sheet.takesFiles) {
    PantrixButton(
        text = appWords.share,
        onClick = { sheet.share(files = listOf(card), text = "$words $link") { result -> onShared(result) } },
        tagKey = "share"
    )
} else {
    // Dosya almayan bir sayfada: resmi kaydetmek.
    PantrixButton(text = appWords.save, onClick = { saver.save(card) { result -> onSaved(result) } }, tagKey = "save")
}
```

*   **Bildirilecek bir şey yoktur.** `foundation`'ın manifesti uygulamaya bir sağlayıcı ekler: `<uygulamanın kimliği>.com.pantrixui.android.shared`. Dışarıya kapalıdır (`exported="false"`), önbellekte yalnızca kendi klasörünü açar ve bir dosyayı yalnızca okurun seçtiği uygulama, yalnızca ona verilen adresle okur. Sınıfı kütüphanenindir: uygulamanın kendi `FileProvider`'ıyla çakışmaz. Hiç dosya paylaşmayan bir uygulama onu manifestinde çıkarabilir:

    ```xml
    <provider
        android:name="com.pantrixui.android.foundation.platform.SharedFilesProvider"
        android:authorities="${applicationId}.com.pantrixui.android.shared"
        tools:node="remove" />
    ```

*   **Dosyalar kopyalanır.** Her biri önbelleğe, kendi adıyla ve kendi klasörüne kopyalanır; kullanıcının seçtiği bir dosya da, belleğe bütün alınmadan. Bir dosya `ACTION_SEND` ile, birkaçı `ACTION_SEND_MULTIPLE` ile gider.
*   **Kopyalar bir gün kalır.** Dosyayı alan uygulama onu seçici kapandıktan çok sonra okuyabilir, bir e-posta taslağı gibi. Her paylaşım bir günden eski kopyaları siler.
*   **Metin ve dosya birlikte bir ricadır.** İkisini birden alan uygulama da vardır, yalnız birini alan da: önemli olan bağlantı resmin üstünde de durabilir.
*   **Okunamayan bir dosya.** Silinmiş ya da izni kalkmış bir dosya seçiciyi açmaz: sonuç `Failed` olur.

### 3.3. Test

`PantrixTestTheme` ekrana kendi `TestShareSheet`'ini verir: sistemin seçicisi açılmaz. Gönderileni okuyan bir test kendisininkini temanın içinde verir, sayfası olmayan bir ekranın testi hiç vermez:

```kotlin
val sheet = TestShareSheet()
setContent {
    PantrixTestTheme { CompositionLocalProvider(LocalShareSheet provides sheet) { ShareScreen(link) } }
}
onPantrixNode("Button", "send").performClick()
assertEquals(listOf(SharedText(link, title = "Orders")), sheet.shared)

// Sayfası olmayan, bağlantıyı kopyalayan ekran:
setContent { PantrixTestTheme { CompositionLocalProvider(LocalShareSheet provides null) { ShareScreen(link) } } }
onPantrixNode("Button", "copy").assertExists()
```

`TestShareSheet(result = ShareResult.Cancelled)` sayfayı kapatan bir okur gibi yanıtlar. Gönderilen dosyalar `sheet.sharedFiles`'tadır, her paylaşımın dosyaları metni ve başlığıyla birlikte; `TestShareSheet(takesFiles = false)` dosya almayan bir sayfadır.

## 4. Pantrix'siz {#without}

Kütüphanesiz bir projede seçiciyi ekran kendisi başlatır:

:::table
| Adım | Çağrı | Dikkat |
| :--- | :--- | :--- |
| Niyet | `Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, text)` | Bir e-postanın konusu için `putExtra(Intent.EXTRA_SUBJECT, title)` |
| Seçici | `context.startActivity(Intent.createChooser(intent, title))` | Bir etkinliğin dışında `FLAG_ACTIVITY_NEW_TASK` ister |
| Başarısızlık | `ActivityNotFoundException` | Cihazdaki hiçbir uygulama metni almaz |
:::

Bir dosya için sağlayıcıyı uygulama kendisi bildirir; parçaları [grafik dışa aktarma rehberinin](/docs/guides/chart-export) 3. bölümündedir.

## 5. Tuzaklar {#pitfalls}

*   **"Gönderildi" denmez.** Seçici okurun seçimini söylemez; bir ekran `Started`'ı başarı diye göstermez.
*   **Etkinliğin olmayan bir bağlam.** Uygulamanın bağlamından başlatılan seçici `FLAG_ACTIVITY_NEW_TASK` ister; Pantrix onu bileşimin kendi bağlamından, etkinlikten başlatır.
*   **Bir fonksiyondan yapılan sayfa dosya almaz.** `ShareSheet { text, title, onResult -> … }` yalnızca metin gönderir: `takesFiles`'ı `false`'tur ve ona verilen bir dosya `Failed` yanıtını alır. Dosya da alacak bir sayfa arayüzü bir sınıfta uygular.

## 6. Doğrulama {#verification}

### Testler

:::table
| Ne | Nerede |
| :--- | :--- |
| Verilen sayfanın ekranınki olması, verilmeyen yerde hiç; seçicinin `ACTION_SEND` niyeti, `text/plain`, metin, konu ve seçicinin başlığı; başlıksız bir metinde konunun olmaması; `Started` | `ui/foundation/src/test/.../platform/ShareSheetTest.kt` (Robolectric) |
| Ödünç verilen dosyanın adresi, adı, boyu, baytları ve yalnızca okuma izni; aynı adlı iki dosya; adında klasör yazan bir dosya; seçilen bir dosyanın kopyası; okunamayan bir dosya; türlerin ortağı; bir günlük kopyaların silinmesi | Aynı dosya |
| `TestShareSheet` ve test temasının kendi sayfası | `ui/testing/src/test/.../TestDoublesTest.kt`, `PantrixTestThemeTest.kt` |
:::

### Elle bakılanlar

*   **Android emülatöründe (API 34, 2026-11-27):** demo'nun Pano sayfasının Maestro akışı "Başka bir uygulamaya göndermek"ten geçti: kartı ve kodu. Akış sistemin seçicisini açmaz.

### Doğrulanmayanlar

*   Demo'dan elle açılan seçici, metinle de dosyayla da, ve başlığı Android 14 ve sonrasında.
*   Dosyayı alan uygulamanın onu açması: baytların, adın ve boyun okunması testte sınandı.

## 7. Bu depoda nerede {#repository toc="7. Depoda"}

*   `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/ShareSheet.kt`.
*   Sağlayıcı: `ui/foundation/src/main/AndroidManifest.xml`, `SharedFiles.kt`, `res/xml/pantrix_shared_files.xml`.
*   `ui/testing/src/main/kotlin/com/pantrixui/android/testing/TestShareSheet.kt`.
*   Demo: `app/src/main/kotlin/com/pantrixui/android/demo/samples/ClipboardSamples.kt` ("Başka bir uygulamaya göndermek", "Bir dosya göndermek").
