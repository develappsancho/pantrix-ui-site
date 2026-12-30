# 📌 Open Items

Türkçesi: [OPEN_ITEMS.md](./OPEN_ITEMS.md)

This document keeps the site's work that was seen and not done then, or that waits for a look or a decision.

*   **How it is kept:** an item is added here as soon as it is seen. One that is done is not deleted: it becomes `[x]`, with when and by what it was done beside it.
*   **What it covers:** the site's own work alone. A bug or a gap seen in the library is reported to the library and fixed there.
*   **What an item says:** where it is, what it is and, where there is one, what is proposed.

## 1. Moved from the Library

Three items that stood in the library's open items and were taken here on 2026-12-23 as the site's own work.

*   [x] **The site stayed white on an iPhone 13 mini (2026-10-31).**
    *   Where: `app/webApp/src/webMain/resources/site.js` (the loader) and the two builds, `site-wasm.js` and `site-js.js`.
    *   What: on iOS 27.2 the page was white in Safari and in Chrome (both WebKit). The app ran and took taps, but what it drew was not seen; the same copy was drawn over HTTP and white over HTTPS.
    *   Note: since 26.11.2 WebKit is given the JavaScript build, as WebKit 27.2 leaves the Wasm build blank.
    *   Closed (2026-12-24): by the owner's decision, without being tried. Whether that change cured this phone has not been looked at; if it is seen again, a new item is opened.
*   [x] **Make HSTS longer and enforce the CSP (2026-10-31).**
    *   Where: `deploy/web/05-site-address.envsh` (`SITE_HSTS`), `deploy/web/default.conf.template`, `deploy/check.sh`.
    *   Done (2026-12-24): HSTS is a year (`max-age=31536000`), by the owner's decision without waiting out the week between on the host. The CSP is enforced (`Content-Security-Policy`). `check.sh` checks both.
    *   Measured (2026-12-24): with the policy enforced all 318 pages were opened on this machine, and what it could stop was done (downloading a file, exporting a chart, asking the server, asking GitHub, the JavaScript build): nothing was stopped. A break made on purpose is seen by the same tour.
*   [x] **What is left between the site and the library round's APIs (2026-10-28).**
    *   Where: `core/designsystem/…/chrome/NavList.kt`, `feature/adaptive/…/SimApps.kt`.
    *   What: the side menu is the site's own `NavList` and not `PantrixSidebar`. On the site the row of a group of components both leads to a page and shows its components under it; a `SidebarItem` with children only opens and closes, in 1.0.0 as well.
    *   Done (2026-12-24): the simulator's menu writes the counts at the end of its rows with `SidebarItem.badge`. `NavList` stays (decided, 2026-12-23).

## 2. The Loader

*   [x] **The loading ring stays for good in two cases (2026-10-31).**
    *   Where: `app/webApp/src/webMain/resources/site.js`, `styles.css`.
    *   What: where the JavaScript build stopped before its first frame on an error that is not Wasm's (syntax the browser does not know, say), the loader did not see it. Nor was there a time limit where the Wasm build hung with no error.
    *   Done (2026-12-24): a script the browser cannot read is taken as a failure that is known: in the Wasm build the JavaScript one starts, and in the JavaScript one the page's static words are shown. Where the first frame has not come in fifteen seconds the words are shown over the app (`late`), which goes on loading and takes the page once it draws; time spent in a tab behind another is not counted. Being late does not leave the Wasm build for the JavaScript one: on a slow network that would kill a sound download. Tests: `loaderTest` (19), the loader in `browserTest` (7).
    *   In the library: its demo's loader and its web compatibility guide have the same two gaps.

## 3. What Is Not Told Yet of Pantrix UI 1.0.0

