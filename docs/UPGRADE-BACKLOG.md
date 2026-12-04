# Regain upgrade: 21 implementation tasks

**Status:** backlog and initial audit complete; implementation of this upgrade is pending. Existing installers are unchanged by this planning document.

## Confirmed starting points

- Fresh installations currently assume `(default)`. Requested default: `dhyan`.
- Device removal is not implemented in the current pairing UI/rules.
- The Windows code already registers startup; a real startup health/recovery flow remains to be built and verified.
- Current AI classification skips repeated context for up to one day and has a 200-call daily cap. It does not perform fresh Gemini analysis every ten seconds.
- Measured packaged Windows folder: 369.3 MiB; executable: 234.2 MiB. The supplied size of 452 MB may reflect a different build, extraction or local cache; that exact folder has not been inspected.
- Electron bundles Chromium/V8/Node. A shared-WebView2 build is a size-reduction candidate, subject to compatibility and installed-runtime testing.
- No claim that a metadata classifier knows exact user intent. Unclear or unavailable evidence is explicitly unknown.

## The 21 tasks

### 01. Audit current faults and package size

- [ ] Capture faults in the actual extension, Android and Windows screens; preserve a reproducible baseline. Measure runtime, assets, cache, memory and idle CPU separately.

### 02. Goal-first extension home

- [ ] Put mascot, daily goal ring, focused minutes and next checklist item above the fold; keep a single primary action. Verify both compact popup and full dashboard.

### 03. Simplified navigation and clutter removal

- [ ] Keep Today, Planner, Activity, Medals and Settings as the main destinations; move advanced settings into details panels; remove duplicated metrics and obsolete setup sections.

### 04. Shared liquid-glass design system

- [ ] Use one set of color, type, spacing, radius, glass, shadow and motion tokens across all three clients; verify light/dark themes and readable contrast.

### 05. Regain face and reactive mascot

- [ ] Show the supplied Regain face in the extension and widgets. Define idle, studying, break, distracted, paused, goal-reached and offline states without implying AI certainty.

### 06. Goal checklist and study routine

- [ ] Provide editable daily goals, task completion, task priority, routine templates, reset/rollover behavior and a visible next action. Sync saved changes.

### 07. Milestones through 2,000 hours

- [ ] Add thresholds at 1, 5, 10, 25, 50, 100, 150, 200, 250, 300, 400, 500, 600, 750, 900, 1000, 1250, 1500, 1750 and 2000 credited hours. Deduplicate sessions and exclude breaks/distraction.

### 08. Original 3D medal collection

- [ ] Create original health-style 3D medals using depth, metallic light and subtle tilt; add locked/earned/progress states, details and an unlock animation. Design original artwork rather than copying Apple assets.

### 09. 100 UI and motion work items

- [ ] Complete UI-001 through UI-100 below, with before/after review and reduced-motion behavior. Work-item count does not imply 100 independent new product features.

### 10. Default database: dhyan

- [ ] Use dhyan for fresh connections and carry it in QR payloads. Keep a database selector and preserve already-paired devices until explicitly migrated. Publish and test private rules in dhyan; changing a default alone does not create or migrate a database.

### 11. Device removal and access revocation

- [ ] Give devices readable names and last-seen times. Support confirmed removal, revoke Firestore reads/writes, close invitations issued by a removed device, clean local connection state and verify that reconnect cannot restore access without a new invitation. Removing remote access cannot erase data already downloaded.

### 12. Windows startup and health checks

- [ ] At Windows sign-in, start the background agent and check single-instance lock, tracking helper, permissions/policy, database, pairing, offline outbox, AI configuration and widget. Show specific failures; recover after sleep/unlock.

### 13. Smaller Windows package

- [ ] Measure an Electron trim and a shared-WebView2 alternative. Choose after testing renderer, tray, native tracking, protected key storage, startup, offline sync and widget support. Report actual download/installed size; do not promise a size before measurement or hide runtime dependencies.

