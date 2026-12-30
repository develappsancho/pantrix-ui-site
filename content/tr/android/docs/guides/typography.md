---
title: Tipografi
description: Pantrix'in yazı ölçeği, yazıldığı yazı tipi ve dosyalarının yeri, stili verilmeyen yazının neyle yazıldığı ve metin alanlarına yazılan yazının boyu.
---

## 1. Ölçek {#the-scale}

`PantrixTypography` dokuz rol tutar. Boyutlar ve satır yükseklikleri sp iledir, sistemin yazı boyutuyla büyür.

:::table
| Rol | Boyut / satır | Ağırlık | İşi |
| :--- | :--- | :--- | :--- |
| `display` | 36 / 42 | Bold | Sayfanın başlığı |
| `headline` | 28 / 34 | Bold | Bir bölümün başlığı |
| `title` | 22 / 28 | SemiBold | Bir kartın, panelin, dialog'un başlığı |
| `callout` | 18 / 26 | Medium | Öne çıkan metin |
| `body` | 16 / 24 | Medium | Paragraf; metin alanına yazılan |
| `label` | 14 / 20 | Medium | Kontrol etiketi; **temel yazı** |
| `footnote` | 12 / 16 | Medium | Yardım metni, hata açıklaması |
| `caption` | 11 / 14 | Medium | Zaman damgası, sayaç |
| `code` | 14 / 20 | Medium, eş aralıklı | Kimlik, kod parçası |
:::

:::sketch typography
:::

## 2. Rolüyle anmak: `TypeRole` {#naming-it-by-its-role-typerole}

Bir bileşenin stili yazı tipi tutmaz, yalnız hangi rolde yazdığını söyler. Yazı tipi temanındır:

```kotlin
val style: TextStyle = PantrixTheme.typography[TypeRole.Body]
```

`TypeRole` her rol için bir değer taşır (`Display` … `Code`). Bir stilin `TypeRole?` alanı boş kalırsa preset'inki
geçerlidir.

## 3. Temel yazı: `LocalPantrixTextStyle` {#the-base-text-localpantrixtextstyle}

Stili verilmeyen yazının stili. `PantrixText`, `PantrixLink` ve `PantrixAutoText` `style` verilmediğinde bunu alır.

*   `PantrixTheme` onu ölçeğin `label`'ıyla başlatır. İç içe bir tema kendi ölçeğinin `label`'ıyla yeniden başlatır.
*   Bir bölüm kendi temel yazısını verir. Verdiği alanlar kazanır, vermedikleri çevresindekinde kalır:

```kotlin
ProvidePantrixTextStyle(PantrixTheme.typography.body) {
    PantrixText("Bu bölümdeki paragraflar body ile yazılır.")
    ProvidePantrixTextStyle(TextStyle(fontWeight = FontWeight.SemiBold)) {
        PantrixText("Yalnız kalınlık değişir, boyut body'nin kalır.")
    }
}
```

*   Açıkça verilen bir `style` temel yazının üstündedir.
*   Bir `PantrixTheme`'in dışında değer `TextStyle.Default`'tur.

### Compose foundation'ın `BasicText`'i bu değeri okumaz

`BasicText`'e stil verilmezse metin `TextStyle.Default` ile yazılır: sistemin yazı tipi, 14sp. Material'in
`LocalTextStyle`'ını da yalnız Material'in kendi bileşenleri okur. Uygulamanın kendi `BasicText`'i temel yazıyı kendisi
almalıdır:

```kotlin
BasicText(text = words, style = LocalPantrixTextStyle.current)
```

Kütüphanenin kendi içinde stilsiz bir `BasicText` yoktur: yazıların hepsi `PantrixText`'ten geçer.

## 4. Metin alanına yazılan yazının boyu {#the-size-of-what-is-typed-into-a-text-field}

