---
title: Bir dilin alfabesine göre sıralama
description: Kotlin'in sorted()'ıyla sıralanan bir ad listesinin neden dilin alfabesinde olmadığı, bunun için kütüphanenin ne verdiği ve nasıl sınandığı. Sorun Pantrix'e özgü değildir: sorted() ya da sortedBy { it.name } ile ad, şehir, başlık sıralayan her Kotlin projesinde aynı şekilde görülür.
---

Burada söylenenlerin hangisinin bu depoda koşan bir testte ya da emülatörde görüldüğü ve hangisinin doğrulanmadığı 7. bölümde ayrı ayrı yazılıdır.

## 1. Sorun {#problem}

:::aside text-order
### Belirti

*   Türkçe bir müşteri listesi `sortedBy { it.name }` ile sıralanır. "Çelik", "Öztürk", "Şahin" ve "İpek" listenin sonuna, "Zeynep"in arkasına düşer.
*   "ılık", "iğne"nin **arkasına** gelir; Türk alfabesinde `ı`, `i`'den önce gelir.
*   Büyük harfle başlayan her ad, küçük harfle başlayan her addan önce gelir: "Zeynep", "ada"dan önce.
*   Sıra her cihazda aynıdır; bu yüzden başka bir telefonda denenerek fark edilmez.

```kotlin
listOf("zeytin", "şeker", "öğle", "iğne", "ılık", "çilek", "Çay", "cam").sorted()
// [cam, iğne, zeytin, Çay, çilek, öğle, ılık, şeker]
```
:::

### Neden

Kotlin'de iki metni karşılaştırmak (`String.compareTo`) harflerin Unicode'daki numaralarına bakar. Bu her yerde aynı sonucu veren, hızlı ve hiçbir dilin alfabesi olmayan bir sıradır: büyük harflerin numaraları küçük harflerinkinden küçüktür, `ç` (231), `ö` (246), `ş` (351) ve `ı` (305) `z`'den (122) büyüktür.

Bir dilin alfabesine göre sıralamak "collation" denen ayrı bir iştir ve Kotlin'in kendi kitaplığında bunun için bir şey yoktur. Android'de iki kez vardır:

:::table
| Araç | Nerede | Arkasında |
| :--- | :--- | :--- |
| `java.text.Collator` | Her API düzeyinde | Sistemin bildiği her dilin kurallarıyla ICU |
| `android.icu.text.Collator` | API 24 ve sonrası | ICU'nun kendisi |
:::

İki kestirme yolun ikisi de yetmez:

1.  **`lowercase()` ile karşılaştırmak.** Büyük harfi çözer, alfabeyi çözmez: `ç` yine `z`'den sonra gelir.
2.  **`String.CASE_INSENSITIVE_ORDER`.** Büyük harfleri dile göre değil harflerin numaralarına göre katlar: alfabe Unicode'unki kalır.

## 2. Çözüm {#fix}

Android'in sıralayıcısını, her dil için bir kez kurulan tek bir `Comparator<String>`'in arkasına koymak.

Üç karar tutulur, bir liste okurun beklediği sırada olsun diye:

*   **Büyük ve küçük harf eşittir.** "ada" ile "Ada" yan yana durur. Kotlin'in `sortedWith`'i eşitleri geldikleri sırada bıraktığından sıralama kararlıdır.
*   **Aksanlar ayrılır.** "resume", "résumé"den önce gelir.
*   **Rakamlar harf gibidir.** "10", "9"dan önce gelir. Sayı olarak sıralanacak olan sayıyla sıralanır.

## 3. Pantrix ile {#with}

`PantrixLocale.textOrder()` o dilin karşılaştırıcısını verir; `rememberTextOrder()` bir composition içinde temanın dilininkini tutar.

```kotlin
// Bir composition'ın dışında
val order = PantrixLocale.Turkish.textOrder()
val sorted = customers.sortedWith(compareBy(order) { it.name })

// Bir composition'da: temanın diline göre, dil değişmedikçe aynı nesne
val order = rememberTextOrder()
val sorted = remember(customers, order) { customers.sortedWith(compareBy(order) { it.name }) }
```

`PantrixDataTable`'ın yazı sütunu onu doğrudan alır:

```kotlin
val order = rememberTextOrder()
val columns = remember(order) {
    listOf(
        DataTableColumn.text<Customer>(key = "name", header = name, sortable = true, textOrder = order) { it.name }
    )
}
PantrixDataTable(rows = remember(customers, sort) { customers.sortedWith(sort.comparator(columns)) }, columns = columns)
```

`textOrder` verilmeyen bir yazı sütunu eskisi gibi, harflerin numaralarıyla ve büyük küçük harf ayırmadan sıralar.

