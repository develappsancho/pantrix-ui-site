# 📌 Açık İşler

English: [OPEN_ITEMS.en.md](./OPEN_ITEMS.en.md)

Bu belge, sitede görülüp o an yapılmayan ya da bir bakış veya karar bekleyen işleri tutar.

*   **Nasıl tutulur:** Bir iş görüldüğü anda buraya eklenir. Biten iş silinmez: `[x]` olur ve yanına ne zaman, neyle bittiği yazılır.
*   **Kapsam:** Yalnızca sitenin işi. Kütüphanede görülen bir hata ya da eksik kütüphaneye bildirilir ve orada düzeltilir.
*   **Her madde ne söyler:** Nerede olduğunu, ne olduğunu ve varsa öneriyi.

## 1. Kütüphaneden Taşınanlar

Kütüphanenin açık maddelerinde duran, 2026-12-23'te sitenin kendi işi olarak buraya alınan üç iş.

*   [x] **Site, bir iPhone 13 mini'de beyaz kalıyordu (2026-10-31).**
    *   Nerede: `app/webApp/src/webMain/resources/site.js` (yükleyici) ve iki sürüm, `site-wasm.js` ile `site-js.js`.
    *   Ne: iOS 27.2'de, Safari'de ve Chrome'da (ikisi de WebKit) sayfa beyazdı. Uygulama çalışıyor, dokunuşları alıyor, ama çizdiği görünmüyordu; aynı kopya HTTP'de çiziliyor, HTTPS'te beyaz kalıyordu.
    *   Not: 26.11.2'den beri WebKit'e JavaScript sürümü veriliyor, çünkü WebKit 27.2 Wasm sürümünü boş bırakıyor.
    *   Kapandı (2026-12-24): sahibinin kararıyla, denenmeden. O değişikliğin bu telefonu düzeltip düzeltmediğine bakılmadı; yeniden görülürse yeni bir madde açılır.
