---
title: Uygulamanız için lint kuralları
description: Bu rehber pantrix-lint'i anlatır: derleyicinin geçirdiği üç yanlış için bir uygulamanın kaynaklarını okuyan bir komut. Her kuralın ne bulduğunu, komutun elle, Xcode'da ve bir derleme sunucusunda nasıl koşturulduğunu ve bir bulgunun nedeniyle birlikte nasıl geçildiğini söyler.
---

## 1. Sorun {#problem}

Bu üç satır derlenir ve yazana doğru görünür:

```swift
PantrixButton(String(localized: "Kaydet")) { save() }
PantrixImage(photo)
Image(systemName: "chevron.left")
```

- Düğmenin `tagKey`'i yok. Bir test onu yazısıyla aramak zorunda kalır, olaylarda da ötekilerden ayırt edilmez.
- Resim ne gösterdiğini söylemiyor. Ya VoiceOver'ın onun için söyleyecek bir şeyi yok, ya da resim bir süs ve bunu kimse
  bilemiyor.
- Ok Arapçada da solu gösterir, oysa orada geri sağdadır.

Kodu gözden geçiren biri böyle bir satırı bir kez bulur. Yüz ekranın içinde bir sonraki gözden kaçar.

:::sketch lint
:::

## 2. Kurallar {#the-rules}

:::table
| Kural | Ne bulur | Ağırlığı |
| :--- | :--- | :--- |
| `UntaggedControl` | Pantrix'in `tagKey`'i olmayan bir kontrolü | Uyarı |
| `ImageWithoutDescription` | Ne gösterdiğini söylemeyen ya da adı boş olan bir `PantrixImage`. Adı boş olan bir `PantrixIcon` | Uyarı |
| `FixedSide` | Dille birlikte dönmeyen bir yan | Hata |
:::

**`UntaggedControl`** kütüphanenin kontrollerini adlarıyla bilir, `pantrixCommandPalette` da aralarındadır.

- Bazıları yalnızca basılabildiklerinde kontroldür: `onSelect` verilen bir grafik, eylemi olan bir liste satırı, kart ya
  da etiket, bir eylemi, bağı ya da çarpısı olan bir çip. Bunlar verilmezse yalnızca okunurlar ve bulunmazlar.
- `tagKey: nil` bir anahtar değildir. `field:` ile bir forma bağlanan alan ise anahtarını form alanından alır, ayrıca
  istemez.
- Ardında `.pantrixTestTag(_:)` ya da `.accessibilityIdentifier(_:)` olan bir kontrole dokunulmaz, çünkü bir test onu
  bulur. Olaylar bulmaz: bir olay `tagKey`'den yapılan etiketi taşır, başkasını değil.

**`ImageWithoutDescription`** için bir `accessibilityLabel` yeter; süs olan bir resimde bu `nil` olabilir. Resmin
ardındaki bir `.accessibilityLabel(_:)` ya da `.accessibilityHidden(_:)` da yeter. Bir ikon çoğunlukla sözünün yanında
durur; bu yüzden yalnızca adı boşsa bulunur.

**`FixedSide`** üç şey bulur ve yerlerine, dille birlikte döneni söyler:

:::table
| Bulunan | Yerine |
| :--- | :--- |
| `view.leftAnchor`, `view.rightAnchor` | `leadingAnchor`, `trailingAnchor` |
| `label.textAlignment = .left`, `NSTextAlignment.right` | `.natural` |
| `chevron.left`, `arrow.right.circle` gibi simgeler | `chevron.backward`, `arrow.forward.circle` |
:::

Yalnızca geri ya da ileri anlamına gelen simgeler bulunur. `sidebar.left` ve `arrow.left.and.right` olduğu gibi kalır.

## 3. Elle koşturmak {#running-it-by-hand}

Komut, `Tools/`'taki paketin parçasıdır; o paket kütüphaneden ayrıdır ve ondan uygulamaya hiçbir şey geçmez. Swift
Package Manager'ın indirdiği kütüphane kopyasında zaten durur. Kendisi bir paket olan bir uygulamada:

```bash
swift run -c release --package-path .build/checkouts/pantrix-ui-ios/Tools pantrix-lint Sources
```

İlk koşuşta komut, `swift-syntax` ile birlikte derlenir; bu birkaç dakika sürer. Sonrakiler bir saniye alır. Komuta
istediğin kadar dosya ve klasör verirsin.

:::table
| Seçenek | Ne yapar |
| :--- | :--- |
| `--strict` | Her bulgu bir hatadır |
| `--without <rule>` | Bir kuralı dışarıda bırakır |
| `--control <component>` | Uygulamanın kendi kontrolünü de `UntaggedControl`'a uydurur |
| `--exclude <pattern>` | Bir kalıba uyan yolları dışarıda bırakır. Yıldız, her karakter dizisinin yerini tutar: `"*/Generated/*"` |
| `--help` | Kuralları ve seçenekleri sayar |
:::