### 14. Ten-second activity sampling

- [ ] Read foreground executable, native app label, game identity, browser domain/title when available and idle/lock state. Reassess active activity on a ten-second cadence with timestamps, missed-sample handling and bounded overhead.

### 15. Gemini activity classification

- [ ] Replace the current day-long classification cache/200-call cap with a policy that supports the chosen cadence. Keep confidence, evidence, model, timestamp and error states visible. AI failure or ambiguous evidence produces unknown; no fabricated study credit.

### 16. Research unfamiliar apps and websites

- [ ] Use public app/domain identity for unfamiliar software or websites, with cached lookup results and source links. Keep private window titles, document names and search text out of public web queries. Do not search every ten seconds when identity is unchanged.

### 17. Automatic study timer start

- [ ] When automatic mode is enabled, start an eligible study stopwatch only after confirmed study evidence and a stability window. Use one designated Windows controller. Make the trigger reason visible and allow correction/override.

### 18. Distraction-aware pause and resume

- [ ] Pause the study stopwatch or credited study time when games/distraction are confirmed; resume only after stable study evidence. Preserve accumulated time. Strict lockout deadlines remain enforced independently of credited study minutes; the AI must not cancel strict boundaries.

### 19. Cross-device timer synchronization

- [ ] Use a single authoritative session/phase identity, deterministic transitions, controller lease, offline ordering and idempotent accounting. Test start/pause/resume/stop, automatic state changes, Pomodoro breaks, restart and simultaneous edits on phone/extension/Windows.

### 20. 24 tracking additions

- [ ] Implement TR-01 through TR-24 below with clear source labels, non-overlapping totals where possible, category corrections and useful daily reporting.

### 21. Functional completion and release verification

- [ ] Close the 100 functional work items, regress existing blockers and permissions, measure performance, test real Windows/Android/native Chrome behavior, verify Firestore revocation and offline recovery, scan releases for secrets and publish installers/source with a truthful validation record.

## 100 UI and motion work items

These are individually checkable UI improvements, including fixes and retained behavior. They are not represented as completed or as 100 independent new product features.

### Goal-first home

- [ ] UI-001: Compact goal hero.
- [ ] UI-002: Prominent daily progress ring.
- [ ] UI-003: Study minutes and target together.
- [ ] UI-004: Next-task preview.
- [ ] UI-005: Single primary start control.

### Popup layout

- [ ] UI-006: Fit the compact popup width.
- [ ] UI-007: Eliminate horizontal overflow.
- [ ] UI-008: Readable compact spacing.
- [ ] UI-009: Persistent navigation position.
- [ ] UI-010: Useful empty home state.

### Navigation

- [ ] UI-011: Five clear main destinations.
- [ ] UI-012: Consistent active-tab state.
- [ ] UI-013: Remove duplicated sections.
- [ ] UI-014: Advanced-settings disclosure.
- [ ] UI-015: Stable back-navigation behavior.

### Glass surfaces

- [ ] UI-016: Shared translucent card treatment.
- [ ] UI-017: Readable surface contrast.
- [ ] UI-018: Consistent border highlights.
- [ ] UI-019: Consistent shadow depth.
- [ ] UI-020: Fallback without backdrop blur.

### Typography

- [ ] UI-021: Shared font stack.
- [ ] UI-022: Consistent heading scale.
- [ ] UI-023: Tabular timer digits.
- [ ] UI-024: Readable supporting text.
- [ ] UI-025: Long-label wrapping.

### Spacing and controls

- [ ] UI-026: Shared spacing scale.
- [ ] UI-027: Aligned card headers.
- [ ] UI-028: Consistent button heights.
- [ ] UI-029: Consistent corner radii.
- [ ] UI-030: Adequate touch targets.

### Mascot

- [ ] UI-031: Idle face state.
- [ ] UI-032: Study face state.
- [ ] UI-033: Break face state.
- [ ] UI-034: Distraction face state.
- [ ] UI-035: Goal-complete face state.

