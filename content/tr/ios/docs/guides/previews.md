---
title: Önizlemeler
description: Bu rehber bir uygulamanın ekranlarını Xcode'da #Preview ile önizlemeyi anlatır: çevrelerinde uygulamanın temasıyla, açık ve koyu, değişmeyen bir günde, bütün durumlarıyla, başka bir dilde, büyük bir yazı boyutunda ve birkaç boyda pencerede. Aynı durumların bir testiyle biter.
---

## 1. Sorun {#problem}

Bir önizleme ekranı, çizildiği makine o an nasılsa öyle gösterir:

- Bugünü gösteren bir ekran her sabah başka görünür.
- Çevresinde uygulamanın teması olmayan bir ekran kütüphanenin kendi renkleriyle çizilir; uygulama çalışana kadar bunu
  kimse fark etmez.
- Tuval bir telefon boyundadır. Bir iPad'in iki kolonuna ve kitap gibi açık tutulan bir telefona hiç bakılmaz.
- "Ekle"ye basmak tuvalde iOS'un bir penceresini açar.
- Hata ve boş durum, elle en seyrek ulaşılan ikisidir ve önizlemeleri yoktur.

:::sketch previews
:::

## 2. Kütüphanenin verdiği {#what-the-library-gives}

`PantrixPreviewTheme` önizlemeler için bir temadır. `PantrixFoundation`'dadır, bu yüzden uygulamanın kendi hedefindeki
bir önizleme onu görür.

:::table
| Parametre | Verilmezse | Neyi ayarlar |
| :--- | :--- | :--- |
| `dark` | `false` | Tuval nasıl ayarlı olursa olsun açık ya da koyu tema |
| `window` | Önizlemenin çizildiği pencere | Ekrana içinde olduğu söylenen pencere: boyutu ve kat yerleri |
| `clock` | Cihazın saati | Ekranın okuduğu zaman |
:::

İçinde kütüphanenin hiçbir şeyi hareket etmez, böylece hiçbir şey yarım çizilmez. Dil, yazı boyutu ve hizmetler
parametreleri arasında yoktur. Onları SwiftUI'ın ortamı verir: 6., 7. ve 9. bölümler.

## 3. Uygulamanın temasında bir ekran {#a-screen-in-the-app-s-theme}

Uygulamanın kendi teması onun içine konur. İçteki bir tema, kendisine verilmeyen her şeyi dıştakinden alır. Bu rehberde
o tema `AppTheme`'dir: uygulamanın, `PantrixTheme(preset: ShopPreset()) { content }`'ten başka bir şey yapmayan bir
görünümü.

```swift
#Preview("Ödeme") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .filled) } }
}

#Preview("Ödeme, koyu") {
    PantrixPreviewTheme(dark: true) { AppTheme { CheckoutScreen(state: .filled) } }
}
```

- **Tema kendi başına bir görünüm olsun,** uygulama için de önizlemeler için de. Uygulamanın ayarladığı neyse önizlenen
  de o olur.
- **Bir preset kendiliğinden koyulaşır.** `colors`'ını kendisi söyleyen bir uygulama teması koyu önizlemede açık kalır.
  Renklerini, çevresindeki temanın ayarladığı `\.colorScheme`'den seçmeli ya da bir preset'in üstüne kurulmalıdır.
- **Tema zemin çizmez.** `PantrixScaffold`'daki ya da bir sayfa iskeletindeki ekranın zemini vardır. Tek başına
  önizlenen bir parçaya uygulamada üstünde durduğu zemini ver, yoksa renklerine yanlış zeminde bakılır.
- **Hareket.** Bir harekete bakmak için içteki temaya `motion: PantrixMotion()` ver.

Kütüphane kendi önizlemelerini her bileşenin yanında, adı `Previews.swift` ile biten ayrı bir dosyada, `#if DEBUG`
içinde tutar.

## 4. Değişmeyen bir gün {#a-day-that-stays}

Tarih gösteren bir ekrana duran bir saat verilir:

```swift
extension PantrixClock {
    /// 24 Ekim 2026'nın öğlesi, önizleme nerede çizilirse çizilsin.
    static let preview = PantrixClock(now: { Date(timeIntervalSince1970: 1_792_843_200) }, utcOffset: { _ in 0 })
}

#Preview("Rezervasyon") {
    PantrixPreviewTheme(clock: .preview) { AppTheme { BookingScreen() } }
}
```

Tarih seçicilerin bugünü, `PantrixToday` ve `@Environment(\.pantrixClock)` onu okur. `PantrixDate.today()` ile `Date()`
cihazın saatini okur ve onları çağıran bir ekran her gün değişir: [tarih ve saat rehberi](/docs/guides/date-time).

## 5. Bir ekranın durumları {#a-screen-s-states}

Durumunu bir değer olarak alan bir ekran her durumunda önizlenebilir. Almıyorsa önizlemesi ağ ister.

```swift
#Preview("Boş") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .empty) } }
}

#Preview("Ödeme alınamadı") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .failed) } }
}
```

