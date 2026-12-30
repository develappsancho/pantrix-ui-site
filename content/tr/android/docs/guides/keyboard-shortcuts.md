---
title: Klavye kısayolları
description: Jetpack Compose'da bütün pencerenin bir klavye kısayolunun (Ctrl+K gibi) neden tek bir onPreviewKeyEvent ile çalışmadığı, kütüphanenin bunun için ne verdiği, bir kısayolun nasıl yazıldığı ve nasıl test edildiği. Sorun Pantrix'e özgü değildir: kendi kısayolu olan her Jetpack Compose uygulamasında, bir donanım klavyesiyle kullanıldığı anda aynı biçimde görünür: bir Chromebook'ta, klavyeli kapağı olan bir tablette, Samsung DeX'te, Bluetooth klavyeli bir telefonda.
---

Burada Compose hakkında söylenenler Compose UI 1.13.0'ın (`FocusOwnerImpl.kt`, `Focusability.kt`) ve Compose Foundation 1.13.0'ın (`Clickable.kt`) kaynaklarında okundu. Neyin bir testte ya da emülatörde görüldüğü ve neyin doğrulanamadığı 8. bölümde ayrıca yazılıdır.

## 1. Sorun {#problem}

### Belirti

*   Uygulamanın köküne `Modifier.onPreviewKeyEvent { … }` ile konan bir kısayol yalnızca bir şey odaktayken duyar. Uygulama yeni açılmışken ya da odak bir alandan çıkmışken Ctrl+K bir şey yapmaz.
*   Dokunmatik ekranda bu olağan durumdur: bir düğmeye ya da karta basmak ona odak vermez, birkaç basıştan sonra uygulamada hiçbir şey odakta değildir.
*   Kısayolu `KeyDown`'da çalıştırıp `true` dönen bir dinleyici, tuşun kalkışını (`KeyUp`) odaktaki denetime bırakır. Enter'ın kalkışında basılan bir düğme, başlatmadığı bir basışın sonunu görür.

:::sketch keyboard-shortcuts
:::

### Neden

Bir tuş olayı odaktaki düğüme ve onun atalarına verilir. Hiçbir şey odakta değilken Compose olayı kök odak düğümünün **üstündeki** dinleyicilere verir: içerikteki hiçbir dinleyici onlardan biri değildir. `FocusOwnerImpl.dispatchKeyEvent` (Compose UI 1.13.0, `commonMain/androidx/compose/ui/focus/FocusOwnerImpl.kt`):

```kotlin
val focusedKeyInputNode =
    activeFocusTarget?.lastLocalKeyInputNode()
        ?: activeFocusTarget?.nearestAncestorIncludingSelf(Nodes.KeyInput)?.node
        ?: rootFocusNode.nearestAncestor(Nodes.KeyInput)?.node
```

`rootFocusNode.nearestAncestor(…)` görünümün kendi düğümleridir; uygulamanın kökündeki bir `onPreviewKeyEvent` onların altındadır ve atlanır. Bir kısayolun her zaman duyulması için, başka hiçbir şey odakta değilken kökün kendisinin odakta olması gerekir.

Android'de hiçbir şeyin odakta olmaması seyrek değildir. Bir `clickable`, `Focusability.SystemDefined` bir odak hedefidir; o da odağı yalnızca dokunma kipinin dışında alır (`Focusability.kt`: `inputMode != InputMode.Touch`): parmakla basmak bir düğmeye odak vermez.

Odağı tutan bir düğüm iki şeye daha dikkat etmelidir:

*   **Tab.** Odaktaki bir ata, Tab'ın tek boyutlu aramasında bir duraktır. Kök odaktayken Tab'a basılınca Compose odaktakinin kardeşlerine bakar; kökün kardeşi yoktur, odak kökte kalır.
*   **Başa dönmek.** Tab son denetimden ilkine dönerken Compose önce odağı bırakır, sonra ilk denetimi arar (`FocusOwnerImpl.moveFocus`: "To wrap focus around, we clear focus and request initial focus"). Odak bırakıldığı anda kendini odaklanabilir yapan bir kök o aramanın "ilk"i olur.

## 2. Çözüm: üç parça {#fix}

