package com.pantrixui.site.feature.ai

import com.pantrixui.site.core.designsystem.BySize
import com.pantrixui.site.core.model.AssistantFiles
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.TokenKind
import com.pantrixui.site.core.model.Words

/** The assistants' setups for [library]'s server; a phone leaves out the last. */
@Suppress("LongMethod") // A list of the page's words: an entry an assistant, each in three sizes and two languages.
internal fun clientsOf(library: Library): List<Client> {
    val files = AssistantFiles(library)
    val name = library.assistants
    return listOf(
        when (library) {
            Library.Multiplatform, Library.Ios -> ClaudeCodeWithThePlugin
            Library.Android -> claudeCodeByAddress(files)
        },
        Client(
            BySize(
                Words("Claude Desktop, Cursor", "Claude Desktop, Cursor"),
                tablet = Words("Desktop, Cursor", "Desktop, Cursor")
            ),
            BySize(
                Words(
                    "A client that takes an address, as Cursor, needs nothing else; one that starts a command, as " +
                        "Claude Desktop's file, runs the jar from the files below.",
                    "Adres alan bir istemciye, Cursor gibi, başka bir şey gerekmez; komut başlatan bir istemci, " +
                        "Claude Desktop'ın dosyası gibi, aşağıdaki dosyalardaki jar'ı çalıştırır."
                ),
                tablet = Words(
                    "Cursor takes the address; a command runs the jar, among the files below.",
                    "Cursor adresi alır; bir komut jar'ı çalıştırır, aşağıdaki dosyalarda."
                ),
                phone = Words("Cursor takes the address; the jar is below.", "Cursor adresi alır; jar aşağıda.")
            ),
            BySize(
                listOf(
                    SetupLine(comment = Words("# The address, as Cursor takes it", "# Adres, Cursor'un aldığı gibi")),
                    SetupLine("{ \"mcpServers\": { \"$name\": {"),
                    SetupLine("    \"url\": \"${files.mcp}\" } } }"),
                    SetupLine(),
                    SetupLine(
                        comment = Words(
                            "# Or the jar, as Claude Desktop starts it",
                            "# Ya da jar, Claude Desktop'ın başlattığı gibi"
                        )
                    ),
                    SetupLine("{ \"mcpServers\": { \"$name\": {"),
                    SetupLine("    \"command\": \"java\","),
                    SetupLine("    \"args\": [\"-jar\", \"/path/${files.jar}\"] } } }")
                ),
                tablet = listOf(
                    SetupLine(comment = Words("# The address", "# Adres")),
                    SetupLine("{ \"mcpServers\": { \"$name\": {"),
                    SetupLine("    \"url\": \"${files.mcp}\" } } }"),
                    SetupLine(comment = Words("# Or the jar", "# Ya da jar")),
                    SetupLine("    \"command\": \"java\","),
                    SetupLine("    \"args\": [\"-jar\", \"/path/${files.jar}\"]")
                ),
                phone = listOf(
                    SetupLine("{ \"mcpServers\": {"),
                    SetupLine("  \"$name\": {", kind = TokenKind.StringLiteral),
                    SetupLine("    \"url\":"),
                    SetupLine("      \"${files.mcp}\""),
                    SetupLine("} } }")
                )
            )
        ),
        Client(
            BySize(Words("A team’s repository", "Bir ekibin deposu"), tablet = Words("A team", "Bir ekip")),
            BySize(
                Words(
                    "Both go into git, and no machine needs the jar to use the server.",
                    "İkisi de git'e girer; sunucuyu kullanmak için hiçbir makineye jar gerekmez."
                ),
                tablet = Words(
                    "Both go into git; no machine needs the jar.",
                    "İkisi de git'e girer; hiçbir makineye jar gerekmez."
                ),
                phone = Words("The file goes into git.", "Dosya git'e girer.")
            ),
            BySize(
                listOf(
                    SetupLine(comment = Words("# .mcp.json at the app’s root", "# Uygulamanın kökünde .mcp.json")),
                    SetupLine("{ \"mcpServers\": { \"$name\": {"),
                    SetupLine("    \"type\": \"http\", \"url\": \"${files.mcp}\" } } }"),
                    SetupLine(),
                    SetupLine(comment = Words("# The skill, from the release's zip", "# Beceri, sürümün zip'inden")),
                    SetupLine("unzip ${files.skillZip} -d .claude/skills")
                ),
                tablet = listOf(
                    SetupLine(comment = Words("# .mcp.json at the app’s root", "# Uygulamanın kökünde .mcp.json")),
                    SetupLine("{ \"mcpServers\": { \"$name\": {"),
                    SetupLine("    \"type\": \"http\", \"url\": \"${files.mcp}\" } } }")
                ),
                phone = listOf(
                    SetupLine(comment = Words("# .mcp.json, in git", "# .mcp.json, git'te")),
                    SetupLine("{ \"mcpServers\": { \"$name\": {"),
                    SetupLine("  \"type\": \"http\","),
                    SetupLine("  \"url\": \"${files.mcp}\""),
                    SetupLine("} } }")
                )
            )
        ),
        Client(
            BySize(Words("Without a server", "Sunucusuz"), tablet = Words("No server", "Sunucusuz")),
            BySize(
                Words(
                    "An assistant that reads neither MCP nor skills is given llms.txt.",
                    "Ne MCP'yi ne becerileri okuyan bir asistana llms.txt verilir."
                ),
                tablet = Words(
                    "Give an assistant that reads neither llms.txt.",
                    "İkisini de okumayan bir asistana llms.txt'yi ver."
                )
            ),
            BySize(
                listOf(
                    SetupLine(
                        comment = Words(
                            "# Every document, its links leading to this site",
                            "# Bütün belgeler, bağlantıları bu siteye giden"
                        )
                    ),
                    SetupLine(files.llms, kind = TokenKind.Keyword),
                    SetupLine(),
                    SetupLine(
                        comment = Words("# Or on your machine, from the jar", "# Ya da kendi makinende, jar'dan")
                    ),
                    SetupLine("java -jar ${files.jar} docs ./pantrix-docs")
                ),
                tablet = listOf(
                    SetupLine(files.llms, kind = TokenKind.Keyword),
                    SetupLine(
                        comment = Words(
                            "# or: java -jar … docs ./pantrix-docs",
                            "# ya da: java -jar … docs ./pantrix-docs"
                        )
                    )
                )
            ),
            onPhone = false
        )
    )
}

