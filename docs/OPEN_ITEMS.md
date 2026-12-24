# 📌 Açık İşler

English: [OPEN_ITEMS.en.md](./OPEN_ITEMS.en.md)

Bu belge, sitede görülüp o an yapılmayan ya da bir bakış veya karar bekleyen işleri tutar.

*   **Nasıl tutulur:** Bir iş görüldüğü anda buraya eklenir. Biten iş silinmez: `[x]` olur ve yanına ne zaman, neyle bittiği yazılır.
*   **Kapsam:** Yalnızca sitenin işi. Kütüphanede görülen bir hata ya da eksik kütüphaneye bildirilir ve orada düzeltilir.
*   **Her madde ne söyler:** Nerede olduğunu, ne olduğunu ve varsa öneriyi.

## 1. Kütüphaneden Taşınanlar

Kütüphanenin açık maddelerinde duran, 2026-12-23'te sitenin kendi işi olarak buraya alınan üç iş.

*   [ ] **Site, bir iPhone 13 mini'de beyaz kalıyordu (2026-10-31).**
    *   Nerede: `app/webApp/src/webMain/resources/site.js` (yükleyici) ve iki sürüm, `site-wasm.js` ile `site-js.js`.
    *   Ne: iOS 27.2'de, Safari'de ve Chrome'da (ikisi de WebKit) sayfa beyazdı. Uygulama çalışıyor, dokunuşları alıyor, ama çizdiği görünmüyordu; aynı kopya HTTP'de çiziliyor, HTTPS'te beyaz kalıyordu.
    *   Not: 26.11.2'den beri WebKit'e JavaScript sürümü veriliyor, çünkü WebKit 27.2 Wasm sürümünü boş bırakıyor. O değişikliğin bu telefonu düzeltip düzeltmediğine bakılmadı.
    *   Sıradaki: Telefonda siteyi bir normal, bir de özel sekmede açmak. Yalnızca özel sekmede beyazsa "Korumaları Azalt" ile yeniden yüklemek; çizerse sebep Safari'nin parmak izi korumasıdır.
*   [ ] **HSTS süresini uzatmak ve CSP'yi uygulamak (2026-10-31).**
    *   Nerede: `deploy/web/05-site-address.envsh` (`SITE_HSTS`), `deploy/web/default.conf.template`, `deploy/check.sh`.
    *   Yapılan: HSTS beş dakikadan bir haftaya çıktı (`max-age=604800`, 2026-12-24).
    *   Kalan: Bir hafta sorunsuz geçince bir yıl (`max-age=31536000`). CSP bugün yalnızca raporlanıyor (`Content-Security-Policy-Report-Only`); başlığı `Content-Security-Policy` yapmak ve `check.sh`'i ona göre değiştirmek.
    *   Ölçülen (2026-12-24): 1.0.0'lı sürümün 316 sayfasının hepsi yerelde, başsız Chrome'da açıldı: hiçbir ihlal yok. Bilerek yapılan bir ihlal aynı turda görüldü. Sayfalar açıldı, içlerinde gezilmedi.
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
*   [ ] **Jetpack Compose sekmesi Kurulum'a döner (2026-12-24).** `com.pantrixui.android` yayımlanınca. Sekme 26.12.3'te yayımlanmamış bir sürümü (`0.1.0`) veriyordu, kaldırıldı.
*   [x] **Ana sayfanın turundaki parçalar kendi çizimi (2026-11-05).** Tamamlandı (2026-12-24): `PantrixChip` oldular (`HomeTour.kt`, `ApiChips`). `ChipStyle.labelRole` yazı ölçeğinin bir rolünü alır, bir boyu değil; tasarımın 12.5'lik kod yazısı bu yüzden çiplerin çevresindeki bir temanın `code` rolüyle verilir.

## 4. Görünüş

*   [x] **Simülatörün menü başlığı çerçevenin köşesine giriyor (2026-12-24).** `/adaptive`, dizüstü boyutu: "Shop admin" yazısı kenar boşluğu olmadan çiziliyordu, ilk harfi pencerenin yuvarlak köşesinin altında kalıyordu. Tamamlandı (2026-12-24): `PantrixSidebar`'ın başlığı kendi boşluğunu kendisi verir; site artık veriyor (`SimApps.kt`).

## 5. Compose'da Görülenler

*   [x] **Web'de ekran okuyucunun kopyası iç içe bağlantıda durur (2026-12-23).**
    *   Nerede: Compose Multiplatform 1.13.0, `splitTextAndLinks` (`A11YImplementationUtils.kt`); sitede `/docs/ai-assistants`.
    *   Ne: İçerik aracı, sözü bir adres olan bağlantının içine ikinci bir bağlantı yazıyordu. Compose iki iç içe aralıkta `IllegalArgumentException` atıyor ve gizli kopyayı yazan akış duruyordu.
    *   Tamamlandı (2026-12-24): araç bir bağlantının sözlerinde ikinci bir bağlantı yazmaz (`MarkdownBlocks.kt`, `PageReaderTest`). Compose'daki hata JetBrains'e bildirilmedi: karar sahibinin.
