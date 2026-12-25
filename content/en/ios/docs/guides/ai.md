---
title: Teaching Pantrix to an assistant
description: This guide is about the documents that teach a coding assistant (Claude, Copilot, Cursor and the like) this library: what they are, how they are written, and how an assistant is given them. They are written out of the library's own sources, so they say what is true of the version your app takes.
---

## 1. The problem {#problem}

An assistant that has not read the library guesses:

- **It falls back on SwiftUI's own views.** It writes `Button` and `TextField`, which know nothing of the theme and have
  no automation tag.
- **It makes parameters up.** It writes `label:` where the parameter has no label, or gives two of them in the wrong
  order. Swift then refuses the call, and the assistant tries the next guess.
- **It mixes the libraries up.** Pantrix UI's Compose Multiplatform library has the same names. An assistant that knows
  it writes `onClick` and `modifier` in Swift.
- **It does not know the rules.** That a tag comes from `tagKey`, that a size comes from the theme, that a screen lays
  itself out by the window: no compiler says it.

A text written by hand helps with some of that, until a parameter is renamed. These documents are written again from the
sources each time, and a test stops the build where one of them says something that is not so.

:::sketch ai
:::

## 2. What is written {#what-is-written}

:::table
| File | What it is | What it is for |
| :--- | :--- | :--- |
| `llms.txt` | The index, in the format of [llmstxt.org](https://llmstxt.org): the modules, the smallest app, the rules, and a line for each page, guide and module | What an assistant reads first |
| `pages/<key>.md` | A page of the demo: what the component is for, its features, its examples with their imports, its API | The one component a screen needs |
| `api/<module>.md` | The whole public API of a module | Looking a declaration up |
| `guides/<key>.md` | A guide such as this one: how one part of an app is done | Dates, files, tests, windows |
| `llms-full.txt` | All of it in one file, without links | An index of documents, or a model that reads it whole |
| `pantrix-ui-ios.json` | The library as data: pages, examples, components, declarations, parameters | Tools and sites |
| `pantrix-ui-ios.schema.json` | The JSON Schema of that file | A tool that reads it |
| `skills/pantrix-ui-ios/` | The skill: the rules, SwiftUI's names beside Pantrix's, the steps of writing and of reviewing a screen, and a reference for each part of the library | An assistant that takes skills |
| `CHANGELOG.md` | What changed in each version | Moving to a new version |
| `tr/…` | The pages, the API, the guides, the data and the changelog in Turkish | Reading them in Turkish |
| `files.txt` | The path of every file | A program that copies them |
:::

## 3. Writing them {#writing-them}

The package in the `ai` folder writes them. It depends on nothing but Foundation, so it builds in seconds, and it reads
the sources it stands beside: the checkout your app already has.

For an app that is a Swift package:

```bash
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents write build/pantrix
```

For an app in Xcode, the checkout is under `SourcePackages/checkouts/` in the project's derived data. Xcode shows it:
open a file of the package, then **File → Show in Finder**.

In the library's own repository one command writes them into `ai/generated`, which git ignores:

```bash
./pantrix ai
```

A site that serves the documents gives its address, and the links in `llms.txt` are then whole:

```bash
swift run --package-path ai pantrix-documents write public --address https://example.com/pantrix-ui-ios
```

Writing them again replaces what changed and takes away what is no longer written. Other files in the folder are left
alone.

## 4. Giving them to an assistant {#giving-them-to-an-assistant}

### The skill

The skill is the shortest way: a folder an assistant reads when the work calls for it. The command writes it into the
folder your assistant reads its skills from. For Claude Code that is `.claude/skills` in the project, or
`~/.claude/skills` for all of your projects:

```bash
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents skill .claude/skills
```

Put the folder into git, and everyone who works on the app has it. Write it again when the app moves to a new version of
the library.

### The documents

An assistant that takes no skills is told where the documents are, in the file it reads at the start (`AGENTS.md`,
`CLAUDE.md`, or its own settings):

```text
This app is written with Pantrix UI iOS. Its documents are in build/pantrix: read llms.txt first,
then pages/<key>.md of each component before you call it.
```

Give an assistant with little room one page, `pages/date-picker.md`, instead of everything.

### The MCP server

An assistant that speaks the [Model Context Protocol](https://modelcontextprotocol.io) asks for what it needs instead of
reading files: which component is a toast, what its parameters are, an example that compiles. The server is a package of
its own in `ai/mcp`, on the protocol's Swift SDK, and an app never links it. Build it once, which takes some minutes the
first time:

```bash
swift build -c release --package-path .build/checkouts/pantrix-ui-ios/ai/mcp
```

Then tell the assistant where it is. For Claude Code:

```bash
claude mcp add pantrix-ui-ios -- "$PWD/.build/checkouts/pantrix-ui-ios/ai/mcp/.build/release/pantrix-mcp"
```

Most of the others read a file of this form, with the whole path in it:

```json
{
  "mcpServers": {
    "pantrix-ui-ios": {
      "command": "<checkout>/ai/mcp/.build/release/pantrix-mcp"
    }
  }
}
```

:::table
| Tool | What it answers |
| :--- | :--- |
| `search_components` | Which component a use case takes, in English or Turkish, by SwiftUI's name of it too |
| `get_component`, `get_component_metadata` | A component's page with its examples; its parameters as data |
| `search_api`, `get_api` | Any declaration by a word of it; one in full |
| `search_icons` | The icons by what they show |
| `search_documentation`, `get_documentation_page` | The pages, the guides and the skill's references |
| `list_examples`, `get_example` | The examples of a component; one's code with its imports |
| `get_rules`, `get_changelog` | The skill; what changed in a version |
:::

It has three prompts too, for finding a component, building a screen and writing a test, and the documents as resources,
`pantrix://documents/date-picker`.

The server reads the checkout it was built in, so build it again when the app moves to a new version.
`--library <checkout>` has it read another one. It runs on your Mac, over standard input and output, and sends nothing
anywhere.

## 5. What the assistant still has to do {#what-the-assistant-still-has-to-do}

- **Build.** The documents name every parameter, and the compiler has the last word. Ask the assistant to build after
  each screen.
- **Run the lint.** `pantrix-lint` finds a control without a `tagKey`, an image that says nothing of itself and a fixed
  side: the [lint guide](/docs/guides/lint) says how.
- **Test.** The [testing guide](/docs/guides/testing) has the test theme and the tags.

## 6. Where each text comes from {#where-each-text-comes-from}

:::table
| What the documents say | Where it is written |
| :--- | :--- |
| What a declaration does, and each parameter | The documentation comment over it, in `Sources` |
| The Turkish of that | `Demo/PantrixDemo/tr.lproj/api.<Page>.md` |
| A page's summary, its features and its examples | The page's file in `Demo/PantrixDemo/Samples`, whose examples the demo compiles and draws |
| The words a component is also known by | `ai/keywords.txt` |
| The rules, and the references of the skill | `ai/skills/pantrix-ui-ios` |
| The guides | `docs/guides` |
:::

So a mistake in a document is put right where it is written, not in the document.

## 7. What holds them {#verification}

- **Every public name is there**, with its documentation, its file and its Turkish: `DocumentsTests` and
  `ApiTurkishTests`, in `ai/Tests`. A component without its line in `ai/keywords.txt` stops the writing.
- **The data is as its schema says,** and every link of `llms.txt` leads to a document.
- **The skill and the guides are read against the library** by `./pantrix docs`: every name that starts with `Pantrix`,
  every member and every argument of a call in their code has to be the library's, in its order. The two languages of a
  guide have the same headings, tables, lists and code.
- **The server answers out of the same documents.** `ServerTests`, in `ai/mcp/Tests`, asks it as an assistant does.
- **The examples compile,** for they are the demo's own.
