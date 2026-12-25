package com.pantrixui.site.feature.libraries

import com.pantrixui.site.core.model.Block
import com.pantrixui.site.core.model.Highlighter
import com.pantrixui.site.core.model.Library
import com.pantrixui.site.core.model.LibraryFacts
import com.pantrixui.site.core.model.SiteAddress
import com.pantrixui.site.core.model.Words

/** The words the libraries' start pages share, in each language, and the screen each of them shows moved. */
internal object LibrarySay {
    private const val COMPONENTS = LibraryFacts.COMPONENTS

    // The hero.
    val TitleFirst = Words("The same Pantrix.", "Aynı Pantrix.")
    val GetStarted = Words("Get started", "Başla")
    val Browse = Words("Browse $COMPONENTS components", "$COMPONENTS bileşene göz at")
    val CopyInstall = Words("Copy the dependency", "Bağımlılığı kopyala")
    val Copied = Words("Copied", "Kopyalandı")

    // The stage: a review being written.
    val WriteReview = Words("Write a review", "Yorum yaz")
    val Verified = Words("Verified", "Onaylı")
    val Title = Words("Title", "Başlık")
    val TitleValue = Words("Soft, true to size", "Yumuşak, tam beden")
    val Comment = Words("Comment", "Yorum")
    val CommentValue = Words(
        "Softer than I expected, and the size guide was right.",
        "Beklediğimden yumuşak, beden tablosu da doğru."
    )
    val PostWithName = Words("Post with my name", "Adımla yayınla")
    val Cancel = Words("Cancel", "Vazgeç")
    val Send = Words("Send", "Gönder")

    // The two libraries.
    val CompareTitle = Words("One design, two libraries.", "Tek tasarım, iki kütüphane.")
    val CompareLead = Words(
        "Both draw the same components from the same tokens. Take the one your project is.",
        "İkisi de aynı bileşenleri aynı tokenlardan çizer. Projeniz hangisiyse onu alın."
    )
    val Multiplatform = Words("Multiplatform", "Multiplatform")

    /** A screen in Compose Multiplatform's library, which each page shows in its own. */
    val Before: String =
        """
        import com.pantrixui.foundation.theme.PantrixTheme

        PantrixTheme {
            PantrixButton(
                text = stringResource(Res.string.save),
                onClick = onSave,
                tagKey = "save"
            )
        }
        """.trimIndent()

    // The demo and the assistant.
    val ToolsTitle = Words("See it, then build with it.", "Önce görün, sonra kurun.")
    val AssistantTitle = Words("Tell your assistant", "Asistanınıza söyleyin")
    const val ASSISTANT = "Claude Code"

    /** The line that gives Claude Code [library]'s server, on two lines, or on three where the room is [narrow]. */
    fun assistantCode(
        library: Library,
        narrow: Boolean
    ): Block.Code {
        val name = if (narrow) "\\\n    ${library.assistants}" else library.assistants
        return code("claude mcp add -t http $name \\\n    ${SiteAddress.mcpOf(library)}", "bash", ASSISTANT)
    }

    // Where next.
    val NextTitle = Words("Where next", "Sonra nereye")
    val Components = Words("Components", "Bileşenler")
    val Source = Words("The source on GitHub", "Kaynağı GitHub'da")
    val SourceText = Words(
        "Its releases, its changelog and its issues.",
        "Sürümleri, değişiklik günlüğü ve bildirimleri."
    )

    /** A text that is the same in every language. */
    fun same(text: String): Words = Words(text, text)

    /** [code] in [language], coloured, from [file] where it is of one. */
    fun code(
        code: String,
        language: String,
        file: String? = null
    ): Block.Code =
        Block.Code(language = language, lines = Highlighter.lines(code.trimIndent(), language), file = file)
}
