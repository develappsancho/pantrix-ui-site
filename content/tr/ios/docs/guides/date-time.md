---
title: Tarih ve saat
description: Bu rehber bir uygulamanın günlerini, saatlerini ve anlarını anlatır: seçiciler ve alanlar hangi türleri alır, bir gün ve bir saat nasıl bir an olur, saat dilimi ve yaz saati onlara ne yapar, dile göre nasıl yazılır ve okunurlar, "bugün" nedir, nasıl saklanır ve gönderilirler.
---

## 1. Sorun {#problem}

Foundation'da bunların hepsi için tek bir tür vardır, `Date`; o da bir andır: her yerde aynı olan bir saniye sayısı.
"Gönderildiği an" için doğru türdür. Bir doğum günü, bir son tarih ya da bir açılış saati için yanlış türdür.

- **Bir an her yerde aynı güne düşmez.** İstanbul'da 17 Ekim, gece yarısını yarım saat geçe, Londra'da hâlâ 16 Ekim'dir.
  `Date` olarak tutulan bir doğum günü, başka bir saat diliminde okununca bir gün kayar.
- **SwiftUI'ın `DatePicker`'ı da bir `Date` verir.** Onda seçilen gün yanında bir saat ve cihazın saat dilimiyle gelir;
  uygulama ikisini de ayıklamak zorundadır.
- **Bir gün 86.400 saniye değildir.** Saatin ileri alındığı gün 23, geri alındığı gün 25 saattir.
- **`Calendar.current` kişinindir.** Budist takvimine ayarlı bir iPhone'da 2026 yılı 2569'dur.
- **Bugün biter.** Gece yarısı açık kalan bir ekran, bir şey onu yeniden çizmedikçe dünü bugün diye gösterir.

Kütüphane üçünü ayrı tutar. Bir gün `PantrixDate`'tir, duvardaki saatin gösterdiği bir saat `PantrixTime`'dır, bir an da
`Date` olarak kalır.

:::sketch date-time
:::

## 2. Türler {#the-types}

:::table
| Tür | Nedir | Örnek |
| :--- | :--- | :--- |
| `PantrixDate` | Gregoryen takvimin bir günü; saati ve saat dilimi yoktur | Bir doğum günü, bir son tarih |
| `PantrixDateRange` | İlk ve son günü içinde olan bir gün aralığı | Bir konaklama, bir izin |
| `PantrixTime` | Duvardaki saatin gösterdiği bir saat, 0:00 ile 23:59:59 arası; günü ve saat dilimi yoktur | Bir açılış saati, bir alarm |
| `Date` | Bir an, her yerde aynı | Bir mesajın gönderildiği an |
| `PantrixTimePoint` | Kişinin söylediği gibi bir an: şimdi, şimdiden bir süre uzakta ya da yerinden oynamayan bir an | "15 dakika önce" |
| `PantrixTimeRange` | Böyle iki ucun arası | "Son 15 dakika" |
| `PantrixUTCOffset` | Bir saatin bir anda UTC'den ne kadar ileride olduğu, saniye olarak: bir closure | Bir otelin saati |
| `PantrixClock` | Bir ekranın okuduğu zaman: şimdi ne zaman, hangi farkla | Cihazınki ya da bir testinki |
:::

`PantrixDate`, `PantrixTime` ve `PantrixDateRange` kurulurken denetlenir: 30 Şubat, saat 25 ya da başlamadan biten bir
aralık uygulamayı durdurur. Uygulamanın dışından gelen `parse` ile okunur; `parse` durdurmaz, nil verir.

```swift
let due = PantrixDate(year: 2026, month: 10, day: 31)
due.adding(days: 1)                    // 2026-11-01
due.adding(months: 1)                  // 2026-11-30, ayın son günü
due.dayOfWeek                          // 6: Pazartesi 1, Pazar 7
due < PantrixDate.today()              // günler karşılaştırılır

let stay = PantrixDateRange(start: due, end: due.adding(days: 3))
stay.contains(due)                     // true
stay.end.epochDays - stay.start.epochDays   // 3 gece
```

