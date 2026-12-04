# ReAura (v3.79)

Liquid-glass JEE study planner, NTA/focus timer, on-device app blocker, 2D PDF timetable importer, and cross-device cloud sync across Android, Desktop, Web, and Browser Extension.

## Key Features
- **Apple-style Animated Intro & Mini Tutorial**: Writes *hello* → *नमस्ते* (using `SF-Hello` vector strokes) → *Made by Dhyan* with an interactive 4-step app tutorial (and *Skip tutorial* / *Replay welcome transition* in Settings).
- **Super Battery Saver**: Stops background polling, sync, and Accessibility inspection when closed (0% background drain) while preserving timer progress in Cloud Firestore + `AlarmManager` across multi-hour gaps.
- **2D Coordinate PDF Timetable Importer**: Matches target batch rows (`FR05`) directly to upper time headers and Day/Date columns while skipping gone dates.
- **On-Device App, Shorts & Reels Blocking**: Blocks selected apps, YouTube Shorts, and Instagram Reels with an Android *"Restricted setting"* setup guide. All usage/blocking checks stay on-device.
- **Cross-Device & Multi-Phone Sync**: Sign in with Google or pair two Android phones / PC / browser using scannable QR codes (`ZXing`), plus a **Global Community Leaderboard**.
- **In-App GitHub Updater**: Displays an update badge beside *ReAura* when a newer GitHub release `.apk` is published.

## Repository Layout
- `android/` — Native Android app (`com.dhyan.regain.v4`), builds via `build-android.py`
- `shared/` — Shared Web/Desktop UI, 2D PDF importer, syllabus catalog, question bank, and intro animation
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
