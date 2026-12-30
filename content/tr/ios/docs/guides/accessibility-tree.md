---
title: Erişilebilirlik ağacı
description: Bu rehber iOS'un bir ekranı görmeden bildiklerini anlatır: bir ekran okuyucunun durduğu öğeleri, onların adlarını, değerlerini, özelliklerini ve etiketlerini. Pantrix'le yazılmış bir ekranın ağaca ne koyduğunu, kendi çizdiğin bir görünümün aynısını nasıl yapacağını, ağaca nasıl bakıldığını ve bir testin aradığının neden orada olmadığını söyler.
---

## 1. Nedir {#what-it-is}

iOS, bir ekranın çizdiğinin yanında, üstünde ne olduğunun bir ağacını tutar. O ağacı VoiceOver, Sesle Denetim ve Anahtar
Denetimi okur; Accessibility Inspector, XCUITest ve Maestro da. Ağaçta yanlış duran bir düğmeyi görmeyen biri
kullanamaz, bir test de bulamaz.

SwiftUI ağacı görünümlerden doldurur ve her uygulamada üç şey ters gider:

- Dört yazısı olan bir satır VoiceOver için dört duraktır, oysa insan tek bir şey görür.
- Adı olmayan bir ikon düğmesi hiçbir şey söylemez ya da resmin adını söyler.
- Bir yığına konan tanımlayıcı yığının içindeki her şeye kopyalanır, bir test tek etiketle beş öğe bulur.

Bir öğede şunlar durur:

:::table
| Ne | Ne söyler | Kim kullanır |
| :--- | :--- | :--- |
| Ad (label) | "Öde", "E-posta, Zorunlu" | VoiceOver önce onu okur, Sesle Denetim'e o söylenir |
| Değer | Şu an neye ayarlı olduğu: "Açık", "ada@example.com" | VoiceOver, testler |
| Özellikler (traits) | Türü ve durumu: düğme, başlık, resim, seçili, kapalı | VoiceOver; öğenin türü için XCUITest |
| İpucu | Bilinecek başka ne varsa; kısa bir aradan sonra söylenir | VoiceOver |
| Eylemler | Basılmak dışında ne yapabildiği ve ayarlanıp ayarlanamadığı | VoiceOver, Sesle Denetim, Anahtar Denetimi |
| Tanımlayıcı | Otomasyon etiketi. Kimseye okunmaz | Testler |
| Çerçeve | Ekranda nerede durduğu | Hepsi |
:::

:::sketch accessibility-tree
:::

## 2. Bir Pantrix ekranı ağaca ne koyar {#what-a-pantrix-screen-puts-there}

Bir bileşen ağaçta, neyle çizildiği değil, insan için ne olduğu olarak durur:

:::table
| Bileşen | Ağaçta |
| :--- | :--- |
| Bir düğme, bir çip, bir bağlantı | Tek öğe; adı yazısı ya da `accessibilityLabel`'ıdır. Yükleniyorsa kapalıdır ve değeri "Yükleniyor"dur |
| Bir onay kutusu, bir anahtar | Etiketi ve altındaki yazıyla tek öğe; değeri "Açık" ya da "Kapalı", yanlışsa arkasından "Geçersiz giriş" |
| Bir metin alanı | Tek öğe: etiketi, sonra "Zorunlu" ya da hatasının sözü. Değeri, yazılandır |
| Bir segment düğmesi, sekmeler, bir radyo grubu, bir gezinme çubuğu | Etiketli bir kap ve her seçenek için bir öğe. Seçilmiş olan seçilidir |
| `PantrixListItem` | Bütün yazılarıyla tek öğe. `trailing` ve `supportingLeading` yuvalarında duranlar ayrı birer öğedir. `checked` verilen satır, açık olup olmadığını söyleyen bir anahtardır |
| `PantrixDataTable` | Bir kap ve her hücre için bir öğe; ardından kolonunun adı okunur. Basılan satırların her biri tek öğedir, hücreleri dışarıda kalır |
| `PantrixCard` | İçindekilerin kabı. `action` verilmişse tek bir düğmedir |
| Bir grafik | Adıyla çizim alanı ve her yer için bir öğe: "Şub", değerleriyle. Lejantın ve tooltip'in kendi öğeleri vardır |
| Bir dialog, bir sheet, bir menü | Ekranın üstünde, penceredeki kaplar. VoiceOver kapanana kadar içlerinde kalır |
| Bir ikon, bir resim, bir avatar, bir rozet | `accessibilityLabel`'ı varsa bir öğe, yoksa hiçbir şey |
:::

Bileşenlerin kendiliğinden söyledikleri, "Açık", "Yükleniyor", "Kapat", temanın dilindedir.