Metin alanının stili hangi rolde yazdığını `textRole` ile söyler: `TextFieldStyle.textRole` ve
`FilledTextFieldStyle.textRole`. Android'de bu `Body`'dir, 16sp: telefonun klavyesi ve Android'in kendi alanları da öyle
yazar.

Bu rolle yazılanlar:
*   Yazılan yazı ve yer tutucu, bütün alan türlerinde: çerçeveli, dolu, gizli yazılı ve kendini boyutlayan alanlar.
*   Dolu alanın içerideki etiketi dinlenirken. Yukarı kalkınca `footnote` olur.
*   Select'in kutusu ve listesindeki arama alanı. Select'in "seçenekleri kadar geniş" ölçüsü de bununla yapılır.
*   Sayfalamanın sayfaya atlama alanı.

Kutunun üstündeki etiket (`label` rolü) ve yardım metni (`footnote`) değişmez.

### Material 3 ile karşılaştırma

:::table
| Parça | Material 3 | Pantrix |
| :--- | :--- | :--- |
| Yazılan yazı | `bodyLarge` (16/24, Regular) | `body` (16/24, Medium) |
| Yer tutucu | `bodyLarge` | yazılan yazıyla aynı |
| İçerideki etiket | dinlenirken `bodyLarge`, kalkınca `bodySmall` (12/16) | dinlenirken `body`, kalkınca `footnote` (12/16) |
| Yardım metni | `bodySmall` | `footnote` |
:::

Material 3'te bunlar `OutlinedTextFieldTokens.InputFont = BodyLarge` ile gelir; `MaterialTheme` de `LocalTextStyle`'a
`bodyLarge` verir. Pantrix'in `label`'ı Material 3'te `labelLarge`'a denk gelir (14/20, Medium), ama M3 onu düğme ve
sekme yazısında kullanır.

### Bütün uygulama için değiştirmek

```kotlin
PantrixTheme(
    styles = pantrixStyles(
        TextFieldStyle.override(TextFieldStyle(textRole = TypeRole.Label)),
        FilledTextFieldStyle.override(FilledTextFieldStyle(textRole = TypeRole.Label))
    )
) { App() }
```

Tek bir alan için `PantrixTextField(style = TextFieldStyle(textRole = TypeRole.Callout))` yeter.

## 5. Yazı tipi ve dosyaları {#the-typeface-and-its-files}

Pantrix ölçeğini Plus Jakarta Sans ile yazar; `ui/foundation` onu bir Android yazı tipi kaynağı olarak taşır,
`res/font/plus_jakarta_sans.ttf`, lisansıyla, SIL Open Font License, assets'inde
(`assets/licenses/plus_jakarta_sans_ofl.txt`). `code` sistemin eş aralıklı ailesiyle yazılır.

*   **Bir markanın yazı tipi** yazı tipi kaynaklarıdır, her biri dosyanın ağırlığı ve biçemiyle bir `PantrixFont`:

```kotlin
val Brand = PantrixTypeface(
    PantrixFont(R.font.brand_regular),
    PantrixFont(R.font.brand_bold, FontWeight.Bold)
)

PantrixTheme(typography = rememberPantrixTypography(Brand, codeTypeface = BrandMono)) { App() }
```

*   **Android bir yazı tipini istendiği yerde okur:** ilk kare yazı tipiyle yazılır, hiçbir metin önce yedek bir yüzle
    çizilmez.
*   **Değişken bir yazı tipi** tek dosyadır; çizileceği her ağırlık için bir kez verilir. Android eksenlerini API 26'dan
    itibaren çizer; API 24 ve 25'te `rememberPantrixFontFamily` dosyayı bir kez, normal ağırlığında kaydeder ve
    SemiBold ile daha kalın ağırlıkları Android kendisi kalınlaştırır.
*   **Yazı tipinde olmayan bir karakter,** Latin bir yüzde Arapça bir harf, sistemin yazı tipleriyle çizilir.

## 6. Türkçede "fi": noktası kalan i {#fi-in-turkish-the-i-that-keeps-its-dot}

