---
title: Installation
description: Add Pantrix UI Android to an Android app on Jetpack Compose, wrap the app in its theme and draw the first component. Its repository asks for no account and no token.
section: Getting started
---

## What it needs {#requirements}

:::facts
- Kotlin: 2.5.0 or newer
- Compose: the BOM 2026.12.00 or newer
- Android: API 24, Android 7.0
- Android build: compileSdk 37.2; built with AGP 9.5.3
- Pantrix UI Android: 1.0.0
:::

:::steps
## Add the repository {#repository toc="The repository"}

In `settings.gradle.kts`, next to Google's and Maven Central:

```kotlin settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        maven("https://develappsancho.github.io/pantrix-ui-android/maven") {
            content { includeGroup("com.pantrixui.android") }
        }
        google()
        mavenCentral()
    }
}
```

The same packages are on [GitHub Packages](https://github.com/develappsancho/pantrix-ui-android/packages) for a team that reads its libraries from there; GitHub asks for a token to read them.

## Add the dependency {#dependency toc="The dependency"}

One line in the app's module. `foundation` comes with it, so `PantrixTheme` is there at once. The tests draw on Robolectric, which reads the library's typefaces, icons and words as Android resources.

:::tabs
### Coordinates

```kotlin app/build.gradle.kts
dependencies {
    implementation("com.pantrixui.android:components:1.0.0")
    testImplementation("com.pantrixui.android:testing:1.0.0")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation(kotlin("test-junit"))
    // The activity a test draws in.
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

android {
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}
```

### Version catalog

```toml gradle/libs.versions.toml
[versions]
pantrix = "1.0.0"

[libraries]
pantrix-components = { module = "com.pantrixui.android:components", version.ref = "pantrix" }
pantrix-testing = { module = "com.pantrixui.android:testing", version.ref = "pantrix" }
```

```kotlin app/build.gradle.kts
dependencies {
    implementation(libs.pantrix.components)
    testImplementation(libs.pantrix.testing)
}
```
:::

:::table The other modules
- `com.pantrixui.android:testing`: Finding by tag, `PantrixTestTheme`, doubles of the device's services and assertions
- `com.pantrixui.android:material3`: The bridge to Material 3, both ways, for an app that moves a screen at a time
- `com.pantrixui.android:detekt-rules`: The rules an app keeps, for `detektPlugins`
- `com.pantrixui.android:mcp`: The MCP server, for coding assistants
:::

## Wrap the app in the theme {#theme toc="The theme"}

The theme stands at the root of what the activity draws, once, and the app draws edge to edge. It reads the system's dark mode, its reduced motion and its language, and every component under it follows them.

```kotlin MainActivity.kt
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.res.stringResource
import com.pantrixui.android.components.elements.button.PantrixButton
import com.pantrixui.android.foundation.theme.PantrixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PantrixTheme {
                PantrixButton(text = stringResource(R.string.save), onClick = { /* … */ }, tagKey = "save")
            }
        }
    }
}
```

```xml res/values/strings.xml
<resources>
    <string name="save">Save</string>
</resources>
```

:::callout
**A project from Android Studio's template starts with Material:** its activity draws a `MaterialTheme` of its own and depends on `androidx.compose.material3`. Take that line out of the dependencies and delete the template's `ui.theme` package, or keep them beside `com.pantrixui.android:material3` to move a screen at a time: [the bridge](/docs/guides/material3).
:::

## Give it your brand {#preset toc="Your brand" optional}

A `DesignPreset` holds a brand's colours for light and dark, its type, its shapes and any component's overrides. The [theme builder](/theme) writes one for you.

```kotlin Harbor.kt
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.pantrixui.android.foundation.theme.preset.DesignPreset
import com.pantrixui.android.foundation.token.color.Dark
import com.pantrixui.android.foundation.token.color.Light
import com.pantrixui.android.foundation.token.color.PantrixColor
import com.pantrixui.android.foundation.token.color.PantrixColors
import com.pantrixui.android.foundation.token.color.PantrixPalette
import com.pantrixui.android.foundation.token.shape.PantrixShapes
import com.pantrixui.android.foundation.token.shape.rememberPantrixShapes
import com.pantrixui.android.foundation.token.typography.PantrixTypography
import com.pantrixui.android.foundation.token.typography.rememberPantrixTypography

object Harbor : DesignPreset {
    override val name: String = "Harbor"

    override fun colors(dark: Boolean): PantrixColors {
        val teal = PantrixPalette.Teal
        return if (dark) {
            PantrixColors.Dark.copy(
                primary = PantrixColor(
                    color = teal.shade400,
                    onColor = teal.shade950,
                    container = teal.shade900,
                    onContainer = teal.shade100
                )
            )
        } else {
            PantrixColors.Light.copy(
                primary = PantrixColor(
                    color = teal.shade700,
                    onColor = Color.White,
                    container = teal.shade100,
                    onContainer = teal.shade900
                )
            )
        }
    }

    @Composable
    override fun typography(): PantrixTypography = rememberPantrixTypography()

    @Composable
    override fun shapes(): PantrixShapes = rememberPantrixShapes()
}
```

```kotlin MainActivity.kt
setContent { PantrixTheme(preset = Harbor) { App() } }
```
:::

## See it first {#demo}

[The demo](/android) has a page for each component and foundation, in English and Turkish. Its APK is on [the library's release](https://github.com/develappsancho/pantrix-ui-android/releases/tag/v1.0.0).

## Where next {#next}

:::cards
- [Your first form](/components/text-area): Text fields, a text area and FormState.
- [Theming](/docs/theming): Colour roles, type, shapes and motion.
- [On Android](/docs/platforms): The activity, the system's settings and what changes by version.
- [Testing](/docs/testing): Tags, PantrixTestTheme and Maestro.
:::