### Checklist

- [ ] UI-036: Clear completed-item style.
- [ ] UI-037: Next-task emphasis.
- [ ] UI-038: Priority indication.
- [ ] UI-039: Subtask indentation.
- [ ] UI-040: Useful all-done state.

### Timer presentation

- [ ] UI-041: Clear focus/stopwatch/Pomodoro selector.
- [ ] UI-042: Phase and round labels.
- [ ] UI-043: Visible auto-mode indicator.
- [ ] UI-044: Visible pause reason.
- [ ] UI-045: Clear manual override affordance.

### Medal shelf

- [ ] UI-046: Original metallic medal art.
- [ ] UI-047: Locked silhouettes.
- [ ] UI-048: Earned medal highlights.
- [ ] UI-049: Progress to next medal.
- [ ] UI-050: 2,000-hour final milestone view.

### Medal interaction

- [ ] UI-051: Subtle pointer tilt.
- [ ] UI-052: Keyboard-accessible medal details.
- [ ] UI-053: Unlock reveal.
- [ ] UI-054: Earned-date presentation.
- [ ] UI-055: Motion-free medal alternative.

### Goal motion

- [ ] UI-056: Smooth ring interpolation.
- [ ] UI-057: Checklist completion transition.
- [ ] UI-058: Goal-complete celebration.
- [ ] UI-059: Progress-number transition.
- [ ] UI-060: Celebration dismissal.

### General motion

- [ ] UI-061: Restrained page transition.
- [ ] UI-062: Button press feedback.
- [ ] UI-063: Card expansion transition.
- [ ] UI-064: Modal enter/exit.
- [ ] UI-065: Reduced-motion setting.

### Tracking visuals

- [ ] UI-066: Daily study/distraction comparison.
- [ ] UI-067: Readable app-usage rows.
- [ ] UI-068: Confidence badges.
- [ ] UI-069: Unknown-activity state.
- [ ] UI-070: Current-activity strip.

### Timeline

- [ ] UI-071: Hourly grouping.
- [ ] UI-072: Study/distraction colors.
- [ ] UI-073: Idle and lock gaps.
- [ ] UI-074: Source/device markers.
- [ ] UI-075: Accessible tooltip equivalents.

### Device management

- [ ] UI-076: Readable device cards.
- [ ] UI-077: Current-device badge.
- [ ] UI-078: Last-seen presentation.
- [ ] UI-079: Removal confirmation.
- [ ] UI-080: Removed-device feedback.

### Connection states

- [ ] UI-081: Syncing feedback.
- [ ] UI-082: Offline feedback.
- [ ] UI-083: Queued-change count.
- [ ] UI-084: Actionable database errors.
- [ ] UI-085: AI unavailable feedback.

### Windows surfaces

- [ ] UI-086: Coherent tray menu labels.
- [ ] UI-087: Compact goal widget layout.
- [ ] UI-088: Consistent widget typography.
- [ ] UI-089: Legible transparent timer.
- [ ] UI-090: Startup-health summary.

### Forms

- [ ] UI-091: Clear labels.
- [ ] UI-092: Inline validation.
- [ ] UI-093: Safe unsaved-edit handling.
- [ ] UI-094: Predictable save feedback.
- [ ] UI-095: Readable destructive actions.

### Responsive quality

- [ ] UI-096: Phone narrow-width review.
- [ ] UI-097: Desktop resize review.
- [ ] UI-098: High-DPI scaling review.
- [ ] UI-099: Keyboard focus review.
- [ ] UI-100: Light/dark theme parity.

## 100 functional work items

These include new features, enhancements and compatibility fixes. Existing behavior is marked complete only after regression checks.

### Goals

- [ ] FN-001: Custom daily minute goal.
- [ ] FN-002: Custom weekly minute goal.
- [ ] FN-003: Goal edit synchronization.
- [ ] FN-004: Live credited-time progress.
- [ ] FN-005: Goal completion history.

