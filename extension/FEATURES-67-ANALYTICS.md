# 67 additions in version 3.1

These are implemented controls or behaviors, not promises of future work.
They accompany the existing timers, planner, tasks, protection rules and WebGL UI.
The default is Observe mode: analytics never hides pages or gates video playback.

1. Active foreground-tab time accounting — Activity.
2. Focused browser-window detection — stops timing when another app has focus.
3. Seven-day written activity brief — Activity > Weekly brief.
4. Idle-time pause — Activity settings > Idle threshold.
5. Screen-lock pause — automatic computer-state detection.
6. Sleep/shutdown gap guard — gaps over 90 seconds are not credited as activity.
7. Private-window exclusion — incognito tabs are not tracked.
8. Page-title activity context — timeline shows the public tab title.
9. Private-domain title redaction — Activity settings > Hide page titles.
10. One-click tracking pause/resume — Activity header.
11. Excluded tracking domains — Activity settings.
12. Global page-title capture switch — Activity settings; URL-only AI is possible.
13. Adjustable history retention — 1–90 days, subject to record/storage bounds.
14. Persistent local browser-activity timeline — survives dashboard/browser closure.
15. Local-midnight splitting — activity belongs to the correct calendar day.
16. Tracked tab-switch count — Activity KPI, date-range scoped.
17. Continuous visit-episode counts — website table and drilldown.
18. Title-keyword study estimates — editable study keywords.
19. Productive-domain estimates — Docs, Drive, GitHub and other editable rules.
20. Distraction estimates — keyword, social-route and blocklist signals.
21. Communication estimates — mail, messaging and Instagram DM routes.
22. Neutral/search classification — search activity need not be educational.
23. Unclassified category — unclear activity is not silently assumed productive.
24. Optional Gemini URL/title classification — Settings > Gemini AI.
25. Subject inference — subject names plus English/Hindi/Gujarati subject signals.
26. Manual record category correction — Timeline > Edit.
27. Manual record subject correction — the same correction dialog.
28. Custom domain category rules — website row > Set category, or Activity settings.
29. Custom domain subject rules — optional subject in a domain rule.
30. Ordered rule precedence — first matching domain/subdomain rule wins.
31. Apply current local rules to automatic history — Activity > Apply rules to history.
32. Preserve manual corrections during reclassification — automatic safeguard.
33. Classification explanations — timeline category tooltip and detail/correction views.
34. Total active-browser-time KPI — Overview and Activity.
35. Classified study-time breakdown — category composition.
36. Productive-work-time breakdown — category composition.
37. Distracted-time KPI — Overview and Activity.
38. Productivity ratio — study + productive divided by all active browsing time.
39. Six-category composition chart — Activity > A little perspective.
40. Hour-of-day activity chart — Activity > Active time by hour.
41. Latest seven-day browsing trend — Activity trend card.
42. Previous equal-period comparison — total-time KPI with same filters.
43. Today / Yesterday / 7 days / 30 days presets — Activity filter bar.
44. Custom date ranges — From and To filters.
45. Website-name search — Find a site filter.
46. Category filter — Activity filter bar.
47. Subject filter — Activity filter bar, including inferred/corrected subjects.
48. Sortable website table — time, name, dominant category or visits.
49. Exact website drilldown — click a website name for its visit titles and times.
50. Timestamped activity timeline — date, start time, duration, site and category.
51. Timeline pagination — 15 records per page.
52. Clickable 30-day activity heatmap — click a day to select it.
53. Best productive day — based on recent study/productive browsing totals.
54. Peak distraction hour — hourly summary for the selected report.
55. First/last tracked timestamps — hourly card footer.
56. Study-browsing versus focus-timer comparison — separate measurements, shown together.
57. Daily distraction-budget reminder — optional reminders setting; off by default.
58. Per-domain daily allowances — Activity settings > Daily website limits.
59. 80%-used website warning — optional reminders setting; off by default.
60. Real network enforcement for exhausted allowances — when website protection is active.
61. Filtered activity CSV export — Activity > Export activity CSV.
62. Filtered daily-category CSV export — Activity > Export daily totals CSV.
63. Activity-aware JSON backup/restore — Settings > Backup; API key is excluded.
64. Delete one activity record — timeline × control.
65. Delete activity by date range — selected dates; confirmation required.
66. Ctrl+K searchable command menu — navigation, focus start and lecture search.
67. Zen timer view with optional fullscreen — timer's Zen button.

## Supporting controls

Gemini has separate key storage/removal, a connection test, editable model name,
call cap, 24-hour cache, privacy exclusions, short timeout, and local fallback.
Local rules and manual corrections take priority. Metadata estimates cannot prove
learning, work or watched content. Activity timing and budgets depend on what is
tracked; private/excluded/paused periods are not counted. Charts report observed
browser activity rather than Windows app time. See README.md for precise behavior.
