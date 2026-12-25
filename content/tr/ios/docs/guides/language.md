---
title: Diller ve sözler
description: Bu rehber kütüphaneyi kullanan bir uygulamanın dilini anlatır: bileşenlerin kendiliğinden ne söylediğini, temanın bunu hangi dilde söyleyeceğini nasıl seçtiğini, bir uygulamanın cihazınkinden başka bir dili nasıl sunduğunu, bir dilin nasıl eklendiğini ve bir sözün nasıl değiştirildiğini, sağdan yazılan bir dilin ne istediğini. Uygulamanın kendi metinlerinin buna nasıl ayak uydurduğunu da söyler.
---

## 1. Sorun {#problem}

Bir ekranın metinleri üç yerden gelir ve her biri dilini kendi yoluyla bulur:

:::table
| Kimin metni | Örnek | Dili nereden gelir |
| :--- | :--- | :--- |
| Kütüphanenin | "Kapat", "Yükleniyor", "Sayfa 3 / 10", VoiceOver'ın duyduğu | Temanın `locale`'i |
| Uygulamanın | "Siparişi gönder" | iOS'un uygulamayı başlattığı dil |
| Sistemin | Paylaşma sayfası, bildirim izni sorusu | iOS'un uygulamayı başlattığı dil |
:::

Uygulama, iOS'un onu başlattığı dili konuştukça üçü kendiliğinden anlaşır. İki durumda ayrılırlar: uygulama kişiye dili
kendi ekranında seçtirdiğinde ve üçünden birinin, ötekilerin konuştuğu dilde sözü olmadığında.

:::sketch language
:::

## 2. Kütüphanenin söyledikleri ve dilleri {#what-the-library-says-and-in-which-languages}

Bileşenler uygulamanın bir metninin olamayacağı yerde konuşur: ikondan ibaret bir düğmenin adı, ekran okuyucuya söylenen
bir durum, bir takvimin ayları, tamamlanmamış bir tarihin mesajı. Bu sözler bir `PantrixStrings`'tir, iki yüzden
fazladırlar. Uygulamanın kendisinin adlandırdığı her şey, bir etiket, bir başlık, bir hata, bir parametredir ve hiçbir
zaman bunlardan biri değildir.

**İngilizce, Türkçe ve Arapça** kütüphaneyle gelir. Başka her dilde bileşenler, uygulama onlara bir paket verene kadar
İngilizce konuşur: 5. bölüm.

Sözler bir String Catalog'da değil, Swift'te yazılıdır. Uygulamaya dil eklemezler; bir önizlemede, bir testte ve bir
cihazda aynıdırlar.

Bir görünüm çevresindeki temanın sözlerini ve dilini okur:

```swift
struct SaveBar: View {
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        PantrixText(theme.locale.language)                 // tr
        PantrixText(theme.strings.close)                   // Kapat
        PantrixText(theme.strings.pageOf(3, count: 10))    // Sayfa 3 / 10
        PantrixText(theme.strings.list(["Ada", "Grace"]))  // Ada ve Grace
    }
}
```

## 3. Temanın seçimi {#how-the-theme-chooses}

`PantrixTheme` bunlardan var olan ilkini alır:

1. Kendisine verilen `locale`. 2. Çevresindeki temanın dili. 3. SwiftUI'ın ortamındaki `locale`; bu, iOS'un uygulama
için seçtiği dildir, kişinin bölgesiyle birlikte.

Kendi seçimini sunmayan bir uygulama bu yüzden temaya bir şey vermez. iOS, uygulamanın dilleri arasından kişinin
Ayarlar'daki sırasına göre seçer. İki ya da daha çok dili olan bir uygulama için Ayarlar ona özel bir dil sunabilir;
uygulama o zaman o dilde başlar.

**Bir uygulamanın dilleri projesindekilerdir.** Türkçe bir iPhone'da, projesinde yalnızca İngilizce olan uygulama
İngilizce çalışır, bileşenler de onunla birlikte İngilizce konuşur. Projenin Localizations bölümüne, uygulamanın
metinleriyle birlikte Türkçeyi ekle; ikisi de Türkçe olur.

`PantrixLocale` temanın bir dilden tuttuğudur: etiketi, satırlarının başladığı kenar ve haftasının başladığı gün.

