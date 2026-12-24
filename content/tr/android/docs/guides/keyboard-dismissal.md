---
title: Klavyeyi kapatma
description: Jetpack Compose'la yazılmış bir Android uygulamasında bir alanın yanına dokunmanın neden yazılım klavyesini kapatmadığı, bunun için kütüphanenin ne verdiği ve nasıl sınandığı. Sorun Pantrix'e özgü değildir: birkaç satırlık bir alanı ya da altındaki bir düğmeden önce doldurulan bir alanı olan her Jetpack Compose ekranında aynı şekilde görülür.
---

Burada söylenenlerin hangisinin cihazda görüldüğü, hangisinin Google'ın Compose Foundation 1.13'ünün kaynağında okunduğu ve hangisinin doğrulanmadığı 7. bölümde ayrı ayrı yazılıdır.

## 1. Sorun {#problem}

:::aside keyboard-dismissal
### Belirti

*   Bir yorum alanı, bir not, bir mesaj: birkaç satırlık bir alana dokunulur, klavye açılır ve yazılır.
*   Klavyenin sağ altındaki tuş yeni satır açar, alanın dışına dokunmak da klavyeyi kapatmaz: klavye ekranın yarısını kaplamaya devam eder, altındaki "Gönder" düğmesine kaydırmadan ulaşılamaz.
*   Sistemin geri hareketi klavyeyi kapatır, ama alanın yanındaki sayfayı gören kullanıcı ona dokunur, sistemin kendi uygulamalarının izin verdiği gibi.
*   Donanım klavyesiyle, tabletin masaüstü kipinde, boş bir yere tıklamak da alanın odağını bırakmaz.
*   Hiçbir birim testi klavyenin kendisini göstermez: klavye sistemindir ve testin sahnesinde çizilmez.
:::

### Neden

Compose'da klavye, odaktaki metin alanıyla birlikte açık kalır; odak bırakılınca kapanır. Ama Compose, bir alanın dışına yapılan dokunuşta odağı kendiliğinden bırakmaz: dokunuşu alacak bir şey yoksa dokunuş hiçbir yere gitmez.

## 2. Çözüm {#fix}

Ekranın köküne, gösterdiği her şeyin altına bir dokunuş dinleyicisi konur. Dinleyici, **altındaki hiçbir şeyin almadığı** bir dokunuşta odağı bırakır (`FocusManager.clearFocus()`): metin alanı odağını bırakır ve klavye onunla gider.

"Altındaki hiçbir şeyin almadığı" önemlidir. Compose bir dokunuşu önce en içteki düğüme verir; bir düğme ya da metin alanı basışı tüketir. Kökteki dinleyici yalnızca tüketilmemiş bir basışı başlatır: bir düğme işini yapar, metin alanına basmak imlecini taşır, ikisi de odağı bırakmaz. Kaydıran bir sürükleme dokunuş değildir: kaydıran onu tüketir ve dinleyici vazgeçer.

## 3. Pantrix ile {#with}

Kütüphane tek bir modifier verir (`com.pantrixui.android.foundation.keyboard`):

```kotlin
public fun Modifier.clearFocusOnTap(): Modifier
```

Ekranın ya da uygulamanın köküne konur:

```kotlin
Column(Modifier.fillMaxSize().clearFocusOnTap()) {
    PantrixTextArea(state = comment, label = stringResource(R.string.comment))
    PantrixButton(text = stringResource(R.string.send), onClick = ::send)
}
```

Sistemin geri hareketinin yanına bir yol ekler: boş bir yere dokunmak klavyeyi kapatır, donanım klavyesiyle oraya tıklamak odağı bırakır. `PantrixTextArea`'nın ve `PantrixFilledTextArea`'nın belgeleri onu anar, demo uygulaması da onu kökündeki iskelete koyar.

## 4. Pantrix'siz {#without}

`pointerInput` ve `LocalFocusManager` ile bir modifier düğümü.

### 4.1. Bir modifier

```kotlin
fun Modifier.clearFocusOnTap(): Modifier = this then ClearFocusOnTapElement

private data object ClearFocusOnTapElement : ModifierNodeElement<ClearFocusOnTapNode>() {
    override fun create() = ClearFocusOnTapNode()

    override fun update(node: ClearFocusOnTapNode) = Unit
}

private class ClearFocusOnTapNode :
    DelegatingNode(),
    CompositionLocalConsumerModifierNode {
    init {
        delegate(
            SuspendingPointerInputModifierNode {
                detectTapGestures(onTap = { currentValueOf(LocalFocusManager).clearFocus() })
            }
        )
    }
}
```

