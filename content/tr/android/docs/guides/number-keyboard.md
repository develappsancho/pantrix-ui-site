---
title: Sayı alanı ve eylem tuşu
description: Sayı yazılan ve yazılınca bir şey yapan bir alanın Android'in klavyesinden ne istediği, sayı klavyesinin neden yine de başka karakterleri içeri aldığı, bunun için kütüphanenin ne verdiği ve nasıl sınandığı. Sorun Pantrix'e özgü değildir: eylemi olan bir sayı alanı bulunan her Jetpack Compose uygulamasında aynı şekilde görülür.
---

Burada söylenenlerin hangisinin emülatörde görüldüğü, hangisinin Google'ın Compose'unun kaynağında okunduğu ve hangisinin doğrulanmadığı 7. bölümde ayrı ayrı yazılıdır.

## 1. Sorun {#problem}

:::aside number-keyboard
### Belirti

*   Bir alan sayı klavyesini ve bir eylemi birlikte ister: `KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Go)`. Bir sayfa numarası, bir adet, bir doğrulama kodu.
*   Sayı klavyesi eylemi sağ altındaki kendi tuşunda gösterir; donanım klavyesi eylemi Enter ile gönderir.
*   Aynı klavyede rakamların yanında bir eksi, bir boşluk, bir virgül ve bir nokta vardır, donanım klavyesinde de her harf: sayı isteyen bir alana sayı olmayan verilir.
*   Kesirli bir sayının ayracının virgül mü nokta mı olduğu dile bağlıdır; klavye ikisini de sunar.
*   Hiçbir test klavyeyi göstermez. Klavye sistemindir, testin sahnesinde çizilmez; testte "klavyenin eylemi" doğrudan çağrılır (`performImeAction()`).
:::

### Neden

`KeyboardType.Number` giriş yönteminden sayısal bir giriş (`TYPE_CLASS_NUMBER`), `KeyboardType.Decimal` kesirli birini ister. Bu hangi klavyenin gösterileceğini söyler, alanın neyi aldığını değil: klavye giriş yönteminindir ve Gboard'unkinde işaretler vardır; donanım klavyesinde böyle bir tür hiç yoktur. Alanın neyi aldığını alan söyler.

## 2. Çözüm {#fix}

Bir sayı alanı klavyesini ve eylemini tek bir çağrıyla ister, sayı olmayanı kendisi dışarıda tutar:

:::table
| # | Ayrıntı | Ne yapılır |
| :--- | :--- | :--- |
| 1 | Klavye ve eylem | `KeyboardType.Number`, kesir için `KeyboardType.Decimal`, adı verilen `ImeAction` ile |
| 2 | Klavyenin işaretleri ve donanım klavyesinin harfleri | Alanın kendisi sayı olmayanı geri çevirir: `InputTransformation` |
| 3 | Eylemi olmayan bir sayı (`ImeAction.Default`, `ImeAction.None`) | Klavyenin kendi tuşu olduğu gibi bırakılır |
:::

## 3. Pantrix ile {#with}

Kütüphane tek bir fonksiyon verir (`com.pantrixui.android.foundation.platform`):

```kotlin
public fun numberKeyboardOptions(
    imeAction: ImeAction = ImeAction.Default,
    decimal: Boolean = false
): KeyboardOptions
```

Sayı klavyesi ve istenen eylemdir; `decimal = true`, `KeyboardType.Number` yerine klavyeye bir ondalık ayracı koyan `KeyboardType.Decimal`'ı ister. Ayracın hangisi olacağı klavyenindir: Türkçe bir Samsung klavyesinde yalnızca nokta basılabiliyordu, virgül soluktu. Kesir alan bir alan iki ayracı da kabul edip dilin kendi ayracına çevirmelidir.

```kotlin
val quantity = rememberTextFieldState()
PantrixTextField(
    state = quantity,
    label = "Adet",
    keyboardOptions = numberKeyboardOptions(ImeAction.Done),
    onKeyboardAction = { onQuantity(quantity.text.toString().toIntOrNull()) },
    inputTransformation = DigitsOnly
)

/** Rakamdan başka bir şey taşıyan bir değişikliği bütünüyle geri çevirir. */
private val DigitsOnly = InputTransformation {
    if (!asCharSequence().all { it.isDigit() }) revertAllChanges()
}
```

`PantrixPageJump` alanını bununla kurar. `PantrixTextField`'ın `keyboardOptions` parametresi de buraya işaret eder.

## 4. Pantrix'siz {#without}

Aynı seçenekler, açıkça yazılmış:

### 4.1. Seçenekler

