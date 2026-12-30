---
title: Testing a screen
description: Why the test of a screen written in Jetpack Compose changes from machine to machine, how a component is found by its automation tag, what is put in place of the device's services, and how the same tags reach device automation (Maestro). The problem is not Pantrix's own: it is seen the same way in every Jetpack Compose app that uses automation tags, a theme, the clipboard, a file picker or the clock.
---

Everything said about Compose was read in the sources of Compose UI 1.13.0 and its ui-test, or seen in a test that runs in this repository; what is said about Maestro was seen with Maestro's CLI on the Android emulator. Which was seen where is written in sections 7 and 8.

## 1. The problem {#problem}

:::aside testing
### Symptom

*   A test looks for a button as `onNodeWithTag("Button_save draft")` and does not find it: the key goes into the tag in lower case, with `_` in place of what is not a letter (`Button_save_draft`). When the button is moved inside a `TestScope`, the scope's name comes at the head of the tag and the test breaks again.
*   The same screen test passes on the developer's machine and fails on CI: the machine's language, dark mode, font scale and time zone differ.
*   A test that presses "Copy" writes to the clipboard Robolectric keeps for the whole run, and the next test reads it; a test that presses "Choose a file" starts the system's picker and waits for an answer that never comes.
*   A date picker's test fails on the first day of the month, or at midnight. A chart's time axis tells other hours on CI (UTC) than on the developer's machine (UTC+3).
*   A test that checks accessibility passes, but there is a button with no name on the screen: the diagnostics report it on the next frame, and by then the test has long ended.
*   `runComposeUiTest` says "Unable to resolve activity for Intent … ComponentActivity": Robolectric does not start an activity a manifest does not declare.
*   A Maestro flow never finds the tag: the accessibility tree has the button's text, not its tag.
:::

### Cause

*   **A tag is a text built by a rule.** In Pantrix it is `Scope.Component_key`; the key is lowered and shortened with `toTagSlug`, and a control's part stands inside the control's tag (`SegmentButton_sort.Segment_newest`). A test that does not know the rule builds the tag by hand, and breaks when the rule changes.
*   **The theme reads its defaults from the device.** That is right for an app: the system's language, dark mode, font scale and reduce-motion setting. For a test, each is an input bound to the machine.
*   **Compose's clipboard in a test is the system's.** `LocalClipboard` gives Robolectric's clipboard, kept for the whole run; `rememberFilePicker()` starts the system's picker.
*   **The clock is the device's.** Today is read from `Clock.System` and from the device's UTC offset (`systemUtcOffset`).
*   **Some findings come late.** The diagnostics report a squeezed touch target once it has lasted half a second, the same tag on two nodes and a blank name once they have lasted a second and a half: a page transition shows two pages together for as long as it lasts (700 ms).
*   **Robolectric starts only an activity a manifest declares.** androidx's `ui-test-manifest` declares `ComponentActivity`; a test module that does not have it fails at its first `setContent`.
*   **Device automation reads Android's accessibility tree.** A tag becomes a `resource-id` there only while `testTagsAsResourceId` is on, and a `Dialog` or a `Popup` is a window of its own with a root of its own.

## 2. The solution: five pieces {#fix}

:::table
| # | Piece | What it gives |
| :--- | :--- | :--- |
| 1 | **Build the tag by the component's rule.** The test writes the component's name and key; the function the component uses builds the tag | The rule is in one place; the key is written the same as in the screen's code |
| 2 | **A fixed theme.** The language, dark mode, the density, the font scale and motion are the test's choice | The test sees the same screen on every machine |
| 3 | **Test doubles.** The clipboard, the file picker, the file saver, the share sheet, analytics, haptic feedback and the clock are the test's own | The machine is not touched; what the screen says is recorded |
| 4 | **Assertions.** The diagnostics' findings, the name, the touch target, the shortcut, the paste, the text | Accessibility and Android's rules are tested in one line |
| 5 | **Device automation.** The same tags reach Android's accessibility tree | A Maestro flow too looks for the key in the screen's code; it does not break when the language changes |
:::

Without the first piece the others are brittle: every tag written by hand is a copy of the rule. Without the second and the third, a test is bound to the machine.

## 3. With Pantrix {#with}

The test module `ui/testing` is published as `com.pantrixui.android:testing`; its package is `com.pantrixui.android.testing`. It depends only on `:ui:foundation` and on Compose's ui-test, and brings `ui-test-manifest` with it: components are given by their names, as text. Three things in foundation stand with it: `pantrixTestTagOf`, `LocalPantrixClock` and `LocalFilePicker`.

