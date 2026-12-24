---
title: Uygulamanın kendi modal katmanı
description: Android'de bir uygulamanın kendi modal katmanını (bütün pencerenin üstünde bir perde ve onun üstünde uygulamanın çizdiği içerik) kurmasının neden Compose'un Dialog'unun kendiliğinden verdiği kararları geri almak demek olduğu, kütüphanenin bunun için ne verdiği ve nasıl sınandığı. Sorun Pantrix'e özgü değildir: bir dialog'un ya da bir sheet'in çizmediği bir katman (kendi süzgeçleri olan bir arama, büyük gösterilen bir resim, telefonu dolduran bir düzenleyici) isteyen her Jetpack Compose uygulamasında aynı şekilde görülür.
---

Compose hakkında burada söylenen her şey Google'ın Compose UI 1.13'ünün kaynaklarında (`DialogProperties`, `AndroidDialog`) okunmuş ya da bu depoda koşan bir testte görülmüştür; hangisinin nerede görüldüğü 7. ve 8. bölümlerde yazılıdır.

## 1. Sorun {#problem}

:::aside modal
### Belirti

*   Compose'un `Dialog`'u Android'de kendi penceresidir: arkasını kendisi karartır, kendi animasyonuyla açılır, varsayılan bir genişliğe sığar ve sistem çubuklarının simgelerini kendisi seçer.
*   `Dialog` kapatılınca hemen gider: içeriğin bir çıkış hareketi yoktur.
*   Bir `Popup(focusable = true)` Escape'i ve geriyi alır, ama bir modalın geri kalanını vermez: perde, perdeye basınca kapanmak, TalkBack için bir "Kapat", odağın içerikte kalması ve kapanınca geri dönmesi, katlanmadan kaçınmak.
*   Kendi katmanını kuran her uygulama bunları yeniden yazar ve yeniden sınar.
:::

### Neden

`Dialog`'un Android'de kendisi karar verdiği şeyler vardır (Compose UI 1.13, `DialogProperties` ve açtığı pencere):

:::table
| `Dialog` neye kendisi karar verir | Kapatmak için |
| :--- | :--- |
| Pencerenin karartması (`FLAG_DIM_BEHIND`) | `window.clearFlags(FLAG_DIM_BEHIND)` |
| Açılış animasyonu | `window.setWindowAnimations(0)` |
| Varsayılan genişlik | `usePlatformDefaultWidth = false` |
| Sistem çubuklarının içinde kalmak | `decorFitsSystemWindows = false` |
| Çubukların simgeleri | `WindowCompat.getInsetsController(window, view)` ile çubukların görünüşü |
:::

Bunlar kapatılınca katman boş bir yüzeydir: perdeyi, içeriğin yerini, hareketi ve odağı uygulama kendisi kurar.

## 2. Çözüm {#fix}

Bileşenlerde (`com.pantrixui.android.components.overlay.modal`):

1.  **`PantrixModal(visible, onDismissRequest, …) { content }`**: bütün pencerenin üstünde bir perde ve onun üstünde uygulamanın içeriği. `PantrixDialog`'un, `PantrixSheet`'in ve `PantrixCommandPalette`'in üstünde durduğu katmandır.
2.  **`ModalPosition`**: içeriğin yeri ve nasıl girip çıktığı. `Center` pencerenin ortası, `Top` üstüne yakın: alanı yerinde kalan bir arama.

Modal içeriğe dolgu, şekil ya da genişlik vermez: içerik kendini çizer. Gerisi modalındır:

*   Geri, Escape ve perdeye basmak `onDismissRequest`'i çağırır; modal kendini kapatmaz, `visible`'ı çağıran kapatır. İçerik temanın hareketiyle girer ve çıkar; çıktıktan sonra hiçbir şey kurulmaz.
*   Odak WAI-ARIA'nın dialog kalıbına uyar: klavyeyle açılınca içeriğin ilk denetimine geçer ve Tab içeride döner; dokunarak açılınca olduğu yerde kalır. Kapanınca eski yerine döner. Altındaki uygulama odak halkası çizmez.
*   TalkBack açılırken `paneTitle`'ı duyar, sonra içeriği, en son da perdeye basmak kapatıyorsa tek bir "Kapat" eylemi olarak perdeyi.
*   Bir katlanma pencereyi bölüyorsa içerik açıldığı yarıda kalır; bir `PantrixWindowFrame`'in içinde açılan modal o çerçeveyi penceresi sayar.

## 3. Pantrix ile {#with}

### 3.1. Üstte bir arama

