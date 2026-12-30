---
title: Dosya seçmek, bırakmak ve kaydetmek
description: Jetpack Compose'da kullanıcının uygulamaya bir dosya vermesinin (sistemin seçicisinde seçerek ya da bir alanın üstüne sürükleyip bırakarak) neden tek bir çağrıdan fazlasını istediği, kütüphanenin bunun için ne verdiği, dosyanın nasıl okunduğu ve test edildiği; uygulamanın yaptığı bir dosyanın kullanıcıya nasıl kaydettirildiği. Sorun Pantrix'e özgü değildir: kullanıcısından dosya alan ya da ona dosya veren her Jetpack Compose uygulamasında aynı biçimde görünür.
---

Burada Compose hakkında söylenenler Compose UI 1.13.0'ın kaynaklarında okundu (`DragAndDrop.kt`, `DragAndDrop.android.kt`). Neyin bir testte ya da emülatörde görüldüğü ve neyin doğrulanamadığı 8. bölümde ayrıca yazılıdır.

## 1. Sorun {#problem}

:::aside files
### Belirti

*   Compose'un bir dosya seçicisi yoktur. "Dosya seç" düğmesinin arkasında bir etkinliğin sonucu vardır: belgelerin seçicisi (`ACTION_OPEN_DOCUMENT`) ya da fotoğraf seçici; her biri etkinliğe kaydedilir ve sonradan cevap verir.
*   Seçilen dosya bir içerik `Uri`'sidir. Adı, boyutu ve türü sağlayıcısına sorulur; baytları `ContentResolver` ile okunur.
*   Bırakmak için Compose'da `Modifier.dragAndDropTarget` vardır, ama verdiği `DragAndDropEvent` Android'in `DragEvent`'ini sarar: dosyalar onun `ClipData`'sındaki `Uri`'lerdir, başka bir uygulamanınkiler de bırakma sürerken hak istenmeden okunamaz.
*   Kaydetmek için de bir pencere yoktur: yeni bir belge isteyen bir etkinlik sonucu (`ACTION_CREATE_DOCUMENT`); cevabı baytların yazılacağı bir yerdir.
*   Bir dosyayı sürükleyip getirmek, yanında bölünmüş ekranda ya da kendi penceresinde başka bir uygulama ister: bir telefonda çoğu zaman sürüklenecek bir şey yoktur. Dosyayı yalnızca bırakmayla alan bir alan telefonda da klavyeyle de kullanılamaz.
:::

### Neden

:::table
| İş | Android'in verdiği | Uygulamanın yapması gereken |
| :--- | :--- | :--- |
| Seçmek | `ActivityResultContracts.OpenDocument`, `OpenMultipleDocuments`, `PickVisualMedia`, `PickMultipleVisualMedia` | Etkinliğe bir başlatıcı kaydetmek, onu bir basışın içinde açmak ve cevap gelince almak |
| Okumak | Bir içerik `Uri`'si | Sağlayıcıya adını ve boyutunu (`OpenableColumns`), türünü (`getType`) sormak, baytlarını ana iş parçacığının dışında açmak (`openInputStream`) |
| Bırakmak | `DragAndDropEvent.toAndroidDragEvent()`: bir `DragEvent` | `clipData`'nın öğelerindeki `Uri`'leri okumak; başka bir uygulamanınkiler için bırakma sürerken `Activity.requestDragAndDropPermissions(event)` |
| Kaydetmek | `ActivityResultContracts.CreateDocument(mimeType)` | Onu kaydetmek, bir adla açmak ve baytları gelen `Uri`'ye ana iş parçacığının dışında yazmak |
:::

## 2. Çözüm: beş parça {#fix}

Temelde (`com.pantrixui.android.foundation.files`):

