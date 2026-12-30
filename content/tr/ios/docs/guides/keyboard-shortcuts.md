---
title: Klavye kısayolları
description: Bu rehber bağlı klavyeyi anlatır: bir iPad'inkini ya da bir iPhone'a bağlananı. Bir ekranın kısayolu nasıl duyduğunu, bütün uygulamanın kısayollarının tek bir listede nasıl tutulduğunu, nasıl gösterildiklerini, tuşların o anda hangi bileşende olduğunu ve yazılırken ya da bir dialog açıkken bir kısayola ne olduğunu söyler.
---

## 1. Sorun {#problem}

SwiftUI'da bir tuşu duymanın iki yolu vardır, ikisi de bir şeyi dışarıda bırakır:

- `keyboardShortcut(_:modifiers:)` bir kontrole aittir. Kendi düğmesi olmayan bir kısayol, hiçbir yerde çizilmeyen,
  VoiceOver'ın okumadığı ve basılamayan bir düğme ister.
- `onKeyPress` bir tuşu yalnızca görünüm odaktayken duyar. Dokunmatik ekranda bir düğmeye basmak ona odak vermez; bu
  yüzden çoğu ekranda odakta hiçbir şey yoktur.
- İki görünüm aynı tuşları bağlayabilir. SwiftUI ilk bulduğunu çalıştırır ve öteki için bir şey söylemez.
- Tuşlar bir menüde, bir tooltip'te ve bir yardım sayfasında elle yazılır, sonra yalnızca birinde değiştirilir.
- Bir sayfanın kısayolu, üstünde bir dialog bir şey sorarken de bağlı kalır.

:::sketch keyboard-shortcuts
:::

## 2. Kütüphanenin verdiği {#what-the-library-gives}

:::table
| Ad | Ne yapar |
| :--- | :--- |
| `PantrixShortcut` | Bir tuş ve onunla tutulanlar: Command, Shift, Option |
| `PantrixShortcut(character:)` | Hangi tuşta olursa olsun yazılan bir karakter: `?` |
| `onShortcut(_:title:enabled:onTrigger:)` | Tuşlara basılınca, odak nerede olursa olsun bir şey çalıştırır |
| `commandShortcuts(_:onRun:)` | Bunu, bir listenin kısayolu olan her `PantrixCommand`'ı için yapar |
| `pantrixCommandPalette(…)` | Aynı komutları listeler, adlarıyla bulur ve çalıştırır |
| `PantrixKeycaps` | Bir kısayolu tuşlarının kapakları olarak çizer |
| `written()`, `keys()` | Kısayolun yazılı hâli, `⇧⌘K`, ve tuş tuş hâli |
| `isPressed(by:)` | `onKeyPress`'in duyduğu bir basışın o kısayol olup olmadığı |
:::

`PantrixShortcut` ile `onShortcut` `PantrixFoundation`'dadır, komutlar ile kapaklar `PantrixComponents`'ta.

## 3. Bir ekranın kısayolu {#a-screen-s-shortcut}

```swift
struct NotePage: View {
    private static let saveKeys = PantrixShortcut("s", command: true)

    @State private var note = ""

    var body: some View {
        PantrixTextArea(text: $note, label: String(localized: "Not"), tagKey: "note")
            .onShortcut(Self.saveKeys, title: String(localized: "Notu kaydet")) {
                save(note)
            }
    }
}
```

- **Görünüm ekrandayken.** Kısayol, yazıldığı görünümle gelir ve gider. Bir sayfanın olan sayfaya, bütün uygulamanın
  olan uygulamanın köküne yazılır.
- **Odak nerede olursa olsun.** Hiçbir şey odakta değilken de, bir alana yazılırken de duyulur.
- **`title` sistemin listesi içindir.** iOS, Command'ı basılı tutana ekranın kısayollarını listeler. `title` verilmezse
  listede bu kısayolun adı olmaz.
- **`enabled: false` onu kaldırır.** Tuşlar o zaman hiçbir şeye bağlı değildir, listede de görünmez.
- **Bir katmanın altında bekler.** Bir dialog, bir sheet ya da bir menü açıkken tuşları alır: 9. bölüm.

