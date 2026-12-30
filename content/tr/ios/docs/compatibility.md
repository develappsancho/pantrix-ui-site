---
title: Uyumluluk
description: Pantrix UI iOS'un bir sürümden ötekine bir uygulamaya neye söz verdiği, neye vermediği, Compose Multiplatform kütüphanesinin hangi sürümünü izlediği ve Kotlin'deki bir çağrının Swift'te neye dönüştüğü.
section: Proje
---

## 1.x neye söz verir {#promise}

1.0.0'dan başlayarak sürümler [Anlamsal Sürümlemeyi](https://semver.org/lang/tr/spec/v2.0.0.html) izler. Sürümü yükseltip derlemek yeter: kod olduğu gibi kalır.

:::rows
- **Kaynak**: 1.x'in bir sürümüyle derlenen uygulama, sonrakilerin hepsiyle derlenir. Bir çağrının dayandığı bir ad, bir parametre, bir tür ya da bir varsayılan ancak 2.0.0'da gider.
- **Önce bir uyarı**: Gidecek olan, gitmeden önce yerine geçenle birlikte kullanımdan kalkacak diye işaretlenir.
- **Etiketler**: Otomasyon etiketleri biçimlerini korur, çünkü bir uygulamanın testleri bileşenleri onlarla bulur.
:::

## Bir uygulamanın gözettikleri {#limits}

:::rows
- **Yeni bir değer**: Kütüphanenin bir `enum`'u bir ara sürümde yeni bir değer alabilir. Onun üstündeki bir `switch`'in `default`'u olur.
- **Kendi adlarınız**: Uygulamanın kendi uzantısına verdiği ad `Pantrix` ya da `pantrix` ile başlamaz: kütüphane onu bir gün alabilir.
- **Görünüş ve sözler**: Bir ara sürüm bir bileşenin görünüşünü ya da söylediğini inceltebilir; [değişiklik günlüğü](/changelog) bunu yazar. Resimleri karşılaştıran bir test bunu görür.
- **Neyle derlendiği**: Paket uygulamayla birlikte kaynaktan derlenir, bu yüzden sözü verilecek derlenmiş bir biçimi yoktur. Bugünkü sürümün istediği Xcode ve iOS [Kurulum](/docs/installation#requirements)'da.
:::

## Hangi sürüm hangisini izler {#follows}

Kütüphanenin kendi numaraları vardır. Her sürümü Compose Multiplatform kütüphanesinin bir sürümünün API'sini izler:

:::table İki kütüphane
| Pantrix UI iOS | Compose Multiplatform için Pantrix UI |
| :--- | :--- |
| 1.1.0 | 1.1.0 |
| 1.0.2 | 1.0.0 |
| 1.0.1 | 1.0.0 |
| 1.0.0 | 1.0.0 |
:::

## Kotlin'den Swift'e {#moving}

Bir ekran taşınmaz, yeniden yazılır. Bileşenler, adları, token'lar ve otomasyon etiketleri aynıdır; bir kütüphaneden bildiğiniz ötekinde de geçerlidir, tek bir Maestro akışı iki uygulamayı da sınar. Çevrelerindeki SwiftUI'ınkidir:

:::table Bir çağrı neye dönüşür
| Compose Multiplatform | SwiftUI |
| :--- | :--- |
| Her ad için bir satır `import com.pantrixui.…` | `import PantrixComponents` ve `import PantrixFoundation` |
| `PantrixTheme.colors.surface` | `theme.colors.surface`; `@Environment(\.pantrixTheme) private var theme` ile |
| `onClick = { … }` | Çağrıdan sonraki kapanış, `{ … }` |
| `checked = isOn, onCheckedChange = { isOn = it }` | `checked: $isOn`: bir değer ve geri çağrısı tek bir bağdır |
| `visible = isOpen, onDismissRequest = { … }` | `visible: $isOpen` |
| `enabled = false` | `.disabled(true)` |
| `modifier = Modifier.padding(…)` | Çağrıdan sonra `.padding(…)` |
| `contentDescription = …` | `accessibilityLabel: …` |
| `stringResource(Res.string.save)` | `String(localized: "Save")` |
| `keyboardOptions`, `contentType` | `.keyboardType(…)`, `.submitLabel(…)`, `.textContentType(…)` |
| `rememberFormState()`, `Rules.notBlank(…)` | `@State private var form = PantrixFormState()`, `.notBlank(…)` |
| `ButtonStyle`, `TestScope`, `TestClock` | `PantrixButtonStyle`, `PantrixTestScope`, `PantrixTestClock`: her tür ön eki taşır |
| `PantrixWindowTitle`, `PantrixTypefaceGate` | Yok: onlar bir masaüstü penceresinin ve bir tarayıcı sayfasının |
:::

## Sırada ne var {#next}

:::cards
- [Değişiklik günlüğü](/changelog): Her değişiklik, sürüm sürüm, kırıcı olanlar işaretli.
- [Kurulum](/docs/installation): Paketin satırları ve ne istediği.
- [iOS'ta](/docs/platforms): Kütüphanenin sistemden aldıkları ve sürümden sürüme değişenler.
:::