:::table
| Parça | Ne yapar |
| :--- | :--- |
| `PantrixShortcut(key, ctrl, shift, alt)` | Bir tuş ve değiştiricileri. `isPressedBy(event)`: tuş inerken tam bu değiştiricilerin basılı olup olmadığı, başka hiçbirinin değil; Android'in sistemin kendi kısayollarına ayırdığı Meta hiçbir zaman. `keys()`, `written()`: yazıldığı gibi, `Ctrl+Shift+K`. `PantrixShortcut('?')` bir tuş değil, yazılan bir karakterdir (3.5) |
| `Modifier.onShortcut(shortcut, enabled) { … }` | Odak bu düğümde ya da içindeyken kısayolu odaktaki denetimden önce duyar (`onPreKeyEvent`). Çalıştırdığı tuşun kalkışını da yutar |
| `Modifier.shortcutRoot()` | İçinde hiçbir şey odakta değilken odağı tutar; Tab için bir durak değildir |
:::

## 3. Pantrix ile {#with}

### 3.1. Bütün pencerenin kısayolu

```kotlin
var palette by rememberSaveable { mutableStateOf(false) }
Box(Modifier.shortcutRoot().onShortcut(PantrixShortcut(Key.K, ctrl = true)) { palette = true }) {
    App()
    PantrixCommandPalette(visible = palette, onDismissRequest = { palette = false }, …)
}
```

`shortcutRoot` pencerenin kökünde bir kez durur. Kısayollar onunla aynı düğümde ya da üstünde olmalıdır: kök odaktayken yalnızca kökün ve atalarının dinleyicileri duyar. İki kök bir an yan yana durduğunda, bir ekran ötekine yer verirken iki ekranın durduğu gibi, odağı tutan onu korur.

### 3.2. Komutların kendi kısayolları

`Modifier.commandShortcuts(commands, onRun)` listedeki çalıştırılabilen her komutun kısayolunu bağlar. Paletin gösterdiğiyle klavyenin çalıştırdığı tek bir listedir:

```kotlin
Box(
    Modifier
        .shortcutRoot()
        .onShortcut(PantrixShortcut(Key.K, ctrl = true)) { palette = true }
        .commandShortcuts(commands, onRun = { run(it.key) })
) { … }
```

`enabled = false` olan bir komut tuşunu geçirir; aynı kısayolu taşıyan iki komuttan ilki çalışır. Bir Pantrix modal'ı açıkken tuşlar onundur: modal kendi başına bir penceredir, altındaki kısayollar duyulmaz.

### 3.3. Bir kısayolun yazılışı

```kotlin
val shortcut = PantrixShortcut(Key.R, ctrl = true, shift = true)
shortcut.written() // "Ctrl+Shift+R"
shortcut.keys()    // tuş kapakları için, tek tek: Ctrl, Shift, R
```

`PantrixKeycaps(shortcut)` bu tuşları bir menünün ya da bir kısayol listesinin yaptığı gibi her birini bir kapağa çizer; ekran okuyucu kısayolu bir kez, `written()`'ın yazdığı gibi duyar.

Sıra Ctrl, Alt, Shift ve tuştur. Harflerin, rakamların, okların, F1–F12'nin, Enter'ın, Escape'in, Tab'ın, Space'in, Backspace'in, Delete'in, Home ile End'in, sayfa tuşlarının ve yaygın işaretlerin adları vardır; başka bir tuş `#numarası` diye yazılır.

Adlar her dilde tuşların üstünde yazanlardır: Türkçe bir klavyede de Enter, Shift, Ctrl yazar. Üstünde bir şey yazmayan tek tuş boşluktur ve onu dil söyler, `PantrixStrings.spaceKey`: "Space", "Boşluk". `keys` ile `written` onu `strings` parametresinden alır (`PantrixTheme.strings`), verilmezse İngilizcesini yazar; `PantrixKeycaps` ve komut paleti temanınkini kendileri verir.

### 3.4. İki kez duyulan kısayol

Bir tuşun bastığı iki kısayoldan dıştaki çalışır, içteki hiç çalışmaz. Temanın tanılaması açıkken ([diagnostics](/docs/guides/diagnostics) rehberi) böyle bir iç kısayol, yazıldığı biçimiyle `PantrixCheck.ShadowedShortcut` olarak bildirilir.

### 3.5. Yazılan bir karakter

`?` ile açılan bir yardımın tuşu yoktur: İngilizce klavyede Shift ve `/`, Türkçe Q klavyede Shift ve `*`, başka bir klavyede başka bir yerdedir. `PantrixShortcut('?')` tuşu değil, yazılan karakteri dinler:

```kotlin
val help = PantrixShortcut('?')
Box(Modifier.shortcutRoot().onShortcut(help) { helpOpen = true }) { App() }
```