`adding(months:)` ve `adding(years:)`, gün o ayda yoksa ayın son gününe iner. Geri gitmek her zaman yola çıkılan günü
vermez: 31 Ocak'tan bir ay sonrası 28 Şubat, ondan bir ay öncesi 28 Ocak'tır.

## 3. Gün seçtirmek {#having-a-day-chosen}

İki yolu vardır ve bir formda çoğu zaman ikisi de bulunur: kişinin aradığı gün için bir takvim, bildiği gün için bir
alan.

:::table
| | `PantrixDatePicker` | `PantrixDateTextField` |
| :--- | :--- | :--- |
| Nedir | Koyduğun yerde duran bir takvim | Takvimi açan düğmesi olan bir metin alanı |
| Neye uyar | Bir teslim günü, bir konaklama | Bir doğum günü, bir sözleşmenin başı |
| Bağı | `PantrixDate?`, bir aralık için `PantrixDateRange?` | `PantrixDate?` |
:::

```swift
struct DeliveryForm: View {
    @State private var delivery: PantrixDate?
    @State private var leave: PantrixDateRange?

    var body: some View {
        PantrixToday { today in
            PantrixDateTextField(
                value: $delivery,
                label: String(localized: "Teslim günü"),
                minDate: today.adding(days: 1),
                maxDate: today.adding(months: 1),
                isDateEnabled: { $0.dayOfWeek <= 5 },
                tagKey: "delivery"
            )
        }
        PantrixDatePicker(selectedRange: $leave, tagKey: "leave")
    }
}
```

- **Sınırlar.** `minDate` ile `maxDate` seçilebilen ilk ve son gündür, `isDateEnabled` aradakilerden bazılarını dışarıda
  bırakır. Takvimde o günler soluktur. Yazılan bir günde neyin yanlış olduğunu alan kutusunun altında söyler.
- **Bir aralık.** İlk basış ilk günü, ikincisi son günü seçer. İlk günden önceki bir güne basmak aralığı oradan yeniden
  başlatır. Bağ, ikisi de seçilince yazılır.
- **Kutu.** `PantrixDateFilledTextField` aynı alandır; etiketi kutunun içindedir.
- **Takvimin neyde açıldığı.** Başka bir şey söylemezsen `presentation` `.adaptive`'dir: telefon kadar dar bir pencerede
  bir sheet, daha geniş bir pencerede kutunun altında bir popover.
- **Haftanın ilk günü.** Dilinkidir, `theme.locale.firstDayOfWeek`: Türkçede Pazartesi, Arapçada Cumartesi, öteki bütün
  dillerde Pazar. `firstDayOfWeek` onu tek bir takvim için değiştirir. Bütün uygulama için nasıl değiştirileceği
  [dil rehberinde](/docs/guides/language).

## 4. Yazılan ve yapıştırılan {#what-is-typed-and-pasted}

Tarih alanı yalnızca rakam alır. Parçaların arasındaki ayraç kendiliğinden gelir: `18102026` Türkçede `18.10.2026`,
`10182026` Amerikan İngilizcesinde `10/18/2026` görünür. Her yazının rakamları alınır ve dilin kendi rakamlarıyla
gösterilir.

Sıra ve ayraç temanın dilinden ve bölgesinden gelir, `PantrixDateFieldFormat.of(_:)` ile:

:::table
| Dil | Görünüşü | Biçim |
| :--- | :--- | :--- |
| Türkçe, Almanca, Rusça, Lehçe | `18.10.2026` | `.dayMonthYearDots` |
| Britanya'nın ve başka çoğu yerin İngilizcesi, Fransızca, İspanyolca, Arapça | `18/10/2026` | `.dayMonthYearSlashes` |
| Amerikan İngilizcesi, bölgesiz İngilizce | `10/18/2026` | `.monthDayYearSlashes` |
| Kanada İngilizcesi, İsveççe, kütüphanenin sırasını bilmediği bir dil | `2026-10-18` | `.iso` |
:::