`detectTapGestures`: `androidx.compose.foundation.gestures`; `SuspendingPointerInputModifierNode`: `androidx.compose.ui.input.pointer`; `DelegatingNode`, `ModifierNodeElement`, `CompositionLocalConsumerModifierNode` ve `currentValueOf`: `androidx.compose.ui.node`.

### 4.2. Bir composable'ın içinde

Düğüm yazmak istemeyen bir proje aynısını bir composable'ın içinde yapabilir:

```kotlin
val focusManager = LocalFocusManager.current
Column(
    Modifier
        .fillMaxSize()
        .pointerInput(focusManager) { detectTapGestures(onTap = { focusManager.clearFocus() }) }
) {
    // ekranın içeriği
}
```

## 5. Yardımcının yapmadıkları {#limits toc="5. Yapmadıkları"}

*   **Kaydırınca klavyeyi indirmez.** Kaydırmak odağı olduğu yerde bırakır.
*   **Klavyenin tuşlarını değiştirmez.** Tek satırlık bir alan `keyboardOptions`'ın `imeAction`'ıyla bir eylem tuşu alır, birkaç satırlık alan Enter'ı yeni satır olarak tutar.
*   **Kendi penceresi olan bir katmanın dokunuşlarını duymaz.** Compose'un `Popup`'ı ve `Dialog`'u kendi pencereleridir, dokunuşlarını ekranın köküne geçirmezler: içinde alan olan bir katmanda modifier katmanın içeriğine de konur.
*   **Odağı alan bir düğmeden odağı geri almaz.** Donanım klavyesiyle basılan bir denetim odağı kendisi alabilir; alan da odağını ona verir. Bu modifier'ın değil, denetimin işidir.

## 6. Test etmek {#testing}

*   **Birim testi:** `ClearFocusOnTapTest` (Robolectric): dokunuş almayan bir yere dokunmak alanın odağını bırakır; farenin alana tıklaması odağı alanda tutar; kaydıran sürükleme odağı korur.
*   **Maestro:** kökünde `clearFocusOnTap()` olan bir ekranda boş bir yere dokunan adım (`tapOn` bir metin ya da bir nokta) klavyeyi kapatır.

Klavyenin gerçekten gittiği ancak bir cihazda ya da emülatörde görülür.

## 7. Doğrulama {#verification}

### Görülenler

*   Android emülatörü, API 34, 411dp'lik bir telefon (2026-11-27), demo uygulamasının metin alanı sayfası: yorum alanına yazılınca klavye açıktı (`dumpsys input_method`: `mInputShown=true`) ve sağ alttaki tuşu yeni satırdı; örneğin açıklamasına bir dokunuş onu kapattı (`mInputShown=false`); alana bir dokunuş yeniden açtı, ikinci dokunuş açık tuttu; geri kapattı.

### Kaynakta okunanlar

*   `detectTapGestures` ilk basışı `awaitFirstDown()` ile bekler ve tüketilmiş bir basışı saymaz: Compose Foundation, `TapGestureDetector.kt`.
*   Metin alanının dokunuşları `detectTapAndPress`'ten geçer ve o basışı tüketir (`awaitFirstDown().also { it.consume() }`): aynı dosya; metin alanının tarafında `TextFieldSelectionState.defaultDetectTextFieldTapGestures`.

### Doğrulanmayanlar

*   **Tabletin masaüstü kipi, donanım klavyesi ve fareyle.**
*   **Gerçek bir cihaz**, ve Android 14'ten önceki sürümler.

## 8. Bu depoda nerede {#repository toc="8. Depoda"}

:::table
| Ne | Nerede |
| :--- | :--- |
| Modifier | `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/keyboard/ClearFocusOnTap.kt` |
| Testler | `ClearFocusOnTapTest` (`ui/foundation/src/test`) |
| Kullananlar | Demo uygulamasının kökü (`app/.../demo/App.kt`); belgelerinde `PantrixTextArea` ve `PantrixFilledTextArea` |
| Demo | `Text Area` sayfasında "Dışarı dokununca klavye kapanır" |
:::
