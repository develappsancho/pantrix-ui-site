---
title: Pantrix'i bir asistana öğretmek
description: Bu rehber, bir kodlama asistanına (Claude, Copilot, Cursor ve benzerleri) bu kütüphaneyi öğreten belgeleri anlatır: nelerdir, nasıl yazılırlar, asistana nasıl verilirler. Kütüphanenin kendi kaynağından yazılırlar; bu yüzden uygulamanın aldığı sürüm için neyin doğru olduğunu söylerler.
---

## 1. Sorun {#problem}

Kütüphaneyi okumamış bir asistan tahmin eder:

- **SwiftUI'ın kendi görünümlerine döner.** `Button` ve `TextField` yazar; bunlar temayı bilmez, otomasyon etiketleri de
  yoktur.
- **Parametre uydurur.** Etiketi olmayan bir parametreye `label:` yazar ya da iki parametrenin yerini karıştırır. Swift
  çağrıyı reddeder, asistan bir sonraki tahminini dener.
- **Kütüphaneleri birbirine karıştırır.** Pantrix UI'ın Compose Multiplatform kütüphanesinde de aynı adlar vardır. Onu
  bilen bir asistan Swift'te `onClick` ve `modifier` yazar.
- **Kuralları bilmez.** Etiketin `tagKey`'den geldiğini, ölçünün temadan geldiğini, ekranın pencereye göre yerleştiğini
  hiçbir derleyici söylemez.

Elle yazılan bir metin bunların bir kısmını çözer, ta ki bir parametrenin adı değişene kadar. Bu belgeler her seferinde
kaynaktan yeniden yazılır; biri doğru olmayan bir şey söylediğinde bir test derlemeyi durdurur.

:::sketch ai
:::

## 2. Neler yazılır {#what-is-written}