`format` bir alana başkasını verir. Bir sözleşmedeki gibi asla yanlış okunmaması gereken bir gün için `.iso` her dilde
aynı okunur.

**Yapıştırılan bir gün** yazıldığı gibi okunur: önce alanın sırasıyla, olmazsa yılı başta. Türkçe bir alana yapıştırılan
`2026-10-18` `18.10.2026` olur. İki haneli bir yıl bugünün çevresindeki yüz yıldandır: 80 yıl öncesinden 19 yıl
sonrasına. Böyle okunmayan bir metin, örneğin günü başa koyan bir alanda `10/18/2026`, rakamlarıyla girer ve alan böyle
bir gün olmadığını söyler. Hangi parçanın ay olduğunu tahmin etmez.

**Gün tamamlanana kadar değer nil'dir.** Alan boşken, yarımken ya da almadığı bir gün tutarken `value` nil'dir, yazılan
da ekranda kalır. Boş bir alanı yarım yazılmış olandan ayırmak için bir `PantrixDateTextFieldState` tut ve alana
`state:` olarak ver. `date`'i gün, `text`'i o âna kadar yazılan rakamlardır.

Bir formda alan `field:` alır. Gün olmayan rakamlar değeri nil bıraktığı için onları `PantrixRule.required(_:)` yakalar.
Saat alanı da `PantrixTimeTextFieldState` ve onun `time`'ı ile aynı şekilde çalışır.

## 5. Saat seçtirmek {#having-a-time-chosen}

`PantrixTimePicker` bir saati kolonlardan seçtirir, `PantrixTimeTextField` yazdırır: `930` `09:30` olur; `14:30`,
`14.30`, `1430` ve `2:30 PM` yapıştırılınca okunur. İkisi de bir `PantrixTime?` alır.

```swift
struct OpeningField: View {
    @State private var opens: PantrixTime?

    var body: some View {
        PantrixTimeTextField(
            value: $opens,
            label: String(localized: "Açılış saati"),
            minTime: PantrixTime(hour: 7, minute: 0),
            maxTime: PantrixTime(hour: 22, minute: 0),
            minuteStep: 15,
            is24Hour: Locale.autoupdatingCurrent.countsTwentyFourHours,
            tagKey: "opens"
        )
    }
}

extension Locale {
    /// Bu yerel ayarın saati yirmi dört saatlik mi.
    var countsTwentyFourHours: Bool { hourCycle == .zeroToTwentyThree || hourCycle == .oneToTwentyFour }
}
```

- **Gece yarısını geçmek.** `minTime` `maxTime`'dan sonraysa saatler gece yarısını geçer: 22:00–06:00 bir gecedir.
- **Adım seçicinindir.** `minuteStep` seçicinin dakika kolonunu belirler. Aradaki bir dakika yine de yazılabilir.
- **12 mi 24 mü, sen söylersin.** Başka bir şey söylemezsen `is24Hour` her dilde `true`'dur. Kütüphane kişinin ayarını
  okumaz. Yukarıdaki `countsTwentyFourHours` okur: geçerli yerel ayarın `hourCycle`'ı cihazın Ayarlar'ındaki 24 saat
  anahtarını izler; kişi ona dokunmadıysa bölgenin alışkanlığını verir.

Saatin kendisi değişmez: `10:00 PM`, nasıl gösterilirse gösterilsin `PantrixTime(hour: 22, minute: 0)`'dır.

## 6. Dilde yazmak {#writing-them-in-the-language}

Günleri ve saatleri temanın sözleri yazar; dilin sırasıyla, adlarıyla ve rakamlarıyla:

```swift
let strings = theme.strings
PantrixText(strings.date(day: day.day, month: day.month, year: day.year))
PantrixText(strings.time(hour: time.hour, minute: time.minute, is24Hour: false))
```