Sıra görünümlerin sırasıdır; bir ekranın bölümleri de beklendikleri yere konur. Bir `PantrixScaffold`'da bu sıra yandaki
gezinme, üst çubuk, içerik, alt çubuk ve en son snackbar'dır.

## 3. Adlar {#names}

- **Yazı kontrolünü adlandırır.** `PantrixButton(String(localized: "Öde"))` başka bir şey istemez. Çevresini görmeyen
  birine yazı yetmiyorsa `accessibilityLabel` ver: bir adresin yanındaki "Düzenle", tek başına okununca "Teslimat
  adresini düzenle"dir.
- **İkona adı söylenir.** `PantrixIconButton` bir `accessibilityLabel` ister, varsayılanı yoktur.
- **`nil`, süs olduğunu söyler.** Görünüm ağaca girmez, etiketi de girmez. Aynı şeyi söyleyen bir sözün yanındaki ikon
  için bu doğrudur. Bir düğme için yanlıştır: onu kimse bulamaz.
- **Boş bir ad bir yanlıştır.** Tanılama onu bildirir: 7. bölüm.
- **Başlık, başlık olduğunu söyler.** `.heading(level: 1)` verilen `PantrixText(_:role:)`, VoiceOver'ın bir başlıktan
  ötekine geçmesini sağlar. `.decorative` bir yazıyı dışarıda bırakır.

```swift
VStack(alignment: .leading, spacing: theme.spacing.md) {
    PantrixText(String(localized: "Siparişler"), style: theme.typography.headline, role: .heading(level: 1))
    HStack(spacing: theme.spacing.sm) {
        // Aynı şeyi söyleyen bir sözün yanında: süs.
        PantrixIcon(.calendar)
        PantrixText(String(localized: "Bu hafta"))
        // Tek başına: bir ad ister.
        PantrixIconButton(.share, accessibilityLabel: String(localized: "Siparişleri paylaş"), tagKey: "share") { share() }
    }
}
```

## 4. Etiketler {#tags}

`tagKey` verilen bir bileşenin erişilebilirlik tanımlayıcısı `Bileşen_anahtar` etiketidir, başında da içinde durduğu
bölümler vardır. Kural ve parçaların etiketleri [test rehberindedir](/docs/guides/testing). Ağaç için üç şey önemlidir:

- **Anahtarsız bir bileşenin tanımlayıcısı yoktur.** Adı, değeri ve özellikleri yine oradadır.
- **Uygulamanın bir bileşene koyduğu `accessibilityIdentifier`** bileşeninkinin yerine geçer.
- **`PantrixTheme(testTagPolicy: .off)` etiketleri ağaçtan çıkarır**, başka bir şeyi çıkarmaz. Uygulamanın kendisinin
  koyduğu bir tanımlayıcı kalır, analitik olayları da etiketleri yine taşır.

## 5. Kendi görünümün {#a-view-of-your-own}

Uygulamanın kendi çizdiği bir satır aynı kurallara uyar: etiketli tek bir kaptır, içindeki düğme de onun ardından
etiketlenir.

```swift
struct PriceRow: View {
    @Environment(\.pantrixTheme) private var theme
    @Environment(\.pantrixTestScope) private var scope
    let label: String
    let amount: String
    let tagKey: String
    let edit: () -> Void

    var body: some View {
        HStack(spacing: theme.spacing.md) {
            // Ad ile değeri tek duraktır: "Toplam, 1.240 TL".
            HStack(spacing: theme.spacing.sm) {
                PantrixText(label)
                PantrixText(amount)
            }
            .accessibilityElement(children: .combine)
            PantrixButton(String(localized: "Düzenle"), tagKey: derivedTagKey(tagKey, part: "edit")) { edit() }
        }
        .accessibilityElement(children: .contain)
        .pantrixTestTag(pantrixTestTagOf("PriceRow", tagKey: tagKey, scope: scope))
    }
}
```

- **Etiketten önce `.contain`.** O olmadan SwiftUI satırın tanımlayıcısını satırdaki her şeye, düğmenin kendisininkinin
  üstüne yazar.
- **Tek bir şey olana `.combine`.** Kısa olanı birleştir: bir satırı, bir adı ve değerini. Bütün yazıları birleştirilmiş
  bir kart uzun bir konuşmadır, içindeki düğme de artık kendi başına bir durak değildir.
- **Yinelenene `.accessibilityHidden(true)`.** Yanında duranın söylediğini bir daha söyleyen, ağaçta durmaz.
- **`derivedTagKey(_:part:)`** bir parçanın anahtarını kurar: `total` ile `edit`, `total_edit` olur.

Kütüphanenin olmayan bir kontrol değerini ve nasıl ayarlandığını kendisi söyler:

```swift
struct Rating: View {
    @Environment(\.pantrixTheme) private var theme
    @Binding var stars: Int

    var body: some View {
        HStack(spacing: theme.spacing.xs) {
            ForEach(1...5, id: \.self) { star in
                PantrixIcon(star <= stars ? .starFilled : .star)
                    .minTouchTarget(theme.platform.minTouchTarget)
                    .onTapGesture { stars = star }
            }
        }
        .accessibilityElement()
        .accessibilityLabel(String(localized: "Puan"))
        .accessibilityValue(String(localized: "5 üzerinden \(stars)"))
        .accessibilityAdjustableAction { stars = min(5, max(1, stars + ($0 == .increment ? 1 : -1))) }
        .pantrixTestTag(pantrixTestTagOf("Rating", tagKey: "order"))
    }
}
```

VoiceOver bunu "Puan, 5 üzerinden 3, ayarlanabilir" diye okur; yukarı ya da aşağı kaydırmak onu değiştirir.

## 6. Ağaca bakmak {#looking-at-the-tree}

### 6.1. Accessibility Inspector

Xcode ile gelir: **Xcode → Open Developer Tool → Accessibility Inspector**. Sol üstten simülatörü ya da bağlı cihazı
seç, imleci aç ve ekranın üstünde gezdir. Altındaki öğeyi etiketi, değeri, özellikleri, tanımlayıcısı, ipucu ve
eylemleriyle, içinde durduğuyla birlikte gösterir. Denetimi (audit) bütün ekranda eksik adları, küçük hedefleri ve
okunmayan renkleri arar.

### 6.2. Bir testten

Uygulamanın içinde [test rehberinin](/docs/guides/testing) `HostedView`'u öğeleri VoiceOver'ın geldiği sırayla verir:

```swift
let screen = try await HostedView { PantrixTestTheme { OrdersScreen() } }
for element in screen.elements { print(element.tag, element.label, element.value, separator: " | ") }
```

Dışarıdan XCUITest ağacı yazar ve Apple'ın kendi denetimini koşturur:

```swift
import XCTest

@MainActor
final class OrdersAccessibilityTests: XCTestCase {
    func testTheOrdersCanBeReached() throws {
        let app = XCUIApplication()
        app.launch()
        print(app.debugDescription)
        try app.performAccessibilityAudit(for: [.sufficientElementDescription, .hitRegion])
    }
}
```

`performAccessibilityAudit` bulduğu her sorun için testi düşürür. Ona verilen closure, göz yumulacak bir sorun için
`true` döndürür. Maestro aynı ağacı `maestro hierarchy` ile yazar.

### 6.3. VoiceOver'ın kendisi

Ağaç ne olduğunu söyler, VoiceOver ise nasıl duyulduğunu. Her yeni ekranı bir kez, bir cihazda, ekran perdesi açıkken
gez. iOS 27'den başlayarak bir arayüz testi VoiceOver'ı açıp dinleyebilir:

```swift
if #available(iOS 27, *) {
    let voice = XCUIDevice.shared.voiceOverService
    try voice.enable()
    let first = try voice.currentSpeech().utterance
    let second = try voice.moveForward().utterance
    try voice.disable()
    XCTAssertTrue(first.contains("Siparişler") && second.contains("Bu hafta"), "\(first), \(second)")
}
```

VoiceOver kendinden de söz ekler, "Düğme" gibi. Konuşmanın bütününü değil, ekranın verdiği sözleri ara.

## 7. Tanılamanın buldukları {#what-the-diagnostics-find}

`diagnostics: .log` ya da bir `PantrixFindings` verilen bir tema çalışan ekrana bakar. Denetimlerinden dördü bu rehberin
konusudur:

:::table
| `PantrixCheck` | Yanlış olan | Ne kadar sonra bildirilir |
| :--- | :--- | :--- |
| `missingName` | Bir ad var ve boş | 1,5 saniye |
| `duplicateTestTag` | Penceredeki iki görünüm aynı etiketi taşıyor | 1,5 saniye |
| `smallTouchTarget` | Bir kontrol 44 puntodan azında basılıyor | Yarım saniye |
| `lowContrast` | Bir yazı ya da işaret, üstünde durduğundan zor ayrılıyor | Hemen |
:::

Ötekiler `noStringsForLanguage`, `shadowedShortcut` ve `graphCycle`'dır. Bu süreler sayesinde, yalnızca bir sayfa yerini
ötekine bırakırken görülen bir şey bildirilmez.

Denetimler Pantrix'in bileşenlerine bakar. Uygulamanın kendi kontrolüne, kontrol kendini bildirirse bakılır:

```swift
Swatch(color: color)
    .checkName("Swatch", name: name)
    .checkTouchTarget(min: theme.platform.minTouchTarget, beyond: .zero)
    .accessibilityLabel(name)
    .pantrixTestTag(pantrixTestTagOf("Swatch", tagKey: "accent"))
```