*   [x] **HSTS süresini uzatmak ve CSP'yi uygulamak (2026-10-31).**
    *   Nerede: `deploy/web/05-site-address.envsh` (`SITE_HSTS`), `deploy/web/default.conf.template`, `deploy/check.sh`.
    *   Tamamlandı (2026-12-24): HSTS bir yıl (`max-age=31536000`), sahibinin kararıyla bir haftalık ara basamak canlıda beklenmeden. CSP uygulanıyor (`Content-Security-Policy`). `check.sh` ikisini de denetler.
    *   Ölçülen (2026-12-24): uygulanan politikayla 318 sayfanın hepsi yerelde açıldı ve politikanın takılabileceği işler yapıldı (dosya indirmek, grafik dışa aktarmak, sunucuya sormak, GitHub'a sormak, JavaScript sürümü): hiçbir şey durdurulmadı. Bilerek yapılan bir ihlal aynı turda görülüyor.
*   [x] **Site kütüphane turunun API'lerine geçerken kalan farklar (2026-10-28).**
    *   Nerede: `core/designsystem/…/chrome/NavList.kt`, `feature/adaptive/…/SimApps.kt`.
    *   Ne: Kenar menüsü `PantrixSidebar` değil, sitenin kendi `NavList`'i. Sitede bir bileşen grubunun satırı hem bir sayfaya götürür hem altında bileşenlerini gösterir; `SidebarItem`'da çocuğu olan satır yalnızca açılıp kapanır, 1.0.0'da da böyle.
    *   Tamamlandı (2026-12-24): simülatörün menüsü satır sonundaki sayıları `SidebarItem.badge` ile yazar. `NavList` kalır (karar, 2026-12-23).

## 2. Yükleyici

*   [x] **Yükleme halkası iki durumda sonsuza dek kalır (2026-10-31).**
    *   Nerede: `app/webApp/src/webMain/resources/site.js`, `styles.css`.
    *   Ne: JavaScript sürümü ilk karesinden önce Wasm'a ait olmayan bir hatayla durursa (örneğin tarayıcının tanımadığı bir sözdizimi) yükleyici bunu görmüyordu. Wasm sürümü hata vermeden takılırsa da bir süre sınırı yoktu.
    *   Tamamlandı (2026-12-24): tarayıcının okuyamadığı bir betik bilinen bir başarısızlık gibi ele alınır: Wasm'da JavaScript sürümü başlar, JavaScript'te sayfanın durağan metni gösterilir. İlk kare on beş saniyede gelmezse metin uygulamanın üstünde gösterilir (`late`), uygulama yüklenmeyi sürdürür ve çizince sayfayı alır; arka plandaki bir sekmede geçen süre sayılmaz. Süre dolunca Wasm bırakılıp JavaScript denenmez: yavaş bir ağda sağlam bir indirmeyi öldürürdü. Testler: `loaderTest` (19), `browserTest`'in yükleyicisi (7).
    *   Kütüphanede: demonun yükleyicisi ve web uyumluluğu rehberi aynı iki boşluğu taşıyor.

## 3. Pantrix UI 1.0.0'ın Anlatılmayanları

*   [x] **Uyumluluk sayfası, `/docs/compatibility` (2026-12-23).** 1.x'in neye söz verdiği ve neye vermediği; 0.3 ve 0.4'ten 1.0.0'a geçerken değişen çağrılar. Tamamlandı (2026-12-24): tablodaki 1.0.0 çağrıları ve iki örnek kütüphanenin 1.0.0'ıyla derlendi. Değişiklik günlüğündeki `CONTRIBUTING.md#compatibility` bağlantısı bu sayfaya gider.
*   [x] **Temeller'de ikon boyutları ve gölgeler (2026-12-23).** Tamamlandı (2026-12-24): Yükselti bölümünün düzeniyle iki bölüm, `icon-sizes` ve `shadows`; adımlar `PantrixTheme.iconSizes` ve `PantrixTheme.shadows`'tan okunur. Arama ve `llms.txt`, kütüphanenin `icon-sizes` sayfasını oraya götürür (`DemoPages`). Tasarım tuvalinde bu iki bölümün çizimi yok.
*   [x] **Jetpack Compose sekmesi Kurulum'a döner (2026-12-24).** Sekme 26.12.3'te yayımlanmamış bir sürümü (`0.1.0`) veriyordu, kaldırıldı. Tamamlandı (2026-12-24): `com.pantrixui.android` 1.0.0 yayımlandı; sekme onun jetonsuz deposuyla, sürümüyle ve test satırlarıyla geri geldi.
*   [x] **Ana sayfanın turundaki parçalar kendi çizimi (2026-11-05).** Tamamlandı (2026-12-24): `PantrixChip` oldular (`HomeTour.kt`, `ApiChips`). `ChipStyle.labelRole` yazı ölçeğinin bir rolünü alır, bir boyu değil; tasarımın 12.5'lik kod yazısı bu yüzden çiplerin çevresindeki bir temanın `code` rolüyle verilir.

## 4. Jetpack Compose Kütüphanesi Sitede

Sahibinin kararı (2026-12-24): ayrı bir belge bölümü değil, tek sitede bir kütüphane seçici (Compose Multiplatform, Jetpack Compose, sonra SwiftUI). İki kütüphanenin 1.0.0'ında 108 bileşenin ve 127 sayfanın hepsi aynı; ortak 984 örneğin 823'ünde yalnızca paket adı farklı; 30 rehberin 27'si Android'de kendi metniyle var.

*   [x] **A. Kurulum, yol haritası ve MCP (2026-12-24).** Kurulum'da sekme, yol haritasında "Kullanılabilir · 1.0.0", sunucuda `/mcp/android`.
*   [x] **B. Seçici, `/android` ve bileşen sayfaları (2026-12-24).** Üst çubukta, hatırlanan ve bağlantıyla paylaşılan bir seçim; bir bileşenin sayfası seçilen kütüphanenin import'unu, kodunu ve API'sini gösterir; ana sayfada proje seçimi. Tamamlandı (2026-12-24): tuvaldeki panolardan yazıldı. Android metni olmayan sayfaların üstünde bunu söyleyen bir satır durur (`LibraryNotice`); C geldikçe o sayfalardan kalkar. Değişti (2026-12-30, sahibinin kararı): seçim web'de tutulmaz, `/` herkese Compose Multiplatform ile açılır; uygulamalar hatırlar.
*   [x] **C. Rehberler, değişiklik günlüğü, arama ve tema oluşturucu (2026-12-24).** Seçilen kütüphanenin kendi metni, sürümleri ve paketleriyle. Tamamlandı (2026-12-24): Android'in 27 rehberi kendi jar'ından yazılır (`writeGuidePages`, `content/*/android/docs/guides/`) ve kendi adresindedir (`/android/docs/guides/sharing`); değişiklik günlüğü ve arama dizini kütüphane başınadır; tema oluşturucu `R.font` yazar; `/ai/ask` seçilen kütüphanenin sunucusuna sorar.
*   [x] **D. Belgeler, Temeller, Uyarlanabilir ve yapay zekâ sayfası (2026-12-24).** Tamamlandı (2026-12-24): Giriş, Kurulum, Tema, Android'de (Platformlar'ın yerine), Formlar, Test, asistanlar ve Uyumluluk Android'in kendi metniyle kendi adreslerindedir (`content/*/android/docs/`, `/android/docs/theming`); kodları gerçek `com.pantrixui.android` 1.0.0 ile derlendi, testleri koştu. `/foundations`, `/adaptive` ve `/ai` tek adreste kalır ve seçilen kütüphaneye göre konuşur. Android'in asistan belgeleri `/android/llms.txt` altında sunulur. `LibraryNotice` yalnızca Compose Multiplatform'un depo dosyalarında (`/docs/detekt-settings`) ve web ile masaüstü rehberlerinde kalır.
*   [x] **E. iOS kütüphanesinin tanıtımı (2026-12-25).** Tamamlandı (2026-12-25): Pantrix UI iOS 1.0.0 yayımlandı. `/ios`, `/android`'in düzeniyle (`feature/libraries`, tek düzen, iki kütüphanenin sözleri): kurulum adımları, iki kütüphanenin farkı, demosu ve asistan becerisi; sayfadaki Swift yayımlanan paketle derlendi. Ana sayfa, Kurulum ve yol haritası oraya götürür.
*   [x] **F. SwiftUI seçicide, bileşen sayfalarıyla (2026-12-25).** Tamamlandı (2026-12-25): `Library.Ios`. 108 bileşenin sayfası Swift import'u, örnekleri, API'si ve iOS'taki stilleriyle `/ios/components/…` adresinde; değişiklik günlüğü ve aramanın API'si de kendisinin. Veri, sürüme ekli `pantrix-ui-ios-documents-<sürüm>.zip`'ten okunur (`SwiftLibrary`); sıra ve gruplar Compose Multiplatform'unkidir. Canlı örnekler Compose'un iOS çizimidir. Sayfada görünen 563 stil değeri iOS kütüphanesinin kaynağıyla karşılaştırıldı, aynı.
*   [x] **G. SwiftUI'nin rehberleri ve belgeleri (2026-12-25).** Tamamlandı (2026-12-25): 25 rehber sürüme ekli belgelerden yazılır (`writeGuidePages`, `content/*/ios/docs/guides/`), kendi adreslerinde (`/ios/docs/guides/sharing`) ve iOS'a uyan canlı çizimleriyle (`IosSketches`); Giriş, Kurulum, Tema, iOS'ta (Platformlar'ın yerine), Formlar, Test, asistanlar ve Uyumluluk iOS'un kendi metniyledir (`content/*/ios/docs/`). Belgelerdeki Swift yayımlanan 1.0.0 paketiyle derlendi. iOS'un iki rehberinin anahtarı kendisinindir; bir rehberde değişen kütüphane karşılığını açar (`lint` ↔ `detekt`, `accessibility-tree` ↔ `semantics-tree`: `GuideCatalogue.answering`). `/ios`'taki kurulum adımları kalktı, yerini Kurulum aldı. SwiftUI için yazılmamış bir sayfanın üstündeki satır (`LibraryBand`) H ile kalktı.
*   [x] **H. Temeller, Uyarlanabilir, tema oluşturucu ve yapay zekâ sayfası SwiftUI için (2026-12-25).** Tamamlandı (2026-12-25): SwiftUI seçiliyken sayfalar punto ile ve Swift'le konuşur; tema oluşturucu bir `PantrixDesignPreset` yazar; belgeler `/ios/llms.txt` adresindedir. Sayfaların gösterdiği Swift ve oluşturucunun yazdığı hazır ayar yayımlanan 1.0.0 paketiyle derlendi. Sahibinin kararıyla iOS kütüphanesinin MCP sunucusunu `/mcp/ios`'ta sitenin kendisi, sürüme ekli belgelerden sunar (`server/…/ios`, Kotlin): aynı 1247 soruya kütüphanenin kendi Swift sunucusuyla aynı cevabı verdi. Kütüphanenin sürümü değişince ikisine yeniden sorulur.
*   [x] **Sunucu güdümlü UI'ın bölümü eski taslağı anlatıyordu (2026-12-25).** Nerede: `/roadmap`, `SduiSay.kt`, `SduiSamples.kt`. Tamamlandı (2026-12-25): iki örnek kütüphanenin yeni sözleşmesiyle yazıldı (zarf, A2UI 1.0'ın iletisi, Pantrix'in kataloğu); her ikisi, iki dilde ve üç boyda, sözleşmenin şemasından ve sınama okuyucusundan (`sdui/contract`) geçirildi. Güvenlik, bileşenler ve asistanların iki aracı kararlardaki gibi anlatılıyor. Sözleşme 1.1.0'la yayımlanana kadar değişebilir; değişirse örnekler yeniden denetlenir. Tahtada bitmiş "Bu sitede Swift"in yerini iki yerel kütüphanenin sunucu güdümlü UI'ı aldı.

