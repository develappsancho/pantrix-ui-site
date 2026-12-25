package com.pantrixui.site.feature.roadmap

import com.pantrixui.site.core.designsystem.SiteLayout
import com.pantrixui.site.core.model.Language
import com.pantrixui.site.core.model.TokenKind
import com.pantrixui.site.core.model.Words

/** A sample description the server may send. */
enum class Sample { Campaign, Form }

/**
 * A line of code in one colour.
 *
 * @property text what it says.
 * @property kind what it is, which says its colour.
 */
internal class CodeLine(
    val text: String,
    val kind: TokenKind = TokenKind.Plain
)

/** How long the courier's note may be, in characters. */
internal const val NOTE_LENGTH = 120

/**
 * The two samples as a server sends them, in [language], by the contract the library has written (`sdui/contract` in
 * its repository): an envelope that says which app and which screen they are for and until when they hold, round a
 * message of A2UI 1.0. A desktop shows the whole of it, which the contract's own schema takes; a tablet and a phone
 * show its components alone.
 */
internal class SduiSamples(private val language: Language) {
    /** The description of [sample], as much of it as [layout] has room for. */
    fun lines(
        sample: Sample,
        layout: SiteLayout
    ): List<CodeLine> {
        val wide = layout == SiteLayout.Desktop
        val text = when (sample) {
            Sample.Campaign -> if (wide) campaign() else campaignsComponents()
            Sample.Form -> if (wide) form() else formsComponents()
        }
        val lines = text.lines().map { CodeLine(it, kindOf(it)) }
        return if (wide) lines + CodeLine(said(SduiSay.Signed), TokenKind.Comment) else lines
    }

    private fun said(words: Words): String = words.of(language)

    private fun campaign() = envelope(
        "offers",
        """
      { "id": "root", "component": "Column", "children": ["offer", "notNow"] },
      { "id": "offer", "component": "Card", "media": "photo",
        "children": ["ends", "title", "text", "shop"] },
      { "id": "photo", "component": "Image", "url": "https://shop.example/delivery.webp" },
      { "id": "ends", "component": "Tag", "tone": "warning", "text": "${said(SduiSay.EndsSunday)}" },
      { "id": "title", "component": "Text", "style": "title",
        "text": "${said(SduiSay.CardTitle)}" },
      { "id": "text", "component": "Text", "text": "${said(SduiSay.CardText)}" },
      { "id": "shop", "component": "Button", "fullWidth": true, "text": "${said(SduiSay.ShopNow)}",
        "action": { "event": { "name": "openCatalogue" } } },
      { "id": "notNow", "component": "Button", "variant": "outline", "fullWidth": true,
        "text": "${said(SduiSay.NotNow)}",
        "action": { "event": { "name": "dismiss" } } }
    ]
        """
    )

    private fun form() = envelope(
        "delivery",
        """
      { "id": "root", "component": "Column", "children": ["name", "neighbour", "note", "save"] },
      { "id": "name", "component": "TextField", "value": { "@path": "/delivery/name" },
        "label": "${said(SduiSay.Name)}", "placeholder": "${said(SduiSay.NamePlaceholder)}" },
      { "id": "neighbour", "component": "SwitchButton",
        "checked": { "@path": "/delivery/neighbour" },
        "label": "${said(SduiSay.Neighbour)}", "supportingText": "${said(SduiSay.NobodyAnswers)}" },
      { "id": "note", "component": "TextArea", "value": { "@path": "/delivery/note" },
        "label": "${said(SduiSay.Note)}", "maxLength": $NOTE_LENGTH },
      { "id": "save", "component": "Button", "submit": true, "text": "${said(SduiSay.Save)}",
        "action": { "event": { "name": "save",
          "context": { "delivery": { "@path": "/delivery" } } } } }
    ],
    "dataModel": { "delivery": { "name": "", "neighbour": true, "note": "" } }
        """
    )

    private fun campaignsComponents() =
        """
        [
          { "id": "root", "component": "Card",
            "media": "photo",
            "children": ["ends", "title", "text", "shop"] },
          { "id": "photo", "component": "Image",
            "url": "https://shop.example/delivery.webp" },
          { "id": "ends", "component": "Tag",
            "tone": "warning", "text": "${said(SduiSay.EndsSunday)}" },
          { "id": "title", "component": "Text",
            "style": "title",
            "text": "${said(SduiSay.CardTitle)}" },
          { "id": "text", "component": "Text",
            "text": "${said(SduiSay.CardText)}" },
          { "id": "shop", "component": "Button",
            "text": "${said(SduiSay.ShopNow)}",
            "action": { "event": { "name": "openCatalogue" } } }
        ]
        """.trimIndent()

    private fun formsComponents() =
        """
        [
          { "id": "root", "component": "Column",
            "children": ["name", "neighbour", "save"] },
          { "id": "name", "component": "TextField",
            "label": "${said(SduiSay.Name)}",
            "value": { "@path": "/delivery/name" } },
          { "id": "neighbour", "component": "SwitchButton",
            "label": "${said(SduiSay.Neighbour)}",
            "checked": { "@path": "/delivery/neighbour" } },
          { "id": "save", "component": "Button",
            "text": "${said(SduiSay.Save)}", "submit": true,
            "action": { "event": { "name": "save" } } }
        ]
        """.trimIndent()

    private companion object {
        /** What the library's catalogue is called in the contract: a name an app knows, never an address it opens. */
        const val CATALOGUE = "https://pantrixui.com/a2ui/1.1/catalog.json"

        /** The [components] of [screen], with whom they are for, their edition, and until when they hold round them. */
        fun envelope(
            screen: String,
            components: String
        ) = """
{
  "format": 1, "app": "example.shop", "screen": "$screen", "revision": 42,
  "issuedAt": "2026-12-24T09:00:00Z", "expiresAt": "2026-12-27T21:00:00Z",
  "messages": [{ "version": "1.0", "createSurface": {
    "surfaceId": "$screen", "catalogId": "$CATALOGUE",
    "components": [
      ${components.trim()}
  } }]
}
        """.trim()

        /** What a line's colour says: a component begins, a press is told to the app, or whom the whole is for. */
        fun kindOf(line: String): TokenKind = when {
            "\"component\": " in line -> TokenKind.Keyword
            "\"action\": " in line -> TokenKind.Number
            "\"format\": " in line || "\"issuedAt\": " in line -> TokenKind.StringLiteral
            else -> TokenKind.Plain
        }
    }
}
