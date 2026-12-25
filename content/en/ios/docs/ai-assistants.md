---
title: For AI assistants
description: Pantrix UI iOS writes its own documents for coding assistants from the sources of the version your app takes: a skill, an MCP server that runs on your Mac, llms.txt and the whole library as JSON. An assistant is told this library's Swift, never another's Kotlin.
section: Getting started
---

## What an assistant is given {#documents}

:::table The documents
- `pantrix-ui-ios` skill: The rules code written with the library keeps, SwiftUI's names beside Pantrix's, and how the parts fit
- `pantrix-mcp`: The MCP server, a program of the package that answers out of the same documents on your Mac
- `llms.txt`, `llms-full.txt`: The index of the documents, and all of them in one file
- `pantrix-ui-ios.json`: The library as data: every component, its parameters, its examples and its tags
:::

The package writes them itself, out of the checkout your app already has: they say what is true of the version it takes. In an app that is a Swift package the checkout is `.build/checkouts/pantrix-ui-ios`. In an Xcode project one command puts it into the project's folder, and `SourcePackages/checkouts` takes the place of `.build/checkouts` below:

```bash
xcodebuild -resolvePackageDependencies -project Orders.xcodeproj -clonedSourcePackagesDirPath SourcePackages
```

## Set it up {#setup}

:::steps
## Install the skill {#skill toc="The skill"}

The shortest way: a folder an assistant reads when the work calls for it. The command writes it into the project, and git brings it to the team.

```bash
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents skill .claude/skills
```

## Give the assistant the server {#server toc="The server" optional}

The skill says what to do; the server says what the library is. It is built once, which takes some minutes the first time, and asks for nothing but a Mac.

```bash
swift build -c release --package-path .build/checkouts/pantrix-ui-ios/ai/mcp
```

:::tabs
### Claude Code

```bash
claude mcp add pantrix-ui-ios -- "$PWD/.build/checkouts/pantrix-ui-ios/ai/mcp/.build/release/pantrix-mcp"
```

### .mcp.json

```json .mcp.json
{
  "mcpServers": {
    "pantrix-ui-ios": {
      "command": "<checkout>/ai/mcp/.build/release/pantrix-mcp"
    }
  }
}
```
:::

It runs on your Mac, over standard input and output, and sends nothing anywhere. Build it again when the app moves to a new version.

## Or write the documents as files {#files toc="The files" optional}

For an assistant that takes neither. Its own instructions, `AGENTS.md` or `CLAUDE.md`, then say to read `llms.txt` first, and a component's page before it is called.

```bash
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents write build/pantrix
```
:::

## Where the files are {#where}

:::table Where to find them
| What | Where |
| :--- | :--- |
| The skill | `pantrix-documents skill <folder>`, from the checkout |
| The MCP server | `ai/mcp` of the checkout |
| Every document, with nothing to run | `pantrix-ui-ios-documents-1.0.0.zip` on [the release](https://github.com/develappsancho/pantrix-ui-ios/releases/tag/1.0.0) |
| Every document, of the version your app has | `pantrix-documents write <folder>`, from the checkout |
:::

## What it can ask {#tools}

:::table The server's tools
- `search_components`, `get_component`: A component by what it is for, or by SwiftUI's name of it, and its page with examples that compile
- `get_component_metadata`: Its module, its tags and every parameter, in their order
- `search_api`, `get_api`: Any declaration, by its name or by what it does
- `search_icons`: The icons, by what they show
- `get_example`, `list_examples`: One example's code with its imports
- `search_documentation`, `get_documentation_page`: The pages, the guides and the skill's references
- `get_changelog`: What changed, version by version
- `get_rules`: The skill itself, for an assistant that has not installed it
:::

:::callout
**Give it this library's documents alone.** Pantrix UI's libraries share their names. An assistant that knows the one for Compose Multiplatform writes `onClick` and `modifier` in Swift.
:::

## Where next {#next}

:::cards
- [Teaching Pantrix to an assistant](/docs/guides/ai): What each document is for, and what stops one that is wrong.
- [Lint rules for your app](/docs/guides/lint): The mistakes a machine finds after the assistant.
- [Testing](/docs/testing): What an assistant's screen is held to.
- [Changelog](/changelog): What the server's get_changelog gives.
:::