- **Değer alan bir seçenek her değer için bir kez verilir:** `--control AppButton --control AppField`.
- **Okunmayanlar:** adı `Tests` ile biten klasörler ve uygulamanın kendisinin olmayanlar: `.build`, `build`,
  `DerivedData`, `SourcePackages`, `Pods` ve `Carthage`. Bir `#Preview`'da yalnızca dönmeyen bir yan bulunur.

**Uygulamanın kendi kontrolü.** `PantrixButton`'ı bir `AppButton`'a saran bir uygulamada aynı yanlış bir kat yukarıda
durur. Sarana, içeri ileteceği bir `tagKey` ver ve adını komuta söyle:

```swift
struct AppButton: View {
    let title: String
    var tagKey: String?
    let action: () -> Void

    var body: some View {
        PantrixButton(title, fullWidth: true, tagKey: tagKey, action: action)
    }
}
```

İçindeki `PantrixButton` bir bulgu değildir: anahtar ne çıkarsa çıksın, ona bir anahtar verilmiştir.
`--control AppButton` ile anahtarı olmayan her `AppButton` bulunur.

## 4. Söylediklerini okumak {#reading-what-it-says}

Bir bulgu tek bir satırdır, Xcode'un okuduğu biçimde:

```text
Shop/CartPage.swift:41:9: warning: `PantrixButton` has no `tagKey` and carries no automation tag: neither a test nor the analytics tell it from another [UntaggedControl]
Shop/BackButton.swift:12:15: error: `chevron.left` points one way in every language: `chevron.backward` [FixedSide]
```

Önce dosya, satır ve kolon gelir; sonra ağırlık, neyin yanlış olduğu ve ne yazılacağı, en sonda da kural. Çıkış kodu
nasıl bittiğini söyler:

:::table
| Kod | Anlamı |
| :--- | :--- |
| 0 | Hiçbir şey bulunmadı, ya da yalnızca uyarılar var |
| 1 | Bulguların arasında bir hata var |
| 2 | Komut yanlış çağrıldı: olmayan bir seçenek ya da kural, hiçbir yere çıkmayan bir yol, ya da hiç yol verilmemesi |
:::

## 5. Bir bulguyu geçmek {#letting-a-finding-off}

Bazı bulgular bilerek öyledir. Durdukları yerde ve nedenleriyle geçilirler:

```swift
label.textAlignment = .left  // lint:allow FixedSide: Kod her dilde soldan yazılır.
```

Satırda yer yoksa yorum, bir önceki satırda tek başına durur:

```swift
// lint:allow UntaggedControl: Temanın önizlemesi gerçek bir düğme değil, onu kimse saymaz.
PantrixButton(String(localized: "Örnek"), variant: .outline) {}
```

- **Tek bir satır ve tek bir kural için geçerlidir.** O satır, bulgunun söylediği satırdır: çağrının başladığı yer. Bir
  görünümün ardına yazılan `pantrixCommandPalette`'te bu, görünümün başladığı satırdır.
- **Neden, onun parçasıdır.** Nedeni olmayan bir yorumun kendisi bir bulgudur, `Allowance`.
- **Hiçbir şeyi geçirmeyen bir yorum da öyle.** Düğme anahtarını almış, yorum kalmıştır: o satırdaki bir sonraki yanlışı
  gizlerdi.
- **Bir istisna dosyası yoktur.** Başka bir yerdeki listeyi kimse okumaz ve kurala uyuluyormuş gibi görünür.

Başka bir aracın kuralını anan bir yoruma dokunulmaz.

## 6. Xcode'da {#in-xcode}

Bir derleme adımı, her derlemede bulguları satırlarında gösterir. Hedefin **Build Phases** sekmesinde bir **New Run
Script Phase** ekle ve içine şunu yaz:

```bash
# Kütüphanenin kopyası: uygulamanın klasörünün yanında, uygulamanın aldığı sürümde.
checkout="$SRCROOT/../pantrix-ui-ios"
env -i HOME="$HOME" PATH="$PATH" xcrun swift run -c release \
  --package-path "$checkout/Tools" pantrix-lint "$SRCROOT/Shop"
```

Onunla birlikte iki ayar gerekir:

- Hedefin **User Script Sandboxing** (`ENABLE_USER_SCRIPT_SANDBOXING`) derleme ayarını **No** yap. Korumalı alanda bir
  betik yalnızca kendisi için sayılan dosyaları okur ve komutu derleyemez.
- Adımdaki **Based on dependency analysis** işaretini kaldır. Adımın Xcode'un karşılaştırabileceği bir çıktısı yoktur ve
  her seferinde koşması gerekir.

Betikteki üç şeyin de bir nedeni var:

- **`env -i`** komutu, Xcode'un uygulama için koyduğu değişkenler olmadan başlatır. Onlarla paket uygulama gibi iOS için
  derlenir; oysa bu, Mac'in bir komutudur.
- **`"$SRCROOT/Shop"`** mutlak bir yoldur. Xcode bir bulgunun satırını ancak öyle bir yol verilince açar.
- **Uygulamanın yanındaki kopya** daha sağlam yoldur. Xcode'un kendi indirdiği kopya derived data'da,
  `SourcePackages/checkouts/pantrix-ui-ios` altındadır; o klasörün adını Xcode uydurur ve derived data silinince klasör
  de gider. Bir derleme adımından yeri `${BUILD_DIR%/Build/*}/SourcePackages/checkouts/pantrix-ui-ios`'tur.

Bir uyarı derlemeyi durdurmaz. Bir hata durdurur: `FixedSide` her zaman, `--strict` ile de her bulgu. Kütüphane
güncellendikten sonraki ilk derleme, komutun yeniden derlenmesini bekler.

## 7. Bir derleme sunucusunda {#on-a-build-server}

Orada komut bir uyarıda da başarısız olmalıdır, yoksa uyarıyı kimse okumaz. Bir pakette:

```bash
swift package resolve
swift run -c release --package-path .build/checkouts/pantrix-ui-ios/Tools pantrix-lint --strict Sources
```

Xcode projesi olan bir uygulamada paketleri Xcode'a, adını senin verdiğin bir klasöre indirt:

```bash
xcodebuild -resolvePackageDependencies -project Shop.xcodeproj -scheme Shop -clonedSourcePackagesDirPath .packages
swift run -c release --package-path .packages/checkouts/pantrix-ui-ios/Tools pantrix-lint --strict Shop
```

- **Bir Mac ister:** macOS 15 ya da yenisi ve kütüphanenin derlendiği Xcode. Simülatör istemez.
- **`Tools/.build` klasörünü iki koşu arasında sakla.** Süreyi alan, komutun derlenmesidir.
- **Kurallar kütüphaneyle gelir.** Bir güncelleme yeni bir kontrolü tanıyabilir ve önce bulunmayanı bulabilir. Paketi
  güncelle ve bulgularını aynı değişiklikte düzelt.

Kuralları sonradan alan bir uygulama birer birer başlar: `--strict --without UntaggedControl` öteki ikisini hemen tutar,
anahtarlar da ekran ekran verilir.

## 8. Görmedikleri {#what-it-does-not-see}

Komut kaynakların metnini okur, onlardan ne çıktığını değil:

- **Bir değer.** Boş bir değişken olan bir `accessibilityLabel`, adı bir sabitte duran bir simge, sonunda aynı etiketi
  taşıyan iki kontrol. Boş bir adı ve yinelenen bir etiketi çalışan ekranda [tanılama](/docs/guides/diagnostics) bulur.
- **SwiftUI'ın kendi görünümleri.** Kimliği olmayan bir `Button`'a ve etiketi olmayan bir `Image`'a bakılmaz.
- **Bir anahtarın iyi olup olmadığı.** `tagKey: customer.email` bu komut için bir anahtardır, bir analitik ürünü için
  ise bir kişinin verisi: [olaylar rehberi](/docs/guides/analytics).

## 9. Tuzaklar {#pitfalls}

- **Daha dıştaki bir düzenleyici sayılmaz.** Bir düğmeyi saran yığındaki `.accessibilityIdentifier(_:)`, düğmeyi bulgu
  olarak bırakır. Doğrusu da budur: bir testin bulacağı, yığındır.
- **Bir sarmalayıcı içindekini gizler.** Yalnızca `--control` ile verilen adlara bakılır. Sarmalayıcıyı eklerken
  seçeneği de ekle.
- **Bir kalıp, verildiği hâliyle yolla karşılaştırılır.** Komuta `"$SRCROOT/Shop"` verilince
  `--exclude "Shop/Generated/*"` hiçbir şeyi dışarıda bırakmaz. `"*/Generated/*"` ikisinde de bırakır.
- **İki satır yukarıdaki bir yorum hiçbir şeyi geçirmez.** Neden, bir önceki satıra sığmalıdır.

## 10. Bunu ne tutuyor {#verification}

- `Tools/Tests`'teki `AppLintTests`: her kuralın ne bulduğu ve neye dokunmadığı, ağırlıklar, bir satırın biçimi, geçilen
  bulgular ve okunmayan klasörler. İçlerinden biri kontrollerin listesini kütüphanenin genel API'siyle karşılaştırır;
  böylece `tagKey` alan yeni bir bileşen unutulmaz.
- Demo ve örnek uygulama, bir uyarının da hata sayıldığı `./pantrix lint` ile aynı kurallara uyar. Geçtikleri bulgular
  5. bölümdeki gibi yazılmıştır.
