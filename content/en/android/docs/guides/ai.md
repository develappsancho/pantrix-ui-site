---
title: Teaching Pantrix to an assistant
description: The documents written so that coding assistants (Claude, Copilot, Cursor…) learn Pantrix UI Android from the library's own sources rather than by guessing.
---

Everything said here was seen in tests and builds run in this repository. Section 9 says what was seen where. The server and its documents are a module of this repository, `ai/mcp`, written to be published with the library as `com.pantrixui.android:mcp`.

## 1. The problem {#problem}

An assistant that has not read the library's sources:

*   **Falls back to Material:** it writes `Button` for `PantrixButton` and `MaterialTheme` for `PantrixTheme`. Pantrix has no Material, and the code does not compile.
*   **Takes the other library's packages:** it writes `import com.pantrixui.components.elements.button.PantrixButton`, the Compose Multiplatform library's, where this library's is `com.pantrixui.android.components.elements.button.PantrixButton`.
*   **Makes up parameters:** it gives a name a component does not have (`label =`), leaves out one it has, or gets its type wrong.
*   **Does not know the rules:** that an automation tag is built from `tagKey`, that text goes through Pantrix's own wrappers, that sizes come from tokens, that the texts come from the app's resources.

A document written by hand solves part of this, but goes stale as the library changes. A parameter is renamed, the document keeps the old name, and the assistant writes the old name.

:::sketch ai
:::

## 2. What is written {#what-is-written}

