---
title: Pantrix'i bir asistana öğretmek
description: Kodlama asistanlarının (Claude, Copilot, Cursor…) Pantrix UI Android'i tahminle değil kütüphanenin kendi kaynaklarından öğrenmesi için yazılan belgeler.
---

Burada söylenen her şey bu depoda koşan testlerde ve derlemelerde görüldü. 9. bölüm neyin nerede görüldüğünü söyler. Sunucu ve belgeleri bu deponun bir modülüdür, `ai/mcp`; kütüphaneyle birlikte `com.pantrixui.android:mcp` olarak yayımlanmak üzere yazılmıştır.

## 1. Sorun {#problem}

Kütüphanenin kaynaklarını okumamış bir asistan:

*   **Material'a döner:** `PantrixButton` yerine `Button`, `PantrixTheme` yerine `MaterialTheme` yazar. Pantrix'te Material yoktur, kod derlenmez.
*   **Öbür kütüphanenin paketlerini alır:** bu kütüphaneninki `com.pantrixui.android.components.elements.button.PantrixButton` iken Compose Multiplatform kütüphanesininkini, `import com.pantrixui.components.elements.button.PantrixButton`'ı yazar.
*   **Parametre uydurur:** bir bileşene onda olmayan bir ad verir (`label =`), olanı unutur ya da türünü yanlış verir.
*   **Kuralları bilmez:** bir otomasyon etiketinin `tagKey`'den kurulduğunu, yazının Pantrix'in kendi sarmalayıcılarından geçtiğini, boyutların token'lardan geldiğini, metinlerin uygulamanın kaynaklarından geldiğini.

Elle yazılan bir belge bunun bir kısmını çözer, ama kütüphane değiştikçe eskir. Bir parametrenin adı değişir, belge eski adı tutar, asistan eski adı yazar.

:::sketch ai
:::

## 2. Ne yazılır {#what-is-written}

