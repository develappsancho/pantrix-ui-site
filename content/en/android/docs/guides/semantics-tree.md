---
title: A small semantics tree
description: What a screen of many rows puts into Android's accessibility tree, why TalkBack then reads a row in pieces and a test driver reads a tree far longer than the screen, how the tree is kept small, and how it is measured. The problem is not Pantrix's own: it shows the same way in every Jetpack Compose app that composes hundreds of semantics nodes on one screen at once.
---

Which of what is said here was seen on the emulator, which was read in the source of Google's Compose UI, and which was not verified is written apart in section 6.

## 1. The problem {#problem}

:::aside semantics-tree
### Symptom

*   TalkBack stops on each text of a row: a customer's name, then the city, then the total, three swipes for one thing.
*   A long page written as a `Column` puts every row in the tree, off the screen too: a test driver (UiAutomator, Maestro) that reads the window's tree reads all of it, and a screen reader's reading order runs through rows nobody sees.
*   A test that looks for a text finds it in pieces, or twice: once in the row and once in a row off the screen.
:::

### Cause

Compose gives Android's accessibility services the semantics tree through the view's accessibility delegate (`AndroidComposeViewAccessibilityDelegateCompat`):

*   **Every composed node is a node of the tree.** What the composition holds is in it, not only what is on the screen: hundreds of rows in a `Column` are in the tree even off the screen.
*   **Each node that says something is a stop.** A row's texts that are not merged are read one by one, each a stop of its own for TalkBack's swipe.
*   **The tree is read as it is asked for.** A service asks for the nodes it needs, and a test driver for all of them; neither stalls the screen while it reads (section 6), but what it reads is as long as what was composed.

## 2. The solution {#fix}

The tree is kept small. There are three ways, from the largest effect down:

:::table
| Way | What is done | What it gains |
| :--- | :--- | :--- |
| Composing only what is seen | Long content is a `LazyColumn` or a `LazyVerticalGrid`, not a `Column` | Only the rows on the screen are in the tree; whatever the screen's length, the count of nodes is what the screen holds |
| Merging what is one thing | A row that says one thing, a name and its value, a cell, takes `Modifier.semantics(mergeDescendants = true) {}` | TalkBack reads it as one piece, a single stop |
| Leaving out what is not to be read | A shape that is only decoration, an icon beside a text that means the same, takes `Modifier.clearAndSetSemantics {}` | That node and what is under it leave the tree |
:::

Three details:

:::table
| # | Detail | What is done |
| :--- | :--- | :--- |
| 1 | A merged node is read whole: a card of many texts merged is one long reading | What is short is merged: a line, a cell. Not the whole of a card of many texts |
| 2 | A test tag inside a merging node is not in the merged tree | A test finds it with `useUnmergedTree = true` |
| 3 | In a lazy list a row that leaves the screen leaves the composition too | What the row keeps with `rememberSaveable` comes back; what it keeps with plain `remember` starts again. So that a row that takes the focus does not stay behind a bar, the rows say the list's room (the [scroll-padding](/docs/guides/scroll-padding) guide) |
:::

## 3. With Pantrix {#with}

### 3.1. A list's page

A long page is a `PantrixLazyPageScaffold`: its heading and its header are the list's first rows, and its rows are composed as they come into view. The content takes the list's room as `contentPadding` (`LazyPageScope`); each row says it, so that a row that takes the focus by the keyboard does not stay behind a bar at the bottom:

```kotlin
PantrixLazyPageScaffold(title = "Orders") {
    val shown = Modifier.scrollPadding(contentPadding)
    items(orders, key = { it.id }) { order -> OrderRow(order, shown) }
}
```

Where a page builds its own list, `PantrixPageScaffold(scroll = PageScroll.None)` gives the same room as `contentPadding`; the rows say it the same way.

### 3.2. Data table

`PantrixDataTable` has a cell read as one node; in the list a table becomes on a narrow screen, each line of a record too, the column's name with its value. What a cell holds to press, a button, is read on its own. A table whose row is pressed (`onRowClick`) already reads the row as one button. The test tag of something put inside a cell is found with `useUnmergedTree = true`.

## 4. Without Pantrix {#without}

