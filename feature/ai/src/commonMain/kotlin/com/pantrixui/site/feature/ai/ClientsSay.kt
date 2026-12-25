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
    // A client that starts a command starts the jar, or the server that the package of Pantrix UI iOS builds on a Mac.
    val start = if (library == Library.Ios) {
        StartedServer(
            Words("the package's server, built on a Mac", "paketin bir Mac'te derlenen sunucusunu"),
            Words("# Or the package's server, on a Mac", "# Ya da paketin sunucusu, bir Mac'te"),
            listOf("    \"command\":", "      \"<checkout>/${AiInSwift.SERVER}/.build/release/pantrix-mcp\""),
            "swift run --package-path ${AiInSwift.CHECKOUT}/ai pantrix-documents write ./pantrix-docs"
        )
    } else {
        StartedServer(
            Words("the jar from the files below", "aşağıdaki dosyalardaki jar'ı"),
            Words("# Or the jar, as Claude Desktop starts it", "# Ya da jar, Claude Desktop'ın başlattığı gibi"),
            listOf("    \"command\": \"java\",", "    \"args\": [\"-jar\", \"/path/${files.jar}\"]"),
            "java -jar ${files.jar} docs ./pantrix-docs"
        )
    }
    return listOf(
        when (library) {
            Library.Multiplatform -> ClaudeCodeWithThePlugin
            Library.Android, Library.Ios -> claudeCodeByAddress(name, files)
        },
        Client(
            BySize(
                Words("Claude Desktop, Cursor", "Claude Desktop, Cursor"),
                tablet = Words("Desktop, Cursor", "Desktop, Cursor")
            ),
            BySize(
                Words(
                    "A client that takes an address, as Cursor, needs nothing else; one that starts a command, as " +
                        "Claude Desktop's file, runs ${start.named.english}.",
                    "Adres alan bir istemciye, Cursor gibi, başka bir şey gerekmez; komut başlatan bir istemci, " +
                        "Claude Desktop'ın dosyası gibi, ${start.named.turkish} çalıştırır."
                ),
                tablet = Words(
                    "Cursor takes the address; a command runs ${start.named.english}.",
                    "Cursor adresi alır; bir komut ${start.named.turkish} çalıştırır."
                ),
                phone = Words(
                    "Cursor takes the address, and nothing else.",
                    "Cursor adresi alır, başka bir şey istemez."
                )
            ),
            BySize(
                listOf(
                    SetupLine(comment = Words("# The address, as Cursor takes it", "# Adres, Cursor'un aldığı gibi")),
                    SetupLine("{ \"mcpServers\": { \"$name\": {"),
                    SetupLine("    \"url\": \"${files.mcp}\" } } }"),
                    SetupLine(),
                    SetupLine(comment = start.comment),
                    SetupLine("{ \"mcpServers\": { \"$name\": {"),
                    SetupLine(start.lines.first()),
                    SetupLine(start.lines.last() + " } } }")
                ),
                tablet = listOf(
                    SetupLine(comment = Words("# The address", "# Adres")),
                    SetupLine("{ \"mcpServers\": { \"$name\": {"),
                    SetupLine("    \"url\": \"${files.mcp}\" } } }"),
                    SetupLine(comment = start.comment),
                    SetupLine(start.lines.first()),
                    SetupLine(start.lines.last())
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
                    "Both go into git, and no machine runs anything to use the server.",
                    "İkisi de git'e girer; sunucuyu kullanmak için hiçbir makine bir şey çalıştırmaz."
                ),
                tablet = Words(
                    "Both go into git; no machine runs anything.",
                    "İkisi de git'e girer; hiçbir makine bir şey çalıştırmaz."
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
                    SetupLine(files.unzipSkill)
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
                    SetupLine(comment = Words("# Or written on your machine", "# Ya da kendi makinende yazılmış")),
                    SetupLine(start.documents)
                ),
                tablet = listOf(
                    SetupLine(files.llms, kind = TokenKind.Keyword),
                    SetupLine(comment = Words("# or on your machine:", "# ya da kendi makinende:")),
                    SetupLine(start.documents)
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

/**
 * How a client starts a library's server itself, where it takes no address.
 *
 * @property named what is started, in a sentence.
 * @property comment the comment over its lines.
 * @property lines the two lines that start it.
 * @property documents the command that writes the documents on the reader's machine.
 */
private class StartedServer(
    val named: Words,
    val comment: Words,
    val lines: List<String>,
    val documents: String
)

/** Claude Code with a library that has no plugin: its server [name] by its address, and its skill from the zip. */
private fun claudeCodeByAddress(
    name: String,
    files: AssistantFiles
) = Client(
    BySize(Words("Claude Code", "Claude Code")),
    BySize(
        Words(
            "In a new session /mcp lists $name as connected, and /skills lists its skill.",
            "Yeni bir oturumda /mcp $name sunucusunu bağlı gösterir, /skills de becerisini."
        ),
        tablet = Words(
            "In a new session /mcp lists $name, and /skills the skill.",
            "Yeni bir oturumda /mcp $name sunucusunu, /skills de beceriyi gösterir."
        ),
        phone = Words("A new session's /mcp lists $name.", "Yeni oturumda /mcp $name sunucusunu gösterir.")
    ),
    BySize(
        listOf(
            SetupLine(comment = Words("# The server, for the project", "# Sunucu, proje için")),
            SetupLine("claude mcp add -t http --scope project \\"),
            SetupLine("  $name ${files.mcp}"),
            SetupLine(),
            SetupLine(comment = Words("# The skill, from the release's zip", "# Beceri, sürümün zip'inden")),
            SetupLine(files.unzipSkill)
        ),
        tablet = listOf(
            SetupLine(comment = Words("# The server, for the project", "# Sunucu, proje için")),
            SetupLine("claude mcp add -t http --scope project \\"),
            SetupLine("  $name \\"),
            SetupLine("  ${files.mcp}"),
            SetupLine(comment = Words("# The skill, from the release's zip", "# Beceri, sürümün zip'inden")),
            SetupLine("unzip ${files.skillZip} \\"),
            SetupLine("  " + files.unzipSkill.substringAfter(files.skillZip).trim())
        ),
        phone = listOf(
            SetupLine(comment = Words("# the server, for the project", "# sunucu, proje için")),
            SetupLine("claude mcp add -t http \\"),
            SetupLine("  --scope project \\"),
            SetupLine("  $name \\"),
            SetupLine("  ${files.mcp}")
        )
    )
)