### 3.1. Setting up

```kotlin
dependencies {
    testImplementation("com.pantrixui.android:testing:1.1.0")
    // The activity a test draws in: an app takes manifests from what its debug build has, and not from its tests.
    debugImplementation("androidx.compose.ui:ui-test-manifest")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation(kotlin("test-junit"))
}

android {
    testOptions {
        // The library's typefaces, icons and words are Android resources, which a Robolectric test reads.
        unitTests.isIncludeAndroidResources = true
    }
}
```

*   **Only to the test source set.** The module goes into no build of the app.
*   **The activity a test draws in.** `ui-test-manifest` declares `androidx.activity.ComponentActivity`, and the test needs no manifest of its own. The module brings it with it, which is enough for a library module: Android merges the manifests of a library's test dependencies into its tests' manifest. An app module's tests run on the app's own manifest, which test dependencies do not enter: there it is named in `debugImplementation`, and the debug build alone has the activity (seen in an app of its own that took the packages from a Maven repository, 2026-12-24).
*   **The API level and the window.** The module's `src/test/resources/robolectric.properties` gives them: `sdk=34`, and `qualifiers=w1024dp-h768dp-mdpi` for a room wider than Robolectric's own 320 by 470dp, where every control a test presses is inside it.
*   **An experimental API.** `ComposeUiTest` and `runComposeUiTest` are `@ExperimentalTestApi` in Compose's ui-test. The helpers that take it (`assertNoFindings`, `advanceTimeBy`, `advanceTimeByFrame`) are too; the finding helpers are not.
*   **The test's runner is v2's.** `runComposeUiTest` is imported from `androidx.compose.ui.test.v2`, which runs the screen's coroutines on a `StandardTestDispatcher`. Pantrix's helpers take the `ComposeUiTest` of either runner; Pantrix's own tests use v2.

### 3.2. Finding a component

:::table
| API | What it does |
| :--- | :--- |
| `hasPantrixTag(component, tagKey?, scope?)` | A `SemanticsMatcher`: the tag the component carries with this key and in this scope |
| `onPantrixNode(component, tagKey?, scope?)` | That single node; if there is none, or more than one, what is done to it fails |
| `onAllPantrixNodes(component, tagKey?, scope?)` | All of them, in the tree's order |
| `pantrixTags()` | The Pantrix tags the screen carries, in the tree's order |
| `pantrixTestTagOf(component, tagKey, scope)` (foundation) | The tag's text, without the screen being set up |
:::

```kotlin
onPantrixNode("Button", "Save draft").performClick()            // Button_save_draft
onPantrixNode("Button", "pay", scope = "Checkout.Payment")      // Checkout.Payment.Button_pay
onAllPantrixNodes("Button", scope = "Checkout").assertCountEquals(3)
onPantrixNode("Segment", "newest", scope = "SegmentButton_sort") // a control's part
```

*   **The key is written the same as in the screen's code.** `pantrixTestTagOf` builds the tag; `rememberPantrixTestTag` builds a keyed tag with it too. `"Save draft"` and `"save_draft"` are the same tag.
*   **If no scope is given, the tag has no scope.** A component in a `TestScope` is found by writing its scope; the scope is the whole chain (`Checkout.Payment`, not `Checkout`).
*   **A page is a scope.** A `PantrixPageScaffold` given a `tagKey` puts what the app gives it inside `TestScope(tagKey)`: a button tagged `save` on the page `orders` is found as `orders.Button_save`. The page's own parts are not inside it: its bar is `TopBar_orders`, an action `PageScaffold_orders.Action_export`. While one page gives way to another, the two pages stand together: the same button on every page's bar is found twice. Give each page a `tagKey`, or put the buttons every page carries in a `TestScope` named after the page they stand on: the demo says `clipboard.Button_language`.
*   **If no key is given**, all the component's nodes in that scope are found, the one built without a key too (`Button#1k3z9`). A component with a longer name (`ButtonGroup`) and a part inside a control are not counted.
*   **A part is inside the control's tag.** The part of a control with a key is `Control_key.Part_key`: `scope` is the control's tag. The part of a control with no key carries only its own tag.
*   **`pantrixTags()`** shows what is looked for while a new screen's test or a Maestro flow is being written: `println(pantrixTags().joinToString("\n"))`. A tag of another form, like the app's own `Modifier.testTag("login")`, is not in the list. By default it looks at every node's own tree (`useUnmergedTree = true`): the contents a button merges show too.

