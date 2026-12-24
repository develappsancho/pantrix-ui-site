---
title: Kurulum
description: Pantrix UI Android'i Jetpack Compose'la yazılan bir Android uygulamasına ekleyin, uygulamayı temasına sarın ve ilk bileşeni çizin. Deposu hesap da jeton da istemez.
section: Başlarken
---

## Ne istediği {#requirements}

:::facts
- Kotlin: 2.5.0 ya da daha yeni
- Compose: BOM 2026.12.00 ya da daha yeni
- Android: API 24, Android 7.0
- Android derlemesi: compileSdk 37.2; AGP 9.5.3 ile derlendi
- Pantrix UI Android: 1.0.0
:::

:::steps
## Depoyu ekleyin {#repository toc="Depo"}

`settings.gradle.kts`'de, Google'ın ve Maven Central'ın yanına:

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

Aynı paketler, kütüphanelerini oradan okuyan bir ekip için [GitHub Packages](https://github.com/develappsancho/pantrix-ui-android/packages)'ta da durur; GitHub onları okumak için bir jeton ister.

## Bağımlılığı ekleyin {#dependency toc="Bağımlılık"}

Uygulamanın modülünde tek bir satır. `foundation` onunla gelir; `PantrixTheme` hemen oradadır. Testler Robolectric'te çizer; Robolectric kütüphanenin yazı tiplerini, ikonlarını ve sözlerini Android kaynağı olarak okur.

:::tabs
### Koordinatlar

```kotlin app/build.gradle.kts
dependencies {
    implementation("com.pantrixui.android:components:1.0.0")
    testImplementation("com.pantrixui.android:testing:1.0.0")
    testImplementation("org.robolectric:robolectric:4.18.1")
    testImplementation("androidx.compose.ui:ui-test-junit4")
    testImplementation(kotlin("test-junit"))
    // Bir testin çizdiği etkinlik.
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}

android {
    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}
```

### Sürüm kataloğu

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

:::table Öteki modüller
- `com.pantrixui.android:testing`: Etiketle bulmak, `PantrixTestTheme`, cihaz hizmetlerinin yerine geçenler ve doğrulamalar
- `com.pantrixui.android:material3`: Material 3'e iki yönlü köprü, ekran ekran geçen bir uygulama için
- `com.pantrixui.android:detekt-rules`: Bir uygulamanın uyduğu kurallar, `detektPlugins` için
- `com.pantrixui.android:mcp`: Kodlama asistanları için MCP sunucusu
:::

## Uygulamayı temaya sarın {#theme toc="Tema"}

Tema, etkinliğin çizdiğinin kökünde bir kez durur ve uygulama kenardan kenara çizilir. Sistemin koyu modunu, azaltılmış hareketini ve dilini okur; altındaki her bileşen onları izler.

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
    <string name="save">Kaydet</string>
</resources>
```

:::callout
**Android Studio'nun şablonundan gelen bir proje Material'la başlar:** etkinliği kendi `MaterialTheme`'ini çizer ve `androidx.compose.material3`'e bağımlıdır. O satırı bağımlılıklardan çıkarın ve şablonun `ui.theme` paketini silin; ya da ekranları birer birer taşımak için onları `com.pantrixui.android:material3`'ün yanında tutun: [köprü](/docs/guides/material3).
:::

## Markanızı verin {#preset toc="Markanız" optional}

Bir `DesignPreset` bir markanın açık ve koyu renklerini, yazısını, şekillerini ve bileşenlere özel ayarlarını tutar. [Tema oluşturucu](/theme) sizin için bir tane yazar.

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

## Önce görün {#demo}

[Demoda](/android) her bileşen ve temel için, İngilizce ve Türkçe, bir sayfa var. APK'sı [kütüphanenin sürümünde](https://github.com/develappsancho/pantrix-ui-android/releases/tag/v1.0.0).

## Sırada ne var {#next}

:::cards
- [İlk formunuz](/components/text-area): Metin alanları, bir metin kutusu ve FormState.
- [Tema](/docs/theming): Renk rolleri, yazı, şekiller ve hareket.
- [Android'de](/docs/platforms): Etkinlik, sistemin ayarları ve sürümden sürüme değişenler.
- [Test](/docs/testing): Etiketler, PantrixTestTheme ve Maestro.
:::
