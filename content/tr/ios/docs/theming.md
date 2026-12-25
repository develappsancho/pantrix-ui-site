---
title: Tema
description: Bir ekranın temanın renklerini, yazısını, boşluklarını ve köşelerini nasıl okuduğu, bir markanın kendi görünüşünü tek bir hazır ayarla nasıl verdiği ve bir ekranın bir parçasının nasıl farklı göründüğü. Bir ekranda hiçbir şey bir rengi ya da bir ölçüyü adıyla anmaz.
section: Başlarken
---

## Temanın tuttukları {#values}

Bir görünüm en yakın temayı ortamdan okur: `@Environment(\.pantrixTheme) private var theme`.

:::table Bir görünümün okudukları
- `theme.colors`: Renk rolleri: `primary.color`, `surface`, `textSecondary`, `divider`
- `theme.typography`: Yazı ölçeği: `title`, `body`, `caption`
- `theme.spacing`: Boşluklar: `xs` 4, `sm` 8, `md` 12, `lg` 16, `xl` 24, `xxl` 32 punto, yoğunlukla ölçeklenir
- `theme.shapes`: Köşeler: `xs` 2, `sm` 4, `md` 8, `lg` 12, `xl` 16 punto, bir de `none` ve `full`. Her biri SwiftUI'ın bir `Shape`'idir
- `theme.iconSizes`: İkonlar: `xs` 12, `sm` 14, `md` 16, `lg` 20, `xl` 24 punto; yoğunluk onları değiştirmez
- `theme.motion`: Süreler, `fast` 0,1, `normal` 0,2 ve `slow` 0,35 saniye; `duration(_:)` Hareketi Azalt açıkken sıfırdır
- `theme.style(PantrixButtonStyle.self)`: Bir bileşenin o yerde geçerli olan stili
:::

```swift SummaryCard.swift
struct SummaryCard: View {
    @Environment(\.pantrixTheme) private var theme
    let title: String
    let detail: String

    var body: some View {
        PantrixSurface(shape: theme.shapes.lg, border: theme.colors.border) {
            VStack(alignment: .leading, spacing: theme.spacing.xs) {
                PantrixText(title, style: theme.typography.title)
                PantrixText(detail, color: theme.colors.textSecondary)
            }
            .padding(theme.spacing.lg)
        }
    }
}
```

## İşine göre renkler {#colors}

Bir bileşen bir rengi adıyla değil işiyle ister: açık ve koyu tema kodu değil rengi değiştirir.

:::rows
- **Roller**: `primary` markanındır: asıl eylem, seçili olan. `success`, `info`, `warning` ve `danger` bir durumu söyler, `neutral` göz çekmez. Her birinin `color`'ı, `container`'ı ve üstlerine yazılan için `onColor` ve `onContainer`'ı vardır.
- **Zeminler ve yazı**: `background` uygulamanın arka planı, `surface` bir kartın ya da bir sheet'in zemini. Yazı `textPrimary`, `textSecondary`, `textDisabled` ve `textInverse`'tir.
- **Çizgiler**: `border` bir kutunun yumuşak kenarı, `borderStrong` yalnızca kenardan ibaret bir kontrolün kenarı, `divider` öğeler arasındaki çizgi.
- **İçerik rengi**: Bir `PantrixSurface` üstüne yazılana hangi rengi alacağını söyler: renk verilmeyen bir yazı ya da ikon onu alır.
:::

:::callout
**Bileşenler temayı okur, SwiftUI'ın kendi renklerini değil.** Çevrelerine yazılan `.tint`, `.font` ve `\.colorScheme` hiçbir şeyi değiştirmez: bir parça bir temayla ya da bir stille değişir.
:::

## Yazı {#type}

Dokuz stil: başlıklar için `display`, `headline` ve `title`; yazı için `callout`, `body`, `label`, `footnote` ve `caption`; eş aralıklı yazı için `code`. Stil verilmeyen yazı `label`'dır; kartta, dialog'da ve popover'da `body`. Bir stil bir rol değil bir görünüştür: bir başlık VoiceOver için `role: .heading(level: 2)` ile başlıktır. Her stil, satırıyla birlikte, Dynamic Type'la büyür: [Tipografi](/docs/guides/typography).

:::steps
## Markanın yazı tipini adlandır {#typeface toc="Yazı tipi"}

Dosyaları uygulamanın hedefinde durur. `Info.plist`'te `UIAppFonts` gerekmez: bir dosya, onunla ilk yazının çizildiği yerde kaydedilir.

```swift BrandType.swift
extension PantrixTypeface {
    nonisolated static let brand = PantrixTypeface(fonts: [
        PantrixFont(resource: file("Brand-Medium"), weight: .medium),
        PantrixFont(resource: file("Brand-Bold"), weight: .bold)
    ])

    nonisolated private static func file(_ name: String) -> URL {
        guard let file = Bundle.main.url(forResource: name, withExtension: "ttf") else {
            preconditionFailure("\(name).ttf is not in the app")
        }
        return file
    }
}
```

## Temaya ver {#scale toc="Ölçek"}

