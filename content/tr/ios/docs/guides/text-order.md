---
title: Metnin sırası
description: Bu rehber iki sırayı anlatır. İlki bir satırın içindeki sıradır; sağdan yazılan bir metnin içinde soldan yazılan bir metin vardır: Arapçada ya da İbranicede bir telefon numarası, bir kod, bir dosyanın adı. İkincisi bir listenin, dilinin alfabesine göre sırasıdır. Kütüphanenin kendiliğinden ne yaptığını ve uygulamaya ne kaldığını söyler.
---

## 1. Bir satırdaki sorun {#the-problem-on-a-line}

Bir telefon numarası her testte ve İngilizce bir ekranda doğru görünür. Arapça bir ekranda grupları yer değiştirir ve
başka bir numara olur:

:::table
| Metin | Sağdan yazılan bir satırdaki görünüşü |
| :--- | :--- |
| `+90 532 123 45 67` | `67 45 123 532 90+` |
| `1042-A` | `A-1042` |
| `2026 report.pdf` | `report.pdf 2026` |
| `C++` | `++C` |
| `-5` | `5-` |
| `https://example.com/` | `/https://example.com` |
| `2026-10-18`, Arapça bir sözden sonra | `18-10-2026` |
:::

Metnin kendisi değişmez. Karakterleri Unicode'un kurallarıyla başka bir sırada çizilir; ne yazı tipinde ne yerleşimde
bir yanlış vardır.

Tersi de olur. İngilizce bir ekranda, Arapça bir adla `"\(name): \(count)"` sayıyı adın soluna çizer.

:::sketch text-order
:::

## 2. Bir satır nasıl sıraya konur {#how-a-line-is-put-in-order}

- **Bir harfin yönü vardır.** Latin harfleri sağa, Arap ve İbrani harfleri sola doğru gider. Yan yana duran aynı yönlü
  harfler bir dizidir ve hiç ayrılmaz.
- **Bir satırın yönü vardır.** Diziler onun içinde yerleştirilir: Arapça bir ekranda sağdan başlayarak.
- **Bir rakam taraf tutar.** Bir sayının rakamları her dilde sağa doğru gider. Sayının nerede duracağını önündeki
  harfler ya da satır belirler.
- **Bir boşluğun ve bir işaretin yönü yoktur.** İki yanındakilere uyarlar, uyacak bir şey yoksa satıra.

`+90 532 123 45 67`'de harf yoktur. Sağdan yazılan bir satırda bu yüzden tek bir şey değil, aralarında boşluklar olan ve
sağdan dizilen beş sayıdır. `A-1042` gerisini bir arada tutan bir harfle başlar ve olduğu gibi kalır. Bir e-posta
adresi, bir IBAN, `18/10/2026` ve `14:05` de öyle.

Unicode'un buna bir çaresi vardır: kimsenin görmediği, bir metin parçasını ayrı tutan işaretler. İçerideki kendi başına
sıraya konur, çevresindeki satır onu tek bir şey sayar.

```swift
extension String {
    /// Bu metin, soldan yazılan tek bir parça olarak: bir telefon numarası, bir kod, bir adres.
    var leftToRight: String { "\u{2066}\(self)\u{2069}" }

    /// Bu metin, kendi ilk harfinin yönünde tek bir parça olarak: birinin yazdığı bir ad, bir dosyanın adı.
    var isolated: String { "\u{2068}\(self)\u{2069}" }
}
```

`leftToRight` bütün dünyada tek bir yönü olan içindir. `isolated` kişinin, uygulamanın bilmediği bir dilde yazdığı
içindir.

## 3. Zaten yapılanlar {#what-is-done-already}

Foundation'ın yaptığı:

- **Yerelleştirilmiş bir cümleye konan metin ayrı tutulur.** `String(localized: "\(phone) numarasını ara")`, gerektiği
  yerde `phone`'un çevresine işaretleri koyar. Bir `LocalizedStringResource` için de öyledir. `String(format:)`, `+` ve
  `String(localized:)`'sız `"\(name): \(phone)"` için öyle değildir.