iOS 26'dan başlayarak tek bir önizleme bir liste alır ve her biri için bir kez çizilir:

```swift
@available(iOS 26, *)
#Preview("Ödeme", arguments: CheckoutState.allCases) { state in
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: state) } }
}
```

Bir bağ alan parçaya bağı `@Previewable` verir:

```swift
#Preview("Tutar") {
    @Previewable @State var amount = "1240"
    PantrixPreviewTheme { AppTheme { AmountField(amount: $amount) } }
}
```

Uzun olanları da önizle: kırk harfli bir ad, dokuz basamaklı bir tutar, tek satırlı ve satırsız bir liste.

## 6. Başka bir dil {#another-language}

`PantrixPreviewTheme` ortamın dilini alır. Dili temanın dışında ver:

```swift
#Preview("Türkçe") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .filled) } }
        .environment(\.locale, Locale(identifier: "tr"))
}

#Preview("Arapça") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .filled) } }
        .environment(\.locale, Locale(identifier: "ar"))
}
```

- **Bileşenlerin sözleri ve yön ona uyar,** SwiftUI'ın kendi yazısı, `Text("Öde")` da.
- **`String(localized:)` uymaz.** Ortam ne derse desin, önizlemenin çalıştığı dilde aranır. Böyle metinleri başka bir
  dilde görmek için uygulamayı o dilde çalıştır.
- **Kendi `locale`'i olan bir uygulama teması** onu korur.

Sağdan sola düzene Arapça okumadan bakmak için yalnızca yönü değiştir. Yönü dil verir; temanın kendisinin ayarladığı
`\.layoutDirection` değil:

```swift
#Preview("Sağdan sola") {
    PantrixPreviewTheme {
        PantrixTheme(locale: PantrixLocale("en", layoutDirection: .rightToLeft)) { CheckoutScreen(state: .filled) }
    }
}
```

Gerisi [dil rehberinde](/docs/guides/language).

## 7. Büyük bir yazı boyutu {#a-large-type-size}

```swift
#Preview("Büyük yazı") {
    PantrixPreviewTheme { AppTheme { CheckoutScreen(state: .filled) } }
        .dynamicTypeSize(.accessibility3)
}
```

Kütüphanenin yazıları onunla büyür, kontrolleri de yazılarıyla. Kesilen bir söze ve alta geçmesi gerekirken geçmeyen bir
satıra bak. Tuval bütün boyutları **Variants → Dynamic Type Variants** ile bir arada gösterir. Renk düzeninin çeşitleri
burada bir şey değiştirmez, çünkü koyu olup olmadığını `PantrixPreviewTheme` kendisi söyler.

## 8. Pencereler {#windows}

Bir düzen cihazı değil pencereyi sorar; bu yüzden bir önizleme ona iki şey verir: bir trait ile yeri ve ekrana içinde
olduğu söylenen pencereyi.

```swift
#Preview("Yan duran bir iPad", traits: .fixedLayout(width: 1180, height: 820)) {
    PantrixPreviewTheme(window: PantrixWindow(size: CGSize(width: 1180, height: 820))) {
        AppTheme { OrdersScreen() }
    }
}

#Preview("Bir iPad'in üçte biri", traits: .fixedLayout(width: 375, height: 820)) {
    PantrixPreviewTheme(window: PantrixWindow(size: CGSize(width: 375, height: 820))) {
        AppTheme { OrdersScreen() }
    }
}

#Preview("Yan duran bir telefon", traits: .landscapeLeft) {
    PantrixPreviewTheme { AppTheme { OrdersScreen() } }
}
```

İki boyut aynıdır. Yalnızca pencere verilirse geniş düzen bir telefonun yerinde kalır. Yalnızca yer verilirse tema yine
tuvalin çizdiği pencereyi okur.

:::table
| Pencere | Boyut | Genişlik sınıfı |
| :--- | :--- | :--- |
| Bir telefon | 402 × 874 | `compact` |
| Bir iPad'in yarısı | 678 × 1024 | `medium` |
| Yan duran bir iPad | 1180 × 820 | `expanded` |
| Yan duran büyük bir iPad | 1366 × 1024 | `large` |
:::

Bir boyut ekranın nasıl katlandığını söylemez. Katlanan bir iPhone kitap gibi açık tutulunca ortasında bir kat yeri
vardır:

```swift
#Preview("Kitap gibi tutulan", traits: .fixedLayout(width: 900, height: 660)) {
    let fold = PantrixWindowFold(
        bounds: CGRect(x: 450, y: 0, width: 0, height: 660),
        orientation: .vertical,
        isHalfOpened: true,
        isSeparating: true,
        isOccluding: false
    )
    let posture = PantrixWindowPosture(folds: [fold])
    PantrixPreviewTheme(window: PantrixWindow(size: CGSize(width: 900, height: 660), posture: posture)) {
        AppTheme { OrdersScreen() }
    }
}
```

