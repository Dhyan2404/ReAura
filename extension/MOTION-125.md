# 125 connected motion treatments — version 5.0

These are 125 element/trigger treatments, not 125 simultaneous animation loops.
Every treatment is registered in motion-catalog.js and handled by motion.js.
They share a small set of animation recipes, tuned for their target and trigger.
Preview any treatment in Settings > Motion studio. Reduced-motion settings disable playback.
All effects are on extension UI; they do not animate or restyle the host website.

| # | Treatment | Trigger | Target | Duration |
| --- | --- | --- | --- | --- |
| 1 | Navigation glass arrival | Entrance | `.topbar` | 260 ms |
| 2 | Personal greeting reveal | Entrance | `.hero h1` | 285 ms |
| 3 | Hero subtitle reveal | Entrance | `.hero p` | 310 ms |
| 4 | Profile emblem arrival | Entrance | `.hero-side` | 335 ms |
| 5 | Protection strip entrance | Entrance | `.protection-card` | 360 ms |
| 6 | Browser-day metrics entrance | Entrance | `.browser-day-card` | 260 ms |
| 7 | Focus studio arrival | Entrance | `.timer-card` | 285 ms |
| 8 | Timer dial entrance | Entrance | `.timer-circle` | 310 ms |
| 9 | Timer control stagger | Entrance | `.timer-controls` | 335 ms |
| 10 | Task card arrival | Entrance | `.tasks-card` | 360 ms |
| 11 | Daily goal card reveal | Entrance | `.goal-card` | 260 ms |
| 12 | Upcoming schedule arrival | Entrance | `.schedule-card` | 285 ms |
| 13 | Study links arrival | Entrance | `.links-card` | 310 ms |
| 14 | Sound tools entrance | Entrance | `.focus-tools-card` | 335 ms |
| 15 | Activity heading reveal | Entrance | `.activity-heading` | 360 ms |
| 16 | Report filter reveal | Entrance | `.activity-filter-card` | 260 ms |
| 17 | Activity metric stagger | Entrance | `.activity-kpi` | 285 ms |
| 18 | Composition card entrance | Entrance | `.activity-composition-card` | 310 ms |
| 19 | Hourly chart reveal | Entrance | `.activity-hours-card` | 335 ms |
| 20 | Trend card entrance | Entrance | `.activity-trend-card` | 360 ms |
| 21 | Allowance card reveal | Entrance | `.site-allowances-card` | 260 ms |
| 22 | Website table entrance | Entrance | `.activity-sites-card` | 285 ms |
| 23 | Merged timeline reveal | Entrance | `.activity-timeline-card` | 310 ms |
| 24 | Planner form entrance | Entrance | `.planner-card` | 335 ms |
| 25 | Focus lab goals entrance | Entrance | `.growth-goals` | 360 ms |
| 26 | Navigation hover | Hover | `nav a` | 160 ms |
| 27 | Brand hover | Hover | `.brand` | 180 ms |
| 28 | Start-button lift | Hover | `#start` | 200 ms |
| 29 | Pause-button lift | Hover | `#pause` | 220 ms |
| 30 | Finish-button lift | Hover | `#end` | 240 ms |
| 31 | Time-extension hover | Hover | `#extend` | 160 ms |
| 32 | Timer-mode hover | Hover | `[data-mode]` | 180 ms |
| 33 | Duration-preset hover | Hover | `[data-minutes]` | 200 ms |
| 34 | Website-name hover | Hover | `.site-name` | 220 ms |
| 35 | Timeline-action hover | Hover | `.row-action` | 240 ms |
| 36 | Study-link hover | Hover | `.study-links a` | 160 ms |
| 37 | Heatmap-day hover | Hover | `.heat-cell` | 180 ms |
| 38 | Category-chip hover | Hover | `.category-tag` | 200 ms |
| 39 | Saved-preset hover | Hover | `.preset-start` | 220 ms |
| 40 | Calendar-event hover | Hover | `.calendar-session` | 240 ms |
| 41 | Milestone-badge hover | Hover | `.earned-badge` | 160 ms |
| 42 | Study-track hover | Hover | `.track-tag` | 180 ms |
| 43 | Protection-settings hover | Hover | `.shield-settings` | 200 ms |
| 44 | Context-link hover | Hover | `.text-link` | 220 ms |
| 45 | Theme-swatch hover | Hover | `[data-theme]` | 240 ms |
| 46 | Settings-tab hover | Hover | `[data-settings]` | 160 ms |
| 47 | Command-button hover | Hover | `.command-trigger` | 180 ms |
| 48 | Zen-button hover | Hover | `.zen-button` | 200 ms |
| 49 | Play-sound hover | Hover | `#sound-play` | 220 ms |
| 50 | Weekly-brief hover | Hover | `#weekly-digest` | 240 ms |
| 51 | Task-add confirmation press | Press | `#task-form button` | 160 ms |
| 52 | Task-checkbox press | Press | `#task-list input` | 180 ms |
| 53 | Distraction-log press | Press | `#log-distraction` | 200 ms |
| 54 | Save-notes press | Press | `#save-session-notes` | 220 ms |
| 55 | Preset-save press | Press | `#save-preset` | 240 ms |
| 56 | Sound-stop press | Press | `#sound-stop` | 160 ms |
| 57 | Sound-play press | Press | `#sound-play` | 180 ms |
| 58 | Focus-start press | Press | `#start` | 200 ms |
| 59 | Pause-resume press | Press | `#pause` | 220 ms |
| 60 | Session-finish press | Press | `#end` | 240 ms |
| 61 | Extra-five-minutes press | Press | `#extend` | 160 ms |
| 62 | Date-range press | Press | `[data-range]` | 180 ms |
| 63 | Previous-page press | Press | `#timeline-prev` | 200 ms |
| 64 | Next-page press | Press | `#timeline-next` | 220 ms |
| 65 | Activity-export press | Press | `#export-activity` | 240 ms |
| 66 | Daily-export press | Press | `#export-daily` | 160 ms |
| 67 | Merged-export press | Press | `#export-grouped` | 180 ms |
| 68 | Session-notes-export press | Press | `#export-focus-runs` | 200 ms |
| 69 | Journal-export press | Press | `#export-journal` | 220 ms |
| 70 | Profile-save press | Press | `#save-focus-profile` | 240 ms |
| 71 | Rule-lock press | Press | `#start-rule-lock` | 160 ms |
| 72 | Daily-reflection save press | Press | `#reflection-form button` | 180 ms |
| 73 | Timed-exception press | Press | `#exception-form button` | 200 ms |
| 74 | Gemini-connect press | Press | `#gemini-connect` | 220 ms |
| 75 | Zen-exit press | Press | `#zen-exit` | 240 ms |
| 76 | Daily-goal fill feedback | Progress | `#goal-progress` | 300 ms |
| 77 | Daily-goal percentage change | Progress | `#goal-percent` | 330 ms |
| 78 | Daily focus total change | Progress | `#goal-time` | 360 ms |
| 79 | Goal-streak change | Progress | `#streak` | 390 ms |
| 80 | Weekly focus total change | Progress | `#weekly-time` | 420 ms |
| 81 | Intervention count change | Progress | `#blocked-count` | 300 ms |
| 82 | Active browser total change | Progress | `#home-browser-time` | 330 ms |
| 83 | Useful browser total change | Progress | `#home-productive-time` | 360 ms |
| 84 | Distraction time change | Progress | `#home-distracted-time` | 390 ms |
| 85 | Productivity percentage change | Progress | `#home-productivity-score` | 420 ms |
| 86 | Report total change | Progress | `#activity-total` | 300 ms |
| 87 | Report useful time change | Progress | `#activity-productive` | 330 ms |
| 88 | Report distraction change | Progress | `#activity-distraction` | 360 ms |
| 89 | Tab-switch count change | Progress | `#activity-switches` | 390 ms |
| 90 | Report productivity change | Progress | `#activity-score` | 420 ms |
| 91 | Budget fill feedback | Progress | `#budget-progress` | 300 ms |
| 92 | Budget usage change | Progress | `#budget-used` | 330 ms |
| 93 | Weekly-goal fill feedback | Progress | `#focus-week-progress` | 360 ms |
| 94 | Weekly-goal total change | Progress | `#focus-week-total` | 390 ms |
| 95 | Points and level change | Progress | `#focus-points` | 420 ms |
| 96 | Longest-streak change | Progress | `#focus-longest` | 300 ms |
| 97 | Exam countdown change | Progress | `#exam-countdown` | 330 ms |
| 98 | Session distraction count change | Progress | `#distraction-count` | 360 ms |
| 99 | Challenge target progress change | Progress | `#challenge-summary` | 390 ms |
| 100 | Timer digit change | Progress | `#timer-display` | 420 ms |
| 101 | Task completion and list feedback | Feedback | `#task-list` | 300 ms |
| 102 | Task count feedback | Feedback | `#task-count` | 330 ms |
| 103 | Completed-task feedback | Feedback | `#tasks-done` | 360 ms |
| 104 | Focus phase feedback | Feedback | `#phase-pill` | 390 ms |
| 105 | Timer state-caption feedback | Feedback | `#timer-caption` | 420 ms |
| 106 | Session completion notice | Feedback | `#timer-notice` | 300 ms |
| 107 | Settings-save feedback | Feedback | `#settings-feedback` | 330 ms |
| 108 | Gemini connection feedback | Feedback | `#gemini-feedback` | 360 ms |
| 109 | Gemini status feedback | Feedback | `#gemini-status` | 390 ms |
| 110 | Tracking state feedback | Feedback | `#tracking-status` | 420 ms |
| 111 | Category composition redraw | Feedback | `#category-stack` | 300 ms |
| 112 | Category totals redraw | Feedback | `#category-breakdown` | 330 ms |
| 113 | Hourly bars redraw | Feedback | `#hour-chart` | 360 ms |
| 114 | Weekly bars redraw | Feedback | `#activity-week-chart` | 390 ms |
| 115 | Heatmap progress redraw | Feedback | `#activity-heatmap` | 420 ms |
| 116 | Site table redraw | Feedback | `#activity-sites` | 300 ms |
| 117 | Merged activity redraw | Feedback | `#activity-timeline` | 330 ms |
| 118 | Subject goal progress redraw | Feedback | `#subject-week-goals` | 360 ms |
| 119 | Challenge-day progress redraw | Feedback | `#challenge-days` | 390 ms |
| 120 | Milestone-earned feedback | Feedback | `#focus-badges` | 420 ms |
| 121 | Daily-reflection saved feedback | Feedback | `#reflection-history` | 300 ms |
| 122 | Session-review saved feedback | Feedback | `#focus-run-list` | 330 ms |
| 123 | Focus-preset saved feedback | Feedback | `#session-presets` | 360 ms |
| 124 | Focus-profile saved feedback | Feedback | `#focus-profiles` | 390 ms |
| 125 | Schedule edit and snooze feedback | Feedback | `#weekly-calendar` | 420 ms |
