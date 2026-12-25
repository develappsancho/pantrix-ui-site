---
title: Sistemin çubukları
description: iOS her uygulamanın üstüne çizer: üstte saat ve pil, dipte bir çizgi, bazı cihazlarda daha fazlası. Uygulama hepsinin altına, ekranın kenarlarına kadar çizer ve iki şeyi doğru yapması gerekir. Okunan ve basılan ne varsa sistemin parçalarından uzak durur; sistemin yazısı da uygulamanın orada çizdiği şeyin üstünde okunur. Bu rehber bunun ne kadarını kütüphanenin kendiliğinden yaptığını, uygulamaya ne kaldığını anlatır.
---

`PantrixStatusBar` başka bir şeydir: bir bileşen, bir iş penceresinin dibindeki şerit.

## 1. Sistem ne çizer {#what-the-system-draws}

:::table
| Parça | Nerede | Ondan kim uzak tutar |
| :--- | :--- | :--- |
| Durum çubuğu | Üstte; iPhone Duo'nun dış ekranında sütunun tepesinde | Güvenli alan |
| Kamera | Üstte, yan çevrilmiş telefonda bir yanda | Güvenli alan |
| Ana ekran göstergesi | Ana ekran düğmesi olmayan cihazda dipte | Güvenli alan |
| Klavye | Dipten, uygulamanın kendi alt bar'ının üstüne | Güvenli alan |
| Pencerenin düğmeleri | iOS 26'dan itibaren, ekranı doldurmayan bir iPad penceresinin üst baş köşesinde | 7. bölümdeki bileşenler |
| Bar'ların sütunu | iOS 27.1'den itibaren, iPhone Duo'nun dış ekranının bir yanı boyunca | Güvenli alan ve `PantrixScaffold` |
:::

Güvenli alan "neyin üstü örtülmemeli" sorusuna cevap verir. Renk hakkında bir şey söylemez. Bu rehberin öbür yarısı
odur.

:::sketch system-bars
:::

## 2. Açık ve koyu {#light-and-dark}

Durum çubuğunun yazısı siyah ya da beyazdır. Altına ne çizildiğine değil, **pencerenin görünümüne** uyar. Klavye ve
sistemin kendi sheet'leri de ona uyar.

Yalnızca SwiftUI ile bu, uygulamanın kendi koyu tema anahtarı olur olmaz ortaya çıkar. Uygulama renklerini koyulaştırır,
pencere hâlâ açıktır ve saat koyu zeminde siyah kalır.

Pencereye bunu en dıştaki `PantrixTheme` söyler. Kişinin seçimini ona `darkTheme` olarak ver:

```swift
@main
struct ShopApp: App {
    @AppStorage("appearance") private var appearance = Appearance.system

    var body: some Scene {
        WindowGroup {
            PantrixTheme(darkTheme: appearance.isDark) { AppFrame() }
        }
    }
}

enum Appearance: String, CaseIterable {
    case system, light, dark

    /// nil seçimi cihaza bırakır.
    var isDark: Bool? {
        switch self {
        case .system: nil
        case .light: false
        case .dark: true
        }
    }
}
```

:::table
| En dıştaki tema | Uygulamanın renkleri | Durum çubuğu, klavye, sistemin sheet'leri |
| :--- | :--- | :--- |
| `darkTheme` yok | Cihaz nasılsa öyle | Cihaz nasılsa öyle |
| `darkTheme: true` ya da `false` | Koyu ya da açık | Aynısı |
| `darkTheme:` ve `followSystemBars: false` | Koyu ya da açık | Cihaz nasılsa ya da uygulama temanın dışında ne derse öyle |
| Yalnızca `colors: .dark` | Koyu | Koyu |
| Yalnızca iki görünümde de koyu olan bir preset | Koyu | Cihaz nasılsa öyle: saat okunmaz |
:::

- Tuzak son satırdadır. Renkleri iki görünümde de koyu olan bir preset temayı koyu yapar, ama bunu pencereye söylemez.
  Yanında `darkTheme: true` ver.
- Başka bir temanın içindeki tema pencereye dokunmaz. Açık bir ekrandaki koyu bir kart durum çubuğunda bir şey
  değiştirmez.

## 3. Üstte renkli bir bar {#a-coloured-bar-at-the-top}

