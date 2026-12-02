# Alice Test

A small **test-only** Android app for Rio, separate from Amelia.

Purpose: prove two things on Rio's phone first —

1. **Alice voice replying** (chosen ElevenLabs Voice 3, "Alice - Serious Princess")
2. **Alice 3D model** standing on the home screen

When a part works here, it gets imported into the main Amelia app.
Nothing in this repo is the final app.

- Package: `com.rio.alicetest`
- Version: versionCode 1 / versionName "1.0"
- Stack: Kotlin + Jetpack Compose, AGP 9.1.1, Kotlin 2.4.21,
  compileSdk 36, minSdk 26, targetSdk 34 (same patterns as Amelia v5)
- No Firebase, no google-services.json, no API keys in code. Ever.

## What v1 does (honest scope)

- Home screen with a big pink **3D model placeholder** box, ready for GLB import.
- **Test Voice** button: plays the bundled chosen-voice sample
  (`app/src/main/res/raw/alice_voice_sample.mp3`) if it is in the APK;
  if the file is missing, the status line says so plainly.
- **Talk / Stop** toggle: UI state test only. Microphone + brain are
  not wired in v1 yet, and the status line says that.
- **Reply test**: type text, tap **Speak**. v1 is a stub — it checks
  whether an ElevenLabs key is saved and reports plainly that streaming
  is the next step. It never fakes success and never spends credits.
- **Settings**: ElevenLabs key slot + Gemini key slot. Keys Rio pastes
  are saved encrypted on the phone only (Android Keystore AES-256-GCM,
  see `KeyVault.kt`). Keys are never logged and never go in GitHub/chat.

## Voice cache design (credit saver)

Every sentence Alice speaks will be saved in app storage:

```
files/voice-cache/<sha256(voice_id + settings + text)>.mp3
```

- First time a sentence is spoken online: ElevenLabs generates it,
  credits are used, audio is saved to the cache.
- Same sentence again: app plays the cached file — **zero credits**.
- Common lines (greetings, "okay bye bye", errors) get pre-cached.
- Cache full sentences, not single words (stitched words sound broken).
- Settings will show cache size + a clear-cache button.

## 3D model

Put the finished model at:

```
app/src/main/assets/models/alice.glb
```

See `app/src/main/assets/models/README.txt`. Renderer (SceneView /
Filament) is added in a later version; v1 shows the placeholder box.

## How to get this on GitHub + build the APK

Suggested repo name: **`alice-test`** (public, like the other app repos).

1. **Rio creates the repo** on github.com: New repository → name
   `alice-test` → Public → Create. (Muse's GitHub connector cannot
   create repositories, so this one step is Rio's.)
2. **Muse pushes the code** (text files) to `Rio90909/alice-test`.
   Two things cannot go in that push:
   - `.github/workflows/build-apk.yml` — the Muse GitHub App has no
     Workflows permission, so workflow files are always rejected.
   - `app/src/main/res/raw/alice_voice_sample.mp3` — binary file,
     connector pushes are text-only.
3. **Rio adds the workflow on the GitHub website**: Add file →
   Create new file → name it `.github/workflows/build-apk.yml` →
   paste the workflow from this folder → Commit.
4. **Rio uploads the voice sample on the GitHub website** (optional,
   only if Test Voice should play sound): open
   `app/src/main/res/raw/` → Add file → Upload files →
   `alice_voice_sample.mp3`. Without it the app still builds and the
   Test Voice button explains the sample is missing.
5. **GitHub Actions builds the APK** on every push to `main`
   (Gradle 9.3.1, JDK 17, `assembleDebug`, cached debug keystore so
   each APK installs over the old one). Download from the repo's
   Actions tab → latest green "Build APK" run → Artifacts →
   `app-debug-apk`, install on the phone, test.

## Rules

- Never commit API keys, `.env`, `google-services.json`, or keystores.
  `.gitignore` already blocks them.
- Every update bumps versionCode +1 and versionName to match.
- Rio's phone test is the real test. Nothing is "done" until it
  works on his Tecno.