```swift
PantrixLocale("tr-TR")                              // soldan sağa, hafta Pazartesi başlar
PantrixLocale("ar-EG")                              // sağdan sola, hafta Cumartesi başlar
PantrixLocale("en-GB", firstDayOfWeek: 1)           // İngilizce, hafta Pazartesi başlar
PantrixLocale("en", layoutDirection: .rightToLeft)  // aynalanmış bir ekrana bakmak için
```

- Haftanın ilk günü yalnızca dile bakar; Türkçe ve Arapça dışında her dilde Pazar'dır. Almanca ya da Britanya
  İngilizcesi için `firstDayOfWeek` ver.
- Bölge bir tarih alanı için önemlidir: `en-GB` ile `en-US`'i ayrı sıralarla yazar.
- Bütün etiketi değil `locale.language`'ı, `tr`'yi karşılaştır. Sistemden gelen etiketin içinde yazısı ve bölgesi de
  vardır, `tr-Latn-TR`.

## 4. Uygulamanın içinde seçilen bir dil {#a-language-chosen-in-the-app}

Yettiği yerde en iyisi iOS'un kendi yoludur: Ayarlar'da uygulamanın bir sayfası, onda da dili vardır. iOS uygulamayı
seçilen dilde yeniden başlatır ve üç metin de aynı dili konuşur. O sayfayı `UIApplication.openSettingsURLString` açar.

Uygulamanın kendi ekranındaki bir seçim için, SwiftUI'ın `locale`'ini en dıştaki temanın çevresine koy. Onu hem tema
okur hem SwiftUI'ın kendi metinleri ve biçimleri:

```swift
struct ShopTheme<Content: View>: View {
    /// Uygulamada seçilen dil, `tr` ya da `en-GB`; cihazınki için boş.
    @AppStorage("language") private var chosen = ""
    @Environment(\.locale) private var deviceLocale
    @ViewBuilder let content: Content

    var body: some View {
        PantrixTheme { content }
            .environment(\.locale, chosen.isEmpty ? deviceLocale : Locale(identifier: chosen))
    }
}
```

Bileşenler, uygulama yeniden başlatılmadan hemen değişir. Uygulamanın kendi metinleri bir şey daha ister.
`String(localized: "Kaydet")`, ortam ne derse desin, uygulamanın başlatıldığı dili okur. Bir `LocalizedStringResource`'a
ise başka bir dil söylenebilir:

```swift
extension PantrixThemeValues {
    /// Uygulamanın bir metni, temanın dilinde.
    func text(_ resource: LocalizedStringResource) -> String {
        var resource = resource
        resource.locale = Locale(identifier: locale.languageTag)
        return String(localized: resource)
    }
}

struct SaveButton: View {
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        PantrixButton(theme.text("Kaydet"), tagKey: "save") { save() }
    }
}
```

Metinlerini böyle okuyan bir görünüm temayı okuduğu için dil değişince yeniden çizilir. Kendi seçimini sunmayan bir
uygulamada `String(localized:)` doğrudur ve daha kısadır; bu rehberin gerisi onu yazar.

Sistemin çizdiği, uygulamanın başlatıldığı dilde kalır: paylaşma sayfası, dosya seçici, bir iznin sorusu.

## 5. Uygulamanın kendi dili ve değiştirilen bir söz {#a-language-of-the-app-s-own-and-a-word-changed}

Paket, başka bir paketin kopyasıdır ve elindeki sözleri onunkilerin yerine koyar. Vermediği söz, kopyalandığı paketteki
gibi söylenir:

```swift
extension PantrixStrings {
    static let german = english.copy { words in
        words.close = "Schließen"
        words.loading = "Wird geladen"
        words.pageOfTemplate = "Seite {page} von {count}"
        words.decimalSeparator = ","
        words.groupSeparator = "."
    }

    /// Uygulamanın bir dildeki sözleri.
    static func ofTheApp(in locale: PantrixLocale) -> PantrixStrings {
        switch locale.language {
        case "de": german
        case "tr": turkish.copy { $0.close = "Bitti" }
        default: forLocale(locale)
        }
    }
}

struct AppTheme<Content: View>: View {
    @Environment(\.locale) private var locale
    @ViewBuilder let content: Content

    var body: some View {
        let language = PantrixLocale(locale)
        PantrixTheme(locale: language, strings: .ofTheApp(in: language)) { content }
    }
}
```

- **Bir kalıbın süslü ayraç içinde yerleri vardır**, `{page}`. Onsuz olamayacağı bir yeri eksik olan kalıp, uygulamayı
  paketin kurulduğu yerde durdurur.