/** Claude Code with Compose Multiplatform's plugin, which brings the server and the skill. */
private val ClaudeCodeWithThePlugin = Client(
    BySize(Words("Claude Code", "Claude Code")),
    BySize(
        Words(
            "In a new session /mcp lists pantrix-ui as connected, and /skills lists the plugin's skill.",
            "Yeni bir oturumda /mcp pantrix-ui'yi bağlı gösterir, /skills de eklentinin becerisini."
        ),
        tablet = Words(
            "In a new session /mcp lists pantrix-ui, and /skills the skill.",
            "Yeni bir oturumda /mcp pantrix-ui'yi, /skills de beceriyi gösterir."
        ),
        phone = Words("A new session's /mcp lists pantrix-ui.", "Yeni oturumda /mcp pantrix-ui'yi gösterir.")
    ),
    BySize(
        // The plugin brings the server at the site's address and the skill: the server added by its address
        // as well would be listed twice.
        listOf(
            SetupLine(
                comment = Words(
                    "# The server and the skill, with Pantrix UI's plugin, for the project",
                    "# Sunucu ve beceri, Pantrix UI'ın eklentisiyle, proje için"
                )
            ),
            SetupLine("claude plugin marketplace add ${LibraryFacts.PACKAGES_REPOSITORY} --scope project"),
            SetupLine("claude plugin install pantrix-ui@pantrix-ui --scope project")
        ),
        tablet = listOf(
            SetupLine(comment = Words("# Server and skill, with the plugin", "# Sunucu ve beceri, eklentiyle")),
            SetupLine("claude plugin marketplace add \\"),
            SetupLine("  ${LibraryFacts.PACKAGES_REPOSITORY} --scope project"),
            SetupLine("claude plugin install \\"),
            SetupLine("  pantrix-ui@pantrix-ui --scope project")
        ),
        phone = listOf(
            SetupLine(comment = Words("# the server and the skill", "# sunucu ve beceri")),
            SetupLine("claude plugin marketplace add \\"),
            SetupLine("  ${LibraryFacts.PACKAGES_REPOSITORY} \\"),
            SetupLine("  --scope project"),
            SetupLine("claude plugin install \\"),
            SetupLine("  pantrix-ui@pantrix-ui \\"),
            SetupLine("  --scope project")
        )
    )
)

/** Claude Code with Pantrix UI Android, which has no plugin: its server by its address, and its skill from the zip. */
private fun claudeCodeByAddress(files: AssistantFiles) = Client(
    BySize(Words("Claude Code", "Claude Code")),
    BySize(
        Words(
            "In a new session /mcp lists pantrix-ui-android as connected, and /skills lists its skill.",
            "Yeni bir oturumda /mcp pantrix-ui-android'i bağlı gösterir, /skills de becerisini."
        ),
        tablet = Words(
            "In a new session /mcp lists pantrix-ui-android, and /skills the skill.",
            "Yeni bir oturumda /mcp pantrix-ui-android'i, /skills de beceriyi gösterir."
        ),
        phone = Words(
            "A new session's /mcp lists pantrix-ui-android.",
            "Yeni oturumda /mcp pantrix-ui-android'i gösterir."
        )
    ),
    BySize(
        listOf(
            SetupLine(comment = Words("# The server, for the project", "# Sunucu, proje için")),
            SetupLine("claude mcp add -t http --scope project \\"),
            SetupLine("  pantrix-ui-android ${files.mcp}"),
            SetupLine(),
            SetupLine(comment = Words("# The skill, from the release's zip", "# Beceri, sürümün zip'inden")),
            SetupLine("unzip ${files.skillZip} -d .claude/skills")
        ),
        tablet = listOf(
            SetupLine(comment = Words("# The server, for the project", "# Sunucu, proje için")),
            SetupLine("claude mcp add -t http --scope project \\"),
            SetupLine("  pantrix-ui-android \\"),
            SetupLine("  ${files.mcp}"),
            SetupLine(comment = Words("# The skill, from the release's zip", "# Beceri, sürümün zip'inden")),
            SetupLine("unzip ${files.skillZip} \\"),
            SetupLine("  -d .claude/skills")
        ),
        phone = listOf(
            SetupLine(comment = Words("# the server, for the project", "# sunucu, proje için")),
            SetupLine("claude mcp add -t http \\"),
            SetupLine("  --scope project \\"),
            SetupLine("  pantrix-ui-android \\"),
            SetupLine("  ${files.mcp}")
        )
    )
)
