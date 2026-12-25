---
title: Sayı alanları
description: Bu rehber sayı yazılan bir alanı anlatır: iPhone'da ve iPad'de hangi klavyeyi ister, return tuşu olmayan bir klavyeden sayı nasıl gönderilir, alan neyi içeri alır, bir para tutarı nasıl yazılır, gösterilir ve okunur.
---

## 1. Sorun {#problem}

iOS'un sayılar için büyük rakamlı bir tuş takımı vardır ve üç şeyi uygulamaya bırakır:

- **iPhone'un sayı tuş takımında return tuşu yoktur.** On rakamı ve bir silme tuşu vardır. Sayısını gönderecek ya da
  sonraki alana geçecek bir alanın orada bunu yapacağı bir şey yoktur. `submitLabel` görünmez, `onSubmit` çalışmaz.
- **Klavye bir kural değildir.** iOS'un gösterdiğidir, alanın aldığı değil. Yapıştırmak, dikte ve bağlı bir klavye, sayı
  tuş takımı olan bir alana harf koyar.
- **Ondalık tuş takımında tek bir işaret vardır, o da bölgenindir.** Türkiye'ye ayarlı bir iPhone'da, uygulama hangi
  dilde olursa olsun virgüldür. Metin o zaman `12,5`'tir, `Double("12,5")` ise nil.

Bunların hiçbiri bir testte görünmez: orada metin alana klavyesiz konur.

:::sketch number-keyboard
:::

## 2. Klavyeyi istemek {#asking-for-the-keyboard}

`numberKeyboard(decimal:withReturnKey:)` bir alana yazılır; kütüphanenin alanına da SwiftUI'ın kendi alanına da:

:::table
| Çağrı | Klavye | Return tuşu |
| :--- | :--- | :--- |
| `.numberKeyboard()` | Sayı tuş takımı: yalnızca rakamlar | iPhone'da yok |
| `.numberKeyboard(decimal: true)` | Ondalık tuş takımı: rakamlar ve bölgenin işareti | iPhone'da yok |
| `.numberKeyboard(withReturnKey: true)` | Sayılar ve noktalama: rakamlarıyla açılan tam bir klavye | Var |
:::

- `withReturnKey` ile öteki parametre bir şey değiştirmez: o klavyede bütün işaretler vardır.
- Üçünde de otomatik düzeltme kapalıdır.
- Tarih ve saat alanları ile `PantrixPageJump` üçüncüsünü kendileri ister.

Hangisinin uyacağı alanın ne yaptığına bağlıdır. Bir formun ortasında duran, altında düğmesi olan alana tuş takımı
yakışır: tuşları daha büyüktür. Bitince bir şey yapan alanın return tuşuna ihtiyacı vardır.

## 3. Gönderilen bir sayı {#a-number-that-is-sent}

```swift
struct QuantityField: View {
    @State private var quantity = ""
    let onQuantity: (Int) -> Void

    var body: some View {
        PantrixTextField(
            text: $quantity,
            label: String(localized: "Adet"),
            maxLength: 4,
            showCharacterCount: false,
            inputTransformation: PantrixInputTransformation { digits(of: $0) },
            tagKey: "quantity"
        )
        .numberKeyboard(withReturnKey: true)
        .submitLabel(.done)
        .onSubmit { if let number = Int(quantity) { onQuantity(number) } }
    }
}

/// Bir metnin hangi yazıyla olursa olsun rakamları, `0`–`9` olarak.
func digits(of text: some StringProtocol) -> String {
    text.compactMap(\.wholeNumberValue).filter { $0 < 10 }.map(String.init).joined()
}
```

- **`submitLabel`** return tuşunun üstünde ne yazdığını, **`onSubmit`** ne yaptığını söyler. İkisi de SwiftUI'ındır.
- **Bir formda** son alana `form`'u ver: return tuşu o zaman formu gönderir. Ondan önceki alanlar odağı `onSubmit`'te
  taşır.
- **Tuş takımı kalacaksa** sayfada klavyeyi kapatmanın başka bir yolu olmalıdır: bir düğme, alanın dışına bir dokunuş ya
  da klavyenin üstünde bir çubuk. Bunlar [klavyeyi kapatma rehberindedir](/docs/guides/keyboard-dismissal).

## 4. Alanın içeri aldığı {#what-the-field-lets-in}

`inputTransformation` yazılan ya da yapıştırılan her değişikliği alana girmeden görür ve saklanacak metni verir.
Yukarıdaki `digits(of:)` rakam olmayanı dışarıda bırakır, her yazının rakamlarını da `0`–`9`'a çevirir.

İkinci yarısı önemlidir. Arapça bir iPhone'da sayı tuş takımı `٤٥` yazabilir; `Int("٤٥")` ise nil'dir. `isNumber` da bir
rakamı tanımaya yetmez: `½` ve `²` için de doğrudur. Rakamı `wholeNumberValue` verir.

`maxLength` dönüşümün geçirdiğini sayar ve onu aşan bir değişikliği bütünüyle geri çevirir.

