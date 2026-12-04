# Dhyan Android 16.0.0

Built from Android 15.1.0. Windows remains 15.0.0 and the browser extension remains 19.0.0; their source is included unchanged.

## Visual direction

This release follows the generated premium Today-screen concept requested in this conversation. Native UI backgrounds and controls now use solid colors, not gradients. The palette is white/grey (#F7F8FA, #FFFFFF), deep green ink (#182B23), forest actions (#28523E), sage goal panels (#E8EEE9) and quiet borders (#DCE3DD). A matching dark theme is included. Typeface: the existing static Outfit Regular and SemiBold assets.

The screenshot is a design reference, not a bitmap pasted over an app. All labels, progress, buttons and navigation are real native Android Views/Canvas. Actual stored study time drives the goal. Existing supplied character artwork changes with focus state. No new illustrative assets or web runtime are required. The screenshot preview uses example test data, not the user's history.

- Compact Dhyan header, date and “Your next good hour.” heading.
- Goal hero with hours/minutes, percentage ring, original companion and visible Edit affordance.
- Compact focus session card with a visible start action, without the oversized empty timer dial.
- Duration and tag are directly editable before starting. The session options menu includes app boundaries and ambient sounds.
- Five equal navigation cells with a clear selected state. At large text sizes labels use shorter names, and timer modes stack vertically instead of breaking words.
- Display-only launcher widget uses the same solid-color direction and saved light/dark preference. It still has no start/stop controls.
- Native theme previews in Settings; quieter action rows replace repeated heavy button containers.
- A compact checklist summary, visible edit/delete menus, completion progress, unfinished tasks first and a 200-character goal limit.

## Interaction and robustness changes

- Search installed apps by name or package, including modified clients. Recycled list rows avoid building an entire installed-app list as separate permanent views.
- Selection belongs to package identity and survives filtering. Duplicate launcher entries become one app; excluded essential packages stay excluded from blocking selection.
- Editing a block list changes only the selections the user changed; other incoming rule fields are retained.
- App allowance can be edited directly. Used/remaining budget is visible, with confirmation before removing a rule.
- Weekday selection uses full names in two columns (one column with large text) and retains the existing Sunday=0 stored format.
- Planner lesson/break rows, a reversible “skip today” control, delete confirmation, and clearer attendance-credit wording.
- Save goal titles, allowances, schedule edits and switches against their latest stored record instead of an old UI snapshot. This reduces stale-form overwrites; it is not a new conflict-resolution protocol.
- Activity has separate phone and shared-device sections, a category summary, largest apps first, a top-10 view and explicit refresh.
- New or removed shared app records update in place while Activity is open. Old activity samples are labelled as old instead of presented as current.
- Async usage rendering checks the active screen generation and destroyed state before updating views.
- Duration errors stay in the open form; new lesson fields also clear the form error when edited.
- Native dialog save listeners are attached immediately after show, rather than waiting for a queued show callback.
- Ordinary UI surfaces and controls use solid native drawables. They no longer invoke the liquid-surface shader. Original medal/character artwork retains its illustrative shading.

## Validation

See `docs/VALIDATION-16.md` for completed checks and limits. Android package identity is `com.dhyan.regain.v4`; version code 170. The existing signing certificate is reused for upgrades. Source archives exclude private signing material and generated build outputs.

## Install

Install `Dhyan-16.0.0.apk` over the existing native Dhyan app. Do not uninstall first if you want to retain local history. Pairing, timer calculations, activity detection, budgets, DNS protection and the stored record protocol are retained.

No production backend was deployed. No physical Android device, OEM launcher, permission flow, GPU frame-time or real cross-device network test was performed. Windows and Chrome were not rebuilt in this Android release.