**Her klavyede başka bir tuşta duran bir işaret**, yazılan karakteriyle bağlanır. `?` İngilizce klavyede Shift ve `/`, Türkçe
klavyede Shift ve `*`'dır: `PantrixShortcut("/", shift: true)` orada başka bir tuş olurdu.

```swift
.onShortcut(PantrixShortcut(character: "?")) { hasHelp.toggle() }
```

- **Hiçbir şeyin almadığı yerde.** Odaktaki bir alan işareti yazar ve kısayol çalışmaz. Yazılanla gezilen bir liste gezilir;
  kendi `onKeyPress`'i `.handled` veren bir görünüm tuşu tek başına alır.
- **İçteki çalışır**, aynı karakteri taşıyan iki görünümden. Sistemin listesinde ikisi de yoktur.

## 4. Bir uygulamanın kısayolları {#the-shortcuts-of-an-app}

Birkaçtan çok kısayolu olan bir uygulama onları tek bir komut listesinde tutar. Palet listeyi gösterir, klavye onu
çalıştırır ve ikisi birbirinden ayrı düşemez:

```swift
struct OrdersRoot: View {
    @State private var isOpen = false

    private var commands: [PantrixCommand] {
        [
            PantrixCommand(
                key: "new_order",
                label: String(localized: "Yeni sipariş"),
                icon: .plus,
                shortcut: PantrixShortcut("n", command: true, shift: true)
            ),
            PantrixCommand(
                key: "search",
                label: String(localized: "Siparişlerde ara"),
                icon: .search,
                shortcut: PantrixShortcut("f", command: true)
            )
        ]
    }

    var body: some View {
        OrdersPage()
            .onShortcut(PantrixShortcut("k", command: true), title: String(localized: "Komutlar")) { isOpen = true }
            .commandShortcuts(commands) { run($0.key) }
            .pantrixCommandPalette(visible: $isOpen, commands: commands, tagKey: "app") { command in
                isOpen = false
                run(command.key)
            }
    }
}
```

- iOS'un listelediği `title`, komutun `label`'ıdır.
- `enabled: false` olan bir komut duyulmaz. Palet onu soluk listeler, oklar da atlar.
- Bir komutu seçmek paleti kapatmaz: kapatan `onRun`'dır.
- Palette oklar vurguyu taşır, Page Up ile Page Down beşer beşer gider, return komutu çalıştırır, Escape paleti kapatır.
  Odak bütün bu sürede arama alanındadır.

## 5. Tuşları göstermek {#showing-the-keys}

Kimsenin görmediği bir kısayol kullanılmaz. `written()` onu Apple'ın yazdığı gibi verir: Option, Shift, Command, sonra
tuş.

:::table
| Kısayol | `written()` |
| :--- | :--- |
| `PantrixShortcut("k", command: true)` | `⌘K` |
| `PantrixShortcut("k", command: true, shift: true, alt: true)` | `⌥⇧⌘K` |
| `PantrixShortcut(.return, command: true)` | `⌘↩` |
| `PantrixShortcut(.escape)` | `⎋` |
:::

`PantrixKeycaps` her tuşu bir kapakta çizer: bir kısayol listesi için `.medium`, bir satırın sonu ya da bir tooltip için
`.small`.

```swift
struct ShortcutList: View {
    @Environment(\.pantrixTheme) private var theme
    let commands: [PantrixCommand]

    var body: some View {
        VStack(alignment: .leading, spacing: theme.spacing.sm) {
            ForEach(commands) { command in
                if let shortcut = command.shortcut {
                    HStack(spacing: theme.spacing.md) {
                        PantrixText(command.label).frame(maxWidth: .infinity, alignment: .leading)
                        PantrixKeycaps(shortcut: shortcut)
                    }
                }
            }
        }
    }
}
```

Bir menünün satırı kısayolu metin olarak alır. Tuşları gösterir ve hiçbir şey bağlamaz: bağlamak `onShortcut`'un işidir.

```swift
PantrixMenuItem(
    String(localized: "Yeniden adlandır"),
    shortcut: PantrixShortcut("r", command: true, shift: true).written(),
    tagKey: "rename"
) {
    rename()
}
```