1.  **`PantrixFile`**: adı, boyutu (bilinmediği yerde `null`), MIME türü ve `suspend fun readBytes()`. `readBytes` çağrılana kadar bir şey okunmaz. Android'in kendi adresi de oradadır: `file.uri`. Testler ve uygulamanın kendi yaptığı dosyalar için bellekten bir kurucusu vardır: `PantrixFile(name, bytes, mimeType)`.
2.  **`PantrixFileType`**: bir MIME türü (alt türü `*` olabilir) ve uzantılar. Hazır olanlar: `Any`, `Images`, `Videos`, `Audio`, `Pdf`, `Text`. Bir dosya, MIME türü uyduğunda **ya da** uzantısı listede olduğunda bir türe uyar; sağlayıcısının türünü söylemediği bir dosya adından da tanınır.
3.  **`FilePicker` ve `rememberFilePicker()`**: `pick(FilePickRequest(accept, multiple)) { files -> … }`. Sistemin belgeler seçicisini açar; yalnızca görsel istenen yerde (`FilePickRequest.imagesOnly`) fotoğraf seçiciyi. Hiçbiri izin istemez. `FilePicker` tek yöntemli bir arayüzdür: bir test kendi seçicisini verir. **`LocalFilePicker`** bir seçici verdiği yerde `rememberFilePicker()` sistemin yerine onu döner: bir test ya da bir önizleme bir ekranın bütün alanlarına aynı seçiciyi birden verir.
4.  **`Modifier.fileDropTarget(enabled, onOver) { files -> … }`**: bırakılanı bir `PantrixFile` listesine çevirir ve başka bir uygulamanınkini okumak için etkinlikten hak ister. `onOver`, dosya tutabilecek bir şey üstüne gelince `true`, ayrılınca `false` der.
5.  **`FileSaver` ve `rememberFileSaver()`**: `save(file) { result -> … }`. Sistemin yeni belge penceresini açar, dosyayı kullanıcının seçtiği yere yazar ve ona ne olduğunu söyler (`FileSaveResult`). `LocalFileSaver` bir ekrana kendi kaydedicisini verir.

Bileşenlerde (`com.pantrixui.android.components.elements.filedrop`) bunların üstünde **`PantrixFileDrop`** (basılınca seçiciyi açan, üstüne bırakılanı alan, geleni türüne, boyutuna ve sayısına göre eleyen alan) ve **`PantrixFileItem`** (alınan bir dosyanın satırı) durur.

## 3. Pantrix ile {#with}

### 3.1. Bir formun ekleri

```kotlin
var attachments by remember { mutableStateOf(emptyList<PantrixFile>()) }
var refused by remember { mutableStateOf(emptyList<RejectedFile>()) }

PantrixFileDrop(
    onFiles = { files -> attachments += files },
    accept = listOf(PantrixFileType.Pdf, PantrixFileType.Images),
    multiple = true,
    maxSize = 10_000_000,
    onRejected = { refused = it },
    supportingText = if (refused.isEmpty()) "Bir PDF ya da görsel, en çok 10 MB" else "Alınmadı: ${refused.first().file.name}",
    error = refused.isNotEmpty(),
    tagKey = "attachments"
)
attachments.forEach { file ->
    PantrixFileItem(name = file.name, size = file.size, onRemove = { attachments -= file })
}
```

*   Alan durum tutmaz: alınanı uygulama tutar ve satırlar olarak dizer.
*   Uymayan, nedenleriyle (`FileRejection.Type`, `Size`, `Count`) `onRejected`'a gider; onun için ne söyleneceği uygulamanındır.
*   TalkBack'e kaç dosyanın alındığı ve kaçının alınmadığı kibarca söylenir.

### 3.2. Dosyayı okumak

```kotlin
scope.launch {
    val bytes = file.readBytes() // ana iş parçacığının dışında
    upload(file.name, file.mimeType, bytes)
}
```

Büyük bir dosyayı akış olarak okumak isteyen Android'in kendi adresini kullanır: `context.contentResolver.openInputStream(file.uri!!)`.

### 3.3. Alan olmadan

Kendi tasarımı olan bir uygulama temelin parçalarını tek başına kullanabilir:

```kotlin
val picker = rememberFilePicker()
var over by remember { mutableStateOf(false) }
Box(
    Modifier
        .fileDropTarget(onOver = { over = it }) { files -> attach(files) }
        .clickable { picker.pick(FilePickRequest(listOf(PantrixFileType.Images))) { attach(it) } }
)
```

### 3.4. Bir dosyayı kaydettirmek

Kullanıcıya uygulamanın yaptığı bir dosyayı vermek (bir temanın dosyası, bir rapor, bir grafiğin resmi) seçmenin tersidir: yerini ve adını kullanıcı seçer, uygulama oraya yazar.

```kotlin
val saver = rememberFileSaver()
PantrixButton(
    text = stringResource(R.string.download_theme),
    onClick = {
        saver.save(PantrixFile("Theme.kt", source.encodeToByteArray(), "text/plain")) { result ->
            message = when (result) {
                FileSaveResult.Saved -> saved
                FileSaveResult.Cancelled -> null
                FileSaveResult.Failed -> failed
            }
        }
    },
    tagKey = "download"
)
```

*   Yeni belge penceresi açılır (`ACTION_CREATE_DOCUMENT`): sağlayıcıyı, klasörü ve adı kullanıcı seçer. İzin istenmez.
*   `onResult` bir kez, ana iş parçacığında çağrılır: `Saved`, `Cancelled` ya da `Failed`.
*   `LocalFileSaver` bir kaydedici verdiği yerde `rememberFileSaver()`, `LocalFilePicker`'ın yaptığı gibi onu döner.