:::table
| Dosya | Ne | Ne için |
| :--- | :--- | :--- |
| `llms.txt` | Dizin, [llmstxt.org](https://llmstxt.org) biçiminde. Kütüphanenin ne olduğu, artifact'leri, onunla yazılan araçlar (detekt kuralları ve bu sunucu), en küçük uygulama ve Pantrix kullanan kodun uyduğu kurallar; demo'nun her sayfası için grubunun altında bir satır (bağlantısı, özetinin ilk cümlesi, bileşenin adı); her rehber için bir satır; modüllerin API başvuruları; becerinin bağlantısı. Yaklaşık 30 KB. | Bir asistanın ilk okuduğu dosya: her şeyin nerede olduğunu söyler. |
| `llms-full.txt` | Hepsi tek dosyada: aynı giriş, demo'nun sayfaları menüsünün sırasıyla, uygulamalar için rehberler, sonra hiçbir sayfanın belgelemediği API, modül modül. Bağlantı taşımaz. 4,5 MB kadar. | Bağlamı çok geniş bir model ya da bir belge dizinine (RAG) yüklemek. |
| `pages/<anahtar>.md` | Demo'nun bir sayfası: özeti, özellikleri, bileşenin kısa örnekleri, derlenmiş örnekler (import'ları ve kullandıkları yardımcıların koduyla) ve sayfanın belgelediği API. Anahtar sayfanın bağlantısıdır: `date-picker`. | Bir asistana yazdığı tek ekranın bileşenini vermek. |
| `api/<modül>.md` | Bir modülün bütün genel API'si, paket paket: imzalar, açıklamalar, parametreler, enum girdileri, üyeler. | Bir bildirimin tamamına bakmak. |
| `guides/<anahtar>.md` | Uygulamalar için bir rehber, İngilizce: kütüphanenin bir kısmının bir uygulama boyunca nasıl kullanıldığı, her Jetpack Compose uygulamasının orada yaşadığı sorun, kütüphanenin cevabı, tuzakları ve nasıl sınandığı. Anahtar, rehberin `_GUIDE`'sız, küçük harfli adıdır: `docs/guide/date-time/DATE_TIME_GUIDE.en.md`, `guides/date-time.md`'dir. | Bir asistana bir uygulamanın bütün bir kısmının nasıl yapıldığını vermek: testleri, pencereye göre yerleşimi, tarihler, pano. |
| `pantrix-ui-android.json` | Veri olarak kütüphane: modülleri, sayfaları ve örnekleri, bileşenleri, her genel bildirim ve parametreleri. 6 MB kadar. | Araçlar: MCP sunucusu, bir site, bir kod üreticisi. |
| `pantrix-ui-android.schema.json` | `pantrix-ui-android.json`'ın JSON Schema'sı (2020-12). Elle yazılır: `ai/schema/pantrix-ui-android.schema.json`. | JSON'ı okuyan bir araca neye güvenebileceğini söylemek. |
| `CHANGELOG.md` | Deponun değişiklik günlüğü, olduğu gibi. | Bir sürümde neyin değiştiği. |
| `tr/…` | Veri olarak kütüphanenin, demo'nun sayfalarının, modüllerin API'sinin, uygulamalar için rehberlerin ve değişiklik günlüğünün Türkçesi, aynı biçimde; JSON aynı şemayla. | Türkçe okuyan bir yer; Türkçe soran bir asistan. |
| `skills/pantrix-ui-android/` | Beceri. `SKILL.md`: nereye bakılacağı, kütüphanenin kuralları, Material'ın adlarının Pantrix'teki karşılıkları, bir ekran yazmanın ve kodu gözden geçirmenin adımları, başvuruların listesi. `references/`: kurulum, tema, yerleşim, formlar, overlay'ler, grafikler, diller ve Android'in servisleri, erişilebilirlik, testler, Material 3. Elle yazılır (`ai/skills/pantrix-ui-android/`); yalnızca `references/components.md` her derlemede katalogdan yazılır. | Bir asistanın kurduğu beceri (4. bölüm). MCP sunucusu da onu verir (`get_rules`, `get_documentation_page`, `pantrix://skill`). |
| `files.txt` | Her belgenin listesi, satır başına bir yol. | Bir jar'ın kaynaklarını listeleyemeyen bir okur: sunucunun `docs` ve `skill` komutları. |
:::

## 3. Yapmak {#making-them}

```bash
./gradlew :ai:mcp:generateAiDocs
```

*   **Nereye:** dosyalar deponun kökündeki `ai/generated/` klasörüne yazılır: `ai/generated/llms.txt`, `ai/generated/pages/button.md`…
*   **Git'te değil:** klasör `.gitignore`'dadır. Her derleme dosyaları kaynaklardan yeniden yazar.
*   **Elle düzenlenmez:** görev klasörü her koşuda boşaltıp yeniden yazar; elle yapılan bir değişiklik bir sonraki derlemede gider. Değişiklik bir kaynakta yapılır (5. bölüm).
*   **Onları başka ne yapar:** `:ai:mcp:jar`, `:ai:mcp:test` ve `./gradlew build` de görevi koşturur. Jar dosyaları `pantrix-ui-android/` altında taşır.
*   **Ne zaman yeniden yapılırlar:** kaynakların değişmediği yerde Gradle sonucu önbelleğinden alır. Bir KDoc, bir bileşenin işareti, bir demo sayfası, İngilizcesi ya da bir rehber değişince görev yeniden koşar.

### Bir site için

Belgeler bir siteden sunulacaksa onun adresi verilir, bağlantılar o zaman mutlak olur:

```bash
./gradlew :ai:mcp:generateAiDocs -Ppantrix.ai.baseUrl=https://site-address
```

*   Sondaki `/` unutulduysa eklenir.
*   Adres verilmezse bağlantılar görelidir (`pages/button.md`) ve dosyalar yan yana durdukça çalışır.