```kotlin
var searching by rememberSaveable { mutableStateOf(false) }
PantrixModal(
    visible = searching,
    onDismissRequest = { searching = false },
    position = ModalPosition.Top,
    paneTitle = stringResource(R.string.search),
    tagKey = "search"
) {
    PantrixSurface(Modifier.widthIn(max = 640.dp), shape = PantrixTheme.shapes.lg, elevation = 8.dp) {
        SearchPanel(onOpen = { searching = false })
    }
}
```

*   `margin` içerikle pencerenin güvenli alanı arasında bırakılan boşluktur (temanın `xl` adımı, 24dp); perdenin parçasıdır: içeriğin hemen yanına basmak da kapatır.
*   Kapatma bir kez bildirilir: `Modal` olayı, `dismiss`, `via` ile (`scrim` ya da `back`).

### 3.2. Telefonda bir sayfa

```kotlin
PantrixModal(
    visible = editing,
    onDismissRequest = { editing = false },
    margin = PaddingValues(),
    paneTitle = stringResource(R.string.edit_note),
    scrimColor = PantrixTheme.colors.background,
    tagKey = "editor"
) {
    NoteEditor(Modifier.fillMaxSize(), onDone = { editing = false })
}
```

Boşluksuz bir `margin`, kendini dolduran bir içerik ve temanın arka planı olan bir perde modalı bir sayfa yapar: içerik güvenli alanı doldurur, sistem çubuklarının arkası da arka planın rengindedir.

### 3.3. Karar isteyen

`dismissOnScrimClick = false` ve `dismissOnBack = false` modalı yalnız içindeki bir düğmeyle kapanır yapar; perde o zaman TalkBack'in geçip gittiği bir dolgudur.

### 3.4. Basışı alttakine bırakan

Modalın tersi: yan yana birkaç popover açan bir süzgeç satırında dışarı basış hem popover'ı kapatsın hem bastığı şeye ulaşsın istenir, tek basışta birinden ötekine geçilir. Odağı alan bir `Popup` bu basışı yutar: ilk basış yalnızca kapatır. `PantrixPopover(passesPresses = true)` basışı geçirir, klavye yine popover'dadır:

```kotlin
PantrixPopover(
    visible = open == "date",
    onDismissRequest = { if (open == "date") open = null },
    anchor = { PantrixButton(text = stringResource(R.string.date), onClick = { open = "date" }) },
    passesPresses = true
) { DateChoices() }
```

Kütüphanesiz bir projede bunun ayarı popup penceresinin bayraklarıdır: `PopupProperties(flags = FLAG_WATCH_OUTSIDE_TOUCH or FLAG_NOT_TOUCH_MODAL, …)`, klavye popover'da kalsın diye `FLAG_NOT_FOCUSABLE`'sız. Kapanmayı isteyen geri çağrı alttaki basıştan sonra gelebilir: `onDismissRequest` yalnızca kendi popover'ı açıksa kapatmalıdır, yoksa yeni açılanı kapatır.

## 4. Pantrix'siz {#without}

Aşağıda kütüphanesiz bir projeye kopyalanabilecek en kısa hâl var; perdeyi, geriyi ve hareketi verir, odak tuzağını ve katlanmayı vermez. Pantrix'in kodu (`ui/components/src/main/kotlin/com/pantrixui/android/components/overlay/modal/`) aynısını testleri ve uç durumlarıyla yapar.

```kotlin
@Composable
fun AppModal(visible: Boolean, onDismiss: () -> Unit, content: @Composable () -> Unit) {
    val shown = remember { MutableTransitionState(false) }
    shown.targetState = visible
    if (!visible && shown.isIdle && !shown.currentState) return
    Dialog(
        onDismissRequest = onDismiss,
        // Pencerenin karartmasını ve animasyonunu da kapatın (1. bölümdeki tablo).
        properties = DialogProperties(usePlatformDefaultWidth = false, dismissOnClickOutside = false)
    ) {
        AnimatedVisibility(shown, enter = fadeIn(), exit = fadeOut()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.4f))
                    .pointerInput(onDismiss) { detectTapGestures { onDismiss() } },
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.pointerInput(Unit) {}) { content() }
            }
        }
    }
}
```

*   Bir çıkış hareketi için katman içerik çıkana dek kurulu kalmalıdır: `visible` false olur olmaz değil, geçiş bitince döner.
*   İçerikteki `pointerInput(Unit) {}` içeriğe basmanın perdeye ulaşmasını önler.

## 5. Yardımcının yapmadıkları {#limits toc="5. Yapmadıkları"}