- **Sayılar ve tarihler de paketin parçasıdır**: işaretler, rakamlar, ayların adları ve bir tarihin sırası. İşaretleri
  [sayı biçimi rehberi](/docs/guides/number-format) sayar.
- **Zamanın kalıpları değil deyişleri vardır**, çünkü bir dil kendi dilbilgisiyle sayar. `timeWords`, uygulamanın
  `PantrixTimeWords` olan bir türünü alır: `last(15, .minutes)` gibi on bir deyiş.
- **Kütüphanenin yeni bir sürümü yeni bir söz getirebilir.** Paket derlenmeyi sürdürür ve onu İngilizce söyler. 10.
  bölümdeki test onu bulur.
- **Sözü olmayan bir dili tanılama söyler.** Tanılama açıkken, kütüphanenin paketi olmayan bir dildeki ve ona paket
  verilmemiş bir tema bir kez bildirilir.

`strings`'i yukarıdaki gibi `locale` ile birlikte ver. Yalnızca paket verilen bir tema onu her dilde tutar.

## 6. Uygulamanın kendi metinleri {#the-app-s-own-texts}

Bir bileşen `String` alır; uygulama bu yüzden SwiftUI'ın bir anahtar alacağı yerde `String(localized:)` yazar:

```swift
PantrixButton(String(localized: "Gönder", comment: "Bir siparişi gönderen düğme"), tagKey: "send") { send() }
```

Xcode bunları derlerken uygulamanın String Catalog'una toplar, çevirecek kişi için yazılan notla birlikte.

- **Bir pakette** paketin bundle'ını söyle: `String(localized: "Gönder", bundle: .module)`. Yoksa metin uygulamada
  aranır.
- **`tagKey` bir metin değildir.** Her dilde aynı kalır; bir test düğmeyi hepsinde onunla bulur.
- **`String(localized:locale:)` dili seçmez.** Oradaki `locale` metindeki sayıları yazar, sözler uygulamanın çalıştığı
  dilde kalır.

### Çoğullar

Bir sayısı olan cümle tek bir metindir, biçimleri kataloğun işidir. Sayıyı sayı olarak ver:

```swift
PantrixText(String(localized: "\(orders.count) sipariş"))
```

String Catalog'da onun için "Vary by Plural"ı seç. İngilizcenin o zaman iki, Türkçenin bir, Arapçanın altı biçimi olur.
Önceden metne çevrilmiş bir sayı, `\(theme.strings.number(count))`, katalog için bir metindir ve hiçbir şeyi
değiştirmez.

Kütüphanenin kendi cümleleri, içlerinde hiçbir ad sayıya uymak zorunda kalmayacak biçimde yazılmıştır: "Öğe sayısı: 3",
"3 seçili". Yalnızca `timeWords`'ün deyişleri sayar.

## 7. Sağdan yazılan bir dil {#a-language-written-from-the-right}

Tema içeriğini diline göre yerleştirir: Arapça, İbranice, Farsça, Urduca, Peştuca, Sindhi, Uygurca ve Yidiş sağdan
başlar. SwiftUI'ın `layoutDirection`'ını tema koyar; `leading` ve `trailing` ile yazılan böylece kendiliğinden döner.

- **Bir yön gösteren ikonlar** döner, geri düğmesinin oku gibi; ötekiler dönmez. Uygulamanın kendi ikonu bunu söyler:
  `PantrixVector("next", isMirrored: true, lines: …)`. Bir resim için SwiftUI'ın
  `flipsForRightToLeftLayoutDirection(true)`'su vardır.
- **Her dilde aynı olan yerinde kalır**: kod satırları, bir saatin rakamları, bir ilerleme halkasının dolduğu yön.
- **Soldan ölçülen dönmez**: bir `offset(x:)`, bir sürüklemenin `translation.width`'i. Orada
  `@Environment(\.layoutDirection)`'ı oku.
- **Uygulamanın kendi `Shape`'i döner.** Dönmemesi gereken, örneğin bir onay işareti, bunu `.fixed` olan
  `layoutDirectionBehavior`'ıyla söyler.
- **Bir satırda iki yönden de metin**, Arapça bir cümledeki telefon numarası gibi, ayrı bir özen ister:
  [metnin sırası](/docs/guides/text-order).

Bir sayfanın başka dildeki bir bölümü temanın içinde bir temadır: `PantrixTheme(locale: .arabic) { … }`. Sözleri ve yönü
o dilindir, markanın görünüşü sürer.