### Checklist

- [ ] FN-006: Create daily task.
- [ ] FN-007: Edit task details.
- [ ] FN-008: Complete/reopen task.
- [ ] FN-009: Task priority and sorting.
- [ ] FN-010: Subtask progress.

### Routines

- [ ] FN-011: Reusable daily routine.
- [ ] FN-012: Weekday-specific routine.
- [ ] FN-013: Unfinished-task rollover choice.
- [ ] FN-014: Task-to-focus action.
- [ ] FN-015: Routine completion history.

### Focus clocks

- [ ] FN-016: Manual countdown.
- [ ] FN-017: Manual stopwatch.
- [ ] FN-018: Pomodoro focus phase.
- [ ] FN-019: Short/long break selection.
- [ ] FN-020: Pause/resume without losing elapsed time.

### Automatic clock control

- [ ] FN-021: Enable/disable auto study mode.
- [ ] FN-022: Stable study evidence threshold.
- [ ] FN-023: Automatic study start.
- [ ] FN-024: Confirmed-distraction pause.
- [ ] FN-025: Confirmed-study resume.

### Clock safeguards

- [ ] FN-026: Visible trigger reason.
- [ ] FN-027: Manual override.
- [ ] FN-028: Unknown-state handling.
- [ ] FN-029: Strict enforcement separate from credit.
- [ ] FN-030: Single auto-controller lease.

### Native tracking

- [ ] FN-031: Foreground executable capture.
- [ ] FN-032: App display-name lookup.
- [ ] FN-033: Steam game recognition.
- [ ] FN-034: Other native game recognition.
- [ ] FN-035: Idle/sleep/lock exclusion.

### Browser tracking

- [ ] FN-036: Active-domain capture.
- [ ] FN-037: Active-tab change handling.
- [ ] FN-038: Browser-game categorization.
- [ ] FN-039: Private/excluded-site handling.
- [ ] FN-040: Browser/native overlap handling.

### Sampling

- [ ] FN-041: Ten-second active assessment.
- [ ] FN-042: Sample timestamp and lag.
- [ ] FN-043: Missed-sample recovery.
- [ ] FN-044: Bounded processing queue.
- [ ] FN-045: Sampling health indicator.

### AI

- [ ] FN-046: Gemini provider connection test.
- [ ] FN-047: Confidence and evidence schema.
- [ ] FN-048: Changed-context reassessment.
- [ ] FN-049: Visible quota/error recovery.
- [ ] FN-050: Useful unknown classification.

### Research

- [ ] FN-051: Unknown executable lookup.
- [ ] FN-052: Unknown domain lookup.
- [ ] FN-053: Public identity-only search.
- [ ] FN-054: Lookup cache and expiry.
- [ ] FN-055: Saved source links and correction.

### Categories

- [ ] FN-056: Study/distraction category mapping.
- [ ] FN-057: Custom category labels.
- [ ] FN-058: App/domain override.
- [ ] FN-059: Manual historical correction.
- [ ] FN-060: Correction propagation to summaries.

### Daily analytics

- [ ] FN-061: Study/distraction minute totals.
- [ ] FN-062: Native-app breakdown.
- [ ] FN-063: Website breakdown.
- [ ] FN-064: Hourly activity timeline.
- [ ] FN-065: Cross-device daily summary.

### Longer analytics

- [ ] FN-066: Yesterday comparison.
- [ ] FN-067: Weekly comparison.
- [ ] FN-068: Monthly comparison.
- [ ] FN-069: Best study-time window.
- [ ] FN-070: Longest credited study block.

### Milestones

- [ ] FN-071: Twenty milestone thresholds.
- [ ] FN-072: Earn medals from credited time.
- [ ] FN-073: Persist unlock dates.
- [ ] FN-074: Next-medal progress.
- [ ] FN-075: Deterministic medal deduplication.

