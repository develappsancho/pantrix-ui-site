---
title: The rules of an adaptive interface
description: The rules of how an interface written with Pantrix UI Android adapts to the window: what to look at while writing a screen or a component, what changes and what stays the same.
---

Three documents complete one another:

:::table
| Document | What it says |
| :--- | :--- |
| This one | The rules: what is to be done |
| [Fitting the window](/docs/guides/adaptive) | What the library gives: how the API works |
| [Which window helper, when](/docs/guides/adaptive-usage) | Sample cases: a sign-in screen, a table, showing and hiding |
:::

## 1. Principles {#principles}

1. **The window, not the device.** The layout is chosen by the size of the window and not by the kind of device. A split screen, and a window of its own on a tablet or a Chromebook, change size freely; a foldable that is opened becomes a tablet in an instant. "Is this a tablet" is not a layout decision.
2. **The width chooses the layout.** The height says whether there is room to stack one thing on another. The posture says whether the window is parted in two at the hinge.
3. **A screen looks at the window, a component at its own box.** A screen asks `PantrixTheme.window`. A component does not know where it will be put: it asks the place it is given (`BoxWithPantrixWindow`).
4. **A finger and a mouse take the same target.** On Android the touch target is 48 dp on a tablet with a mouse too.
5. **Content is called from one place.** When the window changes, the layout around it changes; the content stands in the same place and its state (the selection, the scrolling, the text typed) is kept.

:::sketch adaptive-rules
:::

## 2. Window classes {#window-classes}

### Width

:::table
| Class | Width (dp) | Where it is seen | Margin | Gutter |
| :--- | :--- | :--- | :--- | :--- |
| **Compact** | < 600 | A phone, a foldable's cover screen | 16 | 16 |
| **Medium** | 600–839 | A tablet held upright, an open foldable, a split screen | 24 | 16 |
| **Expanded** | 840–1199 | A tablet on its side, a phone on its side | 24 | 24 |
| **Large** | 1200–1599 | A large tablet, a Chromebook's window | 32 | 24 |
| **ExtraLarge** | ≥ 1600 | An external screen, a wide Chromebook window | 32 | 24 |
:::

The limits are Android's window size classes (600 / 840 / 1200 / 1600). A product can give the theme limits of its own; the numbers in this document are then read as its numbers.

*   **Rule:** the layout is chosen by the class, and not by the size itself. What reads the class is composed again only when the class changes.
*   **Rule:** where a class has no design of its own, the layout of the one below it holds. ExtraLarge follows Large.
*   **Today:** `PantrixTheme.window.widthClass`, `byWidth(...)`, `responsive(...)`, `isNarrow`, `rememberWindowIsAtLeast(dp)`.

### Height

:::table
| Class | Height (dp) | Where it is seen |
| :--- | :--- | :--- |
| **Compact** | < 480 | A phone held on its side, a low window |
| **Medium** | 480–899 | A phone held upright, a tablet on its side |
| **Expanded** | ≥ 900 | A tablet held upright |
:::

A phone held on its side comes out Expanded by its width (a phone of 411 dp: 891 × 411 dp), but it has no room up and down: every bar that lies across takes a seventh of the screen. **The short window rule** (while the height is Compact):

*   The width still chooses the layout: the navigation stands at the side.
*   There is no fixed bar at the bottom; the main action is in the header.
*   There is no sheet from the bottom: menus and confirmations are popovers, forms are side sheets.
*   The tabletop posture is outside this rule (section 4).

**Today:** `heightClass`, `byHeight(...)`, `isShort`. `PantrixScaffold` moves the navigation to the side by the width, so on a phone on its side it is at the side. The menu, the date picker and the supporting pane look at the width too: since a phone on its side is Expanded by its width, the menu there is a popover and the supporting pane is a pane at the side (section 10). They do not look at the height besides: a window that is both short and Compact in width still opens the menu as a sheet from the bottom.

## 3. Layout measures {#layout-measures}