## 5. Görünüş

*   [x] **Her kütüphanenin kendi rengi (2026-12-25).** Sahibinin isteği: hangi kütüphanenin sayfalarında olunduğu bakınca anlaşılsın. Tamamlandı (2026-12-25): Jetpack Compose camgöbeği, SwiftUI mor, Compose Multiplatform mavi (`SiteAccent`); yeşil ve turuncu, sitede başarı ve uyarı demek olduğu için seçilmedi. Paylaşılan bir bağlantının resmi de sayfanın kütüphanesinin rengindedir. Tasarım tuvalinde bu iki rengin çizimi yok.
*   [x] **Simülatörün menü başlığı çerçevenin köşesine giriyor (2026-12-24).** `/adaptive`, dizüstü boyutu: "Shop admin" yazısı kenar boşluğu olmadan çiziliyordu, ilk harfi pencerenin yuvarlak köşesinin altında kalıyordu. Tamamlandı (2026-12-24): `PantrixSidebar`'ın başlığı kendi boşluğunu kendisi verir; site artık veriyor (`SimApps.kt`).
*   [x] **Türkçe yazıda "fi" noktasız görünüyordu (2026-12-25).**
    *   Nerede: her Türkçe sayfa, "Tipografi", "grafik", "Tarifi paylaş"; Compose Multiplatform'un sayfalarında da.
    *   Ne: Plus Jakarta Sans "f" ile "i"yi tek bir bitişik harfe çevirir, i'nin noktası kaybolur ve "ı" gibi okunur. Yazı tipinin Türkçe için kendi kuralı vardır (`locl`, `TRK`), ama Compose 1.13.0 bir stile verilen dili (`localeList`) Skia'ya iletmiyor: denendi, bir şey değişmedi.
    *   Tamamlandı (2026-12-25): Türkçede yazı tipinden bitişik harf istenmiyor (`Ligatures.kt`, `fontFeatureSettings = "liga 0"`), sitenin yazısında da Pantrix'inkinde de; `TurkishTypeTest` noktaya bakar. Kütüphanede de yapılmalı: Türkçe kullanan her uygulamada aynı eksik var. 1.1.0'da yok (bakıldı, 2026-12-30), 1.2.0 için kütüphanenin oturumuna bildirildi.

## 6. Compose'da Görülenler

*   [x] **Web'de ekran okuyucunun kopyası iç içe bağlantıda durur (2026-12-23).**
    *   Nerede: Compose Multiplatform 1.13.0, `splitTextAndLinks` (`A11YImplementationUtils.kt`); sitede `/docs/ai-assistants`.
    *   Ne: İçerik aracı, sözü bir adres olan bağlantının içine ikinci bir bağlantı yazıyordu. Compose iki iç içe aralıkta `IllegalArgumentException` atıyor ve gizli kopyayı yazan akış duruyordu.
    *   Tamamlandı (2026-12-24): araç bir bağlantının sözlerinde ikinci bir bağlantı yazmaz (`MarkdownBlocks.kt`, `PageReaderTest`). Compose'daki hata JetBrains'e bildirilmedi: karar sahibinin.
