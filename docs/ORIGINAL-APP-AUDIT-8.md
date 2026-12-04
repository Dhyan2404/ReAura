# Original APK comparison — Regain Dhyan 8

The original APK audit and extracted character/sound assets from earlier releases are retained. No new runtime audit of the original APK was performed for v8. The original program, its private backend, payments and account/social services are not included.

| Current surface | v8 behavior |
| --- | --- |
| Android / Windows goal widget | Original character art, progress ring and short state caption. Display-only, as requested; tap opens Regain. |
| Android floating timer | Native draggable bar with timer controls. × minimizes to a visible right-edge tab; tapping the tab restores the bar. |
| Blocking screen | Newly drawn native layout with the extracted original blocked-phone mascot. |
| Installed app list | Includes user-installed clients such as Instagen by their actual package identity. |
| Positive daily allowance | Choose minutes per visit, remind at expiry, request more within the cap, and deduct actual foreground use. This is our new implementation. |
| Shorts / Reels / feeds | Known view-ID checks, extended to Instagram-named and Instagen clients. Modified app UI may require updated IDs. |
| Medals and sounds | Original character/sound assets retained; 20 native/browser focus milestones through 2,000 hours. |
| Android native app / Windows native app | New native screens; neither executable embeds a browser engine. |

These native access prompts, budgets, docking behavior and sync mechanisms are custom implementations. The original screenshot and resources informed visual references; they do not establish hidden original behavior. Goal/widget layouts and accessibility enforcement still require physical-device validation.

Historical resource evidence is preserved in ORIGINAL-APP-AUDIT-7.md. Separate original calendar, unlock-count and usage widgets, original subscriptions, all original feed detectors and original social/backend services have not been recreated.