*   **İçeriğin yüzeyi.** Modal dolgu, şekil, gölge ya da genişlik vermez; bir kart ya da sayfa içeriğin işidir.
*   **Sürükleyerek kapatmak.** Aşağı çekip kapatmak `PantrixSheet`'indir; modalın kendisi sürüklenmez.
*   **Bir kenardan kayarak gelmek.** `ModalPosition` yalnız ortayı ve üstü verir; bir kenardan gelen katman bir sheet'tir.

## 6. Test etmek {#testing}

*   Modal açıkken içerik bir dialog düğümünün içindedir (`isDialog()`); içerik `Modal_<tagKey>` etiketiyle bulunur.
*   Modalın penceresi içeriğini ilk karesinden sonra gösterir: Robolectric'te bir test içeriği aramadan önce saati açılıştan sonra yarım saniye ilerletir (`advanceTimeBy(500)`).
*   Perdeye basmak pencerenin köşesine basmaktır: `onNode(isDialog()).performTouchInput { click(Offset(1f, 1f)) }`. Escape odaklı bir denetimden gönderilir: `onNodeWithTag(…).requestFocus()` ve `performKeyInput { pressKey(Key.Escape) }`.
*   Kapatmanın nasıl geldiği analitik olayında okunur: `RecordingAnalytics().eventsOf("Modal")`, `props["via"]`.

## 7. Tuzaklar {#pitfalls}

*   **Bir Popup modal değildir.** `Popup(focusable = true)` Escape'i ve geriyi alır, ama Pantrix'in modal katmanı (`PantrixModalLayer`) değildir: altındaki Pantrix denetimleri odak halkalarını çizmeye devam eder.
*   **Klavyeyle açılan modalın ilk odağı.** İlk denetim yerleşimden sonra belli olur: odak bir kare bekleyip öyle istenir. Bileşen kurulurken istenen odak, içerik henüz yerleşmediği için yanlış denetime gidebilir.
*   **Pencerenin ilk karesi.** Bir dialog'un penceresi ilk karelerini açılırken harcar: kurulumla başlayan bir giriş hareketi modal ekrana gelmeden biter. Pantrix girişi pencerenin ilk çiziminden bir kare sonra, en geç yarım saniyede başlatır.
*   **Çubukların simgeleri.** Modalın penceresi sistem çubuklarının üstünde durur ve simgelerini kendisi seçer; söylenmezse açık simgeler gösterir: açık bir uygulamanın üstündeki gri perdede saat beyaz kalır. Pantrix onlara temanınkini verir.

## 8. Doğrulama {#verification}

### Testler

:::table
| Ne | Nerede |
| :--- | :--- |
| Kapalıyken hiçbir şey kurulmaması, pencerenin başlığı, ortada durmak, boşluk, perdenin rengi ve ona basmak, TalkBack için "Kapat", Escape, ilk odak, Tab'ın içeride dönmesi, odağın geri dönmesi, altındaki uygulamanın halkası, çıkış hareketi, azaltılmış hareket | `ModalTest` (Robolectric) |
| Herkese açık modalın etiketi, olayları, üstte ve ortada durmak, varsayılan boşluk ve boşluksuz sayfa, perdenin rengi `TOLD_APART`'ta | `PantrixModalTest` (Robolectric) |
| Pencere: kendi karartmasının ve animasyonunun olmaması, ilk kareyi en çok yarım saniye beklemek, ekran kadar büyüklük, geri, perde, otomasyona açılan etiketler | `DialogTest` (Robolectric; aynı kabuk) |
| Görünüş: üstte ve ortada içerik, açık ve koyu tema | `ComponentScreenshotTest.modal` (Robolectric) |
:::

### Elle bakılanlar

*   **Android emülatöründe (API 34, 411dp'lik bir telefon), 2026-11-27:** demo'nun `flows/overlays/modal.yaml` Maestro akışı geçti: arama pencerenin üstünde, perdenin üstünde açılır ve bir sonuç kapatır; karar isteyen modal, içindeki bir düğme seçilene kadar kalır.

### Doğrulanmayanlar

*   TalkBack'in sesi, bir tablette ve tabletin masaüstü kipinde elle açıp kapatmak.

## 9. Bu depoda nerede {#repository toc="9. Depoda"}

*   Bileşenler: `ui/components/src/main/kotlin/com/pantrixui/android/components/overlay/modal/` (`PantrixModal.kt`, kabuk `Modal.kt`, yerleri `ModalPlacement.kt`, çerçeve `ModalRoom.kt`, pencere `ModalWindow.kt`).
*   Demo: `app/src/main/kotlin/com/pantrixui/android/demo/samples/ModalSamples.kt`.

## 10. Açık kalanlar {#open}

Yok.
