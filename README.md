<h1 align="center">GeoAlarm</h1>

<p align="center">
  🇹🇷 <b>Türkçe</b> · 🇬🇧 <a href="README.en.md">English</a>
</p>

<p align="center">
  <b>Hedefe yaklaşınca çalan konum bazlı Android alarmı.</b><br>
  Otobüste ya da trende uyuyakalsanız bile durağınızı kaçırmayın.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84?logo=android&logoColor=white" alt="Platform: Android 7.0 ve üzeri">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Dil: Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="Arayüz: Jetpack Compose">
  <a href="LICENSE"><img src="https://img.shields.io/badge/Lisans-MIT-blue" alt="Lisans: MIT"></a>
</p>

---

## Nasıl çalışır?

Haritada hedefi seçersiniz, alarm mesafesini ayarlarsınız ve telefonu cebinize koyarsınız. GeoAlarm hedefe olan mesafeyi arka planda izler. Seçtiğiniz mesafeye girdiğinizde ses, titreşim ve bildirimle uyarır; siz durdurana kadar çalar.

## Özellikler

- **Haritadan hedef seçimi:** hedef noktaya uzun basmanız yeterli. Alarm alanı haritada daire olarak görünür.
- **Ayarlanabilir mesafe:** 100 m ile 5 km arasında, 100 m adımlarla.
- **Arka planda takip:** ön plan servisi sayesinde ekran kapalıyken de sürer. Kalan mesafe bildirimde görünür.
- **Sessiz modda da çalar:** ses, telefonun alarm kanalından döngüde verilir. Alarm sesi seçili değilse zil ya da bildirim sesi denenir.
- **Bildirimden kontrol:** uygulamayı açmadan takibi iptal edebilir ya da alarmı durdurabilirsiniz.
- **Kopmaya dayanıklı:** 30 saniye konum gelmezse konum isteği otomatik yenilenir.
- **Koyu arayüz:** Material 3 ve koyu harita stili.

## Kullanım

1. Uygulamayı açın, konum ve bildirim izinlerini verin.
2. Sağ üstteki konum düğmesine basın. Alarmı başlatmak için mevcut konumunuz gerekir.
3. Haritada hedefe **uzun basın**.
4. Alt paneldeki kaydırıcıyla alarm mesafesini seçin.
5. **Alarmı Başlat**'a basın.
6. Alarm çalınca **Alarmı Durdur**'a basın.

## Kurulum

### Gereksinimler

| Gereken | Sürüm |
| --- | --- |
| Android Studio | Otter 3 Feature Drop (2025.2.3) ya da üzeri |
| JDK | 17 ya da üzeri (Android Studio ile gelen yeterli) |
| Android SDK | Platform 36.1; uygulama Android 7.0 (API 24) ve üzerinde çalışır |
| Google Maps API anahtarı | Maps SDK for Android |

### Adımlar

1. Repoyu klonlayın:

   ```bash
   git clone https://github.com/Ibrahim-Taskiran/GeoAlarm.git
   cd GeoAlarm
   ```

2. [Google Cloud Console](https://console.cloud.google.com/) üzerinden **Maps SDK for Android** için anahtar alın. Proje kökündeki `local.properties` dosyasına ekleyin:

   ```properties
   MAPS_API_KEY=YOUR_API_KEY_HERE
   ```

   Bu dosya Git'e girmez, anahtar derleme sırasında manifeste eklenir. Anahtar yoksa uygulama derlenir ama harita boş görünür. Anahtarı `com.ibrahim.geoalarm` paket adı ve SHA-1 imzanızla sınırlayın.

3. Projeyi Android Studio'da açıp **Run**'a basın ya da komut satırından derleyin:

   ```bash
   ./gradlew assembleDebug
   ```

   APK `app/build/outputs/apk/debug/app-debug.apk` yoluna yazılır.

> `app/google-services.example.json` yalnızca Firebase eklemek isteyenler için biçim örneğidir. Derleme Firebase kullanmaz.

## Teknik yapı

| Dosya | Görev |
| --- | --- |
| `MainActivity.kt` | Harita, alt panel, izin ekranı ve alarm düğmeleri |
| `LocationService.kt` | Ön plan servisi: 5 saniyede bir konum ister, mesafeyi ölçer, eşikte alarmı bir kez tetikler |
| `AlarmHelper.kt` | Alarm sesi, titreşim ve bildirimler |
| `ui/theme/` | Renkler, tipografi ve Material 3 teması |

**Kullanılanlar:** Kotlin, Jetpack Compose, Material 3, Maps Compose 8.1.0, Play Services Location 21.3.0, Lifecycle Service 2.10.0.

## İzinler ve gizlilik

GeoAlarm'ın sunucusu yoktur. Uygulama konumunuzu kaydetmez ve bir yere göndermez. Harita ve konum hizmetini Google Play Hizmetleri sağlar.

| İzin | Neden |
| --- | --- |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | Hedefe olan mesafeyi ölçmek |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_LOCATION` | Ekran kapalıyken takibi sürdürmek |
| `ACCESS_BACKGROUND_LOCATION` | Manifestte tanımlıdır, uygulama şu an bu izni istemez |
| `POST_NOTIFICATIONS` | Takip ve alarm bildirimi (Android 13+) |
| `VIBRATE` | Titreşim |
| `INTERNET` | Haritayı yüklemek |

## Bilinen sınırlar

- Mesafe kuş uçuşu ölçülür, yol mesafesi değildir. Hızlı yolculukta daha geniş bir alarm mesafesi seçin.
- Metro ve tünel gibi GPS'in zayıf olduğu yerlerde alarm gecikebilir ya da çalmayabilir.
- Telefon yeniden başlatılırsa takip kendiliğinden sürmez.
- Aynı anda tek hedef izlenir. Arayüz yalnızca Türkçedir.

## Katkı

Hata bildirimi ve öneri için [issue](https://github.com/Ibrahim-Taskiran/GeoAlarm/issues) açabilir, değişiklik için repoyu fork edip pull request gönderebilirsiniz.

## Lisans

[MIT](LICENSE)
