---
title: Uyarlanabilir arayüzün kuralları
description: Bu on iki kurala uyan bir uygulama her pencerede çalışır: iki yönde de tutulan bir iPhone'da, iPhone Duo'nun iki ekranında, her boyutta bir iPad penceresinde. Her kuralın yanında nedeni, onu bozan bir kod ve ona uyan bir kod durur.
---

Kodlarda `theme` `@Environment(\.pantrixTheme)`, `window` `@Environment(\.pantrixWindow)`, `typeSize` da
`@Environment(\.dynamicTypeSize)`'dır.

## 1. Cihaza değil pencereye sor {#ask-the-window-not-the-device}

Bir iPad penceresi bir telefonunki kadar dar olabilir, iPhone Duo'nun ekranı uygulama çalışırken değişir. Cihazın türü
ne kadar yer olduğunu söylemez.

```swift
// Yanlış
if UIDevice.current.userInterfaceIdiom == .pad { OrderBoard(columns: 3) }

// Doğru
if window.widthClass >= .expanded { OrderBoard(columns: 3) }
```

:::sketch adaptive-rules
:::

## 2. Boyutu değil sınıfı sor {#ask-for-the-class-not-for-the-size}

Her ekrana yazılan bir sayı, çok geçmeden birinde başka bir sayı olur. Boyutu okuyan bir görünüm ayrıca, pencerenin
boyutu değişirken her adımda yeniden çizilir. Yalnızca sınıf gerekiyorsa `\.pantrixWindow.widthClass`'ı oku.

```swift
// Yanlış
if window.size.width >= 840 { OrderFilters() }

// Doğru
if window.widthClass >= .expanded { OrderFilters() }
```

## 3. Bileşen kendi yerine baksın {#let-a-component-ask-its-own-room}

Bir ekran pencereye sorar. Bir bileşen ise nerede duracağını bilmez: geniş bir pencerenin dar panelinde yeri azdır,
pencere ne derse desin.

```swift
// Yanlış, bir bileşende
if window.isNarrow { OrderRows() } else { OrderTable() }

// Doğru
PantrixWindowReader { room in
    if room.isNarrow { OrderRows() } else { OrderTable() }
}
```

## 4. İki düzende de olanı tek yerde kur {#make-what-is-in-both-layouts-in-one-place}

İki dala yazılan içerik SwiftUI için iki ayrı görünümdür. Sınıf değişince biri gider; yazılan metin, seçim ve listede
gelinen yer de onunla gider.

```swift
// Yanlış
if window.isNarrow {
    VStack { SearchField(); OrderFilters() }
} else {
    HStack { SearchField(); OrderFilters() }
}

// Doğru
let arrangement = window.isNarrow ? AnyLayout(VStackLayout()) : AnyLayout(HStackLayout())
arrangement {
    SearchField()
    OrderFilters()
}
```

Hatırlayacak bir şeyi olmayan bir parça, bir afiş gibi, bir `if` ile gelip gidebilir.

## 5. Bir parçadan uzun yaşayacak olanı onun üstünde tut {#keep-above-a-part-what-has-to-outlive-it}

Bir destek paneli ana içeriğin yanından bir sheet'e geçerken, bir ayrıntı da başka bir öğe açılınca yeniden kurulur.
Orada yazılanlar ancak ekran tutuyorsa kalır.

```swift
// Yanlış: panel sheet olur olmaz taslak gider.
struct OwnDraftPane: View {
    @State private var draft = ""

    var body: some View { PantrixTextArea(text: $draft, label: String(localized: "Yorum"), tagKey: "comment") }
}

// Doğru: taslak ekranın `@State`'indedir.
struct CommentPane: View {
    @Binding var draft: String

    var body: some View { PantrixTextArea(text: $draft, label: String(localized: "Yorum"), tagKey: "comment") }
}
```

## 6. Pencerenin bir cevabını saklama {#do-not-keep-an-answer-of-the-window}

Cevap tek bir an için doğrudur. `@State`'te saklanırsa cihaz ilk döndürüldüğünde yanlış olur.

```swift
// Yanlış
OrderBoard(columns: columns)
    .onAppear { columns = window.byWidth(compact: 1, expanded: 3) }

// Doğru
OrderBoard(columns: window.byWidth(compact: 1, expanded: 3))
```

## 7. Sayfanın ölçülerini temadan al {#take-the-measures-of-the-page-from-the-theme}

Bir telefona yakışan kenar boşluğu iPad'de dar kalır, büyük bir ekranı boydan boya geçen bir satır da zor okunur.
Temanın her sınıf için bir kenar boşluğu, bir sütun arası ve içerik için en fazla genişliği vardır.

```swift
// Yanlış
ArticleText().padding(.horizontal, 20)

// Doğru
ArticleText()
    .maxContentWidth()
    .padding(.horizontal, theme.layout(for: window).margin)
```

## 8. Pencereyi bölen bir kat yerinin üstüne içerik koyma {#keep-content-off-a-fold-that-divides-the-window}

iPhone Duo yarı açıkken kat yerinin üstüne düşen zor okunur, zor basılır. Bir görünümün iki yarısı onun ortasında
buluşur; kat yeri ise orada olmayabilir. `PantrixTwoPane` panellerini kat yerinde ayırır ve şeridini boş bırakır.
Bakılan bir şey ve denetimleri için aynısını `PantrixTabletopLayout` yapar.

```swift
// Yanlış
HStack(spacing: 0) {
    OrderRows()
    OrderDetail()
}

// Doğru
PantrixTwoPane {
    OrderRows()
} second: {
    OrderDetail()
}
```