Kütüphanenin yaptığı:

- **`PantrixText`**, iOS 26'dan başlayarak, ilk harfi ne olursa olsun **ekranın yönünde yazar**. Arapça bir listede
  Latin harfli bir ad sağdan, ötekilerin altından başlar. iOS 26'dan önce bir metin, SwiftUI'ın `Text`'i gibi, kendi ilk
  harfine uyar.
- **Alanlar ekranın kenarından başlar**, iOS 26'dan başlayarak: Arapça bir formdaki e-posta adresi sağda, etiketinin
  altında durur. iOS 26'dan önce rakamlar ve Latin harfleri, sistemin kendi alanlarındaki gibi, alanın solundan başlar.
- **Sayıların işaretleri pakettedir.** Arapça eksi ve yüzde, onları rakamların yanındaki yerlerinde tutan bir işaret
  taşır.
- **Bir saat soldan gider.** Saat seçicinin kolonları her dilde saat, dakika diye durur; yalnızca günün yarısı taraf
  değiştirir.
- **Kod soldan gider.** Kod bloğu, kod düzenleyici, JSON görünümü ve karşılaştırma satırlarını her ekranda böyle tutar.
- **Bir grafik etiketlerini ekranın yönünde yazar**, ekranda da ürettiği dosyalarda da.

Kütüphane hiçbir şeyi kendiliğinden ayrı tutmaz. Bir telefon numarasını bir cümleden ayırt edemez.

## 4. Uygulamanın yaptığı {#what-the-app-does}

Geriye üç yer kalır: tek başına duran bir metin, `String(localized:)` olmadan kurulan bir metin ve bir bileşene verilen
bir ad.

```swift
struct OrderRow: View {
    let order: Order
    @Environment(\.pantrixTheme) private var theme

    var body: some View {
        let strings = theme.strings
        PantrixText(order.phone.leftToRight)
        PantrixText(order.code.leftToRight)
        PantrixText(strings.named(order.customer.isolated, strings.number(order.items)))
        PantrixText(strings.list(order.people.map(\.isolated)))
        PantrixFileItem(name: order.invoice.isolated, size: order.invoiceSize)
    }
}
```

- **Tek başına duran metin** unutulandır, çünkü çevresinde bir şey yokmuş gibi görünür. Çevresinde ekran vardır.
- **Kütüphanenin bir cümlesindeki ad**, `named`, `list`, `remove` ve ötekilerde, verildiği gibi konur. Bir grafiğin
  serisinin ve bir dilimin adı da öyle.
- **Bir kişiden gelen her şey `isolated`'dan geçer**: adlar, başlıklar, dosya adları; İngilizce bir ekranda da.
- **Bir tabloda** işaretler kolonun yazdığına konur, `{ $0.phone.leftToRight }`. Değerin kendisini sırala ve ara.
- **Bir aralığa dokunulmaz.** `09:00 – 18:00` Arapça bir satırda `18:00 – 09:00` çizilir ve bu doğrudur: okuyan sağdan
  başlar. Gereken yerde uçlarını ayrı ayrı tut, bütününü değil.

Bir bölümün bütününü soldan yazmak için, örneğin düğmeleriyle bir lisans anahtarını, metni değil bölümü çevir:
`.environment(\.layoutDirection, .leftToRight)`. Onun başlangıç kenarı o zaman soldur.

## 5. Telefon numarası ya da kod için bir alan {#a-field-for-a-phone-number-or-a-code}

Alan rakamları tutar, `outputTransformation`'ıyla da gruplar hâlinde gösterir. İlk rakamın önündeki tek bir işaret,
U+200E, satırın yönü ne olursa olsun grupları soldan giden tek bir dizi yapar:

```swift
struct PhoneField: View {
    @State private var phone = ""

    var body: some View {
        PantrixTextField(
            text: $phone,
            label: String(localized: "Telefon numarası"),
            maxLength: 10,
            showCharacterCount: false,
            inputTransformation: PantrixInputTransformation { digits(of: $0) },
            outputTransformation: PantrixOutputTransformation { inGroups($0) },
            tagKey: "phone"
        )
        .keyboardType(.phonePad)
        .textContentType(.telephoneNumber)
    }

    /// `5321234567`'yi `532 123 45 67` olarak yazar.
    private func inGroups(_ number: String) -> String {
        guard !number.isEmpty else { return number }
        return "\u{200E}" + number.enumerated().map { ([3, 6, 8].contains($0) ? " " : "") + String($1) }.joined()
    }
}
```

`digits(of:)` [sayı klavyesi rehberindekidir](/docs/guides/number-keyboard). İşaret yalnızca gösterilir, `phone`'un parçası
değildir. Bir kart numarası ve rakamlardan oluşan bir kod da aynısını alır. Bir e-posta adresi ve harfle başlayan bir
kod hiçbir şey istemez.

## 6. İbranice için bir paket {#a-pack-for-hebrew}

Uygulamanın yaptığı bir paket, eksisi düz bir `-` olan İngilizce paketin kopyasıdır. Sağdan yazılan bir satırda o eksi
sayının arkasına düşer. Eksiye, İbranicenin dil verisindeki gibi, bir işaret ver:

```swift
extension PantrixStrings {
    static let hebrew = english.copy { words in
        words.minusSign = "\u{200E}-"
        words.close = "סגירה"
    }
}
```

Bir rakamdan sonraki yüzde işareti İbranicede yerinde kendiliğinden kalır. Arapçada işarete ihtiyacı vardır,
kütüphanenin paketinde de o vardır. 0–9 rakamlarıyla bir Arapça paket
[sayı biçimi rehberindedir](/docs/guides/number-format).

Para birimiyle bir tutarı Foundation yazıyorsa düşünecek bir şey yoktur. Kendin kurduğun, `"$" + amount` gibi biri,
`leftToRight` ile ayrı tutulur.

## 7. Bir listenin sırası {#the-order-of-a-list}

`sorted()` metinleri harflerinin Unicode'daki numaralarıyla karşılaştırır; bu hiçbir dilin alfabesi değildir. Türk
müşterilerin bir listesinde "Çelik", "İpek" ve "Şahin" "Zeynep"ten sonra gelir, "ada" da öyle.

```swift
["zeytin", "şeker", "öğle", "iğne", "ılık", "çilek", "Çay", "cam"].sorted()
// cam, iğne, zeytin, Çay, çilek, öğle, ılık, şeker
```

Alfabe temanın dilindedir. `sorted(by:)`'ın aldığı `areInOrder`'dır, `textOrder` ise iki metnin birbirine göre nerede
durduğunu söyler:

```swift
let names = customers.map(\.name).sorted(by: theme.locale.areInOrder)
let sorted = customers.sorted { theme.locale.areInOrder($0.name, $1.name) }
```

- **Büyük harf bir şeyi değiştirmez**: "ada" ile "Ada" yan yana durur.
- **Aksan değiştirir**: "resume" "résumé"den önce gelir.
- **Rakamlar harf gibidir**: "Sipariş 10" "Sipariş 9"dan önce gelir. Sayısı varsa sayıya göre sırala. Dosya adları için
  Foundation'da, cihazın dilinde sıralayan `localizedStandardCompare` vardır.

Bir tablonun metin kolonu sırayı `textOrder` ile alır:

```swift
struct CustomerTable: View {
    let customers: [Customer]
    @Environment(\.pantrixTheme) private var theme
    @State private var sort = [PantrixDataTableSort("name")]

    var body: some View {
        let columns: [PantrixDataTableColumn<Customer>] = [
            .text(
                key: "name",
                header: String(localized: "Müşteri"),
                sortable: true,
                textOrder: theme.locale.textOrder
            ) { $0.name },
            .text(key: "city", header: String(localized: "Şehir")) { $0.city }
        ]
        PantrixDataTable(rows: customers.sorted(by: sort.comparator(columns)), columns: columns, sort: $sort)
    }
}
```

