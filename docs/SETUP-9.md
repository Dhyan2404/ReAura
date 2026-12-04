# Regain Dhyan 9 — full glass edition

Android 9.0.0 · native Windows 9.0.0 · extension 13.0.0.

The richer purple glass design is back: original character artwork, a large focus dial, clearer checklists, shaded medals, weekly focus bars and ambient sounds. File size was not used as a design constraint. Windows includes the complete desktop runtime.

## Install or update

1. **Android:** install `Regain-Dhyan-9.0.0.apk` over the existing native app. The package and signing certificate are unchanged. Keep the existing installation to retain your data.
2. **Windows 10/11 x64:** quit the previous Regain from its tray menu. Extract `Regain-Dhyan-9.0.0-Windows-Full.zip` to a permanent folder and open `Regain-Dhyan.exe` inside it. Keep the entire folder together; the supplied DLLs are the included native .NET desktop runtime. A separate .NET or browser-runtime installation is not required. Windows startup points to this folder.
3. **Browser:** extract `Regain-Dhyan-Extension-13.0.0.zip`. For an existing unpacked extension, replace files in that same folder, then click Reload on the browser's extensions page. For a new install, enable Developer mode and choose Load unpacked on the folder containing `manifest.json`.

Existing Windows history, device identity and protected AI keys remain in `LocalAppData/RegainDhyan4`. The release contains no private signing key or user AI key. Windows is native WPF with Win32 tracking; Android uses native Views and Canvas. Neither app embeds a browser.

## Pair your devices

Existing pairings can keep syncing. For a new pair, on Android choose Settings → Make this phone primary, enable sync, then Scan companion QR. Windows and the extension generate the QR; your primary phone scans and approves it. The default database is `dhyan`. Remove companions from Android Settings → Manage / remove devices.

Live sync, server-aligned timer timestamps, automatic study timing and same-PC browser/Windows usage reconciliation are retained. Unknown activity is not confirmed studying. Configure the Gemini key separately on each device that needs AI; an existing protected Windows key is reused. Production Firebase/Gemini access was not exercised during this build. Server role rules are supplied in source; this release did not deploy them.

## Your goal, without extra widget controls

The Android launcher widget and Windows goal widget are display-only goal cards. They show progress and the original character's state. Tap to open Regain. Android's widget supports resizing; re-add an old widget if the launcher retains an earlier layout.

Timer controls remain in the app, Android notification and floating timer. The floating timer's × minimizes it into a visible right-edge time tab. Tap that tab to restore the bar. The session keeps running.

## Instagen and app allowances

Android → Blocking → Choose apps lists installed launcher apps, including modified clients such as Instagen, using their actual package identity.

- `0h 0m` blocks an app immediately.
- A positive daily allowance asks how much time you want for each visit.
- A five-minute visit prompts again when its window expires. You can return to focus or request another custom window, capped by the remaining daily budget.
- Actual foreground use is deducted. Leaving after two minutes of a five-minute request spends two minutes and preserves the unused allowance.
- Exhausted budgets stay blocked until the next local day. Background and screen-off intervals do not consume the grant.

Enable Accessibility and Usage access for blocking and timed visits. Modified Reels/feed interfaces may require updated view IDs; full-app blocking uses the selected package identity.

## Sound and appearance

Today exposes white, pink and brown noise, soft rain and ocean wash. These ambient beds are generated locally in each app. The original supplied character and notification sound assets remain bundled. Use Sound off to stop ambient playback. Android also stops its ambient bed when its activity is destroyed; Windows stops it when quitting.

The browser defaults to the restored dark glass appearance on upgrade. Settings retains light and system choices. Native mobile navigation and browser page changes use short transitions; Android system animation settings and browser reduced-motion preferences are respected.

## Validation

183 app checks passed, plus a self-contained launcher smoke check. Both native apps compile and the Android update signature verifies. Native rendering, widgets, overlays, Windows startup and actual audio output still need a physical-device pass. See `Regain-Dhyan-9-Validation.md` for coverage and limits.
