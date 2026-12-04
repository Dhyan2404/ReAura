# Regain Dhyan 3.0 architecture

Android personal app (MainActivity + foreground sync WebView + accessibility blockers + UsageStats + floating overlay + home-screen widget), Windows Electron main process (foreground Win32 helper, local activity timeline, private Gemini credential, startup/tray/widget) and Chrome MV3 extension share Firestore entry records.

Anonymous Firebase identities join a private space through a QR invite transaction. The QR includes the Firestore database selection, expires in ten minutes and has eight enrollment slots. Existing member/rules checks remain enforced. No Google or email login screen is required.

Each shared entry is a separate document under spaces/{space}/entries/{id}: task, session, schedule, block, settings, control, activity, policy, classification or insight. Revisions/timestamps and tombstones support offline reconciliation. A single control_timer holds the cross-device deadline/stopwatch state. All clients use the same deterministic Pomodoro phase contract and stable phase/session IDs. Transactions reject overdue phase transitions that would overwrite a different newer timer.

Windows raw titles remain in the local timeline. Cloud activity aggregates by day, app/domain, device, source and category. Categories are estimates and can be corrected. Browser-container and domain time can overlap. Gemini credentials live in Windows protected storage or the backend secret store, never in the APK/extension/public source. Android and extension calls use the membership-restricted regainAI function; Windows can use its main-process provider directly.

The new APK has no original Regain Application/launcher, Groups, billing or original backend. Selected original milestone/goal artwork and notification sounds are reused from the supplied APK for this personal build. Rain and brown-noise background loops are generated locally; the original app's complete audio catalog was not bundled. This is a personal derivative, not a redistribution/license grant for those assets.

System grants, Android battery restrictions, Windows policy, network availability, clock accuracy and native extension lifecycle affect continuity. Sync is live when connected but is not an exactly-once event log for every concurrent edit of one record. Original Regain private history is not migrated.
