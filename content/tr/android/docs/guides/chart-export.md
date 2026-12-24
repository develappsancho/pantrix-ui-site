---
title: Bir grafiği dosya olarak dışa aktarma
description: Bir Pantrix grafiğinin PNG, SVG ve PDF olarak nasıl dışa aktarıldığı, kütüphanenin neyi yapıp neyi uygulamaya bıraktığı, üretilen dosyanın kullanıcıya Android'de nasıl ulaştırılacağı ve üç dosya türünün sınırları.
---

Grafik dosyayı **üretir** ve uygulamaya **verir**; kaydetmez, paylaşmaz, indirmez. Kullanıcıya foundation'ın `FileSaver`'ı verir, sistemin yeni belge penceresiyle (3. bölüm); bir dosyanın paylaşım sayfası uygulamanındır. Bir metni ya da bir bağlantıyı foundation'ın `ShareSheet`'i gönderir ([paylaşma rehberi](/docs/guides/sharing)).

Burada kütüphane hakkında söylenen her şey bu depoda koşan testlerde ya da üretilen dosyalara bakılarak görülmüştür; hangisinin nerede görüldüğü 6. bölümde yazılıdır. 3. bölümdeki paylaşım parçası kütüphanenin değil, bir uygulamanın kendi kodudur; nerede denendiği 6. bölümdedir.

## 1. Kullanım {#use}

Dışa aktarma parametriktir: `export` verilmeyen grafikte hiçbir şey görünmez.

```kotlin
PantrixLineChart(
    data = months,
    x = { it.name },
    values = revenue,
    export = ChartExport(fileName = "gelir") { file ->
        // file.name = "gelir.svg", file.mimeType = "image/svg+xml", file.bytes = içerik
        share(file)
    }
)
```

`export` verilince grafiğin kendi düğmelerinin arasında (yakınlaştırma düğmeleri varsa onların yanında) bir dışa aktarma düğmesi çıkar. Okuyucu düğmeye basar, türü seçer; grafik dosyayı üretir ve `onExport`'a verir.

:::table
| Alan | Ne söyler | Varsayılan |
| :--- | :--- | :--- |
| `formats` | Okuyucunun seçtiği türler, sırasıyla. Tek tür verilirse seçim açılmaz, düğme o dosyayı üretir | Üçü de: PNG, SVG, PDF |
| `fileName` | Dosyanın adı, uzantısız | `"chart"` |
| `scale` | PNG'nin dp başına piksel sayısı. Ekranın yoğunluğundan bağımsızdır | `2f` |
| `background` | Resmin zemini. `Color.Unspecified` temanın `background`'udur; `Color.Transparent` zemin çizmez | Temanın zemini |
| `padding` | Resmin grafiğin çevresinde, her yanında bıraktığı pay. Zemin payın altında da vardır | `12.dp` |
| `onExport` | Üretilen `ChartExportFile` buna verilir | Zorunlu |
:::

`export`, `PantrixChart` ile onun üstündeki altı kısa grafikte (çizgi, alan, çubuk, aralık, şelale, mum) ve öteki on dört türün hepsinde vardır: pasta, gauge, ilerleme halkası, meter group, status tracker, sparkline, scatter, radar, polar, heatmap, treemap, huni, sankey ve Gantt. Her birinde imzanın sonundadır; yalnızca `PantrixProgressCircle`'da `content`'ten öncedir, sondaki lambda yine halkanın içindeki içerik kalsın diye.

Düğme grafiğin üstünde, satırların bittiği yanda bir satırda durur. Eksenli grafikte yakınlaştırma düğmeleriyle aynı satırdadır. Yüksekliği verilmeyen grafik bu satır kadar uzar; yüksekliği verilen grafik yüksekliğini korur, çizimi o kadar kısalır.

:::sketch chart-export
:::

## 2. Dosyada ne var {#what-is-in-the-file}

