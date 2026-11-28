# 📚 Finebulary

![Android](https://img.shields.io/badge/Platform-Android-3DDC84?style=flat-square&logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9+-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg?style=flat-square)

**Finebulary** is a modern, feature-rich vocabulary learning and language mastery application built for Android using Jetpack Compose and Material 3. It combines scientific spaced repetition, AI-powered course generation, AI micro-stories, offline idiom dictionaries, IELTS Academy reading passages, **P2P course sharing**, **frozen snapshot duels**, **home screen widgets**, and **gamified streak tracking** to supercharge your language learning journey.

---

## ✨ Core Features & Capabilities

### 🧠 Scientific Spaced Repetition (SRS)
- **Scientific Review Algorithm**: Long-term memory retention using customizable SuperMemo/Anki-inspired SRS algorithms.
- **Session Capping & Weak-Word Priority**: Configurable daily review caps (10..100 words) and weak-word prioritization to prevent review fatigue.
- **Multi-Modal Review Modes**: Multiple choice, spelling, pronunciation shadowing, writing, and word matching.

### 📚 Offline Idioms & Expression Engine
- **Built-in Offline Dictionary**: Integrated 100% offline dictionary featuring 150+ common English idioms, phrasal verbs, and expressions (*e.g., "a load of waffle" -> "boş konuşma"*).
- **Multi-Meaning Translation Engine**: Queries dictionary parts-of-speech and alternative non-literal meanings without requiring cloud AI keys.

### 🎓 IELTS & Academy Reading Mode
- **Card-Based Creation Wizard**: Guided CEFR level selector (`A1` to `C2`), category filters, and quick topic suggestions (*e.g., "Artificial Intelligence", "Climate Change"*).
- **Dynamic 4-Step AI Generation**: Real-time progress pipeline displaying generation steps (*Vocabulary selection -> Reading passage -> Translations -> Comprehension exam questions*).
- **Karaoke Reader & Sentence Shadowing**: Sentence-by-sentence reading highlights, adjustable speed controls (0.75x - 1.5x), and mic-based pronunciation shadowing with live accuracy scoring (%).

### 📖 AI Micro-Stories & Contextual Learning
- **AI Micro-Stories Generator**: Select words in any folder and let AI generate a short 3-sentence story with **bold target words** and native translations to boost contextual memory.
- **Pexels Multi-Image Carousel**: Fetch and choose from up to 4 image options when adding or translating new words.

### 🤝 P2P Course Sharing & System File Association (`.finebulary`)
- **P2P Decks & Course Export**: Share any vocabulary folder as a lightweight `.finebulary` file via WhatsApp, Telegram, or Email.
- **System-Wide "Open With" Integration**: Tap any `.finebulary` package in external file managers or messengers to open Finebulary and auto-import instantly.
- **Folder Migration**: Move single words or batch selections across folders/courses with an interactive destination picker dialog.

### ⚔️ Rapid-Fire Frozen Snapshot Duels
- **100% Fair Snapshot Packets**: Self-contained, immutable duel packets unaffected by folder edits or internet lag.
- **Co-Op & Local QR Scanning**: Challenge friends side-by-side using instant QR code scanning or shareable challenge links with rich score summary cards.

### ⚙️ Settings Hub & Live API Verification
- **Automated API Key Testing**: Instant background connection test on "Save" for all AI, Image, and Voice providers with real-time status banners (*"✅ Verified & Saved"* / *"❌ Invalid Key"*).
- **Settings Search Bar**: Instantly filter and jump to any setting by name.
- **Live Color Palette Swatches**: Interactive color circles for Warm, Ocean, Forest, Night+ (True Black), and System dynamic accent colors.

### 💾 100% Complete Backup & Restore
- **Full Database & Preference Backup**: Complete JSON export/import covering courses, words, SRS states, IELTS Academy reading passages, test answers, daily streaks, voice API keys, theme palettes, and study targets.

### 📱 Home Screen Widgets & Gamification
- **"Word of the Day" AppWidget**: Native Android home screen widget displaying daily vocabulary with tap-to-open integration.
- **Gamified Streaks & Badges**: Stay motivated with daily active learning streaks (🔥) and unlockable achievement badges (*Streak Master*, *Vocab Hero*, *Duel Champion*, *IELTS Scholar*).

---

## 🛠️ Tech Stack & Architecture

- **UI Framework**: [Jetpack Compose](https://developer.android.com/jetpack/compose) & [Material 3](https://m3.material.io/)
- **Architecture**: MVVM (Model-View-ViewModel) with Unidirectional Data Flow (UDF)
- **Dependency Injection**: [Hilt](https://dagger.dev/hilt/)
- **Local Persistence**: [Room Library](https://developer.android.com/training/data-storage/room) & [DataStore Preferences](https://developer.android.com/topic/libraries/architecture/datastore)
- **Asynchronous Operations**: [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-guide.html) & `StateFlow`
- **Background Tasks**: [WorkManager](https://developer.android.com/topic/libraries/architecture/workmanager)
- **Networking**: [Retrofit](https://square.github.io/retrofit/) & Gson & OkHttp
- **Widgets**: Android AppWidgetProvider Framework
- **AI Integration**: Google Generative AI (Gemini SDK), OpenAI, Groq, DeepSeek & OpenRouter

---

## 🔑 Configuration & API Keys

### 🟢 What works WITHOUT API Keys?
Core features work out-of-the-box for free:
- 100% offline Idioms & Phrasal Verbs dictionary lookup
- Free Google Translate & MyMemory translation & dictionary lookups
- Manual vocabulary entry, editing, and folder migration
- Full JSON backup and restore (courses, words, passages, streaks, settings)
- P2P course sharing and importing (`.finebulary` files)
- Rapid-fire frozen snapshot vocabulary duels with QR codes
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