*   **Alandan sonra duyulur.** Bir tuşun kısayolu odaktaki kontrolden önce çalışır; bir karakterinki ondan sonra: bir metin alanına yazılan `?` alana yazılır ve yardım açılmaz. Bir karakterin bastığı iki kısayoldan içteki çalışır, ve dıştaki onu gölgelemez.
*   **Değiştirici almaz.** Karakteri yazmak için basılanlar (Shift, AltGr) klavyenin işidir. Ctrl ya da Meta ile basılan tuş bir karakter yazmaz.
*   **Büyük ve küçük harf ayrıdır.** `PantrixShortcut('g')`, `G` yazılınca çalışmaz. Bir harfin tuşu için `Key.G` kullanılır.
*   **Kapakta kendisi yazar.** `PantrixKeycaps(help)` tek bir kapak çizer: `?`.
*   **Karakteri klavyenin düzeni söyler.** Android tuşun inişiyle birlikte o düzende yazdığı karakteri de verir (`KeyEvent.getUnicodeChar`). Önce bir aksan tuşuna basılarak yazılan harfler bir tuşun değildir, duyulmaz.

## 4. Pantrix olmadan {#without}

Kökün düğümü, `ShortcutRootNode` (`ui/foundation/.../keyboard/Shortcuts.kt`), kütüphane olmadan şöyle kurulur:

```kotlin
fun Modifier.shortcutRoot(): Modifier = this then ShortcutRootElement

private object ShortcutRootElement : ModifierNodeElement<ShortcutRootNode>() {
    override fun create() = ShortcutRootNode()
    override fun update(node: ShortcutRootNode) = Unit
    override fun hashCode() = "shortcutRoot".hashCode()
    override fun equals(other: Any?) = other === this
}

private class ShortcutRootNode : DelegatingNode(), KeyInputModifierNode, CompositionLocalConsumerModifierNode {
    private val target = delegate(
        FocusTargetModifierNode(focusability = Focusability.Always, onFocusChange = { _, state -> changed(state) })
    )

    override fun onAttach() = takeIfNothingHasIt()

    override fun onPreKeyEvent(event: KeyEvent) = false

    // Kök odaktayken Tab'ı kendisi alır ve içindekine taşır.
    override fun onKeyEvent(event: KeyEvent): Boolean {
        if (event.type != KeyEventType.KeyDown || event.key != Key.Tab || !target.focusState.isFocused) return false
        val focus = currentValueOf(LocalFocusManager)
        focus.moveFocus(FocusDirection.Enter)
        if (event.isShiftPressed) focus.moveFocus(FocusDirection.Previous)
        return true
    }

    private fun changed(state: FocusState) {
        // İçeride bir şey odaktayken kök Tab için durak değildir; başa dönmek de odağı bırakıp ilkini aradığından kök
        // odaklanabilirliğini ancak her şey yerine oturunca geri alır.
        if (state.hasFocus && !state.isFocused) target.focusability = Focusability.Never
        if (!state.hasFocus) takeIfNothingHasIt()
    }

    private fun takeIfNothingHasIt() {
        coroutineScope.launch {
            if (!target.focusState.hasFocus) {
                target.focusability = Focusability.Always
                target.requestFocus()
            }
        }
    }
}
```

Eşleşme kuralı tek satırdır:

```kotlin
val pressed = event.type == KeyEventType.KeyDown && event.key == key && event.isCtrlPressed == ctrl &&
    !event.isMetaPressed && event.isShiftPressed == shift && event.isAltPressed == alt
```

## 5. Yardımcının yapmadıkları {#limits toc="5. Yapmadıkları"}

*   **Uygulama odakta değilken.** Bir kısayol yalnızca uygulamanın penceresi odaktayken duyulur; sistem çapında bir kısayol yoktur.
*   **Ardışık kısayollar.** "G, sonra I" gibi iki basışlık kısayollar yoktur.
*   **Basılı tutmak.** Bir tuş basılı tutulup yinelenince kısayol her yinelemede yeniden çalışır; kütüphane Android'in yineleme sayısına (`nativeKeyEvent.repeatCount`) bakmaz.
*   **Sistemin kendi kısayolları.** Sistemin ayırdığı kısayollar, Meta'lı olanlar da, uygulamaya hiç gelmez.
*   **Sistemin kısayol listesi.** Android'in bir uygulamanın kısayolları için gösterdiği liste (`Activity.onProvideKeyboardShortcuts`) doldurulmaz.

## 6. Test {#testing}

```kotlin
setContent {
    Box(Modifier.testTag("field").onShortcut(PantrixShortcut(Key.K, ctrl = true)) { runs++ }.focusable())
}
onNodeWithTag("field").requestFocus()
onNodeWithTag("field").performKeyInput { withKeyDown(Key.CtrlLeft) { pressKey(Key.K) } }
```