Dosya, grafiği **ekrandaki hâliyle** gösterir:

*   Lejanttan çıkarılan seri dosyada da çıkmıştır (lejantta soluk durur).
*   Yakından bakılan grafiğin (`zoom`) görünen kısmı dosyaya çıkar.
*   Gösterilen yer, tooltip, yakınlaştırma düğmeleri ve gezgin şeridi dosyada **yoktur**.
*   Lejant, ekranda nerede durursa dursun, dosyada çizim alanının altındadır. Heatmap'in ve ölçekli treemap'in renk ölçeği de öyle: en küçük değer, renk geçişi ve en büyük değer, satırların başladığı yandan.
*   Çağıranın bir composable olarak verdiği içerik dosyada yoktur: pastanın deliğindeki `center`, gauge'un ortasındaki `center`, ilerleme halkasının içindeki `content`. Gauge'un ortaya kendi yazdığı değer dosyadadır. Status tracker'ın altında gösterilen bloğun adını yazan satır da dosyada yoktur.
*   Grafiğin çevresinde `padding` kadar pay vardır. Grafiğin ekrandaki kutusu yazılarının bittiği yerde biter (çevresindeki boşluğu içinde durduğu kart verir); payı olmayan bir resimde eksenin sayıları resmin tam kenarında durur.
*   Giriş animasyonu sürerken alınan dosya da grafiğin son hâlini gösterir.

Üç tür aynı çizimden üretilir; aralarındaki farklar şunlardır:

:::table
| Tür | Ne | Yazılar | Boyut (on iki aylık iki serili bir grafik) |
| :--- | :--- | :--- | :--- |
| PNG | Piksellerden resim; `scale` kadar keskin | Uygulamanın yazı tipiyle, ekrandaki gibi | Onlarca kilobayt |
| SVG | Çizgi ve şekil; her boyutta keskin | Gerçek metin (`<text>`), dosyayı açanın sans-serif yazı tipiyle | Birkaç kilobayt |
| PDF | Tek sayfa, çizgi ve şekil; her boyutta keskin | Helvetica ile gerçek metin; Helvetica'nın yazamadığı satır resim olarak | Birkaç kilobayt |
:::

### Yazılar neden ekrandakinden farklı

SVG ve PDF uygulamanın yazı tipini taşımaz: kütüphanenin elinde yazı tipinin dosyası yoktur. SVG'de yazılar dosyayı açan programın sans-serif yazı tipiyle, PDF'te her PDF okuyucusunda bulunan Helvetica ile yazılır. Bu yazı tiplerinin harfleri uygulamanınkinden dar ya da geniş olabilir; her satır, ekranda kapladığı yerin **ortasına** yazılır. Bir eksenin yanındaki sayı bu yüzden eksene bir iki piksel yakın ya da uzak durabilir.

PDF'te Helvetica, Batı Avrupa dillerinin ve Türkçenin harflerini yazar (Türkçenin altı harfi için dosya kendi kodlamasını taşır). İçinde Helvetica'nın yazamadığı bir harf olan satır (Arapça bir ad, `₺` işareti) sayfaya **kendi resmi** olarak konur: ekran yoğunluğunun dört katı keskinlikte, ama öteki her şey gibi sonsuz keskin değil, ve metin olarak seçilemez.

## 3. Dosyayı kullanıcıya ulaştırmak {#getting-the-file-to-the-user}

`onExport` bir `ChartExportFile` alır: `name`, `mimeType`, `format`, `bytes`. Onu kullanıcıya foundation'ın `FileSaver`'ı verir: sistemin yeni belge penceresi ([dosyalar rehberi](/docs/guides/files), 3.4).

:::table
| Yol | Nedir | Ne ister |
| :--- | :--- | :--- |
| Kaydetmek | "Farklı kaydet" (`ACTION_CREATE_DOCUMENT`), `FileSaver`'ın yolu | Kütüphanenin istediği bir `Activity` sonucu |
| Paylaşmak | Paylaşım sayfası (`Intent.ACTION_SEND`) | Uygulamanın manifestinde bir `FileProvider` |
:::

