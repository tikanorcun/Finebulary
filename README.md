# 📚 Finebulary

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2+-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Firestore-FFCA28?style=flat-square&logo=firebase&logoColor=black)
![Version](https://img.shields.io/badge/Version-2.4.6-blue?style=flat-square)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)

**Finebulary** is a modern, feature-rich vocabulary learning and language mastery application built for Android using Jetpack Compose and Material 3. It combines scientific spaced repetition, AI-powered course generation, AI micro-stories, offline idiom dictionaries, IELTS Academy reading passages, **real-time live room duels**, **Firebase Cloud Firestore community decks**, **in-app camera QR scanning**, **P2P course sharing**, and **gamified streak tracking** to supercharge your language learning journey.

---

## ✨ What's New in Version 2.4.6

- 🎨 **Magazine-Style Academy Studio**: Replaced the legacy static wizard form with an editorial layout featuring a gradient **"🎲 Surprise Me"** hero card, horizontal colorful category carousel, and quick BottomSheet pills for Language & CEFR Level.
- 🧠 **Generate from My Vocabulary**: Pick any folder (or all saved words) to have AI naturally weave up to 10 of your own words into your reading passage.
- 🔄 **Category-Aware Dynamic Topics**: Topic suggestions now change dynamically per category with smooth animations and a one-tap Shuffle button.
- 🔦 **Interactive Spotlight App Tour**: First-time users now get a sleek coach-mark spotlight tour right on the home screen highlighting all 7 key features, with a **"Replay App Tour"** option in Settings.
- 📱 **Responsive Home Screen Layout**: Cards, icons, and spacing now adapt dynamically to screen height so all buttons—including Settings—fit cleanly on a single screen with proper system bar insets.
- 🧹 **Unified Onboarding Flow**: Replaced the legacy dual onboarding/tutorial dialogs with a single, modern interactive walkthrough.
- ⚔️ **Guest Live Lobby Routing Fix**: QR code scanning or entering a 4-digit code now correctly routes guest players into the Live Lobby dialog (`LiveLobbyDialog`) to tap "Ready!", ensuring both Host and Guest meet in the lobby before the countdown starts.
- 🤝 **Synchronized Live Lobby Ready Button**: Both players tap "Ready!" in the lobby to trigger simultaneous 3.. 2.. 1.. countdowns and start at the exact same moment.
- 🏆 **Auto-Win Forfeit Handling**: If an opponent leaves or closes the app during a live duel, the remaining player instantly receives a Forfeit Victory (`🏆 HÜKMEN ZAFER SENİN!`).

- ⚔️ **Real-Time Live Room Duels**: Create live duel rooms with 4-digit codes or QR codes for simultaneous real-time battles with live progress bar score tracking!
- 🌐 **Firebase Cloud Firestore Integration**: Live community decks, admin-moderated course publishing (`isApproved`), and cloud-synced global leaderboards.
- 📷 **In-App Camera QR Code Scanner**: Instant 0.2s camera scanning powered by CameraX and Google ML Kit Barcode Scanning.
- ⚙️ **Streamlined Settings**: 3 clean categories (Appearance & Interface, Notifications & Feedback, Data & Services), dedicated Flag Language Selection Modal (`🇹🇷` / `🇬🇧`), and zero suffocating sliders.
- 🎨 **Modern 2026 UX & Navigation**: Clean 3-tab layout (`[📝 Words]`, `[📁 My Decks]`, `[🌐 Explore]`) with a bottom action bar.

---

## ✨ Core Features & Capabilities

### ⚔️ Real-Time Live Room Duels & Async Challenges
- **Real-Time Live Rooms**: Create rooms with 4-digit codes or QR codes. Both players compete simultaneously in real-time with sub-second Firebase `addSnapshotListener` score bar sync!
- **100% Fair Snapshot Packets**: Self-contained, immutable duel packets with deterministic random seeds (`seed`) ensuring identical question sequences for both players.
- **Post-Duel Library Save**: Add challenge decks directly to your personal library with a single tap after any duel.

### 🌐 Firebase Cloud Firestore & Global Leaderboards
- **Live Community Deck Library**: Explore decks created by users worldwide in the `[🌐 Explore]` tab.
- **Admin Moderation Queue**: Community submissions are stored safely (`isApproved: false`) until approved by the admin in Firebase Console (`isApproved: true`).
- **Cloud-Synced Global Leaderboards**: Live real-time XP score tracking and 1-2-3 podium view for public & official decks.

### 📷 In-App Camera QR Scanner
- **CameraX + Google ML Kit**: Built-in camera scanner detects duel links and 4-digit room codes in 0.2 seconds.
- **Universal Deep Linking**: Universal scheme `finebulary://duel?data=...` and fallback link support.

### 🧠 Automatic Smart Spaced Repetition (SRS)
- **Automatic Weak-Word Priority**: Algorithms automatically prioritize weak words (lower repetitions and lapse counts first) by default without requiring artificial daily caps or complex toggles.
- **Multi-Modal Review Modes**: Multiple choice, spelling, pronunciation shadowing, writing, and word matching.

### ⚙️ Streamlined Settings & Flag Language Selection Modal
- **Dedicated Language Selection Modal**: Switch app interface language instantly between Turkish `🇹🇷` and English `🇬🇧` with flag icons.
- **Clutter-Free 3-Section Layout**:
  1. 🎨 **Appearance & Interface**: App Language, Folder Layout Style (Grid/List), Live Color Palette Swatches (Warm, Ocean, Forest, Night+, System), Dark Mode.
  2. 🔔 **Notifications & Feedback**: Daily Reminder Time, Sound FX, and Haptic Feedback.
  3. 💾 **Data, Services & About**: AI Keys Hub, Database Backup/Restore, App Tour Replay, Danger Zone, and Version Info (`v2.4.6`).

### 📚 Offline Idioms & Expression Engine
- **Built-in Offline Dictionary**: Integrated 100% offline dictionary featuring 150+ common English idioms, phrasal verbs, and expressions.
- **Multi-Meaning Translation Engine**: Queries dictionary parts-of-speech and alternative non-literal meanings without requiring cloud AI keys.

### 🎓 IELTS & Academy Reading Mode
- **Card-Based Creation Wizard**: Guided CEFR level selector (`A1` to `C2`), category filters, and quick topic suggestions.
- **Karaoke Reader & Sentence Shadowing**: Sentence-by-sentence reading highlights, adjustable speed controls, and mic-based pronunciation shadowing with live accuracy scoring (%).

### 🤝 P2P Course Sharing & System File Association (`.finebulary`)
- **P2P Decks & Course Export**: Share any vocabulary folder as a lightweight `.finebulary` file via WhatsApp, Telegram, or Email.
- **System-Wide "Open With" Integration**: Tap any `.finebulary` package in external file managers or messengers to open Finebulary and auto-import instantly.

### 💾 100% Complete Backup & Restore
- **Full Database & Preference Backup**: Complete JSON export/import covering courses, words, SRS states, IELTS Academy reading passages, test answers, daily streaks, voice API keys, theme palettes, and study targets.

---

## 🛠️ Tech Stack & Architecture

- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) & [Material 3](https://m3.material.io/)
- **Architecture**: MVVM (Model-View-ViewModel) with Unidirectional Data Flow (UDF)
- **Dependency Injection**: [Hilt](https://dagger.dev/hilt/)
- **Cloud Database**: [Firebase Cloud Firestore](https://firebase.google.com/docs/firestore)
- **Local Persistence**: [Room Library](https://developer.android.com/training/data-storage/room) & [DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore)
- **Camera & Scanning**: [CameraX](https://developer.android.com/training/camerax) & [Google ML Kit Barcode Scanning](https://developers.google.com/ml-kit/vision/barcode-scanning) & ZXing
- **Asynchronous Operations**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-guide.html) & `StateFlow`
- **Background Tasks**: [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- **Networking**: [Retrofit](https://square.github.io/retrofit/) & Gson & OkHttp
- **AI Integration**: Google Generative AI (Gemini SDK), OpenAI, Groq, DeepSeek & OpenRouter

---

## 🔑 Configuration & API Keys

### 🟢 What works WITHOUT API Keys?
Core features work out-of-the-box for free:
- Real-Time Live Room Duels & Async Challenges
- Firebase Cloud Firestore Community Decks & Global Leaderboards
- In-App Camera QR Code Scanning
- 100% offline Idioms & Phrasal Verbs dictionary lookup
- Free Google Translate & MyMemory translation & dictionary lookups
- Manual vocabulary entry, editing, and folder migration
- Full JSON backup and restore (courses, words, passages, streaks, settings)
- P2P course sharing and importing (`.finebulary` files)
- Spaced repetition review sessions and daily statistics
- Local Device TTS speech synthesis

### 🤖 What requires API Keys?
To unlock advanced features, configure your keys inside **Settings > Connectivity & AI**:
- **Gemini / OpenAI / Groq / DeepSeek / OpenRouter**: For AI course generation, automated definitions, and AI micro-stories.
- **Pexels**: For fetching high-quality contextual images.
- **OpenAI TTS / ElevenLabs / Azure / Deepgram**: For ultra-realistic cloud voices.

---

## 📄 License

Distributed under the **MIT License**. See [LICENSE](LICENSE) for more information.
