---
title: Çalışma anı tanılaması
description: Bu rehber yalnızca çalışan bir ekranın gösterdiği kusurları anlatır: okunmayan bir renk, adı olmayan bir kontrol, iki görünümde aynı etiket. Tanılaması açık bir temanın neyi aradığını, bir uygulamanın onu yalnızca hata ayıklama derlemesinde nasıl açtığını, bir bulgunun nasıl okunup düzeltildiğini ve bir testin onlarla ne yaptığını söyler.
---

## 1. Sorun {#problem}

Bazı yanlışlar kaynağın hiçbir satırında yoktur, hiçbir resim de onları göstermez:

- Bir markanın rengi bir sunucudan ya da kişinin kendi seçiminden gelir. Derleyici bir `Color` görür. Üstünde beyazın
  okunup okunmadığı ancak çizilince belli olur.
- Bir ikon düğmesinin adı bir değişkendir ve bugün boştur. Ekran doğru görünür, VoiceOver ise orada hiçbir şey söylemez.
- Bir listenin satırı ve açtığı sayfa aynı etiketi kullanır. İkisi de tek başına doğrudur. Birlikte ekrandayken bir test
  iki tane bulur.
- Bir ekran ve içindeki bir alan aynı klavye kısayolunu dinler. Dıştaki çalışır; içtekinin hiç çalışmadığını kimse fark
  etmez.
- Uygulama Almanca açılır, ama kütüphanenin Almanca sözleri yoktur. "Close" ve "Clear" İngilizce kalır.

Bir lint aracı kaynağı okur, değerleri bilmez. Ekrana bakan biri de bir adı, bir etiketi ya da basılan alanı görmez.

:::sketch diagnostics
:::

## 2. Kütüphanenin verdiği {#what-the-library-gives}

:::table
| Ad | Ne yapar |
| :--- | :--- |
| `PantrixTheme(diagnostics:)` | Temanın içindeki her şey için denetimleri açar ve bulduklarını kimin aldığını söyler |
| `.off` | Hiçbir şey aramaz. Aksi söylenmeyen bir tema böyledir |
| `.log` | Her bulguyu sistemin günlüğüne yazar |
| `PantrixFindings` | Bulguları ekrandaki bir liste ya da bir test için saklar. `PantrixFindings(then: .log)` onları günlüğe de yazar |
| `PantrixDiagnosticsInspector` | Uygulamanın üstünde, bulguların sayısını gösteren bir düğme ve onların listesi |
| `checkName(_:name:)`, `checkContrast(_:pairs:)`, `checkTouchTarget(min:beyond:)`, `checkGraphCycles(_:cycles:)` | Uygulamanın kendi görünümünü denetimlere katar |
| `contrastRatio(of:on:)` | İki rengin birbirinden ne kadar ayrı durduğu, WCAG 2.2'nin ölçtüğü gibi |
:::

Denetimler bileşenlerin kendi içindedir. Bir düğme çizildiği iki rengi bilir; bir resimden hiçbir şeyin tahmin edilmesi
gerekmez.

## 3. Hata ayıklama derlemesinde açmak {#turning-them-on-in-a-debug-build}

Kütüphane ne tür bir derlemede olduğunu bilmez. Onu uygulama söyler:

```swift
struct ShopTheme<Content: View>: View {
    @State private var findings = PantrixFindings(then: .log)
    @ViewBuilder let content: Content

    var body: some View {
        #if DEBUG
            PantrixTheme(diagnostics: findings) {
                PantrixDiagnosticsInspector(findings: findings, tagKey: "app") { content }
            }
        #else
            PantrixTheme { content }
        #endif
    }
}
```

- **Tek nesne, saklanan.** `PantrixFindings` bir kez yapılır: buradaki gibi bir `@State`'te ya da uygulamanın
  kendisinde.
- **İçteki bir tema**, kendisine ayrı bir `diagnostics` verilmedikçe dıştakinin bildirdiği yere bildirir.
- **`if` değil, `#if`.** Bir `if`'le gelip giden bir inspector, içeriğine görünüm ağacında başka bir yer verir; içinde
  yazılan ve kaydırılan her şey baştan başlar. Uygulamanın ayarlarındaki bir anahtar için inspector yerinde kalır,
  temaya `isOn ? findings : nil` verilir. Bulgu yokken inspector hiçbir şey göstermez; bu yüzden kapatılınca `clear()`
  çağır.

## 4. Yedi denetim {#the-seven-checks}