:::table
| Dosya | Nedir | Ne içindir |
| :--- | :--- | :--- |
| `llms.txt` | Dizin, [llmstxt.org](https://llmstxt.org) biçiminde: modüller, en küçük uygulama, kurallar, her sayfa, rehber ve modül için bir satır | Asistanın ilk okuduğu |
| `pages/<key>.md` | Demonun bir sayfası: bileşenin ne işe yaradığı, özellikleri, import'larıyla örnekleri, API'si | Bir ekranın istediği tek bileşen |
| `api/<module>.md` | Bir modülün bütün açık API'si | Bir bildirime bakmak |
| `guides/<key>.md` | Bunun gibi bir rehber: uygulamanın bir bölümünün nasıl yapıldığı | Tarihler, dosyalar, testler, pencereler |
| `llms-full.txt` | Hepsi tek dosyada, bağlantısız | Bir belge dizini ya da bütününü okuyan bir model |
| `pantrix-ui-ios.json` | Veri olarak kütüphane: sayfalar, örnekler, bileşenler, bildirimler, parametreler | Araçlar ve siteler |
| `pantrix-ui-ios.schema.json` | O dosyanın JSON Schema'sı | Dosyayı okuyan bir araç |
| `skills/pantrix-ui-ios/` | Beceri: kurallar, SwiftUI'ın adlarının Pantrix'teki karşılıkları, ekran yazmanın ve gözden geçirmenin adımları, kütüphanenin her bölümü için bir başvuru | Beceri alabilen bir asistan |
| `CHANGELOG.md` | Her sürümde neyin değiştiği | Yeni bir sürüme geçmek |
| `tr/…` | Sayfalar, API, rehberler, veri ve değişiklik günlüğü, Türkçe | Türkçe okumak |
| `files.txt` | Her dosyanın yolu | Dosyaları kopyalayan bir program |
:::

## 3. Yazdırmak {#writing-them}

Belgeleri `ai` klasöründeki paket yazar. Foundation dışında hiçbir şeye bağlı değildir, bu yüzden saniyeler içinde
derlenir. Yanında durduğu kaynağı, yani uygulamanın zaten indirdiği kopyayı okur.

Uygulama bir Swift paketiyse:

```bash
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents write build/pantrix
```

Uygulama Xcode'daysa kopya, projenin derived data klasöründe `SourcePackages/checkouts/` altındadır. Yerini Xcode
gösterir: paketin bir dosyasını aç, sonra **File → Show in Finder** de.

Kütüphanenin kendi deposunda tek komut belgeleri `ai/generated` klasörüne yazar; git bu klasörü görmezden gelir:

```bash
./pantrix ai
```

Belgeleri sunan bir site kendi adresini verir, `llms.txt`'teki bağlantılar o zaman tam adresle yazılır:

```bash
swift run --package-path ai pantrix-documents write public --address https://example.com/pantrix-ui-ios
```

Yeniden yazdırmak değişeni yeniler, artık yazılmayanı siler. Klasördeki başka dosyalara dokunmaz.

## 4. Asistana vermek {#giving-them-to-an-assistant}

### Beceri

En kısa yol beceridir: asistanın, işi gerektirdiğinde okuduğu bir klasör. Komut onu, asistanının becerilerini okuduğu
klasöre yazar. Claude Code için bu, projede `.claude/skills`, bütün projelerin için `~/.claude/skills` klasörüdür:

```bash
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents skill .claude/skills
```

Klasörü git'e ekle, uygulamada çalışan herkes beceriyi almış olur. Uygulama kütüphanenin yeni bir sürümüne geçince
yeniden yazdır.

### Belgeler

Beceri almayan bir asistana belgelerin yeri, işe başlarken okuduğu dosyada söylenir (`AGENTS.md`, `CLAUDE.md` ya da
kendi ayarları):

```text
Bu uygulama Pantrix UI iOS ile yazılıyor. Belgeleri build/pantrix klasöründe: önce llms.txt'yi oku,
sonra bir bileşeni çağırmadan önce onun pages/<key>.md dosyasını oku.
```

Yeri dar olan bir asistana hepsini değil, tek bir sayfayı ver: `pages/date-picker.md`.

### MCP sunucusu

[Model Context Protocol](https://modelcontextprotocol.io) konuşan bir asistan dosya okumaz, gerekeni sorar: toast hangi
bileşen, parametreleri neler, derlenen bir örneği nasıl. Sunucu `ai/mcp` klasöründe kendi başına bir pakettir, protokolün
Swift SDK'sıyla yazılmıştır ve bir uygulama onu hiç bağlamaz. Bir kez derle; ilk seferi birkaç dakika sürer:

```bash
swift build -c release --package-path .build/checkouts/pantrix-ui-ios/ai/mcp
```

Sonra asistana yerini söyle. Claude Code için:

```bash
claude mcp add pantrix-ui-ios -- "$PWD/.build/checkouts/pantrix-ui-ios/ai/mcp/.build/release/pantrix-mcp"
```

Ötekilerin çoğu, içinde yolun tamamı yazan şu biçimde bir dosya okur:

```json
{
  "mcpServers": {
    "pantrix-ui-ios": {
      "command": "<checkout>/ai/mcp/.build/release/pantrix-mcp"
    }
  }
}
```

:::table
| Araç | Neyi cevaplar |
| :--- | :--- |
| `search_components` | Bir ihtiyacın hangi bileşeni istediğini, İngilizce ya da Türkçe, SwiftUI'daki adıyla da |
| `get_component`, `get_component_metadata` | Bir bileşenin örnekleriyle sayfasını; parametrelerini veri olarak |
| `search_api`, `get_api` | Herhangi bir bildirimi bir sözüyle; birinin tamamını |
| `search_icons` | İkonları gösterdikleri şeyle |
| `search_documentation`, `get_documentation_page` | Sayfaları, rehberleri ve becerinin başvurularını |
| `list_examples`, `get_example` | Bir bileşenin örneklerini; birinin kodunu import'larıyla |
| `get_rules`, `get_changelog` | Beceriyi; bir sürümde neyin değiştiğini |
:::

Üç de istemi vardır: bileşen bulmak, ekran kurmak ve test yazmak için. Belgeleri kaynak olarak da verir,
`pantrix://documents/date-picker`.

Sunucu, içinde derlendiği kopyayı okur; uygulama yeni bir sürüme geçince yeniden derle. `--library <checkout>` ona başka
bir kopyayı okutur. Mac'inde, standart girdi ve çıktı üzerinden çalışır, hiçbir yere bir şey göndermez.

## 5. Asistana kalan iş {#what-the-assistant-still-has-to-do}

- **Derlemek.** Belgeler her parametrenin adını söyler, son söz derleyicinindir. Asistandan her ekrandan sonra
  derlemesini iste.
- **Lint'i çalıştırmak.** `pantrix-lint`, `tagKey`'i olmayan bir kontrolü, kendini söylemeyen bir görseli ve sabit bir
  yönü bulur: nasıl çalıştırıldığını [lint rehberi](/docs/guides/lint) anlatır.
- **Test etmek.** Test teması ve etiketler [test rehberindedir](/docs/guides/testing).

## 6. Hangi metin nereden gelir {#where-each-text-comes-from}

:::table
| Belgelerin söylediği | Yazıldığı yer |
| :--- | :--- |
| Bir bildirimin ne yaptığı ve her parametresi | `Sources`'ta, bildirimin üstündeki belge yorumu |
| Bunların Türkçesi | `Demo/PantrixDemo/tr.lproj/api.<Page>.md` |
| Bir sayfanın özeti, özellikleri ve örnekleri | Sayfanın `Demo/PantrixDemo/Samples`'taki dosyası; örneklerini demo derler ve çizer |
| Bir bileşenin bilindiği öteki adlar | `ai/keywords.txt` |
| Kurallar ve becerinin başvuruları | `ai/skills/pantrix-ui-ios` |
| Rehberler | `docs/guides` |
:::

Yani bir belgedeki yanlış, belgede değil, yazıldığı yerde düzeltilir.

## 7. Bunları ne tutuyor {#verification}

- **Her açık ad oradadır;** belgesi, dosyası ve Türkçesiyle: `ai/Tests` klasöründeki `DocumentsTests` ve
  `ApiTurkishTests`. `ai/keywords.txt`'te satırı olmayan bir bileşen yazdırmayı durdurur.
- **Veri, şemasının söylediği gibidir;** `llms.txt`'in her bağlantısı bir belgeye gider.
- **Beceri ve rehberler kütüphaneye karşı okunur;** bunu `./pantrix docs` yapar: kodlarında `Pantrix` ile başlayan her
  ad, her üye ve bir çağrının her argümanı, sırasıyla, kütüphanede olmalıdır. Bir rehberin iki dilinde aynı başlıklar,
  tablolar, listeler ve kod vardır.
- **Sunucu aynı belgelerden cevap verir.** `ai/mcp/Tests` klasöründeki `ServerTests` ona bir asistan gibi sorar.
- **Örnekler derlenir;** çünkü demonun kendi örnekleridir.