- VoiceOver kapakları tuş tuş değil tek bir metin olarak duyar, `⇧⌘K`. Paletin bir satırı kısayolunu değeri olarak
  söyler.
- Sheet olan bir menü, dik tutulan bir iPhone'daki gibi, kısayolları yazmaz.
- Kütüphane bir klavyenin bağlı olup olmadığını söylemez. iPhone'da bir kısayol listesini bir düğmenin arkasında tut.

## 6. Command'ın altındaki liste ve menü çubuğu {#the-list-under-command-and-the-menu-bar}

Command basılı tutulurken listeyi iOS kendisi çizer: `onShortcut` ve `commandShortcuts` ile bağlananlar,
`title`'larıyla. Uygulama bunun için bir şey çizmez.

`onShortcut` bir görünümündür, uygulamanın menülerinin değil. Bir iPad'in menü çubuğunda (iPadOS 26 ve sonrası) da
bulunacak bir komut, SwiftUI'ın kendi `commands`'ıyla sahneye yazılır:

```swift
@main
struct ShopApp: App {
    @State private var orders = OrderStore()

    var body: some Scene {
        WindowGroup {
            PantrixTheme { ShopRoot().environment(orders) }
        }
        .commands {
            CommandMenu(String(localized: "Siparişler")) {
                Button(String(localized: "Yenile")) { orders.refresh() }
                    .keyboardShortcut("r", modifiers: .command)
            }
        }
    }
}
```

Her kısayolu bu iki yerden birinde bağla. SwiftUI önce ekranın görünümlerine, sonra sahnenin komutlarına bakar; aynı
tuşlar ikisinde de varsa, görünüm ekrandayken menününkiler çalışmaz.

## 7. Tuşlar hangi bileşende {#which-component-has-the-keys}

Harfler, oklar ve return odakta olana gider. Mac'ten gelen birinin beklediğinden az şey odaktadır:

:::table
| Bileşen | Tuşları nasıl alır | Onlarla ne yapar |
| :--- | :--- | :--- |
| Bir metin alanı | Bir basışla, Tab ile ya da bir `@FocusState` ile | Harfleri alır. Tab sonraki alana geçer |
| Açık bir menü ya da bir seçim listesi | Açılınca | Yukarı, Aşağı, Home ve End satırları gezer, return ile boşluk seçer |
| Komut paleti | Açılınca: odak alanındadır | 4. bölüm |
| Bir takvim, saat seçici, ağaç, grafik, graf | İçine basınca ya da Tab ile | Oklar içinde gezer. Takvimde Page Up ile Page Down ay değiştirir |
| Bir `PantrixDataTable`'ın satırları, bir `PantrixCodeBlock`'un ya da `PantrixDiffView`'ün satırları, görünenden çoğu varken | Tab ile | Oklar onları kaydırır, Page Up ile Page Down görünen kadar, Home ile End ilk ve son satıra |
| `PantrixCodeEditor` | Bir basışla | Bir düzenleyicinin kendi kısayolları: 8. bölüm |
| Düğmeler, sekmeler, radyo grupları, segmentler; bir çubuğun, rayın ve yan menünün hedefleri | Yalnızca iOS'un Tam Klavye Erişimi ayarı açıkken | Boşluk basar. Oklar bir grubun içinde gezer, Home ile End ilkine ve sonuncusuna gider |
:::

- Bir grafik tuşları imlecin tıklamasıyla alır. Üstündeki bir parmak bir değeri gösterir ve odağı olduğu yerde bırakır.
- Kütüphane, klavyenin odağında olanın çevresine temanın `focusRing` renginde bir halka çizer. Tuşları bir basışla alan,
  halkasını ilk tuştan sonra gösterir.
- Yalnızca tek bir görünümün duyması gereken bir tuş `onShortcut`'un işi değildir. Onu `onKeyPress` duyar; basışın,
  başka bir tuş tutulmadan, o kısayol olup olmadığını `isPressed(by:)` söyler:

```swift
struct OrderRow: View {
    private static let archiveKeys = PantrixShortcut(.delete, command: true)

    @Environment(\.pantrixTheme) private var theme
    @FocusState private var isFocused: Bool
    let order: Order

    var body: some View {
        PantrixText(order.title)
            .focusable(interactions: .edit)
            .focused($isFocused)
            .focusEffectDisabled()
            .focusRing(
                isFocused,
                shape: theme.shapes.sm,
                color: theme.colors.focusRing,
                width: theme.platform.focusRingWidth
            )
            .onKeyPress(phases: .down) { press in
                guard Self.archiveKeys.isPressed(by: press) else { return .ignored }
                archive(order)
                return .handled
            }
    }
}
```

`onPaste(enabled:perform:)` bunu `⌘V` için yapar: [Pano](/docs/guides/clipboard) rehberindedir.

## 8. Yazılırken {#while-somebody-types}

- **Command'lı bir kısayol duyulur ve harfi yazılmaz.** `⌘S`, o anda yazılmakta olan notu kaydeder.
- **Önce alana sorulur.** iOS bir tuşu önce odaktaki metne, sonra uygulamanın kısayollarına verir. Her alanın kendi
  yaptığı hiç oraya ulaşmaz: `⌘C`, `⌘V`, `⌘X`, `⌘A`, `⌘Z` ve Option ile bir ok.
- **Tek başına bir harf metindir.** Alanı olan bir sayfada `PantrixShortcut("n")` bağlama.
- **`⌘↩` birkaç satırlık alanındır.** `PantrixTextArea` `onSubmit`'ini çalıştırır ya da formunu gönderir. Tek başına
  return orada yeni satırdır, tek satırlık bir alanda ise gönderir.
- **Kod düzenleyiciye her şeyden önce sorulur.** `PantrixCodeEditor` odaktayken `⌘F`, `⌘G`, `⌘/`, `⌘Z` ve öteki tuşları
  onundur. Uygulamanın `⌘F`'i, odak başka bir yere geçince yeniden çalışır.

## 9. Bir dialog'un altında {#under-a-dialog}

Bir dialog, sheet, modal, popover, menü ve komut paleti açılırken tuşları alır:

- Escape, kapatılabiliyorsa en üsttekini kapatır. `⌘.` de aynısını yapar; Escape tuşu olmayan bir iPad klavyesi içindir.
- Bir dialog'da return hiçbir şeye basmaz. Kütüphane onu ana düğmeye bağlamaz.
- Katman kapanınca tuşlar, önce kimdeyse ona döner.
- Katmanın içinde bağlanan bir kısayol, içeride bir şey odakta olsun olmasın, katman açıldığı andan itibaren duyulur.

Sayfanın kendi kısayolları bu sırada duyulmaz, çünkü tuşlar katmana gider: "Sipariş silinsin mi?" diye sorulan biri
sorunun arkasında yeni bir sipariş açmaz. Aynı tuşlar hem sayfada hem katmanda bağlanabilir; katmanınki çalışır. Bir
tooltip ve bir snackbar tuşları almaz, sayfanın kısayolları onların altında çalışır.

SwiftUI'ın kendi `sheet`'i ve `fullScreenCover`'ı açık olduklarını kütüphaneye söylemez. Gösterdikleri bir
`PantrixModalLayer`'ın içine konur, sayfa da bir modalın altında olduğunu o zaman bilir: [Bir ekranın üstünde açılanlar](/docs/guides/modal), 5.
bölüm.

## 10. Aynı kısayol iki kez {#the-same-shortcut-twice}

İç içe iki görünümde aynı kısayol varsa dıştaki çalışır. İçteki hiç bağlanmaz. Temanın tanılaması açıkken bu, tuşları ve
otomasyon etiketiyle `PantrixCheck.shadowedShortcut` olarak bildirilir:

```swift
#if DEBUG
let findings = PantrixFindings()

struct CheckedApp: View {
    var body: some View { PantrixTheme(diagnostics: findings) { ShopRoot() } }
}
#endif
```

Yan yana duran iki görünüm bildirilmez. SwiftUI önce bulduğunu çalıştırır. Bulguların nerede okunduğu
[Çalışma anı tanılaması](/docs/guides/diagnostics) rehberindedir.

## 11. Tuzaklar {#pitfalls}