## 4. Bir asistana vermek {#giving-them-to-an-assistant}

### MCP sunucusu

Bir asistan belgeleri en iyi MCP sunucusundan okur: ne soracağını seçer, yalnızca gerek duyduğunu alır. Sunucu kendi başına çalışan tek bir jar'dır: `./gradlew :ai:mcp:allJar` onu `ai/mcp/build/libs/`'e yazar. Bir asistanın ayarları onu çalıştıran komutu adlandırır. Claude Code'da:

```bash
claude mcp add pantrix-ui-android -- java -jar /path/mcp-all.jar
```

Ayarlarını bir `mcpServers` alanından okuyan bir istemcide (Claude Desktop, Cursor…):

```json
{
  "mcpServers": {
    "pantrix-ui-android": {
      "command": "java",
      "args": ["-jar", "/path/mcp-all.jar"]
    }
  }
}
```

*   **Neyle çalışır:** JDK 17 ya da daha yenisi. İstemci jar'ı kendisi başlatır ve onunla stdio üstünden konuşur.
*   **Araçlar:**

    | Araç | Ne verir |
    | :--- | :--- |
    | `search_components` | Ne için olduklarına göre bulunan bileşenler (`toast`, `bottom sheet`); sorgusuz hepsi |
    | `get_component` | Bir bileşenin sayfası: özellikleri, import'larıyla örnekleri, API'si |
    | `get_component_metadata` | Veri olarak bir bileşen: import'u, artifact'i, anahtar sözcükleri, etiketleri, her biçimi ve parametreleri |
    | `search_api`, `get_api` | Bir bildirimi adıyla ya da yaptığıyla bulmak ve tamamını almak |
    | `search_icons` | `PantrixIcons`'un simgeleri |
    | `search_documentation`, `get_documentation_page` | Her sayfa; rehberler (`guide/testing`, `guide/adaptive-usage`…); becerinin başvuruları (`skill/forms`, `skill/testing`…), `skill` anahtarıyla da becerinin kendisi |
    | `list_examples`, `get_example` | Bir sayfanın örnekleri ve birinin bütün kodu |
    | `get_changelog` | Değişiklik günlüğü ya da bir sürümün kısmı |
    | `get_rules` | Becerinin kendisi: Pantrix'le yazılan kodun uyduğu kurallar, Material'ın adlarının Pantrix'teki karşılıkları, bir ekranı yazmanın ve gözden geçirmenin adımları |
*   **İki dil:** aramalar İngilizce ve Türkçe belgelerden birlikte geçer; bir çağrının `language`'ı (`en`, varsayılan, ya da `tr`) cevabın neyi hangi dilde söyleyeceğini seçer. Adlar, kod ve cevabın kendi sözleri İngilizce kalır.
*   **Veri olarak:** bir programın çağırdığı sekiz araç (`search_components`, `get_component_metadata`, `search_api`, `get_api`, `search_icons`, `search_documentation`, `list_examples`, `get_example`) cevabını metninin yanında çağrının yapılı içeriğinde (`structuredContent`) veri olarak da verir; `tools/list` her birinin çıktı şemasını gösterir.
*   **Kaynaklar:** `pantrix://components`, `pantrix://api`, `pantrix://examples`, `pantrix://documentation` ve `pantrix://icons` JSON listeleridir; `pantrix://llms.txt`, `pantrix://llms-full.txt`, `pantrix://schema` (`pantrix-ui-android.json`) ve `pantrix://skill` belgelerin kendileridir.
*   **İstemler:** `find_component_for_use_case`, `implement_screen`, `write_ui_test` (bir bileşenin Robolectric'te testi, etiketleri ve `com.pantrixui.android:testing`'in yardımcılarıyla).
*   **Araç süzgeci:** `java -jar mcp-all.jar --tools search_components,get_component` sunucuyu yalnızca o araçlarla açar.
*   **Komutlar:** `java -jar mcp-all.jar docs <klasör>` her belgeyi bir sitenin sunacağı gibi klasöre yazar; `skill <klasör>` beceriyi `<klasör>/pantrix-ui-android`'e yazar.
*   **Hangi derleme cevaplıyor:** `get_changelog` "Answered by the MCP server of Pantrix UI Android" ile, sürümü, commit'i ve ne zaman derlendiğiyle başlar.
*   **Standart çıktı yalnızca protokolündür:** sunucu çalışırken standart çıktısına protokolden başka bir şey yazılmaz, yoksa bir istemci okuyamadığı bir satırda düşer; protokolün testi bunu ölçer (8. bölüm).
*   **Lisanslar:** jar üstünde çalıştığı kütüphanelerin kodunu taşır. `META-INF/LICENSE` Pantrix'in lisansıdır; `META-INF/THIRD-PARTY.md` paketlediği her kütüphaneyi lisansıyla adlandırır; kütüphanelerin kendi lisans dosyaları `META-INF/licenses/` altındadır. Bildirimle jar'ın paketledikleri ayrıldığında derleme durur (6. bölüm).

