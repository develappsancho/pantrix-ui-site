---
title: Exporting a chart as a file
description: This guide is about taking a chart out of an app as a file: a PNG for a message, an SVG for a web page, a PDF for a report. It says how a chart gets the button, what is in the file and what is not, how large it is and in which colours, and how the file gets to the person.
---

## 1. The problem {#problem}

A chart is asked for outside the app sooner or later: in a presentation, in a mail to somebody without the app. With
SwiftUI alone there is a screenshot, which has the rest of the screen in it, or `ImageRenderer`, which draws a view
again:

- The view that is drawn again starts over. It does not know which series the reader has hidden or how close they
  looked, unless the app hands that down.
- What only belongs on a screen is drawn too: buttons, a tooltip, the strip for moving along.
- It gives pixels or a PDF. For an SVG, which a web page and a drawing program take, there is nothing.

The library draws a chart from a list of lines, shapes and words. The screen, the PNG, the SVG and the PDF are made from
the same list, so a file is the chart as the reader has it in front of them.

:::sketch chart-export
:::

## 2. The button {#the-button}

`export` gives a chart its export button. A chart without it has none.

```swift
struct RevenueChart: View {
    @Environment(\.pantrixFileSaver) private var saver
    let months: [Month]

    var body: some View {
        PantrixLineChart(
            data: months,
            x: { $0.name },
            values: [PantrixChartValue("revenue", String(localized: "Revenue")) { $0.revenue }],
            export: PantrixChartExport(fileName: "revenue") { file in
                Task { await saver?.save(PantrixFile(name: file.name, data: file.data, mimeType: file.mimeType)) }
            },
            accessibilityLabel: String(localized: "Revenue by month"),
            tagKey: "revenue"
        )
    }
}
```

The reader presses the button and chooses a kind. The chart makes the file and hands it to the closure. It does not save
it and does not share it: that is the app's to do, as in section 7.

:::table
| Parameter | What it says | Left out |
| :--- | :--- | :--- |
| `formats` | The kinds to choose from, in their order. With one kind there is no choice: a press makes the file | PNG, SVG and PDF |
| `fileName` | The file's name without its extension | `"chart"` |
| `scale` | The pixels of a PNG to each point of the chart | `2` |
| `background` | What the picture stands on. `.clear` puts nothing under it | The theme's `background` |
| `padding` | The room round the chart on each side, in points | `12` |
| `onExport` | Takes the finished `PantrixChartExportFile`: `name`, `mimeType`, `format`, `data` | Has to be given |
:::

### 2.1. Which charts have it

- All twenty charts of `PantrixCharts` take it as the parameter `export`.
- `PantrixProgressCircle` is in `PantrixComponents`, and gets its button from `PantrixCharts` by a call after it:

```swift
PantrixProgressCircle(value: 62, accessibilityLabel: String(localized: "Storage"), tagKey: "storage")
    .exporting(PantrixChartExport(fileName: "storage") { file = $0 })
```

### 2.2. Where the button stands

The button stands in a row over the chart, at the side where lines end, beside the zoom buttons where there are any.

- A large chart that is given no height grows by that row. One in a frame of a fixed height keeps the frame, and its
  plot is lower by the row.
- A small one, a sparkline, a meter, a status tracker or a ring, keeps its size, and the row is added over it.

## 3. What is in the file {#what-is-in-the-file}

The file shows the chart as it stands on the screen when the button is pressed.

:::table
| In the file | Not in the file |
| :--- | :--- |
| The plot, its axes, its marks and its labels | The place that is pointed at, and the tooltip |
| The legend, always **under** the plot, wherever it is on the screen | The chart's own buttons |
| The scale of colours of a heatmap and of a treemap that has one, under the plot | The strip of the navigator |
| The part in view of a chart that is zoomed | The places outside that part |
| A series the reader has hidden: only its name, faint, in the legend | The lines or the bars of that series |
| The value a gauge writes in its own middle | Views of the app's own: a pie's or a gauge's `center`, the middle of a ring, a funnel's `stageHead` and `stageFoot` |
| The patterns that tell series apart without colour, where the screen has them | The line under a status tracker |
:::

- **Motion.** A chart that is still coming in is exported as it will be when it has arrived.
- **No values.** The file says "No data" in the reader's language. A view the app gives for that, `empty`, is on the
  screen alone.
- **A title** is not part of a chart. If the file has to say what it shows, say it in `fileName` and in the text beside
  it.