`FileSaver` paylaşım sayfasını açmaz: Android'de paylaşmak bir `FileProvider` ve bir yol dosyası ister, ve kütüphane onları kendi manifestinde tanımlasa kütüphaneyi kullanan her uygulamaya bir sağlayıcı eklenirdi. Dosyayı bir mesaja ya da bir e-postaya vermek isteyen uygulama sayfayı kendisi açar, aşağıdaki parça gibi.

Grafik örneklerindeki dışa aktarma örneği (`ChartExported`) üretilen dosyayı önce gösterir, "Dosyayı kaydet" düğmesiyle de kütüphanenin kaydedicisine verir:

```kotlin
val saver = rememberFileSaver()
PantrixLineChart(
    // ...
    export = ChartExport { file ->
        saver.save(PantrixFile(file.name, file.bytes, file.mimeType)) { result -> saved = result }
    }
)
```

Aşağıdaki parça, dosyayı paylaşmak isteyen bir uygulamanın kendi kodudur.

### Android: paylaşım sayfası

```kotlin
val context = LocalContext.current
// save:
val folder = File(context.cacheDir, "exports").apply { mkdirs() }
val file = File(folder, name).apply { writeBytes(bytes) }
val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
val send = Intent(Intent.ACTION_SEND)
    .setType(mimeType)
    .putExtra(Intent.EXTRA_STREAM, uri)
    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
context.startActivity(Intent.createChooser(send, name))
```

Sayfada seçilen uygulama dosyayı `FileProvider`'ın verdiği adresle okur. Sağlayıcı uygulamanın manifestinde tanımlanır ve önbellekte yalnızca bir klasörü açar:

```xml
<!-- AndroidManifest.xml, <application> içinde -->
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.files"
    android:exported="false"
    android:grantUriPermissions="true">
    <meta-data
        android:name="android.support.FILE_PROVIDER_PATHS"
        android:resource="@xml/file_paths" />
</provider>
```

```xml
<!-- res/xml/file_paths.xml -->
<paths>
    <cache-path name="exports" path="exports/" />
</paths>
```

`FileProvider`, Compose'un uygulamaya zaten getirdiği `androidx.core` kitaplığındadır. Manifestteki `authorities` koddaki adresle aynı olmalıdır; değilse `getUriForFile` hata fırlatır. Dosya klasörün dışındaysa da öyle.

## 4. Bilinmesi gerekenler {#what-to-know}

*   **Dosya basışla birlikte, ana iş parçacığında üretilir.** On iki yerli bir grafikte gözle fark edilmez. On binlerce noktalı bir grafiğin vektör dosyası, seyreltilmiş çizgisiyle birlikte yüzlerce kilobayt olabilir ve üretimi bir kareyi geçebilir; süresi ölçülmedi.
*   **Renk geçişli alan dolgusu** SVG'de gerçek bir geçiştir, PDF'te renklerin yanında bir gri maskeyle yazılır: altındaki çubuklar ekrandaki gibi görünür.
*   **PDF'in her sayısı sayfanın kendi biriminde yazılır**, sayfa bir bütün olarak ölçeklenip çevrilmez. macOS'un PDF çizimi (Önizleme, Quick Look), ölçeklenmiş bir sayfanın altında kurulan maskeyi yanlış boyutta çiziyor ve geçişli dolgu kayboluyordu; bu, ekran yoğunluğu 1'den farklı olan her cihazda (her telefonda) üretilen dosyada görülürdü.
*   **Değeri olmayan grafiğin dosyası "Veri yok" yazar.** Grafiğe `empty` ile kendi içeriği verilmişse o içerik yalnızca ekrandadır: bir composable bir dosyaya çizilemez, dosya temanın sözünü yazar.
*   **Koyu temada** dosyanın zemini de koyudur ve yazıları açıktır. Kâğıda basılacak bir dosya için `background = Color.White` yetmez: yazıların rengi temadan gelir. Böyle bir dosya açık temada üretilmelidir.
*   **Hareket ve görünüm.** Dosya, grafiğin ekranda son yerleştiği boyuttadır: dar bir telefonda üretilen dosya dar, geniş bir pencerede üretilen geniştir.
*   **Bir Robolectric testinde SVG ve PDF.** Bir çizimin yolu adım adım Android'in `PathIterator`'ıyla okunur; Robolectric'in kendi çizicisi (`robolectric.graphicsMode=NATIVE`) ona adresini `java.nio`'dan aldığı bir tampon verir: testin JVM'i paketi ona açar, `--add-opens=java.base/java.nio=ALL-UNNAMED`, kütüphanenin kendi testlerinin yaptığı gibi. Bu olmadan SVG ya da PDF seçen bir test düşer; PNG her iki durumda da üretilir.

