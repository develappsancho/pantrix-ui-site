# 📌 Open Items

Türkçesi: [OPEN_ITEMS.md](./OPEN_ITEMS.md)

This document keeps the site's work that was seen and not done then, or that waits for a look or a decision.

*   **How it is kept:** an item is added here as soon as it is seen. One that is done is not deleted: it becomes `[x]`, with when and by what it was done beside it.
*   **What it covers:** the site's own work alone. A bug or a gap seen in the library is reported to the library and fixed there.
*   **What an item says:** where it is, what it is and, where there is one, what is proposed.

## 1. Moved from the Library

Three items that stood in the library's open items and were taken here on 2026-12-23 as the site's own work.

*   [ ] **The site stayed white on an iPhone 13 mini (2026-10-31).**
    *   Where: `app/webApp/src/webMain/resources/site.js` (the loader) and the two builds, `site-wasm.js` and `site-js.js`.
    *   What: on iOS 27.2 the page was white in Safari and in Chrome (both WebKit). The app ran and took taps, but what it drew was not seen; the same copy was drawn over HTTP and white over HTTPS.
    *   Note: since 26.11.2 WebKit is given the JavaScript build, as WebKit 27.2 leaves the Wasm build blank. Whether that change cured this phone has not been looked at.
    *   Next: open the site on the phone in a normal tab and in a private one. If it is white in the private one alone, load it again with "Reduce Protections"; if it is drawn then, the cause is Safari's fingerprinting protection.
*   [ ] **Make HSTS longer and enforce the CSP (2026-10-31).**
    *   Where: `deploy/web/05-site-address.envsh` (`SITE_HSTS`), `deploy/web/default.conf.template`, `deploy/check.sh`.
    *   Done: HSTS went from five minutes to a week (`max-age=604800`, 2026-12-24).
    *   Left: a year (`max-age=31536000`) once a week has gone well. The CSP is only reported today (`Content-Security-Policy-Report-Only`): name the header `Content-Security-Policy` and change `check.sh` with it.
    *   Measured (2026-12-24): all 316 pages of the build with 1.0.0 were opened on this machine in headless Chrome, and none broke it. A break made on purpose was seen by the same tour. The pages were opened, and not used.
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
*   [ ] **The Jetpack Compose tab comes back to Installation (2026-12-24).** Once `com.pantrixui.android` is published. In 26.12.3 the tab gave a version that was not (`0.1.0`), and it was taken out.
*   [x] **The parts in the home page's tour are drawn by the site (2026-11-05).** Done (2026-12-24): they are `PantrixChip`s (`HomeTour.kt`, `ApiChips`). `ChipStyle.labelRole` takes a role of the type scale and not a size, so the design's code at 12.5 is given by the `code` role of a theme around the chips.

## 4. Looks

*   [x] **The simulator's menu title runs under the frame's corner (2026-12-24).** `/adaptive`, the laptop's size: "Shop admin" was drawn with no room at its sides, and its first letter was under the window's round corner. Done (2026-12-24): a `PantrixSidebar`'s header gives itself its room, and the site gives it now (`SimApps.kt`).

## 5. Seen in Compose

*   [x] **On the web the screen reader's copy stops at a link within a link (2026-12-23).**
    *   Where: Compose Multiplatform 1.13.0, `splitTextAndLinks` (`A11YImplementationUtils.kt`); on the site, `/docs/ai-assistants`.
    *   What: the content tool wrote a second link inside a link whose words are an address. On two ranges one within the other Compose throws an `IllegalArgumentException`, and the flow that writes the hidden copy stops.
    *   Done (2026-12-24): the tool writes no second link in a link's words (`MarkdownBlocks.kt`, `PageReaderTest`). The bug in Compose has not been reported to JetBrains: that is the owner's to decide.
