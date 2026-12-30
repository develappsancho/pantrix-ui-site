# Pantrix UI site

The website of Pantrix UI, `pantrixui.com`, as a Compose Multiplatform app: the web (Wasm) first, and the same site on
Android, iOS and the desktop. It is built on Pantrix UI itself (`com.pantrixui`, the version in
`gradle/libs.versions.toml`): a release from GitHub Packages, a `-SNAPSHOT` from `mavenLocal`. Group:
`com.pantrixui.site`.

## How I want you to work

You are my eyes on the code. If something catches your attention while reading code or logs — a bug, a risk, a smell,
something surprising — flag it, even if it is unrelated to the task at hand.

## The owner's rules

The rules every change follows, for anyone who contributes, are in `CONTRIBUTING.md` (its Turkish copy beside it); these
are the owner's on top of them.

- **The owner commits.** Never a git command that writes, `git mv` included; read-only git is fine. Each hand-over ends
  with one commit message, one line `[TYPE][Summary]` (`CONTRIBUTING.md#commits`), and the files that go in it, by
  path: the commit skill, `.claude/skills/commit`, prepares it.
- **Reports to the owner in Turkish.** Code, KDoc, the content's Markdown in English, and the Turkish pages in Turkish.
  A guide in `docs/` is Turkish with its English beside it (`*.en.md`); a file at the root is English with its Turkish
  beside it (`*.tr.md`); the two are changed together (`CONTRIBUTING.md#languages`).
- **The design is matched one to one** (the design canvas: desktop 1440, tablet 834, phone 390 for each page). Where a
  Pantrix component cannot draw it, the library is revised, not worked around for good: a part the site draws for
  itself meanwhile says so in its KDoc.
- **The site is a usability test of Pantrix.** A bug or a gap found in the library goes into the library's
  `docs/OPEN_ITEMS.md` and the report, and is fixed in the library under its own rules (`pantrix-ui-cmp/CONTRIBUTING.md`).
- **build-logic's convention plugins are Kotlin classes** (`Plugin<Project>` in `build-logic/src/main/kotlin`), never
  precompiled `.gradle.kts` scripts.
- **MVI**, with every base in one module, `:core:base`.
- **Navigation is the site's own API** (`:core:navigation`), written to be reused by other projects; no
  navigation3-browser.
- **Web fonts**: the library's fix for a typeface that arrives late (preloads in `index.html`, `PantrixTypefaceGate`).
- **Pantrix from both repositories** (owner, 2026-10-30): a release from GitHub Packages, with the token in
  `~/.gradle/gradle.properties` (`GitHubPackagesUsername`, `GitHubPackagesPassword`), a `-SNAPSHOT` from `mavenLocal`,
  published from the library's repository; the catalogue's version chooses (`settings.gradle.kts`). The deploy (Coolify
  on a VPS) comes at the end.
- **Nothing of yours in `.claude/`**, but the library's skill `pantrix-ui` in `.claude/skills/` (owner, 2026-10-30):
  the site is the library's first app, and is built with the skill and the MCP server an app is given (`.mcp.json`).
  The commit skill, `.claude/skills/commit`, is the site's own, adapted from the library's (owner, 2026-10-30).
  `local.properties` holds a token and is never copied or printed.
- **The site's address is never written by hand** (owner, 2026-10-30): `site.url` in `gradle.properties` is the one
  place, which the build gives the static pages, the content (a page writes `{{site}}`), the share images and the apps
  (`BUILT_SITE_ADDRESS`); the app gives `SiteAddress` (the web app the address it was opened at); a running stack is
  served at `SITE_URL`.
- **A backend is Spring Boot**: `:server`, which serves the library's MCP server at `/mcp` (`PantrixMcp.http()`), and
  the one of the library for Jetpack Compose at `/mcp/android`, without the Ktor the MCP SDK brings. That of the library
  for SwiftUI, written in Swift, runs on a Mac alone: the site answers for it at `/mcp/ios` itself, in Kotlin, from the
  documents on its release (owner, 2026-12-25).
