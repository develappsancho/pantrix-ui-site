---
title: Boyutlandırma imleçleri
description: Jetpack Compose'da sürüklenince bir şeyi büyüten ya da küçülten bir denetimin üstünde imlecin neden kendiliğinden değişmediği, kütüphanenin bunun için ne verdiği ve nasıl test edildiği. Sorun Pantrix'e özgü değildir: iki panel arasında bir tutamacı, genişliği sürüklenen bir sütunu ya da kenarından büyütülen bir paneli olan her Jetpack Compose uygulamasında, bir fareyle kullanıldığı anda aynı biçimde görünür: bir Chromebook'ta, dokunmatik yüzeyli kapağı olan bir tablette, Samsung DeX'te.
---

Burada Compose hakkında söylenenler Compose UI 1.13.0'ın kaynaklarında okundu: `PointerIcon.kt`, `PointerIcon.android.kt` ve `AndroidComposeView.android.kt`. Doğrulanamayanlar 7. bölümde ayrıca sayılır.

## 1. Sorun {#problem}

### Belirti

*   İki panel arasındaki tutamaç fareyle sürüklenir ve panellerin genişliği değişir; ama tutamacın üstünde imleç hep oktur. Kullanıcı tutamacı ancak rastlantıyla bulur.
*   `PointerIcon.` yazınca dört seçenek çıkar: `Default`, `Crosshair`, `Text`, `Hand`. İki uçlu ok yoktur.
*   Tutamacın üstünde tutulan bir kalem, farenin imleci değişen yerde bile kendi imlecini korur.

:::sketch pointer-icons
:::

### Neden

Compose'un `PointerIcon`'u yalnızca bir arayüzdür. Hazır dört değeri Android'in sistem imleçlerinden dördüdür (`PointerIcon.android.kt`), başka herhangi biri Android'in kendisinden kurulur:

:::table
| Kurucu | İçinde tuttuğu | İki tanesi şu zaman eşittir |
| :--- | :--- | :--- |
| `PointerIcon(pointerIconType: Int)` | Sistemin imleçlerinden biri, `android.view.PointerIcon`'un bir `TYPE_…` sabitiyle: `TYPE_ARROW`, `TYPE_HAND`, `TYPE_HORIZONTAL_DOUBLE_ARROW`, … | Aynı türü tuttuklarında |
| `PointerIcon(pointerIcon: android.view.PointerIcon)` | Android'in bir imleç nesnesi: sistemin bir imleci ya da `android.view.PointerIcon.create(bitmap, hotSpotX, hotSpotY)` ile bir resimden çizilen biri | Aynı nesneyi tuttuklarında |
:::

Compose çift okların hiçbirine ad vermez; bu yüzden bir tutamaç istemedikçe ok alır. İşi büyüten iki ayrıntı vardır:

1.  **Farenin imleci, kalemin değil.** `pointerHoverIcon` yalnızca bir fareye ve bir dokunmatik yüzeye karşılık verir: düğümü `PointerType.Stylus`'u ve `PointerType.Eraser`'ı dışarıda bırakır (`PointerHoverIconModifierNode.isRelevantPointerType`). Üstünde gezinen bir kalemin kendi modifier'ı vardır, `stylusHoverIcon`; onun imlecini görünüm, Android bir imleç sorduğunda verir (`onResolvePointerIcon`).
2.  **Görünümün imleci.** Modifier görünümün `pointerIconService`'ine söyler, o da `View.pointerIcon`'u ayarlar (`Api24Impl.setPointerIcon`, API 24 ve sonrasında; bu kütüphanenin en düşüğü odur). Android onu bir fare görünümün üstündeyken çizer, yalnızca o zaman.

## 2. Çözüm {#fix}

İki çift ok bir kez, Android'in türlerinden kurulan Compose `PointerIcon`'u olarak adlandırılır; onları kullanan yer Compose'un `pointerHoverIcon` modifier'ına verir. Modifier imleci bir fare düğüme girince gösterir, çıkınca bırakır.

## 3. Pantrix ile {#with}

```kotlin
import com.pantrixui.android.foundation.platform.PantrixPointerIcons

Box(
    Modifier
        .width(12.dp)
        .fillMaxHeight()
        .pointerHoverIcon(PantrixPointerIcons.ResizeHorizontal)
        .draggable(rememberDraggableState { by -> width += with(density) { by.toDp() } }, Orientation.Horizontal)
)
```

*   `PantrixPointerIcons.ResizeHorizontal`: bir şeyi genişletmek ya da daraltmak için yana sürüklenen bir denetimin üstünde. İki panel arasındaki tutamaç.
*   `PantrixPointerIcons.ResizeVertical`: bir şeyi uzatmak ya da kısaltmak için yukarı aşağı sürüklenen bir denetimin üstünde. Biri ötekinin üstündeki iki panelin arasındaki tutamaç, bir panelin alt kenarı.

Kütüphanenin onları kullandığı yerler:

:::table
| Bileşen | Nerede |
| :--- | :--- |
| `PantrixTwoPane(onFirstSizeChange = …)` | Aralıktaki tutamaç; paneller alt alta olduğunda `ResizeVertical` |
| `PantrixListDetailScaffold(resizable = true)` | Liste ile ayrıntı arasındaki tutamaç |
| `PantrixSupportingPaneScaffold(resizable = true)` | Ana içerik ile destek paneli arasındaki tutamaç |
| Grafiklerin gezgini (`ChartZoom(navigator = true)`) | Görünen parçanın iki ucu ve bir uç sürüklenirken. Yatay bir çubuk grafiğin dik gezgininde `ResizeVertical` |
:::

`PantrixDataTable`'ın sütun ucu imleç vermez: onu hiçbir işaretçi sürüklemez, çünkü o kadar dar bir şerit parmağın yakalayacağı bir şey değildir. Klavye ve TalkBack sütunu onunla genişletip daraltır.

### 3.1. Konuma göre değişen imleç

Gezgin tek bir düğümdür: imleç onun her yerinde aynı değildir. Görünen parçanın bir ucunun üstünde yeniden boyutlandırma imleci, ortasında ve dışında oktur. Bunun için işaretçinin konumu dinlenir ve imleç bir durumdan okunur:

```kotlin
var hovered by remember { mutableStateOf<Grip?>(null) }
Box(
    Modifier
        .pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent()
                    val x = event.changes.first().position.x
                    hovered = if (event.type == PointerEventType.Exit) null else gripUnder(x)
                }
            }
        }
        .pointerHoverIcon(if (held ?: hovered != null) PantrixPointerIcons.ResizeHorizontal else PointerIcon.Default)
)
```

