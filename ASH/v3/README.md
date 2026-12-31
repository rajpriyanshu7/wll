# ASH 3.0 beta • ARM64 • Android 12–16
Install over the previous beta. Add a provider key under Chat > Keys for conversational answers. Start live voice from Home, Chat or the orb. Choose AI voice once per session if keys exist. Auto routes to Groq and may fall back to NVIDIA. Live "web search ..." needs Groq. Transcripts and up to ten recent messages may be shared, including background conversations picked up by the mic. Cloud replies are stored locally with recent history, not raw recordings. Local mode supports commands, greetings and time.
 
Wait for Listening. Speak, pause about a second, wait for ASH to reply, then speak again without pressing Send. This is turn-taking: the mic pauses during recognition, cloud processing and playback. Interrupt reply cuts off speech. Say "stop listening" during Listening, or use End in the session or notification. Lock ends live mode. 30 minute safety timeout. Live mode uses the TinyASR English or Hindi pack regardless of the legacy one-shot speech setting. System WebView with SIMD and Android TTS required. Try Test voice before starting. Mic thresholds may need tuning on some devices.
 
Enable Accessibility only if you trust ASH. Try "open YouTube", "scroll down", "go home", or "open Chrome then scroll down". For screen actions while another app is visible say "tap Search", "read screen" or "type hello" and then "confirm" or "cancel". Text replaces the focused field. ASH checks that the app window still matches. Use manual controls on sensitive screens. Do not use voice commands around untrusted speakers. No screenshot upload, automatic vision navigation, or screen lock bypass. Use Type or review a command for the older one-shot flow.
 
Tests: tests/repeat.js accepts a 16 kHz mono signed little endian PCM English sample containing the word country, from the project root via node tests/repeat.js /path/to/pcm. Java tests compile alongside Planner, Intentions and Turns on a JDK 17+. Phone behavior and API calls require real device tests.
 
## Hands-free setup

Allow microphone and notifications. Choose Start Hey Ash standby and wait for the standby indicator. Try “Hey Ash, open YouTube” with the phone unlocked. After a reply wait for Listening, then speak your next command. Say “go to sleep” to return to standby or “stop listening” to end. Standby resumes after about 18 seconds of silence and ends after two hours. The microphone stays active during standby. Android or battery management may end the service earlier. If locked, unlock and repeat the request. Optional Accessibility enables the top pill and navigation. Long press the pill to end. Wake words cannot authenticate a speaker.

Local wake detection uses sherpa-onnx. TinyASR runs inside the bundled WebView, with separate Hindi and English models. Mixed-language accuracy varies. Optional Groq Whisper sends utterance audio off device when enabled and approved for the session. Audio may include bystanders. Keep cloud voice off for private conversations.

## AI and privacy

Chat > Keys stores provider secrets encrypted with Android Keystore. Auto tries Groq then NVIDIA. Model names can be overridden. Web requests Groq browser_search with openai/gpt-oss-120b, asks for URLs, cannot guarantee citations. Provider charges/limits may apply. Chat sends typed or confirmed voice text and up to 10 prior messages across providers. Stores up to 200 messages encrypted locally. Clear deletes local conversation. Short English live replies use Piper LJ Speech by default. Hindi and fallback speech use system TTS. No cloud execution of phone commands or screenshot uploads. No ChatGPT login.
Build on Linux using Java 21, Eclipse ECJ 3.40, Android SDK platform 36 and Build Tools 36, Python 3. Run bash fetch.sh then set ANDROID_JAR, BUILD_TOOLS, ECJ_JAR, KEYSTORE and KEYSTORE_PASSWORD to your local paths and password. Run bash build.sh. No signing secrets included. If upstream assets change, use matching files extracted from the delivered APK. See assets/licenses for Apache 2.0. TinyASR from dkaraush/tinyasr, models TelegramMessenger/TinyASR. Silero VAD by Silero Team.

## Verification and dependencies

The APK passed apksigner verification, zipalign and archive integrity checks. Java planner, app routing, reply, turn gate and transcript tests passed. Synthetic speech tests showed occasional missed wake phrases. No physical device, emulator or authenticated provider test was available. Check microphone pickup, playback, battery drain and app launches on your own phone before relying on them. Never use voice confirmation for payments, passwords or security prompts.

For JVM tests run from this directory with JDK 21 and Bash

    javac -encoding UTF-8 -d out/tests src/com/ash/assistant/{Planner,Intentions,Turns,SpeechRules}.java tests/*.java
    for t in PlannerTest AssistantTest TurnsTest SpeechTest; do java -cp out/tests com.ash.assistant.$t; done

After fetching dependencies, tests/voices.py uses Python with sherpa-onnx and numpy to synthesize keyword examples. Android uses sherpa-onnx 1.12.23. See https://github.com/k2-fsa/sherpa-onnx/releases for AAR, GigaSpeech KWS and VITS Piper LJ Speech assets, https://github.com/espeak-ng/espeak-ng for phoneme data and https://github.com/dkaraush/tinyasr for TinyASR. See assets/licenses and assets/lj/MODEL_CARD for notices. Check third-party terms before redistribution.
