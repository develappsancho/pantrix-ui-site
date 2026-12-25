package com.pantrixui.site.server.ios

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.addJsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray

/**
 * A prompt of the server: a message a person starts from.
 *
 * @property description what it is for.
 * @property text the message it writes from what it is given.
 */
internal class IosPrompt(
    val name: String,
    private val title: String,
    val description: String,
    private val arguments: List<Argument>,
    val text: IosAnswers.(Map<String, String>) -> String
) {
    /** What a prompt is given, by its name. */
    class Argument(
        val name: String,
        val description: String,
        val isRequired: Boolean = false
    )

    /** The prompt as `prompts/list` gives it. */
    val listed: JsonObject = buildJsonObject {
        put("name", name)
        put("title", title)
        put("description", description)
        putJsonArray("arguments") {
            arguments.forEach { argument ->
                addJsonObject {
                    put("name", argument.name)
                    put("description", argument.description)
                    if (argument.isRequired) put("required", true)
                }
            }
        }
    }
}

/** The server's prompts, those of Pantrix UI iOS's own: a component to find, a screen to build, a test to write. */
internal val IosPrompts: List<IosPrompt> = listOf(
    IosPrompt(
        "find_component_for_use_case",
        "Find a component",
        "Which of Pantrix UI's components a use case takes, and how it is used.",
        listOf(IosPrompt.Argument("use_case", "What the screen needs, in words.", isRequired = true))
    ) { given -> findComponent(given["use_case"].orEmpty()) },
    IosPrompt(
        "implement_screen",
        "Build a screen",
        "A screen written with Pantrix UI, step by step, by the library's rules.",
        listOf(IosPrompt.Argument("description", "What the screen shows and does.", isRequired = true))
    ) { given -> buildScreen(given["description"].orEmpty()) },
    IosPrompt(
        "write_ui_test",
        "Write a test",
        "A test of a screen that uses a component, by its automation tags.",
        listOf(
            IosPrompt.Argument("component", "The component: PantrixSelect.", isRequired = true),
            IosPrompt.Argument("behavior", "What the test is to show.")
        )
    ) { given -> writeTest(given["component"].orEmpty(), given["behavior"]) }
)

/** How many components a use case is answered with. */
private const val NEAR = 5

private fun IosAnswers.findComponent(need: String): String {
    val near = components.search(need, category = null, NEAR, DocumentLanguage.English).text.lines()
        .filter { it.startsWith("- ") }
    val found = if (near.isEmpty()) {
        "No component shares a word with it: look further with `search_components`."
    } else {
        "These components share words with it, the nearest first:\n\n${near.joinToString("\n")}"
    }
    return "I am building an iOS app in SwiftUI with Pantrix UI iOS, and I need this: $need\n\n$found\n\n" +
        "Choose the one that fits and say why in a sentence. Read its parameters with `get_component_metadata` and " +
        "its page with `get_component`, then show how it is used, with its imports, as the page's examples write it." +
        "\n\n${pages.rules}"
}

private fun IosAnswers.buildScreen(description: String): String = listOf(
    "Build this screen in SwiftUI with Pantrix UI iOS: $description",
    "",
    "1. Find the component for each part of the screen with `search_components`.",
    "2. Read each one's parameters with `get_component_metadata`, and its examples with `get_component`.",
    "3. Read how the parts fit with `get_documentation_page`: `skill/layout` for the frame and the window, " +
        "`skill/forms` for a form, `skill/overlays` for what opens over it, `skill/theming` for its look.",
    "4. Write the screen as a `View` inside the app's `PantrixTheme`, with a `tagKey` on every control.",
    "5. Look every name and parameter up with `get_api` where you are not sure of it, and build: Swift takes the " +
        "parameters in their order alone.",
    "",
    pages.rules
).joinToString("\n")

private fun IosAnswers.writeTest(
    name: String,
    behavior: String?
): String {
    val component = components.named(name)
    val tags = component?.tags.orEmpty().joinToString { "`${it}_<tagKey>`" }
    val known = when {
        component == null -> "No component is called “$name”: find it with `search_components` first."
        tags.isEmpty() -> "It has no tag of its own: find it by what it says."
        else -> "Its automation tags: $tags."
    }
    val shows = behavior?.let { "\nThe test is to show this: $it\n" }.orEmpty()
    return "Write a test of a screen that uses `${component?.name ?: name}`, with `PantrixTesting`.\n$shows\n" +
        "$known The screen gives it a `tagKey`, and `pantrixTestTagOf` gives the tag to the test.\n\n" +
        "Draw the screen in `PantrixTestTheme`, which is the same on every machine. `get_documentation_page` with " +
        "`skill/testing` says how a test is set up inside the app and from outside, `guide/testing` what makes a " +
        "test differ from machine to machine, and `get_api` gives each helper in full.\n\n${pages.rules}"
}
