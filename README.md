<a name="top"></a>

<div align="center">
  <img src="fastlane/metadata/android/en-US/images/featureGraphic.png" alt="Expressive Bypass Showcase" width="100%" />

  <h1>Expressive Bypass</h1>

  <p><strong>Never miss a critical call — even in Silent, Vibrate, or Do Not Disturb mode.</strong></p>

  <p>
    A lightweight Android emergency call-bypass utility built with <strong>Kotlin</strong>, <strong>Jetpack Compose</strong>, and <strong>Material 3 Expressive</strong>.<br />
    100% local-first. No accounts, no ads, no tracking.
  </p>

  <p>
    <a href="https://github.com/bodyaant/Expressive-Bypass/releases/latest">
      <img src="https://img.shields.io/github/v/release/bodyaant/Expressive-Bypass?style=for-the-badge&logo=github&label=Release&color=6750A4&labelColor=1a1a1a" alt="Latest Release" />
    </a>
    <a href="https://github.com/bodyaant/Expressive-Bypass/releases">
      <img src="https://img.shields.io/github/downloads/bodyaant/Expressive-Bypass/total?style=for-the-badge&logo=github&label=Downloads&color=625B71&labelColor=1a1a1a" alt="Total Downloads" />
    </a>
    <img src="https://img.shields.io/badge/Android-14%2B_(API_34%2B)-3DDC84?style=for-the-badge&logo=android&logoColor=white&labelColor=1a1a1a" alt="Android 14+ (API 34+)" />
  </p>

  <p>
    <img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/Android/android2.svg" alt="Android" />&nbsp;&nbsp;
    <img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/Kotlin/kotlin2.svg" alt="Kotlin" />&nbsp;&nbsp;
    <img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/JSON/json2.svg" alt="JSON Storage" />&nbsp;&nbsp;
    <a href="LICENSE"><img src="https://ziadoua.github.io/m3-Markdown-Badges/badges/LicenceGPLv3/licencegplv32.svg" alt="GNU GPL v3" /></a>&nbsp;&nbsp;
    <a href="https://github.com/bodyaant/Expressive-Bypass/stargazers"><img src="https://m3-markdown-badges.vercel.app/stars/7/2/bodyaant/Expressive-Bypass" alt="GitHub Stars" /></a>&nbsp;&nbsp;
    <a href="https://github.com/bodyaant/Expressive-Bypass/issues"><img src="https://m3-markdown-badges.vercel.app/issues/7/2/bodyaant/Expressive-Bypass" alt="GitHub Issues" /></a>
  </p>

  <p>
    <a href="https://github.com/bodyaant/Expressive-Bypass/releases/latest">
      <img src="https://img.shields.io/badge/Download-GitHub_Releases-6750A4?style=for-the-badge&logo=github&logoColor=white" alt="Download on GitHub Releases" />
    </a>
    <a href="https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/bodyaant/Expressive-Bypass">
      <img src="https://img.shields.io/badge/Get_Updates-Obtainium-4F378B?style=for-the-badge&logo=android&logoColor=white" alt="Get it on Obtainium" />
    </a>
    <a href="https://boosty.to/bodyaant">
      <img src="https://img.shields.io/badge/Support-Boosty-ff6f61?style=for-the-badge&logo=boosty&logoColor=white" alt="Support on Boosty" />
    </a>
  </p>

  <p>
    <a href="#screenshots">Screenshots</a> ·
    <a href="#features">Features</a> ·
    <a href="#how-it-works">How It Works</a> ·
    <a href="#download">Download</a> ·
    <a href="#privacy--permissions">Privacy &amp; Permissions</a> ·
    <a href="#compatibility--faq">Compatibility &amp; FAQ</a> ·
    <a href="#for-developers">For Developers</a> ·
    <a href="#contributing">Contributing</a>
  </p>
</div>

---

## About

**Expressive Bypass** brings iOS-style Emergency Bypass to Android, ensuring calls from your most important contacts always get through — even when your phone is muted, set to vibrate, or silenced by **Do Not Disturb (DND)**.

Instead of permanently altering system ringer sliders or leaving your phone loud for everyone else, Expressive Bypass detects incoming calls from your **VIP whitelist** or **Starred contacts** and plays an emergency audible ringtone over the Android Alarm audio stream (`AudioAttributes.USAGE_ALARM`), keeping MIUI/HyperOS, One UI, and AOSP volume controls intact.

- **Local-first by design:** your VIP contacts, schedules, and call event logs are stored locally on your device — no app servers or proprietary cloud sync.
- **No bloat, reproducible builds:** zero ads, zero analytics SDKs, and Google Play encrypted dependency metadata (`dependenciesInfo`) excluded for verifiable reproducible builds.

---

## Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center" width="50%">
        <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="70%" alt="VIP contacts, ringer volume, and gentle ramp-up controls" />
        <br /><sub><b>VIP Contacts &amp; Audio Controls</b></sub>
      </td>
      <td align="center" width="50%">
        <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="70%" alt="Active schedule, call activity, system health, and appearance settings" />
        <br /><sub><b>Schedule, Health &amp; Appearance</b></sub>
      </td>
    </tr>
  </table>
