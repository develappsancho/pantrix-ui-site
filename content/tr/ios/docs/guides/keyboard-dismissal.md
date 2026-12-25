---
title: Klavyeyi kapatma
description: Bu rehber yazılım klavyesinin bir ekrandan nasıl gittiğini anlatır: alanın dışına dokunmak, kaydırmak, return tuşu, sonraki alana geçmek, başka bir ekran ve sayfanın üstünde açılanlar. Bunların hangisini iOS'un, hangisini kütüphanenin yaptığını, hangisinin uygulamaya kaldığını söyler.
---

## 1. Sorun {#problem}

Bir alan odakta olduğu sürece yazılım klavyesi açık kalır. iPhone'da sayfanın alt yarısını örter, formu gönderen düğme
de çoğu zaman oradadır. SwiftUI klavyeyi kimi durumda kendisi kapatır, kimi durumda kapatmaz:

:::table
| Kişi ne yapıyor | SwiftUI kendiliğinden ne yapıyor |
| :--- | :--- |
| Tek satırlık bir alanda return'e basıyor | Alan odağı bırakır, klavye gider |
| Birkaç satırlık bir alanda return'e basıyor | Yeni satır açılır. Klavyede çıkmak için başka tuş yoktur |
| Sayı tuş takımında yazıyor | Hiçbir şey: `.numberPad` ile `.decimalPad`'in return tuşu yoktur |
| Bir `ScrollView`'u, `List`'i ya da `Form`'u kaydırıyor | Klavye gider |
| Alanın dışına dokunuyor | Hiçbir şey. Klavye kalır |
:::

Yani bir yorum alanı ile altında "Gönder" düğmesi olan bir sayfa, kişiyi düğmeye ulaşamaz hâlde bırakabilir. UIKit'in
buna cevabı ekranın görünümünde `endEditing(_:)` çağırmaktır; SwiftUI'da bunun değiştiricisi yoktur.

:::sketch keyboard-dismissal
:::

## 2. Kütüphanenin verdiği {#what-the-library-gives}

:::table
| Ne | Kim yapıyor |
| :--- | :--- |
| Alanın dışına dokunmak | `clearFocusOnTap()`; uygulama onu bir kez, köküne yazar |
| Return tuşu olan bir sayı klavyesi | `numberKeyboard(withReturnKey: true)` |
| Son alanda return'ün formu göndermesi | `form:` verilen alan |
| Birkaç satırlık bir alanda `⌘↩` | Alanın `onSubmit`'i ya da ona verilen form |
| Hatalı ilk alanın odağı alması | Form gönderilirken `PantrixFormState` |
| Bir dialog, sheet, menü ya da popover'ın açılması | Kütüphane: klavye gider, katman kapanınca geri gelir |
:::

Kütüphane kaydırmada bir şey yapmaz, o SwiftUI'ın işidir; sayfa değişirken de yapmaz: 7. bölüm.

## 3. Alanın dışına dokunmak {#a-tap-beside-the-field}

`clearFocusOnTap()` ekranın köküne, kayan şeyin dışına yazılır:

```swift
struct FeedbackPage: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var comment = ""

    var body: some View {
        ScrollView {
            VStack(alignment: .leading, spacing: theme.spacing.md) {
                PantrixTextArea(text: $comment, label: String(localized: "Yorum"), tagKey: "comment")
                PantrixButton(String(localized: "Gönder"), tagKey: "send") { send(comment) }
            }
            .padding(theme.spacing.lg)
        }
        .clearFocusOnTap()
    }
}
```

Her sayfasında isteyen bir uygulama onu bir kez, temanın içine yazar:

```swift
@main
struct ShopApp: App {
    var body: some Scene {
        WindowGroup {
            PantrixTheme { ShopRoot().clearFocusOnTap() }
        }
    }
}
```

- **Kimsenin almadığını duyar.** Bir düğmeye dokunmak düğmenindir, bir alana dokunmak metin imlecini taşır. Bir metne ya
  da boş bir yere dokunmak yazmayı bitirir ve klavye gider.
- **Kaydırmak dokunmak değildir.** Değiştirici bir sürüklemede bir şey yapmaz.
- **Yazıldığı görünümü kaplar.** Ekrandan küçük bir görünüme yazılırsa onun dışına dokunulduğunu duymaz. Yeri bu yüzden
  köktür.
- **Temaya ihtiyacı vardır.** Pencereyi çevresindeki `PantrixTheme`'den bulur. Bir temanın dışında dokunmak bir şey
  yapmaz.
