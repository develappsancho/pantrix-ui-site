---
title: Yapay zekâ asistanları için
description: Pantrix UI Android, kodlama asistanları için kendi belgelerini her derlemede kendi kaynaklarından yazar: bir MCP sunucusu, bir beceri, llms.txt ve bütün kütüphane JSON olarak. Bir asistana bu kütüphanenin paketleri söylenir, asla ötekininkiler değil.
section: Başlarken
---

## Bir asistana verilenler {#documents}

:::table Belgeler
- `{{site}}/mcp/android`: Bu sitenin HTTP üzerinden sunduğu MCP sunucusu: bir asistana yalnızca adresi verilir
- `mcp-1.0.0-all.jar`: Aynı sunucu, kendi başına çalışan tek bir jar olarak; kütüphanenin sürümüne ekli, kendi makinen için
- `pantrix-ui-android` becerisi: Kütüphaneyle yazılan kodun uyduğu kurallar, Material'ın adları ve Pantrix'inkiler, parçaların birbirine nasıl oturduğu
- `llms.txt`, `llms-full.txt`: Belgelerin dizini ve hepsi tek bir dosyada, `{{site}}/android` altında
- `pantrix-ui-android.json`: Veri olarak kütüphane: her bileşen, parametreleri, örnekleri ve etiketleri
:::

## Kurmak {#setup}

:::steps
## Sunucuyu asistana ver {#server toc="Sunucu"}

Sunucu `{{site}}/mcp/android` adresinde cevap verir; asistana adresinden başkası gerekmez.

:::tabs
### Claude Code

```bash
claude mcp add -t http --scope project pantrix-ui-android {{site}}/mcp/android
```

### .mcp.json

```json .mcp.json
{
  "mcpServers": {
    "pantrix-ui-android": {
      "type": "http",
      "url": "{{site}}/mcp/android"
    }
  }
}
```
:::

`--scope project` ile sunucu projenin `.mcp.json`'ına yazılır; ekip onu git'ten alır.

## Beceriyi kur {#skill toc="Beceri" optional}

Beceri ne yapılacağını, sunucu kütüphanenin bugün ne olduğunu söyler. En iyisi ikisi birlikte. Beceri [kütüphanenin sürümünde](https://github.com/develappsancho/pantrix-ui-android/releases/tag/v1.0.0) bir zip'tir ve projeye açılır:

```bash
curl -fLO https://github.com/develappsancho/pantrix-ui-android/releases/download/v1.0.0/pantrix-ui-android-skill-1.0.0.zip
unzip pantrix-ui-android-skill-1.0.0.zip -d .claude/skills
```

## Ya da sunucuyu kendi makinende çalıştır {#jar toc="Jar" optional}

Jar aynı sürüme eklidir ve JDK 17 ya da üstünde çalışır. Beceriyi bir projeye de yazar:

```bash
curl -fL --create-dirs -o ~/.pantrix/android-mcp-1.0.0-all.jar https://github.com/develappsancho/pantrix-ui-android/releases/download/v1.0.0/mcp-1.0.0-all.jar
claude mcp add pantrix-ui-android -- java -jar ~/.pantrix/android-mcp-1.0.0-all.jar
java -jar ~/.pantrix/android-mcp-1.0.0-all.jar skill .claude/skills
```
:::

## Dosyalar nerede {#files}

:::table Nerede bulunur
| Ne | Nerede |
| :--- | :--- |
| MCP sunucusu | `{{site}}/mcp/android` ya da [sürüme](https://github.com/develappsancho/pantrix-ui-android/releases/tag/v1.0.0) ekli `mcp-1.0.0-all.jar` |
| Beceri | Sürüme ekli `pantrix-ui-android-skill-1.0.0.zip` ya da jar'ın `skill` komutu |
| `llms.txt` | [{{site}}/android/llms.txt]({{site}}/android/llms.txt): bağlantıları bu sitenin sayfalarına gider, sayfası olmayanlar `/android/llms/` altındadır |
| Bütün belgeler, kendi makinende | `java -jar mcp-1.0.0-all.jar docs <klasör>` |
:::

## Neleri sorabilir {#tools}

:::table Sunucunun araçları
- `search_components`, `get_component`: Ne için olduğuna göre bir bileşen ve derlenen örnekleriyle sayfası
- `get_component_metadata`: İçe aktarması, yayın adı, etiketleri ve her parametresi
- `search_api`, `get_api`: Adıyla ya da yaptığıyla herhangi bir bildirim
- `get_example`, `list_examples`: Bir örneğin içe aktarmalarıyla kodu
- `search_documentation`, `get_documentation_page`: Sayfalar, rehberler ve becerinin referansları
- `get_changelog`: Sürüm sürüm, neyin değiştiği
- `get_rules`: Becerinin kendisi, onu kurmamış bir asistan için
:::

:::callout
**Yalnızca bu kütüphanenin sunucusunu ver.** İki kütüphanenin adları aynı, paketleri ayrıdır. İki sunucusu olan bir asistan bir import'u yanlış olanından alabilir.
:::

## Sırada ne var {#next}

:::cards
- [Pantrix'i bir asistana öğretmek](/docs/guides/ai): Belgelerin nasıl yazıldığı ve derlemeyi neyin durdurduğu.
- [Sunucuya kendin sor](/ai/ask): Aynı araçlar, bu siteden çağrılır.
- [Uygulamanızda detekt kuralları](/docs/guides/detekt): Asistandan sonra bir makinenin tuttuğu kurallar.
- [Değişiklik günlüğü](/changelog): Sunucunun get_changelog aracının verdiği.
:::