:::table
| Çağrı | İngilizce | Türkçe | Arapça |
| :--- | :--- | :--- | :--- |
| `date(day:month:year:)` | `Oct 17, 2026` | `17 Eki 2026` | `١٧ أكتوبر ٢٠٢٦` |
| `fullDate(day:month:year:)` | `October 17, 2026` | `17 Ekim 2026` | `١٧ أكتوبر ٢٠٢٦` |
| `longDate(day:month:year:)` | `Saturday, October 17, 2026` | `17 Ekim 2026 Cumartesi` | `السبت، ١٧ أكتوبر ٢٠٢٦` |
| `dayMonth(day:month:)` | `Oct 17` | `17 Eki` | `١٧ أكتوبر` |
| `time(hour:minute:is24Hour:)`, 12 saatlik | `2:05 PM` | `ÖS 2:05` | `٢:٠٥ م` |
| `clock(hour:minute:)` | `14:05` | `14:05` | `١٤:٠٥` |
:::

Sürelerin kendi sözleri vardır, `theme.strings.timeWords`: `ago(2, .hours, approximate: true)` "~ 2 saat önce"dir. Orada
her dil kendi dilbilgisiyle sayar.

Kütüphanenin yazmadığı bir biçim için anı Foundation'la biçimle ve ona temanın dilini ver:
`moment.formatted(.dateTime.weekday().hour().locale(Locale(identifier: theme.locale.languageTag)))`.

## 7. Saat dilimleri ve yaz saati {#time-zones-and-daylight-saving}

Bir gün ve bir saat ancak bir yerin saatine göre bir an olur. Yer söylenmezse cihazın saati alınır:

```swift
let moment = day.at(time)                                  // cihazın saatiyle
let back = (PantrixDate(moment), PantrixTime(moment))      // orada gösterdiği gün ve saat
```

Başka bir yer için onun saatinin farkını ver. Fark mevsimle değiştiği için bir sayı değil, bir closure'dır:

```swift
extension TimeZone {
    /// Bu saat diliminin saatleri bir anda UTC'den ne kadar ileride.
    var utcOffset: PantrixUTCOffset { { moment in TimeInterval(secondsFromGMT(for: moment)) } }
}

extension Flight {
    /// Uçağın kalktığı an: günü ve saati havaalanının saatiyle yazılıdır.
    var departure: Date { day.at(time, offsetAt: airport.utcOffset) }
}
```

Bir anın orada düştüğü gün `PantrixDate(moment, offset: zone.utcOffset(moment))`'tir.

Saatlerin değiştirildiği yerlerde yılın iki gecesi ötekilere benzemez:

- **Atlanan bir saat.** Saat ikinin üç olduğu yerde 02:30 yoktur. İstenen saat değişiklikten ne kadar sonraysa `at` o
  kadar sonraki anı verir: 03:30.
- **İki kez gelen bir saat.** Saat üçün yeniden iki olduğu yerde 02:30 iki kez gelir. `at` ilkini verir.

## 8. Bugün ve ekranın saati {#today-and-the-clock-of-a-screen}

`PantrixToday` içeriğine günü verir ve onu gece yarısı gelince, kişi cihazın saatini değiştirince ve başka bir saat
dilimine geçince yeniden çizer. Bir sınırın ya da bir sözün bugüne bağlı olduğu her yerde onu kullan, 3. bölümdeki gibi.

`PantrixDate.today()` cihazı bir kez okur. Yapılıp biten bir hesaba uyar, bir ekrana uymaz.

Bir ekranın okuduğu, SwiftUI'ın ortamındaki `pantrixClock`'tur: sen başkasını koymadıkça cihazınki. `PantrixToday`,
takvimin halkası, saat alanının seçicisinin açıldığı saat, Elastic tarih seçicinin aralıkları ve bir grafiğin anları hep
onu okur. Başka bir yer için olan uygulama onu bir kez koyar:

```swift
ReceptionScreen()
    .environment(\.pantrixClock, PantrixClock(now: { Date() }, utcOffset: hotel.utcOffset))
```

Birkaç yeri birlikte gösteren bir ekranda tek bir takvim kendi gününü `today` ile de alır.

