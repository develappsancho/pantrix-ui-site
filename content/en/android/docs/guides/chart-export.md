---
title: Exporting a chart as a file
description: How a Pantrix chart is exported as PNG, SVG and PDF, what the library does and what it leaves to the app, how the file made reaches the user on Android, and the limits of the three kinds of file.
---

The chart **makes** the file and **hands** it to the app; it does not save it, share it or download it. Foundation's `FileSaver` gives it to the user, in the system's window for a new document (section 3); a file's share sheet is the app's. A text or a link is sent by foundation's `ShareSheet` ([the sharing guide](/docs/guides/sharing)).

Everything said here of the library was seen in tests that run in this repository, or by looking at the files made; which was seen where is written in section 6. The piece for sharing in section 3 is an app's own code, not the library's; where it was tried is in section 6.

## 1. Use {#use}

Exporting is a parameter: in a chart given no `export`, nothing shows.

```kotlin
PantrixLineChart(
    data = months,
    x = { it.name },
    values = revenue,
    export = ChartExport(fileName = "revenue") { file ->
        // file.name = "revenue.svg", file.mimeType = "image/svg+xml", file.bytes = the content
        share(file)
    }
)
```

Given `export`, an export button comes up among the chart's own buttons (beside the zoom buttons where there are any). The reader presses the button and chooses the kind; the chart makes the file and hands it to `onExport`.

:::table
| Field | What it says | Default |
| :--- | :--- | :--- |
| `formats` | The kinds the reader chooses from, in their order. Where one kind is given, no choice opens: the button makes that file | All three: PNG, SVG, PDF |
| `fileName` | The file's name, without its extension | `"chart"` |
| `scale` | The PNG's pixels to a dp. It does not depend on the screen's density | `2f` |
| `background` | The picture's ground. `Color.Unspecified` is the theme's `background`; `Color.Transparent` draws no ground | The theme's ground |
| `padding` | The room the picture leaves around the chart, on each side. The ground is under the room too | `12.dp` |
| `onExport` | The `ChartExportFile` made is handed to it | Required |
:::

`export` is in `PantrixChart` and the six short charts above it (line, area, bar, range, waterfall, candlestick), and in every one of the other fourteen kinds: pie, gauge, progress circle, meter group, status tracker, sparkline, scatter, radar, polar, heatmap, treemap, funnel, sankey and Gantt. In each it is at the end of the signature; in `PantrixProgressCircle` alone it comes before `content`, so that the last lambda stays the content inside the ring.

The button stands in a row above the chart, on the side where the lines end. In a chart with axes it is in the same row as the zoom buttons. A chart given no height grows by this row; a chart given a height keeps its height, and its drawing is that much shorter.

:::sketch chart-export
:::

## 2. What is in the file {#what-is-in-the-file}

The file shows the chart **as it is on the screen**:

*   A series taken out from the legend is out in the file too (it stands faint in the legend).
*   Of a chart that is looked at closer (`zoom`), the part in view goes into the file.
*   The place pointed at, the tooltip, the zoom buttons and the navigator's strip are **not** in the file.
*   The legend, wherever it stands on the screen, is under the plot in the file. So is the colour scale of a heatmap and of a treemap with a scale: the least value, the colours' run and the greatest value, from the side where the lines start.
*   Content the caller gives as a composable is not in the file: the `center` in a pie's hole, the `center` in a gauge's middle, the `content` inside a progress circle. The value the gauge writes in its middle itself is in the file. The line under a status tracker that writes the name of the block shown is not in the file either.
*   There is `padding`'s room around the chart. The chart's box on the screen ends where its text ends (the room around it is given by the card it stands in); in a picture with no room, an axis's numbers stand right at the picture's edge.
*   A file taken while the entry animation runs shows the chart's end state too.

The three kinds are made from the same drawing; the differences between them are these:

:::table
| Kind | What | Text | Size (a chart of two series over twelve months) |
| :--- | :--- | :--- | :--- |
| PNG | A picture of pixels; as sharp as `scale` | In the app's typeface, as on the screen | Tens of kilobytes |
| SVG | Lines and shapes; sharp at every size | Real text (`<text>`), in the sans-serif typeface of whoever opens the file | A few kilobytes |
| PDF | One page, lines and shapes; sharp at every size | Real text in Helvetica; a line Helvetica cannot write as a picture | A few kilobytes |
:::

### Why the text differs from the screen's

SVG and PDF do not carry the app's typeface: the library does not have the typeface's file. In SVG the text is written in the sans-serif typeface of the program that opens the file, in PDF in Helvetica, which every PDF reader has. These typefaces' letters can be narrower or wider than the app's; each line is written in the **middle** of the room it takes on the screen. A number beside an axis may therefore stand a pixel or two closer to the axis, or farther from it.

