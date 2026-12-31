# ASH 4.0 beta

Native ARM64 Android assistant for Android 12–16. Install ASH-4.0.apk over the signed 3.0 beta. Keep your existing app installed to retain its private history and preferences. This beta requires no root. Local commands do not need an API key.

## First minute

1. Open Voice → Start live voice. Allow microphone and notification access. Ask “What time is it?” then say “Open YouTube”.
2. If Ash mishears a name, open Controls → App names. Select your app, enter what the transcript shows and save. Say “Open” followed by that name. Remove mappings with Forget names. Only visible launcher apps in your current profile can be matched. Ambiguous results require a personal shortcut.
3. For hands-free control across apps, enable ASH in Controls → Screen controls. This optional Accessibility service has extensive access to visible text and actions. Only enable it if you trust this build. Android or Realme may limit background launches. Without access, look for a launch notification.
4. Switch between the top island and draggable side bubble in Controls. These are overlays. Tap to return or interrupt and hold to end. If the pill covers another app’s controls switch to the bubble.
5. For conversation, open Chat → Keys and enter your own provider key. Choose AI voice at session start. Ask for a long explanation, then interrupt by saying “Open Chrome”. If the speaker triggers false interruptions, lower the volume, use headphones or turn off Setup → Speak over replies.

## Voice and privacy

- The mic stays active during live replies with interruption enabled. Android echo cancellation is requested if available. Local Silero speech detection and comparison with recent Piper samples help filter playback. Around half a second of recent audio is buffered in memory during reply monitoring. A successful interruption stops playback, discards queued speech and cancels the active AI request. A provider may already have received the request. Confirmation prompts pause interruption. Wait until Listening to confirm or cancel.
- Voice → Start Hey Ash standby listens locally for up to two hours. Say “Hey Ash” with the phone unlocked. After about 18 seconds of inactivity Ash returns to standby. Say “go to sleep” to return sooner. Say “stop listening” or press End to terminate. Direct live voice lasts up to 30 minutes. Device power management can end sessions earlier. Locked phones require manual unlocking. Wake words cannot verify identity.
- TinyASR runs locally in Android System WebView. Select Hindi in Setup. Mixed language results vary. English live speech uses Piper, with Android speech synthesis for Hindi and fallback. Speech quality varies by engine. Optional Groq Whisper uploads detected voice clips, including potential bystanders, only with session consent. Local mode does not send voice to a cloud AI. Web searches and opening web pages use the network.
- AI conversations share text and up to ten recent messages with Groq or NVIDIA. Auto tries Groq first and may use NVIDIA. Voice “web search …” requires a compatible Groq model. Provider fees and limits may apply. Keys and up to 200 chat messages use Android Keystore backed encryption. Chat → Clear erases local conversation history. App name mappings are stored in private preferences. No ChatGPT account login.
- Try “Instagram kholo”, “open Chrome then scroll down”, “go back twice”, “which app is open”, “open quick settings”, “set volume to 40 percent” and “search YouTube for physics”. Screen reading, tapping and text replacement require review. Confirm only in a trusted environment. Manually operate payments, login, protected screens and permissions. Going home leaves an app running. No arbitrary device control or force stopping apps.

## Verification

Android signature, APK integrity, alignment, JVM routing and audio state checks, TinyASR repeated decoding, and desktop Silero and wake simulations. Synthetic wake tests missed some phrases. No phone, emulator or authenticated provider test was available. Interrupt accuracy, background launches, power, UI layout, Hindi speech, latency and lock behavior still need device testing.

## Build from source

On Linux with Java 21, ECJ 3.40.0, Python 3, Android platform 36 and build tools 36, set ANDROID_JAR, BUILD_TOOLS, ECJ_JAR, KEYSTORE and KEYSTORE_PASSWORD. Run bash fetch.sh, bash build.sh and bash test.sh. Supply your own signing key. Source omits signing credentials, SDK and downloadable model binaries. Check hashes in deps.sha256 and assets/checksums.

Node tests/repeat.js accepts a 16 kHz mono signed little endian English PCM file containing the word country. Run python tests/voices.py and then python tests/interrupt.py with numpy and sherpa-onnx 1.12.26 to test synthetic audio. The first script writes ../sample.pcm.

## Components

See assets/licenses and assets/lj/MODEL_CARD. Android runtime and KWS and voice model downloads come from https://github.com/k2-fsa/sherpa-onnx/releases (runtime 1.12.23, GigaSpeech Zipformer, VITS Piper LJ Speech). Other components include https://github.com/espeak-ng/espeak-ng, https://github.com/dkaraush/tinyasr, Telegram TinyASR, Silero VAD, Kotlin and ONNX Runtime. Verify third-party license conditions before redistribution.
