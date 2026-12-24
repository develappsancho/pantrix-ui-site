---
title: For AI assistants
description: Pantrix UI Android writes its own documents for coding assistants from its sources at every build: an MCP server, a skill, llms.txt and the whole library as JSON. An assistant is told this library's packages, never the other's.
section: Getting started
---

## What an assistant is given {#documents}

:::table The documents
- `{{site}}/mcp/android`: The MCP server, which this site serves over HTTP: an assistant is given its address alone
- `mcp-1.0.0-all.jar`: The same server as one jar that runs by itself, attached to the library's release, for a machine of your own
- `pantrix-ui-android` skill: The rules code written with the library keeps, Material's names and Pantrix's, and how the parts fit
- `llms.txt`, `llms-full.txt`: The index of the documents, and all of them in one file, under `{{site}}/android`
- `pantrix-ui-android.json`: The library as data: every component, its parameters, its examples and its tags
:::

## Set it up {#setup}

:::steps
## Give the assistant the server {#server toc="The server"}

The server answers at `{{site}}/mcp/android`, so the assistant needs nothing but its address.

:::tabs
### Claude Code

```bash
claude mcp add -t http --scope project pantrix-ui-android {{site}}/mcp/android
```

### .mcp.json

```json .mcp.json
{
  "mcpServers": {
    "pantrix-ui-android": {
      "type": "http",
      "url": "{{site}}/mcp/android"
    }
  }
}
```
:::

With `--scope project` the server is written into the project's `.mcp.json`, which the team gets through git.

## Install the skill {#skill toc="The skill" optional}

The skill says what to do; the server says what the library is today. The two together are best. It is a zip on [the library's release](https://github.com/develappsancho/pantrix-ui-android/releases/tag/v1.0.0), unzipped into the project:

```bash
curl -fLO https://github.com/develappsancho/pantrix-ui-android/releases/download/v1.0.0/pantrix-ui-android-skill-1.0.0.zip
unzip pantrix-ui-android-skill-1.0.0.zip -d .claude/skills
```

## Or run the server on your machine {#jar toc="The jar" optional}

The jar is attached to the same release and runs on JDK 17 or newer. It writes the skill into a project too:

```bash
curl -fL --create-dirs -o ~/.pantrix/android-mcp-1.0.0-all.jar https://github.com/develappsancho/pantrix-ui-android/releases/download/v1.0.0/mcp-1.0.0-all.jar
claude mcp add pantrix-ui-android -- java -jar ~/.pantrix/android-mcp-1.0.0-all.jar
java -jar ~/.pantrix/android-mcp-1.0.0-all.jar skill .claude/skills
```
:::

## Where the files are {#files}

:::table Where to find them
| What | Where |
| :--- | :--- |
| The MCP server | `{{site}}/mcp/android`, or `mcp-1.0.0-all.jar` on [the release](https://github.com/develappsancho/pantrix-ui-android/releases/tag/v1.0.0) |
| The skill | `pantrix-ui-android-skill-1.0.0.zip` on the release, or the jar's `skill` command |
| `llms.txt` | [{{site}}/android/llms.txt]({{site}}/android/llms.txt): its links lead to this site's pages, and what has no page is under `/android/llms/` |
| Every document, on your machine | `java -jar mcp-1.0.0-all.jar docs <folder>` |
:::

## What it can ask {#tools}

:::table The server's tools
- `search_components`, `get_component`: A component by what it is for, and its page with examples that compile
- `get_component_metadata`: Its import, its artifact, its tags and every parameter
- `search_api`, `get_api`: Any declaration, by its name or by what it does
- `get_example`, `list_examples`: One example's code with its imports
- `search_documentation`, `get_documentation_page`: The pages, the guides and the skill's references
- `get_changelog`: What changed, version by version
- `get_rules`: The skill itself, for an assistant that has not installed it
:::

:::callout
**Give it this library's server alone.** The two libraries have the same names in packages of their own. An assistant that is given both servers can take an import from the wrong one.
:::

## Where next {#next}

:::cards
- [Teaching Pantrix to an assistant](/docs/guides/ai): How the documents are made, and what stops the build.
- [Ask the server yourself](/ai/ask): The same tools, called from this site.
- [detekt rules in your app](/docs/guides/detekt): The rules a machine keeps after the assistant.
- [Changelog](/changelog): What the server's get_changelog gives.
:::