*   [x] **A compatibility page, `/docs/compatibility` (2026-12-23).** What 1.x promises and what it does not; the calls that change from 0.3 and 0.4 to 1.0.0. Done (2026-12-24): the calls the tables give for 1.0.0 and the two examples were compiled with the library's 1.0.0. The changelog's link to `CONTRIBUTING.md#compatibility` leads to this page.
*   [x] **Icon sizes and shadows in Foundations (2026-12-23).** Done (2026-12-24): two sections in the layout of Elevation's, `icon-sizes` and `shadows`, their steps read from `PantrixTheme.iconSizes` and `PantrixTheme.shadows`. The search and `llms.txt` lead the library's `icon-sizes` page there (`DemoPages`). The design canvas has no drawing of the two.
*   [x] **The Jetpack Compose tab comes back to Installation (2026-12-24).** In 26.12.3 the tab gave a version that was not published (`0.1.0`), and it was taken out. Done (2026-12-24): `com.pantrixui.android` 1.0.0 is out, and the tab is back with its repository that asks for no token, its version and its tests' lines.
*   [x] **The parts in the home page's tour are drawn by the site (2026-11-05).** Done (2026-12-24): they are `PantrixChip`s (`HomeTour.kt`, `ApiChips`). `ChipStyle.labelRole` takes a role of the type scale and not a size, so the design's code at 12.5 is given by the `code` role of a theme around the chips.

## 4. The Library for Jetpack Compose on the Site

The owner's decision (2026-12-24): not a documentation of its own but a library switch in the one site (Compose Multiplatform, Jetpack Compose, then SwiftUI). In the two libraries' 1.0.0 all 108 components and 127 pages are the same; of the 984 examples both have, 823 differ in the package's name alone; and 27 of the 30 guides are in the Android library with a text of its own.

*   [x] **A. Installation, the roadmap and MCP (2026-12-24).** A tab in Installation, "Available · 1.0.0" on the roadmap, `/mcp/android` on the server.
*   [x] **B. The switch, `/android` and the components' pages (2026-12-24).** A choice in the header, remembered and shared by a link; a component's page shows the chosen library's import, code and API; a choice of project on the home page. Done (2026-12-24): written from the canvas's boards. A page with no text for Android has a line at its top that says so (`LibraryNotice`), which goes from each as C comes. Changed (2026-12-30, the owner's decision): the web keeps no choice, and `/` opens in Compose Multiplatform for everyone; the apps remember it.
*   [x] **C. Guides, changelog, search and the theme builder (2026-12-24).** With the chosen library's own text, versions and packages. Done (2026-12-24): Android's 27 guides are written from its own jar (`writeGuidePages`, `content/*/android/docs/guides/`) at addresses of their own (`/android/docs/guides/sharing`); the changelog and the search's index are one a library; the theme builder writes `R.font`; and `/ai/ask` asks the chosen library's server.
*   [x] **D. The documentation, Foundations, Adaptive UI and the AI page (2026-12-24).** Done (2026-12-24): Introduction, Installation, Theming, On Android (in the place of Platforms), Forms, Testing, the assistants' page and Compatibility have a text of Android's own at addresses of their own (`content/*/android/docs/`, `/android/docs/theming`); their code was compiled with the real `com.pantrixui.android` 1.0.0, and its tests run. `/foundations`, `/adaptive` and `/ai` stay at one address and speak for the chosen library. Android's documents for assistants are served under `/android/llms.txt`. `LibraryNotice` is left on Compose Multiplatform's repository files (`/docs/detekt-settings`) and on the guides about the web and the desktop alone.
*   [x] **E. The introduction of the iOS library (2026-12-25).** Done (2026-12-25): Pantrix UI iOS 1.0.0 is out. `/ios`, in the layout of `/android` (`feature/libraries`, one layout in the words of the two libraries): the steps of starting, what the two libraries differ in, its demo and the skill for assistants; the Swift on the page was compiled with the released package. The home page, Installation and the roadmap lead to it.
*   [x] **F. SwiftUI in the switch, with the components' pages (2026-12-25).** Done (2026-12-25): `Library.Ios`. The pages of the 108 components have their Swift import, examples, API and styles as iOS has them at `/ios/components/…`; the changelog and the API the search finds are its own too. The data is read from `pantrix-ui-ios-documents-<version>.zip`, attached to the release (`SwiftLibrary`); the order and the groups are Compose Multiplatform's. The live examples are Compose's drawing for iOS. The 563 style values the pages show were compared with the iOS library's sources: they are the same.
*   [x] **G. The guides and the documentation of SwiftUI (2026-12-25).** Done (2026-12-25): the 25 guides are written from the documents attached to the release (`writeGuidePages`, `content/*/ios/docs/guides/`), at addresses of their own (`/ios/docs/guides/sharing`) and with live sketches that fit iOS (`IosSketches`); Introduction, Installation, Theming, On iOS (in the place of Platforms), Forms, Testing, the assistants' page and Compatibility have a text of iOS's own (`content/*/ios/docs/`). The Swift in the documentation was compiled with the released 1.0.0 package. Two of iOS's guides have keys of their own; a library chosen on a guide opens the one that answers it (`lint` ↔ `detekt`, `accessibility-tree` ↔ `semantics-tree`: `GuideCatalogue.answering`). The steps of starting on `/ios` are gone, and Installation has their place. The line over a page not written for SwiftUI (`LibraryBand`) went with H.
*   [x] **H. Foundations, Adaptive UI, the theme builder and the AI page for SwiftUI (2026-12-25).** Done (2026-12-25): with SwiftUI chosen the pages speak in points and in Swift; the theme builder writes a `PantrixDesignPreset`; the documents are at `/ios/llms.txt`. The Swift the pages show and the preset the builder writes were compiled with the released 1.0.0 package. By the owner's decision the site serves the iOS library's MCP server itself at `/mcp/ios`, from the documents attached to the release (`server/…/ios`, Kotlin): asked the same 1247 things, it answered as the library's own Swift server does. When the library's version changes the two are asked again.
*   [x] **The part about server-driven UI told of the old sketch (2026-12-25).** Where: `/roadmap`, `SduiSay.kt`, `SduiSamples.kt`. Done (2026-12-25): the two samples are written by the library's new contract (the envelope, a message of A2UI 1.0, Pantrix's catalogue); both of them, in two languages and three sizes, were put through the contract's schema and its test reader (`sdui/contract`). Its safety, its components and the assistants' two tools are told as they were decided. The contract may change until 1.1.0 is published; the samples are checked again when it does. On the board "Swift on this site", which is done, gave its place to server-driven UI in the two native libraries.