### 3.3. A fixed theme

`PantrixTestTheme` shows a screen the same on every machine. The defaults:

:::table
| Parameter | Default | Why |
| :--- | :--- | :--- |
| `dark` | `false` | |
| `locale` | `PantrixLocale.English` | The text's direction comes with it |
| `density` | `PantrixDensity.Comfortable` | |
| `fontScale` | `1f` | Only the text grows; the screen's pixels stay the same |
| `window` | `null`: the window the test draws | If it is given, inside `PantrixWindowFrame`: folds and layers follow it, and an overlay opened in it covers the test's whole room |
| motion | Reduced | Nothing is caught halfway; a snackbar comes in and goes out in one frame |
| `findings` | `null`: diagnostics on, findings to Logcat | If it is given, the findings are gathered there (3.5) |
| `analytics`, `haptics` | `NoOp` | Given a recorder, what the screen says is kept (3.4) |
| `clipboard` | The theme's own `TestClipboard` | Robolectric's clipboard is never written |
| `filePicker` | The theme's own picker, which never answers | No window of the system opens |
| `clock` | `null`: the device's clock | Every test that shows a date or a time should give its own `TestClock` |
:::

```kotlin
@OptIn(ExperimentalTestApi::class)
@Test
fun pay_is_told_and_the_screen_has_no_findings() = runComposeUiTest {
    val findings = PantrixFindings()
    val analytics = RecordingAnalytics()
    setContent { PantrixTestTheme(findings = findings, analytics = analytics) { CheckoutScreen() } }
    onPantrixNode("Button", "pay").performClick()
    assertEquals(listOf("click"), analytics.eventsOf("Button").map { it.action })
    assertNoFindings(findings)
}
```