## 5. Bir tutar {#an-amount}

Bir tutar aynı anda üç şeydir ve onları ayrı tutmak işi kolaylaştırır:

:::table
| | Türkçe | İngilizce | Arapça |
| :--- | :--- | :--- | :--- |
| Alanın tuttuğu | `1250000,5` | `1250000.5` | `1250000٫5` |
| Gösterdiği | `1.250.000,5` | `1,250,000.5` | `١٬٢٥٠٬٠٠٠٫٥` |
| Uygulamanın hesapladığı | `Decimal`, 1250000.5 | Aynısı | Aynısı |
:::

```swift
/// Kişinin yazdığı hâliyle, bir temanın dilinin işaretleriyle bir tutar.
struct AmountText {
    let strings: PantrixStrings

    /// Yazılandan alanın tuttuğu: rakamlar, dilin işareti ve ardından iki hane.
    func kept(_ typed: String) -> String {
        let marks = ".,\u{066B}"
        let parts = typed.split(omittingEmptySubsequences: false) { marks.contains($0) }.map { digits(of: $0) }
        // İki işaretin arasında üç rakam durur: son işaretten öncekiler yalnızca binlikleri ayırır.
        let isGrouped = parts.dropFirst().dropLast().allSatisfy { $0.count == 3 }
        let isOwnMark = typed.filter(marks.contains) == strings.decimalSeparator
        let last = parts[parts.count - 1]
        guard parts.count > 1, !isGrouped || isOwnMark || last.count < 3 else {
            return String(parts.joined().prefix(12))
        }
        let whole = isGrouped ? parts.dropLast().joined() : parts[0]
        let fraction = isGrouped ? last : parts[1]
        return whole.prefix(12) + strings.decimalSeparator + fraction.prefix(2)
    }

    /// Alanın gösterdiği: binlikleri ayrılmış, dilin rakamlarıyla.
    func shown(_ kept: String) -> String {
        let parts = kept.split(separator: strings.decimalSeparator, omittingEmptySubsequences: false)
        let written = parts.map { $0.compactMap(\.wholeNumberValue).map(strings.number) }
        let whole = written[0].enumerated().map { place, digit in
            let startsAGroup = place > 0 && (written[0].count - place).isMultiple(of: 3)
            return (startsAGroup ? strings.groupSeparator : "") + digit
        }
        return whole.joined() + written.dropFirst().map { strings.decimalSeparator + $0.joined() }.joined()
    }

    /// Hesaplanacak tutar, henüz yoksa nil.
    func value(_ kept: String) -> Decimal? {
        let plain = kept.replacing(strings.decimalSeparator, with: ".")
        return digits(of: kept).isEmpty ? nil : Decimal(string: plain, locale: Locale(identifier: "en_US_POSIX"))
    }
}
```

`kept` virgülü de noktayı da alır, çünkü tuş takımı bölgesininkini yazar. Ardında en çok iki rakam olan bir işaret,
hangisi olursa olsun tutarınkidir. Türkçe bir formda yazılan `12.5` böylece `12,5` olur; nereden yapıştırılırsa
yapıştırılsın `1.250,50` ile `1,250.50` aynı tutardır. Ardında üç rakam olan tek bir işareti dil okur: `1.250` Türkçede
1250, İngilizcede 1,25'tir.

Üçünü alan bir araya getirir:

```swift
struct TransferAmount: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var amount = ""

    var body: some View {
        let text = AmountText(strings: theme.strings)
        PantrixAutoResizeTextField(
            text: $amount,
            label: String(localized: "Tutar"),
            placeholder: theme.strings.number(0),
            textStyle: theme.typography.headline,
            inputTransformation: PantrixInputTransformation { text.kept($0) },
            outputTransformation: PantrixOutputTransformation { text.shown($0) },
            tagKey: "amount",
            trailingIcon: { PantrixText("TL") }
        )
        .numberKeyboard(decimal: true)
        PantrixButton(String(localized: "Gönder"), tagKey: "send") { send(text.value(amount)) }
            .disabled(text.value(amount) == nil)
    }
}
```

- **Yalnızca gösterilen, metinde yoktur.** Bir `outputTransformation` metnin karakterlerinin arasına başkalarını
  koyabilir, metin imleci onların üstünden geçer. `amount`'ta binlik işaretleri yoktur.
- **`PantrixAutoResizeTextField`** tutarı uzadıkça küçültür, böylece hepsi görünür. `PantrixTextField` de aynı
  parametreleri alır.
- **Tutarı kullanıldığı yerde oku**, düğmenin yaptığı gibi. Metnin yanında tutulan bir sayının her tuşta onu izlemesi
  gerekirdi.

## 6. Rakam yazılan öteki alanlar {#other-fields-of-digits}