Fare düğümün üstündeyken imleç değişirse Compose yenisini hemen gösterir (`HoverIconModifierNode.icon`'un ayarlayıcısı). Sürüklenen uç (`held`) sürükleme bitene kadar tutulur: uç bir sınırda durup fare ondan uzaklaşsa da imleç yeniden boyutlandırma imleci kalır.

### 3.2. Klavye ve ekran okuyucu

İmleç yalnızca fareyi tutana söyler. Gerçek bir tutamaç klavyeye ve TalkBack'e de açıktır: odak alır, ok tuşlarıyla adım adım, Home ve End ile uçlarına gider, TalkBack'e ayarlanabilen bir değer olarak söylenir (`progressBarRangeInfo` ve `setProgress`). `PantrixTwoPane`'in ve iki iskeletin tutamacı böyledir; demo'nun "Platform ve sistem" sayfasındaki, yalnızca imleci gösteren örnek bunları yazmaz.

## 4. Pantrix olmadan {#without}

### 4.1. İki imleç

```kotlin
package com.example.pointer

import androidx.compose.ui.input.pointer.PointerIcon

object ResizePointers {
    val Horizontal: PointerIcon = PointerIcon(android.view.PointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW)
    val Vertical: PointerIcon = PointerIcon(android.view.PointerIcon.TYPE_VERTICAL_DOUBLE_ARROW)
}
```

### 4.2. Kalem de

Üstünde gezinen bir kalem aynı imleci ikinci modifier'dan alır:

```kotlin
Modifier
    .pointerHoverIcon(ResizePointers.Horizontal)
    .stylusHoverIcon(ResizePointers.Horizontal)
```

Pantrix'in tutamaçları şimdilik yalnızca `pointerHoverIcon` verir: üstlerindeki bir kalem kendi imlecini korur (6. bölüm).

## 5. Test {#testing}

İmleç semantikte değildir: bir test onu `SemanticsProperties` ile okuyamaz. Ama `pointerHoverIcon`'un kurduğu öğe bir `data class`'tır (`PointerHoverIconModifierElement`), eşitliği imlecinkidir; düğümün modifier'ları arasında aranabilir:

```kotlin
fun SemanticsNodeInteraction.showsPointer(icon: PointerIcon): Boolean =
    fetchSemanticsNode().layoutInfo.getModifierInfo().any { it.modifier == Modifier.pointerHoverIcon(icon) }

onNodeWithTag("ListDetailHandle_mail").showsPointer(PantrixPointerIcons.ResizeHorizontal)
```

Bunun için modifier etiketle aynı düğümde olmalıdır: `pantrixTestTag` ve `pointerHoverIcon` aynı `Box`'ta. Konuma göre değişen bir imleç için fare önce oraya götürülür:

```kotlin
onNodeWithTag(NAVIGATOR).performMouseInput { moveTo(Offset(x, centerY)) }
waitForIdle()
assertTrue(onNodeWithTag(NAVIGATOR).showsPointer(PantrixPointerIcons.ResizeHorizontal))
```

İmlecin kendisinin Android'in çift oku olduğu da sınanır: bir türden kurulan imleç aynı türden kurulan bir başkasına eşittir.

```kotlin
assertEquals(
    PointerIcon(android.view.PointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW),
    PantrixPointerIcons.ResizeHorizontal
)
```

## 6. Tuzaklar {#pitfalls}

*   **Parmak.** Dokunmatik ekranın imleci yoktur; modifier bir şey yapmaz. Parmağın sürüklediği bir tutamaç parmak genişliğindedir: `PantrixTwoPane`'inki ve iskeletlerinki varsayılan olarak 48dp'dir, Android'in dokunma hedefi.
*   **Kalem.** `pointerHoverIcon` kalemi dışarıda bırakır, imleci ona `stylusHoverIcon` verir. Pantrix'in tutamaçları bunu henüz vermez: üstlerindeki bir kalem oku korur.
*   **Android'de fare.** Android imleci yalnızca bir fare ya da dokunmatik yüzey varken çizer: bir Chromebook, Samsung DeX, fareli bir tablet. Emülatörün penceresi bilgisayarın faresini dokunuş olarak gönderir ve imleç orada görünmez.
*   **Ata önce gelir.** `pointerHoverIcon(…, overrideDescendants = true)` olan bir ata, altındaki her imleci bastırır.
*   **Sürüklerken düğümden çıkmak.** İmleç Compose'un `Enter` ve `Exit` olaylarıyla gösterilir ve bırakılır. Basılı bir fare düğümden çıkınca `Exit`'in ne zaman geldiği doğrulanmadı (7. bölüm); sürüklenen ucu kendisi tutan gezgin bundan etkilenmez.
*   **Her cihaz kendininkini çizer.** `TYPE_HORIZONTAL_DOUBLE_ARROW` bir türdür; resmi sistemindir (`android.view.PointerIcon.getSystemIcon`), bir üreticinin arayüzü onu başka çizebilir.

## 7. Doğrulama {#verification}

### Testler

:::table
| Ne | Test | Modül |
| :--- | :--- | :--- |
| Android'in çift okları | `PantrixPointerIconsTest.the_resize_pointers_are_the_system_s_double_arrows` | `ui/foundation` |
| Bir çiftin tutamacı, yana ve yukarı aşağı | `TwoPaneHandleTest.a_pair_has_a_handle_only_where_its_size_is_asked_for`, `stacked_the_handle_lies_across_and_down_makes_the_first_taller` | `ui/components` |
| Liste ile ayrıntının tutamacı | `ListDetailScaffoldTest.the_handle_makes_the_list_wider_and_narrower` | `ui/components` |
| Destek panelinin tutamacı | `SupportingPaneScaffoldTest.the_handle_makes_the_supporting_pane_wider_and_narrower` | `ui/components` |
| Sütun ucunda imleç de sürükleme de yok | `DataTableTest.a_finger_does_not_drag_a_header_s_end_and_a_keyboard_still_moves_it` | `ui/components` |
| Gezginin uca göre değişen, sürüklerken tutulan imleci | `ChartZoomToolsTest.a_pointer_over_an_end_of_the_part_in_view_is_one_that_resizes`, `ChartTurnedZoomTest.the_part_in_view_is_dragged_down_the_navigator_of_a_horizontal_chart` | `ui/components` |
:::

Testler Robolectric altında koşar (`testDebugUnitTest`).

### Kaynakta okunanlar

*   `pointerHoverIcon` kalemi ve silgiyi dışarıda bırakır, `stylusHoverIcon` yalnızca onları alır (`PointerIcon.kt`).
*   Görünüm `View.pointerIcon`'u API 24'ten başlayarak ayarlar, bir kaleme imlecini `onResolvePointerIcon`'da verir (`AndroidComposeView.android.kt`).

### Doğrulanmayanlar

*   İmlecin fareli ya da dokunmatik yüzeyli bir cihazda nasıl göründüğü. Emülatörün penceresi fareyi dokunuş olarak gönderir, `adb shell input` üstünde gezinme üretmez; testler Compose'a hangi imlecin verildiğini denetler, sistemin onu nasıl çizdiğini değil.
*   Basılı bir fare düğümden çıkınca Compose'un `Exit`'i hemen mi, bırakılınca mı gönderdiği.

## 8. Bu depoda nerede {#repository toc="8. Depoda"}

*   API: `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/platform/PantrixPointerIcons.kt`.
*   Onu kullananlar: `container/common/PaneHandle.kt` (`PaneHandle`; `PantrixTwoPane`'in, `PantrixListDetailScaffold`'un ve `PantrixSupportingPaneScaffold`'un tutamacı), `chart/cartesian/PlotNavigator.kt` (`navigatorIcon`) ve `NavigatorHand.kt` (`held`).
*   Testin yardımcısı: `ui/components/src/test/kotlin/com/pantrixui/android/components/TestSupport.kt`, `showsPointer`.
*   Demo: "Platform ve sistem" sayfasının "Yeniden boyutlandırma imleci" örneği (`app/src/main/kotlin/com/pantrixui/android/demo/samples/PlatformSamples.kt`).
