---
title: The app's own words
description: Why, in an Android app whose reader chooses its language in the app, the components switch to the language chosen while the app's own words stay in the device's, and two ways of taking the app's words along. The problem is not Pantrix's own: it is seen the same way in every Jetpack Compose app that gives its theme a language of its own while its words are Android's string resources.
---

What is said of Android's resources and its per-app language is what Android documents; what was seen where is written in section 6.

## 1. The problem {#problem}

:::aside language
### Symptom

*   The reader chooses Türkçe in the app's settings. The components say "Kapat" and "Yükleniyor" at once; the app's own buttons and titles stay in English, the device's language.
*   A text the app reads outside the composition, from a view model or a notification, stays English as well.
*   A test draws the screen in Turkish (`PantrixTestTheme(locale = PantrixLocale.Turkish)`), and the app's words in it are still English.
:::

### Cause

*   **The theme's language is the components'.** `PantrixTheme(locale = …)` gives the language to what Pantrix itself says (`PantrixStrings`) and the direction of the writing. It does not reach what the app reads from elsewhere.
*   **Android's resources read the configuration's language.** `stringResource` and `Context.getString` take the language from the resources' configuration: the device's languages, or the app's own where Android's per-app language gives it one. They do not see `PantrixTheme.locale`.
*   **The theme given no language reads the same configuration.** `systemPantrixLocale()` is the configuration's first language: a theme given nothing and the string resources always agree; a theme given a language of its own may not.

## 2. The solution {#fix}

:::table
| # | Way | What it gives | What it costs |
| :--- | :--- | :--- | :--- |
| A | **The app's words in Kotlin, chosen by the theme's language.** One object of words for each language, as `PantrixStrings` is | The language changes at once, without the activity being made again; a test chooses it with the theme; nothing of the system is changed | The words leave Android's string resources |
| B | **Android's per-app language.** The app sets its own language with the system's API, and the theme is given none | The words stay in the string resources, and the system's settings show the app's language | The activity is made again; before Android 13 it takes AppCompat |
:::

## 3. With Pantrix: the words in Kotlin {#with-pantrix-the-words-in-kotlin}

### 3.1. The words

An interface holds what the app says; an object for each language says it. The theme's language chooses the object:

```kotlin
interface AppWords {
    val save: String
    val ordersTitle: String
    fun ordersCount(count: Int): String
}

object EnglishWords : AppWords {
    override val save = "Save"
    override val ordersTitle = "Orders"
    override fun ordersCount(count: Int) = if (count == 1) "1 order" else "$count orders"
}

object TurkishWords : AppWords {
    override val save = "Kaydet"
    override val ordersTitle = "Siparişler"
    override fun ordersCount(count: Int) = "$count sipariş"
}

/** The words of the nearest theme's language. */
val appWords: AppWords
    @Composable @ReadOnlyComposable
    get() = if (PantrixTheme.locale.language == "tr") TurkishWords else EnglishWords
```

*   **A screen reads `appWords`**, as a component reads `PantrixTheme.strings`: `PantrixButton(text = appWords.save, onClick = onSave, tagKey = "save")`.
*   **The automation tag is never the words.** A control's `tagKey` stays the same in every language: a test and a Maestro flow find it whatever the language is.

### 3.2. The chosen language

The reader's choice is kept by the app, and given to the outermost theme:

```kotlin
@Composable
fun App(settings: Settings) {
    val chosen by settings.language.collectAsState() // null: the device's
    PantrixTheme(locale = chosen ?: systemPantrixLocale()) { Home() }
}
```

Pantrix's components and the app's words then speak the same language, and the writing's direction follows it.

### 3.3. Testing

`PantrixTestTheme(locale = PantrixLocale.Turkish)` draws the app's words in Turkish too, since they are chosen by the theme's language. A test of a word looks for it in one language and finds the control by its tag in any.

## 4. Without Pantrix's words: the per-app language {#without}

Android's string resources follow the configuration, so the app gives the configuration the reader's choice and leaves the theme's language to it:

:::table
| Android | Where the language is set |
| :--- | :--- |
| 13 and newer | `context.getSystemService(LocaleManager::class.java).applicationLocales = LocaleList.forLanguageTags("tr")`; the system's settings list the app's language when its manifest names its languages (`android:localeConfig`) |
| 7.0 to 12 | AppCompat's `AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags("tr"))`, in an `AppCompatActivity`, with its `AppLocalesMetadataHolderService` to keep the choice |
:::

The activity is made again in the language, and `PantrixTheme` given no `locale` reads it from the configuration: the components and the app's words agree. A theme given a language of its own besides is given the same one.

## 5. Pitfalls {#pitfalls}

*   **A language given twice.** A theme given `locale = …` while the app's words come from the string resources speaks one language and the screen another (section 1): give the theme nothing in way B.
*   **The activity made again.** Way B recreates the activity: what a screen keeps through it is kept with `rememberSaveable` or a view model.
*   **A word made from a number.** "1 order", "2 orders": a language counts its own way, and a function in the words' object says it, or a `plurals` resource with `pluralStringResource`, not a template the screen fills.

## 6. Verification {#verification}

### Looked at by hand

*   **Way A in this repository:** Pantrix's demo keeps its texts in Kotlin, in Turkish and in English (`Bilingual`, chosen by `LocalDemoLanguage`, whose `locale` it gives to its theme). Its settings change the language at once: the shell's texts, the pages, the examples and the components together. `DemoPagesTest` draws every page in both languages on Robolectric, and the shell's Maestro flow `settings.yaml` switched the language on the Android emulator (2026-11-27).

### Not verified

*   Way B: its table restates what Android documents; no app of this repository sets its own language.

## 7. Where it is in this repository {#repository toc="7. In the repository"}

*   Pantrix's words: `ui/foundation/src/main/kotlin/com/pantrixui/android/foundation/l10n/` (`PantrixStrings`, `PantrixLocale`).
*   The demo's way A: `app/src/main/kotlin/com/pantrixui/android/demo/catalog/DemoLanguage.kt`; the demo's "Language and words" page, `app/src/main/kotlin/com/pantrixui/android/demo/samples/`.