Bir `PantrixTopBar`'ın dolgusu durum çubuğunun arkasına uzanır, saat o dolgunun üstünde durur. Hangi dolguda okunacağı
yukarıdaki kuraldan çıkar: açık temada açık dolgularda, koyu temada koyu dolgularda. Pantrix'in kendi renkleriyle:

:::table
| Bar'ın dolgusu | Açık temada | Koyu temada |
| :--- | :--- | :--- |
| Varsayılan olan `surface` ya da `background` | Açık: okunur | Koyu: okunur |
| Bir rolün yumuşak dolgusu, `primary.container` | Açık: okunur | Koyu: okunur |
| Bir rolün güçlü dolgusu, `primary.color` | Koyu: güçlü bir rengin üstünde siyah yazı | Açık: soluk bir rengin üstünde beyaz yazı |
| İki temada da koyu olan bir marka rengi | Koyu bir rengin üstünde siyah yazı | Koyu: okunur |
:::

Bar markanın renginde olacaksa bir rolün yumuşak dolgusunu al. Bar başlığını o dolguyla eşleşen renkte yazar:

```swift
PantrixTopBar(
    String(localized: "Siparişler"),
    colors: PantrixTopBarColors(container: theme.colors.primary.container)
)
```

Bar'ı iki temada da koyu, örneğin lacivert olan bir uygulama, pencerenin görünümünü kendisi belirler. Bunu temadan alır
ve temanın **dışında** verir:

```swift
@main
struct HarbourApp: App {
    var body: some Scene {
        WindowGroup {
            PantrixTheme(darkTheme: false, followSystemBars: false) { AppFrame() }
                // Lacivert bar'ın üstünde durum çubuğunun yazısı beyaz.
                .preferredColorScheme(.dark)
        }
    }
}
```

- Uygulamanın kendi renkleri açık kalır: temaya bunu `darkTheme: false` söyler.
- Klavye ve sistemin sheet'leri de koyu olur. Aynı ayara uyarlar; yalnızca durum çubuğu için ayrı bir ayar yoktur.
- Temanın içindeki bir ekrana konan `.preferredColorScheme` hiçbir şey yapmaz. O tercihi en dıştaki tema kendisi yazar,
  söyleyecek bir şeyi yoksa nil yazar; SwiftUI da dıştakini alır.

## 4. Çubukların arkasındaki dolgular {#fills-behind-the-bars}

Yeri bir kenarda olan bileşenler o kenarı kendileri doldurur. Üst bar'ın dolgusu durum çubuğunun, gezinme bar'ınınki ana
ekran göstergesinin, rayınki ve yan menününki ikisinin de arkasına, bir `PantrixScaffold`'un `containerColor`'ı ise her
şeyin arkasına uzanır. İçlerindekiler güvenli alanda kalır.

Kendi yazdığın bir bar'da, dolgunun kenara ulaşıp ulaşmayacağı nasıl yazıldığına bağlıdır:

:::table
| Dolgu | Sistemin çubuklarının arkasında |
| :--- | :--- |
| `.background(theme.colors.surface)` | Evet: renk, dokunduğu güvenli alana uzanır |
| `.background(theme.colors.surface, in: shape)` | Hayır: şekil görünüm kadardır |
| `.background { SomeView() }` | Hayır, görünümün kendi `.ignoresSafeArea()`'sı yoksa |
| `PantrixSurface` | Hayır: kendi şekline kırpılır |
:::

```swift
struct PayBar: View {
    @Environment(\.pantrixTheme) private var theme
    let total: String

    var body: some View {
        HStack {
            PantrixText(total, style: theme.typography.title)
            Spacer()
            PantrixButton(String(localized: "Öde"), tagKey: "pay") { pay() }
        }
        .padding(theme.spacing.lg)
        // Bir renk: ana ekran göstergesinin arkasında sürer.
        .background(theme.colors.surface)
        .overlay(alignment: .top) { PantrixDivider() }
    }
}
```

Bar, bir scaffold'un `bottomBar`'ında ya da bir sayfadaki `.safeAreaInset(edge: .bottom)`'da dipte durur ve sayfa onun
üstünde biter. Bunun ayrıntısı [listenin sonu rehberindedir](/docs/guides/scroll-padding).

## 5. Üst bar'ı olmayan bir ekran {#a-screen-without-a-top-bar}

Başlığı içeriğinde olan bir sayfa, bir sohbet, bir akış: durum çubuğunun arkasında bir şey yoktur ve satırlar saatin
altından kayar. Oraya, kendi yüksekliği olmayan bir dolgu koy:

```swift
ScrollView {
    LazyVStack { ForEach(messages) { MessageRow(message: $0) } }
}
.overlay(alignment: .top) {
    // Güvenli alanın kenarında başlar ve oradan yukarı uzanır.
    Color.clear.frame(height: 0).background(theme.colors.background, ignoresSafeAreaEdges: .top)
}
```

Sayfada `titlePlacement: .content` böyle bir ekrandır; `.adaptive` de 840 puntodan itibaren öyledir.

## 6. Tam ekran içerik {#full-screen-content}

Bir fotoğraf, bir film, bir harita. Resim güvenli alanı yok sayar, basılanlar saymaz:

```swift
struct PhotoScreen: View {
    @Environment(\.dismiss) private var dismiss
    @State private var isBare = false

    var body: some View {
        ZStack(alignment: .topLeading) {
            Color.black.ignoresSafeArea()
            Image(decorative: "Harbour").resizable().scaledToFit()
                .frame(maxWidth: .infinity, maxHeight: .infinity)
                .ignoresSafeArea()
                .onTapGesture { isBare.toggle() }
            if !isBare {
                // Güvenli alanda: saatten ve kameradan uzakta.
                PantrixIconButton(
                    .close,
                    accessibilityLabel: String(localized: "Kapat"),
                    colors: PantrixButtonColors(container: .clear, content: .white),
                    tagKey: "close_photo"
                ) {
                    dismiss()
                }
            }
        }
        .statusBarHidden(isBare)
        .persistentSystemOverlays(isBare ? .hidden : .automatic)
        .preferredColorScheme(.dark)
    }
}
```

- Onu `.fullScreenCover` ile aç. Bir scaffold'un içinde uygulamanın bar'ları da güvenli alandadır: güvenli alanı yok
  sayan bir resim gezinme bar'ının altından geçer, bar ise yerinde kalır.
- `fullScreenCover` içinde `preferredColorScheme` yalnızca orası içindir: saat siyah zeminde beyaz olur, uygulamanın
  penceresi olduğu gibi kalır.
- `persistentSystemOverlays(.hidden)` iOS'tan ana ekran göstergesini kaldırmasını ister. Ne zaman geri geleceğine iOS
  karar verir.
- Durum çubuğunu yalnızca kişi bir resme bakarken gizle. Çubuk gizliyken de güvenli alan içeriği kameradan uzak tutar.

## 7. Bir iPad penceresinin düğmeleri {#the-buttons-of-an-ipad-window}

iPad'de bir uygulama bir pencerede durabilir. Pencereyi kapatan ve boyutunu değiştiren düğmeler uygulamanın üst baş
köşesinin üstüne gelir; bir bar'ın geri düğmesi de oradadır. `PantrixTopBar`, ray, yan menü,
`PantrixShowcaseScaffold`'un üst bar'ı, bir sheet'in başlığı ve komut paleti onlara yer açar. Ekranı dolduran bir
pencerede yerlerinin tamamını kullanırlar.

O köşede kendi yazdığın bir bar aynısını, iOS 26'dan itibaren, SwiftUI'ın `GeometryProxy`'deki
`containerCornerInsets`'iyle yapar. Ya da içeriğini bir `PantrixTopBar`'ın `title` yuvasına koy, yeri bar açsın.

## 8. iPhone Duo'nun sütunu {#the-column-of-an-iphone-duo}

Dış ekranda iOS bir yan boyunca bir sütun ayırır. Durum çubuğu sütunun tepesindedir, içeriğin üstünde yoktur.
`PantrixScaffold` gezinmeyi sütunun dibine, üst bar'ın düğmelerini saatin altına koyar; uygulama `.verticalBar` için dik
bir bar çizer. Kodu [tarifler rehberinde](/docs/guides/adaptive-usage), pencerenin sütun hakkında söyledikleri
[uyarlanabilir düzenler rehberinde](/docs/guides/adaptive) durur.

## 9. Sheet'ler ve dialog'lar {#sheets-and-dialogs}

Pantrix'in katmanları uygulamanın kendi penceresinde durur. Üstlerindeki durum çubuğu uygulamanınkidir, 2. bölümün
dediği gibi açık ya da koyu.