**The window is what the screen is told, not the size it is drawn at.** The test draws in the room `robolectric.properties` gives (Robolectric's own is 320 by 470dp). A screen told `PantrixWindow(DpSize(1280.dp, 800.dp))` is laid out in that room, a toolbar too narrow for its buttons included. A layout of a width is tested at that size: with `@Config(qualifiers = "w1280dp-h800dp-mdpi")` on the test, or by putting the screen in a box of that size inside the theme. What stands outside the test's room is not drawn, and a press there misses. The box starts at the room's top left and runs past it to the right and down (`wrapContentSize(Alignment.TopStart, unbounded = true)`): `requiredSize` would centre a box larger than its room, and cut its start and its top.

```kotlin
val window = PantrixWindow(DpSize(1280.dp, 800.dp))
setContent {
    PantrixTestTheme(window = window) {
        Box(Modifier.wrapContentSize(Alignment.TopStart, unbounded = true).size(window.size)) { TableScreen() }
    }
}
```

### 3.4. Test doubles

:::table
| Double | What it keeps, how it answers |
| :--- | :--- |
| `TestClipboard(traits)` | What the screen copied, in order. `text()` and `texts()` read as Android pastes: the first item of the `ClipData`. `traits` is told to the screen as the device's traits: `ClipboardTraits(announcedBySystem = true)` is Android 13, `ClipboardTraits(writable = false)` a clipboard that cannot be written. `putText(text)` puts a text on the clipboard as another app's copy would: the screen's `readText()` reads it, and its Ctrl+V too. Its `nativeClipboard` throws, so that nothing reads the device's clipboard through it |
| `RecordingAnalytics()` | The events the components report, in order: `events`, `eventsOf("Button")` |
| `RecordingHaptics()` | The haptic feedback played, in order: `played` |
| `TestFilePicker(files)` | Answers every pick with `files`: only with the types the picker shows, and with the first if a single file was asked for; if none fits, it does not answer, like a user who closes the picker. `requests` keeps what each pick asked for |
| `TestClock(now, utcOffset)` | Shows the moment the test set up; it moves only when the test moves it (`advanceBy`, `now = …`). If `utcOffset` is not given, it is UTC's time |
| `TestFileSaver(result)` | Keeps the files the screen saved, in order (`files`), and answers every save with `result`: saved, if it is not given. The theme always gives its own, and no window for saving opens; a test that reads what was saved gives its own inside the theme, through `LocalFileSaver` |
| `TestShareSheet(result)` | Keeps the texts the screen sent to another app (`shared`, as `SharedText`), and the files (`sharedFiles`, as `SharedFiles`). The theme always gives its own; a test gives its own through `LocalShareSheet`, or `null` for a screen shown as if it had no sheet |
:::

The doubles listed, but `TestFileSaver` and `TestShareSheet`, are `PantrixTestTheme`'s parameters. They can be given without the theme too, from foundation's own places:

```kotlin
// The whole screen's picker: rememberFilePicker() and PantrixFileDrop's default take this.
CompositionLocalProvider(LocalFilePicker provides picker) { OfferScreen() }

// The screen's saver: rememberFileSaver() gives this. It is given inside PantrixTestTheme.
CompositionLocalProvider(LocalFileSaver provides saver) { ThemeBuilderScreen() }

// The screen's clock: rememberToday(), the time field's picker, the elastic date picker and the charts' moments read this.
CompositionLocalProvider(LocalPantrixClock provides PantrixClock(clock) { 3.hours }) { BookingScreen() }
```

*   **`TestClock` is the time the screen reads, not the test's frames.** A screen that waits for midnight waits for the test's own clock too: `clock.advanceBy(1.minutes)` together with `mainClock.advanceTimeBy(60_000)`.
*   **The screen's clock is not the device's.** `PantrixDate.today()` and `PantrixTime.now()` read the device's clock, not `LocalPantrixClock`; on a screen, `rememberToday()` or `LocalPantrixClock.current.today()` ([the date guide](/docs/guides/date-time)).

### 3.5. Assertions

:::table
| API | What it asserts |
| :--- | :--- |
| `assertNoFindings(findings)` | The diagnostics found nothing: a control with no name, an unreadable colour, a squeezed touch target, one tag on two nodes. It first moves the test's clock past a second and a half, then looks; if it fails, it names each finding |
| `assertHasName(name)` | The name TalkBack gives the node: its content description, or else its text |
| `assertTouchTargetOf()` | The area a finger can press is as large as Android asks, 48dp; `assertTouchTargetOf(PantrixPlatform.of(…))` for a theme of other conventions. What is measured is the region that takes the press, not what is drawn |
| `performShortcut(shortcut)` | Presses the shortcut as a hardware keyboard does: Ctrl, Alt and Shift held as the shortcut says, then its key |
| `performPaste(text, clipboard)` | Puts the text on the test's clipboard, then presses Ctrl+V on the node: what `Modifier.onPaste` hears is that text. A text field is typed into with `performTextInput` |
| `readText()` | The text the node shows: what a text field holds, or else its texts and the texts of what it merges, line by line |
| `advanceTimeBy(milliseconds)`, `advanceTimeByFrame()` | Move the test's clock while it is held (`mainClock.autoAdvance = false`) and deliver what Compose posted to the main thread with it: Robolectric runs that only when its looper is drained |
:::

An overlay is a window of its own, and Robolectric draws no window, gives none the focus and tells none of a press beside it. What Android tells such a window on a device, these tell it in a test:

:::table
| API | What it does |
| :--- | :--- |
| `untilShown()` | Lets a dialog or a sheet the test's last step opened come in: it waits half a second for its window's first draw, which never comes in a test, and its controls are not there until then. A menu, a popover and a list are there as soon as they are opened |
| `pressOutsideThePopup()` | Tells the newest popup, a menu, a popover or a list, that a press landed outside it: it asks to close, and nothing else is pressed |
| `pressBesideThePopup(tag, at)` | Presses the node tagged `tag` beside the newest popup, which hears of it: for a popover that lets the press through (`passesPresses`) |
| `pressAsTheWindowDoes(tag, keyCode)` | Presses a key in the window of the node tagged `tag` by the steps Android's own window takes, which `performKeyInput` passes by: Escape closes a menu and a dialog this way, and a key takes the screen out of touch mode |
| `leaveTouchModeAsAKeyDoes()` | Takes every window out of touch mode, as a keyboard that comes into use does: what is only pressed can have the focus then, and the ring is drawn |
:::

`pressAsTheWindowDoes` and `leaveTouchModeAsAKeyDoes` are for Robolectric alone; a test on a device presses the key there.

Pixel and colour helpers are not in the module: looking for a colour in pixels depends on the component's drawing, and stays only in Pantrix's own tests.

### 3.6. Screenshots

There is no helper in the module for screenshot tests, and the module is not bound to Roborazzi: with which tool and where to record is the app's choice. Pantrix's own setup, written for an app's module:

```kotlin
// The app module's build.gradle.kts.
plugins {
    id("io.github.takahirom.roborazzi") version "1.83.0"
}

roborazzi {
    outputDir.set(layout.projectDirectory.dir("screenshots"))
}

dependencies {
    testImplementation("io.github.takahirom.roborazzi:roborazzi:1.83.0")
    testImplementation("io.github.takahirom.roborazzi:roborazzi-compose:1.83.0")
}

tasks.withType<Test>().configureEach {
    // Robolectric draws with Android's own renderer, as a screenshot needs.
    systemProperty("robolectric.graphicsMode", "NATIVE")
    // A file name given to captureRoboImage lands in outputDir, not beside build.gradle.kts.
    systemProperty("roborazzi.record.filePathStrategy", "relativePathFromRoborazziContextOutputDirectory")
}
```

```kotlin
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w400dp-h800dp-mdpi")
class CheckoutScreenshotTest {
    @OptIn(ExperimentalTestApi::class)
    @Test
    fun checkout() = runComposeUiTest {
        setContent { PantrixTestTheme { CheckoutScreen() } }
        onRoot().captureRoboImage("Checkout.png") // com.github.takahirom.roborazzi.captureRoboImage
    }
}
```

The references are recorded with `./gradlew :app:recordRoborazziDebug` and checked with `verifyRoborazziDebug`. What Pantrix learned from it:

*   **`PantrixTestTheme` sets up the scene.** If the theme, the language and the font scale are not fixed, the picture changes from machine to machine. A scene that shows a date should take a `TestClock`: if it does not, the picture changes every month.
*   **Light and dark.** Pantrix's own scenes are drawn twice, the dark one named `…Dark`; a recording succeeds whatever it shows, so the dark pictures are looked at too.
*   **The references depend on the versions.** A new Compose or Robolectric can move a shadow or a line by a pixel: the references are recorded again in the change that brings the version, and the pictures compared.

### 3.7. Device automation: Maestro

Pantrix's tags reach Android's accessibility tree as `resource-id`: the outermost theme, and the root of every modal or popup layer, turns `testTagsAsResourceId` on. A [Maestro](https://maestro.dev) flow finds a component with `id:`, by the key in the screen's code; the flow does not break when the app opens in another language.

A window the app opens itself, a `Popup` or a `Dialog` of its own, is outside these roots: the root of what it shows carries `Modifier.pantrixAutomationRoot()` itself.

```kotlin
Popup(onDismissRequest = onClose) {
    PantrixModalLayer {
        PantrixSurface(modifier = Modifier.pantrixTransientsRoot().pantrixAutomationRoot()) {
            PantrixButton(text = stringResource(R.string.close), onClick = onClose, tagKey = "close_layer")
        }
    }
}
```

```yaml
appId: ${APP_ID}
---
- launchApp:
    stopApp: true
- tapOn:
    id: "Button_browse"
- tapOn:
    id: "TextField_search"
- inputText: "PantrixSheet"
- tapOn:
    id: "Card_sheet"
```

**The demo's flows** are under `app/maestro/`; every page of the catalogue has a flow:

*   **`flows/shell/`:** the app's shell: the overview, the catalogue, a component page and the settings. Tagged `shell`.
*   **`flows/<section>/<page>.yaml`:** each of the catalogue's pages, in its section's folder (`flows/form/checkbox.yaml`). A flow opens its page by its link, `pantrixui-android://page/<key>`; brings each example's card into view in the page's order, switches it to its code and back to the example; then tries what the page's component is for: pressing, typing, choosing, opening and closing. Tagged `page` and with the section's name (`form`).
*   **`flows/fold/`:** the pages looked at on a foldable's inner screen while it is held like a book. Tagged `fold`.
*   **`subflows/`:** the shared steps: opening a page by its link, an example's card, bringing an element to the middle of the screen, an option that is chosen or not, opening a section.

The demo's `MaestroFlowsTest` checks that the flows keep up with the catalogue: every page has a flow in its section's folder, the flow opens the page by its link and visits each of the page's examples in order. A page or an example added without its flow fails the test, with no device.

:::table
| How | Command |
| :--- | :--- |
| By hand | On the debug build, `maestro test -e APP_ID=com.pantrixui.android.demo.debug -e LINK_SCHEME=pantrixui-android-debug app/maestro/flows/platform/clipboard.yaml` |
| Gradle | `./gradlew :app:maestroTest`: installs the debug build on that device alone and runs the flows |
| One section | `./gradlew :app:maestroTest -Pmaestro.flows=flows/form` |
:::

*   **It is optional**, and does not go into `check`: a flow needs a device, and Maestro is a program installed apart from the build.
*   `-Pmaestro.flows=<path>,…` runs only the flows it names: files or folders inside `app/maestro` (`flows/form`, `flows/shell/overview.yaml`); a folder brings every flow under it.
*   `-Pmaestro.include=<tag>,…` runs only the flows that carry one of those tags, and `-Pmaestro.exclude=<tag>,…` those that carry none of them. The flows tagged `fold` run only when they are asked for.
*   **The report:** `app/build/maestro/report/` (JUnit), emptied before each run, with the screenshot and the view hierarchy of the screen where a flow failed.
*   `-Pmaestro.device=<serial>` chooses one when there are several devices (`emulator-5554`); `-Pmaestro.executable=<path>` points to the program, by default `~/.maestro/bin/maestro`.

**In an app.** The task above is the demo's own, from this repository's build; an app gets it from no plugin. The same, as two tasks to copy: `-Pmaestro.device` names the device, `-Pmaestro.flows` the flows, from the root of the project, and the report is `build/maestro/report.xml`.

```kotlin
// app/build.gradle.kts: installs the debug build on one device, then runs the flows on it.
val maestroDevice = providers.gradleProperty("maestro.device")
val maestroFlows = providers.gradleProperty("maestro.flows").orElse("maestro")

val installForMaestro by tasks.registering(Exec::class) {
    dependsOn("assembleDebug")
    val apk = layout.buildDirectory.file("outputs/apk/debug/app-debug.apk").get().asFile
    commandLine(buildList {
        add("adb")
        maestroDevice.orNull?.let { addAll(listOf("-s", it)) }
        addAll(listOf("install", "-r", apk.path))
    })
}

val maestroTest by tasks.registering(Exec::class) {
    group = "verification"
    description = "Runs the Maestro flows on the device the debug build was installed on."
    dependsOn(installForMaestro)
    val report = layout.buildDirectory.file("maestro/report.xml").get().asFile
    commandLine(buildList {
        addAll(listOf("maestro", "test"))
        maestroDevice.orNull?.let { addAll(listOf("--device", it)) }
        addAll(listOf("-e", "APP_ID=com.example.app.debug", "--format", "junit", "--output", report.path))
        addAll(maestroFlows.get().split(',').map { rootProject.file(it).path })
    })
}
```

**When to use which:** a screen's behaviour, accessibility and Android's rules are tested in local tests (`runComposeUiTest` on Robolectric). Maestro shows, on a device, that a real app was installed and that the tags reach the system; it takes in the keyboard, the system bars, the system's own windows and the navigation too.

## 4. Without Pantrix {#without}

What follows are the shortest forms that can be copied into a project without the library; Pantrix's code (`ui/testing/src/`) does the same with tests and edge cases.

### 4.1. Building the tag in one place

```kotlin
// main: the component builds its tag with this.
fun testTagOf(component: String, key: String, scope: String? = null): String {
    val slug = key.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_').take(32).trimEnd('_')
    return listOfNotNull(scope, "${component}_$slug").joinToString(".")
}

// test: the test calls the same.
fun SemanticsNodeInteractionsProvider.onComponent(component: String, key: String, scope: String? = null) =
    onNode(hasTestTag(testTagOf(component, key, scope)))
```

### 4.2. A fixed theme and the test's clipboard

```kotlin
class KeptClipboard : Clipboard {
    val entries = mutableListOf<ClipEntry?>()
    override suspend fun getClipEntry(): ClipEntry? = entries.lastOrNull()
    override suspend fun setClipEntry(clipEntry: ClipEntry?) { entries += clipEntry }
}

@Composable
fun FixedScreen(clipboard: Clipboard = remember { KeptClipboard() }, content: @Composable () -> Unit) {
    val drawn = LocalDensity.current
    CompositionLocalProvider(
        LocalDensity provides Density(drawn.density, fontScale = 1f),
        LocalLayoutDirection provides LayoutDirection.Ltr,
        LocalClipboard provides clipboard,
        content = content
    )
}
```

The theme's own defaults too (the language, dark mode, motion) must be given openly in the same way; which they are is read in the theme's parameters.

### 4.3. Opening the tags to Android's automation

```kotlin
// Once at the root; since a Dialog or a Popup is a separate window, at its root too.
Modifier.semantics { testTagsAsResourceId = true }
```

## 5. What the helper does not do {#limits toc="5. What it does not do"}

*   **A screenshot helper.** The module is not bound to Roborazzi (3.6).
*   **Pixel and colour helpers.** They stay in Pantrix's own tests.
*   **Fixing the window and the clock by itself.** If `window` is not given, the screen is in the window the test draws; if `clock` is not given, it is the device's clock.
*   **Knowing a component's inside.** The module knows components by their names; the names of a component's parts (`Segment`, `Day_2026_10_24`) are in that component's KDoc.

## 6. Testing {#testing}

The module's own tests run under Robolectric: finding, the theme, the doubles and the assertions (`PantrixTagsTest`, `PantrixTestThemeTest`, `TestDoublesTest`, `PantrixAssertionsTest`). They have no manifest of their own: the activity comes from `ui-test-manifest`.

Pantrix's own tests use the module too. The `TestTheme` of the components' tests is a thin wrapper over `PantrixTestTheme`: the colours, the motion and the diagnostics come from a theme inside it. Events and haptic feedback are kept with `RecordingAnalytics` and `RecordingHaptics`.

The clock is read with two offsets: a test written with the offset of the machine it runs on would pass on a component that reads the device's clock too.

## 7. Pitfalls {#pitfalls}

*   **`waitForIdle` advances the test's clock.** While the clock advances by itself (`mainClock.autoAdvance`, the default), a finding that waits comes in `waitForIdle`. In a test that drives the clock by hand it does not come: `assertNoFindings` advances the clock itself, a look written by hand does not.
*   **A held clock delivers nothing by itself.** Robolectric runs what Compose posts to the main thread only when its looper is drained: after `mainClock.autoAdvance = false`, `advanceTimeBy(milliseconds)` and `advanceTimeByFrame()` move the clock and deliver what changed with it.
*   **An overlay's window comes a frame late.** A dialog, a sheet or a popup is a window of its own, which shows its content after its first frame: the test calls `untilShown()` before it finds the overlay's nodes.
*   **A clock test that uses the same offset as the device's shows nothing.** On a machine at UTC+3, a test written with `{ 3.hours }` passes on a chart that does not read the screen's clock too. Reading with two offsets (Istanbul and New York) prevents this.
*   **A local given from outside the theme loses to the theme's.** `PantrixTestTheme` gives the clipboard and its traits, the font scale and the file picker itself; a test that gives these from outside the theme does not get its value to the screen (`CompositionLocalProvider(LocalClipboard provides …) { PantrixTestTheme { … } }`). They are given by parameter, or from inside the theme. A screen density and a clock given from outside do get through: the theme changes only the font scale, and the clock only when `clock` is given.
*   **`setContent` is called once in a test.** A second call gives an error; a changing parameter is given with `mutableStateOf`.
*   **A press gives no focus in touch mode.** On a device, a press on a `clickable` gives it no focus (`Focusability.SystemDefined`); a test's `requestFocus()` does. A screen that waits for a key after a press is tried on a device too ([the clipboard guide](/docs/guides/clipboard), section 7).
*   **In Maestro a chosen option is two separate properties.** Android gives only a node in the tab role (a tab, a row of the bottom bar and of the side menu) as `selected`, and the others as `checked`. The demo's `subflows/assert_chosen.yaml` and `assert_not_chosen.yaml` look at `checked`; a tab is looked at with `selected: true`.
*   **The link of the debug build.** The debug build listens to `pantrixui-android-debug://`, the release build to `pantrixui-android://`; a flow given the other one opens nothing, and the next step looks for a page that is not there (seen on the emulator).
*   **The Android plugin's `installDebug` installs on every connected device.** It does not look at `-Pmaestro.device`: with two devices connected, the app on the other one is installed again in the middle of a flow running there. So `maestroTest` does not depend on it: it installs the debug build's APK itself, with `adb -s <serial> install`, on the chosen device alone.
*   **An item that cannot be centred.** `centerElement: true` cannot bring an item at the end of the page to the middle, scrolls until its timeout, and then says "No visible element found". The demo's `subflows/show.yaml` first centres it as an optional step with a short timeout, then settles for the item being on the screen.
*   **A card's code can stay under its description, off the screen.** In an example with a long description, switching to the code puts the code block below the screen: `assertVisible` fails. The demo's `subflows/example.yaml` scrolls down to the code block (`visibilityPercentage: 10`), then goes back to the switch.
*   **An example's own scroller can take the scroll.** Maestro scrolls from the middle of the screen; when a long document in a fixed height stands there, it takes the scroll and the page stays where it is. The flows of such pages take the steps that scroll the page from the gutter beside the cards (`subflows/*_gutter.yaml`).
*   **A condition waits seven seconds for an item that is there.** `when: notVisible` or `repeat: while: notVisible` waits until its timeout while the item is on the screen, and is then skipped. The fallbacks stand only in the pages that need them.
*   **An item without a description is not in the tree.** An avatar given no description, a badge or an icon with none, is hidden from TalkBack; Maestro does not see it either. A badge's count is in the name of the icon it stands on: the flow looks at that.
*   **`id:` is a regular expression.** The `.` in Pantrix's tags matches any character; it is harmless. Keys taken as they are written, like the rows of a JSON view, can have `$`, `[` or `(`: those must be escaped.
*   **The tag of a component with no key depends on its place in the code.** Every component a flow presses should take a `tagKey`.

## 8. Verification {#verification}

### Tests

:::table
| What | Where |
| :--- | :--- |
| Finding: the key and its cutting, the scope chain, finding with no key, the parts, the screen's tags and the merged tree | `ui/testing/src/test/.../PantrixTagsTest.kt` |
| The theme: the defaults, what is given, the window and keeping the state, the clipboard and a text field that takes the focus over it, the picker, the clock, the diagnostics, the finding that waits | `PantrixTestThemeTest` |
| The doubles: analytics, haptic feedback, the picker's answers, the clock, the clipboard and an unwritable clipboard | `TestDoublesTest` |
| The assertions: the name, the text, the touch target, the shortcut, the paste, and the paste heard on a window's root after `shortcutRoot` | `PantrixAssertionsTest` |
| The overlays' windows: a press outside, a press let through, a key, touch mode | `WindowsTest` |
| The tag's text | `ui/foundation/src/test/.../testing/TestTagTest.kt` |
| The screen's clock and its readers | `PantrixClockTest`, `TimeTextFieldTest`, `ElasticDatePickerTest`, `ChartScreenClockTest` |
| The screen's picker | `FilePickerTest` |
| The flows keep up with the catalogue | `app`, `MaestroFlowsTest` |
:::

The test module's 40 tests passed under Robolectric on 2026-12-24.

### Seen on the emulator

*   **Android emulator (API 34, a phone of 411dp, 2026-11-27):** the flows of the Analytics Connector, Clipboard and Files pages passed with Maestro's CLI, given the debug build's `APP_ID` and `LINK_SCHEME`. In `uiautomator dump` the tags show as `resource-id`, those in a page's scope too (`clipboard.Button_language`).
*   **A real phone (a Galaxy S10e, Android 12, 360dp, 2026-12-24):** the flows of 32 pages passed with Maestro's CLI. One failed first, on a screen shorter than the emulator's: the option it looked for was below the foot of an open list, which the flow now scrolls. A press on a list that still slides only stops it: `waitForAnimationToEnd` goes before the press.

### Not verified

*   Maestro Cloud.
*   The screenshot setup of 3.6 and the Maestro tasks of 3.7 as written for an app: they restate this repository's setup and were not run in an app's build.
*   A text field's menu or selection toolbar opened with the test's clipboard.

## 9. Where it is in this repository {#repository toc="9. In the repository"}

*   The test module: `ui/testing/src/main/kotlin/com/pantrixui/android/testing/` (`PantrixTags.kt`, `PantrixTestTheme.kt`, `TestClipboard.kt`, `RecordingAnalytics.kt`, `RecordingHaptics.kt`, `TestFilePicker.kt`, `TestFileSaver.kt`, `TestShareSheet.kt`, `TestClock.kt`, `PantrixAssertions.kt`, `MainClock.kt`, `Windows.kt`).
*   Foundation's additions: `testing/TestTag.kt` (`pantrixTestTagOf`), `date/PantrixClock.kt`, `files/FilePicker.kt` (`LocalFilePicker`); the automation bridge is `testing/AutomationBridge.kt` (`pantrixAutomationRoot`).
*   Maestro: the flows in `app/maestro/`; the task in `build-logic/src/main/kotlin/com/pantrixui/android/plugins/maestro/` (`pantrix.demo.maestro`, applied in `app`).
*   The demo: `app/src/main/kotlin/com/pantrixui/android/demo/samples/TestTagsSamples.kt`, `FilesSamples.kt`, `DatePickerSamples.kt`.

## 10. What is left open {#open}

A text field's menu opened with the test's clipboard, and a whole run of the flows on a real device.
