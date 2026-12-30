---
title: Uyumluluk
description: Pantrix UI'ın bir sürümden ötekine bir uygulamaya neye söz verdiği, neye vermediği ve 1.0.0'a 0.4'ten ya da 0.3'ten gelen bir uygulamanın kodunda ne değiştiği.
section: Proje
---

## 1.x neye söz verir {#promise}

1.0.0'dan başlayarak sürümler [Anlamsal Sürümlemeyi](https://semver.org/lang/tr/spec/v2.0.0.html) izler. Sürümü yükseltip derlemek yeter: kod olduğu gibi kalır.

:::rows
- **Kaynak**: 1.x'in bir sürümüyle derlenen uygulama, sonrakilerin hepsiyle derlenir. Bir çağrının dayandığı bir ad, bir parametre, bir tür ya da bir varsayılan ancak 2.0.0'da gider.
- **Önce bir uyarı**: Gidecek olan, gitmeden önce yerine geçenle birlikte kullanımdan kalkacak diye işaretlenir.
- **Etiketler**: Otomasyon etiketleri biçimlerini korur, çünkü bir uygulamanın testleri bileşenleri onlarla bulur.
:::

## Neye söz vermez {#limits}

:::rows
- **Derlenmiş biçim**: Bir sürümle derlenmiş kodun başka bir sürümle çalışacağına söz verilmez. Uygulama sürümü yükseltince yeniden derlenir, Gradle bunu kendisi yapar; Pantrix üstüne kurulu bir kütüphane, çalışacağı her Pantrix sürümü için kendi sürümünü yayımlar.
- **Görünüş ve sözler**: Bir ara sürüm bir bileşenin görünüşünü ya da söylediğini inceltebilir; [değişiklik günlüğü](/changelog) bunu yazar. Bir ekran görüntüsü testi bunu görür.
- **Bir enum'un yeni değeri**: Bir ara sürüm yeni bir değer ekleyebilir, 1.1.0'ın `HapticType.KeyPress`'i gibi. O enum üzerinde `else`'i olmayan bir `when` onu da yazar; derleyici yerini söyler. Yalnızca her değeri kendisi sayan bir uygulama değişir.
- **Neyle derlendiği**: Söz Pantrix'in kendi API'si içindir. Bugünkü sürümün istediği Kotlin, Compose Multiplatform ve Android platformu [Kurulum](/docs/installation#requirements)'da.
:::

## 0.4'ten gelirken {#from-0-4}

1.0.0, API'nin son kırıcı değişikliklerini bir arada yapar. Bir uygulamada yalnızca burada adı geçen çağrılar değişir.

:::table Bir çağrı neye dönüşür
| 0.4.0 | 1.0.0 |
| :--- | :--- |
| `PantrixStrings.English.copy(close = "…")` | `PantrixStrings.English.copy { close = "…" }` |
| `stacked = true` | `stacking = ChartStacking.Normal`, paylar için `ChartStacking.Percent` |
| `horizontal = true` | `orientation = ChartOrientation.Horizontal`; hunide Compose'un `Orientation.Horizontal`'ı |
| `TabBadge(…)`, `NavigationBadge(…)` | `ItemBadge(…)`, aynı alanlarla |
| `showLabels = true`, `false` | `labels = NavigationLabels.Always`, `NavigationLabels.Never` |
| `sizeAxis = ChartAxis(…)` | `sizes = BubbleSizes(title = …, format = …, max = …)` |
| `SankeyAlign.Left`, `Right` | `SankeyAlign.Start`, `End` |
| `RadarGrid` | `RadialGrid` |
| `HeatmapScale`, `HeatmapBand` | `ChartColorScale`, `ChartColorBand` |
| `DecimationAlgorithm` | `ChartDecimationAlgorithm` |
| `visualTransformation = …` | Bir `TextFieldState` ve bir `outputTransformation`; parola için `PantrixSecureTextField` |
| `DefaultThickness`, `DefaultStartIndent` | `1.dp` ve girintisiz; söylenmedikçe çizginin kendi ölçüsü |
:::

Üç değişiklik de bir çağrının değişkenlerini sırasıyla verdiği, bir adı içe aktardığı ya da bir etiketi aradığı yerdedir:

:::rows
- **Sırayla verilen değişkenler**: Her grafik parametrelerini aynı sırada alır; `PantrixDialog` ve `PantrixSheet`'te `title`, `modifier`'dan sonra gelir. Değişkenlerini adıyla veren bir çağrı olduğu gibi kalır.
- **Bir import**: `PantrixProgressCircle` ve `ProgressCircleStyle` artık `com.pantrixui.components.elements.progresscircle` paketinde.
- **Bir etiket**: Kenar çubuğunun rayındaki ipuçları çubuğun etiketinin içindedir: `Tooltip_crashes` yerine `Sidebar_main.Tooltip_crashes`.
:::

```kotlin SalesChart.kt
PantrixBarChart(
    data = months,
    x = { it.name },
    values = listOf(ChartValue("web", web) { it.web }, ChartValue("store", store) { it.store }),
    stacking = ChartStacking.Normal,
    orientation = ChartOrientation.Horizontal,
    tagKey = "sales"
)
```

## 0.3'ten gelirken {#from-0-3}

Önce 0.4.0'da değişenler, sonra yukarıdakiler.

:::table Bir çağrı neye dönüşür
| 0.3.0 | 0.4.0 |
| :--- | :--- |
| `compileSdk` 37.1 | `compileSdk` 37.2 |
| Bir stildeki ikon boyutu, `18.dp` | Bir adım, `IconSizeRole.Medium`, ya da `IconSizeSpec.Fixed(18.dp)` |
| `ListItemStyle(oneLineHeight = …)` | `ListItemStyle(medium = ListItemSizeStyle(oneLineHeight = …))` |
| `TagStyle(height = …)` | `TagStyle(medium = TagSizeStyle(height = …))` |
| `PantrixIconButton(style = ButtonStyle(…))` | `PantrixIconButton(style = IconButtonStyle(…))` |
| Bir rozetin `count`'u, bir `Int` | Okunduğu yerde bir `Long`; bir `Int` hâlâ rozet yapar |
| `PantrixTheme`'in ya da `ChartTooltip`'in sırayla verilen içeriği | `content = { … }` |
:::

```kotlin RowStyles.kt
val Dense = ListItemStyle(
    medium = ListItemSizeStyle(oneLineHeight = 36.dp, twoLineHeight = 48.dp),
    horizontalPadding = 8.dp,
    chevronSize = IconSizeSpec.Fixed(18.dp)
)
```

:::callout
**Karttaki bir yazı biraz daha büyük görünür.** 1.0.0'dan beri bir `PantrixCard`, `PantrixDialog` ya da `PantrixPopover` içinde stil verilmeyen yazı temanın `body`'siyle yazılır; önce `label`'dı. Kod önceki gibi derlenir, bir ekran görüntüsü testi farkı gösterir. Kartın içeriğini saran `ProvidePantrixTextStyle(PantrixTheme.typography.label)` eski hâline getirir.
:::

## Sırada ne var {#next}

:::cards
- [Değişiklik günlüğü](/changelog): Her değişiklik, sürüm sürüm, kırıcı olanlar işaretli.
- [Kurulum](/docs/installation): Sürümün satırları ve ne istediği.
- [Yol haritası](/roadmap): 1.x için planlananlar.
:::