**Karşılaştırıcıyı tutun.** Bir karşılaştırıcıyı kurmak bedava değildir ve bir sıralama onu binlerce kez sorar. Bir composition'ın dışında bir alanda, içinde `rememberTextOrder()` ile tutulur; her karşılaştırmada yeniden kurulmaz.

## 4. Pantrix'siz {#without}

```kotlin
fun textOrder(languageTag: String): Comparator<String> {
    val collator = Collator.getInstance(Locale.forLanguageTag(languageTag))
    collator.strength = Collator.SECONDARY // aksanları ayırır, büyük harfleri ayırmaz
    return Comparator { first, second -> collator.compare(first, second) }
}
```

`Collator`: `java.text`; `Locale`: `java.util`. Android'in hiçbir şey bilmediği bir etiket hatasız genel kurala döner.

## 5. Yardımcının yapmadıkları {#limits toc="5. Yapmadıkları"}

*   **Sunucunun sırasını vermez.** Sıra sisteminkidir ve sistemler her dilin her harfinde anlaşmaz. Tam olarak bir sunucunun sırasında olması gereken bir liste (sayfa sayfa gelen bir tablo) sunucuda sıralanır.
*   **Sayıları sayı olarak sıralamaz.** "Sipariş 10", "Sipariş 9"dan önce gelir.
*   **Arama yapmaz.** Bir metinde başka bir metni dile göre aramak (Türkçede "I" yazınca "ı"yı bulmak) ayrı bir iştir; bu yalnızca karşılaştırır.
*   **Büyük harf yapmaz.** `uppercase()` de dile bakmaz: Türkçede "i"nin "İ" olması gerekir. Bu yüzden Pantrix bir tablonun başlığını kendiliğinden büyük harfe çevirmez; başlık yazıldığı gibi yazılır.

## 6. Test etmek {#testing}

Sınanacak olan, sıralayıcının gerçekten o dilin kurallarını bildiğidir. Türkçe iyi bir sınavdır: `ç`, `ğ`, `ı`, `ö`, `ş`, `ü` harflerinin altısı da harflerin sayılarıyla yanlış yere düşer.

```kotlin
@Test
fun turkish_texts_are_in_the_order_of_the_turkish_alphabet() {
    val words = listOf("zeytin", "şeker", "öğle", "iğne", "ılık", "çilek", "Çay", "cam")
    assertEquals(
        listOf("cam", "Çay", "çilek", "ılık", "iğne", "öğle", "şeker", "zeytin"),
        words.sortedWith(PantrixLocale.Turkish.textOrder())
    )
}
```

Büyük küçük harf eşitliğini Türkçe "I" ve "ı" ile sınamayın: sıralayıcıların büyük küçük harf eşlemesi o çiftte ayrılabilir. "Çay" ile "çay" hepsinde eşittir.

## 7. Doğrulama {#verification}

Görülenler:

:::table
| Ne | Robolectric (JDK'nın `Collator`'ı) | Android emülatörü (ICU) |
| :--- | :---: | :---: |
| Sekiz Türkçe sözcük alfabenin sırasında | ✓ | |
| Türk alfabesinin 29 harfi sırayla | ✓ | |
| "ada" ile "Ada" eşit, liste kararlı | ✓ | |
| "resume", "résumé"den önce | ✓ | |
| Bilmediği bir etiket hata vermez | ✓ | |
| Demo'nun tablosu müşteriye göre: "İpek Güneş", "Emre Koç" ile "Kerem Aksoy" arasında | | ✓ |
:::

Testler `TextOrderTest`'tir (JDK'da ve onun `java.text.Collator`'ında koşan Robolectric). Emülatörde (API 34, 2026-11-27) demo'nun Data Table sayfasındaki "Başlığa basarak sıralama" örneği müşterisine göre sıralanınca "İpek Güneş"i "Zeynep Demir"in arkasına değil alfabenin koyduğu yere koydu.

Doğrulanmayanlar:

*   **Bir cihazda Türkçe kurallar.** Emülatörün tablosu temanın İngilizcesindeydi, orada "İ" "I" gibi durur; `ı`'nın `i`'den, `ç`'nin `c`'den sonra gelmesi yalnızca testlerde, JDK'nın sıralayıcısında denendi.

## 8. Bu depoda nerede {#repository toc="8. Depoda"}

:::table
| Dosya | İçinde |
| :--- | :--- |
| `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/l10n/TextOrder.kt` | `textOrder()`, `rememberTextOrder()` |
| `ui/foundation/src/test/kotlin/com/pantrixui/android/foundation/l10n/TextOrderTest.kt` | Testler |
| `app/src/main/kotlin/com/pantrixui/android/demo/samples/DataTableSamples.kt` | Demo: "Başlığa basarak sıralama" |
:::