:::table
| `PantrixCheck` | Neyi bulur | Ne kadar sonra bildirilir | Nasıl düzelir |
| :--- | :--- | :--- | :--- |
| `lowContrast` | 4,5'e 1'in altında bir metin. 3'e 1'in altında büyük bir metin, bir işaret ya da bir kontrolü belli eden bir kenar | Hemen | Birbirinden daha ayrı renkler |
| `missingName` | Adı boş olan ya da yalnızca boşluktan oluşan bir kontrol ya da resim | 1,5 sn | Uygulamanın dilinde, ne olduğunu ya da ne yaptığını söyleyen bir ad |
| `smallTouchTarget` | Eni ya da boyu 44 puntodan az bir yerde basılan bir kontrol | 0,5 sn | Yanındakilerle arasında daha çok yer |
| `duplicateTestTag` | Bir pencerenin iki görünümünde aynı otomasyon etiketi | 1,5 sn | Her birine kendi `tagKey`'i ya da kendi `PantrixTestScope`'u |
| `noStringsForLanguage` | Dili İngilizce olmayan, sözleri ise İngilizce olan bir tema | Hemen | O dilin sözleriyle `PantrixTheme(strings:)` |
| `shadowedShortcut` | Çevresindeki bir görünümde de olan bir kısayol | Hemen | Birine başka bir tuş, ya da dıştakini kapatmak |
| `graphCycle` | Bağları döngüye giren bir grafik | Hemen | Bağı çıkarmak ya da yönünü çevirmek |
:::

- **Bir bulgu sürmelidir.** Giden sayfa ile gelen sayfa bir an yan yana durur; açılan bir ekran içindekini bir an
  sıkıştırır. Süresi dolmadan biten bir şey bildirilmez.
- **Her şey, sürdüğü sürece bir kez bildirilir.** Aynı iki renkte on düğme tek bir bulgudur. Gidip geri gelirse yeniden
  bildirilir.
- **Temanın kendi renkleri de ölçülür:** 34 çift. Altı rolün her birinde bunlar, dolgusunun üstündeki içeriği, kabının
  üstündeki içeriği ve `background` ile `surface`'in üstünde rolün kendisidir. Üç metin rengi, güçlü kenar ve odak
  halkası da iki zeminde birden ölçülür.
- **`nil` eksik bir ad değildir.** `accessibilityLabel: nil`, resmin süs olduğunu söyler. Boş bir metin hiçbir şey
  söylemez. Ne etiketi ne de `accessibilityLabel`'ı olan bir alan, bir onay kutusu ya da bir seçim kutusu bulunur.
- **Bir düğme seyrek olarak küçük kalır.** Pantrix'in düğmeleri, onay kutuları ve anahtarları her yerde 44 puntolarını
  korur, yer darsa yanlarındakinin üstüne taşar. Bulunanlar, küçük çizilip kenarının dışından da basılan kontrollerdir:
  `gap`'i 4 puntoya indirilmiş bir durum çubuğunun öğeleri gibi.

## 5. Bir bulguyu okumak {#reading-a-finding}

Bir bulgu bir `PantrixFinding`'dir. Soluk bir sarının üstüne beyaz yazan bir preset için şunları tutar:

:::table
| Alan | Burada |
| :--- | :--- |
| `check` | `lowContrast` |
| `component`, `testTag`, `screen` | `nil`: bulunan temadır. Bir bileşende onun adı, etiketi ve `PantrixTestScope`'u |
| `message` | The primary.onColor on primary.color of the theme reads at 1.29:1, under the 4.50:1 text needs. Choose colours further apart. |
| `values` | `ratio` 1.29, `needed` 4.50, `foreground` #FFFFFF, `background` #FFE082 |
:::

İleti neyin yanlış olduğunu ve ne yapılacağını söyler; her uygulamada İngilizcedir, çünkü onu geliştirici okur. `values`
aynı sayıları bir araç için tutar. İçlerindeki bir `ground`, dolgunun altındakini gösterdiğini ve temanın hangi
zemininde ölçüldüğünü söyler.

**Günlükte** bulgular, `com.pantrixui` alt sisteminin uyarılarıdır. Bunu Xcode'un konsolundaki ya da Konsol
uygulamasındaki süzgece yaz, ya da simülatörü bir uçbirimden izle:

```bash
xcrun simctl spawn booted log stream --predicate 'subsystem == "com.pantrixui"'
```