### Devices

- [ ] FN-076: QR pairing.
- [ ] FN-077: Readable device names.
- [ ] FN-078: Last-seen presence.
- [ ] FN-079: Device removal.
- [ ] FN-080: Server-enforced access revocation.

### Firebase

- [ ] FN-081: Fresh-install default dhyan.
- [ ] FN-082: QR carries database choice.
- [ ] FN-083: Explicit database migration flow.
- [ ] FN-084: Private membership rules.
- [ ] FN-085: Offline outbox recovery.

### Sync

- [ ] FN-086: Task edit sync.
- [ ] FN-087: Goal/settings sync.
- [ ] FN-088: Clock/phase sync.
- [ ] FN-089: Activity summary sync.
- [ ] FN-090: Idempotent session accounting.

### Windows lifecycle

- [ ] FN-091: Start with Windows.
- [ ] FN-092: Tray background mode.
- [ ] FN-093: Startup health checks.
- [ ] FN-094: Sleep/unlock recovery.
- [ ] FN-095: Recover failed tracking helper.

### Maintenance

- [ ] FN-096: Usage export.
- [ ] FN-097: Retention and deletion settings.
- [ ] FN-098: Local backup/restore.
- [ ] FN-099: Measured smaller package.
- [ ] FN-100: Release diagnostics and update compatibility.

## The 24 tracking additions

- [ ] TR-01: Daily study minutes versus distracting minutes.
- [ ] TR-02: Native-app usage breakdown.
- [ ] TR-03: Website/domain usage breakdown.
- [ ] TR-04: Steam and other native-game totals.
- [ ] TR-05: Browser-game totals.
- [ ] TR-06: Browser/native time overlap correction.
- [ ] TR-07: Credited study time versus wall-clock session time.
- [ ] TR-08: Count and duration of automatic distraction pauses.
- [ ] TR-09: Longest continuous distracting period.
- [ ] TR-10: Time taken to return to studying.
- [ ] TR-11: App/tab switch frequency.
- [ ] TR-12: Longest uninterrupted credited study block.
- [ ] TR-13: Hourly activity timeline.
- [ ] TR-14: Most productive time-of-day window.
- [ ] TR-15: Manual category correction with an explanation.
- [ ] TR-16: User-defined categories and mappings.
- [ ] TR-17: Recalculate history after a correction.
- [ ] TR-18: Configurable idle threshold.
- [ ] TR-19: Lock/sleep exclusion and recovery gaps.
- [ ] TR-20: Offline activity buffering with duplicate prevention.
- [ ] TR-21: Yesterday/week/month comparisons.
- [ ] TR-22: Per-device views and a combined view.
- [ ] TR-23: Daily AI insight with confidence and evidence.
- [ ] TR-24: Export, retention and deletion controls.

## Acceptance examples

- Start a stopwatch, open a confirmed game: credited study time pauses, the mascot/clock shows why, and other paired devices show the same state. Return to stable study activity: timing resumes without adding the gaming interval.
- Unknown activity or a Gemini outage: display unknown or AI unavailable; do not fabricate a study classification. A user correction can resume or recategorize activity.
- Strict Pomodoro: a distracting interval may be excluded from study credit, while the configured lockout deadline continues. AI cannot silently remove strict protection.
- Remove another device: its Firestore listeners/writes fail under the updated private rules. New access requires a new valid invitation. Previously downloaded local data is outside remote revocation.
- Fresh install: database selection starts at dhyan; an existing paired installation stays connected until migration is explicitly chosen.
- Same-session completion on multiple devices creates one credited session and one medal unlock, including after offline recovery.

## Sources used for planning

- Electron runtime/package rationale: https://www.electronjs.org/docs/latest/why-electron
- Gemini Google Search grounding: https://ai.google.dev/gemini-api/docs/google-search/

The sources establish runtime bundling and the availability of grounded public lookups. They do not verify this application or certify its categories.
