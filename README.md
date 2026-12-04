# ReAura (v4.2)

Liquid-glass JEE study planner, live focus timer, on-device app & Shorts blocker, 2D PDF timetable importer, adaptive system themes, and Focus Champion vs Most Distracted Spotlight Leaderboard across Android, Desktop, Web, and Browser Extension.

## Key Features
- **Nano Banana Liquid Glass Welcome & 5-Step Interactive Tutorial**: Translucent frosted *hello* → *नमस्ते* (`SF-Hello`) handwriting with active tip gleam, optical blur-to-sharp *Made by Dhyan* reveal, and a live playable 5-step tutorial covering **Time & Focus Timer**, **On-Device Blocking**, **JEE Syllabus & FR05 Timetable**, **System Theme & Liquid Glass**, and **Spotlight Leaderboard** (with *Skip tutorial* & Settings replay).
- **Spotlight Leaderboard (Most Focused vs Most Distracted)**: Highlights the **#1 Most Time Focused** champion and the **Most Distracted** person side-by-side with live Cloud Firestore totals.
- **System Themes & Liquid Glass Frost**: Instant switching between **System**, **Dark**, **Light**, and **Black & White OLED** themes with adjustable glass blur.
- **Super Battery Saver**: Stops background polling, sync, and Accessibility inspection when closed (0% background drain) while preserving timer progress in Cloud Firestore + `AlarmManager`.
- **2D Coordinate PDF Timetable Importer & JEE Syllabus**: Matches weekly coaching PDFs strictly to your `FR05` batch row and tracks 10+ subtopics per JEE chapter.
- **On-Device App, Shorts & Reels Blocking**: Blocks chosen apps, YouTube Shorts, and Instagram Reels locally with zero screen content uploaded.
- **Cross-Device & Multi-Phone QR Sync**: Sign in with Google or scan `ZXing` QR codes across two Android phones, PC, or browser.
- **In-App GitHub Updater**: Displays an update badge beside *ReAura* whenever a newer GitHub release `.apk` is available.
- **BYOK (Bring Your Own Key) · Zero Firebase Billing**: Runs directly on Google's free-tier Gemini API key (`AIza…`) stored strictly on-device, and defaults Firestore sync to `(default)` on the free Firebase Spark plan.

## BYOK: How to Get a Free Gemini API Key (No Billing Needed)
1. Open **[Google AI Studio (`aistudio.google.com/apikey`)](https://aistudio.google.com/apikey)** and sign in with Gmail.
2. Click **Create API key** (no credit card or Firebase Blaze billing required for Google AI Studio's free tier).
3. Copy your `AIza…` key and paste it in **Settings → BYOK · Gemini AI key** (Android, Desktop, Web, or Browser Extension).
4. For Firebase cloud sync without billing, keep Database ID set to **`(default)`** (free Spark tier) and deploy only rules (`npx firebase deploy --only firestore:rules`).

## Repository Layout
- `android/` — Native Android app (`com.dhyan.regain.v4`), builds via `build-android.py`
- `shared/` — Shared Web/Desktop UI, 2D PDF importer, syllabus catalog, question bank, Spotlight Leaderboard, and Liquid Glass intro
- `extension/` — Chrome/Edge MV3 companion extension
- `desktop/` & `windows-compact/` — Desktop / Windows companion
- `backend/` — Gemini / Cloud AI helpers
- `firebase/` — Cloud Firestore security rules (`firestore.rules`)
- `tests/` — Automated Node & native test suites (`npm test`)
- `docs/` — Historical UI notes (`docs/history/`) and sample timetable PDFs (`docs/samples/`)
- `scripts/` — Release packaging scripts (`scripts/release/`)

## Build & Test
```bash
npm run build
npm test
```

## Author
- **Dhyan Patel** — [GitHub](https://github.com/Dhyan2404/ReAura) · [Instagram (`@dhyan._patel_`)](https://instagram.com/dhyan._patel_)