```kotlin
fun numberKeyboardOptions(
    imeAction: ImeAction = ImeAction.Default,
    decimal: Boolean = false
): KeyboardOptions = KeyboardOptions(
    keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number,
    imeAction = imeAction
)
```

### 4.2. Alanın kendi denetimi

```kotlin
val DigitsOnly = InputTransformation {
    if (!asCharSequence().all { it.isDigit() }) revertAllChanges()
}
```

`InputTransformation`: `androidx.compose.foundation.text.input`.

## 5. Yardımcının yapmadıkları {#limits toc="5. Yapmadıkları"}

*   **Sayı olmayanı dışarıda tutmaz.** Android'in sayı klavyesinde bir nokta, bir virgül, bir eksi ve bir boşluk, donanım klavyesinde de her harf vardır. Alanın neyi aldığını alan söyler: `InputTransformation`.
*   **Ondalık ayracını seçmez.** `decimal = true` hem noktası hem virgülü olan bir klavye verir; hangisinin geçerli olduğu dile bağlıdır ve alanın işidir (`PantrixTheme.strings.decimal` bir sayıyı dilde yazar).
*   **Telefon numarası için değildir.** `KeyboardType.Phone`, `+`, `*` ve `#` ile kendi klavyesidir.

## 6. Test etmek {#testing}

Bir test klavyeyi göremez; görebildiği, alanın klavyeden ne istediği ve alanın neyi aldığıdır.

*   **Seçenekler:** sayı klavyesi ve adı verilen eylem, kesir için ondalık klavye, eylemsiz olanda klavyenin kendi tuşu (`NumberKeyboardTest`, Robolectric).
*   **Alanın davranışı:** `performImeAction()` eylemi çağırır; `performTextInput("1,5")` alanın neyi geri çevirdiğini gösterir. Sayfaya atlama alanının yaptıkları `PageJumpTest`'te sınanır.

Klavyenin tuşuyla gerçekten açıldığı ve tuşun işi yaptığı ancak bir cihazda ya da emülatörde görülür. **Sayı yazılan ve eylemi olan her yeni alan bir kez bir cihazda açılmalıdır.**

## 7. Doğrulama {#verification}

### Görülenler

*   Android emülatörü, API 34, Gboard (2026-11-27), `Text Field` sayfasında demo'nun "Sayı alanı ve eylem tuşu" örneği: sayı klavyesi rakamları, bir eksi, bir boşluk, bir virgül, bir nokta ve sağ altta eylemle (`ImeAction.Done` için bir onay işareti) açıldı. Donanım tuşlarından gönderilen Enter işi yaptı: snackbar adedi söyledi. Alana yazılan bir virgül, bir eksi ve bir harf geri çevrildi, bir rakam alındı.
*   Gerçek bir telefon, Galaxy S10e, Android 12, Samsung klavyesi, Türkçe (2026-12-24), `Auto Resize Text Field` sayfasının tutar alanı: ondalık klavye (`KeyboardType.Decimal`) rakamlarla, etkin bir noktayla ve soluk bir virgülle açıldı; `12.5` yazılınca örneğin giriş dönüşümü `12,5` yaptı. Klavyenin eylem tuşuna ("Tamam") basmak klavyeyi kapattı ve yazılanı bıraktı.

### Kaynakta okunanlar

*   `KeyboardType`'ın ve `ImeAction`'ın giriş yöntemi için neye çevrildiği: Compose UI'ın `TextInputServiceAndroid`'i (`EditorInfo.update`): `Number` `TYPE_CLASS_NUMBER`'dır, `Decimal` `TYPE_NUMBER_FLAG_DECIMAL`'ı ekler, eylem `imeOptions`'ın `IME_ACTION_…`'ıdır.

### Doğrulanmayanlar

*   **Bir `onKeyboardAction`'ın ekrandaki klavyenin eylem tuşuyla çalışması**: emülatöre Enter donanım tuşlarından verildi, telefonda basılan alanın bir eylemi yoktu.
*   **SwiftKey** ve başka giriş yöntemleri.

## 8. Bu depoda nerede {#repository toc="8. Depoda"}

:::table
| Ne | Nerede |
| :--- | :--- |
| Fonksiyon | `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/NumberKeyboard.kt` |
| Testler | `NumberKeyboardTest` (`ui/foundation/src/test`) |
| Kullanan bileşen | `PantrixPageJump` (`ui/components/.../data/pagination/PageJump.kt`) |
| Demo | `Text Field` sayfasında "Sayı alanı ve eylem tuşu"; `Pagination` sayfasında tablonun altı |
:::