## 9. Saatle birlikte kayan aralıklar {#ranges-that-move-with-the-clock}

"Son 15 dakika" iki an değildir. Her okunuşunda başka bir aralıktır. `PantrixElasticDatePicker` böyle bir aralığı
seçtirir, `resolve()` onu şimdi olduğu iki ana çevirir:

```swift
struct Dashboard: View {
    @State private var range = PantrixTimeRange(start: .relative(-15, .minutes), end: .now)
    @State private var recent = PantrixRecentRanges()

    var body: some View {
        PantrixElasticDatePicker(
            range: $range,
            recentlyUsed: recent,
            onRefresh: { try await load(range) },
            tagKey: "dashboard"
        )
        .task(id: range) { try? await load(range) }
    }

    private func load(_ range: PantrixTimeRange) async throws {
        guard let moments = range.resolve() else { return }
        try await fetchEvents(from: moments.lowerBound, to: moments.upperBound)
    }
}
```

- **Her yüklemede çöz.** Bir kez okunup saklanan iki an kaymaz. `onRefresh` Yenile'ye basılınca çalışır; değişen bir
  aralığı uygulama yükler, burada `task(id:)` ile.
- **Yuvarlama.** `.relative(-1, .days, roundTo: .days)` dündür, gece yarısından başlayarak. Bir aralığın sonunda
  yuvarlanan uç biriminin son milisaniyesidir; bugün 00:00:00.000 ile 23:59:59.999 arasıdır.
- **Birimler.** Saniye, dakika ve saat geçen süredir. Gün, hafta, ay ve yıl takvimindir; saatlerin değiştirildiği bir
  gecede de öyle.
- **Bir adreste.** `range.toDateMath()` `now-15m` ve `now` yazar, bir arama sunucusunun sorgusunun aldığı gibi;
  `PantrixTimePoint.parseDateMath(_:)` onları geri okur.

## 10. Saklamak ve göndermek {#storing-and-sending}

Her birini ne ise o olarak, ISO 8601 ile yaz:

:::table
| Ne | Yazılışı | Okunuşu |
| :--- | :--- | :--- |
| Bir gün | `day.description`: `2026-10-17` | `PantrixDate.parse(_:)` |
| Bir saat | `time.description`: `14:05` | `PantrixTime.parse(_:)` |
| Bir an | `moment.formatted(.iso8601)`: `2026-10-17T11:15:00Z` | `Date(_:strategy:)`, `.iso8601` ile |
| Veritabanında sıralanacak ve karşılaştırılacak bir gün | `day.epochDays` | `PantrixDate(epochDays:)` |
:::

Kütüphanenin türleri `Codable` değildir. Gönderilen gövde onların metinlerini tutar, geri gelen denetlenir:

```swift
struct BookingBody: Codable {
    let arrival: String
    let departure: String

    init(_ stay: PantrixDateRange) {
        arrival = stay.start.description
        departure = stay.end.description
    }

    /// Konaklama; bir konaklama yazmayan gövde için nil.
    var stay: PantrixDateRange? {
        guard let start = PantrixDate.parse(arrival), let end = PantrixDate.parse(departure), start <= end else {
            return nil
        }
        return PantrixDateRange(start: start, end: end)
    }
}
```

Bir yerde olacak bir şey, bir uçuş ya da bir randevu, bir gün, bir saat ve saat diliminin adı (`Europe/Istanbul`) olarak
saklanır ve gerektiğinde bir ana çevrilir. Önceden hesaplanmış bir an, ülke kurallarını değiştirince yanlış olur.

## 11. Kütüphanenin yapmadıkları {#limits toc="11. Yapmadıkları"}

- **Adı olan saat dilimleri.** Kütüphane farkları bilir. Adlar ve kurallar `TimeZone`'undur. Elastic tarih seçicinin
  `timeZoneName`'i yalnızca verilen adı gösterir.
