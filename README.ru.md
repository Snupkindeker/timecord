# Timecord

**Timecord** — генератор Discord-меток времени (`<t:UNIX:STYLE>`) для Android и ПК (плагин Vencord).

[English](README.md) | Русский

---

## Возможности

### Android
- **Ручной выбор**: дата, время, часовой пояс.
- **Живое превью**: все 7 стилей Discord (`t, T, d, D, f, F, R`) в вашем языке + исходный тег `<t:...:style>`.
- **Копирование в один тап**.
- **Интеграция с выделением текста** (`ACTION_PROCESS_TEXT`): работает в «Заметках», браузерах и любых приложениях с системным меню выделения.
- **Плавающая кнопка через спец. возможности**: `⏱ Timecord` появляется над выделенным текстом в приложениях с собственным меню (включая Discord).
- **Приветственный экран** при первом запуске с инструкцией по включению спец. возможностей.
- **13 языков**: `en`, `ru`, `es`, `de`, `fr`, `it`, `ja`, `ko`, `zh-CN`, `zh-TW`, `hi`, `ar`, `pt` (с поддержкой RTL для арабского).

### ПК (плагин Vencord)
- **Автоматическое распознавание** даты/времени прямо в поле ввода Discord.
- **Плавающая панель стилей** над полем ввода с локализованными превью и тегами.
- **Интеграция с редактором Slate**: замена текста через внутренний API Discord, поэтому курсор и `Ctrl+A → Backspace` работают корректно.
- **13 языков**, синхронизированных с языком интерфейса Discord.

---

## Поддерживаемые форматы ввода

И Android-парсер, и ПК-плагин понимают:
- `16.12.2026 17:00`
- `16.12.2026 17:00:00`
- `16.12.26 16:56:20`
- `2026-12-16 17:00`
- `16/12/2026 17:00`
- `16.12.2026`
- `16:00`
- `16:00:20`
- Алиасы часовых поясов: `МСК`, `MSK`, `UTC`, `GMT`, `EST`, `PST`, `CET`, `CEST`, `BST`, `JST`, `KST`, `IST`, `AEST`, `BRT`

---

## Стили Discord-меток

| Стиль | Пример (ru) | Пример (en) |
|---|---|---|
| `t` | `17:00` | `5:00 PM` |
| `T` | `17:00:00` | `5:00:00 PM` |
| `d` | `16.12.2026` | `12/16/2026` |
| `D` | `16 декабря 2026 г.` | `December 16, 2026` |
| `f` | `16 декабря 2026 г., 17:00` | `December 16, 2026 at 5:00 PM` |
| `F` | `среда, 16 декабря 2026 г., 17:00` | `Wednesday, December 16, 2026 at 5:00 PM` |
| `R` | `через 2 дня` | `in 2 days` |

---

## Структура проекта

```text
.
├── app/                          # Android-приложение (Kotlin + Jetpack Compose)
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
└── .github/workflows/android.yml # CI: тесты + подписанный release APK
```

---

## Android-приложение

### Требования
- Android Studio (или JDK 17 + Android SDK)
- Android 8.0+ (API 26+)
- `compileSdk` 37 (или адаптируйте зависимости под API 36)

### Локальная сборка

```bash
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

Debug APK появится в:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Сборка и подпись через GitHub Actions

Workflow `.github/workflows/android.yml` запускается на каждый push/PR:
1. Декодирует release-keystore из Base64.
2. Прогоняет unit-тесты (`testDebugUnitTest`).
3. Собирает подписанный release APK (`assembleRelease`).
4. Загружает APK как артефакт.

#### Необходимые секреты GitHub

Перейдите в **Settings → Secrets and variables → Actions** и добавьте:

| Секрет | Значение |
|---|---|
| `KEYSTORE_BASE64` | Base64-кодированный `timecord-release.jks` |
| `KEYSTORE_PASSWORD` | Пароль хранилища (`storepass`) |
| `KEY_ALIAS` | Алиас ключа (например, `timecord`) |
| `KEY_PASSWORD` | Пароль ключа (`keypass`) |

#### Генерация keystore

```bash
keytool -genkeypair -v \
  -keystore timecord-release.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias timecord \
  -storepass ВАШ_ПАРОЛЬ_ХРАНИЛИЩА \
  -keypass ВАШ_ПАРОЛЬ_КЛЮЧА \
  -dname "CN=Timecord, OU=Dev, O=Timecord, L=Moscow, ST=Moscow, C=RU"
```

Кодирование в Base64:

- **Linux/macOS**:
  ```bash
  base64 -i timecord-release.jks -o keystore.base64.txt
  ```
- **Windows (PowerShell)**:
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("timecord-release.jks")) | Out-File -Encoding ASCII keystore.base64.txt
  ```

> Не коммитьте `.jks`, `keystore.base64.txt` и пароли в репозиторий.

### Установка и первый запуск

1. Установите APK (артефакт CI или локальная сборка).
2. При первом запуске откроется полноэкранный **приветственный экран**.
3. Нажмите **Перейти в настройки** и включите Timecord:
   - **Стандартный Android**: `Настройки → Специальные возможности → Скачанные приложения → Timecord`
   - **HyperOS (Poco/Xiaomi/Redmi)**: если переключатель серый, откройте `Настройки → Приложения → Timecord → ⋮ → Разрешить ограниченные настройки`, затем включите спец. возможности.
4. Вернитесь в приложение — оно увидит, что сервис включён. Нажмите **Продолжить**.

### Использование на Android

- **Главный экран**: выберите дату, время, пояс и копируйте любой из 7 стилей.
- **Выделение текста в «Заметках» / браузере**: выделите `16.12.2026 17:00` → меню `⋮` → **Timecord**.
- **Любое приложение (включая Discord)**: выделите текст → над выделением появится плашка `⏱ Timecord` → нажмите → выберите стиль.

---

## ПК: плагин Vencord

### Требования
- Discord Desktop (официальный клиент)
- [Vencord](https://github.com/Vendicated/Vencord)
- Node.js + `pnpm` (`pnpm setup`, если `pnpm` не в PATH)

### Установка

1. Клонируйте и установите Vencord:
   ```bash
   git clone https://github.com/Vendicated/Vencord
   cd Vencord
   pnpm install
   ```

2. Скопируйте файлы плагина в Vencord:
   ```text
   Vencord/src/userplugins/timecord/
   ├── index.ts
   ├── parser.ts
   └── locales.ts
   ```

3. Соберите и внедрите:
   ```bash
   pnpm build
   pnpm inject
   ```

4. Полностью перезапустите Discord (включая иконку в трее).

5. Откройте **Настройки Vencord → Плагины** и включите **Timecord**.

### Использование на ПК

Введите дату/время в поле ввода любого чата Discord, например:

```text
16.12.2026 17:00
```

Над полем появится плавающая панель со всеми 7 стилями. Нажмите на стиль — введённый текст заменится на `<t:...:style>`.

Язык панели автоматически подстраивается под язык интерфейса Discord.

---

## Запуск тестов

```bash
./gradlew testDebugUnitTest
```

Тесты проверяют:
- Парсинг полной даты+времени, короткой даты, только времени и алиасов таймзон.
- Обработку ошибок при неверном вводе.
- Формат генерации метки.
- Локализованные относительные превью (`ru`, `en`).

---

## Лицензия

MIT License.