## 5. Looks

*   [x] **A colour for each library (2026-12-25).** The owner asked for it: a reader should see at a glance whose pages they are on. Done (2026-12-25): Jetpack Compose is teal, SwiftUI violet and Compose Multiplatform blue (`SiteAccent`); a green and an orange were not taken, since they mean success and a warning on the site. The image of a shared link is in the colour of its page's library too. The design canvas has no drawing of the two colours.
*   [x] **The simulator's menu title runs under the frame's corner (2026-12-24).** `/adaptive`, the laptop's size: "Shop admin" was drawn with no room at its sides, and its first letter was under the window's round corner. Done (2026-12-24): a `PantrixSidebar`'s header gives itself its room, and the site gives it now (`SimApps.kt`).
*   [x] **In Turkish text "fi" was drawn without its dot (2026-12-25).**
    *   Where: every Turkish page, "Tipografi", "grafik", "Tarifi paylaş"; on Compose Multiplatform's pages too.
    *   What: Plus Jakarta Sans turns "f" and "i" into one joined letter, the i loses its dot and is read as "ı". The typeface has a rule of its own for Turkish (`locl`, `TRK`), but Compose 1.13.0 does not tell Skia the language given to a style (`localeList`): it was tried, and nothing changed.
    *   Done (2026-12-25): in Turkish the typeface is asked for no joined letters (`Ligatures.kt`, `fontFeatureSettings = "liga 0"`), in the site's type and in Pantrix's; `TurkishTypeTest` looks for the dot. The library needs it too: every app in Turkish lacks the same. It is not in 1.1.0 (looked at, 2026-12-30), and was told to the library's session for 1.2.0.

## 6. Seen in Compose

*   [x] **On the web the screen reader's copy stops at a link within a link (2026-12-23).**
    *   Where: Compose Multiplatform 1.13.0, `splitTextAndLinks` (`A11YImplementationUtils.kt`); on the site, `/docs/ai-assistants`.
    *   What: the content tool wrote a second link inside a link whose words are an address. On two ranges one within the other Compose throws an `IllegalArgumentException`, and the flow that writes the hidden copy stops.
    *   Done (2026-12-24): the tool writes no second link in a link's words (`MarkdownBlocks.kt`, `PageReaderTest`). The bug in Compose has not been reported to JetBrains: that is the owner's to decide.
