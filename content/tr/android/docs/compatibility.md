---
title: Uyumluluk
description: Pantrix UI Android'in bir sürümden ötekine bir uygulamaya neye söz verdiği, neye vermediği, Compose Multiplatform kütüphanesinin hangi sürümünü izlediği ve ikisi arasında taşınan bir ekranda neyin değiştiği.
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
- **Neyle derlendiği**: Söz Pantrix'in kendi API'si içindir. Bugünkü sürümün istediği Kotlin, Compose ve Android platformu [Kurulum](/docs/installation#requirements)'da.
:::

## Hangi sürüm hangisini izler {#follows}

Kütüphanenin kendi numaraları vardır. Her sürümü Compose Multiplatform kütüphanesinin bir sürümünün API'sini izler:

:::table İki kütüphane
| Pantrix UI Android | Compose Multiplatform için Pantrix UI |
| :--- | :--- |
| 1.1.0 | 1.1.0 |
| 1.0.0 | 1.0.0 |
:::

## Bir ekranı ikisi arasında taşımak {#moving}

Bileşenler, adları, token'lar ve otomasyon etiketleri aynıdır; bir ekranın testleri bulduklarını yine bulur. Değişen, çevrelerindekidir:

:::table Bir çağrı neye dönüşür
| Compose Multiplatform | Jetpack Compose |
| :--- | :--- |
| `com.pantrixui.…` | `com.pantrixui.android.…` |
| Compose'un kaynaklarından `stringResource(Res.string.save)` | `androidx.compose.ui.res`'ten `stringResource(R.string.save)` |
| `PantrixFont(Res.font.brand_bold)` | `PantrixFont(R.font.brand_bold)` |
| `ButtonStyle.override(all = …, ios = …)` | `ButtonStyle.override(…)`: tek stil, çünkü tek platform var |
| `PantrixPlatform.forType(PlatformType.Android)` | `PantrixPlatform.of()` |
| `PantrixTheme.platform.isTouch` | Yok: dokunma hedefi fareyle de bir parmağınki |
| `PantrixShortcut(Key.K, command = true)` | `PantrixShortcut(Key.K, ctrl = true)` |
| `PantrixWindowTitle`, `PantrixTypefaceGate` | Yok: onlar bir masaüstü penceresinin ve bir tarayıcı sayfasının |
| Bir testte `onEachPlatform { … }` | Tek bir `setContent` ve `assertTouchTargetOf()` |
:::

:::callout
**Üç bileşenin parametreleri farklıdır:** Link, Text Area ve Filled Text Area. Sayfaları her kütüphanenin kendisininkini gösterir.
:::

## Sırada ne var {#next}

:::cards
- [Değişiklik günlüğü](/changelog): Her değişiklik, sürüm sürüm, kırıcı olanlar işaretli.
- [Kurulum](/docs/installation): Sürümün satırları ve ne istediği.
- [Material 3 köprüsü](/docs/guides/material3): Material'dan ekran ekran gelen bir uygulama için.
:::
