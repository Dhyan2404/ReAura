# Original APK comparison — ReGain Dhyan 5

Inspected the user-provided `Regain_Dhyan.apk`, package `ai.regainapp`, version `71.3.2049`, using its manifest, Android resource table and packaged assets. The screenshot establishes the purple goal card and compact floating timer appearance. This was a static audit, not a runtime exercise of the original app or its private backend.

| Original evidence | This implementation | Qualification |
| --- | --- | --- |
| `res/layout/rega_goal_widget.xml`, `rega_goal_widget_info.xml` and goal-widget previews | Resizable 2×2-style purple native goal card | New Canvas/RemoteViews implementation; launcher rendering needs hardware verification |
| `rega_goal_widget_focusing`, `fresh`, `cheering`, `reading`, `sleepy`, `pleading`, `wave`, `clock`, `rain`, `wilting`, `writing` assets | Character assets retained; state selection for study, lecture, break, distraction, idle and completed goal | Our state thresholds are explicit app logic, not a claim to reproduce undocumented original thresholds |
| Screenshot: play control, remaining time and × | Draggable compact overlay bar with pause/resume, dismiss and open controls | Dismiss hides the bar without cancelling study; strict session stays locked |
| Strings for focus schedules, repeat editing, pausing and deleting today's schedule | Recurring timetable, interval editor, break exclusion, skip today, enable/disable, attendance corrections | Same-day intervals; no overnight lesson editor |
| Original app/block schedule and focus timer block strings | Regular and per-session Android app lists, stopwatch/countdown boundary, daily allowances | Accessibility permission required; not uninstall-resistant |
| Shorts/Reels strings and accessibility explanations | Existing Shorts/Reels and optional YouTube/Instagram feed checks | App view IDs can change; runtime enforcement not certified here |
| Original channel/website blocking resource strings | Extension website, channel and short-feed rules retained | Equivalent Android browser URL/channel filtering is not implemented |
| Original study goal/calendar/focus/usage/unlock widget resources | Daily goal widget and floating timer implemented | Separate calendar, usage and unlock-count launcher widgets are not included |
| Original milestone/badge and sound resources | Retained milestone assets, 20 medal thresholds through 2,000 hours, sound controls and completion cues | 20 defined milestones, not an invented claim of 100 new features |

The new app also adds explicit 10-second activity decisions, encrypted phone Gemini configuration, device pairing/removal, shared timers, tuple-preserving sync, timezone-aware tuition and a compact Windows engine. Windows UI uses format-converted copies of the selected original character assets. The original APK itself, private signing key and any API credentials are excluded from distributable source.

Commercial subscriptions, original account/social services, original server-side analytics, every accessibility detector, and hidden experimental variations have not been recreated. Old-app entry points remain removed so this companion does not depend on launching a crashing original installation.

Implementation references consulted: Android AppWidgetManager/RemoteViews update limits and widget update documentation at developer.android.com, and Gemini authentication/generateContent documentation at ai.google.dev. Native widgets update on configuration changes and periodically while the foreground service is alive; the floating timer paints once per second. Android background scheduling is subject to OS limits.


## Native Android v6 update (2026-10-17)

Additional original APK resources located: `res/drawable-xxxhdpi/rega_phone_blocked.webp`, `rega_shield.webp`, `res/drawable-nodpi/block_shorts_overlay_rega.png`, adult/filter benefit artwork, and multiple original goal/permission character variants. The blocked-phone mascot was visually inspected and is used in the native accessibility block window. Native home/widget artwork reuses the existing extracted goal character states.

The new block screen is an implementation using the supplied original artwork, not a claim that the original executable's runtime logic was copied. Resource filenames establish asset availability, not complete feature behavior. Native DNS protection and timer logic are newly implemented. The original app's backend, payments, social systems and all specialized widgets have not been reproduced.


## v7 layout and native companion update

The supplied widget screenshot showed non-uniform scaling (oval ring) and a title sharing the mascot's area. Native drawing now uses one scale factor and separate regions. Original character artwork is preserved. The Windows native build embeds the extracted character PNGs. Primary enrollment, server-aligned clocks and usage interval reconciliation are custom implementations; no claim is made that they reproduce the original app's private backend.