Düz açılmış bir kat yeri hiçbir şeyi bölmez, içerik onun üstünde durabilir.

## 9. Kısa bir pencerede bar'ları üst üste dizme {#stack-no-bars-in-a-short-window}

Yatay tutulan bir iPhone geniştir ama yüksekliği 400 punto kadardır. Üstte bir bar, altta bir bar arada az yer bırakır.
Ana eylem orada başlığa çıkar.

```swift
// Yanlış
OrderRows()
    .safeAreaInset(edge: .top) { OrderHeader(hasPayButton: false) }
    .safeAreaInset(edge: .bottom) { PayBar() }

// Doğru
OrderRows()
    .safeAreaInset(edge: .top) { OrderHeader(hasPayButton: window.isShort) }
    .safeAreaInset(edge: .bottom) { if !window.isShort { PayBar() } }
```

## 10. Yeri olmayanı kaldırma, taşı {#move-what-has-no-room-do-not-take-it-away}

Pencereyi daraltan kişi yine dışa aktarmak ister. Sığmayan bir menüye, ikinci bir satıra ya da kendi sayfasına geçer.
`PantrixPageScaffold`'un bar'ı bunu kendiliğinden yapar: yeri kalmayan bir eylem bar'ın menüsünde durur, dar bir bar'da
simgesi olmayan da.

```swift
// Yanlış
HStack {
    ShareButton()
    if !window.isNarrow { ExportButton() }
}

// Doğru
PantrixPageScaffold(
    String(localized: "Siparişler"),
    actions: [
        PantrixPageAction(key: "share", label: String(localized: "Paylaş"), icon: .share),
        PantrixPageAction(key: "export", label: String(localized: "Dışa aktar"))
    ],
    onAction: run
) {
    OrderRows()
}
```

## 11. Yanları güvenli alana bırak {#leave-the-sides-to-the-safe-area}

Bir pencerenin iki yanı çoğu zaman aynı değildir. iPhone Duo'nun dış ekranında bar'lar için ayrılan sütun yalnızca bir
yandadır. Güvenli alan her yanı ayrı bilir. Zemin kenara kadar uzansın, içerik içeride kalsın.

```swift
// Yanlış
OrderRows()
    .padding(.horizontal, 60)
    .ignoresSafeArea()

// Doğru
OrderRows()
    .background { theme.colors.surface.ignoresSafeArea() }
```

## 12. Yazı boyutuna da bak {#look-at-the-text-size-too}

Sınıf ne kadar yer olduğunu söyler, oraya ne kadar yazı sığdığını değil. Erişilebilirlik boyutlarında, dar bir iPad
penceresindeki iki sütunda bir satıra bir sözcükten pek fazlası sığmaz.

```swift
// Yanlış
OrderBoard(columns: window.byWidth(compact: 1, medium: 2))

// Doğru
OrderBoard(columns: typeSize.isAccessibilitySize ? 1 : window.byWidth(compact: 1, medium: 2))
```

## 13. Kurallar tek tabloda {#the-rules-in-one-table}

:::table
| Kural | Kullan | Şunun yerine |
| :--- | :--- | :--- |
| 1. Cihaz değil pencere | `widthClass`, `isNarrow` | `userInterfaceIdiom`, `UIScreen.main` |
| 2. Boyut değil sınıf | `widthClass >= .expanded`, `byWidth` | `size.width >= 840` |
| 3. Bileşen kendi yerine bakar | `PantrixWindowReader` | Bir bileşende `\.pantrixWindow` |
| 4. İki düzende de olan tek yerde | `AnyLayout`, değişen bir değer | İki dalda aynı içerik |
| 5. Kalacak olan üstte tutulur | Ekrandan gelen bir `@Binding` | Panelde `@State` |
| 6. Cevap saklanmaz | Her seferinde ortam | `onAppear`'da doldurulan `@State` |
| 7. Temanın ölçüleri | `layout(for:)`, `maxContentWidth()` | Elle yazılan sayılar |
| 8. Bölen kat yerinin üstü boş | `PantrixTwoPane`, `PantrixTabletopLayout` | İki yarılı `HStack` |
| 9. Kısa pencerede bar dizilmez | `isShort` | Her pencerede altta bir bar |
| 10. Kaldırma, taşı | Bar'ın menüsü | Bir eylemin çevresinde `if !window.isNarrow` |
| 11. Her yanın kendi güvenli alanı | Yalnızca zeminde `.ignoresSafeArea()` | İki yan için tek sayı |
| 12. Yazı boyutu da | `isAccessibilitySize` | Yalnızca sınıf |
:::

Her tür pencere için bir önizleme, bir ekranın hangi kuralı bozduğunu çabuk gösterir. Bir önizlemeye ve bir teste
pencerenin nasıl verildiği
[uyarlanabilir düzenler rehberinin 11. bölümündedir](/docs/guides/adaptive).

## 14. Bunu ne tutuyor {#verification}

Kütüphanenin hiçbir denetimi bir uygulamada bozulan kuralı bulmaz. `ResizeTests` 4. kuralın kütüphaneye düşen yanını
tutar: pencere bir telefonun genişliğinden 1700 puntoya gidip dönerken scaffold'larının, sayfalarının ve panellerinin
içindekiler hatırladıklarını korur. Destek paneli bunun dışındadır; 5. kural da bu yüzden vardır.

Demo'da Uyarlanabilir başlığının altındaki "Göster ve gizle" sayfasında 4. kuralın iki yoluyla da yazılmış bir sayaç,
"Tablo" sayfasında 3. kuraldaki gibi iki ayrı yerde duran tek bir bileşen vardır: `Demo/PantrixDemo/Samples/Adaptive`.