Birçok yazı tipi, Plus Jakarta Sans da, yan yana gelen `f` ile `i`'yi tek bir harf olarak çizer ve o harfte i'nin
noktası yoktur. İngilizcede bu bir incelik; Türkçede ise noktasız ı başka bir harftir ve "grafik", "grafık" diye
okunur.

Yazı tipinin çoğu zaman bunun için bir kuralı vardır: metnin dili Türkçeyse nokta kalır. Ama bir metin dilini
söylemedikçe Android yazı tipine cihazın dilini söyler, temanınkini değil: dili İngilizce olan bir telefonda Türkçe
bir tema noktayı kaybederdi.

Pantrix'in teması bunu kendisi çözer. `locale`'i Türkçe, Azerbaycanca, Kırım Tatarcası, Gagavuzca, Kazakça ya da
Tatarca olan bir tema, ölçeğindeki her rolü iki harfi ayrı çizecek şekilde verir:

```kotlin
PantrixTheme(locale = PantrixLocale.Turkish) {
    PantrixText("Grafik") // i'nin noktası yerinde
}
```

*   **Kodun rolü hariçtir:** `code` bir dilde yazılmaz ve eş aralıklı bir yazı tipi bu iki harfi birleştirmez.
*   **Bir stilin kendi isteği kalır.** `fontFeatureSettings = "tnum"` verilen bir rol onu da, ayrı harfleri de ister;
    bitişik harflerini kendisi söyleyen (`"liga 1"`) bir role dokunulmaz.
*   **Başka dilde bir bölüm kendi dilinde yazılır:** Türkçe bir sayfanın içindeki
    `PantrixTheme(locale = PantrixLocale.English) { … }` bitişik harfi geri getirir.
*   **Uygulamanın kendi `TextStyle`'ı temadan geçmez.** Ölçekten türetilen (`PantrixTheme.typography.body.copy(…)`)
    ayarı taşır; sıfırdan yazılan kendisi ister, Pantrix kullanmayan bir Compose uygulamasında da böyledir:

```kotlin
TextStyle(fontFamily = brand, fontSize = 20.sp, fontFeatureSettings = "liga 0")
```

## 7. Tuzaklar {#pitfalls}

*   **Alanın boyu değişmez.** Kutunun yüksekliği en az yüksekliktir. Tek satırlı alan aynı boyda kalır; çok satırlı
    alanın satırları `body`'ninki kadar, 24sp'dir.
*   **Yazı tipinin lisansı onunla gider.** Bir markanın yazı tipini taşıyan uygulama lisansını da taşır, kütüphanenin
    assets'inde yaptığı gibi.
*   **Stil görünüştür, rol değil.** Başlık stiliyle yazılan metin TalkBack için başlık olmaz: `PantrixText`'in `role`
    parametresi söyler.

## 8. Dosyalar {#files}

:::table
| Dosya | İçinde |
| :--- | :--- |
| `ui/foundation/.../token/typography/PantrixTypography.kt` | Ölçek, `buildPantrixTypography`, `rememberPantrixTypography` |
| `ui/foundation/.../token/typography/PantrixTypeface.kt` | `PantrixTypeface`, `PantrixFont`, `rememberPantrixFontFamily` |
| `ui/foundation/.../token/typography/TypeRole.kt` | `TypeRole`, `PantrixTypography[role]` |
| `ui/foundation/.../token/typography/LettersApart.kt` | Bir dilde ölçeğin yazılışı: ayrı çizilen harfler |
| `ui/foundation/.../token/typography/PantrixTextStyle.kt` | `LocalPantrixTextStyle`, `ProvidePantrixTextStyle` |
| `ui/components/.../inputs/textfield/TextFieldStyle.kt` | `textRole` ve preset'i |
| `ui/components/.../inputs/filledtextfield/FilledTextFieldStyle.kt` | `textRole` ve preset'i |
| `app/.../samples/TypographySamples.kt` | Demo: "Bir bölümün temel yazısı" |
:::
