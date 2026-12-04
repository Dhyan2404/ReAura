# 56 additional features — version 5.0

These are implemented controls and behaviors in this update. Earlier functionality
remains in FEATURES-67.md and FEATURES-67-ANALYTICS.md. The new page widget is
explicitly requested in this version; it is separate from website blocking.

## Floating focus controls

1. Focus icon on permitted HTTP/HTTPS webpages — click it to open the panel.
2. Start a countdown from the current page — uses the same persisted timer.
3. Start Pomodoro from the page panel — follows your saved break settings.
4. Start a stopwatch from the page panel — no dashboard visit required.
5. Pause a non-strict session from the page panel.
6. Resume a paused session from the page panel.
7. Finish a non-strict session from the page panel — credited time is saved.
8. Add five minutes from the page panel.
9. Strict-control protection — stopping controls are disabled and worker requests are rejected.
10. Page-panel subject picker — uses your configured subjects.
11. Quick duration buttons — 25, 50 and 90 minutes.
12. Custom page-panel duration — 1–1440 minutes for focus timers.
13. Compact live timer badge — remaining/elapsed minutes appear beside the icon.
14. Daily-goal progress inside the page panel.
15. Session intention input inside the page panel.
16. Session notes saving inside the page panel.
17. Distraction tally inside the page panel.
18. Add a study task from the page panel.
19. Complete/uncomplete tasks from the page panel.
20. Open the full dashboard from the page panel.
21. Drag the focus icon to a different position.
22. Four-corner docking — top/bottom, left/right.
23. Remember normalized drag position across pages — adapts to viewport changes.
24. Minimize the control panel back to its icon.
25. Per-domain page-button exclusion — hide it on a website without changing tracking/blocking.
26. Hide the icon on one tab — navigation or Alt+Shift+F restores it.
27. Turn the page button off globally — re-enable in Settings > Page button.
28. Optional outside-click panel closing.
29. Keyboard access — Escape closes; Alt+Shift+F opens/restores the panel.
30. Connection recovery status — reconnect control and a refresh-page hint after updates.
31. Explicit save-current-page action — captures tab URL/title into your study shelf.
32. Open your configured study shortcuts from the page panel.
33. Standalone short-break timer — 1–30 minutes; adds no focus credit and does not auto-start Pomodoro.
34. Completed-goal state in the page panel — progress and a distinct completed indicator.

## Background, fonts and layout

35. Bundled Outfit variable font as the default body font — works offline.
36. Bundled Space Grotesk display font — headings and timer typography.
37. Dashboard font selector — Outfit, Space Grotesk or system fonts.
38. Adjustable dashboard text scale — 90–125%.
39. Comfortable/compact layout density.
40. Six original abstract backgrounds — updated Aurora/Sunset/Midnight plus Nebula/Glacier/Moonrise.
41. Background dimmer — adjustable independently of panel opacity.
42. Soft background-grain toggle.
43. Slow background-drift toggle — reduced-motion settings stop it.
44. Background-softness slider — blurs only the dashboard wallpaper.
45. Custom accent-colour picker.
46. Glass-opacity slider — adjust panel transparency.
47. Panel-corner-radius slider — also passed to the WebGL glass renderer.
48. Editable personal hero line.
49. Minimal hero layout toggle.
50. Dashboard card visibility — tasks, study links, schedules and sound/notes tools.
51. Restore appearance defaults — preserves study history, website rules and tasks.

## Progress, motion and saved study pages

52. Session completion/saved-session celebrations — optional stars, confetti or light rings.
53. Daily-goal milestone celebrations — 25%, 50%, 75% and 100%; stage acknowledgements persist locally.
54. Motion intensity — subtle, expressive or off; respects OS and extension reduced-motion settings.
55. Searchable motion studio — preview/filter/export 125 connected element/trigger treatments.
56. Study shelf — searchable saved-page cards, safe links, removal and JSON export.

## Scope

The 125 motion treatments are itemized in MOTION-125.md. They are 125 distinct
element/trigger bindings sharing tuned animation recipes, not 125 background
loops. They run on the extension's interface, not on website content. Animation
playback stops when the dashboard is hidden. Celebrations do not intercept clicks.

The page panel uses a closed shadow root and isolated extension execution. It
keeps page styles, content and video playback intact. Protected browser pages,
the Chrome Web Store and private windows cannot show it. Website fullscreen
views may hide it because browsers only display the fullscreen element's tree.
A website can remove third-party overlay elements; refreshing restores injection.
Refresh open tabs after an extension update if their old script lost connection.

The panel receives a limited timer/task/goal model, not the API key, full activity
history, settings or website-policy lists. Chrome storage is restricted to trusted
extension contexts. Notes/tasks typed into extension controls are saved locally.
Saved page URLs omit query strings/fragments/embedded URL credentials; a valid
YouTube video ID is retained. Tab URL/title metadata is captured only when you click
Save this page. No transcript, webpage-body text or video frames are read.