- **Sayfa içindir.** Bir dialog ya da sheet kendi katmanında durur ve oradaki dokunuşlar sayfaya ulaşmaz: 8. bölüm.

iOS, bir alanın hemen yanına düşen dokunuşu alana verir. Kutudan birkaç punto öteye dokunmak klavyeyi kapatmak yerine
imleci alana koyabilir. Bu sistemin kuralıdır; sayfada biraz boş yer bırakmak için de bir nedendir.

## 4. Kaydırmak {#a-scroll}

Bir `ScrollView`, `List` ya da `Form` kayarken SwiftUI klavyeyi kendiliğinden indirir. Kütüphane burada bir şey
değiştirmez; başka türlüsünü isteyen uygulama bunu SwiftUI'ın kendi değiştiricisiyle söyler:

```swift
ScrollView {
    OrderForm()
}
.scrollDismissesKeyboard(.interactively)
```

- `.interactively` klavyeyi parmakla aşağı çekip yeniden yukarı itmeyi sağlar. `.never` onu ekranda tutar.
- Gösterdiğinden çok satırı olan bir `PantrixTextArea` kendi kutusunun içinde kayar. O, SwiftUI'ın `TextEditor`'üdür ve
  onun kendi yolu parmakla çekmektir. `PantrixCodeEditor` da öyle yapar.
- Bir `PantrixPageScaffold`, içeriği sayfaya sığıyorsa esnemez. Kaymayan bir sayfada klavyeyi indirecek bir kaydırma da
  yoktur; ona dokunuş gerekir.

## 5. Return tuşu {#the-return-key}

Tek satırlık bir alan return'e basılınca odağı bırakır. Tuşun üstünde ne yazdığını `submitLabel`, bunun yanında ne
yaptığını `onSubmit` söyler:

```swift
struct NicknameField: View {
    @State private var nickname = ""

    var body: some View {
        PantrixTextField(text: $nickname, label: String(localized: "Takma ad"), tagKey: "nickname")
            .submitLabel(.done)
            .onSubmit { save(nickname) }
    }
}
```

Birkaç satırlık bir alanda return yeni satırdır, yazılım klavyesinde de bağlı bir klavyede de. Böyle bir alanın
`onSubmit`'i `⌘↩`'dir ve ona yalnızca bağlı bir klavyede basılabilir; bu yüzden sayfada bir düğme de bulunur:

```swift
struct MessageForm: View {
    @State private var message = ""

    var body: some View {
        PantrixTextArea(
            text: $message,
            label: String(localized: "Mesaj"),
            tagKey: "message",
            onSubmit: { send(message) }
        )
        PantrixButton(String(localized: "Gönder"), tagKey: "send") { send(message) }
    }
}
```

Sayı tuş takımında return tuşu hiç yoktur. Return'le bir şey yapması gereken bir sayı alanı öteki klavyeyi ister:

```swift
struct QuantityField: View {
    @Binding var quantity: String

    var body: some View {
        PantrixTextField(text: $quantity, label: String(localized: "Miktar"), tagKey: "quantity")
            .numberKeyboard(withReturnKey: true)
            .submitLabel(.done)
    }
}
```

Tarih ve saat alanları o klavyeyi kendileri ister. SwiftUI, `ToolbarItemGroup(placement: .keyboard)` ile klavyenin
üstüne kendi satırını da koyabilir: bir sayı tuş takımının üstündeki "Bitti" düğmesinin yeri orasıdır. Kütüphane bunu
kullanmaz, alanlarını onunla sınamaz da.

## 6. Sonraki alan ve form {#the-next-field-and-the-form}

Odak SwiftUI'ındır: her alana `focused` ile bağlanan bir `@FocusState`. Onu başka bir alana çevirmek imleci oraya taşır
ve klavyeyi açık bırakır. `nil` yapmak klavyeyi kapatır.

```swift
struct SignInPage: View {
    enum Field { case email, password }

    @State private var form = PantrixFormState()
    @FocusState private var focus: Field?

    var body: some View {
        let email = form.field("email", "", .notBlank(String(localized: "E-posta adresini yaz")))
        let password = form.field("password", "", .notBlank(String(localized: "Parolanı yaz")))
        PantrixTextField(field: email, label: String(localized: "E-posta"))
            .keyboardType(.emailAddress)
            .submitLabel(.next)
            .focused($focus, equals: .email)
            .onSubmit { focus = .password }
        PantrixSecureTextField(field: password, form: form, label: String(localized: "Parola"))
            .submitLabel(.go)
            .focused($focus, equals: .password)
        PantrixButton(String(localized: "Giriş yap"), form: form, tagKey: "sign_in") {
            Task {
                await form.submit {
                    focus = nil
                    await signIn(email.value, password.value)
                }
            }
        }
    }
}
```