</div>

---

## Features

### Smart Audio Bypass
- **Non-destructive Alarm-stream playback:** plays your ringtone over Android's Alarm audio stream when the phone is muted, vibrating, or in DND — without altering system ringer or notification volume sliders.
- **Smart ringing detection:** if your phone is already ringing normally, Expressive Bypass skips duplicate playback, raises ringer volume to your target level, and restores the original volume as soon as the call ends.
- **Acoustic loudness curve & ascending ramp:** natural logarithmic volume mapping snapped to your device's hardware volume steps, optional gradual ramp-up (`3s / 5s / 8s / 12s` presets), and live in-app *Test Sound* preview with real-time volume adjustment.

### Whitelisting & Scheduling
- **VIP Contacts Whitelist:** pick contacts directly from the system phonebook or enter phone numbers manually with format-tolerant matching.
- **Starred Contacts Bypass:** optionally allow all starred/favorite contacts from your phonebook to ring through automatically, with a live matched contacts counter.
- **Active Schedule:** restrict bypass behavior to specific hours (including overnight windows) and days of the week.

### Reliability, Quick Controls & Expressive Design
- **Quick Settings Tile:** pin the tile directly from the app in one tap, toggle Expressive Bypass from the Quick Settings panel with live state sync, and see your active VIP count at a glance.
- **Dual Detection Pipeline:** combines Android's Call Screening role (`CallScreeningService`) with a fallback phone-state receiver, a persistent foreground service, and automatic restart after reboot or app updates.
- **Call Event Log & System Health Check:** inspect recent incoming call decisions (bypassed vs. skipped and why) with a deduplicated 50-entry history (latest 15 shown), clear logs, promote any skipped caller to VIP in one tap, and verify permissions, DND access, and battery optimization status right in the app.
- **Material 3 Expressive UI:** Material 3 Expressive motion, Material You dynamic colors with automatic contrast correction, System / Light / Dark themes, Edge-to-Edge layout, RTL support, deterministic expressive geometric VIP avatars, Predictive Back, tactile haptic feedback, and an in-app language switcher.
- **About Screen & Optional Updates:** open-source licenses viewer, one-tap version/device info copy for bug reports, developer links & support (Telegram, Boosty, Tribute, USDT), and an optional GitHub Releases update checker (manual or on startup, off by default) with built-in Markdown release notes and direct GitHub APK download.

---

## How It Works

1. An incoming call triggers `CallScreeningServiceImpl` (with `PhoneCallReceiver` as fallback).
2. Expressive Bypass checks whether bypass is enabled, whether the current time matches your active schedule (if enabled), and whether the caller matches your **VIP list** or **Starred contacts**.
3. If matched and the device is silent/vibrating/DND-suppressed, `AudioBypassManager` acquires a partial wake lock and plays your default ringtone on `USAGE_ALARM` (optionally ramping volume up), stopping cleanly as soon as the call is answered or ends.

---

## Download