:::table
| Sheet | Üstte | Dipte |
| :--- | :--- | :--- |
| `pantrixSheet` | Durum çubuğunun altında; en uzun olanın üstünde bile sayfadan bir şerit görünür | Dolgusu ana ekran göstergesinin arkasına uzanır; içindekiler onun ve klavyenin üstünde biter |
| `fullScreen: true` | Pencerenin durum çubuğunun altında kalan yeri kadar uzun | Aynısı |
| `fullScreen: true, coverStatusBar: true` | Dolgusu durum çubuğunun arkasına uzanır; tutamağı ve başlığı altında kalır | Aynısı |
| `edge: .end` ya da `.start` | Dolgusu durum çubuğunun arkasına uzanır; başlığı altında kalır | Aynısı |
:::

- Bunların hiçbiri için içeriğe bir şey yazılmaz.
- Pantrix'in bir sheet'inin içindeki `statusBarHidden` ve `persistentSystemOverlays` pencereye ulaşmaz. Onları sheet'i
  açan ekrana koy.
- Sistemin kendi `.sheet`'i ve `.fullScreenCover`'ı temayı yanında götürür ve pencerenin görünümüne uyar.

## 10. Tuzaklar {#pitfalls}

- **Durum çubuğu için bir sayı.** 20, 44, 47, 59 ve 62 punto, hepsi bir iPhone'un üstündeki yer olmuştur; iPhone Duo'da
  ise içeriğin üstünde hiç olmayabilir. Sayı gereken yerde `safeAreaInsets`'i oku.
- **Bütün bir ekrana `ignoresSafeArea()`.** Bir renk ya da bir resim içindir. Ekrana konursa başlık saatin altına, son
  satır ana ekran göstergesinin arkasına girer. Onu yalnızca arka plana ver.
- **`PantrixSurface` içinde bir bar.** Ana ekran göstergesinin üstünde biter ve altındaki şeritten sayfa görünür. Bar'a
  arka plan olarak bir renk ver.
- **Kökte iki tema.** Pencereye yalnızca en dıştaki söyler. İçteki ikinci bir temaya verilen `darkTheme` renkleri
  değiştirir, saate dokunmaz.

## 11. Denemek ve sınamak {#trying-and-testing-it}

Bakılacak dört durum vardır: açık ve koyu bir cihazda uygulamanın açık ve koyu hâli:

```bash
xcrun simctl ui booted appearance dark
xcrun simctl ui booted appearance light
```

Sonra uygulamaya telefon yan çevrilmişken, üst bar'ı olmayan bir ekran yarıya kadar kaydırılmışken, bir alanın klavyesi
açıkken ve iPad'de küçük bir pencerede bak.

- **Bir önizleme** `PantrixPreviewTheme(dark:)` ile uygulamanın renklerini iki hâlde de gösterir. Üstlerindeki saate
  simülatörde bak.
- **Kenarların yeri** her yerde `.safeAreaPadding(.top, 47)` ile taklit edilir: durum çubuğunun arkasına uzanan bir
  dolgu o yere de uzanır, uzak durması gereken altında kalır.
- **Bir arayüz testi** saatin rengini okuyamaz. [Listenin sonu rehberindeki](/docs/guides/scroll-padding) gibi bir çerçeveyi
  bir başkasıyla karşılaştırabilir.

## 12. Bunu ne tutuyor {#verification}

- `ThemeTests`: koyu olması söylenen bir tema, açık bir cihazda da koyudur; içindeki renk şeması da.
- `ContainerLogicTests`: bir bar pencerenin düğmelerine yer açar, yuvarlatılmış bir köşeye açmaz.
- `ContainerTests`: iPhone Duo'nun dış ekranında gezinme ve bar'ın düğmeleri sütunda durur.
- `OverlayLogicTests`: bir modal, yaslanmadığı kenarlardan uzak durur.
- `ThemeTests`: sistemin çubuklarını çizdiği pencere, koyuluğu söylenen bir tema kadar koyudur, söylenmediğinde cihaz
  gibidir.
- `ScreenshotTests`: iki ucunda güvenli alan olan scaffold'lar ve sayfalar, açık ve koyu.

Hiçbir test durum çubuğunun ya da klavyenin kendisini okumaz: pencereye uydukları bir cihazda ya da simülatörde
bakılarak görülür. Demo'da "Scaffold" sayfasındaki "Pencerenin güvenli alanı", "Top Bar" sayfasındaki "Bar'ın açık
bıraktığı pay" ve "İç içe tema" sayfasındaki "Okurun seçtiği koyuluk" bu rehberin parçalarını gösterir.
