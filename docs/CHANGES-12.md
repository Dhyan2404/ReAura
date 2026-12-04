# Dhyan 12 — supplied-reference redesign

Android and Windows 12.0.0; Chrome extension 16.0.0. This update continues the existing native apps and preserves their install identities.

## Appearance

- Midnight navy background with violet illumination and brighter cyan/silver glass rims.
- Circular lime goal progress, centered hours/minutes, original character and a fitted remaining-goal caption.
- Thinner home heading and clock typography, with the date beneath the heading.
- Focus studio directly after the goal; supporting metrics follow the main controls.
- Raised glass Timer / Stopwatch / Pomodoro lenses and a larger circular browser/native focus dial.
- Floating five-tab phone dock with a lavender selected lens. Medals remain accessible from Today.
- Native Android dock padding follows the measured dock height, including increased system text size.
- Matching native Windows card/button materials, compact goal widget and browser overlay palette.
- Reduced-motion, GPU-loss and high-contrast fallbacks remain available. Original character assets remain bundled.

## Defects addressed

- Android goal cards previously subtracted only settled distraction time. They now use the same live credit rules as the native timer, including ongoing excluded time and countdown completion.
- Android remote timer changes now invalidate the visible control state. Pause/finish availability also updates at the exact strict-session deadline.
- Browser home and popup controls now allow resuming a paused strict session and unlock at expiry, instead of disabling every strict timer indefinitely.
- Browser settings/blocker drafts retain only changed fields. Saving a draft sends a patch; the background merges it into current settings before validation.
- Editing only hours preserves a newer incoming minutes value, and vice versa. Unrelated remote settings no longer revert when the draft is saved.
- A typed browser session intention survives navigating away and back. Sign-out clears it.
- Android goal captions fit the available space instead of clipping the final words behind the character.
- Android character bitmaps are cached; screen-reader descriptions include live goal progress.
- Windows compact goal progress uses the same current value as its label instead of trailing it over multiple repaints.

## Verification

295 automated checks passed. Android APK signing and native compilation passed; Windows x64 GUI launcher and declared runtime files are validated during packaging. Browser layouts and interactions were exercised in Chrome headless shell, including actual SwiftShader glass rendering.

Physical Android/Windows rendering, platform permissions, production Firebase/Gemini and live multi-device timing remain unverified here. This release does not claim every possible bug is fixed or complete original-app feature parity.
