package com.pantrixui.site.core.model

/**
 * What a coding assistant is given of [library]: the files of its release, and the documents this site serves, Compose
 * Multiplatform's at its root, Pantrix UI Android's under `/android` and Pantrix UI iOS's under `/ios`.
 */
class AssistantFiles(private val library: Library) {
    private val folder: String
        get() = SiteAddress.origin + if (library == Library.Multiplatform) "" else "/${library.key}"

    /** The library's MCP server, over HTTP. */
    val mcp: String
        get() = SiteAddress.mcpOf(library)

    /** The server's jar by its name alone, attached to a Kotlin library's release. Pantrix UI iOS's is no jar. */
    val jar: String = "mcp-${library.release}-all.jar"

    /**
     * The zip the skill is in by its name alone, attached to the same release: the skill's own, or for Pantrix UI iOS
     * the one of all its documents.
     */
    val skillZip: String =
        "${library.assistants}-${if (library == Library.Ios) "documents" else "skill"}-${library.release}.zip"

    /** What puts the skill of [skillZip] into a project, where Claude Code reads it. */
    val unzipSkill: String =
        "unzip $skillZip " + if (library == Library.Ios) "'skills/*' -d .claude" else "-d .claude/skills"

    /** The page of the release: every file attached to it, and its notes. */
    val releasePage: String = when (library) {
        Library.Multiplatform ->
            "https://github.com/${LibraryFacts.PACKAGES_REPOSITORY}/releases/tag/v${library.release}"

        Library.Android -> "${library.repository}/releases/tag/v${library.release}"

        // A Swift package's version is its tag, with nothing before it.
        Library.Ios -> "${library.repository}/releases/tag/${library.release}"
    }

    /** Where [file], one attached to the release, is downloaded from. */
    fun releaseFile(file: String): String = "${releasePage.replace("/tag/", "/download/")}/$file"

    /** The index of the documents, `llms.txt`. */
    val llms: String
        get() = "$folder/llms.txt"

    /** Every document in one file, `llms-full.txt`. */
    val llmsFull: String
        get() = "$folder/llms-full.txt"

    /** The library as data, by its name alone. */
    val jsonName: String = "${library.assistants}.json"

    /** The library as data, which `llms.txt` lists among its other documents under `llms/`. */
    val json: String
        get() = "$folder/llms/$jsonName"

    /** The JSON Schema that says what [json] holds, by its name alone. */
    val schemaName: String = "${library.assistants}.schema.json"

    /** That JSON Schema. */
    val schema: String
        get() = "$folder/llms/$schemaName"

    /** The folder of the skill's references, which its `SKILL.md` leads to. */
    val references: String
        get() = "$folder/llms/skills/${library.assistants}/references"

    /** The skill to read: its `SKILL.md`. */
    val skill: String
        get() = "$folder/llms/skills/${library.assistants}/SKILL.md"
}
