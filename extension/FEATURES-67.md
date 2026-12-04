# 67 Regain-inspired additions — version 4.0

Regain's public listings confirm focus timers, Pomodoro, strict limits, study-site
and short-feed blocking, planning, screen-time insights, themes/sounds and focus
companionship. They do not publish a list of exactly 67 distinct features. This
is a transparent list of 67 implemented extension enhancements around those
ideas, including controls and report views, not a claim of a one-to-one clone.

Sources checked 14 October 2026:
- https://play.google.com/store/apps/details?id=ai.regainapp
- https://apps.apple.com/us/app/regain-study-timer-for-focus/id6756349667
- https://www.regainapp.ai/

## Activity merging

1. Same-activity grouping — Activity timeline defaults to a combined page/title row.
2. Same-website grouping — choose Same website in the timeline's Merge selector.
3. Original interval view — choose Raw intervals to inspect the underlying records.
4. Notification-counter title cleanup — “(3)” and “(8)” prefixes do not split a lecture.
5. Expandable grouped interval details — Details shows every recorded visit interval.
6. Combined active-time totals — summed time excludes gaps between visits.
7. Group first/last bounds — show when activity started and last ended, separately from active time.
8. Correct a grouped category — Edit applies to all intervals in that group.
9. Correct a grouped subject — the same dialog updates all grouped intervals.
10. Delete a whole activity group — confirmation removes every underlying interval.
11. Merged activity CSV — Export merged CSV includes visits, fragments, bounds and active minutes.

## Focus workflow

12. Session intentions — write the intended outcome before starting a timer.
13. In-session notes — save key ideas and next steps while studying.
14. Post-session focus rating — rate a completed/finished session from 0–5.
15. Post-session reflection text — record what worked and what comes next.
16. In-session distraction tally — “I got distracted” records a personal count.
17. Save custom session presets — timer mode, minutes, subject, strict flag and profile.
18. One-click preset starts — launch a saved setup from Overview.
19. Remove saved presets — the × control removes a setup you no longer use.
20. Remember the last subject — optional preference restores it on dashboard opening.
21. Focus guard nudges — optional notification when an active focus round meets a classified distraction, up to once per five minutes.
22. Automatic Zen view — optional preference opens Zen for each new focus round.
23. Automatic next Pomodoro round — opt-in; follows breaks and preserves the strict flag. Missed breaks over two minutes wait for you.
24. Whole-session completion log — completed and early-finished runs retain context, time and tally independently of credited history segments.
25. Session notes CSV — Focus history exports intentions, notes, ratings and reflections.

## Locally generated focus sounds

26. White noise — generated in the dashboard with Web Audio.
27. Pink noise — filtered noise option.
28. Brown noise — softer low-frequency noise option.
29. Soft rain — synthesized rain-like noise; no external audio stream.
30. Ocean wash — slow-modulated brown-noise ambience.
31. Live sound volume — slider changes gain, including ocean modulation.
32. Soft sound transitions — sound starts and stops fade to avoid abrupt edges.
33. Automatic focus sound — optional preference after browser audio is enabled.
34. Break/pause sound muting — optional preference silences focus sounds outside a round.
35. Sound sleep timer — stop sound after the selected number of minutes.

## Planner

36. Weekly calendar grid — Planner shows this week's enabled schedules.
37. Edit an existing schedule — change time, name, subject, duration and mode in place.
38. Duplicate a schedule — create a separate editable copy.
39. Weekday/weekend/every-day picker — reusable day-selection controls.
40. Reminder-only schedules — notify without starting or crediting a focus timer.
41. Snooze the next scheduled occurrence — moves it ten minutes later from the UI.
42. Skip the next occurrence — later recurring occurrences remain scheduled.
43. Named schedules — a label appears in reminders and the calendar.
44. One-off dated schedules — leave the date blank for repeating schedules.
45. Calendar ICS export — download enabled future schedules for a calendar app.
46. Upcoming session countdown — minutes remaining and local date/time in Planner.

## Goals and motivation

47. Weekly focus-minute target — calendar week runs Monday through Sunday.
48. Per-subject weekly targets — editable Subject | minutes entries.
49. Subject target progress bars — compare credited focus against weekly targets.
50. Exam countdown — editable exam name/date, including Today/Passed states.
51. Weekly goal percentage — progress against the weekly focus target.
52. Longest retained goal streak — consecutive days meeting the current daily goal.
53. Seven-day focus challenge setup — choose a start date and total-minute target.
54. Daily challenge progress — seven cells plus combined credited time.
55. Personal study points and levels — one point per saved focus-timer minute; a level every 250 points.
56. Five milestone badges — first focus, one-hour day, five hours, 25 hours and three-day goal streak.
57. Local focus companion messages — respond to your intention, timer and daily progress.
58. Daily mood/reflection entry — one editable record per local day.
59. Reflection journal view and CSV — recent reflections with an export of retained entries.
60. Weekly goal pace estimate — remaining minutes per remaining day of this week.

## Browser boundaries

61. Named website profiles — save snapshots of allow/block lists and optional route rules.
62. Session-specific website profiles — selected rules apply only during the active focus round.
63. Reasoned timed domain exceptions — temporarily allow a domain for 1–60 minutes; expire via browser alarms.
64. Strict exception protection — adding exceptions is rejected during strict focus/rule locks; starting strict focus clears existing exceptions.
65. Independent timed rule lock — apply selected/current website rules for 1–240 minutes and lock rule edits until the deadline.
66. Additional short-feed route blocking — optional Facebook /reel(s) and Snapchat /spotlight network rules; no page blur or card hiding.
67. Daily visit-budget insights — compare tracked foreground episodes with a per-domain target. Time allowances remain the network-enforced limits.

## Scope and data

The previous 67 analytics additions remain described in FEATURES-67-ANALYTICS.md.
The existing countdown, stopwatch, Pomodoro, themes/WebGL, tasks, daily goals and
website rules remain available. New preferences are opt-in; default Observe mode
keeps normal pages and video playback available. Gemini remains an optional
URL/title estimator and never gates playback.

Grouping is a display operation over stored intervals. It groups within a day by
host, normalized title, category and subject; website mode omits title. Different
categories/subjects remain distinct. Similar titles are metadata estimates of the
same activity, not a guarantee of identical content. Counts exclude paused,
private, excluded and idle periods. Raw records are retained until normal pruning
or an explicit deletion. Editing/deleting a group changes its source intervals.

Sounds require a dashboard tab and a user gesture permitted by the browser. These
are synthetic ambient sounds, not a claim of scientifically proven effects.
Points/levels/badges are local milestones based on timer time, not rewards of
monetary value or proof of work. No live multiplayer room, Regain account sync,
global leaderboard, Windows-app blocker or uninstall prevention is claimed.
See README.md and VALIDATION.md for setup and verification limits.
