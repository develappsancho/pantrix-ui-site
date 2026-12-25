---
title: Yapay zekâ asistanları için
description: Pantrix UI iOS, kodlama asistanları için kendi belgelerini uygulamanızın aldığı sürümün kaynaklarından yazar: bir beceri, Mac'inizde çalışan bir MCP sunucusu, llms.txt ve bütün kütüphane JSON olarak. Bir asistana bu kütüphanenin Swift'i söylenir, asla bir başkasının Kotlin'i değil.
section: Başlarken
---

## Bir asistana verilenler {#documents}

:::table Belgeler
- `pantrix-ui-ios` becerisi: Kütüphaneyle yazılan kodun uyduğu kurallar, SwiftUI'ın adları ve Pantrix'inkiler, parçaların birbirine nasıl oturduğu
- `pantrix-mcp`: MCP sunucusu: aynı belgelerden Mac'inizde yanıt veren, paketin bir programı
- `llms.txt`, `llms-full.txt`: Belgelerin dizini ve hepsi tek bir dosyada
- `pantrix-ui-ios.json`: Veri olarak kütüphane: her bileşen, parametreleri, örnekleri ve etiketleri
:::

Paket onları kendisi yazar, uygulamanızda zaten duran kopyasından: aldığı sürüm için neyin doğru olduğunu söylerler. Swift paketi olan bir uygulamada kopya `.build/checkouts/pantrix-ui-ios`'tur. Bir Xcode projesinde tek bir komut onu projenin klasörüne koyar; aşağıda `.build/checkouts`'un yerini `SourcePackages/checkouts` alır:

```bash
xcodebuild -resolvePackageDependencies -project Orders.xcodeproj -clonedSourcePackagesDirPath SourcePackages
```

## Kurmak {#setup}

:::steps
## Beceriyi kur {#skill toc="Beceri"}

En kısa yol: işi gerektirdiğinde bir asistanın okuduğu bir klasör. Komut onu projeye yazar, git de ekibe götürür.

```bash
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents skill .claude/skills
```

## Sunucuyu asistana ver {#server toc="Sunucu" optional}

Beceri ne yapılacağını, sunucu kütüphanenin ne olduğunu söyler. Bir kez derlenir, ilk seferinde birkaç dakika sürer ve bir Mac'ten başka bir şey istemez.

```bash
swift build -c release --package-path .build/checkouts/pantrix-ui-ios/ai/mcp
```

:::tabs
### Claude Code

```bash
claude mcp add pantrix-ui-ios -- "$PWD/.build/checkouts/pantrix-ui-ios/ai/mcp/.build/release/pantrix-mcp"
```

### .mcp.json

```json .mcp.json
{
  "mcpServers": {
    "pantrix-ui-ios": {
      "command": "<checkout>/ai/mcp/.build/release/pantrix-mcp"
    }
  }
}
```
:::

Mac'inizde, standart girdi ve çıktı üzerinden çalışır ve hiçbir yere bir şey göndermez. Uygulama yeni bir sürüme geçince onu yeniden derleyin.

## Ya da belgeleri dosya olarak yaz {#files toc="Dosyalar" optional}

İkisini de almayan bir asistan için. Kendi yönergeleri, `AGENTS.md` ya da `CLAUDE.md`, önce `llms.txt`'yi, bir bileşen çağrılmadan önce de onun sayfasını okumasını söyler.

```bash
swift run --package-path .build/checkouts/pantrix-ui-ios/ai pantrix-documents write build/pantrix
```
:::

## Dosyalar nerede {#where}

:::table Nerede bulunur
| Ne | Nerede |
| :--- | :--- |
| Beceri | `pantrix-documents skill <klasör>`, kopyadan |
| MCP sunucusu | Kopyanın `ai/mcp`'si |
| Bütün belgeler, hiçbir şey çalıştırmadan | [Sürüme](https://github.com/develappsancho/pantrix-ui-ios/releases/tag/1.0.0) ekli `pantrix-ui-ios-documents-1.0.0.zip` |
| Bütün belgeler, uygulamanızdaki sürümün | `pantrix-documents write <klasör>`, kopyadan |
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
- [Değişiklik günlüğü](/changelog): Sunucunun get_changelog aracının verdiği.
:::