## 8. Arama, sıralama ve büyük harf {#searching-sorting-and-capitals}

Bunlar da dilindir. Türkçede `I`'nın küçüğü `ı`'dır, `ç` de `c` ile `d`'nin arasında durur:

```swift
let found = cities.filter { theme.locale.contains($0, query) }
let sorted = cities.sorted(by: theme.locale.areInOrder)
let initial = name.prefix(1).uppercased(with: Locale(identifier: theme.locale.languageTag))
```

Seçim listesi, komut paleti, ağaçlar ve JSON görünümü kendiliğinden böyle arar. Bir tablo satırlarını ekranın
karşılaştırıcılarıyla dizer: listelerin sıralanması [metnin sırası](/docs/guides/text-order) rehberindedir.

## 9. Tuzaklar {#pitfalls}

- **Bileşenler Türkçe bir iPhone'da İngilizce konuşuyor.** Projede Türkçe yoktur: 3. bölüm.
- **Ekranın yarısı bir dilde, yarısı ötekinde.** Temaya bir dil verilmiş, uygulamanın metinleri `String(localized:)` ile
  okunmuştur: 4. bölüm.
- **Bölgesiz seçilen bir dil.** Tek başına `en` bir tarih alanını Amerika'nın sırasıyla yazar. `en-GB` sun ya da dilin
  ardına cihazın bölgesini koy.
- **Xcode'un sağdan sola sözde dili bir temanın içeriğini aynalamaz.** Temanın dili hâlâ İngilizcedir ve yerleşimi ona
  göredir. `PantrixLocale("en", layoutDirection: .rightToLeft)` kullan.
- **Parçalardan kurulan bir cümle.** `String(localized: "Sil") + " " + name` her dilde aynı sırayı dayatır. İçinde yeri
  olan tek bir metin yaz.
- **Dili verilmeyen `uppercased()`.** Türkçe bir `i`'den `I` yapar.
- **Söz arayan bir test.** Bir sonraki dilde başarısız olur. Etiketi ara.

## 10. Test etmek {#testing}

`PantrixTestTheme(locale: .turkish)` bir ekranı kütüphanenin Türkçe sözleriyle çizer; metinleri `theme.text` ile
okunuyorsa onlar da Türkçedir. `String(localized:)` ile okunan metinler orada simülatörün dilindedir. Bir UI testi
uygulamayı, Ayarlar'ın yapacağı gibi, bir dilde başlatır:
`app.launchArguments += ["-AppleLanguages", "(tr)", "-AppleLocale", "tr_TR"]`.

Bu test, uygulamanın kendi paketinin İngilizce bıraktığı sözleri bulur:

```swift
@Test func `the German pack says everything in German`() {
    let english = Mirror(reflecting: PantrixStrings.english.words).children
    let german = Mirror(reflecting: PantrixStrings.german.words).children
    let left = zip(english, german).compactMap { one, other in
        "\(one.value)" == "\(other.value)" ? one.label : nil
    }
    // Almancanın İngilizce gibi yazdıkları.
    let alike: Set = ["digits", "minusSign", "listSeparator", "namedTemplate", "valueRangeTemplate"]
    #expect(Set(left).subtracting(alike).isEmpty, "\(left)")
}
```

Bir ekrana bir kez sözleri uzun bir dilde, Almanca ya da Türkçe, bir kez sağdan, bir kez de büyük bir yazı boyutunda
bak. İlk kesilenler İngilizcede sığan sözlerdir.

## 11. Bunları tutan {#verification}

- `LanguageTests`: üç paketin her sözü Compose Multiplatform kütüphanesininkinin yanında, cümleler, tarihler ve
  listeler, alfabenin sırası, arama.
- `TimeWordsTests`: zamanın üç dildeki deyişleri, aralarında Arapçanın sayıya göre biçimleri.
- `ThemeTests`: bir temanın dili, sözleri ve yönü, bir de temanın içindeki bir tema.
- `DatePickerTests`: seçiciler Arapçada, sağdan.
- `DrawingTests`: hangi ikonların döndüğü.

Demo'da "Dil ve sözler" sayfasında paketler, uygulamanın kendi Almanca paketi, zamanın sözleri ve arama vardır. Demo'nun
ayarları dilini ve yönünü hemen değiştirir; "İç içe tema"da bir sayfanın Arapça bir bölümü vardır.
