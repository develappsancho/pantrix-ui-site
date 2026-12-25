package com.pantrixui.site.feature.docs.sketch

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import com.pantrixui.components.container.card.CardVariant
import com.pantrixui.components.container.card.PantrixCard
import com.pantrixui.components.elements.button.ButtonVariant
import com.pantrixui.components.elements.button.PantrixButton
import com.pantrixui.components.elements.divider.PantrixHorizontalDivider
import com.pantrixui.components.elements.icon.PantrixIcon
import com.pantrixui.components.elements.text.PantrixText
import com.pantrixui.foundation.icons.PantrixIcons
import com.pantrixui.foundation.l10n.PantrixLocale
import com.pantrixui.foundation.theme.PantrixTheme
import com.pantrixui.site.core.designsystem.SiteTheme
import com.pantrixui.site.core.designsystem.content.CodeView
import com.pantrixui.site.core.designsystem.content.PhoneFrame
import com.pantrixui.site.core.designsystem.content.SketchControls
import com.pantrixui.site.core.designsystem.content.SketchFigure
import com.pantrixui.site.core.designsystem.content.SketchNote
import com.pantrixui.site.core.designsystem.content.SketchSwitch
import com.pantrixui.site.core.i18n.LocalLanguage
import com.pantrixui.site.core.model.Words
import kotlinx.coroutines.launch

/**
 * The text order guide's sketch for an iOS app: a contact's card in Arabic, read from the right, with a phone number, a
 * code and a file's name in it. Set down as they are, their pieces change places; set apart as one piece that is
 * written from the left, as the guide's `leftToRight` does, each is what was typed.
 */