## 5. Otomasyon ve bildirim {#automation-and-reporting}

Dışa aktarma düğmesinin etiketi grafiğin kendi etiketinin ardından `.Export`'tur: `Chart_<tagKey>.Export`, `PieChart_<tagKey>.Export`, `Gantt_<tagKey>.Export` ve ötekiler. Tür seçimi açılıyorsa satırlarının etiketleri `.Export_png`, `.Export_svg` ve `.Export_pdf`'tir. Bir dosya üretilince grafiğin kendi bileşen adıyla (`Chart`, `PieChart`, `Gauge`, `Gantt` …) `export` olayı bildirilir; `format` özelliği dosyanın uzantısıdır (`png`, `svg`, `pdf`). Dosyanın adı ve içeriği bildirilmez.

## 6. Nasıl doğrulandı {#verification}

:::table
| Ne | Nerede |
| :--- | :--- |
| Çizimin çizgi, şekil ve söz olarak saklanması; SVG ve PDF'in yazımı; PDF'in parça tablosu ve akış uzunluğu | `ChartExportFilesTest` (Robolectric) |
| Düğme, tür seçimi ve kapanması, dosyanın adı ve türü, PNG'nin piksel boyutu, zemin, pay, ekran yoğunluğu, görünen kısım, çıkarılan seri, kesikli çizgiler, işaretler, değer etiketleri, eksen başlığı, Arapça adın PDF'teki resmi | `ChartExportTest` (Robolectric) |
| Resmin lejantı: satırlar, ortalama, örnek ve ad, sağdan sola, en yüksek ada göre satır | `ChartExportLegendTest` (Robolectric) |
| Öteki on dört tür: düğmenin yeri, her türün dosyasının adı, olayı ve yazıları, gösterilen yerin dosyada olmaması, pasta ve gauge ortası, heatmap'in ölçeği ve sağdan sola, düğme satırının yükseklikle ilişkisi | `ChartExportKindsTest` (Robolectric) |
| PNG'nin pikselleri: çevrede zemin, içeride grafik | `ChartExportOnAndroidTest` (Robolectric, Android'in kendi bitmap'iyle) |
| Android'de üretim | Emülatörde (API 34, 2026-11-27), demo'nun dışa aktarma örneğinde PNG seçildi: dosya, "visits.png · image/png · 35 KB", demo'da geri gösterildi; "Dosyayı kaydet" sistemin yeni belge penceresini `visits.png` adıyla açtı, kaydetmeden kapatıldı |
:::

Doğrulanamayanlar: bir cihazda üretilen SVG ve PDF açılmadı; öteki türlerin dosyalarına bir cihazda bakılmadı; PDF'e Adobe Acrobat'ta ya da bir tarayıcıda bakılmadı; 3. bölümdeki paylaşım parçası denenmedi; basılı çıktıya bakılmadı; gerçek bir telefonda denenmedi.