- **Son alan `form:` alır.** Return tuşu formun düğmesinin yaptığını yapar. `form:` verilmeyen bir alanda return
  yalnızca klavyeyi kapatır.
- **Yanlışı olan bir form klavyeyi açık tutar.** `submit` bütün hataları gösterir ve hatalı ilk alan odağı alır. Closure
  yalnızca hiçbir yanlış yoksa çalışır; ilk satırındaki `focus = nil` bu yüzden klavyeyi yalnızca gerçekten gönderilen
  bir formda kapatır.
- **Düğmeye basmak odağı alandan almaz.** O satır olmazsa, form return ile gönderilmediyse, klavye gönderme sürerken de
  sayfanın üstünde kalır.
- **Yazılan alan görünür kalır.** Klavye açılınca sayfa, alanın bütün kutusu ile altındaki ileti görünecek kadar kayar.
  Uygulama bunun için bir şey yazmaz.
- **Bağlı bir klavyede** Tab, bunların hiçbiri olmadan da alandan alana geçer.

## 7. Başka bir ekran {#another-screen}

Kütüphane sayfa değişirken bir şey yapmaz. Odağı, sayfadan çıkaran eylemde, sayfa değişmeden önce bırak:

```swift
PantrixButton(String(localized: "Devam et"), tagKey: "continue") {
    focus = nil
    path.append(CheckoutStep.payment)
}
```

Aynısı bir sekme çubuğu için de, bir `if` ile ekrandan alınan bir görünüm için de geçerlidir. İçine yazılırken
pencereden alınan bir alan klavyesini arkasında açık bırakabilir. Kütüphane bunu kendi katmanlarında gördü; onlar
kapanırken klavyelerini de indirir. Uygulamanın kendi sayfası da bunu yapmalıdır.

## 8. Sayfanın üstünde açılanlar {#what-opens-over-the-page}

Bir dialog, sheet, modal, popover, menü ve komut paleti açılırken klavyeyi alır:

- Sayfadaki alan odağı bırakır ve durgun çizilir. Yazılan yerinde kalır.
- Katmanın içindeki hiçbir alan odağı kendiliğinden almaz, klavye de istenmeden açılmaz. Komut paleti bunun dışındadır:
  zaten arama alanı için açılır.
- Katman kapanınca sayfadaki alan odağı geri alır, klavyesi de geri gelir.
- Bir alanın kendisi için açtığı başkadır. Bir seçim listesinde ya da bir tarih alanının takviminde seçim yapıldıktan
  sonra klavye kapalı kalır: yoksa seçileni örterdi. Bağlı bir klavyede `⌥↓` ile açılan takvim ise odağı alana geri
  verir.
- Bir tooltip ile bir snackbar klavyeye dokunmaz.
- `PantrixListDetailScaffold`'da ya da `PantrixSupportingPaneScaffold`'da bir ötekinin üstüne gelen panel ve ikisinin
  sheet'i de bir katman gibi yapar: örttükleri alan klavyeyi bırakır, onlar gidince geri alır.

Bir katman sayfanın parçası değildir; sayfanın `clearFocusOnTap()`'i oradaki dokunuşu duymaz. İçinde birkaç satırlık bir
alan ya da sayı tuş takımı olan bir sheet ya da dialog, değiştiriciyi kendi içeriğinde ister:

```swift
struct NewNote: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var isWriting = false
    @State private var note = ""

    var body: some View {
        PantrixButton(String(localized: "Yeni not"), tagKey: "new_note") { isWriting = true }
            .pantrixSheet(visible: $isWriting, title: String(localized: "Yeni not"), tagKey: "note") {
                VStack(alignment: .leading, spacing: theme.spacing.md) {
                    PantrixTextArea(text: $note, label: String(localized: "Not"), tagKey: "note")
                    PantrixButton(String(localized: "Kaydet"), tagKey: "save_note") { isWriting = false }
                }
                .padding(.horizontal, theme.spacing.lg)
                .clearFocusOnTap()
            }
    }
}
```

Bir katmanın içindekiler klavyenin altında kalmaz: bir dialog kalan yerin ortasında durur, bir sheet'in içeriği
klavyenin üstünde kalır. Katmanların kalanı [Bir ekranın üstünde açılanlar](/docs/guides/modal) rehberindedir.

