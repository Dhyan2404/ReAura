# Dhyan 12 — liquid glass edition

Android 12.0.0 · native Windows 12.0.0 · extension 16.0.0.

Liquid glass now covers navigation, goal cards, timer controls, forms, dialogs, medals, blocking screens and page overlays. Original character artwork is preserved. File size is not a design constraint; Windows includes the complete desktop runtime.

## This reference update

Today follows the supplied image with navy/violet illumination, a lime goal ring, the original character, raised glass mode controls and a circular focus dial. The phone has a floating five-tab dock. Medals remain accessible from Today. The goal widget stays display-only.

Android goal credit now follows the same distraction exclusions as the timer. Remote pause/strict state changes update native controls, and browser pause/finish controls unlock at the deadline. Browser settings save only edited fields, preserving unrelated incoming changes; an edited hours field also keeps a newer untouched minutes value. Typed session intentions survive navigation.

## Install or update

1. **Android:** install `Dhyan-12.0.0.apk` over the existing native app. The package and signing certificate are unchanged. Keep the existing installation to retain your data.
2. **Windows 10/11 x64:** quit the previous Dhyan from its tray menu. Extract `Dhyan-12.0.0-Windows-Full.zip` to a permanent folder and open `Dhyan.exe` inside it. Keep the entire folder together; the supplied DLLs are the included native .NET desktop runtime. A separate .NET or browser-runtime installation is not required. Windows startup points to this folder.
3. **Browser:** extract `Dhyan-Extension-16.0.0.zip`. For an existing unpacked extension, replace files in that same folder, then click Reload on the browser's extensions page. For a new install, enable Developer mode and choose Load unpacked on the folder containing `manifest.json`.

Existing Windows history, device identity and protected AI keys remain in `LocalAppData/RegainDhyan4`. The release contains no private signing key or user AI key. Windows is native WPF with Win32 tracking; Android uses native Views, Canvas and Android 13+ RuntimeShader. Neither app embeds a browser.

## Pair your devices

Existing pairings can keep syncing. For a new pair, on Android choose Settings → More connection options → Make this phone primary, enable sync, then Scan companion QR. Windows and the extension generate the QR; your primary phone scans and approves it. The default database is `dhyan`. Remove companions from Android Settings → Connected devices.

Live sync, server-aligned timer timestamps, automatic study timing and same-PC browser/Windows usage reconciliation are retained. Unknown activity is not confirmed studying. Configure the Gemini key on Android and Windows when those devices need AI; an existing protected Windows key is reused. The extension uses the configured backend and does not store a personal API key. Production Firebase/Gemini access was not exercised during this build. Server role rules are supplied in source; this release did not deploy them.

## Your goal, without extra widget controls

The Android launcher widget and Windows goal widget are display-only goal cards. They show progress and the original character's state. Tap to open Dhyan. Android's widget supports resizing; re-add an old widget if the launcher retains an earlier layout.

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

The browser defaults to dark liquid glass. Settings retains light and system choices. Native mobile navigation and browser page changes use short transitions; Android system animation settings and browser reduced-motion preferences are respected.

## Glass rendering

- Android 13 and newer use a native AGSL shader to refract the app’s own background scene. Older Android versions and software rendering use the same beveled Canvas material. The launcher widget and cross-app timer use native painted glass; they do not capture another app or launcher wallpaper.
- Windows uses native WPF retained drawing with enlarged scene sampling along the glass edges, soft highlights and rounded controls. Supported Windows 11 builds also use a matching native title bar. Windows 10 retains its supported frame.
- Chrome uses the bundled liquidGL 3.0.0 library on visible surfaces. Text and controls stay real DOM controls; only a decorative layer is refracted. Chrome’s page overlay uses browser-composited blur in its isolated panel.
- GPU loss or reduced motion falls back to readable CSS glass. Hidden pages release their lenses. Settings → Reduce motion and use lightweight glass disables the browser optical effect.
- Light and System themes update immediately; System follows operating-system changes without reopening the app.

## Validation

Both native packages compile, the Android update signature verifies, and the automated test suites are documented in `Dhyan-12-Validation.md`. Physical Android/Windows rendering, audio, OEM behavior and production account sync remain unverified. A full installed-Chrome test was blocked by this build host; browser UI, GPU and fallback behavior were exercised separately.

## Materials retained from 10.1

Windows now uses native glass sheets for goal, duration and API-key editing, native glass category dropdowns, checklist marks, switches, status pills and in-app messages. Fields keep native typing, masking, keyboard focus and selection. Glass scenes update while scrolling or resizing and stay scoped to their own window.

Android switches and checkboxes use stateful native glass drawables. The same material now reaches app pickers, allowance menus, category menus, sound menus, device confirmations, schedule blocks and dialog actions. A failed switch save restores the control without detaching its listener.

The Chrome overlay has a working opacity preference, immediate System-theme/reduced-motion updates, subtle pointer highlights and readable high-contrast fallbacks. During an active timer, setup fields collapse so pause/resume and finish stay prominent. Closing the panel still leaves the timer running. System permission dialogs and file pickers use the operating system's appearance.

## New account and logout controls

Settings starts with your Dhyan account card. Windows also exposes it on Devices. Pause sync keeps local changes and uploads them when resumed. It does not sign out or disable the local focus timer.

On Windows and the browser, **Sign out of this device** clears the local connection and current study cache, stops activity tracking, and requires a new phone-approved QR to reconnect. Windows also removes its saved Gemini key. Exported backups remain. Finish an active or paused timer and let queued changes finish syncing before signing out; the app refuses to discard them silently.

Signing out is local to that companion. The primary phone retains its history and authority. To remove an old entry from the phone’s approved-device list, use Connected devices → Remove. The primary phone itself offers pause-sync and backup controls because its anonymous identity owns the shared space; this build does not erase that identity through a generic logout button.

Tracking and AI remain off after companion sign-out. Once reconnected, turn them back on in Settings if desired. Windows startup can still open the signed-out app, but it does not resume foreground inspection while signed out.

## Small interaction changes

- Dhyan name and original vector icon across launchers and the browser.
- Phone account and QR controls come before study preferences; permissions open in their own native sheet.
- Phone and Windows pages remember their scroll positions.
- Windows focus/checklist columns stack at narrow widths; the native goal ring and character remain side by side.
- Device rename/removal and logout use matching glass dialogs; Escape cancels, Enter saves a typed device name.
- Browser preferences and blocker drafts survive navigation and incoming sync until you save them.
- Strict timers show disabled pause/finish controls in native apps.
- Turning activity tracking off stops native foreground inspection and clears the old detected app label.
- Windows sync retries back off after errors; the timer continues to complete while the window is hidden.
