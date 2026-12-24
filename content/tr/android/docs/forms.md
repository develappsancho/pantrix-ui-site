---
title: Formlar
description: Bir formun alanlarını, kurallarını ve gönderilmesini nasıl tuttuğu, hangi girdinin neyi aldığı ve Android'in klavyesini okurun yolundan neyin çektiği.
section: Başlarken
---

## Üç parçada bir form {#form}

:::steps
## Alanlarını kur {#fields toc="Alanlar"}

`FormState` bir formu bir arada tutar: hangi alanın hatalı olduğunu, gönderilirken neyin beklediğini, Enter'ın ne yaptığını. `form.field(id, initial, rules…)` bir alan kurar; `id`'si formdaki adı ve ona bağlanan bileşenin otomasyon etiketidir.

```kotlin SignUpForm.kt
val form = rememberFormState()
val email = form.field(
    "email",
    initial = "",
    Rules.notBlank(stringResource(R.string.email_required)),
    Rules.matches(EMAIL, stringResource(R.string.email_invalid))
)
val password = form.field("password", initial = "", Rules.minLength(8, stringResource(R.string.password_short)))
val terms = form.field("terms", initial = false, Rules.mustBeTrue(stringResource(R.string.terms_required)))
```

## Bileşenleri onlara bağla {#bind toc="Bileşenler"}

Bir `field` verilen bileşen `tagKey` almaz: alanın `id`'siyle etiketlenir.

```kotlin SignUpForm.kt
PantrixTextField(
    field = email,
    form = form,
    label = stringResource(R.string.email),
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
)
PantrixSecureTextField(field = password, form = form, label = stringResource(R.string.password))
PantrixCheckbox(field = terms, label = stringResource(R.string.accept_terms))
```

## Gönder {#submit toc="Göndermek"}

`form.submit { … }` her alanı denetler. Biri geçmezse odak hatalı ilk alana gider ve blok çalışmaz; blok çalışırken `form` verilen düğme yüklendiğini gösterir ve ikinci bir basışı almaz.

```kotlin SignUpForm.kt
PantrixButton(
    text = stringResource(R.string.sign_up),
    onClick = { scope.launch { form.submit { onSignUp(email.value, password.value) } } },
    form = form,
    tagKey = "sign_up"
)
```
:::

## Kurallar {#rules}

:::table Bir kuralın söyledikleri
- `Rules.notBlank`: Yazı boş ya da yalnızca boşluk değil
- `Rules.required`: Bir değer seçilmiş: bir seçim kutusu, bir tarih
- `Rules.mustBeTrue`: Bir onay verilmiş
- `Rules.minLength`, `Rules.maxLength`: Yazı yeterince uzun ya da yeterince kısa
- `Rules.matches`: Değerin tamamı bir kalıba uyuyor
- `Rules.satisfies`: Başka bir şeye bakan bir kural: iki kez yazılan bir parola
:::

Alana dokunulmadan hata görünmez: odak ondan ayrıldığında ya da form gönderildiğinde görünür. Dokunulmuş bir alan her değişiklikte yeniden denetlenir.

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

## Bir view model'deki yazı {#view-model}

Bir view model'in tuttuğu yazı, alana `state`'i olarak verilen bir `TextFieldState`'tir. Bir `StateFlow`'dan geri okunan bir `String` bir kare geç gelir ve alan imlecini başa alır.

```kotlin SearchViewModel.kt
class SearchViewModel : ViewModel() {
    val query = TextFieldState()
}

@Composable
fun SearchField(viewModel: SearchViewModel) {
    PantrixTextField(state = viewModel.query, label = stringResource(R.string.search), tagKey = "search")
}
```

Bir parolanın durumu `remember { TextFieldState() }` ile tutulur, asla `rememberTextFieldState()` ile değil: o, yazılanı kaydedilen duruma koyar; Android de onu cihaza yazabilir.

## Android'in klavyesi {#keyboard}

:::rows
- **Kapatmak**: Sistemin geri hareketi klavyeyi kapatır; alanın yanına bir dokunuş kapatmaz. Ekranın kökündeki `Modifier.clearFocusOnTap()` onu o dokunuşta da kapatır: [Klavyeyi kapatma](/docs/guides/keyboard-dismissal).
- **Sayılar**: `numberKeyboardOptions(imeAction = ImeAction.Done)`, eylemi kendi tuşunda olan sayı klavyesini ister. Onda yine eksi ve virgül vardır: alanın neyi alacağını alan söyler, [Sayı alanı ve eylem tuşu](/docs/guides/number-keyboard).
- **İçeriğin üstünde**: Alanları olan bir ekran, içeriğindeki `Modifier.imePadding()` ile onları klavyeden uzak tutar. `PantrixPageScaffold` bunu kendisi yapar.
- **Enter**: `form` verilen bir metin alanında klavyenin eylem tuşu formu gönderir; bir metin kutusunda yeni satırdır, Ctrl ile Enter gönderir.
- **Otomatik doldurma**: `contentType = ContentType.EmailAddress`, Android'in alanı sakladıklarından doldurmasına izin verir.
:::

## Sırada ne var {#next}

:::cards
- [Test](/docs/testing): Bir formun alanlarını etiketleriyle bulmak.
- [Metin kutusu](/components/text-area): Satırlar, yumuşak bir sınır ve göndermek.
- [Tarih ve saat](/docs/guides/date-time): Tarih kütüphanesi olmadan bir gün ve bir saat.
- [Klavyeyi kapatma](/docs/guides/keyboard-dismissal): Onu kapatan dışarıya dokunuş.
:::
