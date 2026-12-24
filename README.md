<div align="center">

<img src="docs/kropi.svg" width="96" alt="">

# Kropi

**An Android water tracker that tells you how much to drink and at what time, so that the day's goal gets done.**

🇬🇧 English · [🇵🇱 Polski](README.pl.md)

[![CI](https://github.com/pi0trdotsys/Hydration-Buddy/actions/workflows/ci.yml/badge.svg)](https://github.com/pi0trdotsys/Hydration-Buddy/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/pi0trdotsys/Hydration-Buddy)](https://github.com/pi0trdotsys/Hydration-Buddy/releases/latest)
![Android 8+](https://img.shields.io/badge/Android-8%2B-3DDC84?logo=android&logoColor=white)
[![License](https://img.shields.io/github/license/pi0trdotsys/Hydration-Buddy)](LICENSE)
[![OpenSSF Scorecard](https://img.shields.io/ossf-scorecard/github.com/pi0trdotsys/Hydration-Buddy)](https://scorecard.dev/viewer/?uri=github.com/pi0trdotsys/Hydration-Buddy)

[**Download**](https://github.com/pi0trdotsys/Hydration-Buddy/releases/latest) · [Changelog](https://github.com/pi0trdotsys/Hydration-Buddy/releases) · [Report a problem](https://github.com/pi0trdotsys/Hydration-Buddy/issues)

</div>

Any water app can say "have a drink". Kropi works out the rest of your day: drink 250 ml at 15:10, then four more by 22:00, and the goal is done. One tap logs the water, in the notification, on a widget or with an NFC sticker on your mug, without opening the app.

Kropi speaks Polish and English, and what you drink stays on your phone.

## Screenshots

| ![Today: 250 of 2000 ml, the next portion at 12:30, four water buttons and the chart of the day](docs/screenshots/app-today.png) | ![The plan for the rest of the day: seven portions of 250 ml with their times](docs/screenshots/app-plan.png) | ![The large widget: progress, the next portion, four water buttons and the chart of the day](docs/screenshots/widget-large.png) |
|:---:|:---:|:---:|
| Today | The plan for the rest of the day | The widget with the chart |

<details>
<summary>More screens</summary>

| ![Settings: a supportive or snarky tone and three levels of jabs](docs/screenshots/app-settings.png) | ![The widget as a bar: progress, the next portion and two water buttons](docs/screenshots/widget-bar.png) |
|:---:|:---:|
| The tone of the reminders | The widget as a bar |

</details>

*Taken on a phone in October 2026, in Polish. The app and the widgets have changed since then and can do more.*

## Features

- **A plan with amounts and times.** Kropi spreads what is missing over the rest of the day. When little time is left the portions grow, but never above 500 ml; the rest waits until tomorrow.
- **Water without opening the app.** From the notification, the widget, a Quick Settings tile, a shortcut under the app icon or an NFC sticker.
- **Three widgets.** The main one has four buttons that you set yourself, the plan and a chart of the day. There is also a small one that pours a glass and one with the whole week.
- **A goal worked out for you.** From your weight and activity, with more for heat, workouts and days when you move more than usual. The settings show every part of the sum.
- **Your own rhythm.** The portions move to the hours in which you really drink, and a reminder comes just before your usual gaps.
- **Quiet at the right time.** No reminders outside your hours. In Do Not Disturb they wait for later and, if you turn this on, also for the end of a meeting.
- **Two characters.** Kropi is supportive or snarky. The snarky one has three levels, and the sharpest is uncensored.
- **Different drinks.** Coffee, tea, juice and soda count in part. Alcohol does not count at all and raises the goal.
- **History you can correct.** A month calendar, trends, a weekly summary with one tip, CSV export, and a streak that survives a bad day.
- **Backups and updates.** A copy every day, restored from a file when you need it, and updates from inside the app.

All the rules and numbers are described in [Kropi in detail](docs/features.md).

## Getting started

### Install

1. On a phone with Android 8 or newer, download the APK from the [latest release](https://github.com/pi0trdotsys/Hydration-Buddy/releases/latest) and open it. The first time, Android asks you to allow installing it.
2. Answer a few questions: your weight and activity, the hours in which you drink, and the tone of the reminders.
3. Allow notifications and turn on **No battery restrictions**. On a Xiaomi or POCO phone also open the autostart settings. Otherwise reminders come late and the widget refreshes only when you open the app.
4. Tap **Add widget**, or do it later in the **Widget** tab.

### Update

Kropi asks GitHub about new versions in the background, at most every 6 hours, also when reminders are off. It shows one notification for each version, with the list of changes: **Update** starts the download, and a tap anywhere else only opens the list. You can turn this off under **Settings → Updates**, where you also see everything that has changed since the version you have, including the versions you skipped. Tap **Download and install** and confirm in Android's window; your data stays. After the update the same list opens once by itself.

Before installing, the app checks the file's SHA-256 checksum, package name, version and signature.

### Check where the file comes from

From version 1.17.1 on, every APK in the releases has a signed record of the commit and the workflow that built it. You can check it with [GitHub CLI](https://cli.github.com/) 2.49.0 or newer:

```bash
gh attestation verify kropi-hydration-vX.Y.Z.apk --repo pi0trdotsys/Hydration-Buddy
```

Success means that the file is exactly the one built by the release workflow of this repository. The list of components next to it (`.sbom.cdx.json`) is an ordinary attachment without such a record.

### Build from source

You need JDK 17 or 21 and the Android SDK (platform 36).

```bash
git clone https://github.com/pi0trdotsys/Hydration-Buddy.git
cd Hydration-Buddy/android
./gradlew :app:assembleGithubDebug
```

The APK is written to `app/build/outputs/apk/github/debug/`. It is signed with a debug key, so it cannot be installed over the version from the releases.

## Works with other apps

- **Health Connect**, if you connect it. Kropi reads your weight, steps, workouts and burnt calories for the goal, and writes what you drink as hydration. Alcohol is skipped.
- **[Homebrew Weather](https://github.com/pi0trdotsys/Homebrew-Weather)**, my weather app. Kropi takes only the temperatures from it, without your location, and adds water on hot days. Without it you choose the temperature by hand.
- **[Szpila](https://github.com/pi0trdotsys/Glow-Habit-Widget)**, my habit tracker. Water logged in Kropi appears there at once, even when Szpila is closed. Only an app signed with the same key can read it, so both have to come from the releases.
- **NFC stickers and other apps.** The link `kropi://add?ml=250&drink=COFFEE` logs a drink, so any tag app can write it.

## Privacy

- No account, no ads and no analytics. Entries, settings and backups stay on the phone. Android's own backup may include them.
- The version from GitHub uses the internet only for updates: it asks GitHub about new versions, also in the background unless you turn off **Notifications about new versions**, and it downloads one when you ask for it. It sends nothing from the app; like every website, GitHub sees your IP address.
- Health Connect, calendar and location are optional. Android does not show the name of a Wi-Fi network without the location permission, so Kropi needs it for one thing: the reminder after you come home. It does not save where you are.

The full [privacy policy](docs/PRIVACY.md) is in Polish and English.

## Tech stack

- **App:** Kotlin, Jetpack Compose with Material 3, widgets in Glance, Room, DataStore, WorkManager, the Health Connect client.
- **Tests:** JUnit and Robolectric, including the screens; the database, backups and widget buttons also on an emulator.
- **Build:** Gradle, `minSdk 26`, `targetSdk 36`.
- **Web mockup:** TanStack Start and React, run with Bun.

## Development

The same checks run in CI:

```bash
cd android
./gradlew testGithubDebugUnitTest testPlayDebugUnitTest lintGithubDebug lintPlayDebug assembleGithubDebug assemblePlayDebug bundlePlayRelease
```

The emulator tests (`./gradlew connectedGithubDebugAndroidTest connectedPlayDebugAndroidTest`) run in CI only after a merge to `main`.

| Path | What is inside |
|---|---|
| `android/app/src/main/kotlin/com/kropi/hydration/data/` | The plan, the goal, habits, the streak and the texts of both characters |
| `…/widget/` | Three Glance widgets; the chart is drawn by the same code as in the app |
| `…/notifications/` | Reminders, summaries and the rules for staying quiet |
| `…/backup/`, `…/health/`, `…/weather/`, `…/export/` | Backups, Health Connect, Homebrew Weather and the data for Szpila |
| `android/app/src/github/`, `android/app/src/play/` | The differences between the two variants |
| `src/` | The web mockup with sample data, from which the look of the app comes: `bun install && bun run dev` |

**Two variants.** `github` is the APK from the releases: it updates itself and shares water with Szpila. `play` is meant for Google Play: it has no internet permission, no updater, no connection with Szpila and no swear words. The two are signed with different keys, so one does not install over the other. Build them with `./gradlew :app:assembleGithubRelease` and `./gradlew :app:bundlePlayRelease`. The steps for the store are in [PLAY-STORE.md](docs/PLAY-STORE.md) (in Polish).

**Signing.** The key comes from `android/keystore.properties`, which is not in the repository (`storeFile`, `storePassword`, `keyAlias`, `keyPassword`). Without this file the build uses the debug key. Szpila reads data from Kropi only when both are signed with the same key.

**Releases** are prepared by release-please from the titles of merged pull requests; see [CONTRIBUTING.md](CONTRIBUTING.md) and [RELEASING.md](docs/RELEASING.md) (both in Polish). Notes for versions up to 1.17.0 are only on the [releases page](https://github.com/pi0trdotsys/Hydration-Buddy/releases), in Polish.

## Project status

Active. Known limits:

- The app is not on Google Play; the only source is the releases page.
- The goal is an estimate from general recommendations and does not know your health.
- Some phones, mostly Xiaomi, POCO and Samsung, put apps to sleep. Until you lift the battery restrictions, reminders can be late.
- On Android 8 and 9 the backups are kept in the app's own folder, which Android deletes together with the app. Copy them elsewhere before you uninstall Kropi.
- With the phone set to a language other than Polish or English, the app is in Polish. On Android 13 and newer you can choose its language in the system settings.

## License

[MIT](LICENSE). Kropi is not a medical device and does not replace a doctor's advice.
