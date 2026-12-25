---
title: Yapay zekâ asistanları için
description: Pantrix UI iOS, kodlama asistanları için kendi belgelerini kaynaklarından yazar: bir MCP sunucusu, bir beceri, llms.txt ve bütün kütüphane JSON olarak. Bir asistana bu kütüphanenin Swift'i söylenir, asla bir başkasının Kotlin'i değil.
section: Başlarken
---

## Bir asistana verilenler {#documents}

:::table Belgeler
- `{{site}}/mcp/ios`: Bu sitenin HTTP üzerinden sunduğu MCP sunucusu: bir asistana yalnızca adresi verilir
- `pantrix-mcp`: Paketin kendi sunucusu: uygulamanızdaki sürüm için, aynı yanıtları Mac'inizde veren bir program
- `pantrix-ui-ios` becerisi: Kütüphaneyle yazılan kodun uyduğu kurallar, SwiftUI'ın adları ve Pantrix'inkiler, parçaların birbirine nasıl oturduğu
- `llms.txt`, `llms-full.txt`: Belgelerin dizini ve hepsi tek bir dosyada, `{{site}}/ios` altında
- `pantrix-ui-ios.json`: Veri olarak kütüphane: her bileşen, parametreleri, örnekleri ve etiketleri
:::

## Kurmak {#setup}

:::steps
## Sunucuyu asistana ver {#server toc="Sunucu"}

Sunucu `{{site}}/mcp/ios` adresinde yanıt verir; asistana adresinden başka bir şey gerekmez.

:::tabs
### Claude Code

```bash
claude mcp add -t http --scope project pantrix-ui-ios {{site}}/mcp/ios
```

### .mcp.json

```json .mcp.json
{
  "mcpServers": {
    "pantrix-ui-ios": {
      "type": "http",
      "url": "{{site}}/mcp/ios"
    }
  }
}
```
:::

`--scope project` ile sunucu, projenin `.mcp.json` dosyasına yazılır; ekip onu git'ten alır.

## Beceriyi kur {#skill toc="Beceri" optional}

Beceri ne yapılacağını, sunucu kütüphanenin bugün ne olduğunu söyler. En iyisi ikisi birliktedir. Beceri, [kütüphanenin sürümüne](https://github.com/develappsancho/pantrix-ui-ios/releases/tag/1.0.0) ekli belgeler zip'inin içindedir ve oradan projeye çıkar:

```bash
curl -fLO https://github.com/develappsancho/pantrix-ui-ios/releases/download/1.0.0/pantrix-ui-ios-documents-1.0.0.zip
unzip pantrix-ui-ios-documents-1.0.0.zip 'skills/*' -d .claude
```

## Ya da paketin kendi sunucusunu çalıştır {#mac toc="Mac'inizde" optional}

Paket aynı belgeleri uygulamanızda zaten duran kopyasından da yazar; böylece aldığı sürüm için neyin doğru olduğunu söylerler. Swift paketi olan bir uygulamada kopya `.build/checkouts/pantrix-ui-ios`'tur. Bir Xcode projesinde tek bir komut onu projenin klasörüne koyar; aşağıda `.build/checkouts`'un yerini `SourcePackages/checkouts` alır:

```bash
xcodebuild -resolvePackageDependencies -project Orders.xcodeproj -clonedSourcePackagesDirPath SourcePackages
```

Sunucu bir kez derlenir, ilk seferinde birkaç dakika sürer. Standart girdi ve çıktı üzerinden çalışır ve hiçbir yere bir şey göndermez; uygulama yeni bir sürüme geçince onu yeniden derleyin.

```bash
swift build -c release --package-path .build/checkouts/pantrix-ui-ios/ai/mcp
claude mcp add pantrix-ui-ios -- "$PWD/.build/checkouts/pantrix-ui-ios/ai/mcp/.build/release/pantrix-mcp"
```

Kopya, beceriyi de bir projeye yazar; ikisini de almayan bir asistan için bütün belgeleri de bir klasöre:

```bash
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents skill .claude/skills
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents write build/pantrix
```
:::

## Dosyalar nerede {#where}

:::table Nerede bulunur
| Ne | Nerede |
| :--- | :--- |
| MCP sunucusu | `{{site}}/mcp/ios` ya da kopyanın `ai/mcp`'si |
| Beceri | [Sürüme](https://github.com/develappsancho/pantrix-ui-ios/releases/tag/1.0.0) ekli `pantrix-ui-ios-documents-1.0.0.zip` ya da kopyanın `pantrix-documents skill <klasör>` komutu |
| `llms.txt` | [{{site}}/ios/llms.txt]({{site}}/ios/llms.txt): bağlantıları bu sitenin sayfalarına gider; sayfası olmayanlar `/ios/llms/` altındadır |
| Bütün belgeler, kendi makinenizde | Sürümdeki zip ya da kopyanın `pantrix-documents write <klasör>` komutu |
:::

## Neleri sorabilir {#tools}

:::table Sunucunun araçları
- `search_components`, `get_component`: Ne için olduğuna ya da SwiftUI'daki adına göre bir bileşen ve derlenen örnekleriyle sayfası
- `get_component_metadata`: Modülü, etiketleri ve sırasıyla her parametresi
- `search_api`, `get_api`: Adıyla ya da yaptığıyla herhangi bir bildirim
- `search_icons`: Gösterdiklerine göre ikonlar
- `get_example`, `list_examples`: Bir örneğin içe aktarmalarıyla kodu
- `search_documentation`, `get_documentation_page`: Sayfalar, rehberler ve becerinin referansları
- `get_changelog`: Sürüm sürüm, neyin değiştiği
- `get_rules`: Becerinin kendisi, onu kurmamış bir asistan için
:::

:::callout
**Yalnızca bu kütüphanenin belgelerini verin.** Pantrix UI'ın kütüphaneleri adlarını paylaşır. Compose Multiplatform'unkini bilen bir asistan Swift'te `onClick` ve `modifier` yazar.
:::

## Sırada ne var {#next}

:::cards
- [Pantrix'i bir asistana öğretmek](/docs/guides/ai): Her belgenin ne için olduğu ve yanlış olanı neyin durdurduğu.
- [Uygulamanız için lint kuralları](/docs/guides/lint): Asistandan sonra bir makinenin bulduğu yanlışlar.
- [Test](/docs/testing): Bir asistanın yazdığı ekranın neyle sınandığı.
- [Sunucuya kendiniz sorun](/ai/ask): Aynı araçlar, bu siteden çağrılır.
:::