- **Sistemin kendine ayırdığı tuşlar.** `⌘H`, `⌘Tab`, `⌘Boşluk` ve Küre tuşunun kısayolları bir uygulamaya hiç ulaşmaz.
- **Control yok.** `PantrixShortcut`'ta Command, Shift ve Option vardır; Control tutulurken `isPressed(by:)` false'tur.
- **Başka klavye düzenlerinde işaretler.** SwiftUI bir tuşu ABD klavyesindeki yeriyle adlandırır. İşaretin başka yerde
  olduğu bir düzende iOS kısayolu başka bir tuşa taşır; sağdan sola yazılan bir dilde `⌘[` ile `⌘]`'ın yerini
  değiştirir. `written()` ve kapaklar kısayolu verildiği gibi gösterir. Harfler ve rakamlar bundan etkilenmez.
- **Tek yolu kısayol olan bir iş.** Çoğu iPhone hiç klavye görmez. Bir kısayolun yaptığının ekranda bir kontrolü de
  olmalıdır.
- **Sayfada Escape.** Bir tooltip ve kendiliğinden çıktığını `pantrixTransient` ile söyleyen her şey de Escape'i
  kullanır. Onu bunların çevresinde bağlayan bir sayfa tuşu onlardan alır. Escape'in ayrıntısını ve sheet'ini kapattığı
  liste ve ayrıntı ya da destek paneli scaffold'unun çevresinde bağlayan da öyle.

## 12. Sınamak {#testing}

Tuşlara XCUITest basar. Ne olduğunu sayfanın kendi sözleri söyler:

```swift
import XCTest

@MainActor
final class ShortcutUITests: XCTestCase {
    func testCommandKOpensTheCommands() {
        let app = XCUIApplication()
        app.launch()
        app.typeKey("k", modifierFlags: .command)
        let palette = app.descendants(matching: .any)["CommandPalette_app"]
        XCTAssertTrue(palette.waitForExistence(timeout: 5))
        app.typeText("ara")
        app.typeText("\n")
        XCTAssertTrue(palette.waitForNonExistence(timeout: 5))
    }
}
```

- XCUITest Escape'i iletmez. Bir katmanı `app.typeKey(".", modifierFlags: .command)` ile kapat.
- Test oturumu her tuştan önce klavyeyi cihazdan çıkarır, iOS da o zaman odağı yalnızca metin alanlarına verir. Bir
  takvimde, grafikte ya da ağaçta oklar, Mac'in klavyesi bağlı bir simülatörde elle denenir.
- Ne yazıldığı bir birim testidir: `PantrixShortcut("k", command: true).written() == "⌘K"`.
- Her sayfada bir kez Command'ı basılı tut. Liste, `title`'ı olmayan ya da yanlış olan kısayolları gösterir.

## 13. Bunu ne tutuyor {#verification}

:::table
| Ne | Nerede |
| :--- | :--- |
| Bir kısayolun ve adı olan her tuşun nasıl yazıldığı | `ShortcutTests` |
| Kapakların tek bir metin olarak duyulduğu ve hepsinin aynı yükseklikte olduğu | `ElementTests` |
| İkisinden içtekinin bildirildiği | `DiagnosticsTests` |
| Hiçbir şey odakta değilken `⌘K` paleti açar, oklar ve return bir komutu çalıştırır | `KeyTests` (`UITests`) |
| `⌘.` bir dialog'u, bir sheet'i ve bir menüyü kapatır | `KeyTests` (`UITests`) |
| Bir dialog'daki kısayol, sayfanın aynı tuşlardaki kısayoluna rağmen duyulur | `KeyTests` (`UITests`) |
| Düzenleyicinin kendi kısayolları ve Tab'ın alanları gezmesi | `KeyTests` (`UITests`) |
| Bir menünün ve bir seçim listesinin satırları baştan sona dönerek gezilir | `OverlayLogicTests` |
:::

Tam Klavye Erişimi kütüphaneyle denenmedi, iOS'un Command'ın altında gösterdiği listeyi okuyan bir test de yok.

Demo'nun "Klavye kısayolları" sayfasında yazılırken de duyulan bir kısayol, Command Palette sayfasında kısayolları bağlı
bir liste ("Komutların kendi kısayolları"), Keycaps sayfasında kapaklar vardır. `⌘K` demo'nun her yerinden bütün
sayfaların listesini açar.