### HTTP üstünden

Bir site sunucuyu kendi adresinde de sunar. Bir asistana o zaman yalnızca adres verilir, kullanıcının makinesi ne Java ne jar ister:

```bash
claude mcp add --transport http pantrix-ui-android https://site-address/mcp/android
```

Sitede sunucuyu `PantrixMcp.http()` verir: MCP'nin Streamable HTTP taşıması, hiçbir web çatısına bağlı değil. Sitenin kendi sunucusu adrese gelen her isteği `answer(method, headers, body)`'ye verir ve aldığı `Response`'u (durumu, başlıkları ve gövdesi) olduğu gibi geri yazar:

```kotlin
private val mcp = PantrixMcp.http(origins = setOf("site-address"))

suspend fun answer(method: String, headers: Map<String, String>, body: String): Response =
    mcp.answer(method, headers, body)
```

*   **Durumsuz:** her POST kendi başına, kendi oturumunda cevaplanır; oturum cevaplanınca kapanır. Cevap hep JSON'dır; akış (SSE) ve `Mcp-Session-Id` yoktur.
*   **Reddedilenler:** bir GET ve bir DELETE `405` ile; JSON almayan bir `Accept` `406` ile; `application/json` olmayan bir gövde `415` ile; desteklemediği bir `MCP-Protocol-Version` `400` ile; okuyamadığı bir gövde `400` ve `-32700` ile; 64 KB'tan büyük bir gövde `413` ile.
*   **Kökenler:** `Origin` başlığı `origins`'te olmayan bir sunucuyu adlandıran istek `403` alır. Bir asistanın kendi süreci köken göndermez ve cevaplanır.

### Beceri

Beceri bir asistana Pantrix'le nasıl çalışılacağını öğretir: kurallarını, bir ekranı yazmanın adımlarını ve kütüphanenin parçalarının nasıl bir araya geldiğini. Agent Skills biçimindedir: içinde `SKILL.md` ve başvuruları olan bir klasör.

```bash
java -jar mcp-all.jar skill <klasör>
```

*   **Nereye:** Claude Code becerileri bir projenin `.claude/skills/` klasöründe ve kullanıcının `~/.claude/skills/`'inde okur. Uygulamanın deposuna yazılan bir beceri ekibe git'le ulaşır.
*   **Sunucuyla ya da sunucusuz:** beceri, bir sunucu olan yerde sunucunun araçlarını, olmayan yerde `docs` komutunun yazdığı belgeleri kullanmayı söyler. İkisi birlikte en iyisidir: beceri ne yapılacağını, sunucu kütüphanenin bugün ne olduğunu söyler.
*   **Deponun kopyası kurulmaz:** `ai/skills/pantrix-ui-android/`'de derlemenin yazdığı `references/components.md` yoktur. Kurulan jar'ınkidir ya da `ai/generated/skills/pantrix-ui-android/`'dir.