*   **Rule:** a page keeps its content in from the sides by `PantrixTheme.layout.margin`. The value is not chosen by hand.
*   **Rule:** between columns and panes that stand side by side there is `PantrixTheme.layout.gutter`.
*   **Rule:** the density (`Compact`, `Spacious`) scales the air alone: the margin, the gutter, the padding, the height. The corners, the width of lines and the limits of the classes are not scaled.
*   **Rule:** a component in a pane takes the measure of its own box and not the window's: `PantrixTheme.layout(box)`.
*   **Rule:** a page's grid has `PantrixTheme.layout.columns` columns: 4, from Medium on 8, from Expanded on 12. How wide a part is comes from `layout.spanWidth(available, span)`.
*   **Rule:** text that is read is no wider than `PantrixTheme.layout.maxContentWidth`: 1040 dp from Large on, and no limit in the narrower classes. `Modifier.maxContentWidth()` keeps content to that width. A page of cards, tables and boards takes the whole width: that is the default of `PantrixPageScaffold` (`PageWidth.Full`); a page that is read is limited with `PageWidth.Content`.
*   **Today:** all four measures are there: the margin, the gutter, the number of columns, the greatest width of content.

## 4. Foldable postures {#foldable-postures}

:::table
| Posture | How it is told | Rule |
| :--- | :--- | :--- |
| **Closed** (the cover screen) | The window is Compact, there is no hinge | The same as the phone's layout. Opened, it goes on with the same screen, the same selection and the same place in the scrolling. |
| **Open, flat** | There is a hinge, the screen is in one piece | The layout of its class. There is no need to keep away from the hinge. |
| **Book** | Half open, the hinge upright | Two panes part exactly at the hinge; nothing comes on the hinge. |
| **Tabletop** | Half open, the hinge lying across | The upper half is for what is looked at; the controls, the forms and the navigation are in the lower half. |
:::

*   **Rule:** no content is put on a hinge that parts the window (`posture.separatingFold`), and controls that are touched do not stand near it.
*   **Rule:** the hinge of a device of two screens parts at every angle; the hinge of a foldable of one screen parts only while it is half open.
*   **Today:** `PantrixTheme.window.posture`, `isBook`, `isTabletop`, `byPosture(...)`. `PantrixScaffold` keeps the navigation at the bottom at every width in the tabletop posture. `PantrixTwoPane` parts two panes exactly at the hinge and leaves the strip the hinge wants free between them (`clearance`); `PantrixTheme.window.paneCount()` says how many panes to show, at least two at every width in the book posture. A layout written by hand reads the hinge in its own node with `rememberFoldsInNode()`.

Who tells of the hinge:

:::table
| Platform | Source | State |
| :--- | :--- | :--- |
| Android | Jetpack WindowManager (`FoldingFeature`) | Read |
:::

An app that reads the hinge itself gives the posture to the theme: `rememberPantrixWindow(posture = …)`.

## 5. Input {#input}

:::table
| Platform | The smallest touch target |
| :--- | :--- |
| Android | 48 dp, on a tablet with a mouse too |
:::

*   **Rule:** the size a component is seen at is its own style's; the room it keeps around itself goes by the finger. The two are separate things.
*   **Rule:** hover is only a help. Whatever shows on hover is reached by the keyboard and by touch as well.
*   **Today:** the touch target is `PantrixTheme.platform.minTouchTarget`; a theme of other habits gives its own: `PantrixPlatform(minTouchTarget = …)`.

## 6. Components {#components}

*   **Rule:** a component does not ask the window. The same table can be put in a narrow pane of a wide window; had it asked the window it would draw a table there too, and would not fit.
*   **Rule:** a component learns of its own place with `BoxWithPantrixWindow` and asks its box what a screen asks the window (`isNarrow`, `byWidth`, `widthClass`).
*   **Rule:** the selection of a component of two forms (a table and a list, say) is kept outside the component; it is not lost as the form changes.

## 7. Showing and hiding {#showing-and-hiding}

:::table
| By what | When | How |
| :--- | :--- | :--- |
| The window | Not shown where there is no room | `window.isNarrow`, `byWidth(...)` |
:::

*   **Rule:** what is hidden for want of room is not lost, it is moved elsewhere: to a menu, to a second row, to a page of its own.
*   **Rule:** changing it is often better than hiding it: a button with a label becomes an icon in a narrow place.

## 8. Continuity and state {#continuity-and-state}

*   **Rule:** as the window grows and shrinks and the device is folded and opened, the reader stays on the same screen. The chosen item, the place in the scrolling and the text of a form that is not saved are kept.
*   **Rule:** content is not called separately from each branch of the layout. Content that is called separately is other content to Compose, and its state starts again.
*   **Rule:** content that has to change its place is moved with `movableContentOf`.
*   **Rule:** state that has to be kept is in `rememberSaveable` or in a ViewModel.
*   **Today:** `PantrixScaffold` calls its content from one place. For the Activity not to be created again as the window changes, `configChanges` is written in the manifest (the sample app has it).

