---
title: For AI assistants
description: Pantrix UI iOS writes its own documents for coding assistants from its sources: an MCP server, a skill, llms.txt and the whole library as JSON. An assistant is told this library's Swift, never another's Kotlin.
section: Getting started
---

## What an assistant is given {#documents}

:::table The documents
- `{{site}}/mcp/ios`: The MCP server, which this site serves over HTTP: an assistant is given its address alone
- `pantrix-mcp`: The package's own server, a program that answers the same on your Mac, for the version your app has
- `pantrix-ui-ios` skill: The rules code written with the library keeps, SwiftUI's names beside Pantrix's, and how the parts fit
- `llms.txt`, `llms-full.txt`: The index of the documents, and all of them in one file, under `{{site}}/ios`
- `pantrix-ui-ios.json`: The library as data: every component, its parameters, its examples and its tags
:::

## Set it up {#setup}

:::steps
## Give the assistant the server {#server toc="The server"}

The server answers at `{{site}}/mcp/ios`, so the assistant needs nothing but its address.

:::tabs
### Claude Code

```bash
claude mcp add -t http --scope project pantrix-ui-ios {{site}}/mcp/ios
```

### .mcp.json

```json .mcp.json
{
  "mcpServers": {
    "pantrix-ui-ios": {
      "type": "http",
      "url": "{{site}}/mcp/ios"
    }
  }
}
```
:::

With `--scope project` the server is written into the project's `.mcp.json`, which the team gets through git.

## Install the skill {#skill toc="The skill" optional}

The skill says what to do; the server says what the library is today. The two together are best. It is in the zip of documents on [the library's release](https://github.com/develappsancho/pantrix-ui-ios/releases/tag/1.0.0), and comes out of it into the project:

```bash
curl -fLO https://github.com/develappsancho/pantrix-ui-ios/releases/download/1.0.0/pantrix-ui-ios-documents-1.0.0.zip
unzip pantrix-ui-ios-documents-1.0.0.zip 'skills/*' -d .claude
```

## Or run the package's own server {#mac toc="On your Mac" optional}

The package writes the same documents out of the checkout your app already has, and so they say what is true of the version it takes. In an app that is a Swift package the checkout is `.build/checkouts/pantrix-ui-ios`. In an Xcode project one command puts it into the project's folder, and `SourcePackages/checkouts` takes the place of `.build/checkouts` below:

```bash
xcodebuild -resolvePackageDependencies -project Orders.xcodeproj -clonedSourcePackagesDirPath SourcePackages
```

The server is built once, which takes some minutes the first time. It runs over standard input and output and sends nothing anywhere; build it again when the app moves to a new version.

```bash
swift build -c release --package-path .build/checkouts/pantrix-ui-ios/ai/mcp
claude mcp add pantrix-ui-ios -- "$PWD/.build/checkouts/pantrix-ui-ios/ai/mcp/.build/release/pantrix-mcp"
```

The checkout writes the skill into a project too, and every document into a folder, for an assistant that takes neither:

```bash
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents skill .claude/skills
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents write build/pantrix
```
:::

## Where the files are {#where}

:::table Where to find them
| What | Where |
| :--- | :--- |
| The MCP server | `{{site}}/mcp/ios`, or `ai/mcp` of the checkout |
| The skill | `pantrix-ui-ios-documents-1.0.0.zip` on [the release](https://github.com/develappsancho/pantrix-ui-ios/releases/tag/1.0.0), or the checkout's `pantrix-documents skill <folder>` |
| `llms.txt` | [{{site}}/ios/llms.txt]({{site}}/ios/llms.txt): its links lead to this site's pages, and what has no page is under `/ios/llms/` |
| Every document, on your machine | The zip on the release, or the checkout's `pantrix-documents write <folder>` |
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
- [Ask the server yourself](/ai/ask): The same tools, called from this site.
:::