```swift ShopApp.swift
PantrixTheme(typography: PantrixTypography(typeface: .brand)) { StartScreen() }
```

`PantrixTypography(typeface: .brand, codeTypeface: .brandMono)` kodu kendi yazı tipiyle yazar. `PantrixTypography(family: .system)` ölçeği San Francisco ile tutar.
:::

:::callout
**Değişken bir yazı tipi tek bir dosyadır;** çizileceği her ağırlık için bir kez verilir. Yazı tipinde olmayan bir harf sistemin kendi yazı tipiyle çizilir.
:::

## Tek bir hazır ayarda bir markanın görünüşü {#preset}

Bir `PantrixDesignPreset` bir markanın açık ve koyu renklerini, yazısını, şekillerini ve bileşenlerine özel ayarlarını tutar. Renkleri bir kez, burada yazılır: bir `Color(red:green:blue:)` bir hazır ayarda durur, asla bir ekranda. [Tema oluşturucu](/theme) sizin için bir tane yazar.

```swift Harbor.swift
struct Harbor: PantrixDesignPreset {
    let name = "Harbor"

    func colors(dark: Bool) -> PantrixColors {
        let teal = PantrixPalette.teal
        var colors = dark ? PantrixColors.dark : .light
        colors.primary =
            dark
            ? PantrixColor(
                color: teal.shade400,
                onColor: teal.shade950,
                container: teal.shade900,
                onContainer: teal.shade100
            )
            : PantrixColor(
                color: teal.shade700,
                onColor: .white,
                container: teal.shade100,
                onContainer: teal.shade900
            )
        // The ring round the keyboard's focus is a colour of its own.
        colors.focusRing = dark ? teal.shade400 : teal.shade600
        return colors
    }

    func shapes() -> PantrixShapes { PantrixShapes(md: .rounded(4), lg: .rounded(6)) }

    func componentOverrides() -> PantrixComponentTokenOverrides {
        PantrixComponentTokenOverrides(shapes: ["button.shape": .full])
    }
}
```

```swift ShopApp.swift
PantrixTheme(preset: Harbor()) { StartScreen() }
```

## Açık ve koyu {#dark}

Tema, söylenmedikçe cihazı izler. Kendi düğmesi olan bir uygulama kişinin seçimini saklar ve `darkTheme` olarak verir; durum çubuğu ve klavye de onu izler: [Sistemin çubukları](/docs/guides/system-bars).

```swift AppTheme.swift
struct AppTheme<Content: View>: View {
    @AppStorage("appearance") private var appearance = Appearance.system
    @ViewBuilder let content: Content

    var body: some View {
        PantrixTheme(preset: Harbor(), darkTheme: appearance.isDark) { content }
    }
}

enum Appearance: String, CaseIterable {
    case system, light, dark

    /// Nil leaves it to the device.
    var isDark: Bool? {
        switch self {
        case .system: nil
        case .light: false
        case .dark: true
        }
    }
}
```

## Farklı görünen bir parça {#nested}

Bir başkasının içindeki `PantrixTheme` yalnızca kendisine verileni değiştirir, gerisini dıştakinden alır.

:::rows
- **Koyu bir parça**: Açık bir ekranda `PantrixTheme(darkTheme: true) { … }`. Zemini içindeki yüzey ya da karttır: tema zemin çizmez.
- **Sıkışık bir tablo**: `PantrixTheme(density: .compact) { … }`. Dokunma hedefi 44 punto kalır.
- **Başka bir dil**: `PantrixTheme(locale: .arabic) { … }` Arapça konuşur ve sağdan sola okunur.
- **Başka bir marka**: `PantrixTheme(preset: Partner()) { … }`, çevresindeki tema kadar koyu.
:::

## Bileşen stilleri {#styles}

Bir bileşenin ölçüleri ve biçimi onun stilidir; kütüphanenin bir hazır stili vardır. Üstüne markanın ayarları, temanın stilleri, bir bölümünkiler ve en son bileşenin kendi `style`'ı gelir. Bir stil yalnızca değiştirdiğini anar.

```swift StyledApp.swift
struct StyledApp: View {
    private static let styles = PantrixStyles(
        PantrixButtonStyle(shape: .small, medium: PantrixButtonSizeStyle(labelWeight: .bold)),
        PantrixIconStyle(size: .extraLarge)
    )

    var body: some View {
        PantrixTheme(styles: Self.styles) {
            StartScreen()
        }
    }
}
```

Bir ekranın bir bölümü kendininkini bir değiştiriciyle alır, `.pantrixStyles(PantrixCardStyle(elevation: 0))`; dıştakilerin üstüne gelir.

## Sırada ne var {#next}

:::cards
- [iOS'ta](/docs/platforms): Temanın sistemden aldıkları ve bir uygulamanın çizildiği pencereler.
- [Formlar](/docs/forms): Alanlar, kurallar ve bir formun gönderilmesi.
- [Tipografi](/docs/guides/typography): Ölçek, uygulamanın kendi yazı tipi ve Dynamic Type.
- [Sistemin çubukları](/docs/guides/system-bars): Uygulamanın kendi açık ya da koyu temasında saat ve klavye.
:::