## 4. Pantrix olmadan {#without}

Aşağıdakiler kütüphane olmadan bir projeye kopyalanabilecek en kısa biçimlerdir; Pantrix'in kodu (`ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/files/`) aynısını testleri ve uç durumlarıyla yapar.

**Seçici** (`androidx.activity`'nin `activity-compose`'u):

```kotlin
val launcher = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris -> /* … */ }
launcher.launch(arrayOf("application/pdf", "image/*"))
// Yalnızca görseller: ActivityResultContracts.PickVisualMedia(), PickVisualMediaRequest(PickVisualMedia.ImageOnly)
```

**Bırakmak:**

```kotlin
Modifier.dragAndDropTarget(
    shouldStartDragAndDrop = { event -> event.toAndroidDragEvent().clipDescription?.hasMimeType("*/*") == true },
    target = object : DragAndDropTarget {
        override fun onDrop(event: DragAndDropEvent): Boolean {
            val drag = event.toAndroidDragEvent()
            activity.requestDragAndDropPermissions(drag) // bırakma sürerken
            val uris = (0 until drag.clipData.itemCount).mapNotNull { drag.clipData.getItemAt(it).uri }
            return uris.isNotEmpty()
        }
    }
)
```

**Kaydetmek:**

```kotlin
val launcher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
    if (uri != null) scope.launch(Dispatchers.IO) { resolver.openOutputStream(uri)?.use { it.write(bytes) } }
}
launcher.launch("note.txt")
```

## 5. Yardımcının yapmadıkları {#limits toc="5. Yapmadıkları"}

*   **Akış olarak okumak.** `readBytes()` dosyanın tamamını belleğe alır. Akış için Android'in kendi adresi kullanılır (3.2).
*   **Kamera.** Fotoğraf seçici kullanıcının resimlerini gösterir; o anda bir fotoğraf çektirmez.
*   **Paylaşım sayfası.** `FileSaver` dosyayı kullanıcının seçtiği yere yazar; Android'in paylaşım sayfasına (bir iletiye, bir e-postaya eklemek için) vermez. Onu `ShareSheet.share(files = …)` açar ([sharing](/docs/guides/sharing) rehberi, 3.2).
*   **Kalıcı izin.** Seçilen bir dosyanın okuma izni uygulama çalıştıkça sürer; `takePersistableUriPermission` ile kalıcı yapılmaz.
*   **Etkinlik yeniden kurulunca gelen sonuç.** Seçici açıkken Android etkinliği öldürüp yeniden kurarsa sonuç yeni kayda gelir, ama bekleyen bir `onPicked` olmadığından bırakılır.
*   **Sürüklerken türü denetlemek.** Alan uymayanı sürüklenirken ayırt etmez; bırakılınca reddeder.

## 6. Test {#testing}

*   **Seçiciyi değiştirmek.** `PantrixFileDrop(picker = …)` bir testin seçicisini alır: `FilePicker { request, onPicked -> onPicked(listOf(PantrixFile("a.pdf", bytes))) }`. İstenen türler ve sayı `request`'te okunur. Uygulamalar kendi formlarını da böyle test eder.
*   **Bütün ekranın seçicisi.** Alanları bir ekranın derinlerinde duran bir test, seçiciyi tek tek vermek yerine `CompositionLocalProvider(LocalFilePicker provides picker) { Screen() }` yazar: `rememberFilePicker()`'ı çağıran her yer, `PantrixFileDrop`'un varsayılanı da, o seçiciyi alır; sistemin seçicisi açılmaz.
*   **Kaydediciyi değiştirmek.** `CompositionLocalProvider(LocalFileSaver provides saver) { Screen() }`: `rememberFileSaver()`'ı çağıran her yer o kaydediciyi alır, hiçbir pencere açılmaz. Test modülünün `TestFileSaver`'ı kaydedileni tutar; `PantrixTestTheme` ekrana her zaman kendi `TestFileSaver`'ını verir.
*   **Bırakmak.** Compose'un testleri bir bırakma olayı yapamaz. Bırakılanı dosyalara çeviren kod uydurma `ClipData` ve `ClipDescription` ile test edilir.
*   **Sistemin seçicileri.** Robolectric etkinliğin başlattığı intent'i tutar ve sistemin cevabını verir (`shadowOf(activity).nextStartedActivityForResult`, `receiveResult`): seçicinin açtığı eylem, MIME türleri ve gelen dosyalar böyle test edilir. Kaydetmenin yeni belge penceresi de böyle test edilir: istenen tür ve önerilen ad, kullanıcının seçtiği yere yazılan baytlar, kapanan pencere ve yazılamayan bir yer.

