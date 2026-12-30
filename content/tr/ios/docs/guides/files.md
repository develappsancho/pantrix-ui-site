---
title: Dosya seçmek, bırakmak ve kaydetmek
description: Bu rehber bir kişiyle uygulama arasında gidip gelen dosyaları anlatır: seçtiği bir belge, eklediği bir fotoğraf, iPad'de sürükleyip getirdiği bir dosya, ve uygulamanın yaptığı, kişinin saklamak istediği bir dosya. Her birinin nasıl istendiğini, geriye ne geldiğini, neyin ters gidebileceğini ve bir testin bunları sistemin pencereleri olmadan nasıl yaptığını söyler.
---

## 1. Sorun {#problem}

SwiftUI'da bunların her biri için bir parça vardır ve her parça başka türlü çalışır:

- `fileImporter` ile `fileExporter`, bir `Bool` bağıyla açılan modifier'lardır. Pencereyi açan basış ile dosyayı alan
  kod iki ayrı yerde durur.
- Fotoğraflar ikinci bir pencereden, `PhotosPicker`'dan gelir; seçilenin türü de başkadır.
- Bırakılan şey bir `NSItemProvider` olarak gelir. O da dosyayı kısa bir süreliğine verir, sonra geri alır.
- `fileImporter`'ın verdiği, uygulamanın kendi klasörlerinin dışındadır. Ancak ona erişimi açan ve kapatan iki çağrının
  arasında okunabilir.
- Bir test sistemin penceresindeki bir düğmeye basamaz, başka bir uygulamadan da dosya sürükleyemez.

:::sketch files
:::

## 2. Kütüphanenin verdiği {#what-the-library-gives}

:::table
| Ad | Modül | Ne yapar |
| :--- | :--- | :--- |
| `PantrixFileDrop` | `PantrixComponents` | Basılınca seçiciyi açan, üstüne bırakılanı alan ve uymayanı ayıklayan bir bölge |
| `PantrixFileItem` | `PantrixComponents` | Bir dosyanın satırı: ad, boyut, ilerleme, hata, çarpı |
| `@Environment(\.pantrixFilePicker)` | `PantrixFoundation` | Uygulamanın kendi düğmesi için sistemin seçme penceresi |
| `fileDropTarget(enabled:onOver:onFiles:)` | `PantrixFoundation` | Herhangi bir görünüme dosya bırakmak |
| `@Environment(\.pantrixFileSaver)` | `PantrixFoundation` | Sistemin dosya kaydetme penceresi |
| `PantrixFile` | `PantrixFoundation` | Bir dosya: ad, boyut, tür, ve istendiğinde içeriği |
| `PantrixFileType` | `PantrixFoundation` | Bir dosya türü |
:::

Nereden gelirse gelsin, bir dosya hepsinde bir `PantrixFile`'dır. Pencerelerin hiçbiri izin ya da `Info.plist`'e bir
satır istemez: kişi seçer, uygulama da yalnızca seçileni alır.

## 3. Ekler için bir bölge {#a-zone-for-attachments}

```swift
struct Attachments: View {
    @State private var attachments: [PantrixFile] = []
    @State private var refused: [PantrixRejectedFile] = []

    var body: some View {
        PantrixFileDrop(
            accept: [.pdf, .images],
            multiple: true,
            maxSize: 10_000_000,
            supportingText: refused.isEmpty
                ? String(localized: "PDF ya da resim, her biri en çok 10 MB") : message(for: refused),
            error: !refused.isEmpty,
            tagKey: "attachments"
        ) { files in
            attachments += files
            refused = []
        } onRejected: { files in
            refused = files
        }
        ForEach(attachments, id: \.self) { file in
            PantrixFileItem(name: file.name, size: file.size, tagKey: file.name) {
                attachments.removeAll { $0 == file }
            }
        }
    }
}
```

- **Bölge bir şey saklamaz.** Dosyaları uygulama tutar ve bölgenin altında satır satır gösterir.
- **Tek bir seçimde iki closure da çağrılabilir.** Önce uyan dosyalarla `onFiles`, sonra ötekilerle `onRejected`
  çalışır. Yukarıdaki kod bu yüzden eski mesajı ilkinde siler, yenisini ikincisinde koyar.
- **Neden bölgenindir, cümle uygulamanın.** Her `PantrixRejectedFile`'ın bir `file`'ı ve bir `reason`'ı vardır:

```swift
func message(for refused: [PantrixRejectedFile]) -> String {
    refused.map { file in
        switch file.reason {
        case .type: String(localized: "Bu tür alınmıyor: \(file.file.name)")
        case .size: String(localized: "Çok büyük: \(file.file.name)")
        case .count: String(localized: "Yalnızca tek dosya alınıyor: \(file.file.name)")
        }
    }
    .joined(separator: " · ")
}
```

- **VoiceOver** bölgeyi tek bir düğme olarak bulur. Seçimden sonra kaç dosyanın alındığı, kaçının alınmadığı ona
  okuyanın dilinde söylenir. `error` ile yardım metni bölgenin değeri olarak okunur.
- **Sözler.** `label`, `actionLabel` ve `dragOverLabel` bölgenin üç satırıdır: ilk söylediği, bırakmak için söylediği ve
  üstünde bir dosya tutulurken söylediği. Verilmezse temanın, okuyanın dilindeki sözleridir.
- **Gönderilmekte olan bir form** bölgeyi `.disabled(true)` ile devre dışı bırakır. O zaman bölgeye basılmaz ve üstüne
  bırakılan alınmaz.

Bir satır addan fazlasını gösterir. 0 ile 1 arasındaki `progress` altına bir çizgi çeker; `error`, boyutun yerinde,
tehlike renginde durur. Uzun bir ad ortasından kısaltılır, böylece uzantısı görünür kalır.

```swift
PantrixFileItem(
    name: upload.file.name,
    size: upload.file.size,
    progress: upload.isDone ? nil : upload.share,
    error: upload.hasFailed ? String(localized: "Gönderilemedi") : nil,
    tagKey: upload.file.name
) {
    cancel(upload)
}
```

## 4. Türler ve boyutlar {#kinds-and-sizes}

### 4.1. Türler

:::table
| `PantrixFileType` | Hangi dosyalar |
| :--- | :--- |
| `.any` | Bütün dosyalar |
| `.images`, `.videos`, `.audio` | `image/*`, `video/*`, `audio/*`, ve bilinen uzantıları |
| `.pdf` | PDF belgeleri |
| `.text` | `text/*`: düz metin, CSV, Markdown, günlükler |
| `PantrixFileType("application/json", extensions: ["json"])` | Uygulamanın kendi türü |
:::

- Bir dosya, MIME türü uyuyorsa **ya da** uzantısı listedeyse o türdendir. İkisini de vermek, türünü kimsenin bilmediği
  bir dosyayı da yakalar.
- Uzantı noktasız yazılır. `".json"` uygulamayı durdurur; eğik çizgisi olmayan bir MIME türü de.
- Sistemin penceresi, iOS'un bu türler altında bildiği dosyaları seçtirir. iOS istenenlerin hiçbirini, MIME türünden de
  uzantısından da tanımıyorsa her dosya seçilebilir. Bölge yanlış olanları yine `.type` ile geri çevirir.
- Tür, bir dosyanın ne diye adlandırıldığını söyler, içinde ne olduğunu değil. Uygulama bir dosyaya güvenmeden önce onu,
  olması gereken şey olarak okur.

### 4.2. Boyutlar

`maxSize` bayt cinsindendir ve bir megabayt bir milyon bayttır: `10_000_000`, dosya satırının "10 MB" yazdığı boyuttur.
Uygulamanın kendi cümlesinde bir boyut yazmak için `theme.strings.fileSize(bytes)` kullanılır; okuyanın diline uyar.

Boyutu bilinmeyen, yani `size == nil` olan bir dosya geçer. Sınırı kesin olan bir uygulama, baytları okuduktan sonra
onlara yeniden bakar.

## 5. Uygulamanın kendi düğmesi {#a-button-of-the-app-s-own}

```swift
struct OfferButton: View {
    @Environment(\.pantrixFilePicker) private var picker
    @Binding var offers: [PantrixFile]

    var body: some View {
        PantrixButton(String(localized: "Teklif seç"), variant: .outline, tagKey: "pick_offer") {
            Task {
                let request = PantrixFilePickRequest(accept: [.pdf], multiple: true)
                let chosen = await picker?.pick(request) ?? []
                if !chosen.isEmpty { offers = chosen }
            }
        }
    }
}
```

- **Hangi pencere açılır.** Yalnızca resim isteniyorsa kişinin fotoğrafları, başka her durumda Dosyalar. İkisinden
  hangisi olduğunu isteğin `imagesOnly`'si söyler.
- **Dosyalar'daki resimler.** İki kaynağı da isteyen bir ekran iki düğme koyar: biri `[.images]`, öteki
  `[.images, .pdf]` ya da `[.any]` ister.
- **Kapatılınca boş gelir.** Kişi pencereyi kapatınca `pick(_:)` hiç dosya döndürmez. Bu bir hata değildir: ekranı
  olduğu gibi bırak.
