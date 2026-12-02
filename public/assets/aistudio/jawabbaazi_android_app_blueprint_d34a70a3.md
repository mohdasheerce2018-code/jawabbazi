# JawabBaazi — Android Game Show App Blueprint & Technical Plan

**Tagline:** *Har Baari, Asli Maza*  
**Platform:** Native Android (Kotlin + Jetpack Compose + Material Design 3)  
**Target Builder:** Google AI Studio (Build Mode -> Android)  
**Alternative Names:** *BaithakQ*, *MehfilPlay*, *SabhaShow*

---

## 1. Product Vision & Research Summary

Traditional TV family survey shows work with two fixed teams on a studio stage. In real life—during family dinners, festivals, college hangouts, or travel—groups vary from **1 solo player** to **3, 5, 8, or 12 individual players** where everyone wants to compete for their own score while one person acts as the **Host** (reading questions aloud, checking spoken answers, and awarding points).

**JawabBaazi** solves this with a host-first, turn-aware native Android game show engine:

- **1 to 12+ Players Seamlessly:** Supports Solo play, Individual Showdown (every player for themselves), and optional Team Mode (2–4 teams).
- **Crystal-Clear Turn Spotlight:** Always shows whose turn it is (*"Current Turn: Rahul"*), who is next (*"Up Next: Priya"*), and who gets a **Steal/Pass** opportunity if an answer is missed.
- **Host-Controlled Verification:** The Host reads the question from the phone, uses a private **Host Peek** toggle when needed so answers do not leak to nearby players or a casted TV screen, and taps to reveal matching answers, award points, or trigger strikes.
- **Structured Question Groups:** Questions are neatly divided into relatable Indian categories and round formats, plus a built-in **Custom Pack Creator** for family or friend-group inside jokes.
- **100% Offline & Secure:** Powered by a local Room database with zero external servers, zero raw API keys, and zero lag.

---

## 2. Game Modes & Turn Mechanics

