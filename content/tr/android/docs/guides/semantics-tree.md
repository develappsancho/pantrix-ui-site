---
title: Küçük bir semantik ağaç
description: Çok satırlı bir ekranın Android'in erişilebilirlik ağacına neler koyduğu, TalkBack'in bu yüzden bir satırı neden parça parça okuduğu ve bir test sürücüsünün neden ekrandan çok daha uzun bir ağaç okuduğu, ağacın nasıl küçük tutulduğu ve nasıl ölçüldüğü. Sorun Pantrix'e özgü değildir: bir ekranda aynı anda yüzlerce semantik düğüm kuran her Jetpack Compose uygulamasında aynı şekilde görülür.
---

Burada söylenenlerin hangisinin emülatörde görüldüğü, hangisinin Google'ın Compose UI'ının kaynağında okunduğu ve hangisinin doğrulanmadığı 6. bölümde ayrı ayrı yazılıdır.

## 1. Sorun {#problem}

:::aside semantics-tree
### Belirti

*   TalkBack bir satırın her yazısında durur: bir müşterinin adı, sonra şehri, sonra tutarı; tek bir şey için üç kaydırma.
*   `Column` olarak yazılan uzun bir sayfa her satırı ekranın dışındakileri de ağaca koyar: pencerenin ağacını okuyan bir test sürücüsü (UiAutomator, Maestro) hepsini okur, ekran okuyucunun okuma sırası da kimsenin görmediği satırlardan geçer.
*   Bir yazıyı arayan test onu parça parça ya da iki kez bulur: bir kez satırda, bir kez ekranın dışındaki bir satırda.
:::

### Neden

Compose, semantik ağacı Android'in erişilebilirlik hizmetlerine görünümün erişilebilirlik temsilcisiyle (`AndroidComposeViewAccessibilityDelegateCompat`) verir:

*   **Kurulan her düğüm ağacın bir düğümüdür.** Bileşimin tuttuğu, yalnızca ekranda olan değil, içindedir: bir `Column`'daki yüzlerce satır ekranın dışında da ağaçtadır.
*   **Bir şey söyleyen her düğüm bir duraktır.** Bir satırın birleştirilmemiş yazıları tek tek okunur, her biri TalkBack'in kaydırmasında ayrı bir duraktır.
*   **Ağaç istendikçe okunur.** Bir hizmet gerek duyduğu düğümleri, bir test sürücüsü hepsini ister; ikisi de okurken ekranı takıltmaz (6. bölüm), ama okudukları kurulanın uzunluğundadır.

## 2. Çözüm {#fix}

Ağaç küçük tutulur. Etkisi en büyükten başlayarak üç yol vardır:

:::table
| Yol | Ne yapılır | Ne kazandırır |
| :--- | :--- | :--- |
| Yalnızca görüneni kurmak | Uzun içerik bir `Column` değil, `LazyColumn` ya da `LazyVerticalGrid` olur | Ağaçta yalnızca ekrandaki satırlar olur; ekran ne kadar uzun olursa olsun düğüm sayısı ekranın tuttuğu kadardır |
| Tek şey olanı birleştirmek | Tek bir şey söyleyen satır, bir ad ve değeri, bir hücre `Modifier.semantics(mergeDescendants = true) {}` alır | TalkBack onu tek parça, tek durak olarak okur |
| Okunmayacak olanı çıkarmak | Yalnızca süs olan bir şekil, aynı şeyi söyleyen bir yazının yanındaki simge `Modifier.clearAndSetSemantics {}` alır | O düğüm ve altındakiler ağaçtan çıkar |
:::

Üç ayrıntı:

:::table
| # | Ayrıntı | Ne yapılır |
| :--- | :--- | :--- |
| 1 | Birleştirilen düğüm bütün okunur: birleştirilen çok yazılı bir kart tek uzun bir okumadır | Kısa olan birleştirilir: bir satır, bir hücre. Çok yazılı bir kartın tamamı değil |
| 2 | Birleştiren bir düğümün içindeki bir test etiketi birleşik ağaçta yoktur | Test onu `useUnmergedTree = true` ile bulur |
| 3 | Tembel listede ekrandan çıkan satır bileşimden de çıkar | Satırın `rememberSaveable` ile tuttuğu geri gelir; düz `remember` ile tuttuğu yeniden başlar. Odak alan bir satır bir çubuğun arkasında kalmasın diye satırlar listenin payını söyler ([scroll-padding](/docs/guides/scroll-padding) rehberi) |
:::

## 3. Pantrix ile {#with}

### 3.1. Bir listenin sayfası

Uzun bir sayfa `PantrixLazyPageScaffold`'dur: başlığı ve üst kısmı listenin ilk satırlarıdır, satırları göründükçe kurulur. İçerik listenin payını `contentPadding` olarak alır (`LazyPageScope`); her satır bunu söyler ki klavyeyle odak alan bir satır alttaki bir çubuğun arkasında kalmasın:

```kotlin
PantrixLazyPageScaffold(title = "Siparişler") {
    val shown = Modifier.scrollPadding(contentPadding)
    items(orders, key = { it.id }) { order -> OrderRow(order, shown) }
}
```

Kendi listesini kuran bir sayfada `PantrixPageScaffold(scroll = PageScroll.None)` aynı payı `contentPadding` olarak verir; satırlar onu aynı biçimde söyler.

### 3.2. Data table

