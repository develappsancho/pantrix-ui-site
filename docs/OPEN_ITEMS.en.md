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
*   [ ] **What is left between the site and the library round's APIs (2026-10-28).**
    *   Where: `core/designsystem/…/chrome/NavList.kt`, `feature/adaptive/…/SimApps.kt`.
    *   What: the side menu is the site's own `NavList` and not `PantrixSidebar`. On the site the row of a group of components both leads to a page and shows its components under it; a `SidebarItem` with children only opens and closes, in 1.0.0 as well.
    *   Decided (2026-12-23): `NavList` stays. The counts at the end of the rows in the adaptive page's simulator are written with `SidebarItem.badge` (there since 0.4.0).

## 2. The Loader

*   [ ] **The loading ring stays for good in two cases (2026-10-31).**
    *   Where: `app/webApp/src/webMain/resources/site.js`, `failed` and `wasmFailed`.
    *   What: where the JavaScript build stops before its first frame on an error that is not Wasm's (syntax the browser does not know, say), the loader does not see it. Nor is there a time limit where the Wasm build hangs with no error.
    *   Proposed: show the page's static words on any error before the first frame, and give the Wasm build a time limit. The library's demo and its web compatibility guide have the same loader; the fix is reported there too.

## 3. What Is Not Told Yet of Pantrix UI 1.0.0

*   [ ] **A compatibility page, `/docs/compatibility` (2026-12-23).** What 1.x promises and what it does not; the calls that change from 0.3 and 0.4 to 1.0.0 in a table. Today there is one sentence on the changelog's page.
*   [ ] **Icon sizes and shadows in Foundations (2026-12-23).** `PantrixTheme.iconSizes` and `PantrixTheme.shadows` are not on the page; they are to be added in the layout of its Elevation section. The search and `llms.txt` then lead the library's `icon-sizes` page there too (`DemoPages`).
*   [ ] **The Jetpack Compose tab comes back to Installation (2026-12-24).** Once `com.pantrixui.android` is published. In 26.12.3 the tab gave a version that was not (`0.1.0`), and it was taken out.
*   [ ] **The parts in the home page's tour are drawn by the site (2026-11-05).** `feature/home/…/HomeTour.kt`, `ApiChip`: since 0.4.0 `PantrixChip` takes its type by `ChipStyle.labelRole`; whether that gives the code's face at the design's size (12.5) is to be tried.

## 4. Looks

*   [ ] **The simulator's menu title runs under the frame's corner (2026-12-24).** `/adaptive`, the laptop's size: "Shop admin" is drawn with no room at its sides, and its first letter is under the window's round corner (`feature/adaptive/…/SimApps.kt`). It was so in 26.12.3 too.

## 5. Seen in Compose

*   [x] **On the web the screen reader's copy stops at a link within a link (2026-12-23).**
    *   Where: Compose Multiplatform 1.13.0, `splitTextAndLinks` (`A11YImplementationUtils.kt`); on the site, `/docs/ai-assistants`.
    *   What: the content tool wrote a second link inside a link whose words are an address. On two ranges one within the other Compose throws an `IllegalArgumentException`, and the flow that writes the hidden copy stops.
    *   Done (2026-12-24): the tool writes no second link in a link's words (`MarkdownBlocks.kt`, `PageReaderTest`). The bug in Compose has not been reported to JetBrains: that is the owner's to decide.