:::table
| File | What | What for |
| :--- | :--- | :--- |
| `llms.txt` | The index, in the format of [llmstxt.org](https://llmstxt.org). What the library is, its artifacts, the tools written with it (the detekt rules and this server), the smallest app and the rules code that uses Pantrix keeps to; a line for each page of the demo under its group (its link, the first sentence of its summary, the component's name); a line for each guide; the modules' API references; the skill's link. About 30 KB. | The file an assistant reads first: it says where everything is. |
| `llms-full.txt` | All of it in one file: the same opening, the demo's pages in the order of its menu, the guides for apps, then the API no page documents, by module. It holds no links. Some 4.5 MB. | A model with a very wide context, or loading into a document index (RAG). |
| `pages/<key>.md` | A page of the demo: its summary, its features, the component's short examples, the compiled examples (with their imports and the code of the helpers they use), and the API the page documents. The key is the page's link: `date-picker`. | Giving an assistant the component of the one screen it is writing. |
| `api/<module>.md` | All of a module's public API, by package: signatures, descriptions, parameters, enum entries, members. | Looking at the whole of a declaration. |
| `guides/<key>.md` | A guide for apps, in English: how a part of the library is used across an app, the problem every Jetpack Compose app has there, the library's answer, its pitfalls and how it is tested. The key is the guide's name without `_GUIDE`, in small letters: `docs/guide/date-time/DATE_TIME_GUIDE.en.md` is `guides/date-time.md`. | Giving an assistant how a whole part of an app is done: its tests, its layout by the window, dates, the clipboard. |
| `pantrix-ui-android.json` | The library as data: its modules, its pages and their examples, its components, every public declaration and its parameters. Some 6 MB. | Tools: the MCP server, a site, a code generator. |
| `pantrix-ui-android.schema.json` | The JSON Schema (2020-12) of `pantrix-ui-android.json`. Written by hand: `ai/schema/pantrix-ui-android.schema.json`. | Telling a tool that reads the JSON what it can rely on. |
| `CHANGELOG.md` | The repository's changelog, as it is. | What changed in a version. |
| `tr/…` | The Turkish of the library as data, of the demo's pages, of the modules' API, of the guides for apps and of the changelog, in the same form; the JSON under the same schema. | A place that reads in Turkish; an assistant that asks in Turkish. |
| `skills/pantrix-ui-android/` | The skill. `SKILL.md`: where to look things up, the library's rules, Pantrix's counterparts of Material's names, the steps of writing a screen and of reviewing code, the list of the references. `references/`: setup, theming, layout, forms, overlays, charts, languages and Android's services, accessibility, tests, Material 3. Written by hand (`ai/skills/pantrix-ui-android/`); only `references/components.md` is written from the catalogue at every build. | The skill an assistant installs (section 4). The MCP server gives it too (`get_rules`, `get_documentation_page`, `pantrix://skill`). |
| `files.txt` | The list of every document, a path a line. | A reader that cannot list a jar's resources: the server's commands `docs` and `skill`. |
:::

## 3. Making them {#making-them}

```bash
./gradlew :ai:mcp:generateAiDocs
```

*   **Where:** the files are written to the folder `ai/generated/` at the root of the repository: `ai/generated/llms.txt`, `ai/generated/pages/button.md`…
*   **Not in git:** the folder is in `.gitignore`. Every build writes the files again from the sources.
*   **Not edited by hand:** the task empties the folder and writes it again at every run; a change made by hand is gone at the next build. A change is made to a source (section 5).
*   **What else makes them:** `:ai:mcp:jar`, `:ai:mcp:test` and `./gradlew build` run the task too. The jar carries the files under `pantrix-ui-android/`.
*   **When they are made again:** where the sources did not change, Gradle takes the result from its cache. When a KDoc, a component's annotation, a demo page, its English or a guide changes, the task runs again.

### For a site

Where the documents are to be served from a site, its address is given, and the links are then absolute:

```bash
./gradlew :ai:mcp:generateAiDocs -Ppantrix.ai.baseUrl=https://site-address
```

*   A trailing `/` is added where it is left out.
*   Without an address the links are relative (`pages/button.md`) and work as long as the files stand beside each other.

## 4. Giving them to an assistant {#giving-them-to-an-assistant}

### The MCP server

An assistant reads the documents best from the MCP server: it chooses what to ask, and takes only what it needs. The server is one jar that runs by itself: `./gradlew :ai:mcp:allJar` writes it to `ai/mcp/build/libs/`. An assistant's settings name the command that runs it. In Claude Code:

```bash
claude mcp add pantrix-ui-android -- java -jar /path/mcp-all.jar
```

In a client that reads its settings from an `mcpServers` field (Claude Desktop, Cursor…):

```json
{
  "mcpServers": {
    "pantrix-ui-android": {
      "command": "java",
      "args": ["-jar", "/path/mcp-all.jar"]
    }
  }
}
```

*   **What it runs on:** JDK 17 or newer. The client starts the jar itself and speaks to it over stdio.
*   **Tools:**

    | Tool | What it gives |
    | :--- | :--- |
    | `search_components` | The components found by what they are for (`toast`, `bottom sheet`); every one without a query |
    | `get_component` | A component's page: its features, its examples with their imports, its API |
    | `get_component_metadata` | A component as data: its import, artifact, keywords, tags, every form and its parameters |
    | `search_api`, `get_api` | Finding a declaration by its name or by what it does, and getting the whole of it |
    | `search_icons` | The icons of `PantrixIcons` |
    | `search_documentation`, `get_documentation_page` | Every page; the guides (`guide/testing`, `guide/adaptive-usage`…); the skill's references (`skill/forms`, `skill/testing`…), and the skill itself by the key `skill` |
    | `list_examples`, `get_example` | A page's examples, and the whole code of one |
    | `get_changelog` | The changelog, or the part of it of one version |
    | `get_rules` | The skill itself: the rules code written with Pantrix keeps, Pantrix's counterparts of Material's names, the steps of writing and of reviewing a screen |
*   **Two languages:** the searches run through the English and the Turkish documents together; a call's `language` (`en`, the default, or `tr`) picks what the answer says in which language. Names, code and the answer's own words stay English.
*   **As data:** the eight tools a program calls (`search_components`, `get_component_metadata`, `search_api`, `get_api`, `search_icons`, `search_documentation`, `list_examples`, `get_example`) give their answer as data too, beside its text, in the call's structured content (`structuredContent`); `tools/list` shows each one's output schema.
*   **Resources:** `pantrix://components`, `pantrix://api`, `pantrix://examples`, `pantrix://documentation` and `pantrix://icons` are lists in JSON; `pantrix://llms.txt`, `pantrix://llms-full.txt`, `pantrix://schema` (`pantrix-ui-android.json`) and `pantrix://skill` are the documents themselves.
*   **Prompts:** `find_component_for_use_case`, `implement_screen`, `write_ui_test` (a component's test on Robolectric, with its tags and the helpers of `com.pantrixui.android:testing`).
*   **The tool filter:** `java -jar mcp-all.jar --tools search_components,get_component` opens the server with those tools alone.
*   **Commands:** `java -jar mcp-all.jar docs <folder>` writes every document into the folder as a site would serve them; `skill <folder>` writes the skill into `<folder>/pantrix-ui-android`.
*   **Which build answers:** `get_changelog` starts with "Answered by the MCP server of Pantrix UI Android", its version, its commit and when it was built.
*   **Standard output is the protocol's alone:** while the server runs, nothing but the protocol is written to its standard output, or a client fails on a line it cannot read; the protocol's test measures it (section 8).
*   **The licences:** the jar carries the code of the libraries it runs on. `META-INF/LICENSE` is Pantrix's licence; `META-INF/THIRD-PARTY.md` names each library it bundles with its licence; the libraries' own licence files are under `META-INF/licenses/`. The build stops where the notice and what the jar bundles part (section 6).

### Over HTTP

A site serves the server too, at an address of its own. An assistant is then given the address alone, and the user's machine needs neither Java nor the jar:

```bash
claude mcp add --transport http pantrix-ui-android https://site-address/mcp/android
```

On the site, `PantrixMcp.http()` gives the server: MCP's Streamable HTTP transport, bound to no web framework. The site's own server hands each request made to the address to `answer(method, headers, body)` and writes back the `Response` it gets (its status, headers and body) as it is:

```kotlin
private val mcp = PantrixMcp.http(origins = setOf("site-address"))

suspend fun answer(method: String, headers: Map<String, String>, body: String): Response =
    mcp.answer(method, headers, body)
```

*   **Stateless:** each POST is answered on its own, in a session of its own, which closes once it is answered. The answer is always JSON; there is no stream (SSE) and no `Mcp-Session-Id`.
*   **What is refused:** a GET and a DELETE with `405`; an `Accept` that takes no JSON with `406`; a body that is not `application/json` with `415`; an `MCP-Protocol-Version` it does not support with `400`; a body it cannot read with `400` and `-32700`; a body over 64 KB with `413`.
*   **Origins:** a request whose `Origin` header names a host not in `origins` gets `403`. An assistant's own process sends no origin, and is answered.

### The skill

The skill teaches an assistant how to work with Pantrix: its rules, the steps of writing a screen, and how the parts of the library fit together. It is in the Agent Skills format: a folder, with `SKILL.md` and its references in it.

```bash
java -jar mcp-all.jar skill <folder>
```

*   **Where to:** Claude Code reads the skills in a project's `.claude/skills/` folder and in the user's `~/.claude/skills/`. A skill written into the app's repository reaches the team through git.
*   **With the server or without it:** the skill says to use the server's tools where there is one, and the documents the command `docs` writes where there is none. The two together are best: the skill says what to do, the server says what the library is today.
*   **The repository's copy is not installed:** `ai/skills/pantrix-ui-android/` has no `references/components.md`, which the build writes. What is installed is the jar's, or `ai/generated/skills/pantrix-ui-android/`.

### In another project, from start to end

1.  **The library:** the app takes the packages from the library's Maven repository or from the local Maven repository (`mavenLocal()`, after `./gradlew publishToMavenLocal` in this repository); the lines are in the skill's `references/setup.md`.
2.  **The jar:** `./gradlew :ai:mcp:allJar` in this repository; each machine keeps where it is in an environment variable of its own: `export PANTRIX_ANDROID_MCP_JAR=…/ai/mcp/build/libs/mcp-all.jar`.
3.  **The skill:** `java -jar "$PANTRIX_ANDROID_MCP_JAR" skill .claude/skills` at the app's root. `.claude/skills/pantrix-ui-android/` goes into git.
4.  **The server:** a `.mcp.json` at the app's root:

    ```json
    {
      "mcpServers": {
        "pantrix-ui-android": {
          "command": "java",
          "args": ["-jar", "${PANTRIX_ANDROID_MCP_JAR}"]
        }
      }
    }
    ```
5.  **Keeping it current:** when the library is updated, steps 1–3 are taken again: the library, the jar and the skill come from one version.

### Giving the files

:::table
| When | What to give |
| :--- | :--- |
| The assistant is to write a screen or a feature in Pantrix | `llms.txt`. The assistant reads the page or the module's reference it needs. |
| The work is with one component | That component's page: `pages/data-table.md`. |
| The assistant is to know everything at once | `llms-full.txt`. It is large: for a model with a wide context, or for a document index. |
| A tool is to read Pantrix | `pantrix-ui-android.json` and its schema (section 7). |
:::

## 5. Where the documents come from {#where-the-documents-come-from}

:::table
| Source | What goes into the documents |
| :--- | :--- |
| The library's KDoc (English) | The description of every public declaration, parameter, enum entry and member. |
| `@PantrixComponent` and `@PantrixExample` | The component's name, its group, its one-sentence description, its keywords and its short examples. |
| The demo's pages (`@DemoPage`, `@DemoExample`) | The page's summary and features, the examples' titles, descriptions and code. |
| The demo's English (`app/src/main/translations/en`) | The English of the pages and the examples, the texts in the examples' code among them. |
| The README | Its first paragraph is the library's summary, its first Kotlin example the smallest app. The build reads the example against the library too (section 6). |
| `ai/skills/pantrix-ui-android/` | The skill, as it is written by hand. |
| The guides' English (`docs/guide/<key>/X_GUIDE.en.md`) | The guides for apps (`guides/<key>.md`). The build reads each against its Turkish first (section 6). |
| The guides' Turkish, `CHANGELOG.tr.md` and the demo's and the KDoc's Turkish (`app/src/main/translations/tr`) | The documents in Turkish (`tr/…`). |
:::

*   **A new component** comes into the documents by itself once it meets CONTRIBUTING's rule for a new component (its annotations, its KDoc, its demo page).
*   **The components' short examples** (`@PantrixExample`) are not compiled. The guard in section 6 reads them against the library.

## 6. What stops the build {#what-stops-the-build}

:::table
| What | Fixing it |
| :--- | :--- |
| A component no page documents | The component is named in the `api` of its page's `@DemoPage`. |
| A named argument in a `@PantrixExample` that no form of the library has | The example's code is written with the component's signature as it is today. |
| A text of the demo without its English | `./gradlew :app:generateDemoCatalog` is run, and the files under `app/build/reports/demoCatalog/translations/en` are filled and copied to `translations/en` ([the demo](https://github.com/develappsancho/pantrix-ui-android/blob/main/CONTRIBUTING.md#the-demo)). |
| A component whose keywords are empty, not written in lower case, or give a word twice | The annotation's `keywords` are given the words someone looking for the component would use that its name does not say. |
| The skill, or the README's first example, names what the library does not have, or an entry or a member a type does not have | The name is written as the library has it today. |
| A block of Kotlin imports what the library does not have, uses a name of the library it does not import, gives an argument by a name no form has, or imports a name of the Compose Multiplatform library (`com.pantrixui.…` outside `com.pantrixui.android`) | The block is written with its imports and the signature's names as they are today. |
| An artifact that is not published, or a version other than the library's | The version is the one in `version.properties`. |
| The skill's form: a name that is not its folder's, a description longer than 1,024 characters, a `SKILL.md` longer than 500 lines, a reference no link leads to, a long reference without a `Contents:` line | What the message says is written. |
| A guide outside the folder of its key; a guide for apps without its English, or whose English has parted from its Turkish: a heading, a table's line, a block of code, a list item or an image the other does not have; a third line that does not link the other language; a link that leads to no file or heading | The English is written as the Turkish stands. A guide about the repository's own building, which stays Turkish, is named among `REPOSITORY_GUIDES` in `AiDocsPlugin`. |
| A module the server's jar bundles that the notice `ai/mcp/licenses/THIRD-PARTY.md` does not list, or a module it lists that the jar does not bundle | The notice lists the module, with its licence. |
:::

*   **The skill's blocks are not compiled:** their names, imports, arguments and coordinates are checked at every build; their types are not.

## 7. The format {#the-format}

The schema (`ai/schema/pantrix-ui-android.schema.json`) describes every field of `pantrix-ui-android.json`. What a tool needs to know:

*   **Id:** a declaration is named by its package and its name: `com.pantrixui.android.components.elements.button.ButtonVariant`. An extension's type stands before its name. Functions that would share an id have the types of their parameters in brackets in theirs.
*   **`kind`:** the type of every parameter stands as written, and beside it one word says what a caller is asked for: `string`, `boolean`, `integer`, `number`, `color`, `dimension`, `enum`, `type`, `list`, `map`, `modifier`, `composable`, `function`, `generic` or `external`.
*   **`ref`:** the id of the parameter's type where that is one of the library's types, or of the type a collection holds where that is.
*   **`tags`:** the names a component's automation tags start with, as its documentation writes them ([the testing guide](/docs/guides/testing)).
*   **`keywords`:** the words someone looking for a component would use that its name does not say (`toast` and `undo` for a snackbar).

## 8. Checking them {#checking-them}

```bash
./gradlew :ai:mcp:test
```

*   The schema is what the meta-schema of JSON Schema 2020-12 says, and the document is what the schema says.
*   Every id named somewhere in the document is in the document; every page and every module has its Markdown in the jar.
*   `llms.txt` is in the format of llmstxt.org; every link points to a file in the jar.
*   **The server:** every tool is tried against the jar's documents. The jar is run as an assistant runs it, as a process of its own, and spoken to in JSON-RPC. That its standard output holds nothing but the protocol is measured. The commands `docs` and `skill` are tried as well.
*   **HTTP:** `PantrixMcp.http()` is called as a site's server calls it, and the refusals of section 4 are tried.
*   **The guides:** the jar has the guides for apps in English, each under its key; `get_documentation_page` gives them.
*   **The jar's licences:** the notice lists every module the jar bundles.

The generator's own tests run with `./gradlew :build-logic:test`.

### Trying them in a real assistant

That the skill and the server work in an assistant is seen by giving one task in two folders, one given the skill and the server as section 4 says, the other neither, and reading which tools the assistant calls. Claude Code's headless mode (`claude -p`, with `--mcp-config` and `--strict-mcp-config`) runs the task and writes every tool it calls.

## 9. What was verified and what was not {#verification}

### Verified

*   **Tests (2026-11-27):** the 46 tests of `:ai:mcp` and the 198 of `build-logic` pass.
*   **The guards caught real faults:** while the skill and the guides were written, the build stopped on names the library does not have (`VerticalBar`, `PantrixPortal`), on the Compose Multiplatform library's resource imports in the skill's blocks, on a README whose first paragraph was its language line, and on links to guides this repository does not have.
*   **The jar:** `allJar` builds, and its notice of licences matches what it bundles.

### Not verified

*   The server was not given to a real assistant, over stdio or over HTTP; the trial of section 8 was not run.
*   The documents were not published, and no site serves the server yet.
*   The guides' English was written by the assistant that wrote these documents; the build reads its shape and its links against the Turkish, and no second reader has read it.