- **Pantrix UI Android on the site** (owner, 2026-12-24): one site with a library switch in its header, not a
  documentation of its own; what is done and what is left is in `docs/OPEN_ITEMS`. Its repository,
  `develappsancho/pantrix-ui-android`, is public, and the site links to it. The choice is the frame's
  (`SiteUiState.library`), kept by each app's `LibraryMemory`, and on the web by nothing (owner, 2026-12-30: an address
  opens the same page for everyone, `/` in Compose Multiplatform); an address of a library's page wins over it. The
  documentation, the components, the guides and the changelog have a page for each library; the search, Foundations,
  Adaptive UI, the theme builder and the pages for assistants are one page that speaks for the one chosen
  (`Words.orOfAndroid`, `Block.Code.inLibrary`). What is Compose Multiplatform's alone says so (`LibraryNotice`).
  Pantrix UI iOS, for SwiftUI, is the switch's third (`Library.Ios`, 2026-12-25), with its start page, its components'
  pages, its documentation, its guides and its changelog in Swift. On the pages that are one for every library its words
  are `orOfIos`'s, in files of their own (`AdaptiveInSwift`, `AiInSwift`, `PresetSwift`), a size is in points
  (`Words.measuredIn`), and a content page's block in Swift is the one named `<anchor>-swift` (`writtenFor`).
- **A colour for each library** (owner, 2026-12-25): with Jetpack Compose chosen the site wears a teal, with SwiftUI a
  violet, and with Compose Multiplatform its blue (`SiteAccent`), in the mark, the buttons, the links and what is
  chosen. What shows the library is drawn in `PantrixPreset` whatever the library: a component's examples and styles,
  and Foundations (`InPantrixColors`). A page reads the accent from the theme (`colors.primary`, `SiteTheme.colors.mark`
  and `accentLine`) and never writes a blue of its own.

## Project map

