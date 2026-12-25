package com.pantrixui.site.feature.theme

import androidx.compose.ui.graphics.Color
import com.pantrixui.foundation.token.color.PantrixColors
import com.pantrixui.site.core.model.Token
import com.pantrixui.site.core.model.TokenKind

/**
 * The Swift of [state]'s preset for Pantrix UI iOS, a whole file of it that compiles as it is copied: the preset with
 * its type and its corners, its light and its dark colours with every role written out, and what reads a colour's code.
 * A line at a time, each a run of tokens in their kinds.
 */
internal fun presetInSwift(state: ThemeUiState): List<List<Token>> = SwiftLines().apply {
    preset(state)
    listOf(false, true).forEach { dark ->
        blank()
        colors(if (dark) "dark" else "light", presetColors(Color(state.primary), dark))
    }
    if (state.face == Face.Own) {
        blank()
        typeface()
    }
    line(plain("}"))
    blank()
    colourOf()
}.all

/** Lines of Swift, built a run of tokens at a time. */
private class SwiftLines {
    val all = mutableListOf<List<Token>>()

    fun line(vararg tokens: Token) {
        all += tokens.toList()
    }

    fun blank() {
        all += emptyList<Token>()
    }

    /** `struct <Name>Preset: PantrixDesignPreset { … }` as far as its colours: its name, its type and its shapes. */
    fun preset(state: ThemeUiState) {
        listOf("PantrixFoundation", "SwiftUI").forEach { line(kw("import"), plain(" $it")) }
        blank()
        line(kw("struct"), plain(" "), type(state.objectName), plain(": "), type("PantrixDesignPreset"), plain(" {"))
        val name = state.name.replace("\\", "\\\\").replace("\"", "\\\"")
        line(plain("    "), kw("let"), plain(" name = "), str("\"$name\""))
        blank()
        line(
            plain("    "),
            kw("func"),
            plain(" colors(dark: "),
            type("Bool"),
            plain(") -> "),
            type("PantrixColors"),
            plain(" { dark ? "),
            kw("Self"),
            plain(".dark : "),
            kw("Self"),
            plain(".light }")
        )
        blank()
        val typography = if (state.face == Face.Own) "PantrixTypography(typeface: Self.brand)" else ".standard"
        line(
            plain("    "),
            kw("func"),
            plain(" typography() -> "),
            type("PantrixTypography"),
            plain(" { $typography }")
        )
        blank()
        shapes(state.corners.radii)
    }

    private fun shapes(radii: Radii) {
        line(plain("    "), kw("func"), plain(" shapes() -> "), type("PantrixShapes"), plain(" {"))
        line(plain("        "), type("PantrixShapes"), plain("("))
        line(corner("xs", radii.xs, ", ") + corner("sm", radii.sm, ","))
        line(corner("md", radii.md, ", ") + corner("lg", radii.lg, ","))
        line(corner("xl", radii.xl, ""))
        line(plain("        )"))
        line(plain("    }"))
    }

    private fun corner(
        name: String,
        radius: Int,
        after: String
    ) = listOf(plain("$name: .rounded("), num("$radius"), plain(")$after"))

    private fun line(corners: List<Token>) {
        all += listOf(plain("            ")) + corners
    }

    /** `private nonisolated static let <name> = PantrixColors(…)`, every role of [colors] written out. */
    fun colors(
        name: String,
        colors: PantrixColors
    ) {
        line(plain("    "), kw(OWN), plain(" $name = "), type("PantrixColors"), plain("("))
        roles(colors).forEach { (role, value) ->
            line(plain("        $role: "), type("PantrixColor"), plain("("))
            line(plain("            color: "), colour(value.color), plain(", onColor: "), colour(value.onColor), COMMA)
            line(plain("            container: "), colour(value.container), COMMA)
            line(plain("            onContainer: "), colour(value.onContainer))
            line(plain("        ),"))
        }
        grounds(colors).forEach { (role, value) -> line(plain("        $role: "), colour(value), COMMA) }
        line(plain("        chart: ["))
        colors.chart.forEachIndexed { index, value ->
            line(plain("            "), colour(value), plain(if (index < colors.chart.lastIndex) "," else ""))
        }
        line(plain("        ]"))
        line(plain("    )"))
    }

    /** The brand's typeface, from two files in the app's target. */
    fun typeface() {
        line(plain("    "), kw(OWN), plain(" brand = "), type("PantrixTypeface"), plain("(fonts: ["))
        listOf("Brand-Regular" to ".medium", "Brand-Bold" to ".bold").forEachIndexed { index, (file, weight) ->
            line(
                plain("        "),
                type("PantrixFont"),
                plain("(resource: font("),
                str("\"$file\""),
                plain("), weight: $weight)" + if (index == 0) "," else "")
            )
        }
        line(plain("    ])"))
        blank()
        line(
            plain("    "),
            kw("private nonisolated static func"),
            plain(" font(_ name: "),
            type("String"),
            plain(") -> "),
            type("URL"),
            plain(" {")
        )
        line(
            plain("        "),
            kw("guard let"),
            plain(" file = "),
            type("Bundle"),
            plain(".main.url(forResource: name, withExtension: "),
            str("\"ttf\""),
            plain(") "),
            kw("else"),
            plain(" {")
        )
        line(plain("            preconditionFailure("), str("\"\\(name).ttf is not in the app\""), plain(")"))
        line(plain("        }"))
        line(plain("        "), kw("return"), plain(" file"))
        line(plain("    }"))
    }

    /** What reads a colour's code, as SwiftUI has none. */
    fun colourOf() {
        line(Token("/// A colour by its code, the opacity first: `0xFF2264FF`.", TokenKind.Comment))
        line(
            kw("private nonisolated func"),
            plain(" argb(_ code: "),
            type("UInt32"),
            plain(") -> "),
            type("Color"),
            plain(" {")
        )
        line(
            plain("    "),
            kw("func"),
            plain(" part(_ shift: "),
            type("UInt32"),
            plain(") -> "),
            type("Double"),
            plain(" { "),
            type("Double"),
            plain("(code >> shift & "),
            num("0xFF"),
            plain(") / "),
            num("255"),
            plain(" }")
        )
        line(
            plain("    "),
            kw("return"),
            plain(" "),
            type("Color"),
            plain("(red: part("),
            num("16"),
            plain("), green: part("),
            num("8"),
            plain("), blue: part("),
            num("0"),
            plain("), opacity: part("),
            num("24"),
            plain("))")
        )
        line(plain("}"))
    }

    private companion object {
        /** A value of the preset's own, which its methods read whatever actor they are called on. */
        const val OWN = "private nonisolated static let"
        val COMMA = plain(",")
    }
}

/** `argb(0xFF2264FF)`, as a number of the code. */
private fun colour(color: Color): Token = Token("argb(0x${argbOf(color)})", TokenKind.Number)
