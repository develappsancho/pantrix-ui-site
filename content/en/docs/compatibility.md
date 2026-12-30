---
title: Compatibility
description: What Pantrix UI promises an app from one version to the next, what it does not, and what changes in the code of an app that comes to 1.0.0 from 0.4 or 0.3.
section: Project
---

## What 1.x promises {#promise}

From 1.0.0 on the versions follow [Semantic Versioning](https://semver.org/spec/v2.0.0.html). Raise the version and build: the code stays as it is.

:::rows
- **The source**: An app that compiles with one version of 1.x compiles with every later one. A name, a parameter, a type or a default a call relies on goes only in 2.0.0.
- **A warning first**: What is to go is deprecated before it goes, with what takes its place.
- **Tags**: The automation tags keep their form, since an app's tests find the components by them.
:::

## What it does not {#limits}

:::rows
- **The compiled form**: Code compiled against one version is not promised to run on another. An app compiles again when it raises the version, which Gradle does by itself; a library built on Pantrix publishes a version of its own for each version of Pantrix it is to run on.
- **Looks and words**: A minor version may refine how a component looks or what it says, and [the changelog](/changelog) says so. A screenshot test sees it.
- **A new value of an enum**: A minor version may add one, as 1.1.0 did `HapticType.KeyPress`. A `when` over the enum with no `else` has it to name, and the compiler says where. An app that names every value itself is the only one to change.
- **What it is built with**: The promise is about Pantrix's own API. The Kotlin, the Compose Multiplatform and the Android platform today's version asks for are in [Installation](/docs/installation#requirements).
:::

## Coming from 0.4 {#from-0-4}

1.0.0 makes the API's last breaking changes, all at once. An app changes only the calls it finds here.

:::table What a call becomes
| 0.4.0 | 1.0.0 |
| :--- | :--- |
| `PantrixStrings.English.copy(close = "…")` | `PantrixStrings.English.copy { close = "…" }` |
| `stacked = true` | `stacking = ChartStacking.Normal`, or `ChartStacking.Percent` for shares |
| `horizontal = true` | `orientation = ChartOrientation.Horizontal`; in a funnel Compose's `Orientation.Horizontal` |
| `TabBadge(…)`, `NavigationBadge(…)` | `ItemBadge(…)`, with the same fields |
| `showLabels = true`, `false` | `labels = NavigationLabels.Always`, `NavigationLabels.Never` |
| `sizeAxis = ChartAxis(…)` | `sizes = BubbleSizes(title = …, format = …, max = …)` |
| `SankeyAlign.Left`, `Right` | `SankeyAlign.Start`, `End` |
| `RadarGrid` | `RadialGrid` |
| `HeatmapScale`, `HeatmapBand` | `ChartColorScale`, `ChartColorBand` |
| `DecimationAlgorithm` | `ChartDecimationAlgorithm` |
| `visualTransformation = …` | A `TextFieldState` and an `outputTransformation`; for a password `PantrixSecureTextField` |
| `DefaultThickness`, `DefaultStartIndent` | `1.dp` and no indent, a divider's own unless told |
:::

Three more change where a call gives its arguments by position, imports a name or looks for a tag:

:::rows
- **Arguments by position**: Every chart takes its parameters in one order, and `title` comes after `modifier` in `PantrixDialog` and `PantrixSheet`. A call that names its arguments is as it was.
- **An import**: `PantrixProgressCircle` and `ProgressCircleStyle` are in `com.pantrixui.components.elements.progresscircle`.
- **A tag**: The tooltips of a sidebar's rail are tagged inside the sidebar: `Sidebar_main.Tooltip_crashes` in place of `Tooltip_crashes`.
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

## Coming from 0.3 {#from-0-3}

What changed in 0.4.0 comes first, then what is above.

:::table What a call becomes
| 0.3.0 | 0.4.0 |
| :--- | :--- |
| `compileSdk` 37.1 | `compileSdk` 37.2 |
| An icon's size in a style, `18.dp` | A step, `IconSizeRole.Medium`, or `IconSizeSpec.Fixed(18.dp)` |
| `ListItemStyle(oneLineHeight = …)` | `ListItemStyle(medium = ListItemSizeStyle(oneLineHeight = …))` |
| `TagStyle(height = …)` | `TagStyle(medium = TagSizeStyle(height = …))` |
| `PantrixIconButton(style = ButtonStyle(…))` | `PantrixIconButton(style = IconButtonStyle(…))` |
| A badge's `count`, an `Int` | A `Long` where it is read; an `Int` still makes one |
| The content of `PantrixTheme` or `ChartTooltip`, given by position | `content = { … }` |
:::

```kotlin RowStyles.kt
val Dense = ListItemStyle(
    medium = ListItemSizeStyle(oneLineHeight = 36.dp, twoLineHeight = 48.dp),
    horizontalPadding = 8.dp,
    chevronSize = IconSizeSpec.Fixed(18.dp)
)
```

:::callout
**A text in a card looks a little larger.** Since 1.0.0 a text given no style in a `PantrixCard`, a `PantrixDialog` or a `PantrixPopover` is set in the theme's `body`, where it was its `label`. It compiles as before; a screenshot test shows it. `ProvidePantrixTextStyle(PantrixTheme.typography.label)` around the card's content puts it back.
:::

## Where next {#next}

:::cards
- [Changelog](/changelog): Every change, version by version, the breaking ones marked.
- [Installation](/docs/installation): The version's lines, and what it asks for.
- [Roadmap](/roadmap): What is planned for 1.x.
:::