- **Fotoğraf penceresi bütün fotoğrafları gösterir.** Yalnızca PNG istense de bir HEIC seçtirir. `PantrixFileDrop` onu
  geri çevirir; uygulamanın kendi düğmesi `request.accepts(file)` ile bakar.
- **Temanın dışında `nil`'dir.** Seçiciyi ortama `PantrixTheme` koyar. Hiçbir temanın içinde olmayan bir görünümde
  seçici yoktur.

## 6. Uygulamanın kendi görünümüne bırakmak {#dropping-on-a-view-of-the-app-s-own}

iPad'de kişi Dosyalar'dan, Fotoğraflar'dan ya da Mail'den bir dosyayı bu uygulamanın üstüne sürükler ve bırakır.
`PantrixFileDrop` onu zaten alır. Başka bir görünüm `fileDropTarget` ile alır:

```swift
struct Board: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var isOver = false
    @State private var files: [PantrixFile] = []

    var body: some View {
        PantrixText(isOver ? String(localized: "Bırak") : String(localized: "Dosyaları buraya sürükle"))
            .frame(maxWidth: .infinity, minHeight: 160)
            .background(isOver ? theme.colors.primary.container : theme.colors.surface, in: theme.shapes.md)
            .contentShape(.rect)
            .fileDropTarget {
                isOver = $0
            } onFiles: {
                files += $0
            }
    }
}
```

- `onOver`, görünümün üstünde bir şey tutulurken `true`, o ayrılınca ya da bırakılınca `false` der. Bunu göster: kişi
  dosyanın nereye düşeceğini görmelidir.
- Burada bir şey ayıklanmaz. Bırakılan her dosya, ne olursa olsun ve kaç tane olursa olsun, `onFiles`'a gelir.
- Yüklenemeyen bir dosya dışarıda kalır; geriye hiç dosya kalmazsa `onFiles` çağrılmaz.
- Bırakmak hiçbir zaman tek yol değildir. iPhone'da bu uygulamanın yanında çoğu zaman başka bir uygulama yoktur;
  VoiceOver ya da klavye kullanan biri de sürüklemez. Yanına bir düğme koy ya da zaten düğme olan `PantrixFileDrop`'u
  kullan.

## 7. Okumak, ve dosyanın nerede olduğu {#reading-and-where-the-file-is}

```swift
func send(_ file: PantrixFile) async throws {
    var request = URLRequest(url: URL(string: "https://example.com/attachments")!)
    request.httpMethod = "POST"
    request.setValue(file.mimeType, forHTTPHeaderField: "Content-Type")
    if let url = file.url {
        _ = try await URLSession.shared.upload(for: request, fromFile: url)
    } else {
        _ = try await URLSession.shared.upload(for: request, from: try await file.readBytes())
    }
}
```

- `readBytes()` dosyanın tamamını, ana iş parçacığının dışında belleğe okur. Dosya yoksa ya da okunamıyorsa hata
  fırlatır.
- `url` diskteki dosyadır; parça parça okuyan işler içindir: bir yükleme, bir film, bin sayfalık bir PDF. Uygulamanın
  bellekte `PantrixFile(name:data:)` ile yaptığı bir dosyada `nil`'dir.

### 7.1. Seçilen dosyalar kopyadır

Seçiciden, fotoğraflardan ya da bırakmadan gelen, uygulamanın geçici klasöründeki bir **kopyadır**. Uygulama aslını
değiştirmez, çevresinde açılıp kapatılacak bir erişim de yoktur. Bundan iki şey çıkar:

- **Kalması gereken bir dosya taşınır.** iOS geçici klasörü istediği zaman boşaltır.
- **İşi biten büyük bir dosya silinir.** Kütüphane fotoğrafların ve bırakılan dosyaların kopyalarını bir gün sonra, yeni bir
  kopya yapılırken kaldırır. O zamana kadar yer kaplarlar.

```swift
/// Seçilen bir dosyayı uygulamanın kendi dosyalarını tuttuğu yere taşır.
func keep(_ file: PantrixFile) throws -> PantrixFile {
    guard let url = file.url else { return file }
    let folder = URL.applicationSupportDirectory.appending(path: "Attachments/\(UUID().uuidString)")
    try FileManager.default.createDirectory(at: folder, withIntermediateDirectories: true)
    let kept = folder.appending(path: url.lastPathComponent)
    try FileManager.default.moveItem(at: url, to: kept)
    return PantrixFile(url: kept)
}
```

Her dosyanın kendi klasöründe durması, iki dosyanın aynı adı taşımasına izin verir.

