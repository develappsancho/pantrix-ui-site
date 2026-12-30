# Changelog

Türkçesi: [CHANGELOG.tr.md](./CHANGELOG.tr.md)

What changed on Pantrix UI's site, `pantrixui.com`, and in its apps, for someone who reads it or builds it.

- **Format:** this file follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/). A release is a deploy that
  changes what a visitor sees, and it is named by its date as three numbers, `YY.M.D` (`26.11.2`): the version its
  desktop app carries too.
- **What gets a line:** [CONTRIBUTING.md](./CONTRIBUTING.md#the-changelog) says which changes get one, and how it is
  written.

## [Unreleased]

## [26.12.30] - 2026-12-30

All three libraries in their 1.1.0, and an address that opens the same page for everyone, whatever library was chosen on
the last visit.

### Changed

- **Pantrix UI 1.1.0:** the lines that install the library, on the home page, in Installation and for coding
  assistants, the AI page's files and their sizes, the skill, the guides and the MCP server at `/mcp`, which gives an
  assistant the documents of 1.1.0. The components' pages show what it adds, live: a row of a list that is a switch or a
  checkbox as a whole, a mark before a row's second line, a sankey chart with its shares and a status partly filled.
- **Pantrix UI Android 1.1.0 and Pantrix UI iOS 1.1.0:** the lines that install them, their components' pages, guides
  and changelogs, the files for coding assistants and their sizes, the demo's APK, and the servers at `/mcp/android` and
  `/mcp/ios`; Compatibility says which release of theirs follows which.
- **The library chosen is not kept in the browser:** `/` opens in Compose Multiplatform for everyone, whatever was
  chosen on the last visit, where it turned into `/ios` or `/android`; a link to a library's page opens in that library
  as before. The apps still open in the one last chosen.
- **Guides:** sending a file to another app and a shortcut by the character that is typed, in all three libraries, the
  dot of a Turkish "fi" in Jetpack Compose's, and what else 1.1.0 changed.
- **Compatibility:** a new value of an enum, which a `when` that names every one of them has to name too.
- **Roadmap:** 1.1.0 among what shipped and among the versions; server-driven UI is made for 1.2.0, and the native
  libraries follow with it.

### Fixed

- **The start pages of the libraries for one platform:** the line that installs each is shown whole; Pantrix UI iOS's
  was cut before its version in every window, and Pantrix UI Android's on a phone.

## [26.12.25] - 2026-12-25

The site for all three libraries, each in its 1.0.0: Compose Multiplatform, Jetpack Compose and SwiftUI, chosen in the
header, with the pages, the code, the documents, the MCP server and the colour of each.

### Added

- **The rules of an adaptive interface:** one of the library's guides now, among the others under Guides, with a sketch
  to try: the margin, the gutter and the columns the theme gives a window of the size chosen.
- **A component's page:** fifty more examples, running live with their code: groups in a select, a tooltip a press
  keeps open, a step funnel with its losses, sizes of tags and list items, and more.
- **Roadmap:** 0.4.0 and 1.0.0 among what shipped and among the versions.
- **Compatibility:** a page about what 1.x promises an app and what it does not, with the calls that change on the way
  to 1.0.0 from 0.4 and from 0.3, beside the changelog.
- **Foundations:** the icon sizes and the shadows, each of their five steps drawn from the theme.
- **The library of your project:** a switch beside the site's name, between Compose Multiplatform, Jetpack Compose
  and SwiftUI.
  With Jetpack Compose chosen a component's page shows its import, its examples, its API and its styles as Pantrix UI
  Android has them, at an address of its own (`/android/components/button`) that opens in the same library wherever it
  is shared; the site's name leads to the start page of the library chosen; the choice is kept for the next visit,
  which opens at that page, and a page written for Compose Multiplatform alone says so.
- **A colour for each library:** the site is teal with Jetpack Compose chosen and violet with SwiftUI, in its mark, its
  buttons and its links, so that a reader sees whose pages these are; it stays blue for Compose Multiplatform. A
  component's examples, its styles and Foundations are drawn in the Pantrix preset, the same for all three.
- **Pantrix UI Android:** a page about the library for Jetpack Compose at `/android`: how it differs from Compose
  Multiplatform's, what changes when a screen moves between the two, its demo app and its MCP server.
- **Pantrix UI iOS:** a page about the library for SwiftUI at `/ios`: how it differs from Compose Multiplatform's, the
  same screen in both, its demo and what it gives a coding assistant. The home page, Installation and the roadmap lead
  to it.
- **SwiftUI in the switch:** each component's page with its Swift import, its examples, its API and its styles as iOS
  has them, at an address of its own (`/ios/components/button`), the library's changelog, and a search of its API and
  its guides.
- **SwiftUI's own guides and documentation:** with SwiftUI chosen the guides are the 25 of Pantrix UI iOS, in both
  languages and with live sketches of an iPhone's app; Introduction, Installation, Theming, On iOS, Forms, Testing, the
  AI assistants' page and Compatibility are written for an app in Swift, at addresses under `/ios/docs`. A library
  chosen on a guide opens the guide that answers it there: `pantrix-lint`'s for detekt's.
- **The rest of the site in Swift:** with SwiftUI chosen Foundations, Adaptive UI and the AI page speak of SwiftUI, in
  points and with its code; the theme builder writes the preset as a Swift file; and Pantrix UI iOS's documents are at
  `/ios/llms.txt` and `/ios/llms-full.txt`, with the library as data and its skill.
- **An MCP server for SwiftUI:** at `/mcp/ios`, with the same tools and answers as the one that comes with Pantrix UI
  iOS and runs on a Mac: an assistant is given its address alone, and the page that asks the server asks it too.
- **Jetpack Compose's own guides, changelog and search:** with Jetpack Compose chosen the guides are the 27 of Pantrix
  UI Android, in both languages and with live sketches of an Android app; the changelog is that library's, with its
  releases' feed; and the search finds its packages and its guides. Each has an address of its own, under `/android`.
- **Jetpack Compose's own documentation:** Introduction, Installation, Theming, On Android, Forms, Testing, the AI
  assistants' page and Compatibility are written for an Android app where Jetpack Compose is chosen, at addresses under
  `/android/docs`; Foundations, Adaptive UI and the AI page speak for the library chosen, with its code and its files.
- **For assistants:** Pantrix UI Android's documents at `/android/llms.txt` and `/android/llms-full.txt`, with the
  library as data and its skill, as Compose Multiplatform's are at the site's root.
- **Theme builder:** the Kotlin is written for the library chosen, and with Jetpack Compose the preview is Android's.
- **Asking the server:** with Jetpack Compose chosen the page asks Pantrix UI Android's server, and gives the address
  and the commands that add it to an assistant.
- **Home page:** "Which project is yours?", the way into the library of each kind of project.
- **Jetpack Compose:** an MCP server for an Android app's assistant at `/mcp/android`, which gives it the documents of
  Pantrix UI Android 1.0.0, and how to add it and its skill on the AI assistants' page.

### Changed

- **Header:** the search is a smaller box on a desktop, and its icon alone in a narrow window, where the links stay; on
  a phone GitHub is in the menu.
- **Pantrix UI 1.0.0:** the lines that install the library, on the home page, in Installation and for coding
  assistants, the AI page's files and their sizes, the skill, the guides and the MCP server at `/mcp`, which gives an
  assistant the documents of 1.0.0; Installation asks for `compileSdk` 37.2.
- **The adaptive page's simulator:** the shop's sidebar counts what is in the inbox and in the orders at the end of
  their rows, as the design draws it.
- **A page that is late to open on the web:** after fifteen seconds its words are shown to be read while the app goes on
  loading under them, and the app takes the page once it is there.
- **Changelog:** it says what 1.x promises: an app that compiles with one version of 1.x compiles with every later one.
- **Roadmap:** the libraries for Jetpack Compose and for SwiftUI can be taken today, each in its own 1.0.0; and
  server-driven UI is being made, for 1.1.0 of all three libraries. Its two samples are what a server sends by the
  contract the library has written, and the part tells how a description is checked and what it may name.

### Fixed

- **Turkish pages:** an "i" after an "f" keeps its dot, as in "grafik" and "Tipografi"; the two were drawn as one letter
  that reads as an "ı".
- **Guides:** six headings that wrote a name in small letters, as in "Opening the tags to android's automation".
- **Installation:** an Android app on Jetpack Compose is given Pantrix UI Android 1.0.0, from its own repository, which
  asks for no token, with what its tests need; the tab that page takes the place of named a version, 0.1.0, that was
  never published.
- **Code on a phone:** the names of a block's tabs take a second line where three stand side by side; they were cut.
- **A component's page:** the styles of nine components, the code editor, the diff view, the empty state, the graph,
  the icon button, the keycaps, the list item, the status bar and the toolbar, are shown with their values on each
  platform; the page left them out.
- **Download:** the page shows the latest version of the desktop app with its size and its SHA-256 on the web; the
  browser refused the request that asks GitHub for them.
- **The date and time components' pages:** the link to the date and time guide opens it; it led to an address with no
  page.
- **The page that asks the server:** a component of Adaptive UI's, as `PantrixTwoPane`, opens its own page; its link led
  to an address with no page.
- **Screen readers on the web:** on the AI assistants' page a screen reader reads on past the address of `llms.txt`,
  where what it is given of the page had stopped.
- **An old browser on the web:** where it cannot read the app's script the page's words are shown; the loading mark
  turned for good.
- **The adaptive page's simulator:** the shop's name stands clear of the window's corner, which hid its first letter.
- **Guides:** the page no longer says a number of guides that had grown old.
- **Changelog:** three lines the page left out: what an Android app needs for 0.4.0, the Kotlin and the Compose
  Multiplatform of 0.3.0, and what 0.1.1 did for security.

### Security

- **HTTPS alone:** a browser that has been on the site comes back over HTTPS alone for a year, where it did for five
  minutes.
- **What a page may load:** the site's own files and GitHub's answer about the latest release; a browser stops anything
  else, where it only noted it before.

## [26.12.3] - 2026-12-03

Pantrix UI 0.3.0 on every page that installs it, with Kotlin 2.5.0 and Compose Multiplatform 1.13.0, a Jetpack
Compose tab in Installation, and a screen reader on the web that reads the page again once a menu has closed.

### Added

- **Installation:** a Jetpack Compose tab beside the Compose Multiplatform ways, for adding the dependency and for the
  theme in an Android app's activity, and a line for Pantrix UI Android among what it needs.

### Changed

- **Pantrix UI 0.3.0:** the lines that install the library, on the home page, in Installation and for coding
  assistants, the AI page's files and their sizes, the skill and the guides; Installation asks for Kotlin 2.5.0,
  Compose Multiplatform 1.13.0 and `compileSdk` 37.1.
- **Roadmap:** the library for Jetpack Compose stands at 11 of its 12 steps, its release left; 0.2.2, 0.2.3 and 0.3.0
  among the versions; and server-driven UI planned for 0.4.0.

### Fixed

- **Screen readers on the web:** once a menu, a sheet or a dialog has closed, a screen reader reads the page again, not
  the layer that closed.

## [26.11.25] - 2026-11-25

developersancho.com among the apps built with Pantrix UI.

### Added

- **References:** developersancho.com, the personal site of a Staff Mobile Engineer on the web, among All projects,
  its card with a picture of its home page in the page's theme and a link to visit it.

## [26.11.14] - 2026-11-14

Formatico among the apps built with Pantrix UI, the library's 108 components on every page that counts them, counted
in the library itself, and the home page's numbers in even columns on a narrower desktop.

### Added

- **References:** Formatico, an app that formats, validates, explores and converts structured text on the web, Android
  and a Mac, among All projects, its card with a picture of its screen in the page's theme and a tag that leads to its
  open source.

### Fixed

- **The count of components:** the home page, Introduction, the references and the sketch of the site say the
  library's 108 components where they said 100, and the library's demo counts all of them; the build counts them in
  the library itself.
- **References:** the sketch of the site says "Browse 108 components" whole on its phone, its buttons, words and edges
  drawn as the design draws them.
- **Home page:** on a desktop window too narrow for the numbers' whole words on one line, the numbers stand in five
  even columns with their shorter words, where they crowded one another.

## [26.11.11] - 2026-11-11

The site on Pantrix UI 0.2.1: four new guides with sketches to try, an installation that goes from GitHub's token to
a brand of one's own, the page for coding assistants with all the skill's rules, and a roadmap up to 0.2.1 with the
library for Jetpack Compose being built.

### Added

- **Four guides:** the app's own words in its reader's language, sending a text to another app, previewing a screen's
  states and a small semantics tree for iOS, each with a sketch to try.

### Changed

- **Pantrix UI 0.2.1:** the lines that install the library, on the home page, in Installation and for coding
  assistants, the AI page's files and the skill; the site counts 108 components and 29 guides.
- **Installation:** the dependency in a version catalog too, with the tests' lines; how to make GitHub's token and the
  two lines it takes; what a project from Android Studio's wizard changes; the first example's text and imports; a
  brand example whose names exist; the `compileSdk` the packages ask for; and the web's row leads to the loader that
  gives Safari the JavaScript build.
- **The page for coding assistants:** the skill's eleven rules, all it keeps; and Claude Code's plugin installed for
  the whole project, with a new session to list it.
- **Roadmap:** what shipped up to 0.2.1, with 0.2.0's components and tools and this website; 0.1.1, 0.2.0 and 0.2.1
  among the versions; the library for Jetpack Compose being built; and server-driven UI planned for 0.3.0 on its
  card too.

### Fixed

- **A component's page:** the eight components that came in 0.2.0, the code editor and the others, say so; every
  page said 0.1.0.
- **Roadmap:** the card of today's library names its latest release, not 0.1.0.

## [26.11.7] - 2026-11-07

The site read again on a phone and a desktop: the home page's tour keeps its button and one height, a step's
"optional" and the adaptive page's sketches no longer stand one letter to a line, and the docs' headings are read as
headings.

### Changed

- **The parts each step of the home page's tour uses:** chips in the code's face, as the design draws them; they were
  plain links.

### Fixed

- **The home page's tour on a desktop:** the button that pauses and plays the tour, and the step on show, stand at
  the foot of the steps' column again; the column had grown past the tour's box, and its edge hid them.
- **The home page's tour on every window:** it keeps one height as it turns from step to step, so the page under it
  stands still; it grew and shrank with each step's caption.
- **A step that may be left out, on a phone:** its "optional" follows the step's title, on its last line or the next;
  beside a title that wrapped it stood one letter to a line down the page's edge, as on the coding assistants' page.
- **The adaptive page's patterns on a phone:** each draws two small sketches, as the phone's design does; the
  desktop's three stood side by side at their own sizes, and the last was squeezed to a sliver, its words one letter
  to a line.
- **Headings for a screen reader:** a page's title, its sections and its steps in the docs and the guides, the
  guides' topics and a component's examples are read as headings, so a screen reader moves from one to the next; they
  were read as plain text.

## [26.11.2] - 2026-11-02

The site built with Pantrix UI 0.1.1: it opens again in Safari 27.2 and on iOS 27.2, its page says the language it is
read in, and its MCP server answers each visitor within a limit.

### Changed

- **Pantrix UI 0.1.1:** the lines that install the library, on the home page and in Installation, and the files for
  coding assistants name the library's 0.1.1; the web compatibility guide says why Safari 27.2 leaves a Wasm build of
  Compose blank, and how a page gives WebKit the JavaScript build instead.

### Fixed

- **Safari 27.2 and every browser on iOS 27.2:** the site opens again; it stayed blank. WebKit 27.2's WebAssembly
  compiler gets the Wasm build's measuring of text wrong, so WebKit, Safari and every browser on iOS, is given the
  JavaScript build.
- **The page's language:** once the language is changed on the site, the page says it is in that language as well, so
  a screen reader reads it with that language's sounds and the browser offers no translation from the other; it said
  the language the address was opened in.
- **Tabs a screen reader can tell apart:** the clients of the page for coding assistants and the sections of the
  foundations' page say which one is chosen, as their look does.

### Security

- **A limit on the MCP server:** an address may ask `/mcp` ten times a second, with a burst of twenty; past that the
  site answers 429 (Too Many Requests), so that no one visitor can keep the server busy for everyone else.
- **No paths of the build machine in the web app:** the site's Wasm names its own source files relative to the
  repository's root, where it named them by their full path on the machine that built it, with that user's name and
  folders. Pantrix UI's 0.1.1 names the library's own files the same way.

## [26.11.1] - 2026-11-01

The site built with Pantrix UI 0.1.0, the library's first release, with the apps built with it, the home page's
adaptive tour and the page that asks the server; the desktop app's second release.

### Added

- **References:** `/references` shows the apps built with Pantrix UI, the site first: what it is, where it runs, the
  34 of the library's components its own screens draw with and how it is made, and where another app is added, an
  issue on the site's repository. Under it, by platform, it lists the others, the library's demo catalogue first, with
  its web build and its macOS app. It is the header's last link, and the menu's, and the home page's foot and a band
  on the home page lead to it; a desktop's header sets its parts, and its search, its language, GitHub and the theme
  most of all, closer together to make room for it.
- **The adaptive tour:** the home page walks a recipe app through six windows, a phone, a foldable open and on a
  table, a tablet, a desktop and a browser tab, each drawn by Pantrix in its own platform's conventions: the
  navigation moves from a bar to a rail and a sidebar, a recipe opens beside its list, the foldable cooks with its
  buttons below the fold, and a large window shows the week's shopping beside the recipe. It turns by itself while it
  is in view, stops where the reader picks a step, and never turns where the system asks for less motion. Its
  dishes' photos are from Unsplash and Pexels, named under it.
- **The page that asks the server:** `/ai/ask` asks Pantrix UI's MCP server itself, with no model and no key: a question
  in English or in Turkish finds a component with its code and the documents that speak of it, the library's
  declarations, its icons or its documents, with the tools it called beside the answer. It sets the reader's own
  assistant up too, and says what comes with the reader's own key. The page for coding assistants leads to it from its
  top and from the end of its conversation.
- **The site's source on GitHub:** the header has GitHub's mark beside the theme's button, which opens the site's
  repository; a phone narrower than the design has no room for it there, and the menu leads to it as well.

### Changed

- **Pantrix UI 0.1.0:** the lines that install the library, on the home page and in Installation, and the files for
  coding assistants name its first version after six previews, whose Claude Code plugin brings the MCP server at
  `pantrixui.com/mcp` too, and whose server searches in Turkish as well and gives its answers as data; its guides are
  the site's, with the one on an app that opens in every browser and its live sketch, and the web fonts' guide says to
  give the web a monospace typeface for code.
- **The page for coding assistants:** Claude Code is set up with Pantrix UI's plugin alone, which brings the MCP server
  and the skill together, so the server is no longer added twice.
- **The page for coding assistants, its files:** under the setup, every file it names opens or downloads from where it
  is: the MCP server's jar and the skill's zip from the release on GitHub, with the line that uses each, and `SKILL.md`,
  `llms.txt`, `llms-full.txt`, `pantrix-ui.json` and its schema from the site; the steps' and the cards' names of them
  are links too. Cursor is set up with the server's address, and the jar is left to a client that starts a command.
- **The home page between a tablet and a desktop:** in a window from 840 to about 1100dp wide, as a foldable open on its
  side, the home page's words fill the width in the tablet's single column, where they left the right side empty.

### Fixed

- **The menu of a tablet or a phone:** under Pantrix UI it lists every part of the site the header does, in the header's
  order, the page for coding assistants among them, which no menu led to.
- **The skill and the API's references in a browser:** the site's Markdown files are shown as text, where a browser used
  to save them as files; what to give for one component names its page on the site, `/components/data-table`, in place
  of a file the site does not have.
- **Older browsers and phones:** a browser that cannot run the site's Wasm build, as Chrome before 119 and Safari
  before 18.2, or one that fails to start it, is given the same app built as JavaScript: it used to show the page's
  plain words, or a white page.

### Security

- **HTTPS alone:** the site asks a browser to come back over HTTPS alone (`Strict-Transport-Security`), for a short
  while to begin with, and reports what its pages load against a content security policy, which it does not enforce
  yet.
- **No fonts from Google:** the site draws the marks of a Mac's keys, its own marks and its Arabic in fonts it carries,
  built with Pantrix UI 0.1.0-alpha04, and a visitor's browser asks Google for no font any more.
- **No path of the build machine:** the site's scripts no longer hold the path of the machine they were built on, with
  its user name and folders, which Skia's code wrote into them.

## [26.10.31] - 2026-10-31

The site's first version, built with Pantrix UI 0.1.0-alpha03, online at `pantrixui.com`, and its desktop app's first
release.

### Added

- **Pages in English and Turkish,** each at its own address (`/docs/installation`, `/tr/docs/installation`):
  - the home page;
  - the components: a grid of the library's 100 components, and a page for each, with its examples running live, its
    API, its styles and colours on each platform, its accessibility, its tags and its changes;
  - the docs: getting started, 24 guides with live sketches, and the library's changelog;
  - foundations, read live from the theme;
  - the theme builder, which writes a `DesignPreset` as Kotlin;
  - the adaptive UI simulator, which draws the library's scaffolds in windows of each size;
  - the page for coding assistants, the roadmap, ⌘K search, and a page for an address with none;
  - the download page of the desktop app, with the latest release's version, size and SHA-256.
- **Every page as static HTML** beside the app, for search engines and for a browser that cannot run Wasm: its title,
  description, canonical address, share image and words. With them, `sitemap.xml`, `robots.txt`, `llms.txt` and
  `llms-full.txt`.
- **Pantrix UI's MCP server** at `/mcp`, over Streamable HTTP: a coding assistant is given the address alone.
- **The same site as apps** for Android, iOS and the desktop. The macOS app, signed with a Developer ID and
  notarized by Apple, is downloaded from the site's releases on GitHub.
- **Putting it up:** the site behind nginx and its server, as two Docker images in one Compose stack.
  `deploy/deploy.sh local` runs it at `http://localhost:4004`, and the address a stack is served at is a setting,
  `SITE_URL`. `deploy/deploy.sh web` puts it on the host through Coolify, `deploy/deploy.sh desktop` releases the
  macOS app, and `deploy/deploy.sh release` does both.