The same two steps in any Compose project:

```kotlin
@Composable
fun OrderLine(name: String, value: String) {
    // A name and its value: one thing, one stop for TalkBack.
    Row(Modifier.semantics(mergeDescendants = true) {}) {
        Text(name)
        Text(value)
    }
}

@Composable
fun OrdersScreen(orders: List<Order>) {
    // Only the orders on the screen are composed.
    LazyColumn {
        items(orders, key = { it.id }) { order -> OrderCard(order) }
    }
}
```

## 5. Measuring {#measuring}

### 5.1. Counting the nodes in a test

A screen's count of nodes is counted in a test and held to a limit; it then does not grow by itself as the screen does:

```kotlin
@OptIn(ExperimentalTestApi::class)
fun ComposeUiTest.semanticsNodeCount(useUnmergedTree: Boolean = false): Int {
    fun count(node: SemanticsNode): Int = 1 + node.children.sumOf { count(it) }
    return count(onRoot(useUnmergedTree).fetchSemanticsNode())
}

@Test
fun the_orders_screen_keeps_its_tree_small() = runComposeUiTest {
    setContent { AppTheme { OrdersScreen(orders = sampleOrders(500)) } }
    val count = semanticsNodeCount()
    assertTrue(count < 300, "the orders screen holds $count semantics nodes")
}
```

The merged tree's count is close to the stops TalkBack makes; the unmerged tree's (`useUnmergedTree = true`) is every node composed.

### 5.2. On a device

The window's tree is read as a test driver reads it, and its nodes counted; the frames are read while the page scrolls:

```bash
adb shell uiautomator dump /sdcard/window.xml && adb shell cat /sdcard/window.xml | grep -o '<node ' | wc -l
adb shell dumpsys gfxinfo <package> reset
adb shell dumpsys gfxinfo <package>
```

## 6. Verification {#verification}

### Seen

On the Android emulator (API 34, a phone of 411dp, 2026-11-27), in the demo's debug build, on the Data Table page, a lazy page of sixteen examples:

:::table
| Reading | Nodes in the window's tree | Frames, median | 99th percentile |
| :--- | :--- | :--- | :--- |
| Nothing reading the tree | 137 | 17 ms | 34 ms |
| `uiautomator dump` in a loop | 137 | 17 ms | 34 ms |
:::

*   The page was scrolled up and down twelve times each way by `adb shell input swipe`, once with nothing reading the tree and once with `uiautomator dump` running in a loop beside it: the frames were the same. A dump took about two seconds.
*   The tree held what the screen showed: the page's examples are composed as they come into view.

### Tests

*   `DataTableTest.a_cell_and_a_record_s_line_are_each_read_as_one_thing`: a table's cell holds its text, a record's line in the list holds the column's name and the value, a record whose row is pressed holds them all.
*   `PageScaffoldTest.what_takes_the_focus_in_a_list_s_page_is_shown_above_the_bar_at_its_foot`: a list's page gives its rows its room, and a row that takes the focus stands above the bottom bar.
*   `DemoPagesTest`: every page of the demo is drawn in the lazy list, each example brought onto the screen in turn, in two languages.

### Not verified

*   That a cell is read as one piece was not listened to with TalkBack: in `uiautomator`'s tree the texts still show as the cell's children.
*   A page written as a `Column` of the same examples was not measured beside the lazy one.

## 7. Where in this repository {#repository toc="7. In the repository"}

:::table
| What | Where |
| :--- | :--- |
| The demo's lazy page | `app/src/main/kotlin/com/pantrixui/android/demo/page/ComponentPage.kt` (`ComponentPage`) |
| Data Table's cell and a record's line | `ui/components/src/main/kotlin/com/pantrixui/android/components/data/datatable/DataTableBody.kt` (`BodyCell`), `DataTableList.kt` (`RecordLine`) |
| A list's page and its room | `ui/components/src/main/kotlin/com/pantrixui/android/components/container/page/PageScaffold.kt` (`ListBody`), `LazyPageScope` (`PageAction.kt`) |
| Tests | `DataTableTest`, `PageScaffoldTest` (`ui/components/src/test`), `DemoPagesTest` (`app/src/test`) |
:::