## 4. The three kinds {#the-three-kinds}

:::table
| Kind | What it is | Its words | Good for |
| :--- | :--- | :--- | :--- |
| PNG | Pixels, as sharp as `scale` | As on the screen | A message, a document, anything that shows pictures |
| SVG | Lines and shapes, sharp at every size | Text, in a sans-serif typeface of whatever opens the file | A web page, a drawing program |
| PDF | One page of lines and shapes, sharp at every size | Text, in the app's own typeface, which is in the file | Printing, a report |
:::

An SVG does not carry the app's typeface. Another typeface has wider or narrower letters, so each line of text stands in
the middle of the room it had on the screen. A number beside an axis can be a little nearer to it, or further off. Where
the words have to look exactly as in the app, offer a PNG or a PDF:

```swift
PantrixChartExport(formats: [.pdf, .png], fileName: "revenue") { file = $0 }
```

## 5. The size {#the-size}

The picture is as large as the plot on the screen, with the legend under it and `padding` around it all.

- **A PNG's pixels** are that size times `scale`. A plot of 360 points with the usual `padding` of 12 is 384 points
  wide: 768 pixels at `scale: 2`, 1152 at `scale: 3`.
- **An SVG and a PDF** have that size in points, and are drawn at any size without loss. `scale` does not touch them.
- **A narrow screen makes a narrow file.** The same chart is wider from an iPad, or from an iPhone turned on its side.
- **The reader's type size** is in the file too. Whoever reads with large text gets a file with large text.
- **A legend beside the plot** goes under it in the file, so the file is narrower than the chart on the screen.

`scale` makes a PNG sharper, not larger in its layout: more pixels for the same number of labels. For a file with room
for more labels, show the chart larger: on a page of its own, or in a sheet as wide as the window.

## 6. Colours, light and dark {#colours-light-and-dark}

The file has the colours of the screen. In the dark theme the ground is dark and the words are light, which is right for
a message and wrong for paper.

Giving `background: .white` is not enough for that. It changes the ground alone, and the light words of a dark theme
cannot be read on it. Put the chart into a light theme instead, and the ground, the words and the series all follow:

```swift
struct PrintPreview: View {
    let months: [Month]
    let onExport: (PantrixChartExportFile) -> Void

    var body: some View {
        PantrixTheme(darkTheme: false) {
            PantrixCard {
                PantrixLineChart(
                    data: months,
                    x: { $0.name },
                    values: [PantrixChartValue("revenue", String(localized: "Revenue")) { $0.revenue }],
                    export: PantrixChartExport(formats: [.pdf], fileName: "revenue", onExport: onExport),
                    tagKey: "print"
                )
            }
        }
    }
}
```

The chart is light on the screen too, which shows the reader what they will get. A theme inside another takes everything
it is not given from the one around it: the type, the density and the language stay.

`background: .clear` leaves out the ground, for a file that is laid on a colour nobody knows yet. Its words are still
those of the theme: light ones need a dark page. The PNG and the SVG keep what is under them in sight.

For a print in black and white, `PantrixChartStyle(patterns: true)` tells the series apart by textures and dashes. They
are in the file as they are on the screen.

## 7. Saving it or sharing it {#saving-it-or-sharing-it}

### 7.1. Saving

The saver of the environment opens iOS's window for keeping a file, as in section 2. What it returns is in
[the guide to files](/docs/guides/files).

### 7.2. Sharing

iOS's share sheet takes a file by its address. Write the file into the temporary folder and offer it in a `ShareLink`:

```swift
struct SharedChart: View {
    @Environment(\.pantrixTheme) private var theme
    @State private var url: URL?
    let months: [Month]

    var body: some View {
        PantrixBarChart(
            data: months,
            x: { $0.name },
            values: [PantrixChartValue("orders", String(localized: "Orders")) { $0.orders }],
            export: PantrixChartExport(formats: [.png], fileName: "orders", scale: 3) { file in
                let place = URL.temporaryDirectory.appending(path: file.name)
                do {
                    try file.data.write(to: place)
                    url = place
                } catch {
                    url = nil
                }
            },
            tagKey: "orders"
        )
        if let url {
            ShareLink(item: url) {
                PantrixText(String(localized: "Share the picture"), color: theme.colors.primary.color)
            }
        }
    }
}
```

More on it is in [the guide to sharing](/docs/guides/sharing).

### 7.3. Showing it, copying it, sending it

`data` is the whole file, for whatever the app does with it:

```swift
import UIKit
import UniformTypeIdentifiers

// Shown again: a PNG, no larger than the chart was.
let picture = UIImage(data: file.data, scale: 3)

// On the clipboard, as a picture that a message or a note takes.
UIPasteboard.general.setData(file.data, forPasteboardType: UTType.png.identifier)

// An SVG is text in UTF-8.
let svg = String(decoding: file.data, as: UTF8.self)
```

`scale` of `UIImage(data:scale:)` is the one that was given to the export. Without it the picture is three times as
large on the screen.

## 8. A file without a press {#a-file-without-a-press}

The library has no call that makes the file from code. It is made of a chart that is on the screen, at the size it has
there, and by the reader's press. So a report that is written at night, or a picture for a widget, cannot be asked of
`export`.

What an app decides from code is what the file will hold. The `state` of a chart says which part is in view and which
series are hidden, and the file follows:

```swift
struct LastQuarter: View {
    @State private var state = PantrixChartState()
    let months: [Month]
    let onExport: (PantrixChartExportFile) -> Void

    var body: some View {
        PantrixLineChart(
            data: months,
            x: { $0.name },
            values: [PantrixChartValue("revenue", String(localized: "Revenue")) { $0.revenue }],
            zoom: PantrixChartZoom(),
            export: PantrixChartExport(fileName: "last-quarter", onExport: onExport),
            state: state,
            tagKey: "last_quarter"
        )
        .onAppear { state.zoom(to: 0.75...1) }
    }
}
```

## 9. Pitfalls {#pitfalls}

- **The file is made on the main thread**, as the press comes. A chart of a few dozen places is done at once. A line of
  tens of thousands of points is thinned first, as on the screen; without `decimation` every point goes into an SVG and
  a PDF, and the file is as large as that.
- **White paper from a dark theme.** Section 6: `background` alone does not do it.
- **A name with a slash or a date.** `fileName` goes into the file's name as it is. Write `revenue-2026-10`, not
  `revenue 10/2026`.
- **The extension twice.** `fileName: "revenue.png"` gives `revenue.png.png`.
- **A chart nobody can name.** `accessibilityLabel` is for a screen reader and does not go into the file. Whoever gets
  the picture needs a description beside it.

## 10. Automation, events and testing {#automation-events-and-testing}

- The button's tag is `.Export` after the chart's own: `Chart_revenue.Export`, `PieChart_sources.Export`. The rows of
  the choice are `.Export_png`, `.Export_svg` and `.Export_pdf`.
- VoiceOver reads the button as "Export" in the reader's language. The words are `exportChart` of the theme's strings.
- Each file is reported to the analytics as the action `export` of the chart, with its `format`. The name and the
  content are not reported.

What the app does with the file is tested without a chart, since a file can be made by hand:

```swift
import Testing

/// The file as the app's saver takes it.
func kept(_ file: PantrixChartExportFile) -> PantrixFile {
    PantrixFile(name: file.name, data: file.data, mimeType: file.mimeType)
}

struct ExportTests {
    @Test func `the file keeps its name and its kind`() {
        let svg = PantrixChartExportFile(
            name: "revenue.svg",
            mimeType: "image/svg+xml",
            format: .svg,
            data: Data("<svg/>".utf8)
        )
        #expect(kept(svg).name == "revenue.svg")
        #expect(kept(svg).mimeType == "image/svg+xml")
    }
}
```

A test of the whole way shows the screen in `PantrixTestTheme` with a `PantrixTestFileSaver`, presses the button by its
tag and looks at `files` of the saver. With one kind in `formats` one press is enough. How a test shows a screen is in
[the guide to testing](/docs/guides/testing).

## 11. What holds it {#verification}

:::table
| What | Where |
| :--- | :--- |
| One drawing for the three kinds, a PNG's size in pixels, the ground, the legend under the plot, an SVG that is well-formed | `ChartDrawingTests` |
| The button, a file of one kind, its name, type and words, the button of a ring | `ChartViewTests` |
| How the button looks over charts of several kinds | `ChartZoomScene` and `ChartExportKindsScene`, whose pictures `ScreenshotTests` compares |
:::

No test opens a PDF or an SVG in another program, and none prints one.

In the demo every page of a chart that has an export example shows the file it made, with its name, its kind and its
size, the picture of a PNG, and a button that saves it. The page "Chart" also has one kind alone, at three pixels to a
point, of a chart that is zoomed.
