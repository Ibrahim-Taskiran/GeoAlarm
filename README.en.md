<h1 align="center">GeoAlarm</h1>

<p align="center">
  🇹🇷 <a href="README.md">Türkçe</a> · 🇬🇧 <b>English</b>
</p>

<p align="center">
  <b>A location-based alarm for Android that rings when you get close to your destination.</b><br>
  Fall asleep on the bus or train and still catch your stop.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84?logo=android&logoColor=white" alt="Platform: Android 7.0 or later">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?logo=kotlin&logoColor=white" alt="Language: Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?logo=jetpackcompose&logoColor=white" alt="UI: Jetpack Compose">
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-blue" alt="License: MIT"></a>
</p>

---

## How it works

Pick a destination on the map, set the alarm distance and put your phone away. GeoAlarm tracks the distance in the background. When you enter the chosen radius, it alerts you with sound, vibration and a notification, and keeps ringing until you stop it.

## Features

- **Pick a target on the map:** long-press the destination. The alarm area is drawn as a circle.
- **Adjustable distance:** from 100 m to 5 km, in 100 m steps.
- **Background tracking:** a foreground service keeps running with the screen off. The remaining distance is shown in the notification.
- **Rings in silent mode:** the sound loops on the phone's alarm channel. If no alarm sound is set, the ringtone or notification sound is tried.
- **Control from the notification:** cancel tracking or stop the alarm without opening the app.
- **Recovers from dropouts:** if no location arrives for 30 seconds, the location request is renewed automatically.
- **Dark interface:** Material 3 with a dark map style.

## Usage

The interface is in Turkish; button labels are given in parentheses.

1. Open the app and grant the location and notification permissions (**İzin Ver**).
2. Tap the location button in the top right corner. Your current location is required to start the alarm.
3. **Long-press** the destination on the map.
4. Choose the alarm distance with the slider in the bottom panel.
5. Tap start (**Alarmı Başlat**).
6. When the alarm rings, tap stop (**Alarmı Durdur**).

## Installation

### Requirements

| Item | Version |
| --- | --- |
| Android Studio | Otter 3 Feature Drop (2025.2.3) or later |
| JDK | 17 or later (the one bundled with Android Studio works) |
| Android SDK | Platform 36.1; the app runs on Android 7.0 (API 24) and later |
| Google Maps API key | Maps SDK for Android |

### Steps

1. Clone the repository:

   ```bash
   git clone https://github.com/Ibrahim-Taskiran/GeoAlarm.git
   cd GeoAlarm
   ```

2. Get a key for **Maps SDK for Android** from the [Google Cloud Console](https://console.cloud.google.com/). Add it to `local.properties` in the project root:

   ```properties
   MAPS_API_KEY=YOUR_API_KEY_HERE
   ```

   This file is not tracked by Git; the key is added to the manifest at build time. Without a key the app builds, but the map stays blank. Restrict the key to the package name `com.ibrahim.geoalarm` and your SHA-1 fingerprint.

3. Open the project in Android Studio and press **Run**, or build from the command line:

   ```bash
   ./gradlew assembleDebug
   ```

   The APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

> `app/google-services.example.json` is only a format sample for anyone who wants to add Firebase. The build does not use Firebase.

## Project structure

| File | Role |
| --- | --- |
| `MainActivity.kt` | Map, bottom panel, permission screen and alarm buttons |
| `LocationService.kt` | Foreground service: requests a location every 5 seconds, measures the distance and triggers the alarm once at the threshold |
| `AlarmHelper.kt` | Alarm sound, vibration and notifications |
| `ui/theme/` | Colors, typography and the Material 3 theme |

**Built with:** Kotlin, Jetpack Compose, Material 3, Maps Compose 8.1.0, Play Services Location 21.3.0, Lifecycle Service 2.10.0.

## Permissions and privacy

GeoAlarm has no server. The app does not store your location or send it anywhere. Google Play Services provides the map and the location service.

| Permission | Why |
| --- | --- |
| `ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` | Measure the distance to the destination |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_LOCATION` | Keep tracking with the screen off |
| `ACCESS_BACKGROUND_LOCATION` | Declared in the manifest; the app does not currently request it |
| `POST_NOTIFICATIONS` | Tracking and alarm notifications (Android 13+) |
| `VIBRATE` | Vibration |
| `INTERNET` | Load the map |

## Known limits

- Distance is measured in a straight line, not along the road. Choose a larger alarm distance when travelling fast.
- Where GPS is weak, such as in metros and tunnels, the alarm may be late or may not ring.
- Tracking does not resume by itself after the phone restarts.
- One destination is tracked at a time. The interface is in Turkish only.

## Contributing

Open an [issue](https://github.com/Ibrahim-Taskiran/GeoAlarm/issues) for bugs and suggestions, or fork the repository and send a pull request.

## License

[MIT](LICENSE)