### Başka bir projede, baştan sona

1.  **Kütüphane:** uygulama paketleri kütüphanenin Maven deposundan ya da yerel Maven deposundan alır (bu depoda `./gradlew publishToMavenLocal`'dan sonra `mavenLocal()`); satırlar becerinin `references/setup.md`'sindedir.
2.  **Jar:** bu depoda `./gradlew :ai:mcp:allJar`; her makine onun yerini kendi ortam değişkeninde tutar: `export PANTRIX_ANDROID_MCP_JAR=…/ai/mcp/build/libs/mcp-all.jar`.
3.  **Beceri:** uygulamanın kökünde `java -jar "$PANTRIX_ANDROID_MCP_JAR" skill .claude/skills`. `.claude/skills/pantrix-ui-android/` git'e girer.
4.  **Sunucu:** uygulamanın kökünde bir `.mcp.json`:

    ```json
    {
      "mcpServers": {
        "pantrix-ui-android": {
          "command": "java",
          "args": ["-jar", "${PANTRIX_ANDROID_MCP_JAR}"]
        }
      }
    }
    ```
5.  **Güncel tutmak:** kütüphane güncellenince 1–3. adımlar yeniden atılır: kütüphane, jar ve beceri tek bir sürümden gelir.

### Dosyaları vermek

:::table
| Ne zaman | Ne verilir |
| :--- | :--- |
| Asistan Pantrix'te bir ekran ya da bir özellik yazacak | `llms.txt`. Asistan gerek duyduğu sayfayı ya da modülün başvurusunu okur. |
| İş tek bir bileşenle | O bileşenin sayfası: `pages/data-table.md`. |
| Asistan her şeyi birden bilecek | `llms-full.txt`. Büyüktür: geniş bağlamlı bir model ya da bir belge dizini için. |
| Bir araç Pantrix'i okuyacak | `pantrix-ui-android.json` ve şeması (7. bölüm). |
:::

## 5. Belgeler nereden gelir {#where-the-documents-come-from}

:::table
| Kaynak | Belgelere ne girer |
| :--- | :--- |
| Kütüphanenin KDoc'u (İngilizce) | Her genel bildirimin, parametrenin, enum girdisinin ve üyenin açıklaması. |
| `@PantrixComponent` ve `@PantrixExample` | Bileşenin adı, grubu, tek cümlelik açıklaması, anahtar sözcükleri ve kısa örnekleri. |
| Demo'nun sayfaları (`@DemoPage`, `@DemoExample`) | Sayfanın özeti ve özellikleri, örneklerin başlıkları, açıklamaları ve kodu. |
| Demo'nun İngilizcesi (`app/src/main/translations/en`) | Sayfaların ve örneklerin İngilizcesi, örneklerin kodundaki metinler de. |
| README | İlk paragrafı kütüphanenin özeti, ilk Kotlin örneği en küçük uygulamadır. Derleme örneği kütüphaneye karşı da okur (6. bölüm). |
| `ai/skills/pantrix-ui-android/` | Elle yazıldığı gibi beceri. |
| Rehberlerin İngilizcesi (`docs/guide/<anahtar>/X_GUIDE.en.md`) | Uygulamalar için rehberler (`guides/<anahtar>.md`). Derleme önce her birini Türkçesine karşı okur (6. bölüm). |
| Rehberlerin Türkçesi, `CHANGELOG.tr.md`, demo'nun ve KDoc'un Türkçesi (`app/src/main/translations/tr`) | Türkçe belgeler (`tr/…`). |
:::

*   **Yeni bir bileşen**, CONTRIBUTING'in yeni bileşen kuralını karşılayınca (işaretleri, KDoc'u, demo sayfası) belgelere kendiliğinden girer.
*   **Bileşenlerin kısa örnekleri** (`@PantrixExample`) derlenmez. 6. bölümdeki bekçi onları kütüphaneye karşı okur.