**Ekranda** inspector, bitiş kenarının alt köşesinde ya da `alignment`'ının dediği yerde, bulguların sayısını `danger`
renginde bir düğmeyle gösterir. Basınca liste açılır. Bir bulguyu seçmek listeyi kapatır ve ekrana bir sonraki basışa
kadar bileşenini çerçeveler. Bileşeni gitmiş bir bulgu ekranda olmadığını söyler. "Temizle" listeyi boşaltır; hâlâ süren
bir şey yeniden bildirilmez.

## 6. Bir bulguyu geçmek {#letting-a-finding-off}

Bir istisna listesi yoktur. Bulguların çoğu düzeltilir. Bilerek öyle bırakılan biri için iki yol vardır; ikisinin de
yanında nedenini söyleyen bir satır durur:

```swift
// Eski markanın bir resmi, renkleriyle birlikte. Kimsenin okuması gerekmez.
PantrixTheme(diagnostics: .off) { OldBrandPoster() }
```

Bu, o bölümde bütün denetimleri kapatır; bölümü küçük tut. İçteki bir tema temel yazıyı kendi `label`'ıyla yeniden
başlatır: başka bir rolle yazılan bir bölüm rolünü bir kez daha verir.

Öteki yol, bilinen ve kalacak bir bulgu içindir: kalan her bulguyu ileten bir sınıf.

```swift
final class WithoutKnownFindings: PantrixDiagnostics {
    private let next: any PantrixDiagnostics

    init(then next: any PantrixDiagnostics) { self.next = next }

    func report(_ finding: PantrixFinding) {
        // Bu grafiği kişiler kendileri çizer, içindeki bir döngü de onlarındır.
        if finding.check == .graphCycle, finding.testTag == "Graph_teams" { return }
        next.report(finding)
    }
}
```

`PantrixFindings(then: WithoutKnownFindings(then: .log))` bulguyu inspector'da tutar, günlüğe yazmaz. Tersine, sınıf
temaya, bulgular da onun ardına verilirse o bulgu ikisinde de yoktur. Inspector ötekilerin yerini yine gösterir.

## 7. Uygulamanın kendi görünümü {#a-view-of-the-app-s-own}

Bir görünüm yalnızca kendisinin bildiğini söyler, adını ve renklerini:

```swift
struct Swatch: View {
    let name: String
    let fill: Color
    let ink: Color
    let tagKey: String
    @Environment(\.pantrixTestScope) private var screen

    var body: some View {
        PantrixText(name, color: ink)
            .padding(12)
            .background(fill)
            .checkName("Swatch", name: name)
            .checkContrast("Swatch") { [PantrixContrastPair("name", ink, on: fill, need: .text)] }
            .pantrixTestTag(pantrixTestTagOf("Swatch", tagKey: tagKey, scope: screen))
    }
}
```

- **Etiket en sona gelir.** Bir denetim etiketi çevresinden okur. Denetimlerden önce yazılan bir etiket, bulduklarında
  yer almaz.
- **Renkler yalnızca tanılama açıkken sorulur,** değiştiklerinde yeniden. Kullanılamayan bir görünüm boş bir liste
  verir: kimseden onu okuması beklenmez.
- **Küçük bir kontrol** kenarlarının ne kadar dışından basıldığını söyler:
  `.checkTouchTarget(min: theme.platform.minTouchTarget, beyond: CGSize(width: 2, height: 10))`. Bu, basışın kendisinde
  bir şey değiştirmez. `.minTouchTarget(_:)` ise kontrole o yeri verir; o zaman denetlenecek bir şey kalmaz.
- **Altını gösteren bir renk** temanın `background`'ında ve `surface`'inde ölçülür, kötü olanı bildirilir. İçindekilere
  bir renk veren bir dolgunun üstünde, örneğin dolgulu bir `PantrixCard`'da, ölçülmez: altında ne olduğu bilinmez.
  `\.pantrixContentColor`'ı veren, uygulamanın kendi kabı, dolgusunu da `.environment(\.pantrixGround, fill)` ile
  söyler.

## 8. Denetimlerin görmedikleri {#what-the-checks-do-not-see}

- **Pantrix'in olmayan.** SwiftUI'ın kendi `Button`'ı ve `Text`'i, bir de `.accessibilityIdentifier` ile konan bir
  etiket. Ekranın bütünü için Xcode'un Accessibility Inspector'ı ve bir UI testinde `performAccessibilityAudit()`
  vardır.