@Composable
internal fun LineOrderSketch() {
    val language = LocalLanguage.current
    var apart by rememberSaveable { mutableStateOf(false) }
    SketchFigure(caption = LineSay.Caption.of(language)) {
        PhoneFrame {
            PantrixTheme(locale = PantrixLocale.Arabic) {
                SketchPhoneScreen(app = "المتجر", title = "جهة الاتصال") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LINES.forEach { (label, typed) ->
                            PantrixCard(variant = CardVariant.Outlined, modifier = Modifier.fillMaxWidth()) {
                                PantrixText(
                                    text = label,
                                    style = PantrixTheme.typography.footnote,
                                    color = PantrixTheme.colors.textSecondary
                                )
                                // A line of an Arabic screen starts at the right, whatever its first letter is.
                                PantrixText(
                                    text = if (apart) LEFT_TO_RIGHT + typed + END_OF_PIECE else typed,
                                    style = PantrixTheme.typography.body.copy(textDirection = TextDirection.Rtl),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
        SketchControls {
            SketchSwitch(
                code = "leftToRight",
                checked = apart,
                onToggle = { apart = !apart },
                tag = "sketch_leftToRight"
            )
            SketchNote((if (apart) LineSay.Apart else LineSay.Torn).of(language))
        }
    }
}

/** A phone, an order's code and a file, each under its name in Arabic. */
private val LINES = listOf("الهاتف" to "+90 532 123 45 67", "الطلب" to "1042-A", "الملف" to "2026 report.pdf")

/** The marks nobody sees that set a piece of text apart, as the guide writes them. */
private const val LEFT_TO_RIGHT = "\u2066"
private const val END_OF_PIECE = "\u2069"

private object LineSay {
    val Torn = Words(
        "A line read from the right sets its pieces out from the right: it is another number, and another code.",
        "Sağdan okunan bir satır parçalarını sağdan dizer: başka bir numara, başka bir kod olur."
    )
    val Apart = Words(
        "Each is one piece written from the left: the number, the code and the name are what was typed.",
        "Her biri soldan yazılan tek bir parça: numara, kod ve ad yazıldıkları gibi."
    )
    val Caption = Words(
        "Three texts in an Arabic screen, set in order by Unicode’s own rules on this page.",
        "Arapça bir ekranda üç metin, bu sayfada Unicode'un kendi kurallarıyla sıraya konuyor."
    )
}

/**
 * The guide's sketch of where a list ends, for an iOS app: orders under a bar of the app's own. The bar laid over the
 * list hides its last row; in the list's safe area, as `safeAreaInset(edge:)` puts it, the list still runs behind the
 * bar and leaves room for it at its end.
 */
@Composable
internal fun ListEndSketch() {
    val language = LocalLanguage.current
    var inset by rememberSaveable { mutableStateOf(false) }
    val list = rememberLazyListState()
    val scope = rememberCoroutineScope()
    SketchFigure(caption = EndSay.Caption.of(language)) {
        PhoneFrame {
            SketchPhoneScreen(
                app = EndSay.App.of(language),
                title = EndSay.Title.of(language),
                overlay = {
                    Column(
                        Modifier.align(Alignment.BottomCenter).fillMaxWidth().background(PantrixTheme.colors.surface)
                    ) {
                        PantrixHorizontalDivider()
                        PantrixButton(
                            text = EndSay.Bar.of(language),
                            onClick = {},
                            fullWidth = true,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            tagKey = "sketch_bar"
                        )
                    }
                }
            ) {
                LazyColumn(
                    state = list,
                    contentPadding = PaddingValues(bottom = if (inset) LIST_BAR else 0.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(LIST_ORDERS) { index ->
                        if (index > 0) PantrixHorizontalDivider()
                        PantrixText(
                            text = "${EndSay.Order.of(language)} ${index + 1} / $LIST_ORDERS",
                            modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp)
                        )
                    }
                }
            }
        }
        SketchControls {
            PantrixButton(
                text = EndSay.ToEnd.of(language),
                onClick = { scope.launch { list.animateScrollToItem(LIST_ORDERS - 1) } },
                variant = ButtonVariant.Outline,
                tagKey = "sketch_toEnd"
            )
            SketchSwitch(
                code = "safeAreaInset(edge: .bottom)",
                checked = inset,
                onToggle = { inset = !inset },
                tag = "sketch_safeAreaInset"
            )
            SketchNote((if (inset) EndSay.Inset else EndSay.Over).of(language))
        }
    }
}

/** How tall the bar at the list's foot is, and how many orders the list has. */
private val LIST_BAR = 65.dp
private const val LIST_ORDERS = 20

private object EndSay {
    val App = Words("Shop", "Mağaza")
    val Title = Words("Orders", "Siparişler")
    val Order = Words("Order", "Sipariş")
    val Bar = Words("New order", "Yeni sipariş")
    val ToEnd = Words("Scroll to the end", "Sonuna kaydır")
    val Over = Words(
        "The bar is laid over the list: at its end the last order is behind it, and nobody can press it.",
        "Çubuk listenin üstüne konmuş: sonunda son sipariş onun arkasında kalır, kimse ona basamaz."
    )
    val Inset = Words(
        "The bar is in the safe area: the list runs behind it, and at its end the last order stands above it.",
        "Çubuk güvenli alanda: liste onun arkasından kayar, sonunda son sipariş onun üstünde durur."
    )
    val Caption = Words(
        "A list under a bar of the app’s own, laid out on this page as the safe area lays it out.",
        "Uygulamanın kendi çubuğunun altında bir liste; bu sayfada güvenli alanın dizdiği gibi diziliyor."
    )
}

/**
 * The clipboard guide's sketch for an iOS app: a coupon and its copy button. iOS says nothing when an app copies: with
 * the answer `copyText()` gives the button says it, and with the system's own line alone nobody does.
 */
@Composable
internal fun IosClipboardSketch() {
    val language = LocalLanguage.current
    var told by rememberSaveable { mutableStateOf(true) }
    var pressed by remember { mutableStateOf(false) }
    SketchFigure(caption = CopySay.Caption.of(language)) {
        PhoneFrame {
            SketchPhoneScreen(app = CopySay.App.of(language), title = CopySay.Title.of(language)) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    PantrixCard(variant = CardVariant.Outlined, modifier = Modifier.fillMaxWidth()) {
                        PantrixText(
                            text = CopySay.Coupon.of(language),
                            style = PantrixTheme.typography.footnote,
                            color = PantrixTheme.colors.textSecondary
                        )
                        PantrixText(text = "SPRING-24", style = PantrixTheme.typography.title)
                    }
                    PantrixButton(
                        text = (if (pressed && told) CopySay.Copied else CopySay.Copy).of(language),
                        onClick = { pressed = true },
                        variant = ButtonVariant.Outline,
                        fullWidth = true,
                        tagKey = "sketch_copy"
                    )
                }
            }
        }
        SketchControls {
            SketchSwitch(
                code = "copyText()",
                checked = told,
                onToggle = {
                    told = !told
                    pressed = false
                },
                tag = "sketch_copyText"
            )
            SketchNote(
                when {
                    !pressed -> CopySay.Start
                    told -> CopySay.Told
                    else -> CopySay.Silent
                }.of(language)
            )
        }
    }
}

private object CopySay {
    val App = Words("Wallet", "Cüzdan")
    val Title = Words("Your coupon", "Kuponunuz")
    val Coupon = Words("15% off, until Sunday", "Pazara dek %15 indirim")
    val Copy = Words("Copy the code", "Kodu kopyala")
    val Copied = Words("Copied", "Kopyalandı")
    val Start = Words("Press the button to copy the code.", "Kodu kopyalamak için düğmeye bas.")
    val Told = Words(
        "copyText() says that the code got there, and the button says so to the eye and to VoiceOver.",
        "copyText() kodun yerine ulaştığını söylüyor, düğme de göze ve VoiceOver'a söylüyor."
    )
    val Silent = Words(
        "UIPasteboard has the code, and iOS says nothing of it: was the button pressed at all?",
        "Kod UIPasteboard'da, iOS ise bunu söylemiyor: düğmeye basıldı mı ki?"
    )
    val Caption = Words(
        "What a person sees of a copy on an iPhone; nothing is copied on this page.",
        "Bir iPhone'da bir kopyalamadan kişinin gördüğü; bu sayfada bir şey kopyalanmıyor."
    )
}

/**
 * The accessibility tree guide's sketch: one order as a row of texts and a bin, with a ring round each thing VoiceOver
 * stops at and what it says there. As SwiftUI has it the row is four stops and the bin says its picture's name; as
 * `PantrixListItem` and `PantrixIconButton` have it there are two, and each has its automation tag.
 */
@Composable
internal fun AccessibilityTreeSketch() {
    val language = LocalLanguage.current
    var whole by rememberSaveable { mutableStateOf(false) }
    SketchFigure(caption = StopsSay.Caption.of(language)) {
        PhoneFrame {
            SketchPhoneScreen(app = StopsSay.App.of(language), title = StopsSay.Title.of(language)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(
                        modifier = Modifier.weight(1f).then(if (whole) Modifier.stop() else Modifier),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StopsSay.Texts.forEachIndexed { index, words ->
                            PantrixText(
                                text = words.of(language),
                                style = PantrixTheme.typography.run { if (index == 0) body else footnote },
                                color = PantrixTheme.colors.run { if (index == 0) textPrimary else textSecondary },
                                modifier = if (whole) Modifier else Modifier.stop()
                            )
                        }
                    }
                    Box(Modifier.stop()) {
                        PantrixIcon(PantrixIcons.Delete, contentDescription = null, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
        SketchControls {
            SketchSwitch(
                code = "PantrixListItem",
                checked = whole,
                onToggle = { whole = !whole },
                tag = "sketch_listItem"
            )
            Column(Modifier.widthIn(max = STOPS), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                (if (whole) StopsSay.Whole else StopsSay.Pieces).forEachIndexed { index, said ->
                    PantrixText(
                        text = "${index + 1}. ${said.of(language)}",
                        style = SiteTheme.type.bodySmall,
                        color = PantrixTheme.colors.textSecondary
                    )
                }
            }
        }
    }
}

/** The ring VoiceOver draws round what it stands on, here round every stop at once. */
@Composable
private fun Modifier.stop(): Modifier =
    border(2.dp, PantrixTheme.colors.primary.color, RoundedCornerShape(6.dp)).padding(
        horizontal = 8.dp,
        vertical = 4.dp
    )

private val STOPS = 304.dp

private object StopsSay {
    val App = Words("Shop", "Mağaza")
    val Title = Words("Orders", "Siparişler")
    val Texts = listOf(
        Words("Order 1042", "Sipariş 1042"),
        Words("2 items", "2 ürün"),
        Words("On its way", "Yolda"),
        Words("€24.00", "€24,00")
    )

    /** What VoiceOver says at each stop of the row as SwiftUI has it: each text, and the picture's name. */
    val Pieces = Texts.map { Words("“${it.english}”", "“${it.turkish}”") } +
        Words("“Trash, button”: the name of the picture", "“Çöp, düğme”: resmin adı")
    val Whole = listOf(
        Words(
            "“Order 1042, 2 items, On its way, €24.00, button”: ListItem_order_1042",
            "“Sipariş 1042, 2 ürün, Yolda, €24,00, düğme”: ListItem_order_1042"
        ),
        Words(
            "“Delete order 1042, button”: IconButton_delete_1042",
            "“1042 numaralı siparişi sil, düğme”: IconButton_delete_1042"
        )
    )
    val Caption = Words(
        "Where VoiceOver stops on one row, and what it says there; the rings are drawn.",
        "VoiceOver'ın tek bir satırda durduğu yerler ve orada söyledikleri; halkalar çizildi."
    )
}

/**
 * The lint guide's sketch: a view's code and what each rule of `pantrix-lint` finds in it, and the same code once each
 * finding is put right.
 */
@Composable
internal fun LintSketch() {
    val language = LocalLanguage.current
    var fixed by rememberSaveable { mutableStateOf(false) }
    SketchFigure(caption = LintSay.Caption.of(language)) {
        Column(Modifier.widthIn(max = 640.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            CodeView(plainCode(if (fixed) LINT_AFTER else LINT_BEFORE), compact = true)
            if (!fixed) {
                Finding("ImageWithoutDescription", LintSay.Image.of(language))
                Finding("UntaggedControl", LintSay.Control.of(language))
                Finding("FixedSide", LintSay.Side.of(language))
            }
        }
        SketchControls {
            SketchSwitch(code = "pantrix-lint", checked = fixed, onToggle = { fixed = !fixed }, tag = "sketch_lint")
            SketchNote((if (fixed) LintSay.Clean else LintSay.Found).of(language))
        }
    }
}

private const val LINT_BEFORE = """
    struct Offer: View {
        let open: () -> Void

        var body: some View {
            HStack {
                PantrixImage(Image(.lamp))
                PantrixButton(String(localized: "Open")) { open() }
                Image(systemName: "chevron.right")
            }
        }
    }
"""

private const val LINT_AFTER = """
    struct Offer: View {
        let open: () -> Void

        var body: some View {
            HStack {
                PantrixImage(Image(.lamp), accessibilityLabel: String(localized: "A lamp of brass"))
                PantrixButton(String(localized: "Open"), tagKey: "open") { open() }
                Image(systemName: "chevron.forward")
            }
        }
    }
"""

private object LintSay {
    val Image = Words(
        "The picture does not say what it shows, nor that it is decoration.",
        "Resim ne gösterdiğini söylemiyor, süs olduğunu da."
    )
    val Control = Words(
        "The button has no tagKey: a test has only its words to find it by.",
        "Düğmenin tagKey'i yok: bir testin onu bulmak için yalnızca sözü var."
    )
    val Side = Words(
        "The arrow points to the right in Arabic too, where forward is to the left: chevron.forward.",
        "Ok Arapçada da sağı gösterir, oysa orada ileri soldadır: chevron.forward."
    )
    val Found = Words(
        "Three findings: each is put right, or let off on its line with its reason.",
        "Üç bulgu: her biri düzeltilir ya da satırında gerekçesiyle geçilir."
    )
    val Clean = Words(
        "Put right: a name for the picture, a tag for the button, an arrow that turns.",
        "Düzeltildi: resme bir ad, düğmeye bir etiket, dönen bir ok."
    )
    val Caption = Words(
        "The three rules of pantrix-lint, as they find and as they are put right.",
        "pantrix-lint'in üç kuralı, buldukları ve düzeltilişleriyle."
    )
}