## 9. Theme {#theme}

*   **Rule:** an app has one root theme. The language, the analytics and the styles are said there.
*   **Rule:** where a part of a screen is to look different (a dark panel, a dense table) a second theme is opened inside, and only what changes is given: `PantrixTheme(darkTheme = true) { … }`. The inner theme takes every setting it is not given from the outer one; a dark part's colours are the preset's dark set where the look was set up with a preset.
*   **Rule:** a test and a preview pin the window: `PantrixTheme(window = PantrixWindow(DpSize(…)))`. A test of behaviour that goes by a class gives its window itself; the test's own window is Robolectric's `qualifiers`.

## 10. What changes with the size {#what-changes-with-the-size}

The table is today's default of the library's components. The scaffolds look at their own place and not at the window; a menu and a date picker at the window they open in.

:::table
| Part | Compact | Medium | Expanded | Large and above |
| :--- | :--- | :--- | :--- | :--- |
| Navigation (`PantrixScaffold`) | A navigation bar at the bottom | A rail at the side | A rail at the side; from 1088 dp on a sidebar | A sidebar at the side |
| The page's title (`PantrixPageScaffold`, `PageTitlePlacement.Adaptive`) | In the top bar | In the top bar | At the head of the content, large | At the head of the content, large |
| List and detail (`PantrixListDetailScaffold`) | One pane; the detail opens in the list's place | One pane; the detail opens in the list's place | The list and the detail side by side | Side by side; an extra pane beside them too |
| Supporting pane (`PantrixSupportingPaneScaffold`) | A sheet from the bottom | A sheet from the side | A pane at the side | A pane at the side |
| A row's menu, a date picker (`OverlayPresentation.Adaptive`, `DatePickerPresentation.Adaptive`) | A sheet from the bottom | A popover | A popover | A popover |
| Confirmation (`PantrixDialog`) | A dialog in the middle | A dialog in the middle | A dialog in the middle | A dialog in the middle |
| The page's actions (`actions` of `PantrixPageScaffold`) | In the header, with their icons; those with no room in the "…" menu | In the header, with their labels | In the header, with their labels | In the header, with their labels |
:::

*   **Navigation:** the scaffold moves the navigation from the bottom to the side at 600 dp (`ScaffoldStyle.sideNavigationMinWidth`); what stands at the side is the app's to choose: `PantrixNavigationRail` or `PantrixSidebar`. An adaptive `PantrixSidebar` (its default) turns into its rail by itself where its column would leave less than 840 dp to what is beside it: with a column of 248 dp, in a place narrower than 1088 dp. In the tabletop posture the navigation is at the bottom at every width (section 4).
*   **List and detail, supporting pane:** the scaffold counts its own room; the book posture makes two panes at every width, and the panes meet at the hinge. With `SupportingPanePresentation.Pane` the supporting pane opens in the main content's place where it is narrow.
*   **Popovers and select boxes:** `PantrixPopover`, `PantrixSelect` and `PantrixMultiSelect` are popovers at every width; `presentation = OverlayPresentation.Adaptive` makes them as the menu is.
*   **What does not change with the window:** a confirmation is a dialog in the middle at every width, and the main action is in the header in a narrow window too. A screen that wants a confirmation from the bottom in a narrow window, or an action fixed at the bottom, sets it up itself: `PantrixSheet`, and the `bottomBar` of `PantrixScaffold`.

## 11. What there is today {#what-there-is-today}

:::table
| Subject | State |
| :--- | :--- |
| The window, the classes, the helpers | There |
| The layout measures (margin, gutter, number of columns, greatest width of content) | There |
| A component's own box (`BoxWithPantrixWindow`) | There |
| The touch target | There |
| The posture: from Jetpack WindowManager | There |
| Two panes, the number of panes, the hinge's place in a node | There |
| Scaffold: the navigation's place, the tabletop posture | There |
| Inheriting in a theme inside a theme | There |
| The navigation components | There |
| The list and detail scaffold, the supporting pane, the tabletop layout | There |
| Sheets and menus that adapt, layers at the hinge | There |
:::

## Sources

*   [Use window size classes | Android Developers](https://developer.android.com/develop/adaptive-apps/guides/use-window-size-classes)
*   [Make your app fold aware | Android Developers](https://developer.android.com/develop/ui/compose/layouts/adaptive/foldables/make-your-app-fold-aware)
