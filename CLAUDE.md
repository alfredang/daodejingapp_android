# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

道德经 (Dao De Jing): an offline reader for selected chapters of Laozi's text, with the classical original, a modern Chinese explanation and Mandarin read-aloud. Native Android, Kotlin, Jetpack Compose with Material 3, single `:app` module, Gradle Kotlin DSL with a version catalog. No backend, no network, no permissions: all text is compiled into the app and speech uses the on-device `TextToSpeech` engine. The iOS twin is at `/Users/alfredang/projects/tertiary/mobile/iOS/daodejingapp`; content and features mirror it.

## Identity (do not change)

- `applicationId`: `com.tertiaryinfotech.daodejingapp`
- `namespace` (and Kotlin package, `R`, `BuildConfig`): `com.tertiaryinfotech.daodejing`. These differ on purpose: commit `64da590` switched only the `applicationId` to the corporate Play package. Do not "fix" one to match the other.
- Published on the corporate Google Play account only.
- Current version: `versionName` 1.0, `versionCode` 1. minSdk 26, target and compile SDK 36.

## Commands

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
export ANDROID_HOME="$HOME/Library/Android/sdk"

./gradlew :app:assembleDebug     # app/build/outputs/apk/debug/app-debug.apk
./gradlew :app:lintDebug
./gradlew :app:bundleRelease     # signed AAB, needs keystore.properties
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

There are no tests: no `app/src/test` or `app/src/androidTest`, and no test dependencies in `gradle/libs.versions.toml`. There is no `scripts/` folder and no release script; Play uploads are done by hand or with the `android-app-submission` skill in `.claude/skills/`.

## Architecture

Package root `app/src/main/java/com/tertiaryinfotech/daodejing/`:

- `MainActivity` creates one `SpeechManager`, passes it to `RootScreen`, and shuts it down in `onDestroy`.
- `ui/RootScreen.kt` is the whole navigation layer. There is no Navigation library: a `rememberSaveable` tab index selects 阅读 (Read), 反馈 (Feedback) or 关于 (About), and inside the Read tab a second saved Int encodes the destination (-1 chapter list, 0 overview, n chapter n). A `BackHandler` pops to the list and stops speech.
- `data/DaoDeJingData.kt` is the only content source: `sections` (six `BookSection`s of `Chapter`s), `allChapters`, and the overview lists shown by `OverviewScreen`. Models are in `model/Models.kt`. The content mirrors `ChapterData.swift` in the iOS app.
- `speech/SpeechManager.kt` wraps `TextToSpeech`: picks an offline `zh` voice, exposes `speakingChapter` and `rate` as Compose state, and offers `toggle`, `speak`, `stop`. Screens read that state directly; there are no ViewModels and nothing is persisted.
- `ui/FeedbackScreen.kt` opens a `wa.me` link with the composed text. `ui/AboutScreen.kt` shows `BuildConfig.VERSION_NAME` and `VERSION_CODE` (`buildConfig = true`; there are no custom BuildConfig fields).
- `ui/Theme.kt` holds the light and dark Material 3 colour schemes.

Config and secrets:

- `keystore.properties` at the repo root (gitignored) with keys `RELEASE_STORE_FILE`, `RELEASE_STORE_PASSWORD`, `RELEASE_KEY_ALIAS`, `RELEASE_KEY_PASSWORD`. `RELEASE_STORE_FILE` is resolved relative to the repo root; the upload keystore `daodejing-upload-keystore.jks` sits there (gitignored by `*.jks`). Release is only signed when `RELEASE_STORE_FILE` is set.
- `local.properties` holds only `sdk.dir`. No flavours. Release has `isMinifyEnabled = false`.
- Versions come from `gradle/libs.versions.toml` (AGP 8.13.0, Kotlin 2.0.21, Compose BOM 2024.10.01). Gradle wrapper 8.14.3.

## Shared template

This repo, `jingangjinapp`, `hanyupinyinapp` and `phonicsapp` (sibling folders) come from the same template: identical `gradle/libs.versions.toml`, the same `app/build.gradle.kts` shape, the `TTS_SERVICE` `<queries>` block in the manifest, the icon as `@drawable/app_icon` (no mipmap launcher set), an Int-based tab `RootScreen`, and the house Feedback (WhatsApp) and About tabs. `jingangjinapp` is the closest relative and uses the same `RELEASE_*` keystore key names; it adds what this app lacks: persisted state (`AppStore` on SharedPreferences), bookmarks, search, a recitation counter, a daily notification, and pause/resume with live highlighting in its `SpeechManager`. A fix to shared template code here probably applies there too, but the repos are separate and nothing is shared at build time.

## Gotchas

- The manifest `<queries>` entry for `android.intent.action.TTS_SERVICE` is required for the app to see the TTS engine on Android 11 and later. Do not remove it.
- Read-aloud is offline only once a Chinese voice is installed on the device (see the `SpeechManager` class comment), and `SpeechManager.speak` returns silently when the engine is not ready. Test read-aloud on a device or emulator that has a Chinese TTS voice.
- `.claude/skills/` is tracked in git. `.claude/skills/mobile-android-design/SKILL.md` may show as modified by another session; leave it unless asked.
- When releasing, add a `CHANGELOG.md` entry in the existing format (`## [x.y] - date · versionCode n`, with a "Play submission" note). Store assets are in `play-assets/`.
