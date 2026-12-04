# Dhyan 11 — changes in this polish pass

This pass began at 14:16 UTC on 18 October 2026. It continues the native v10.1 release; it does not replace the apps with web wrappers.

## Identity and appearance

- One visible name: Dhyan. Android update identity, pairing protocol and storage paths stay compatible.
- Original glass “d” mark for Android, Windows and Chrome; Windows now launches as `Dhyan.exe`.
- Correct version labels, clearer connection copy and fewer duplicate headings in settings.
- Matching device dialogs with destructive-action styling, focus management and Escape dismissal.
- Native Windows keyboard focus outlines and responsive two-column cards.
- Glass pairing panels use the current palette instead of the old green surface.
- Browser account, reconnect and empty-device states use the same spacing and materials.

## Account and connection behavior

- Windows and browser companion sign-out clears local connection/cache and requires a new QR.
- Unfinished timers and unsynced edits prevent sign-out instead of being silently discarded.
- Tracking stops on sign-out; Windows also removes its saved AI key.
- Late listener callbacks and queued writes cannot restore the signed-out offscreen cache.
- Pending enrollment requests are canceled on pause/sign-out; reconnect refuses to replace unfinished work.
- Pause sync keeps edits locally and flushes them on resume.
- Windows has an explicit retry action and increasing retry delays after failures.
- Delayed Windows authentication, enrollment and clock responses respect pause/sign-out; canceled requests do not restore credentials or open another stream.
- The primary phone retains its owning identity and offers pause-sync, device management and backup controls.
- Phone device naming is available beside the current phone in Connected devices.
- Device-list wording describes approval, without pretending every listed device is online. Windows account status refreshes live without replacing a displayed pairing QR.

## Daily use

- Phone account/QR controls appear first; database/recovery details move into connection options.
- Phone permissions open in a dedicated native sheet with readiness labels.
- Native pages remember their scroll positions; Android Back returns to Today.
- Browser preference/blocker drafts survive navigation and incoming updates until saved.
- Browser skip navigation, labeled navigation regions and native selected-tab states improve keyboard/screen-reader use.
- Device-name Enter submits; canceling logout/removal leaves state untouched.
- Native strict timers visibly disable pause/finish actions.
- Android goal deletion asks before removing the goal; browser goal deletion uses a matching confirmation.
- Signed-out browser popups show a connection action and hide timer/task controls. Tracking and AI toggles remain disabled until reconnecting; connection dots and save messages reflect the actual state.
- Light-theme secondary controls have a visible fill and border.
- Native tracking-off paths stop foreground inspection and clear stale app identity; stale AI results are discarded.
- Windows UI updates run at a lower cadence, idle sync checks do less work, and active timers still complete in the background.
- Repeated stylesheet builds no longer accumulate extra blank lines.

Existing allowance accounting, Instagen package selection, tuition blocks/breaks, original character states, 20 medals, display-only goal widgets, timer edge tabs and same-PC usage reconciliation are retained. See the validation notes for what was actually exercised. This is not a claim of complete original-app parity or that every possible bug is fixed.
