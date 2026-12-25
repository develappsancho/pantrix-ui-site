---
title: Formlar
description: Bir formun alanlarını, kurallarını ve gönderilmesini nasıl tuttuğu, hangi girdinin neyi aldığı ve iPhone'un klavyesinin uygulamaya ne bıraktığı.
section: Başlarken
---

## Üç parçada bir form {#form}

:::steps
## Alanlarını kur {#fields toc="Alanlar"}

`@State`'te tutulan bir `PantrixFormState` bir formu bir arada tutar: hangi alanın hatalı olduğunu, gönderilirken neyin beklediğini, return tuşunun ne yaptığını. `form.field(id, initial, rules…)` bir alan verir, ilk istendiğinde yapılmış hâlde; `id`'si formdaki adı ve ona bağlanan bileşenin otomasyon etiketidir. Onu `body`'de isteyin: iletiler böylece dili izler.

```swift SignUpForm.swift
@State private var form = PantrixFormState()

var body: some View {
    let email = form.field(
        "email",
        "",
        .notBlank(String(localized: "Type your email address")),
        .matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+", String(localized: "This is not an email address"))
    )
    let password = form.field("password", "", .minLength(8, String(localized: "Use at least 8 characters")))
    let terms = form.field("terms", false, .mustBeTrue(String(localized: "Accept the terms")))
```

## Bileşenleri onlara bağla {#bind toc="Bileşenler"}

Bir `field` verilen bileşen `tagKey` almaz: alanın `id`'siyle etiketlenir. Klavye SwiftUI'ınkidir, kendi değiştiricileriyle.

```swift SignUpForm.swift
PantrixTextField(field: email, label: String(localized: "Email"))
    .keyboardType(.emailAddress)
    .textContentType(.emailAddress)
    .textInputAutocapitalization(.never)
PantrixSecureTextField(field: password, form: form, label: String(localized: "Password"))
    .textContentType(.newPassword)
    .submitLabel(.go)
PantrixCheckbox(field: terms, label: String(localized: "I accept the terms"))
```

## Gönder {#submit toc="Göndermek"}

`form` verilen bir düğme basışta her alanı denetler. Biri geçmezse odak hatalı ilk alana gider ve düğmenin işi çalışmaz. `form.submit`'in kapanışı çalışırken düğme yüklendiğini gösterir ve ikinci bir basışı almaz.

```swift SignUpForm.swift
PantrixButton(String(localized: "Sign up"), fullWidth: true, form: form, tagKey: "sign_up") {
    Task {
        await form.submit { await onSignUp(email.value, password.value) }
    }
}
```
:::

## Kurallar {#rules}

:::table Bir kuralın söyledikleri
- `.notBlank`: Yazı boş ya da yalnızca boşluk değil
- `.required`: Bir değer seçilmiş: bir seçim kutusu, bir tarih
- `.mustBeTrue`: Bir onay verilmiş
- `.minLength`, `.maxLength`: Yazı yeterince uzun ya da yeterince kısa
- `.matches`: Yazının tamamı bir düzenli ifadeye uyuyor
- `.satisfies`: Başka bir şeye bakan bir kural: iki kez yazılan bir parola
:::

Alana dokunulmadan hata görünmez: odak ondan ayrıldığında ya da form gönderildiğinde görünür. Dokunulmuş bir alan her değişiklikte yeniden denetlenir.

:::callout
**Bir kurala alan değil değer verilir.** Kapanışı ana aktörün dışında çalışabilir, bir alan ise oraya ait değildir: `.satisfies(message) { [first = password.value] in $0 == first }`.
:::

## Hangi girdi neyi alır {#inputs}

:::table Değere göre
| Değer | Bileşen |
| --- | --- |
| Bir satır yazı | `PantrixTextField`, `PantrixFilledTextField` |
| Birkaç satırlık yazı | `PantrixTextArea`, `PantrixFilledTextArea` |
| Bir parola | `PantrixSecureTextField` |
| Evet ya da hayır | `PantrixCheckbox`, `PantrixSwitchButton` |
| Hepsi görünen birkaç seçenekten biri | `PantrixRadioGroup` |
| Bir listeden biri ya da birkaçı | `PantrixSelect`, `PantrixMultiSelect` |
| Bir tarih, bir saat | `PantrixDateTextField`, `PantrixTimeTextField` |
:::

Hiçbir şey seçilmeden başlayan alan türünü söyler: `form.field("country", String?.none, …)`, `form.field("birthday", PantrixDate?.none, …)`.

## Bir modeldeki yazı {#view-model}

Bir alan, SwiftUI'ınkiler gibi bir `Binding<String>` alır. `@Observable` bir model onu `@Bindable` ile verir.

```swift SearchField.swift
@Observable
final class SearchModel {
    var query = ""
}

struct SearchField: View {
    @Bindable var model: SearchModel

    var body: some View {
        PantrixTextField(text: $model.query, label: String(localized: "Search"), tagKey: "search")
    }
}
```

Bir parola `@State`'te ya da formda kalır, asla `@AppStorage`'da ya da `@SceneStorage`'da değil: ikisi de diske yazılır.

## iPhone'un klavyesi {#keyboard}

:::rows
- **Kapatmak**: Tek satırlık bir alanda return ve bir kaydırma klavyeyi kapatır; alanın yanına bir dokunuş kapatmaz. Ekranın kökündeki `.clearFocusOnTap()` onu o dokunuşta da kapatır: [Klavyeyi kapatma](/docs/guides/keyboard-dismissal).
- **Sayılar**: Bir iPhone'un sayı tuşlarında return yoktur. `.numberKeyboard(withReturnKey: true)` onu olan bir klavye ister; alanın neyi alacağını yine alan söyler: [Sayı alanları](/docs/guides/number-keyboard).
- **İçeriğin üstünde**: `PantrixPageScaffold` ve herhangi bir `ScrollView` odaktaki alanı iletisiyle birlikte kendiliğinden görünür yere getirir.
- **Return**: `form` verilen son metin alanında return formu gönderir; bir metin kutusunda yeni satırdır, bağlı bir klavyede ⌘↩ gönderir.
- **Otomatik doldurma**: `.textContentType(.emailAddress)`, iOS'un alanı sakladıklarından doldurmasına izin verir; `.newPassword` güçlü bir parola önerir.
:::

:::callout
**Bir form, kayan bir sayfada bir `VStack`'tir.** Bir `LazyVStack`'te, bir `List`'te ya da SwiftUI'ın `Form`'unda henüz yapılmamış bir satırın gidilecek yeri yoktur, odak da hatalı alanı atlar.
:::

## Sırada ne var {#next}

:::cards
- [Test](/docs/testing): Bir formun alanlarını etiketleriyle bulmak.
- [Metin kutusu](/components/text-area): Satırlar, yumuşak bir sınır ve göndermek.
- [Tarih ve saat](/docs/guides/date-time): Günler, saatler ve anlar, ve bir saat diliminin onlara yaptığı.
- [Klavyeyi kapatma](/docs/guides/keyboard-dismissal): Onu kapatan dışarıya dokunuş.
:::