### 7.2. Yerinde açılan dosyalar

Dosyanın aslı üstünde çalışan bir uygulama, örneğin bir metin düzenleyici ya da bir klasörü izleyen bir uygulama,
`fileImporter`'ı ya da iOS'un belge seçicisini kendisi kullanır. Aldığı adres uygulamanın klasörlerinin dışını gösterir
ve **güvenlik kapsamlıdır** (security-scoped): bir şey okunmadan önce açılması, sonra kapatılması gerekir. `PantrixFile`
bunu kendiliğinden yapmaz.

```swift
/// `fileImporter`'ın verdiği adresteki dosyayı okur.
func readInPlace(_ url: URL) async throws -> Data {
    let isOpened = url.startAccessingSecurityScopedResource()
    defer { if isOpened { url.stopAccessingSecurityScopedResource() } }
    return try await PantrixFile(url: url).readBytes()
}
```

`PantrixFile`'ı da erişim açıkken oluştur: `size`'ı o sırada okunur. Aynı dosyayı sonraki açılışta yeniden açmak için
adresi değil, adresin yer imini (`bookmarkData()`) sakla.

## 8. Uygulamanın yaptığı bir dosyayı kaydetmek {#saving-a-file-the-app-made}

```swift
struct SaveReportButton: View {
    @Environment(\.pantrixFileSaver) private var saver
    @Environment(\.pantrixSnackbars) private var snackbars
    let csv: String

    var body: some View {
        PantrixButton(String(localized: "Raporu kaydet"), tagKey: "save_report") {
            let report = PantrixFile(name: "report.csv", data: Data(csv.utf8))
            Task {
                switch await saver?.save(report) ?? .failed {
                case .saved: await snackbars?.show(String(localized: "Rapor kaydedildi"), tone: .success)
                case .cancelled: break
                case .failed: await snackbars?.show(String(localized: "Rapor kaydedilemedi"), tone: .danger)
                }
            }
        }
    }
}
```

iOS'un penceresi açılır ve kişi yeri orada, cihazda ya da bir bulut klasöründe seçer.

:::table
| `PantrixFileSaveResult` | Ne oldu | Ne söylenir |
| :--- | :--- | :--- |
| `.saved` | Dosya kişinin koyduğu yerde | Kaydedildiği. Nereye olduğu uygulamaya söylenmez |
| `.cancelled` | Kişi pencereyi kapattı | Hiçbir şey |
| `.failed` | Dosya okunamadı ya da hazırlanamadı, ya da üstünde pencere açılacak bir şey yok | Kaydedilemediği |
:::

- Tür, adın uzantısından okunur. `mimeType`'ı yalnızca uzantı bunu söylemiyorsa ver.
- Addaki bir eğik çizgi tireye döner: bir addaki tarihi `29/10/2026` yerine `2026-10-29` diye yazmak daha iyidir.
- Kaydetmek dosyayı Dosyalar'da saklar. Başka bir uygulamaya göndermek için paylaş: [paylaşma rehberi](/docs/guides/sharing).
  Bir grafik dosyasını kendisi yapar: [grafik dışa aktarma rehberi](/docs/guides/chart-export).

## 9. Bir şey ters gidince {#when-something-goes-wrong}

:::table
| Ne oldu | Uygulamaya ne gelir | Ne yapılır |
| :--- | :--- | :--- |
| Kişi pencereyi kapattı | Hiç dosya, ya da `.cancelled` | Ekran olduğu gibi bırakılır |
| Yanlış türden, çok büyük ya da fazladan bir dosya | Nedeniyle birlikte `onRejected` | Hangi dosyanın neden alınmadığı bölgenin altında söylenir |
| Bir fotoğraf ya da bırakılan bir dosya yüklenemedi, örneğin hâlâ bulutta ve ağ yok | O olmadan ötekiler | Önemliyse sayı karşılaştırılır |
| Dosya sonradan yok oldu ya da okunamıyor | `readBytes()` hata fırlatır | Dosyanın satırında gösterilir: `error` |
| Dosya saklanamadı | `.failed` | Söylenir, düğme de yeniden denensin diye orada kalır |
:::

## 10. Tuzaklar {#pitfalls}

- **Bütün dosyaların baytlarını tutmak.** Durumda `PantrixFile`'ı tut, gönderirken oku. Yanında tutulan baytlar, ekran
  orada olduğu sürece bellekte yer kaplar.
- **`file.url`'i veritabanında saklamak.** Kopya geçicidir; uygulamanın klasörlerinin yolu da bir güncellemeyle değişir.
  Önce dosyayı taşı, sonra klasörün içindeki yerini sakla.