:::table
| Yazılan | Klavye | Yanında |
| :--- | :--- | :--- |
| Bir PIN | `PantrixSecureTextField` üstünde `.numberKeyboard()` | `maxLength` |
| Mesajla gelen bir kod | `.numberKeyboard()` | `.textContentType(.oneTimeCode)`: kodu iOS önerir |
| Bir telefon numarası | `.keyboardType(.phonePad)` | `.textContentType(.telephoneNumber)`. Bu tuş takımının da return tuşu yoktur |
| Bir kart numarası | `.numberKeyboard()` | Dörtlü grupları ayıran bir `outputTransformation` |
| Bir gün, bir saat | Tarih ya da saat alanı | Bir şey gerekmez: [tarih ve saat](/docs/guides/date-time) |
:::

Bir telefon numarası, bir kod ve bir kart numarası sayı değil metindir: baştaki sıfır onların parçası olduğu için
`String` olarak tut. Sağdan yazılan bir dilde bir yön işaretine de ihtiyaçları vardır:
[metnin sırası](/docs/guides/text-order).

## 7. iPad ve bağlı bir klavye {#an-ipad-and-an-attached-keyboard}

- **iPad sayı tuş takımını kendi bildiği gibi gösterir**: sayfanın üstünde yüzen küçük bir tuş takımı olarak ya da
  rakamlarıyla açılan bütün klavye olarak. Return tuşunun olup olmadığı bunlardan hangisi olduğuna bağlıdır. Hiçbir şeyi
  onun boyuna göre yerleştirme; alana bu tuş gerekiyorsa `withReturnKey: true` ile iste.
- **Bağlı bir klavyeyle hiç tuş takımı yoktur**, bütün harfler oradadır. Onları 4. bölümdeki dönüşüm dışarıda bırakır.
  Return, istenen klavye türü ne olursa olsun `onSubmit`'i çalıştırır.

## 8. Kütüphanenin yapmadıkları {#limits toc="8. Yapmadıkları"}

- Harfleri kendiliğinden dışarıda bırakmaz. `numberKeyboard` bir klavye ister, o kadar.
- Bir metinden sayı okumaz. Yukarıdaki `AmountText` uygulamanındır.
- Sayı tuş takımının üstüne bir "Bitti" çubuğu koymaz. Bunun için SwiftUI'ın `ToolbarItemGroup(placement: .keyboard)`'ı
  vardır.
- Artı ve eksi düğmesi olan bir alanı yoktur.

## 9. Tuzaklar {#pitfalls}

- **Sayı tuş takımında `onSubmit`.** Derlenir, ama iPhone'da onu çalıştıran bir şey yoktur. `withReturnKey: true` iste.
- **Yapıştırılan bir tutar için `Decimal(string:locale:)`.** Okuyamadığı ilk karakterde durur ve o âna kadarkini verir:
  Türkçede `1.250,50` 1 olarak çıkar. Ona `value`'nun yaptığı gibi noktası olan, binlik işareti olmayan bir metin ver.
- **Başka bir dilden kalan işaret.** `amount` yazıldığı dilin işaretini tutar. Ekranda yarım yazılmış bir tutar varken
  dil değişiyorsa onu yeniden `kept`'ten geçir.
- **`.numberKeyboard()`'dan sonra `.keyboardType`.** İkisi de aynı değeri koyar; alana yakın olan geçerlidir.
- **Bir eksi.** Sayı ve ondalık tuş takımlarında yoktur. Sıfırın altında olabilecek bir sayı için `withReturnKey: true`
  iste ve dönüşümde eksiye izin ver.

## 10. Test etmek {#testing}

Bir test klavyeyi görmez. Görebileceği, kuraldır; `AmountText` bu yüzden alandaki bir closure değil, kendi başına bir
türdür:

```swift
@Test func `an amount is kept in the language's mark, however it was typed`() {
    let turkish = AmountText(strings: .turkish)
    for typed in ["1250,50", "1250.50", "1.250,50", "1,250.50", "١٢٥٠٫٥٠"] {
        #expect(turkish.kept(typed) == "1250,50")
    }
    #expect(turkish.kept("1.250") == "1250", "Türkçede nokta binlikleri ayırır")
    #expect(turkish.shown("1250000,5") == "1.250.000,5")
    #expect(turkish.value("1250,5") == Decimal(string: "1250.5"))
}
```

Sayı alan her alanı bir kez bir iPhone'da, simülatörün ekran klavyesi açıkken aç (I/O, Keyboard, Toggle Software
Keyboard). Return tuşunun orada olduğu ve işini yaptığı yalnızca böyle görülür.

## 11. Bunları tutan {#verification}

- `InteractionTests`: her çağrının hangi klavyeyi istediği.
- `FieldEditTests` ve `TextFieldTests`: bir dönüşümün yazılan ve yapıştırılan metne ne yaptığı, imlecin nereye gittiği.
- `DateFieldTests`: üçüncü klavyeyi isteyen alanlara yazmak ve yapıştırmak.

Demo'da "Text Field" sayfasındaki "Sayı alanı ve return tuşu" ile "Auto Resize Text Field" sayfasındaki "Büyük yazılan
bir tutar".