Bir düzenin pencerenin sınıfıyla ve bir kat yeriyle ne yaptığı [uyarlanabilir düzen rehberindedir](/docs/guides/adaptive).

## 9. Hizmetlerin sahteleri {#stand-ins-for-the-services}

Tuvaldeki bir basış gerçek bir basıştır. Bileşenler panoya, dosyalara ve paylaşım sayfasına ortamdan ulaşır; bir
önizleme oraya başka bir şey koyar:

```swift
/// Pencere açmadan bir makbuz verir.
struct PreviewFilePicker: PantrixFilePicker {
    func pick(_ request: PantrixFilePickRequest) async -> [PantrixFile] {
        [PantrixFile(name: "receipt.pdf", data: Data())]
    }
}

#Preview("Makbuz eklemek") {
    PantrixPreviewTheme { AppTheme { ReceiptScreen() } }
        .environment(\.pantrixFilePicker, PreviewFilePicker())
}
```

- `\.pantrixClipboard`, `\.pantrixFileSaver` ve `\.pantrixShareSheet` de böyle verilir; `PantrixClipboard`,
  `PantrixFileSaver` ya da `PantrixShareSheet`'e uyan bir türle.
- Uygulamanın kendi teması bir yer vermedikçe olaylar hiçbir yere gitmez. Veren bir tema onu parametre olarak alsın,
  önizleme de `.noOp` versin.
- Uygulamanın kendisinin yüklediğinin sahtesi uygulamanın işidir. Durumunu bir değer olarak alan bir ekran hiçbir şey
  istemez.

## 10. Hepsi için tek bir sarmalayıcı {#one-wrapper-for-all-of-them}

Her önizlemenin çevresinde aynı üç satır durmaya başlayınca onları SwiftUI'ın `PreviewModifier`'ı tutar:

```swift
struct InTheApp: PreviewModifier {
    var isDark = false

    func body(content: Content, context: Void) -> some View {
        PantrixPreviewTheme(dark: isDark) { AppTheme { content } }
    }
}

extension PreviewTrait where T == Preview.ViewTraits {
    @MainActor static var inTheApp: Self { .modifier(InTheApp()) }
    @MainActor static var inTheDarkApp: Self { .modifier(InTheApp(isDark: true)) }
}

#Preview("Dolu", traits: .inTheApp) { CheckoutScreen(state: .filled) }

#Preview("Dolu, koyu", traits: .inTheDarkApp) { CheckoutScreen(state: .filled) }

#Preview("Dolu, bir iPad", traits: .inTheApp, .fixedLayout(width: 1180, height: 820)) {
    CheckoutScreen(state: .filled)
}
```

## 11. Aynı durumlar bir testte {#the-same-states-in-a-test}

Önizlenen sınanmaya da değer: durumların listesi zaten hazırdır. `PantrixTestTheme`, `PantrixPreviewTheme`'in
ayarladıklarını, yanında dili, yazı boyutunu ve hizmetleri de ayarlar.

```swift
import PantrixTesting
import Testing

@Test(arguments: CheckoutState.allCases, [false, true]) @MainActor
func `nothing is wrong with the checkout`(state: CheckoutState, dark: Bool) async throws {
    let findings = PantrixFindings()
    let clock = PantrixTestClock(now: Date(timeIntervalSince1970: 1_792_843_200))
    let screen = try await HostedView {
        PantrixTestTheme(dark: dark, findings: findings, clock: clock) {
            AppTheme { CheckoutScreen(state: state) }
        }
    }
    #expect(await findings.settled().isEmpty)
    withExtendedLifetime(screen) {}
}
```

`HostedView` ve aynı durumların resimleri [test rehberindedir](/docs/guides/testing).

## 12. Tuzaklar {#pitfalls}

- **Bir önizlemede `PantrixTestTheme`.** O `PantrixTesting`'dedir, test hedefleri içindir. Önizlemede kullanmak için onu
  alan bir uygulama onu yayımlar da.
- **Temanın içindeki ortam.** `PantrixPreviewTheme`'in içinde, ekranın kendisine verilen `\.locale` ekranın kendi
  yazılarına ulaşır, bileşenlerin sözlerine ulaşmaz: tema dili daha önce okumuştur. Dışarıda ver.
- **`\.colorScheme` ve `.preferredColorScheme(.dark)`** bu temanın içinde bir Pantrix ekranını koyulaştırmaz.
  `dark: true` koyulaştırır.
- **Önizleme bir test değildir.** Yanlışı ona bakana gösterir. Her değişiklikten sonra hepsine kimse bakmaz.

## 13. Bunu ne tutar {#verification}

- `ThemeTests`: önizleme temasının hareket etmediği, verilen koyuluğu, pencereyi ve saati gösterdiği; içteki bir temanın
  kendisine verilmeyeni koruduğu.
- Kütüphanenin kendi önizlemeleri, `Sources`'ta bileşenlerin yanında, `PantrixPreviewTheme` içinde.
- Demo'nun "İç içe tema" sayfasındaki "Bir önizlemenin teması" örneği.