| Mode | Players | How It Plays | Best For |
| :--- | :--- | :--- | :--- |
| **Individual Showdown (Primary)** | 2–12 Individual Players | Turn rotates player-by-player with a prominent Turn Spotlight. Host asks the active player, checks the answer, and awards points directly to that player's scoreboard. | Family gatherings, friend groups, parties |
| **Solo Challenge** | 1 Player | Play-Along **Top-3 Rank Challenge** (pick #1, #2, #3 from 6–7 options for up to 500 points) and **Timed Solo Survey Quiz** with streak tracking. | Solo play, daily brain-teaser |
| **Team Clash (Optional)** | 2–4 Teams | Classic survey board with 3 Strikes (`X X X`), Round Pot, Steal Chance, and Rapid-Fire Finale. | Large family groups (8–20 people) |

### Turn Control & Fairness Engine
1. **Sequential Rotation:** Automatically cycles Player 1 -> Player 2 -> ... -> Player N -> Player 1.
2. **Pass & Steal Option:** If the active player gives a wrong answer or says "Pass", the Host taps **Pass / Steal** to immediately spotlight the next player for a bonus steal attempt (configurable +50% or full remaining tile points).
3. **Random Turn Picker (Party Twist):** Optional "Spin Next Player" toggle that picks a random player who has not played in the current round yet.
4. **Manual Override:** Host can tap any player chip in the live scoreboard bar to assign a turn or adjust points manually if needed.

---

## 3. Question Formats & Category Groups

### 4 Built-in Question / Round Types
1. **Survey Flip-Board (Top 5–7 Answers):** Host reads a survey prompt (e.g., *"100 Indians se poocha: Subah uthte hi sabse pehle kya karte hain?"*). Hidden tiles show numbers 1–6. Host taps whichever answer the player guesses -> tile flips in 3D to reveal text + survey points (totaling 100 pts per question).
2. **Direct Q&A / Host-Checked Trivia:** Host reads a question, uses the **Host Peek** eye button to view the official answer privately, and taps **Correct (+100)**, **Partial/Bonus (+50)**, or **Wrong / Pass**.
3. **Top-3 Rank Challenge:** Displays 6–7 options; the player locks their #1, #2, and #3 picks in order. Exact rank matches earn full points (up to 500 pts); right option in wrong rank earns partial points.
4. **Rapid-Fire Finale (60s Blitz):** 5 rapid questions with a 60-second countdown timer and instant point tally for the final showdown.

### 8 Pre-Loaded Question Category Groups (Hinglish & English Toggle)
Pre-populate at least **80+ curated questions** divided cleanly into 8 groups:

| Group | Focus & Sample Theme |
| :--- | :--- |
| **1. Desi Ghar & Family** | Everyday Indian household habits, parents' classic dialogues, Sunday routines |
| **2. Chai, Khaana & Street Food** | Pani puri, monsoon snacks, biryani debates, kitchen staples |
| **3. Bollywood, OTT & Memes** | Iconic dialogues, classic songs, binge-worthy shows, pop culture |
| **4. Cricket & Indian Sports** | IPL moments, World Cup memories, gully cricket rules |
| **5. Dosti, College & Office** | Late-night plans, exam excuses, corporate phrases, WhatsApp groups |
| **6. Shaadi, Tyohaar & Travel** | Indian weddings, Diwali/Holi traditions, train journeys, hill stations |
| **7. India GK & Smart Trivia** | Cities, landmarks, inventions, everyday general knowledge |
| **8. Custom Packs (User Created)** | Host can create unlimited custom groups, add/edit questions, and export/import JSON |

---

## 4. Visual Design System & Anti-AI-Slop Guidelines

To ensure **JawabBaazi** looks like a flagship broadcast game app—and **never** like a generic AI-generated template—follow these strict visual rules:

### Color Palette (Broadcast Stage Dark — Default)
- **Stage Background:** Deep Royal Navy `#0A1128`
- **Card / Board Surface:** Midnight Slate `#162044` with crisp `1dp` border `#2A3A6E`
- **Primary Accent / Trophy Gold:** Championship Gold `#F4B400`
- **Active Turn Spotlight:** Crisp Stage Cyan `#0EA5E9`
- **Correct / Points Awarded:** Studio Emerald `#16A34A`
- **Wrong / Strike Alert:** Broadcast Crimson `#DC2626`
- **Primary Text:** Crisp Off-White `#F8FAFC`
- **Secondary Text:** Cool Slate `#94A3B8`
- *(Also support a clean Studio Light theme: `#F8FAFC` background, `#FFFFFF` cards, `#E2E8F0` borders, deep navy text.)*

### Typography & Layout Rules
- **Tabular Numerals (`fontFeatureSettings = "tnum"`):** Mandatory on all score counters, point tiles, and countdown timers so digits never jump horizontally during animations.
- **Strict Restraint:** Zero emojis in UI buttons, tabs, or headers. Zero neon rainbow gradients. Zero generic "AI" badges. Use only sharp **Material Rounded/Outlined Vector Icons**.
- **Spacing Grid:** Consistent `16dp` outer screen padding, `12dp` between cards, `8dp` internal chip gaps.
- **TV-Cast Friendly Landscape:** Adaptive layout so Portrait is optimized for one-hand Host control and Landscape expands the Survey Flip-Board and Live Leaderboard side-by-side for Smart TV screen mirroring.

### Motion & Audio Design
- **3D Flip Tiles:** Smooth horizontal/vertical Compose `graphicsLayer { rotationX / rotationY }` flip animation when revealing a survey answer.
- **Strike Overlay:** Brief, high-impact crimson `X` overlay (1, 2, or 3 strikes) with subtle haptic feedback (`LocalHapticFeedback`).
- **Turn Transition Banner:** Animated spotlight banner announcing the next player's name and avatar color.
- **Zero-Asset Sound Engine:** Synthesized audio cues via Android `ToneGenerator` (correct chime, wrong buzz, timer tick, pass whoosh, podium fanfare) with a persistent Mute button in the top bar—guaranteed never to fail from missing audio files.

---

## 5. Screen-by-Screen Architecture

1. **Home Hub:**
   - Brand header (`JawabBaazi`) + quick Resume Match card (if a game is paused).
   - 3 clean mode cards: **Individual Showdown (2–12)**, **Solo Top-3 Challenge**, **Team Clash**.
   - Quick links to **Question Groups** and **Match History**.
2. **Match Setup Wizard (2 Quick Steps):**
   - *Step 1 (Players):* Add 1 to 12 player names with auto-assigned distinct avatar color badges; reorder or pick turn style (Sequential / Pass-Steal / Random).
   - *Step 2 (Groups & Rules):* Multi-select Category Groups, choose Round Format (Survey / Direct Q&A / Mixed), Number of Rounds (3, 5, 7, 10), Multiplier rule (1x / 2x Final Round), and Language (Hinglish / English).
3. **Live Host & Game Stage Screen:**
   - **Top Turn Spotlight Bar:** Clearly displays `CURRENT TURN: [Player Name]` + `NEXT: [Player Name]` + Round counter & Mute/Host-Peek icons.
   - **Question Card:** Category badge, round multiplier badge (`1x` / `2x`), and large readable question text.
   - **Interactive Answer Area:**
     - *Survey Mode:* Numbered flip-tiles (1–6). Host taps a tile to flip & award points directly to the active player (or round pot).
     - *Host Peek Toggle:* Eye icon lets the Host subtly preview hidden answers in a compact bottom sheet without flipping them on the main board.
     - *Direct Q&A Mode:* "Reveal Answer (Host Only)" card + `Correct`, `Half Points`, `Wrong / Strike`, and `Pass to Next Player` controls.
   - **Live Scoreboard Strip:** Horizontal scrollable pill strip of all players sorted by score, highlighting the active player and allowing 1-tap manual turn jump or score adjustment.
4. **Podium & Match Summary Screen:**
   - Animated 1st / 2nd / 3rd Place Podium with final scores.
   - Full individual rankings table + auto-awarded fun titles (*Top Scorer*, *Steal Master*, *Longest Streak*).
   - One-tap **Rematch (Same Players)** or **New Game**.
5. **Question Groups & Custom Pack Studio:**
   - Browse all 8 category groups with question counts and search.
   - `+ New Group` and `+ Add Question` forms (supports both Survey multi-answer with point weights and Direct Q&A).
   - Local JSON Export & Import for sharing custom family packs.

---

## 6. Data Model & Security Architecture (Offline-First)

- **Pattern:** MVVM + Jetpack Compose + Kotlin Coroutines + `StateFlow` (rotation-safe).
- **Local Persistence (Room Database):**
  - `CategoryGroupEntity` (`id`, `name`, `description`, `iconKey`, `isCustom`)
  - `QuestionEntity` (`id`, `groupId`, `type` [SURVEY / DIRECT_QA / TOP3], `language` [HINGLISH / ENGLISH], `promptText`, `directAnswer`, `basePoints`)
  - `SurveyAnswerEntity` (`id`, `questionId`, `rank`, `answerText`, `points`)
  - `MatchSessionEntity` & `PlayerScoreEntity` (auto-saves active game state so accidental app close never loses scores)
- **Privacy & Security:**
  - Zero internet permission required for core app.
  - Zero hardcoded API keys.
  - *(Optional Phase 2)* If unlimited AI-generated question packs are desired later, integrate **Firebase AI Logic + Firebase App Check** in Google AI Studio so Gemini calls stay authenticated without embedding raw keys in the APK.

---

## 7. Build Strategy for Google AI Studio

1. **Step 1 (Core Build):** Attach this `.md` file in Google AI Studio (**Build -> Android -> Add files**) and paste the Master Prompt provided in chat.
2. **Step 2 (Emulator Verification):** Test all 3 modes in the browser Android emulator:
   - Add 4 individual players -> verify Turn Spotlight switches cleanly on Next / Pass-Steal.
   - Test Host Peek toggle -> ensure answers stay hidden until flipped.
   - Test Custom Group creation -> add 1 custom question and play it.
3. **Step 3 (Phone Install):** Connect your Android phone via USB (ADB) and install directly from Google AI Studio.