- **Ekranda olmayan.** Koyu tema, başka bir dil, bir alanın hatası. Her birinin bir kez gösterilmesi gerekir.
- **Bir resmin ya da bir renk geçişinin üstündeki sözler.** Altlarında tek bir renk yoktur.
- **Kapalıyken etiketler.** `testTagPolicy: .off` ile hiçbir görünüm etiket taşımaz, iki etiket de aynı olamaz.

Düzey yoktur. Her bulgunun bir türü vardır; hangisinin bir sürümü durduracağına uygulama karar verir.

## 9. Bir sürüm derlemesine bedeli {#what-a-release-build-costs}

`diagnostics` verilmeyen bir tema hiçbir şey aramaz. Denetimler görünümlerde, temayı okuyup duran düzenleyiciler olarak
kalır: hiçbir renk sorulmaz, hiçbir çerçeve ölçülmez, hiçbir görev başlamaz, hiçbir şey yazılmaz. `#if`'in dışarıda
bıraktığı inspector'dır.

Tanılama açıkken etiketli her görünüm çerçevesini söyler, her denetim de değerleri değiştikçe yeniden bakar. Bir ekranın
hızını tanılama kapalıyken ölç.

## 10. Sınamak {#testing}

`PantrixTesting`'in `settled()`'ı en yavaş denetimin istediği kadar bekler ve bulunanları verir. Bir ekranın testinin
sonundaki tek bir satır onu yedisine de uydurur:

```swift
@Test(arguments: [false, true]) @MainActor func `nothing is wrong with the checkout`(dark: Bool) async throws {
    let findings = PantrixFindings()
    let screen = try await HostedView {
        PantrixTestTheme(dark: dark, findings: findings) { PantrixTheme(preset: ShopBrand()) { CheckoutScreen() } }
    }
    #expect(await findings.settled().isEmpty)
    withExtendedLifetime(screen) {}
}
```

- **Marka içeridedir.** `PantrixTestTheme` Pantrix'in kendi renkleriyledir. İçindeki preset, açık ve koyu temada
  uygulamanınkileri getirir ve aynı yere bildirir.
- **`HostedView`**, kütüphanenin testlerinden kopyalanan bir dosyadır: [test rehberi](/docs/guides/testing).
- **İki rengin bir ekrana ihtiyacı yoktur:**
  `#expect(contrastRatio(of: ink, on: fill) >= PantrixContrastNeed.text.ratio)`.
- **Bir UI testinde** cevap inspector'ın düğmesidir. Etiketi inspector'ın anahtarından yapılır ve düğme yalnızca bir şey
  bulununca oradadır:

```swift
let app = XCUIApplication()
app.launch()
XCTAssertFalse(app.buttons["Button_app_findings"].waitForExistence(timeout: 2), "tanılama bir şey buldu")
```

## 11. Tuzaklar {#pitfalls}

- **Ekran açılır açılmaz `findings.all` boştur.** Denetimlerin süreye ihtiyacı vardır. `settled()` kullan.
- **Aynı anahtarlı iki inspector** ya da aynı ekranı iki kez gösteren bir önizleme sayfası, kendisi yinelenen bir
  etikettir. Her birine kendi `tagKey`'ini ver.
- **Kendi bulguları olan içteki bir tema** onları kendine saklar. Uygulamanın inspector'ı da ekranın bütününü sınayan
  bir test de onları duymaz.
- **Temizlenmiş bir liste temiz bir ekran değildir.** Süren bir şey bir kez bildirilir. Gidip gitmediğini görmek için
  ekranı yeniden aç.
- **Uygulamanın kökündeki bir kısayol** her ekranda aynısını gölgede bırakır. Tek başına sınanan bir ekran bunu
  göstermez.

## 12. Bunu ne tutuyor {#verification}

- `DiagnosticsTests`: denetimlerin her biri, neyin bulgu olmadığı, kapalıyken hiçbir şeyin ölçülmediği ve bir bulgunun
  nerede durduğu. `TestingTests`: `settled()`.
- `OverlayTests`: inspector bulunanları listeler ve temizler. `ScreenshotTests`: resmi, açık ve koyu.
- Bileşenlerin çoğunun, `findings.settled()` ile biten bir testi vardır. Düğmelerde, seçim kontrollerinde ve alanlarda
  bu test açık temada da koyu temada da koşar.
- Demo'nun "Tanılama" ve "Diagnostics Inspector" sayfaları, her örnekte bir kusurla, ve onların akışları. Demo
  tanılaması açık çalışır; "Ayarlar"dan kapatılır.
