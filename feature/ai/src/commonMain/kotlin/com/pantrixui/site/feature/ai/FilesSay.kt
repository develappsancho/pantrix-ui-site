package com.pantrixui.site.feature.ai

import com.pantrixui.site.core.model.AssistantFiles
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.Words

/**
 * The words of the setup's files: every file the page names, where it is downloaded from or read, and what is done
 * with it. The release's files come from its page on GitHub, the documents from this site. Their sizes are the
 * release's, said roughly: they are said again when the site takes a new release.
 */
internal object FilesSay {
    /** The heading over [library]'s files. */
    fun title(library: Library): Words {
        val name = when (library) {
            Library.Multiplatform -> "Pantrix UI"
            Library.Android -> "Pantrix UI Android"
            Library.Ios -> "Pantrix UI iOS"
        }
        return Words("The files of $name ${library.release}", "$name ${library.release} dosyaları")
    }

    val Download = Words("Download", "İndir")
    val Open = Words("Open", "Aç")

    /** [library]'s files, the release's first and then the site's documents, and the release itself last. */
    @Suppress("LongMethod") // A list of the page's words: an entry a file, each in two languages.
    fun files(library: Library): List<FileRow> {
        val files = AssistantFiles(library)
        if (library == Library.Ios) return AiInSwift.files(files)
        return listOf(
            FileRow(
                title = Words("The MCP server's jar", "MCP sunucusunun jar'ı"),
                name = files.jar,
                size = Words("about 19 MB", "yaklaşık 19 MB"),
                how = Words(
                    "A client that starts a command runs it, on JDK 17 or newer: ",
                    "Komut başlatan bir istemci onu çalıştırır, JDK 17 ya da üstünde: "
                ),
                code = "java -jar ${files.jar}",
                url = files.releaseFile(files.jar),
                download = true
            ),
            FileRow(
                title = Words("The skill", "Beceri"),
                name = files.skillZip,
                size = Words("about 56 KB", "yaklaşık 56 KB"),
                how = Words(
                    "Unzipped into the project, where the team gets it through git: ",
                    "Projeye açılır, ekip onu git'ten alır: "
                ),
                code = files.unzipSkill,
                url = files.releaseFile(files.skillZip),
                download = true
            ),
            FileRow(
                title = Words("The skill, to read", "Beceri, okumak için"),
                name = "SKILL.md",
                size = Words("about 14 KB", "yaklaşık 14 KB"),
                how = Words(
                    "Its rules, and the references beside it that it leads to.",
                    "Kuralları ve yanında durup götürdüğü referanslar."
                ),
                url = files.skill
            ),
            FileRow(
                title = Words("The index", "Dizin"),
                name = "llms.txt",
                size = Words("about 40 KB", "yaklaşık 40 KB"),
                how = Words(
                    "What an assistant reads first; its links lead to this site's pages.",
                    "Bir asistanın önce okuduğu; bağlantıları bu sitenin sayfalarına gider."
                ),
                url = files.llms
            ),
            FileRow(
                title = Words("Every document", "Bütün belgeler"),
                name = "llms-full.txt",
                size = Words("about 5 MB", "yaklaşık 5 MB"),
                how = Words(
                    "Every page, guide and API reference in one file, for a wide context.",
                    "Her sayfa, rehber ve API başvurusu tek dosyada, geniş bir bağlam için."
                ),
                url = files.llmsFull
            ),
            FileRow(
                title = Words("The library as data", "Veri olarak kütüphane"),
                name = files.jsonName,
                size = if (library == Library.Android) {
                    Words("about 6.1 MB", "yaklaşık 6,1 MB")
                } else {
                    Words("about 6.2 MB", "yaklaşık 6,2 MB")
                },
                how = Words(
                    "Its pages, its components and every public declaration, for tools and code generators.",
                    "Sayfaları, bileşenleri ve her genel bildirimi; araçlar ve kod üreticileri için."
                ),
                url = files.json
            ),
            FileRow(
                title = Words("Its JSON Schema", "JSON Şeması"),
                name = files.schemaName,
                size = Words("about 19 KB", "yaklaşık 19 KB"),
                how = Words("What ${files.jsonName} holds.", "${files.jsonName}'ın ne tuttuğu."),
                url = files.schema
            ),
            FileRow(
                title = Words("The release", "Sürüm"),
                name = "v${library.release}",
                size = if (library == Library.Android) Words("3 files", "3 dosya") else Words("5 files", "5 dosya"),
                how = Words(
                    "Every file of the release, with its notes, on GitHub.",
                    "Sürümün her dosyası, notlarıyla, GitHub'da."
                ),
                url = files.releasePage
            )
        )
    }
}

/**
 * A file of the setup.
 *
 * @property title what it is.
 * @property name its name.
 * @property size how large it is, roughly.
 * @property how what is done with it, before [code] where it names one.
 * @property code the line that uses it.
 * @property url where it is downloaded from or read.
 * @property download whether it is downloaded, or opened and read.
 */
internal class FileRow(
    val title: Words,
    val name: String,
    val size: Words,
    val how: Words,
    val code: String? = null,
    val url: String,
    val download: Boolean = false
)