Onu almayan bir kolon, büyük küçük harfe bakmadan, harflerin numaralarıyla sıralanır. Sayfaları sunucudan gelen bir
tablo orada sıralanır: iki sıralayıcı her harfte anlaşmaz.

## 8. Tuzaklar {#pitfalls}

- **İşaretler metinle birlikte gider.** İşaretli bir metin kopyalanınca, gönderilince ya da saklanınca işaretler
  içindedir; işaretli bir telefon numarasını başka bir yer geri çevirir. Onları metnin gösterildiği yerde koy, değere
  asla: `clipboard.copyText(order.phone)`, `tel:` için `order.phone`. `selectable: true` olan bir `PantrixText`'te kişi
  onları da kopyalar.
- **Ekranda yazanla karşılaştırmak.** `label == "+90 532 numarasını ara"` Arapça bir uygulamada yanlıştır; Foundation
  oraya işaret koymuştur. Metni etiketinden bul.
- **Kapatılmayan işaretler.** U+2066 ve U+2068 arkalarından bir U+2069 ister. Karakterleri değil, iki yardımcıyı kullan.
- **Eski yön işaretleri**, U+202A'dan U+202E'ye. Yanlarında duranı değiştirirler. Ayrı tutan işaretler onların yerine
  geldi.
- **Metni elle ters çevirmek.** Göz için çevrilmiş bir metin VoiceOver için, bir arama için ve öteki dilde yanlıştır.
- **Aynalanmış bir yerleşimde İngilizce bir metne bakmak.** `PantrixLocale("en", layoutDirection: .rightToLeft)`
  yerleşimi gösterir. Karışık satırlar Arapça ya da İbranice sözlerle ve gerçek telefon numaralarıyla görülür.

## 9. Test etmek {#testing}

Bir test bir satırın nasıl çizildiğini söyleyemez. Bir etiketin metni her sırada aynı karakterlerdir. Ekrana bak:
`PantrixTestTheme(locale: .arabic)` içinde ya da bir önizlemede, bir telefon numarasıyla, rakamla başlayan bir kodla,
bir dosya adıyla ve sıfırın altında bir tutarla.

Test edilebilen, işaretlerin orada olduğu ve bir listenin sırasıdır:

```swift
@Test func `customers are in the order of the Turkish alphabet`() {
    let names = ["Zeynep", "Çelik", "İpek", "ada", "Cem", "Ilgın"]
    let sorted = names.sorted(by: PantrixLocale.turkish.areInOrder)
    #expect(sorted == ["ada", "Cem", "Çelik", "Ilgın", "İpek", "Zeynep"])
}
```

## 10. Bunları tutan {#verification}

- `TextFieldTests`: bir saat, bir e-posta adresi ve Arapça bir söz, İngilizcede de Arapçada da formunun kenarından
  başlar.
- `NumbersTests`: Arapça eksideki ve yüzdedeki işaretler.
- `DatePickerTests`: Arapçada saat dakikadan önce durur, hafta sağdan gider.
- `LanguageTests`: harf harf Türk alfabesi ve bir listenin adları.
- `ScreenshotTests`: bir grafiğin, bir sayfa yolunun ve bir sayfalamanın sağdan görüntüleri.

İki yönü de olan bir satırın sıraya konması Unicode'un ve sistemin işidir; buradaki hiçbir test böyle bir satıra bakmaz.

Demo'da "Text Area" sayfasındaki "Sağdan sola" Arapça bir alandır, "Data Table" sayfasındaki "Başlığa basarak sıralama"
alfabeye göre sıralar, ayarlardaki "Sağdan sola" anahtarı her sayfayı aynalar.