## 7. Tuzaklar {#pitfalls}

*   **Pencere bir `ComponentActivity` ister.** Seçici ve kaydedici etkinliğin sonuç kaydını kullanır; sonuç tutmayan bir etkinlikte bunu söyleyen bir hatayla durur.
*   **Fotoğraf seçicinin adları.** Android'in gizliliği gereği fotoğraf seçiciden gelen bir resim, kaydedildiği adı değil, ad olarak bir medya numarası taşıyabilir (`1000000648.png`).
*   **Başka bir uygulamanın bırakması.** Bırakma sürerken `requestDragAndDropPermissions` istenmezse başka bir uygulamanın bıraktığı `Uri`'ler okunamaz; Pantrix bunu `onDrop`'ta ister.
*   **Ortadan kesmek.** Bir dosyanın satırı adını `TextOverflow.MiddleEllipsis` ile yazar: Compose onu yerin bittiği yerde ortadan keser, `Quarterly rep…2026.pdf`, uzantısı görünsün diye; TalkBack adın tamamını duyar. Tek satırlık bir `PantrixText` aynı `overflow`'u alır, baştan kesilmek için de `TextOverflow.StartEllipsis`'i.

## 8. Doğrulama {#verification}

### Testler

:::table
| Ne | Nerede |
| :--- | :--- |
| Türlerin eşleşmesi, MIME tablosu, bellekteki dosya, seçicinin isteği | `PantrixFileTest`, `PantrixFileTypeTest`, `FilePickRequestTest` (`ui/foundation`) |
| Belgeler ve fotoğraf seçici, istenen türler, tek belge ya da birkaçı, kapanan seçici, `LocalFilePicker`'ın verdiği seçicinin onların yerini alması | `FilePickerTest` (`ui/foundation`) |
| Yeni belge penceresi: verdiği yere yazılan baytlar, yer seçilmeden kapanması, yazılamayan bir yer, `LocalFileSaver`'ın verdiği kaydedici | `FileSaverTest` (`ui/foundation`) |
| Dosya sürüklemesinin türleri, bir bırakmanın adresleri | `FileDropTargetTest` (`ui/foundation`) |
| Alan: basış ve klavye, eleme, sözler, duyuru, analitik; satır; ortadan kesme; renkler; stiller | `FileDropTest`, `FileScreeningTest`, `FileItemTest`, `MiddleCutTest`, `FileDropColorsTest`, `FileDropStyleTest` (`ui/components`) |
:::

Testler Robolectric altında koşar (`testDebugUnitTest`).

### Emülatörde görülenler

Android emülatöründe (API 34, 2026-11-27), demo'nun Dosyalar sayfasında:

*   "Dosya seçtirmek" sistemin belgeler seçicisini açtı; son dosyaları arasında PDF'i listeledi, İndirilenler'de onun yanında duran metin dosyasını listelemedi. Seçilen PDF adıyla altına yazıldı.
*   "Dosya kaydettirmek" yeni belge penceresini İndirilenler'de, dosyanın adıyla (`note.txt`) açtı; geri tuşu onu kapattı ve satır `Cancelled` dedi.
*   Seçilen dosyanın boyutu 193 bayt için örneğin kendi hesabıyla `1 KB` yazılmıştı; örnek onu artık `PantrixStrings.fileSize` ile yazar.

### Doğrulanmayanlar

*   Bölünmüş ekranda başka bir uygulamadan bırakmak ve bunun için istenen hak.
*   Fotoğraf seçicinin adları.
*   Kaydetmenin `Saved`'ı: pencere yazmak için kullanılmadı, kapatıldı.
*   TalkBack'in alanı ve satırları okuması.

## 9. Bu depoda nerede {#repository toc="9. Depoda"}

*   Temel: `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/files/` (`PantrixFile.kt`, `PantrixFileType.kt`, `FilePicker.kt`, `FileDropTarget.kt`, `FileSaver.kt`).
*   Bileşenler: `ui/components/src/main/kotlin/com/pantrixui/android/components/elements/filedrop/`, adın satırı `FileItem.kt`'de.
*   Sözler: `PantrixStrings`'te `chooseFiles`, `orDropHere`, `dropToAdd`, `filesAdded`, `filesRejected`, `fileSize`.
*   Demo: `app/src/main/kotlin/com/pantrixui/android/demo/samples/FileDropSamples.kt`, `FilesSamples.kt`.

## 10. Açık kalanlar {#open}

Akış olarak okumak, kamera, sürüklerken türü denetlemek ve bir cihazda başka bir uygulamadan bırakmak.
