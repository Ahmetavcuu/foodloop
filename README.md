# FoodLoop

FoodLoop, evdeki gıda israfını azaltmak için geliştirilmiş bir mobil uygulamadır. Aldığın ürünleri son kullanma tarihleriyle birlikte kaydedersin; uygulama tarihi yaklaşan ürünleri öne çıkarır, seni bildirimle uyarır ve çöpe giden ürünleri neden çöpe gittiğiyle birlikte analiz ederek alışveriş alışkanlıkların için öneriler sunar.

Uygulama **Kotlin Multiplatform** ve **Compose Multiplatform** ile yazılmıştır. Aynı Kotlin kodu hem **Android** hem **iPhone (iOS)** üzerinde çalışır.

## Özellikler

### Ürün takibi
- Ürün adı, kategori, adet ve son kullanma tarihi ile ürün ekleme
- Tarih seçici ve hızlı seçim butonları (+3, +7, +14, +30 gün)
- Ürünler son kullanma tarihine göre sıralanır, en acil ürün en üstte görünür

### Öncelik ve uyarılar
- Her ürün kalan güne göre renklendirilir:

| Renk | Durum | Kalan süre |
|---|---|---|
| Koyu kırmızı | Tarihi geçti | 0 günden az |
| Kırmızı | Acil | 0-1 gün |
| Turuncu | Yakında | 2-3 gün |
| Sarı | Bu hafta | 4-7 gün |
| Yeşil | Güvende | 7 günden fazla |

- Ana ekranın üstünde kaç ürünün yakında bozulacağını gösteren özet kartı
- Son kullanma tarihinden **2 gün önce** ve **son gün** saat 09:00'da bildirim

### İsraf kaydı
- Her ürün **Tükettim** veya **Çöpe attım** olarak kapatılır
- Çöpe atılan ürün için neden seçilir:
  - Fazla aldım
  - Unuttum
  - Bozuldu
  - Beğenmedim
  - Tarihi geçti

### Analiz ve öneriler
- **Haftalık** ve **aylık** analiz
- Tüketilen ve çöpe giden ürün miktarı, israf oranı
- En çok çöpe giden ürünler
- En çok tüketilen ürünler
- Çöpe gitme nedenlerinin dağılımı
- Kategoriye göre israf
- Önceki dönemle karşılaştırma
- Verilere göre kişisel öneriler, örneğin:
  - "Süt ürününü fazla alıyorsun. Bir sonraki alışverişte daha az ya da daha küçük paket al."
  - "Unutulan ürünler çok. Ana ekrandaki turuncu ve kırmızı ürünleri her gün kontrol et."

## Kullanılan teknolojiler

| Teknoloji | Kullanım amacı |
|---|---|
| Kotlin Multiplatform | Android ve iOS için ortak kod |
| Compose Multiplatform | Ortak kullanıcı arayüzü |
| Room | Yerel veritabanı |
| kotlinx-datetime | Tarih hesaplamaları |
| WorkManager | Android bildirim zamanlama |
| UserNotifications | iOS bildirim zamanlama |
| GitHub Actions | iOS uygulamasını (.ipa) bulutta derleme |

## Proje yapısı

```
FoodLoop
├── androidApp                  Android uygulamasının giriş noktası
├── iosApp                      iOS uygulamasının giriş noktası (Xcode projesi)
├── shared
│   └── src
│       ├── commonMain          Android ve iOS ortak kodu
│       │   ├── analysis        Haftalık/aylık analiz ve öneriler
│       │   ├── data            Veritabanı, ürün modeli, repository
│       │   ├── reminder        Bildirim zamanlarının hesaplanması
│       │   └── ui              Ekranlar
│       ├── androidMain         Android'e özel kod (veritabanı, bildirim)
│       └── iosMain             iOS'a özel kod (veritabanı, bildirim)
└── .github/workflows           iOS derleme otomasyonu
```

## Android'de çalıştırma

1. Projeyi Android Studio ile aç.
2. Gradle senkronizasyonunun bitmesini bekle.
3. Üstteki çalıştırma yapılandırmasından **androidApp** ve bir emülatör ya da Android telefon seç.
4. **Run** butonuna bas.

## iPhone'a yükleme

iOS derlemesi Mac gerektirdiği için proje GitHub Actions üzerinde, GitHub'ın macOS sunucusunda derlenir.

1. Repo'da **Actions** sekmesini aç, **iOS IPA** iş akışının bitmesini bekle.
2. Çalışmanın sayfasındaki **Artifacts** bölümünden `FoodLoop-ipa` dosyasını indir ve içinden `FoodLoop.ipa` dosyasını çıkar.
3. Windows bilgisayara Apple'ın sitesinden **iTunes** ve **iCloud**, ardından **Sideloadly** kur.
4. iPhone'u kabloyla bağla, `FoodLoop.ipa` dosyasını Sideloadly'ye sürükle, Apple ID ile giriş yapıp **Start**'a bas.
5. iPhone'da **Ayarlar > Genel > VPN ve Cihaz Yönetimi** bölümünden Apple ID'ye güven.
6. **Ayarlar > Gizlilik ve Güvenlik > Geliştirici Modu**'nu aç.

Ücretsiz Apple ID ile yüklenen uygulama 7 gün çalışır; süre dolunca aynı adımlarla tekrar yüklenir. Veriler silinmez.

## Geliştirici

Ahmet Avcu
