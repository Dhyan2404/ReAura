Current Android release: [README-UI16.md](README-UI16.md). Solid-color premium UI, Android 16.0.0; Windows 15.0.0 and extension 19.0.0 unchanged. Older notes below describe earlier releases.

Latest Android update: [README-UI15.1.0.md](README-UI15.1.0.md). Android 15.1.0; Windows 15.0.0; extension 19.0.0. Older release notes below are historical.

Latest Android patch: [README-UI15.0.1.md](README-UI15.0.1.md).

Current UI release: see [README-UI15.md](README-UI15.md) for changes, installation and validation limits.

# Dhyan 12 — your next good hour

Native Android 12.0.0, native Windows 12.0.0 and browser extension 16.0.0.

This update follows the supplied navy/violet liquid-glass reference: circular goal progress, original character art, thinner typography, beveled controls, a focus dial and a floating five-tab phone dock. It also fixes widget distraction credit, stale timer controls and concurrent settings edits. Existing blocking allowances, study schedules, account controls, medals and timer synchronization remain.

Start with `docs/SETUP-12.md`. `docs/CHANGES-12.md` lists this pass; `docs/VALIDATION-12.md` records 295 passing automated checks and the remaining hardware/live-service limits.

Current entry points: `android/`, `windows-compact/Regain.csproj` and `extension/home.html`. Android uses native Views, Canvas and AGSL where supported. Windows uses WPF with Win32 tracking and the complete .NET desktop runtime. Neither native app embeds a browser. Older web/desktop sources remain historical only.

Build the extension with `npm ci && npm run build`. On Windows, `windows-compact/build.ps1` produces `Dhyan.exe` and its runtime. Android and Linux cross-build commands are in the validation notes. Private signing material is excluded from public archives.

Package ID, signing identity, pairing protocol and storage paths remain compatible with existing installations. Native hardware and production Firebase/Gemini validation remain outstanding.

# ReAura