- **Adı kimlik saymak.** İki fotoğrafın adı da `IMG_0001.jpeg` olabilir. Liste ikisini birden tutabiliyorsa her eke
  kendi kimliğini ver.
- **Fotoğraf çekmek.** Fotoğraf penceresi var olan resimleri gösterir. Kamera, kendi izniyle, uygulamanın işidir.
- **Adları analitiğe yazmak.** Kütüphane kaç dosyanın alındığını, kaçının geri çevrildiğini bildirir, adlarını asla.
  Uygulamanın kendi olaylarında da böyle olsun.

## 11. Sınamak {#testing}

`PantrixTestTheme` sistemin bütün pencerelerinin yerine geçer. Dosya seçen ya da kaydeden bir test kendi seçicisini ve
kaydedicisini verir:

```swift
let picker = PantrixTestFilePicker(files: [PantrixFile(name: "offer.pdf", data: Data(count: 48_000))])
let saver = PantrixTestFileSaver(result: .cancelled)
let screen = PantrixTestTheme(filePicker: picker, fileSaver: saver) { OfferScreen() }
```

Bir testin `screen`'i nasıl gösterdiği ve düğmelerine nasıl bastığı [test rehberinde](/docs/guides/testing).

:::table
| Yerine geçen | Ne verir | Ne saklar |
| :--- | :--- | :--- |
| `PantrixTestFilePicker` | İsteğe uyan dosyaları, tek dosya isteniyorsa birini. Dosyası yoksa kişinin kapattığı bir penceredir | `requests`: ekranın istedikleri |
| `PantrixTestFileSaver` | Testin verdiği `result` | `files`: kaydedilecek olan her dosya |
:::

`PantrixTestFilePicker` yalnızca isteğe uyanı verir. Çok büyük bir dosya onun üstünden bir bölgenin `onRejected`'ına
ulaşır, yanlış türden olan ulaşmaz. O mesajı da görmek için bölgeye her şeyi geçiren bir seçici ver:

```swift
struct UnfilteredPicker: PantrixFilePicker {
    func pick(_ request: PantrixFilePickRequest) async -> [PantrixFile] {
        [PantrixFile(name: "notes.txt", data: Data("a".utf8))]
    }
}
```

Bir dosyayla ne yapıldığı ekransız sınanır, çünkü bir `PantrixFile` bellekte yapılabilir:

```swift
import Testing

@MainActor
struct MessageTests {
    @Test func `a file that is too large is named`() {
        let film = PantrixFile(name: "film.mov", data: Data(count: 12))
        let said = message(for: [PantrixRejectedFile(film, reason: .size)])
        #expect(said.contains("film.mov"))
    }
}
```

`onFiles` seçiciyle aynı fonksiyonu çağırıyorsa bırakmanın ayrı bir teste ihtiyacı yoktur. Bir UI testinde ve bir
önizlemede ekrana seçicisini, demo'nun sayfasının yaptığı gibi, `.environment(\.pantrixFilePicker, …)` ile ver. Bölgenin
otomasyon etiketi `FileDrop_<tagKey>`, bir satırınki `FileItem_<tagKey>`, satırın çarpısınınki
`FileItem_<tagKey>.IconButton_remove`'dur.

## 12. Bunu ne tutuyor {#verification}

:::table
| Ne | Nerede |
| :--- | :--- |
| Bellekteki ve diskteki bir dosya, türün MIME'dan ve uzantıdan bilinmesi, fotoğrafların ne zaman açıldığı | `FileTests` |
| Ödünç verilen ya da kaydedilen dosyaların kopyaları: adları, ve klasörünün dışına çıkacak bir ad | `TemporaryFileTests` |
| Bir dosyayı kaydetmenin sonu: kaydedildi, pencere kapatıldı, dosya artık yok | `FileSaverTests` |
| Bölge: tür, boyut ve sayı, basış, hata, devre dışı hâli, renkleri; satır ve çarpısı | `FileDropTests` |
| Yerine geçenler, ve test temasının onları bir ekrana verdiği | `TestingTests` |
:::

Sistemin kendi pencereleri, başka bir uygulamadan bırakmak ve bir cihazın fotoğrafları hiçbir testte yoktur: elle
denenirler.

Demo'da iki sayfa vardır: "File Drop"ta ekler, bir profil resmi ve bir dosyanın geri çevrilme nedenleri, "Dosyalar"da
ise bileşensiz seçici, bırakmak ve kaydetmek, bir de kendisine seçici ve kaydedici verilen bir ekran.