`PantrixDataTable`'da bir hücre tek düğüm olarak okunur; tablonun dar ekranda dönüştüğü listede bir kaydın her satırı da, kolonun adı değeriyle. Bir hücrenin basılacak bir şeyi, bir düğme, kendi başına okunur. Satırına basılan (`onRowClick`) bir tablo satırı zaten tek bir düğme olarak okur. Bir hücrenin içine konan bir şeyin test etiketi `useUnmergedTree = true` ile bulunur.

## 4. Pantrix'siz {#without}

Aynı iki adım herhangi bir Compose projesinde:

```kotlin
@Composable
fun OrderLine(name: String, value: String) {
    // Bir ad ve değeri: tek şey, TalkBack için tek durak.
    Row(Modifier.semantics(mergeDescendants = true) {}) {
        Text(name)
        Text(value)
    }
}

@Composable
fun OrdersScreen(orders: List<Order>) {
    // Yalnızca ekrandaki siparişler kurulur.
    LazyColumn {
        items(orders, key = { it.id }) { order -> OrderCard(order) }
    }
}
```

## 5. Ölçmek {#measuring}

### 5.1. Testte düğümleri saymak

Bir ekranın düğüm sayısı bir testte sayılır ve bir sınırda tutulur; ekran büyüdükçe kendiliğinden büyümez:

```kotlin
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.semanticsNodeCount(useUnmergedTree: Boolean = false): Int {
    fun count(node: SemanticsNode): Int = 1 + node.children.sumOf { count(it) }
    return count(onRoot(useUnmergedTree).fetchSemanticsNode())
}

@Test
fun the_orders_screen_keeps_its_tree_small() = runComposeUiTest {
    setContent { AppTheme { OrdersScreen(orders = sampleOrders(500)) } }
    val count = semanticsNodeCount()
    assertTrue(count < 300, "the orders screen holds $count semantics nodes")
}
```

Birleşik ağacın sayısı TalkBack'in durduğu yerlere yakındır; birleşmemiş ağacınki (`useUnmergedTree = true`) kurulan her düğümdür.

### 5.2. Bir cihazda

Pencerenin ağacı bir test sürücüsünün okuduğu gibi okunur ve düğümleri sayılır; kareler sayfa kayarken okunur:

```bash
adb shell uiautomator dump /sdcard/window.xml && adb shell cat /sdcard/window.xml | grep -o '<node ' | wc -l
adb shell dumpsys gfxinfo <package> reset
adb shell dumpsys gfxinfo <package>
```

## 6. Doğrulama {#verification}

### Görülenler

Android emülatöründe (API 34, 411dp'lik bir telefon, 2026-11-27), demo'nun hata ayıklama derlemesinde, Data Table sayfasında, on altı örnekli tembel bir sayfada:

:::table
| Okuma | Pencerenin ağacındaki düğümler | Kareler, ortanca | %99'luk dilim |
| :--- | :--- | :--- | :--- |
| Ağacı okuyan yok | 137 | 17 ms | 34 ms |
| Döngüde `uiautomator dump` | 137 | 17 ms | 34 ms |
:::

*   Sayfa `adb shell input swipe` ile on iki kez aşağı, on iki kez yukarı kaydırıldı, bir kez ağacı okuyan hiçbir şey yokken, bir kez yanında döngüde `uiautomator dump` koşarken: kareler aynıydı. Bir döküm iki saniye kadar sürdü.
*   Ağaç ekranın gösterdiğini tuttu: sayfanın örnekleri göründükçe kurulur.

### Testler

*   `DataTableTest.a_cell_and_a_record_s_line_are_each_read_as_one_thing`: bir tablonun hücresi yazısını, listedeki bir kaydın satırı kolonun adını ve değeri, satırına basılan bir kayıt hepsini tutar.
*   `PageScaffoldTest.what_takes_the_focus_in_a_list_s_page_is_shown_above_the_bar_at_its_foot`: bir listenin sayfası satırlarına payını verir, odak alan bir satır alttaki çubuğun üstünde durur.
*   `DemoPagesTest`: demo'nun her sayfası tembel listede, her örnek sırayla ekrana getirilerek, iki dilde çizilir.

### Doğrulanmayanlar

*   Bir hücrenin tek parça okunduğu TalkBack ile dinlenmedi: `uiautomator`'ın ağacında yazılar hâlâ hücrenin çocukları olarak görünür.
*   Aynı örneklerin `Column` olarak yazılmış bir sayfası tembel olanın yanında ölçülmedi.

## 7. Bu depoda nerede {#repository toc="7. Depoda"}

:::table
| Ne | Nerede |
| :--- | :--- |
| Demo'nun tembel sayfası | `app/src/main/kotlin/com/pantrixui/android/demo/page/ComponentPage.kt` (`ComponentPage`) |
| Data Table'ın hücresi ve kaydın satırı | `ui/components/src/main/kotlin/com/pantrixui/android/components/data/datatable/DataTableBody.kt` (`BodyCell`), `DataTableList.kt` (`RecordLine`) |
| Bir listenin sayfası ve payı | `ui/components/src/main/kotlin/com/pantrixui/android/components/container/page/PageScaffold.kt` (`ListBody`), `LazyPageScope` (`PageAction.kt`) |
| Testler | `DataTableTest`, `PageScaffoldTest` (`ui/components/src/test`), `DemoPagesTest` (`app/src/test`) |
:::
