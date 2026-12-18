# Timecord

**Timecord** — a Discord timestamp (`<t:UNIX:STYLE>`) generator for Android and PC (Vencord plugin).

English | [Русский](README.ru.md)

---

## Features

### Android
- **Manual picker**: choose date, time, and time zone.
- **Live previews**: see how every Discord timestamp style (`t, T, d, D, f, F, R`) renders in your language, plus the raw `<t:...:style>` tag.
- **One-tap copy** to clipboard.
- **Text selection integration** (`ACTION_PROCESS_TEXT`): works in Notes, Browsers, and any app using the system selection menu.
- **Accessibility overlay**: a floating `⏱ Timecord` button appears above selected text in apps with custom selection menus (including Discord).
- **First-launch onboarding**: guides the user to enable Accessibility permissions.
- **13 languages**: `en`, `ru`, `es`, `de`, `fr`, `it`, `ja`, `ko`, `zh-CN`, `zh-TW`, `hi`, `ar`, `pt` (with RTL support for Arabic).

### PC (Vencord Plugin)
- **Automatic detection** of date/time input directly inside Discord's message box.
- **Floating style panel** above the input field with localized previews and raw tags.
- **Slate editor integration**: replaces the typed date via Discord's internal editor API, keeping cursor and text deletion working correctly.
- **13 languages**, synced with Discord's interface language.

---

## Supported Input Formats

Both the Android parser and PC plugin understand:
- `16.12.2026 17:00`
- `16.12.2026 17:00:00`
- `16.12.26 16:56:20`
- `2026-12-16 17:00`
- `16/12/2026 17:00`
- `16.12.2026`
- `16:00`
- `16:00:20`
- Timezone aliases: `МСК`, `MSK`, `UTC`, `GMT`, `EST`, `PST`, `CET`, `CEST`, `BST`, `JST`, `KST`, `IST`, `AEST`, `BRT`

---

## Discord Timestamp Styles

| Style | Output example (ru) | Output example (en) |
|---|---|---|
| `t` | `17:00` | `5:00 PM` |
| `T` | `17:00:00` | `5:00:00 PM` |
| `d` | `16.12.2026` | `12/16/2026` |
| `D` | `16 декабря 2026 г.` | `December 16, 2026` |
| `f` | `16 декабря 2026 г., 17:00` | `December 16, 2026 at 5:00 PM` |
| `F` | `среда, 16 декабря 2026 г., 17:00` | `Wednesday, December 16, 2026 at 5:00 PM` |
| `R` | `через 2 дня` | `in 2 days` |

---

## Project Structure

```text
.
├── app/                          # Android application (Kotlin + Jetpack Compose)
│   └── src/
│       ├── main/java/com/snupkindeker/timecord/
│       │   ├── MainActivity.kt
│       │   ├── WelcomeScreen.kt
│       │   ├── ProcessTextActivity.kt
│       │   ├── TimecordAccessibilityService.kt
│       │   ├── TimestampParser.kt
│       │   ├── TimestampGenerator.kt
│       │   ├── AccessibilityUtils.kt
│       │   └── OnboardingPrefs.kt
│       └── test/java/com/snupkindeker/timecord/
│           ├── TimestampParserTest.kt
│           └── TimestampGeneratorTest.kt
├── pc/
│   └── vencord-plugin/
│       └── timecord/
│           ├── index.ts
│           ├── parser.ts
│           └── locales.ts
└── .github/workflows/android.yml # CI: unit tests + signed release APK
```

---

## Android App

### Requirements
- Android Studio (or JDK 17 + Android SDK)
- Android 8.0+ (API 26+)
- `compileSdk` 37 (or adjust dependencies for API 36)

### Build Locally

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

The debug APK will be at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Build & Sign via GitHub Actions

The workflow `.github/workflows/android.yml` runs on every push/PR:
1. Decodes the release keystore from Base64.
2. Runs unit tests (`testDebugUnitTest`).
3. Builds a signed release APK (`assembleRelease`).
4. Uploads the APK as a workflow artifact.

#### Required GitHub Secrets

Go to **Settings → Secrets and variables → Actions** and add:

| Secret | Value |
|---|---|
| `KEYSTORE_BASE64` | Base64-encoded `timecord-release.jks` |
| `KEYSTORE_PASSWORD` | Keystore password (`storepass`) |
| `KEY_ALIAS` | Key alias (e.g. `timecord`) |
| `KEY_PASSWORD` | Key password (`keypass`) |

#### Generate a Keystore

```bash
keytool -genkeypair -v \
  -keystore timecord-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias timecord \
  -storepass YOUR_STORE_PASSWORD \
  -keypass YOUR_KEY_PASSWORD \
  -dname "CN=Timecord, OU=Dev, O=Timecord, L=Moscow, ST=Moscow, C=RU"
```

Encode to Base64:

- **Linux/macOS**:
  ```bash
  base64 -i timecord-release.jks -o keystore.base64.txt
  ```
- **Windows (PowerShell)**:
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("timecord-release.jks")) | Out-File -Encoding ASCII keystore.base64.txt
  ```

> Do not commit `.jks`, `keystore.base64.txt`, or passwords to the repository.

### Installation & First Launch

1. Install the APK (from CI artifact or local build).
2. On first launch, the **Welcome screen** opens full-screen.
3. Tap **Open settings** and enable Timecord:
   - **Standard Android**: `Settings → Accessibility → Downloaded apps → Timecord`
   - **HyperOS (Poco/Xiaomi/Redmi)**: if the toggle is greyed out, go to `Settings → Apps → Timecord → ⋮ → Allow restricted settings`, then enable Accessibility.
4. Return to the app — it will detect that the service is enabled. Tap **Continue**.

### Usage on Android

- **Main screen**: pick date, time, timezone, and copy any of the 7 styles.
- **Text selection in Notes / Browsers**: select text like `16.12.2026 17:00` → menu `⋮` → **Timecord**.
- **Any app (including Discord)**: select text → a floating `⏱ Timecord` button appears above the selection → tap it → choose a style.

---

## PC: Vencord Plugin

### Requirements
- Discord Desktop (official client)
- [Vencord](https://github.com/Vendicated/Vencord)
- Node.js + `pnpm` (`pnpm setup` if not in PATH)

### Installation

1. Clone and install Vencord:
   ```bash
   git clone https://github.com/Vendicated/Vencord
   cd Vencord
   pnpm install
   ```

2. Copy the Timecord plugin files into Vencord:
   ```text
   Vencord/src/userplugins/timecord/
   ├── index.ts
   ├── parser.ts
   └── locales.ts
   ```

3. Build and inject:
   ```bash
   pnpm build
   pnpm inject
   ```

4. Restart Discord completely (including the system tray icon).

5. Open **Vencord Settings → Plugins** and enable **Timecord**.

### Usage on PC

Type a date/time in any Discord chat input, for example:

```text
16.12.2026 17:00
```

A floating panel appears above the input field with all 7 styles. Click any style to replace the typed text with `<t:...:style>`.

The panel language follows Discord's interface language.

---

## Running Tests

```bash
./gradlew testDebugUnitTest
```

Tests cover:
- Parsing full date+time, short date, time-only, and timezone aliases.
- Error handling for invalid input.
- Timestamp generation format.
- Localized relative-time previews (`ru`, `en`).

---

## License

MIT License.