## 9. Çubuklar {#the-bars}

Bir `PantrixScaffold`'da klavye alttaki çubuğun üstüne gelir: gezinmenin ya da bir `bottomBar`'ın. Çubuk yukarı çıkmaz;
içerik klavyenin ya da çubuğun kenarında, hangisi yukarıdaysa orada biter. Baş kenardaki bir ray ya da yan menü
yüksekliğini korur.

Yani alt çubuktaki bir "Gönder" düğmesi, yazılırken klavyenin altındadır. Onu sayfaya, son alanın altına koy, ya da son
alana gönderen bir return tuşu ver.

## 10. Tuzaklar {#pitfalls}

- **Her alanın kabına bir `clearFocusOnTap()`.** Birkaç tanesi zarar vermez, ama hiçbiri kapların arasındaki yeri
  duymaz. Onu bir kez, köke yaz.
- **Zeminde uygulamanın kendi dokunma hareketi.** Dokunuşu o alır, çevresindeki değiştirici duymaz. Odağı o harekette
  bırak.
- **Sayfa açılınca odağı alan bir alan.** Klavye, kimsenin daha okumadığı bir sayfanın yarısını örter. Bunu yalnızca
  aramadan ibaret bir sayfaya sakla.
- **Bir formda `numberKeyboard()`.** Tuş takımında return yoktur, "Sonraki" diye bir şey de olmaz. `withReturnKey` iste,
  ya da bir dokunuşun veya kaydırmanın klavyeyi kapattığından emin ol.

## 11. Sınamak {#testing}

Bir test klavyeye değil odağa bakar. Simülatörde, Mac'in klavyesi bağlıyken (I/O, Keyboard, Connect Hardware Keyboard)
yazılım klavyesi hiç çıkmaz; alan ise iki durumda da odaktadır.

```swift
import PantrixTesting
import XCTest

@MainActor
final class FeedbackTests: XCTestCase {
    func testATapBesideTheCommentPutsTheKeyboardAway() {
        let app = XCUIApplication()
        app.launch()
        let comment = app.descendants(matching: .any)
            .matching(hasPantrixTag("TextArea", tagKey: "comment")).firstMatch
        comment.tap()
        expect(comment, hasFocus: true)
        app.staticTexts["Her yorumu okuyoruz."].tap()
        expect(comment, hasFocus: false)
    }

    private func expect(_ field: XCUIElement, hasFocus: Bool) {
        let isSo = NSPredicate(format: "hasKeyboardFocus == %@", NSNumber(value: hasFocus))
        let waiting = XCTNSPredicateExpectation(predicate: isSo, object: field)
        XCTAssertEqual(XCTWaiter.wait(for: [waiting], timeout: 5), .completed)
    }
}
```

- Alanın yakınındaki bir noktaya değil bir metne dokun: iOS, hemen yanına düşen dokunuşu alana verebilir.
- Bir Maestro akışında sayfanın bir metnine yapılan `tapOn` aynı işi görür, kökünde değiştirici olan bir sayfada.
- Sayfaya bir kez, uygulamanın desteklediği en küçük iPhone'da, Mac'in klavyesi bağlı değilken ve klavye açıkken bak.
  Düğmeye ulaşılıp ulaşılamadığı yalnızca orada görülür.

## 12. Bunu ne tutuyor {#verification}

:::table
| Ne | Nerede |
| :--- | :--- |
| Bir metne ve boş bir yere dokunmak odağı bırakır, kenarın ötesine çizilen bir düğmeye yine basılır | `TouchTests` (`UITests`), `beside` sahnesinde |
| Tab alanları gezer, `⌥↓` ile açılan takvimden sonra tarih alanı yeniden odaktadır | `KeyTests` (`UITests`) |
| Bir dialog kapanınca alan odağı geri alır, bir seçim listesi kapanınca almaz | `OverlayTests` |
| Bir sayı alanının hangi klavyeyi aldığı ve temanın durduğu pencerenin yazmayı bitirdiği | `InteractionTests` |
| Hatalı ilk alan odağı alır, bir form aynı anda yalnızca bir kez gönderilir | `TextFieldTests`, `FormTests` |
:::

Demo bunu Text Area sayfasında, "Dışarı dokununca klavye kapanır" örneğinde, Sheet sayfasında, "Klavye açıkken"
örneğinde, ve her sayfasında gösterir: değiştirici kökündedir. Kaydırmanın klavyeyi indirmesi SwiftUI'ın işidir ve
kütüphanenin hiçbir testi ona bakmaz.