*   Kökün odakta olup olmadığı `shortcutRoot`'un **önüne** konan bir `Modifier.onFocusChanged { … }` ile okunur: kökün kendi semantiği yoktur, `assertIsFocused` onu göremez.
*   Odağı bırakmayı `runOnIdle { … }` içinde `LocalFocusManager.current.clearFocus()` ile deneyin.
*   Bir uygulamanın testi bir düğümde bir kısayola `com.pantrixui.android:testing`'in `performShortcut(shortcut)`'ıyla basar. Bir karakter olan kısayolu Android'in kendi klavyesinde hangi tuşlardaysa onlarla yazar.

## 7. Tuzaklar {#pitfalls}

*   **Basmak odak vermez.** Dokunmatik ekranda bir `clickable`'a basmak ona odak vermez (1. bölüm). Orada bir tuş duymak için odağı bir basışla isteyen bir ekran onu her zaman alan bir düğüme, `Modifier.focusable()`'a verir; pencerenin kısayolları `shortcutRoot`'a dayanır (emülatörde, demo'nun "Panodan yapıştırmak" örneğinde, düzeltilmeden önce görüldü: [clipboard](/docs/guides/clipboard) rehberi).
*   **`focusProperties`'in sırası.** `Modifier.focusProperties { canFocus = false }` yalnızca **ondan sonra** gelen odak hedefini etkiler. `.clickable(…).focusProperties { … }` clickable'ın odak hedefini kapatmaz; önce `focusProperties`, sonra `clickable` yazılmalıdır (komut paletinin satırlarında bulundu: odak alana değil ilk satıra gidiyordu).
*   **Bir modal'ın içinde odak istemek.** Bir modal'ın içeriğindeki bir `LaunchedEffect`'te hemen istenen odak sessizce başarısız olur: pencere içeriğini yerleştirmeden bir alan odak almaz. Bir kare beklenir (`withFrameNanos {}`); Pantrix'in modal'ı da öyle yapar.

## 8. Doğrulama {#verification}

### Testler

:::table
| Test | Neyi tutar |
| :--- | :--- |
| `ui/foundation`, `ShortcutsTest` (16 test) | Yazılışı, adı olan her tuş, boşluğun dildeki adı, bir karakterin yazılması ve onu bir alanın alması, eşitlik, tam kendi değiştiricileriyle basılmak, inişin ve kalkışın odaktakine verilmemesi, çizildikten sonra değişen bir kısayol, dıştakinin kazanması, kökün içinde hiçbir şey odakta değilken odağı tutması, yan yana iki kök, Tab'ın kökü atlaması |
| `ui/components`, `CommandShortcutsTest` | Her komutun kısayolu, çalıştırılamayanın tuşunu geçirmesi |
| `ui/components`, `CommandPaletteTest` | Paletin satırlarındaki kısayolun bir durum olarak, yazıldığı gibi okunması |
:::

Testler Robolectric altında koşar (`testDebugUnitTest`).

### Emülatörde görülenler

*   Android emülatöründe (API 34, 2026-11-27) demo açılır açılmaz, hiçbir şeye dokunmadan, `adb shell input keycombination KEYCODE_CTRL_LEFT KEYCODE_K` demo'nun paletini arama alanı odakta olarak açtı.

### Doğrulanmayanlar

*   Gerçek bir donanım klavyesi: tuşlar `adb` ile gönderildi.
*   Bir karakter olan kısayol cihazda denenmedi: testlerde Android'in sanal klavyesinin tuşlarıyla yazıldı. Başka bir düzenin (Türkçe Q) karakteri başka bir tuştan vermesi sistemin belgesine dayanır.
*   Bir Chromebook, Samsung DeX ve onların kendi sistem kısayolları.
*   TalkBack'in kısayolları okuması.

## 9. Bu depoda nerede {#repository toc="9. Depoda"}

:::table
| Dosya | İçinde |
| :--- | :--- |
| `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/keyboard/PantrixShortcut.kt` | `PantrixShortcut`, tuşların adları |
| `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/keyboard/Shortcuts.kt` | `onShortcut`, `shortcutRoot` |
| `ui/components/src/main/kotlin/com/pantrixui/android/components/overlay/commandpalette/CommandShortcuts.kt` | `commandShortcuts` |
| `ui/components/src/main/kotlin/com/pantrixui/android/components/elements/keycaps/Keycaps.kt` | `PantrixKeycaps` |
| `app/src/main/kotlin/com/pantrixui/android/demo/shell/DemoCommands.kt` | Demo'nun kökü ve kendi paleti |
:::

## 10. Açık kalanlar {#open}

Ardışık kısayollar, basılı tutmanın yinelemeleri, sistemin kısayol listesi ve gerçek bir donanım klavyesiyle doğrulamak.