| Path | What it is |
| :--- | :--- |
| `app/shared` | The composition root: `SiteApp` (theme, header, sidebar, menu, `PageDisplay`: Navigation 3's `NavDisplay` with the demo's page transitions, `PageTransitions.kt`), `SiteViewModel`, the site's links (`SiteNavigation.kt`), Koin (`SiteKoin.kt`); `wasmJsMain/WebSite.kt` (address, browser history, typeface gate); `iosMain/MainViewController.kt`; `jvmTest/PageScreenshotTest.kt` and `screenshots/jvm/`: the pages' screenshots; `jvmTest/SiteAppTest.kt` and a `…PageTest.kt` for each screen: the frame and every screen pressed through, all drawn by `SiteUnderTest.kt` |
| `app/webApp`, `app/desktopApp`, `app/androidApp`, `app/iosApp` | The four entry points; each starts Koin with `startSiteKoin()` and draws `SiteApp`. The web one is built twice, as Wasm (`site-wasm.js`) and as JavaScript (`site-js.js`), and its own `site.js` starts the one the browser can run: the JavaScript build where Wasm's garbage collection is missing (Chrome before 119, Safari before 18.2), in WebKit (Safari and every browser on iOS: WebKit 27.2's Wasm compiler leaves the Wasm build blank) or where the Wasm build fails before it has drawn; the static HTML where neither runs, and while the app is late to draw (fifteen seconds, `late`), which then takes the page; `src/loaderTest` tests `site.js` with Node's test runner, `src/browserTest` the built site in Chrome |
| `app/maestro` | The Maestro flows of the app's main paths on a phone, found by the components' tags: launch, the header, the menu, a component's page, the search, the library, the language, the theme and the references (`site.maestro`: `maestroTest`, `maestroIosTest`) |
| `core/base` | MVI: `UiState`, `UiAction`, `UiEffect`, `BaseViewModel`, `BaseScreen`, `LoadState` |
| `core/navigation` | `Navigator`, `NavigationHistory`, `BrowserNavigationHistory` (History API: path addresses, each entry keeping the stack it was written with, so a reload and Back or Forward reopen it) |
| `core/model` | `SiteAddress` (the site's address: on the web the page's own, in an app `site.url`, written by `site.address` as `BUILT_SITE_ADDRESS`), `Route`, `Language`, `Library` (the three libraries a reader chooses between, each with its package and its release), `Page` and its blocks, `ContentFiles`, `LibraryFacts` (the library's counts the site says, its components and its guides, counted by the build in the `com.pantrixui:mcp` jar: `site.library-facts`, `BUILT_COMPONENT_COUNT` and `BUILT_GUIDE_COUNT`; a content page writes the components' as `{{components}}`; the guides and the demo's pages of Pantrix UI Android are counted in its own jar); `GuideCatalogue` (each guide's topic, summary, tags and platforms, kept in the site; what is said otherwise of Pantrix UI Android's, and which guides it has, in `AndroidGuides`, and of Pantrix UI iOS's in `IosGuides`, two of them under keys of its own: `GuideCatalogue.answering` finds a library's guide for another's, `lint` for `detekt`), `Changelog`, `ComponentIndex` and `ComponentPage`, `FoundationSection`, `SearchIndex`, `DemoPages` (a component's key, where the demo's other pages stand), `ShareImage`; `AssistantFiles` (what an assistant is given of each library: its server, its release's files, the documents the site serves), `LibraryCode` (an app's code as each library has it), `Ask` (what the server's tools answer with) and `Highlighter`, which colours code at build time and at run time |
| `core/routing` | `SiteRoutes`: the one table of addresses (`/docs/installation`, `/tr/docs/installation`), and which pages there are of each library (`hasLibraries`: the documentation, the components, the guides and the changelog, `/android/components/button`, `/tr/android/docs/guides/sharing`; `hasPageOf` says which library has its own); a page that is one for both has no library in its address, and shows the one the reader chose |
| `core/i18n` | `SiteStrings`: the frame's words in English and Turkish; `LandingHeads`: the landing pages' titles (their windows' too) and descriptions |
| `core/designsystem` | `PantrixPreset`, `SiteTheme`, `SiteType`, `SiteColors`, `SiteAccent` (the colour the site wears for each library), `SiteTypefaces`, `SiteIcons`, `BySize`, `SitePreview` (what a preview is drawn in, and its sizes), `Ligatures` (in Turkish an `i` after an `f` keeps its dot); `chrome/` (header, the switch of the libraries, `LibrarySwitch`, with `LocalLibrary` and `LocalChooseLibrary`, sidebar and its `NavList`, menu, foot), `content/` (blocks, a guide's pieces, code, article page, page header, "On this page", a page's foot, a landing page's bands, the live stage of an example, the frames of a sketch: `PhoneFrame`, `WindowFrame`, `SketchControls`) |
| `core/content` | `ContentRepository`: the pages, components and search index the content tool wrote, read from the resources; `ReleaseRepository`: the desktop app's latest release, from GitHub's API over each platform's own HTTP client (`fetchText`); `AskRepository`: the MCP server of the library chosen (`SiteAddress.mcpOf`), a `tools/call` request over each platform's own client (`McpClient`, `postJson`), its structured content read as a Kotlin library's server gives it (`McpAskRepository`, read against the real server in the JVM's tests) or as Pantrix UI iOS's does (`SwiftAskRepository`, read against the site's own in the server's tests) |
| `core/testing` | Test doubles: `FakeContentRepository`, `FakeAskRepository` |
| `feature/docs` | A page of the documentation (`DocViewModel`, `DocScreen`, `DocRoute`), a guide (`GuideArticle`), the guides (`GuidesScreen`), the changelog (`ChangelogScreen`) and the page for an address with no page; `sketch/`: each guide's live sketch, Pantrix's own components running on the page (`GuideSketches` maps them to the guides' keys; those that differ in an Android app in `AndroidSketches`, in an iOS app in `IosSketches`) |
| `feature/components` | The components' grid (`ComponentsScreen`) and a component's page (`ComponentScreen`): its examples live and as code (`ExamplePreview`, from the live examples the build writes), how it works, its API, its styles and colours on each platform (`StyleValues`), accessibility, tags and changes |
| `feature/home` | The landing page: hero, live showcase, the choice of a project (`HomeProjects`), sections, its end (`HomeWords` holds its words) |
| `feature/libraries` | The start pages of the libraries for one platform, one layout (`LibraryStart`) in the words of each: Pantrix UI Android's (`/android`, `AndroidSay`) and Pantrix UI iOS's (`/ios`, `IosSay`): a form drawn as the platform draws it, the two libraries compared, the same screen in both, the demo and what an assistant is given |
| `feature/foundations` | Foundations: colours, type, spacing, shapes, icon sizes, elevation, shadows, motion and density, each read live from the theme |
| `feature/theme` | The theme builder: controls, a live preview and the `DesignPreset` it writes as Kotlin, or as Swift for the library for SwiftUI, copied or downloaded (`ThemeBuilder`, `PresetCode`, `PresetSwift`) |
| `feature/adaptive` | Adaptive UI: the window simulator, which draws the library's real scaffolds in a `PantrixWindowFrame` (`Simulator`, `SimApps`) |
| `feature/ai` | The page for coding assistants: setup, the MCP server and what it answers; and the page that asks the server (`/ai/ask`, `AskScreen`, `AskViewModel`): the chosen library's server, its tools called one by one, in the page's language, their answers read as data |
| `feature/roadmap` | The roadmap: its board, the server-driven UI preview, whose samples are written by the library's contract (`SduiSamples`; checked with the schema and the test reader in its `sdui/contract` when either changes), and the native libraries |
| `feature/download` | The desktop app's page: the latest release's version, size and SHA-256, read from GitHub's API (`ReleaseRepository` in `core/content`), the platforms, the steps of installing it and checking the download, and a picture of the app's window |
| `feature/references` | The references (`/references`): the apps built with Pantrix UI, from `content/references.json` (both languages in one file, read by `ReferencesReader`), the site first and featured, every other one a card in All projects, narrowed by platform; a card's picture is the app's own screen where the module has one (`ReferencePictures`: `reference_<key>.webp` and `reference_<key>_dark.webp`), its mark where not |
| `feature/search` | ⌘K search: a `PantrixModal` with its results (`SearchResults`, pure and tested) over the index the content tool writes |
| `tools/content` | Programs that run at build time or by hand. `MainKt`: `content/<language>/**.md` with the site's pieces (`:::steps`, `:::facts`, `:::aside`, `:::sketch`, …) to JSON, with each library's changelog, components and search index, Compose Multiplatform's from the `com.pantrixui:mcp` jar and Pantrix UI Android's from the `com.pantrixui.android:mcp` jar (under `android/`), and Pantrix UI iOS's from the zip of documents on its release (under `ios/`: `SwiftLibrary` reads its Swift, in the order of Compose Multiplatform's components). `LiveMainKt`: the examples the site runs, as Kotlin: the demo's, or the site's own where it writes some (`SiteExamples`). `GuidesMainKt`: the guide pages in `content/<language>/docs/guides/`, Pantrix UI Android's in `content/<language>/android/docs/guides/` and Pantrix UI iOS's in `content/<language>/ios/docs/guides/`, from each library's guides in its jar or its zip (`GuidePages`), run by hand with `./gradlew :core:content:writeGuidePages`; Compose Multiplatform's `keyboard-dismissal` is written by hand and left as it is |
| `tools/prerender` | Run after each web distribution: every page's static `index.html` in the folder of its address (its head, its other language, what a shared link shows, and its words as plain HTML, hidden where the browser runs the app), the `404.html`, `sitemap.xml`, `robots.txt`, and each library's `llms.txt` with its links led to the site's pages (`LlmsFiles`: Compose Multiplatform's at the root, Pantrix UI Android's under `/android`, Pantrix UI iOS's under `/ios`) |
| `tools/render` | Draws the app with Compose on the JVM at build time: the landing pages' words read from their semantics (`LandingMainKt`; parts marked `Modifier.live()` and the controls are left out) and each page's share image (`ShareMainKt`); both run only when what they read has changed |
| `tools/fonts` | `site_fonts.py`, run by hand with fontTools: the site's two fallback fonts in `core/designsystem`, cut from Noto's, Noto Sans Arabic's Arabic block and Pantrix Site Symbols (the site's own marks, `↵ ∿ ▦ ◎ ✓ ✗ ⟳`), so that a browser fetches no font from Google. A new mark on a page that neither Plus Jakarta Sans nor a fallback has goes into its `SYMBOLS` |
| `server` | The site's server, Spring Boot on the JVM, which runs beside the site on its host: the library's MCP server over Streamable HTTP at `/mcp`, and Pantrix UI Android's at `/mcp/android` (`McpEndpoint`, each library's `PantrixMcp.http()`; the build packs Android's with the MCP SDK it is built with, under a name of its own, `androidMcpJar`: the two libraries are not always on one SDK, and a class path holds one); and Pantrix UI iOS's at `/mcp/ios`, written here (`ios/`: `IosDocuments` reads the zip on its release, which the build unpacks among the resources, `IosTools` the tools, `McpHttp` the transport), its allowed origins in `application.properties` (`pantrix.mcp.origins`); `./gradlew :server:bootJar` makes the jar that runs by itself, on `PORT` or 8080 |
| `.claude/skills/pantrix-ui`, `.mcp.json` | The library's skill and its MCP server, as an app of the library takes them: the skill written by the library's jar (`java -jar "$PANTRIX_MCP_JAR" skill .claude/skills`), the server the same jar, which each machine names in `PANTRIX_MCP_JAR`: the jar attached to the library's release, or `~/.m2/repository/com/pantrixui/mcp/<version>/mcp-<version>-all.jar` after a local publish |
| `content` | The pages, in English and Turkish, Pantrix UI Android's own under `<language>/android/` and Pantrix UI iOS's under `<language>/ios/`: a page the site has for each library is written for all three, or the build stops (a page writes the library's count of components as `{{components}}`, and how many groups the site shows them in as `{{groups}}`, a word in its language); `references.json`: the apps built with Pantrix UI, an app that draws with every component writing `"components": "all"`; `examples/<language>/<key>.md`: a component's examples the site writes itself, in place of the demo's (the data table's) |
| `deploy` | Putting the site up: two images built on this machine from Gradle's outputs, the site's files behind nginx (`web/Dockerfile`, `web/default.conf`) and the server (`server/Dockerfile`), in one Compose stack (`compose.yaml`; `compose.local.yaml` builds them here, opens port 4004 and serves the site at `http://localhost:4004`); `SITE_URL`, the address a stack is served at, is written into the files as the web container starts (`web/05-site-address.envsh`, `web/40-site-address.sh`) and allowed by the server; `deploy.sh local` builds, runs and checks it, `check.sh` checks any address. Nothing is compiled on the host: `deploy.sh web` pushes both images to GHCR and has Coolify put them up (`CoolifyUrl`, `CoolifyToken`, `CoolifySiteUuid` in `~/.gradle/gradle.properties`), `deploy.sh desktop` makes the macOS app a signed and notarized DMG (`desktop/macos-dmg.sh`) on the release's GitHub page, `deploy.sh release` does both. A version is the date, `YY.M.D`; `--dry-run` sends nothing |
| `docs/OPEN_ITEMS` | What is left open on the site: seen and not done, or waiting for a look or a decision, in Turkish with its English beside it (`*.en.md`) |
| `docs/deploy` | The deploy's guides, in Turkish with their English beside them (`*.en.md`): `ARCHITECTURE_GUIDE` (what runs where and why: each diagram a picture in `images/`, `name.png` and `name.en.png`, its Mermaid source folded under it) and `DEPLOY_GUIDE` (the steps). A diagram's source changed, `node docs/deploy/draw-diagrams.mjs` draws both languages' pictures again with Mermaid in headless Chrome |
| The root | `README`, `CONTRIBUTING`, `CHANGELOG`, `SECURITY`, `CODE_OF_CONDUCT`, each in English with its Turkish (`*.tr.md`), and `LICENSE` (Apache 2.0, as the library's) |

## Checks

- `./gradlew detekt lintKotlin` (`formatKotlin` fixes the layout).
- Previews: every screen has four in a `…ScreenPreviews.kt` beside it, the desktop's page and the phone's in the light
  and the dark theme, drawn from a sample state in `SitePreview`; a part of the design system has two, light and dark.
  `SitePreviewsTest` (a plain `jvmTest` of `app/shared`) fails while a screen lacks one, and draws every preview.
- Every screen pressed through (plain `jvmTest`s of `app/shared`): `SiteAppTest` the frame (menu, header's links and
  tools, language, theme, search) and a `…PageTest` for each screen (`HomeScreen` → `HomePageTest`), at 390×844,
  834×1194 or 1440×900, on the real content; `PageTestsTest` fails while a screen lacks one. They find nodes by their
  Pantrix tags and draw with `siteAt` in `SiteUnderTest.kt`: a test's clipboard, file saver and link handler, the
  test's own MCP server (`AskServerForTests.kt`), the site's address read from its navigator. The clock is driven by
  hand, so they scroll with their own `scrollTo` (Compose's `performScrollTo` never ends with such a clock), press the
  placed copy of a node (a breadcrumb measures copies it never places), and let a page come in after its address.
- Tests on every target: `./gradlew jvmTest iosSimulatorArm64Test wasmJsBrowserTest`. Common tests do not run in the
  Android host tree, as in the library.
- The web: `./gradlew :app:webApp:wasmJsBrowserDevelopmentExecutableDistribution`, the output copied out of the tree and
  served as the host will: a file as it is, an address with a page its folder's `index.html` with no redirect, any
  other address `404.html` with a 404. The static pages are written into the same folder after the distribution; a
  browser with scripts off shows them.
- The server: `./gradlew :server:test` asks every kind of MCP message over real HTTP.
- The page's loader, when `site.js` changes: `./gradlew :app:webApp:loaderTest` (part of `check`) runs it in a browser
  made of stand-ins.
- In a browser: `./gradlew :app:webApp:browserTest` builds the site and opens it in Chrome over the DevTools protocol
  (`src/browserTest/chrome.mjs`): the loader (which build starts, the JavaScript build after a broken Wasm one, the
  static words without Wasm) and the main paths, found by the tags in Compose's hidden copy of the semantics, which
  since Compose 1.13.0 is the page's own again once a menu, a sheet or a dialog has closed.
- The main paths on a device, when the shell, the header, the menu, the search or a page they lead to changes:
  `./gradlew :app:androidApp:maestroTest` and `./gradlew :app:shared:maestroIosTest`, with `-Pmaestro.device=` and
  `-Pmaestro.flows=`; the flows in `app/maestro` run on a phone (the Pixel 7 Pro emulator, the iPhone 18 Pro Max
  simulator).
- The desktop app's package, when its packaging or runtime changes: `./gradlew :app:desktopApp:smokeTest` opens the
  app `createDistributable` packages (a window opens) and fails where it closes or writes an error in fifteen seconds.
- The deploy, when `deploy/`, the server or the web build's output changes: `deploy/deploy.sh local` builds both images,
  runs the stack at `http://localhost:4004` and runs `deploy/check.sh` on it (pages, 404, compression, caching, `www`,
  `/mcp`, the build machine's paths in the Wasm); `deploy/deploy.sh stop` stops it. The owner's other containers run
  in the same Docker: touch only the stack `pantrix-ui-site`.
- The pages' screenshots, when a page's look changes: `./gradlew :app:shared:verifyRoborazziJvm` (about six minutes).
  `PageScreenshotTest` draws one page of each kind (21; a component's page, a guide, the changelog, the theme
  builder, Introduction, the AI page and detekt's settings with Jetpack Compose chosen, and a component's page,
  Introduction, Foundations, Adaptive UI and the AI page with SwiftUI; and the home page, `/android`, `/ios` and
  Installation in Turkish too) at 1440×900, 834×1194 and 390×844, and the home page at 951×669 too (a foldable open on
  its side), light and dark, on the desktop's Skia: 212 images in `app/shared/screenshots/jvm/`. A change that is meant
  is recorded again with `recordRoborazziJvm`, and the dark images are looked at too. A plain `jvmTest` leaves them out (`site.screenshots`).
  The system's theme and the screen's clock are fixed in the test, so a picture changes with neither the machine nor
  the day.
- When the library's version changes: `pantrix` in `gradle/libs.versions.toml` (and `android-compileSdkMinor`, where
  the library asks for a newer platform), `LibraryFacts.RELEASE` once it is released, the content's own lines
  (`installation.md`, `ai-assistants.md` and the demo's download in `references.json`), the roadmap (`RoadmapSay`),
  and the skill written again with the new jar (`java -jar "$PANTRIX_MCP_JAR" skill .claude/skills`), and
  the rough sizes of the AI page's files (`FilesSay`): the release's jar and zip, and the site's documents.
- When Pantrix UI Android's version changes: `pantrixAndroid` in `gradle/libs.versions.toml` (its MCP jar, which the
  server answers from and the components' pages, the guides, the changelog and the search are read from, from its own
  GitHub Packages with the same token), `LibraryFacts.ANDROID_RELEASE` with the lines beside it (`ANDROID_APK_TENTHS`,
  the demo's size, and `ANDROID_COMPOSE_BOM`), the content's own lines (`introduction.md`, `installation.md`,
  `ai-assistants.md` and `compatibility.md` in `content/*/android/docs/`), and the rough sizes of its files in
  `FilesSay`. An app takes it from a Maven repository with no token.
- When Pantrix UI iOS's version changes: `pantrixIos` in `gradle/libs.versions.toml` (its documents, the zip
  `pantrix-ui-ios-documents-<version>.zip` attached to its release, which asks for no token: the components' pages, the
  guides, the changelog and the search are read from it), `LibraryFacts.IOS_RELEASE` with the lowest iOS and Xcode under
  it, and the content's own lines (`installation.md`, `testing.md`, `ai-assistants.md` and `compatibility.md` in
  `content/*/ios/docs/`). The Swift on `/ios` (`IosSay`), on the roadmap (`NativeSay`) and in `content/*/ios/docs/` is
  compiled with the released package before it is changed, that of `testing.md` in a test target; so is that of
  `adaptive.md` and `ai.md` (the blocks named `…-swift`) and of the preset the theme builder writes. The server at
  `/mcp/ios` answers as the library's own does, which is built from its checkout (`ai/mcp`): a new version's two are
  asked the same questions, every tool, resource and prompt in both languages, and their answers compared. The sizes in
  `AiInSwift.files` are looked at too.
- When a library's guides change: take its new version (a release, or a `-SNAPSHOT` published to `mavenLocal`), run
  `./gradlew :core:content:writeGuidePages` and look at the diff of `content/*/docs/guides/`,
  `content/*/android/docs/guides/` and `content/*/ios/docs/guides/` before handing it over. A new guide needs its line
  in `GuideCatalogue`, one in `AndroidGuides` or `IosGuides` where that library has it, and its sketch in
  `GuideSketches` first.
- The library's repository is private (owner, 2026-10-29): `LibraryFacts.REPOSITORY_IS_OPEN` is false, and the site
  leads no link to it. "Report a problem", "Edit this page on GitHub", the changelog's feed and file, the roadmap's
  suggestion and the foot's GitHub wait for it; a guide's link to one of its files is the file's name alone. When it
  opens, the switch is set and `writeGuidePages` is run again.
- Two of the repository's files have a copy on the site, which a guide's link to them leads to
  (`GuidePages.SITE_COPIES`): `config/detekt/detekt.yml` and `demo.yml` in `content/*/docs/detekt-settings.md` (the
  English with its comments translated). When one changes in the library, the page is written again by hand.