In PDF, Helvetica writes the letters of the Western European languages and of Turkish (for Turkish's six letters the file carries an encoding of its own). A line that holds a letter Helvetica cannot write (an Arabic name, the sign `₺`) is put on the page as **its own picture**: four times as sharp as the screen's density, but not endlessly sharp like everything else, and it cannot be selected as text.

## 3. Getting the file to the user {#getting-the-file-to-the-user}

`onExport` takes a `ChartExportFile`: `name`, `mimeType`, `format`, `bytes`. Foundation's `FileSaver` gives it to the user: the system's window for a new document ([the files guide](/docs/guides/files), 3.4).

:::table
| Way | What it is | What it asks for |
| :--- | :--- | :--- |
| Saving | "Save as" (`ACTION_CREATE_DOCUMENT`), `FileSaver`'s way | An `Activity`'s result, which the library asks for |
| Sharing | The share sheet (`Intent.ACTION_SEND`) | A `FileProvider` in the app's manifest |
:::

`FileSaver` does not open the share sheet: on Android sharing needs a `FileProvider` and a file of paths, and were the library to declare them in its own manifest, every app that uses the library would get a provider. An app that wants to give the file to a message or an email opens the sheet itself, as the piece below does.

The export example among the chart examples (`ChartExported`) first shows the file made, and hands it to the library's saver with the button "Save the file" too:

```kotlin
val saver = rememberFileSaver()
PantrixLineChart(
    // ...
    export = ChartExport { file ->
        saver.save(PantrixFile(file.name, file.bytes, file.mimeType)) { result -> saved = result }
    }
)
```

The piece below is an app's own, for an app that wants to share the file.

### Android: the share sheet

```kotlin
val context = LocalContext.current
// save:
val folder = File(context.cacheDir, "exports").apply { mkdirs() }
val file = File(folder, name).apply { writeBytes(bytes) }
val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file)
val send = Intent(Intent.ACTION_SEND)
    .setType(mimeType)
    .putExtra(Intent.EXTRA_STREAM, uri)
    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
context.startActivity(Intent.createChooser(send, name))
```

The app chosen in the sheet reads the file by the address the `FileProvider` gives. The provider is declared in the app's manifest and opens only one folder of the cache:

```xml
<!-- AndroidManifest.xml, inside <application> -->
<provider
    android:name="androidx.core.content.FileProvider"
    android:authorities="${applicationId}.files"
    android:exported="false"
    android:grantUriPermissions="true">
    <meta-data
        android:name="android.support.FILE_PROVIDER_PATHS"
        android:resource="@xml/file_paths" />
</provider>
```

```xml
<!-- res/xml/file_paths.xml -->
<paths>
    <cache-path name="exports" path="exports/" />
</paths>
```

`FileProvider` is in the library `androidx.core`, which Compose already brings to the app. The manifest's `authorities` has to be the same as the address in the code; if it is not, `getUriForFile` throws. So it does if the file is outside the folder.

## 4. What to know {#what-to-know}

*   **The file is made with the press, on the main thread.** In a chart of twelve places it is not noticed. The vector file of a chart of tens of thousands of points, with its thinned line, can be hundreds of kilobytes, and making it can take longer than a frame; how long was not measured.
*   **An area fill with a gradient** is a real gradient in SVG, and in PDF is written as the colours with a grey mask beside them: the bars under it look as they do on the screen.
*   **Every number of the PDF is written in the page's own unit**; the page is not scaled and moved as a whole. macOS's drawing of PDF (Preview, Quick Look) drew a mask set up under a scaled page at the wrong size, and the gradient fill vanished; this would have shown in a file made on every device whose screen density is not 1 (every phone).
*   **The file of a chart with no values says "No data".** Where the chart is given content of its own with `empty`, that content is on the screen alone: a composable cannot be drawn into a file, so the file writes the theme's words.
*   **In the dark theme** the file's ground is dark too, and its text light. For a file to be printed on paper, `background = Color.White` is not enough: the text's colour comes from the theme. Such a file should be made in the light theme.
*   **Motion and the look.** The file is the size the chart last settled at on the screen: a file made on a narrow phone is narrow, one made in a wide window wide.
*   **SVG and PDF in a Robolectric test.** A drawing's path is read step by step with Android's `PathIterator`, which Robolectric's own renderer (`robolectric.graphicsMode=NATIVE`) gives a buffer whose address it takes from `java.nio`: the test's JVM opens the package to it, `--add-opens=java.base/java.nio=ALL-UNNAMED`, as the library's own tests do. Without it a test that chooses SVG or PDF fails; a PNG is made either way.

## 5. Automation and reporting {#automation-and-reporting}

The export button's tag is `.Export` after the chart's own tag: `Chart_<tagKey>.Export`, `PieChart_<tagKey>.Export`, `Gantt_<tagKey>.Export` and the others. Where a choice of kind opens, its rows' tags are `.Export_png`, `.Export_svg` and `.Export_pdf`. When a file is made, an `export` event is reported with the chart's own component name (`Chart`, `PieChart`, `Gauge`, `Gantt` …); its `format` property is the file's extension (`png`, `svg`, `pdf`). The file's name and content are not reported.

## 6. How it was verified {#verification}

:::table
| What | Where |
| :--- | :--- |
| The drawing kept as lines, shapes and words; how SVG and PDF are written; the PDF's table of parts and the length of its streams | `ChartExportFilesTest` (Robolectric) |
| The button, the choice of kind and its closing, the file's name and type, the PNG's size in pixels, the ground, the room, the screen's density, the part in view, a series taken out, dashed lines, marks, value labels, an axis's title, the picture of an Arabic name in the PDF | `ChartExportTest` (Robolectric) |
| The picture's legend: lines, centring, sample and name, right to left, a line by the tallest name | `ChartExportLegendTest` (Robolectric) |
| The other fourteen kinds: the button's place, each kind's file's name, event and text, the place pointed at not being in the file, the middle of the pie and of the gauge, the heatmap's scale and right to left, the button row's relation to the height | `ChartExportKindsTest` (Robolectric) |
| The PNG's pixels: the ground around, the chart inside | `ChartExportOnAndroidTest` (Robolectric, with Android's own bitmap) |
| Making it on Android | On the emulator (API 34, 2026-11-27), in the demo's export example, PNG was chosen: the file, "visits.png · image/png · 35 KB", was shown back in the demo; "Save the file" opened the system's window for a new document with the name `visits.png`, which was closed without saving |
:::

Not verified: the SVG and the PDF made on a device were not opened; the files of the other kinds were not looked at on a device; the PDF was not looked at in Adobe Acrobat or a browser; the piece for sharing in section 3 was not tried; printed output was not looked at; it was not tried on a real phone.