## 6. Derlemeyi ne durdurur {#what-stops-the-build}

:::table
| Ne | Düzeltmek |
| :--- | :--- |
| Hiçbir sayfanın belgelemediği bir bileşen | Bileşen sayfasının `@DemoPage`'inin `api`'sinde adlandırılır. |
| Bir `@PantrixExample`'da kütüphanenin hiçbir biçiminde olmayan adlı bir argüman | Örneğin kodu bileşenin bugünkü imzasıyla yazılır. |
| İngilizcesi olmayan bir demo metni | `./gradlew :app:generateDemoCatalog` koşturulur, `app/build/reports/demoCatalog/translations/en` altındaki dosyalar doldurulup `translations/en`'e kopyalanır ([demo](https://github.com/develappsancho/pantrix-ui-android/blob/main/CONTRIBUTING.tr.md#demo)). |
| Anahtar sözcükleri boş, küçük harfle yazılmamış ya da bir sözcüğü iki kez veren bir bileşen | İşaretin `keywords`'üne, bileşeni arayanın kullanacağı, adının söylemediği sözcükler verilir. |
| Becerinin ya da README'nin ilk örneğinin kütüphanede olmayan bir adı, bir türün olmayan bir girdisini ya da üyesini anması | Ad kütüphanede bugün olduğu gibi yazılır. |
| Bir Kotlin bloğunun kütüphanede olmayanı import etmesi, import etmediği bir adı kullanması, hiçbir biçimin taşımadığı bir adla argüman vermesi ya da Compose Multiplatform kütüphanesinin bir adını (`com.pantrixui.android` dışında `com.pantrixui.…`) import etmesi | Blok import'larıyla ve imzanın bugünkü adlarıyla yazılır. |
| Yayımlanmayan bir artifact ya da kütüphaneninkinden başka bir sürüm | Sürüm `version.properties`'teki sürümdür. |
| Becerinin biçimi: klasörününki olmayan bir ad, 1.024 karakterden uzun bir açıklama, 500 satırdan uzun bir `SKILL.md`, hiçbir bağlantının götürmediği bir başvuru, `Contents:` satırı olmayan uzun bir başvuru | İletinin söylediği yazılır. |
| Anahtarının klasörü dışında bir rehber; İngilizcesi olmayan ya da İngilizcesi Türkçesinden ayrılmış, uygulamalar için bir rehber: ötekinde olmayan bir başlık, bir tablo satırı, bir kod bloğu, bir liste öğesi ya da bir resim; öbür dile bağlanmayan bir üçüncü satır; hiçbir dosyaya ya da başlığa götürmeyen bir bağlantı | İngilizce Türkçenin durduğu gibi yazılır. Deponun kendi derlenmesi üstüne, Türkçe kalan bir rehber `AiDocsPlugin`'deki `REPOSITORY_GUIDES`'ta adlandırılır. |
| Sunucunun jar'ının paketlediği, `ai/mcp/licenses/THIRD-PARTY.md` bildiriminin listelemediği bir modül, ya da listelediği, jar'ın paketlemediği bir modül | Bildirim modülü lisansıyla listeler. |
:::

*   **Becerinin blokları derlenmez:** adları, import'ları, argümanları ve koordinatları her derlemede denetlenir; türleri denetlenmez.

## 7. Biçim {#the-format}

Şema (`ai/schema/pantrix-ui-android.schema.json`) `pantrix-ui-android.json`'ın her alanını anlatır. Bir aracın bilmesi gerekenler:

*   **Kimlik:** bir bildirim paketi ve adıyla adlandırılır: `com.pantrixui.android.components.elements.button.ButtonVariant`. Bir uzantının türü adının önünde durur. Aynı kimliği paylaşacak fonksiyonların kimliğinde parametrelerinin türleri ayraç içindedir.
*   **`kind`:** her parametrenin türü yazıldığı gibi durur, yanında bir sözcük çağırandan ne istendiğini söyler: `string`, `boolean`, `integer`, `number`, `color`, `dimension`, `enum`, `type`, `list`, `map`, `modifier`, `composable`, `function`, `generic` ya da `external`.
*   **`ref`:** parametrenin türü kütüphanenin türlerinden biriyse onun, bir koleksiyonun tuttuğu türse onun kimliği.
*   **`tags`:** bir bileşenin otomasyon etiketlerinin, belgesinin yazdığı gibi, başladığı adlar ([test rehberi](/docs/guides/testing)).
*   **`keywords`:** bir bileşeni arayanın kullanacağı, adının söylemediği sözcükler (bir snackbar için `toast` ve `undo`).

## 8. Denetlemek {#checking-them}

```bash
./gradlew :ai:mcp:test
```

*   Şema JSON Schema 2020-12'nin meta şemasının dediğidir, belge de şemanın dediğidir.
*   Belgede bir yerde anılan her kimlik belgededir; her sayfanın ve her modülün Markdown'ı jar'dadır.
*   `llms.txt` llmstxt.org biçimindedir; her bağlantısı jar'daki bir dosyayı gösterir.
*   **Sunucu:** her araç jar'ın belgelerine karşı denenir. Jar bir asistanın çalıştırdığı gibi, kendi süreci olarak çalıştırılır ve onunla JSON-RPC konuşulur. Standart çıktısının protokolden başka bir şey tutmadığı ölçülür. `docs` ve `skill` komutları da denenir.
*   **HTTP:** `PantrixMcp.http()` bir sitenin sunucusunun çağırdığı gibi çağrılır, 4. bölümün retleri denenir.
*   **Rehberler:** jar'da uygulamalar için rehberlerin İngilizcesi, her biri anahtarının altında vardır; `get_documentation_page` onları verir.
*   **Jar'ın lisansları:** bildirim jar'ın paketlediği her modülü listeler.

Üreticinin kendi testleri `./gradlew :build-logic:test` ile koşar.

### Gerçek bir asistanda denemek

Becerinin ve sunucunun bir asistanda çalıştığı, aynı işi biri 4. bölümün dediği gibi beceri ve sunucuyla, öbürü hiçbiri olmadan iki klasörde verip asistanın hangi araçları çağırdığını okuyarak görülür. Claude Code'un ekransız kipi (`claude -p`, `--mcp-config` ve `--strict-mcp-config` ile) işi koşturur ve çağırdığı her aracı yazar.

## 9. Doğrulananlar ve doğrulanmayanlar {#verification}

### Doğrulananlar

*   **Testler (2026-11-27):** `:ai:mcp`'nin 46 testi ve `build-logic`'in 198 testi geçer.
*   **Bekçiler gerçek kusurlar yakaladı:** beceri ve rehberler yazılırken derleme kütüphanede olmayan adlarda (`VerticalBar`, `PantrixPortal`), becerinin bloklarındaki Compose Multiplatform kütüphanesinin kaynak import'larında, ilk paragrafı dil satırı olan bir README'de ve bu depoda olmayan rehberlere bağlantılarda durdu.
*   **Jar:** `allJar` derlenir, lisans bildirimi paketlediğiyle örtüşür.

### Doğrulanmayanlar

*   Sunucu gerçek bir asistana, ne stdio ne HTTP üstünden, verilmedi; 8. bölümün denemesi koşturulmadı.
*   Belgeler yayımlanmadı, sunucuyu henüz hiçbir site sunmuyor.
*   Rehberlerin İngilizcesini bu belgeleri yazan asistan yazdı; derleme biçimini ve bağlantılarını Türkçeye karşı okur, ikinci bir okur okumadı.