- **GitHub Releases:** download the latest APK directly from [Releases](https://github.com/bodyaant/Expressive-Bypass/releases/latest).
- **Obtainium:** use the [one-click Obtainium link](https://apps.obtainium.imranr.dev/redirect?r=obtainium://add/https://github.com/bodyaant/Expressive-Bypass) or paste `https://github.com/bodyaant/Expressive-Bypass` to receive updates directly from GitHub Releases.

Package ID: `io.github.bodyaant.expressivebypass`

---

## Privacy & Permissions

**Expressive Bypass** stores contacts, settings, schedules, and call logs locally on your device in `SharedPreferences` (standard Android Auto Backup is enabled via `allowBackup="true"` and respects your system backup settings). There are no accounts, no backend servers, no ads, and no analytics or telemetry SDKs.

### Network Usage

| Feature | Purpose | Default |
| :--- | :--- | :--- |
| GitHub Update Checker (`GitHubUpdateManager`) | Checks `api.github.com` for new app releases when requested or when auto-check is enabled | **Off** (auto-check disabled by default) |

<details>
<summary><strong>Permissions explained (Required vs. Optional)</strong></summary>

### Required for Core Functionality
- **`READ_PHONE_STATE` & `READ_CALL_LOG`** — detects incoming calls and resolves the caller's phone number to match against your VIP whitelist.
- **`READ_CONTACTS`** — requested alongside Phone & Call Log permissions and checked by System Health; used to pick VIPs from your phonebook, display caller names in the Call Event Log, and power **Starred Contacts Bypass**.
- **`ROLE_CALL_SCREENING` (`BIND_SCREENING_SERVICE`)** — allows Android to route incoming call metadata reliably to Expressive Bypass without making it your default dialer.
- **`ACCESS_NOTIFICATION_POLICY`** — checks whether Do Not Disturb (DND) is currently suppressing calls.
- **`MODIFY_AUDIO_SETTINGS`** — adjusts and restores ringer volume safely when the device is already ringing normally.
- **`FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_SPECIAL_USE` / `WAKE_LOCK`** — keeps call monitoring alive and prevents the CPU from sleeping during an emergency ringtone.
- **`POST_NOTIFICATIONS`** — displays the persistent foreground service status notification required by Android.
- **`RECEIVE_BOOT_COMPLETED`** — automatically restarts protection after device reboot or app update.

### Optional / Enhanced Features
- **`REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`** — prevents OEM systems (MIUI/HyperOS, One UI, ColorOS) from killing the background monitoring service.
- **`INTERNET`** — used strictly for optional in-app update checks via the GitHub API (`checkUpdatesOnStart` is disabled by default). Core call bypass works 100% offline.

</details>

---

## Localization

Supported in **10 languages** via per-app language preferences (`locales_config.xml`):

`English` · `Русский` · `Deutsch` · `Español` · `Français` · `Italiano` · `Português` · `Türkçe` · `Українська` · `中文 (简体)`

---

## Compatibility & FAQ

- **Minimum Android version:** Android 14 (API 34) — targets Android API 37.
- **Tested ecosystems:** AOSP / Pixel, Samsung One UI, Xiaomi MIUI / HyperOS.

<details>
<summary><strong>Common Questions / Troubleshooting</strong></summary>

- **Bypass didn't ring on MIUI / HyperOS / One UI — what should I check?**  
  Open the in-app **System Health** card and make sure:
  1. Expressive Bypass holds the **Call Screening** role.
  2. **Battery Optimization** is set to *Unrestricted* (on Xiaomi/HyperOS, also enable *Autostart* in system app settings).
  3. **Phone & Call Log** permissions and **DND Access** are granted.
- **Does Expressive Bypass change my silent mode after the call?**  
  No. When your phone is on Silent, Vibrate, or DND, Expressive Bypass plays over the Alarm stream without changing your ringer mode. If your phone was already ringing normally, it restores your previous ringer volume as soon as the call finishes.

</details>

---

## For Developers

### Tech Stack

| Component | Technology |
| :--- | :--- |
| Language | Kotlin 2.4 (Coroutines, StateFlow) |
| UI & Design | Jetpack Compose, Material 3 Expressive (Material You, Edge-to-Edge, Predictive Back) |
| Architecture | MVVM + Repository pattern |
| Persistence | SharedPreferences + JSON |
| System APIs | `CallScreeningService`, `TileService` / `StatusBarManager`, `AudioManager` / `MediaPlayer`, Foreground Service (`specialUse`) |
| Min / Target / Compile SDK | API 34 (Android 14) / API 37 / API 37.1 |

### Build from Source

**Prerequisites:** Android Studio (latest stable), **JDK 17+** (Gradle daemon toolchain targets JDK 25), Android SDK **37**.

```bash
git clone https://github.com/bodyaant/Expressive-Bypass.git
cd Expressive-Bypass
```

Open in Android Studio, sync Gradle, and run the `app` configuration.

<details>
<summary><strong>Command-line builds &amp; Project structure</strong></summary>

**Linux / macOS:**
```bash
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
```

**Windows (PowerShell):**
```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:testDebugUnitTest
```

```text
app/src/main/java/io/github/bodyaant/expressivebypass/
├── data/
│   ├── manager/      # GitHubUpdateManager, UpdateCheckState
│   ├── model/        # VipContact, CallEventLog
│   └── repository/   # VIP list, settings, and event log repositories
├── service/          # AudioBypassManager, CallScreeningServiceImpl, PhoneCallReceiver,
│                     # BypassForegroundService, BypassTileService, BootReceiver
├── ui/               # MainScreen, AboutScreen, MainViewModel, components, designsystem, theme
└── util/             # SystemIntegrityHelper, LocaleHelper
```

</details>

---

## Contributing

Contributions, bug reports, and translations are welcome!

- **Reporting a bug:** please include your **device model**, **Android version / ROM (e.g. One UI, HyperOS, AOSP)**, **Expressive Bypass version**, and which system health checks pass or fail. (Tip: tap the version badge on the in-app **About** screen to copy your app version and Android/API info in one tap.)
- **Pull requests:** fork the repo, create a feature branch, keep changes focused, and verify `./gradlew :app:assembleDebug :app:testDebugUnitTest` passes.

---

## Star History

<a href="https://star-history.com/#bodyaant/Expressive-Bypass&Date">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="https://api.star-history.com/svg?repos=bodyaant/Expressive-Bypass&type=Date&theme=dark" />
    <source media="(prefers-color-scheme: light)" srcset="https://api.star-history.com/svg?repos=bodyaant/Expressive-Bypass&type=Date" />
    <img alt="Star History Chart" src="https://api.star-history.com/svg?repos=bodyaant/Expressive-Bypass&type=Date" />
  </picture>
</a>

---

## License

Expressive Bypass — Minimalist emergency call sound-bypass application for Android.  
Copyright (C) 2026 bodyaant

Licensed under the [GNU General Public License v3.0](LICENSE) (`GPL-3.0-or-later`).

<p align="center">
  <sub>Made with Kotlin &amp; Jetpack Compose · <a href="#top">Back to top ↑</a></sub>
</p>