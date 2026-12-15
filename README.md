# دستیار صوتی حبیبی | Habibi Voice Assistant

An Android voice-assistant project focused on Persian and Dari, initially targeting Samsung Galaxy A34 5G.

## Project goals
- Persian and Dari voice interaction.
- A personal speaker-verification layer so commands can be restricted to the enrolled user's voice.
- Optional hands-free wake phrase: «سلام حامی».
- Useful Android actions through supported Android intents and explicit permissions.
- Safe upgrades that preserve user settings and local data.

## Important security and platform notes
- Speech-to-text is not the same as speaker recognition. The current starter app does **not** yet authenticate the speaker.
- Voice matching can be spoofed by recordings or synthesized speech. Sensitive actions must require an additional device-level confirmation.
- Always-on wake-word listening requires a carefully designed foreground service, microphone permission, visible notification, and battery testing. Android may restrict background microphone access.
- Persian/Dari recognition availability depends on the speech service and device language packs; network access may be required.
- Android does not allow unrestricted control of every phone setting or another app. Actions will use supported APIs, intents, and user-granted permissions.

## Current status
This repository contains an early Android Studio prototype. It is not yet a finished or device-tested product. Speaker verification, wake-word detection, reliable command understanding, release signing, and update delivery remain unfinished.

## Build
Open this repository in Android Studio, allow Gradle sync, then build the `app` debug variant. The project currently uses Android Gradle Plugin 8.13.2 and compile SDK 36.

## Upgrade and data policy
Keep the same application ID and signing key for future releases. Use database migrations for stored data. Never instruct users to uninstall the app when applying a normal update.

## Roadmap
1. Build and test the starter app on the target phone.
2. Add local speaker-verification enrollment and liveness/spoof-resistance checks.
3. Add Persian/Dari command parsing and safe Android actions.
4. Add an optional foreground wake-word service.
5. Add versioned backups, migrations, and signed release APK/AAB.


## Implemented in the starter build
- Tap-to-speak speech recognition using the Android speech-recognition activity, requesting the Persian (Afghanistan) locale.
- Basic Persian/Dari command handling for opening IMO, WhatsApp, Telegram, Settings, Wi-Fi settings panel, data-usage settings, and camera.
- Alarm setup through the Android Clock app for numeric time commands (for example, «زنگ ساعت ۷»); the user confirms saving.
- Reminder creation through the Calendar app; the user chooses the date/time and confirms saving.
- A GitHub Actions workflow has been added to attempt a debug APK build and upload it as a workflow artifact on pushes to `main`.
- Phone-number commands open the dialer with the number filled in; the user must confirm the call.
- Spoken replies through Android TextToSpeech when a Persian voice is installed.

## Not implemented yet
- Owner-only speaker verification or voice enrollment.
- Wake phrase / always-listening background service.
- Sending SMS or messages, reading contacts, or making calls without user confirmation.
- Automatic APK updates, release signing, and database-backed personal settings.
- Build and device testing. A successful GitHub commit does not mean an installable APK has been produced.

## Privacy
Microphone access is requested only when the user taps the speak button. This starter does not run a background microphone listener. Do not store voice samples until the user has been given a clear enrollment and deletion flow.


## Getting the debug APK
After a successful workflow run, open the repository's **Actions** tab, select **Build Android APK**, open the latest successful run, and download the `habibi-voice-assistant-debug` artifact. The artifact is a debug build for testing, not a signed production release. If the workflow fails or no artifact appears, no APK is ready yet.

## Update safety
The app ID is fixed as `com.habibi.voiceassistant` and the version starts at `0.1.0`. Future upgrades must retain the same app ID and signing key and increase `versionCode`. The current debug workflow does not provide a permanent release signing key or automatic in-app updater.


## Offline Persian speech build (0.2.0)
- The app now uses Sherpa-ONNX locally with the Shenava Rizeh v1.5 Persian/English offline transducer (INT8).
- GitHub Actions downloads the model files during the build and bundles them inside the APK. The installed app does not need internet for speech-to-text.
- The app requests microphone permission only when the user taps the speak button and records a short utterance locally.
- The APK is larger because it contains the speech model. The selected model is GPL-3.0-or-later; see the bundled model license.
- Text-to-speech depends on an installed Persian offline voice on Android. If no offline Persian voice is installed, spoken replies may be unavailable offline.
- This is tap-to-speak offline recognition, not always-on wake word. Owner-only speaker verification and «سلام حامی» remain unimplemented.