İki şeyi görmezler: adı `nil` olan, yani süs sayılan bir kontrolü ve yanlış şeyi söyleyen bir adı. Gerisi
[tanılama rehberinde](/docs/guides/diagnostics).

## 8. Sık şaşırtanlar {#common-surprises}

:::table
| Ne olur | Neden | Ne yapmalı |
| :--- | :--- | :--- |
| Ad ekranda dururken `app.staticTexts["Ada Lovelace"]` bir şey bulmaz | Satır tek öğedir, adında bütün yazıları vardır | Satırı etiketinden ya da adında o söz geçen öğe olarak ara |
| Satırlarına basılan bir tabloda hücrenin etiketi bulunmaz | Hücrelerin yazılarını satır okur. Uygulamanın, kolonun metnini vermeden çizdiği hücre kalır | Satırın adına bak |
| Çok aşağıdaki bir satır bulunmaz | `PantrixLazyPageScaffold`, tablo ve `List`, ekrana yakın satırları kurar | Önce ona kaydır |
| Bir düğme bulunur ama ona dokunulamaz | Satırlarını bir kerede kuran bir sayfanın bütün öğeleri ağaçtadır, ekranın dışında kalanlar da. `exists` doğru, `isHittable` yanlıştır | Dokunulabilir olana kadar kaydır |
| Tek etiket beş öğe bulur | Etiket, kendisi öğe olmayan bir yığındadır | Etiketten önce `.accessibilityElement(children: .contain)` |
| Bir alanın adı yalnızca "E-posta" değildir | Alanın ne istediğini ve neyin yanlış olduğunu da söyler: "E-posta, Zorunlu" | Alanı etiketinden ara |
| Kimsenin çizmediği "Kapat" adlı bir düğme vardır | Bir dialog'un ya da sheet'in karartılmış zeminidir, en son okunur: ekran okuyucu için çıkış | Hiçbir şey. Kendi düğmelerini etiketlerinden ara |
| Ağaç boştur | SwiftUI onu bir ekran okuyucu ya da otomasyon aracı için kurar. Uygulamanın içindeki bir test ikisi de değildir | Test rehberindeki `HostedView` |
| Bir ikon düğmesi etiketinden bulunmaz | `accessibilityLabel`'ı `nil`'dir | Ona bir ad ver |
:::

## 9. Küçük tutmak {#keeping-it-small}

Ağaç istendikçe okunur; uzun bir ağaç insanı dakikalarca kaydırtır, bir arayüz testini de bekletir.

- **Ekrana yakın olanı kur.** Çok satırlı bir sayfa için `PantrixLazyPageScaffold`, tablo için `PantrixDataTable`, kendi
  kaydırılan görünümünde `LazyVStack`.
- **Tek bir şey olanı birleştir.** Bir satırın üç yazısı tek duraktır.
- **Göz için çizileni dışarıda bırak.** Bir çizgi, bir arka plan resmi, satırın sonundaki bir ok.

## 10. Sınamak {#testing-it}

Bir insanın işi ekran okuyucunun söylediğine bağlıysa o söz sınanır: bir ödemenin toplamı, bir siparişin durumu. Bu
test, 5. bölümdeki `PriceRow`'un durduğu bir ekran içindir:

```swift
@Test @MainActor func `the total is read as one thing`() async throws {
    let screen = try await HostedView { PantrixTestTheme { CheckoutScreen() } }
    #expect(screen.elements.contains { $0.label == "Toplam, 1.240 TL" })
    #expect(try screen.element(tagged: "Button_total_edit").traits.contains(.button))
    #expect(screen.elements.filter { $0.tag == "PriceRow_total" }.count == 1)
}
```

## 11. Bunu ne tutar {#verification}

- `HostedViewTests`: bir kabın etiketini kendine sakladığı. `InteractionTests`: bir etiketin politikaya uyduğu ve
  görünümün tuttuğunun kaldığı.
- `ElementTests`, `ButtonTests`, `SelectionTests`, `TextFieldTests`, `ContainerTests`, `DataTests`, `OverlayTests` ve
  `ChartViewTests`: bileşenlerin ağaçtan okunan adları, değerleri ve özellikleri.
- `DataTests`: on bin satırlık bir tablonun görünen satırları kurduğu.
- `DiagnosticsTests`: her denetim ve ne zaman sustuğu.
- `UITests`'teki `VoiceOverTests`: VoiceOver'ın bir grafik, bir takvim, sekmeler, bir ağaç, bir graf ve bir dialog için
  söyledikleri.
- Demo'nun "Erişilebilirlik", "Test etiketleri" ve "Tanılama" sayfaları ve `Demo/Maestro/flows/platform`'daki akışları.