- **Başka takvimler.** Günler Gregoryen takvimindir.
- **Serbest metin okumak.** "17 Ekim" ya da "yarın" tarih alanında okunmaz. `parse` yalnızca ISO 8601 okur.
- **Göreli günler.** Tek başına bir gün "dün" diye yazılmaz.

## 12. Tuzaklar {#pitfalls}

- **Alanın almadığı bir değer kaybolur.** Sınırlarının dışında bir gün verilen `PantrixDateTextField` onu hatasıyla
  gösterir ve bağı nil yapar. Onu saklanan bir günün tek kopyasına bağlama.
- **`PantrixDate.today()` ekranın saatini okumaz.** `PantrixTime.now()` da okumaz. Bir görünümde `PantrixToday`'i ya da
  `@Environment(\.pantrixClock)`'u oku; yoksa saati ayarlayan bir test iki ayrı gün görür.
- **`Calendar.current`'tan çıkan bir gün.** Yılı kişinin takviminindir. Bir andan gün yapmak için
  `PantrixDate(_:offset:)` kullan.
- **Kişi için yazılan, sunucu için yazılan değildir.** `description`'ı gönder, `theme.strings`'in yazdığını asla.
- **Tarih matematiğinin iki saati vardır.** `toDateMath()` bir anı cihazın farkıyla yazar, `+03:00`;
  `toDateMath { _ in 0 }` her cihazda aynı metni yazar. Bir arama sunucusu tek başına bir günü, `2026-10-17`'yi, UTC'de
  okur, `parseDateMath` duvardaki saatle: sunucunun yazdığı bir metin için ona `{ _ in 0 }` ver.

## 13. Test etmek {#testing}

Ekrana yerinde duran bir saat ver. `PantrixTestTheme`, bir testin `advance(by:)` ile ilerlettiği bir `PantrixTestClock`,
`PantrixPreviewTheme` bir `PantrixClock` alır:

```swift
#Preview("Yılın son gününde") {
    let evening = PantrixDate(year: 2026, month: 12, day: 31).at(PantrixTime(hour: 23, minute: 59)) { _ in 0 }
    PantrixPreviewTheme(clock: PantrixClock(now: { evening }, utcOffset: { _ in 0 })) { BookingScreen() }
}
```

Bir günden hesaplananın görünüme ihtiyacı yoktur. Testin çalıştığı makineninki olmayan bir fark seç: aynısı olursa,
yanlışlıkla cihazın saatini okuyan bir kod da geçer.

```swift
@Test func `the first night is tomorrow by the hotel's clock`() throws {
    let now = try Date("2026-10-23T21:30:00Z", strategy: .iso8601)
    let clock = PantrixClock(now: { now }, utcOffset: { _ in 14 * 3600 })
    #expect(clock.today() == PantrixDate(year: 2026, month: 10, day: 24))
    #expect(firstNight(by: clock) == PantrixDate(year: 2026, month: 10, day: 25))
}
```

Saatlerin değiştirildiği geceler de aynı şekilde, ana göre değişen bir farkla test edilir.

## 14. Bunları tutan {#verification}

- `DateTests` ve `TimePointTests`: günler, saatler, aralarındaki anlar, saatlerin değiştirildiği geceler, tarih
  matematiği.
- `LanguageTests` ve `TimeWordsTests`: İngilizcede, Türkçede ve Arapçada nasıl yazıldıkları.
- `DateDigitsTests` ve `TimeDigitsTests`: dile göre biçimler, yazılan ve yapıştırılan.
- `CalendarMonthTests`, `TimeColumnsTests` ve `ElasticWordsTests`: seçicilerin sundukları ve söyledikleri.
- `DatePickerTests`, `DateFieldTests` ve `ElasticDatePickerTests`: bileşenler bir ekranda.
- `ThemeTests`: `PantrixToday` ve ekranın saati.

Demo'da "Tarih ve Saat" bölümünün yedi bileşenin her biri için bir sayfası vardır. "Ekranın saati" ile "Başka bir yerin
bugünü" tarih seçicinin sayfasındadır.
