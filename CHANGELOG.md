# Changelog

All notable changes to **Tzafon** (צפון — *north*), the native Android task &
intention manager by The Fox Works. This log starts at the v2.0.0 native rebuild.

The format follows [Keep a Changelog](https://keepachangelog.com/); versions use
[Semantic Versioning](https://semver.org/). Requirement codes (`FR-*`, `DM-*`) refer
to the versioned requirements documents in the repo.

---

## [2.14.0] — 2026-12-30

Built from the owner's direct request, outside the feature-request pipeline; its codes
are defined in `v2.14.0 Requirements.md`.

### Added
- **A Today widget for the home screen** (`FR-WIDGET-1`…`4`) — today's open tasks, in
  the same order as the Today tab, with the day's done count. Tap a checkbox to mark a
  task done, or a task to open it. If marking it done needs an amount, the app opens to
  ask. The widget follows your colour palette and turns to the new day after midnight.
  There is no Undo on the home screen: reopen a task from the done list on Today.

---

## [2.13.0] — 2026-10-11

The Task Editor Redesign. This version came from the owner's design deck and the
wayfinder map [#1](https://github.com/DanielNakash/Tzafon/issues/1), not from the
feature-request pipeline; its codes are defined in `v2.13.0 Requirements.md`.

> **Upgrade note: update every signed-in device together.** A repeating task with a
> per-occurrence deadline (new in this version) crashes **v2.12.0** on opening Today
> once it syncs, and a v2.12.0 install strips the offset when it re-pushes the series.
> Install v2.13.0 on every device signed in to the same account **before** saving any
> per-occurrence deadline (`FR-REC-4.1`, `NFR-OFFLINE-1`, §2 *Mixed versions on one
> account*). Nothing else in this version is unreadable to an older install.

### Added
- **The task editor is three panes: Task · Timing · Alignment** (`FR-EDITOR-1`) —
  the long single column and its eight pop-up sheets are replaced by three tabs
  edited in place. The editor always opens on Task; a small dot on a tab means
  something on that pane changed since you opened it. Save always looks ready and,
  if something is missing (a blank title, a half-typed cue time), jumps straight to
  it. Cancel and Back ask "Discard your changes?" only when there is something to
  discard, and a half-finished edit survives rotating the phone.
- **One calendar for both dates** (`FR-EDITOR-4`) — the Timing pane sets the to-do
  date and the deadline on a single calendar. Two tiles show which date a tap sets;
  the quick picks follow it (`Today · Tomorrow · <weekday> · Undated` for the to-do
  date, `+1 / +2 weeks · None` for the deadline), the grid marks both dates and the
  window between them, and tapping the chosen date again clears it. If the deadline
  falls before the to-do date, one tap moves the to-do date to the deadline.
- **Repeat sits inline under the calendar** (`FR-EDITOR-5`) — one card with
  `Weekly · Monthly · Every N days`, its steppers, and an `Ends | Deadline` footer
  that swaps its body in place; the end date is picked on the same calendar. Nothing
  you could set before is lost: older rules the card can't edit show read-only.
- **Per-occurrence deadlines are now "N days after each to-do date"**
  (`FR-REC-4`, `FR-REC-4.1`) — choose One fixed (a single deadline for the whole
  series) or Per occurrence, 0–30 days after each occurrence's own to-do date. A
  series saved with an older deadline rule keeps working, shows "Custom deadline
  rule", and offers **Switch to offset**.
- **The Alignment pane edits the cue, the habit and the goals in place**
  (`FR-EDITOR-6`) — the cue comes first, with suggestion chips drawn from your own
  past cues; "After a routine" can carry a time too. Habits are a single choice you
  can clear, each with its plain cadence (`3× / WEEK`, `DAILY`); goals list the
  ongoing ones plus any already linked, each with a subtitle for its kind. The themes
  a task belongs to are shown, read-only, inherited from its goals and habit. A cue
  parsed from a quick-add marks the Alignment tab as changed when you expand it.
- **Scope is asked once, at Save, over what you changed** (`FR-EDITOR-2`,
  `FR-REC-6`, `FR-REC-6.10`) — editing a repeating task no longer starts with a
  "this one / this and future / all" banner. Save lists what changed ("You changed:
  To-do date Thu 17 → Fri 18") and then asks where it should land, offering only the
  choices those changes can take, with a count of the occurrences each one reaches.
  A one-off task, a new task or an untouched one saves without asking.
- **Delete has a forward choice** (`FR-REC-6.14`) — deleting from a repeating task
  offers *Just this one*, *This and every future one* and *The whole series*; a
  one-off task asks "Delete this task?". Neither series-wide choice removes a Done
  occurrence: deleting the whole series keeps your Done ones as one-off tasks.
- **Freeze, thaw, close and reopen reach the whole series** (`FR-REC-5`,
  `DM-TASK-2`) — a repeating task freezes only as a whole (the **Freeze series**
  button is the confirmation). Thawing and Closed ask *Just this one* or *The whole
  series*: closing the series ends it today, closes what is past and not done, and
  clears what is still ahead; a closed series reopens from the status sheet or by
  setting Ends to Never. A series that comes back fills in from today — the days it
  spent frozen or closed never return as overdue rows.
- **Hold a checkbox to choose a status** (`FR-STATUS-1`, `FR-STATUS-3`) — on
  Today, Planning, All Tasks and Backlog, holding a task's checkbox for a moment
  raises a sheet with all five statuses and what each one does. A choice that
  changes just this task applies at once; one that could reach a series turns the
  sheet into a short scope panel first. Backlog on a repeating task is dimmed with
  the reason (`REPEATS — USE FREEZE`). Under TalkBack the checkbox reads its title
  and status and offers a "Change status" action.
- **Undo after every status change from a list** (`FR-STATUS-4`) — one toast
  above the bottom bar says what happened (`Done · ticked Write in the morning`,
  `Moved to Backlog · <title>`) and offers **Undo** for six seconds (longer with
  TalkBack on), restoring the task exactly as it was, the habit amount and goal
  progress included. A whole-series change (`Series frozen · <title>`) shows the
  toast without Undo, and editor saves show none. The completion chime now also
  plays on Done picked from the sheet (`FR-AUDIO-1.2`).
- **The editor's status chips** (`FR-EDITOR-3`) — Task's five status chips pick
  into the draft and apply at Save like any other edit; "How much?" is asked as you
  pick Done on an amount task. A whole-series choice acts at once and closes the
  editor.

### Changed
- **A tap on a list checkbox follows one rule** (`FR-STATUS-2`) — Open ↔ Done, as
  before, now with the undo toast; a Closed, Frozen or Backlog task opens the status
  sheet instead of jumping straight to Done. The checkbox never starts Also today's
  drag-to-reorder.
- **One vocabulary across the app** (`FR-DESIGN-6`) — **Status** (not state),
  **Backlog** (never "Someday"), **Notes**, **To-do date**, **Deadline**, **Repeat**
  (not recurrence); a task *ticks* a habit and *moves* a goal, while *serves* stays
  for links further up. Rows, Planning's "Set status", search placeholders ("Search
  title or notes…"), All Tasks' horizon line, the menu and the habit editor all
  follow it.
- **Planning's Reschedule opens the editor on Timing** (`FR-PLAN-4.5`,
  `FR-STATUS-1.9`) — with the to-do date ready to set; the new date applies at Save
  and Cancel leaves the task alone. The separate "Move it to" sheet is gone, and
  "Change Status" is now **Set status**.
- **Moving a repeating task's to-do date** (`FR-REC-6`) — under Weekly and Monthly
  a moved date stays on that occurrence in every scope; only Every N days re-counts
  the rhythm from the new date. An edit that moves no date leaves the rhythm alone.
- **Every calendar follows your week start** (`FR-SET-1.1`) — the editor's
  calendar and every date picker (Backlog pull, a habit's log date, Planning's
  "Plan through", the theme editor) now start their weeks on the day set in
  Settings.
- **Turning repeat off** (`FR-REC-6.12`) — keeps this occurrence as a one-off task
  with your edits, ends the series the day before it, and clears the later
  occurrences that aren't Done.
- **Database upgrade, Room 5 → 6** (`NFR-DATA-1`, `NFR-DATA-1.1`) — one additive
  column (`series.dueOffsetDays`) for the per-occurrence offset; existing tasks,
  series and links carry over untouched. Each schema version is now exported to
  `android/app/schemas/`, and an instrumented `MigrationTest` migrates a real v5
  database. The export format stays at version 2 and carries the offset.

### Fixed
- **Right-to-left text sits at the right edge while you type** (`FR-DESIGN-3`) — a
  Hebrew or Arabic title, notes, cue, search or name now lines up on the right of
  its field from the first letter, instead of starting mid-line and drifting right
  as it grows. This covers every text field in the app.
- **A right-to-left title sits on the right of the status sheet's header**
  (`FR-DESIGN-3`), as it does on Today's rows.

## [2.12.0] — 2026-09-18

### Added
- **Planning has a search field** (`FR-PLAN-6`) — the same live title/description
  search All Tasks has always had now sits in Planning's header, just above the
  range chips. Typing narrows all three of Planning's sections at once — the
  overdue decide-cards, every dated group in the chosen range, and the Inbox —
  and a section with nothing matching simply disappears rather than showing an
  empty header. Matching, placeholder, and the clear "✕" behave exactly as they
  do on All Tasks, so there is only one idea of "search" to learn. The search
  stays inside the range you picked; when nothing in range matches, the line
  **"Nothing in range matches — All Tasks searches everything."** points at the
  view that does search everything. The text is not remembered: leave Planning
  and come back to an empty field.
- **Quick-add reads a time at the end of the title** (`FR-CAPTURE-3`) — type
  `Call the bank 08:30` and you get a task called *Call the bank* with an
  08:30 cue, without opening the full editor. It is never silent: a small line
  under the field reads `CUE · 08:30 — TAP TO KEEP AS TEXT` before you save, and
  one tap on it keeps the time in the title instead (the line then offers to set
  it as a cue again). Only a zero-padded 24-hour `HH:MM` at the very end counts —
  `8:30`, `8.30`, `0830` and `Watch the 9:45 train` are all left exactly as
  typed — so ordinary titles that happen to contain numbers are safe. Tapping
  **EXPAND** carries the same result into the editor, cue slot already filled.
  Works on Today, Planning and Backlog, and with right-to-left titles.

### Changed
- **A Planning quick-add that carries a time is dated today** (`FR-PLAN-7`) —
  a time you type is only useful if it can actually remind you, and a reminder
  needs a date. So on Planning, `Call the bank 08:30` now lands in today's group
  rather than the undated Inbox. A plain capture with no time is untouched: it
  still lands in the Inbox to be given a day later, and declining the parsed cue
  declines the date with it. Backlog captures stay in Backlog and undated — they
  keep the time for whenever you pull them out — and Today is unchanged.

## [2.11.0] — 2026-07-29

### Added
- **The cue time shows on the row and in the editor** (`FR-CUE-3`) — a saved cue's
  time (e.g. `08:30`) is now visible wherever the cue is rendered — the task list
  chip on Today, Planning, All Tasks and Backlog, the editor's cue slot, and the
  habit editor's cue row. A label-less time-only cue (allowed since `FR-CUE-2` in
  v2.10.0) reads as just the time; a labelled cue with a time reads `label · time`;
  a label-only cue reads as the label alone. The chip and the notification body
  now compose from a single shared `Cue.display()` so they never drift.

### Changed
- **Task editor: Serves before Cue** (`FR-EDITOR-1`) — the task editor's field
  order becomes `Title → Description → Serves → Cue → Dates → Recurrence` — the
  alignment to a goal or habit ("what this task is *for*") is now chosen before
  the trigger ("*when* I'll do it"). All click bindings, sheets, and section
  headers are otherwise unchanged.
- **All Tasks header hamburger sits in the same column as every other view**
  (`FR-NAV-10`) — All Tasks routed its hamburger through the header's arbitrary
  `right` slot, landing it ~10-12 dp off from the shared position used on Today,
  Habits, Directions, Backlog and Planning. It now uses the same canonical
  `onMenu` slot, so the button is in the same pixel column across the whole
  five-tab surface.

### Fixed
- **Export JSON keys are the descriptive domain field names on release builds**
  (`FR-DATA-3`, refines `DM-EXPORT-1`) — release builds previously wrote exports
  as `{"a":…,"b":…,"c":…}` because R8 minified the domain-model field names and
  Gson dutifully wrote the minified names. ProGuard now keeps the domain-model
  and export-document field names verbatim so an exported `.tzafon.json` reads
  as `{"title":…,"state":…,"toDoDate":…,"cue":{"label":…,"time":…,"type":…}, …}`
  on release too. `EXPORT_FORMAT_VERSION` bumps from `1` to `2`. Older (v1)
  backups still parse but surface an "earlier-version" warning banner in the
  restore sheet before applying, so the user makes an informed choice.
- **Settings and About don't hide content under the system nav bar**
  (`FR-DESIGN-5`) — the Settings and About screens now consume the Android
  system navigation-bar inset (via `navigationBarsPadding()`), so the bottom row
  is fully visible on 3-button, 2-button, and gesture-nav phones — no more sign-
  out / Contact-Us hidden behind system chrome. Other screens are unchanged.
- **Tab tap always lands on the tab's base — reference-view leak and lateral-hop
  escalation both closed** (`FR-NAV-11`) — the v2.5.0 fix for opening All Tasks
  or Backlog on top of a tab and then switching tabs (`FR-NAV-9`, `174507f`)
  regressed under one path, and a new failure mode showed up: repeated lateral
  hops between All Tasks and Backlog accumulated on the back-stack, so tapping
  a tab took `2×` presses per hop to reach it. `goTab` now pops every reference
  view above the target tab before switching (a loop, not a single `if`), and
  `goRef` collapses onto the nearest tab base instead of stacking on top of
  another reference view. Any tab tap now lands on the tab's base regardless of
  prior hop count.

## [2.10.0] — 2026-07-24

### Changed
- **Goal-card step rows visibly right-align on Hebrew/Arabic labels** (`FR-DESIGN-3.7`) —
  the row now fills the card's width and the label carries its own weight, so under the
  per-label RTL wrapper introduced in v2.9.0 (`FR-DESIGN-3.6`) the checkbox actually lands
  at the **right edge** of the card and the glyphs anchor to the reading margin. Mixed
  goals continue to render per-row-independently — an English step in the same list still
  lays out LTR — and the whole row is now a togglable target. The editor is unchanged.

### Fixed
- **AT_TIME cues can be saved without a label** (`FR-CUE-2`) — the "Set the cue" button on
  the AT A TIME variant of the cue sheet now gates on a valid `HH:mm` alone; the label is
  optional, matching the fact that the time is the load-bearing field on a time-driven
  reminder. AFTER A ROUTINE and AT A PLACE continue to require a label (those triggers
  have no other identifying field). The saved label-less cue and its notification degrade
  cleanly to just the time.
- **AT_TIME reminders fire *at* the set time on Android 12+** (`FR-NOTIF-4`) — a new
  **Precise cue timing** row under Settings → Reminders surfaces the Android
  exact-alarm special-access state and hands the user into the standard OS grant page
  with one tap. On grant, today's already-scheduled alarms are immediately refreshed onto
  the exact path, so a cue set to `08:30` fires at `08:30` — not whenever the OS next
  wakes. When the grant is missing, reminders continue to fire as before (imprecise
  fallback); the app never requires the grant to deliver at all.

## [2.9.0] — 2026-07-23

### Changed
- **Today's "slipped past" count matches Planning's overdue list** (`FR-TODAY-8`) — the calm
  banner on Today ("N tasks slipped past — tidy them up in Planning") now applies the same
  same-series hide rule Planning uses (`FR-PLAN-5`), so a slipped recurring occurrence whose
  next occurrence is already today drops out of the count. The banner and Planning's overdue
  section resolve to the same integer by construction — no more "the banner promised 3 but
  Planning only shows 1".
- **Goal step rows respect content direction on the goal card and in the editor**
  (`FR-DESIGN-3.6`) — a Hebrew or Arabic step label now lays out right-to-left at the row
  level: the checkbox anchors to the trailing (right) edge and the label reads from the right
  reading margin. Mixed goals stay per-row-independent — an English step in the same list
  keeps its LTR layout. Applies to both the read-view step row and the editable-step row.

### Fixed
- **The AT_TIME cue accepts a colon and requires a valid time to save** (`FR-CUE-1`) — the
  time field in the cue sheet (used by both the Task editor and the Habit editor) now uses a
  text IME so the **colon** key is available on every keyboard, and only digits or a colon
  are accepted. The **Set the cue** button now stays disabled until a valid `HH:mm` time is
  entered (`00:00`–`23:59`, zero-padded) — so an AT_TIME cue can no longer be saved without
  the one field a time-driven reminder actually needs.
- **A date change on a recurring occurrence with "This & future" or "All" now takes effect**
  (`FR-REC-6`) — editing a recurring task's date (e.g. shifting "Cleaning" every 2 days from
  1.12 / 3.12 / 5.12 … onto 4.12 / 6.12 / 8.12 …) previously silently dropped the new date;
  the series was re-enumerated from the *original* occurrence date. The FORWARD and ALL save
  paths now honour the typed date as the series' new anchor, so the phase shift the user
  typed is the phase shift the series adopts. The per-occurrence override branch ("This one")
  is unchanged; the recurrence engine is unchanged.

## [2.8.0] — 2026-07-18

### Added
- **Export and re-import your Tzafon data** (`FR-DATA-1`, `FR-DATA-2`, `DM-EXPORT-1`) — Settings gains
  a **Your data** section with **Export data** and **Import data**. Export writes a pretty-printed,
  UTF-8 JSON file (default name `tzafon-backup-<date>.json`) via the Android file picker, containing
  every task, series, habit, habit log, goal, theme, review, and contribution — no streaks, no
  cached derived counts, only the domain the app owns. Import validates the file up-front (a foreign
  file, a truncated one, or a file from a newer Tzafon is rejected with a precise, non-technical
  message and nothing is written). When the app already has data, a "How should conflicts be
  handled?" dialog offers **Backup wins** (restore this backup exactly) or **Current wins**
  (fill in only what's missing) — one choice, applied to every matching row. The apply is atomic:
  a mid-flight failure rolls the whole restore back, never a half-imported store. A persistent
  caution on the Export row reminds you the file is plaintext — store it somewhere you trust.

## [2.7.0] — 2026-07-15

### Added
- **Point a habit at a direction, not only a goal** (`FR-HAB-10`) — the Habit editor gains a
  **Serves a direction · optional** section that mirrors the goal editor: pick a **primary
  theme** (or *No direction*), then optionally add one or more **Also serves** themes. Habits
  that fit a direction ("more push-ups a day, for better health") but don't map to a concrete
  goal now belong somewhere — Directions attributes them to the theme directly. Both the goal
  link and the theme link are independent and optional.
- **Signing in is now required** (`FR-AUTH-1`) — the app enters through the Welcome view when
  signed out; the existing Google sign-in navigates to Today on success. Signing out from
  Settings returns you to Welcome. The old cold-start `welcomeSeen` flag is retired: the
  auth state itself is the gate.
- **Rolling 7-day rhythm strip on habit cards** (`FR-HAB-11`) — every habit card, both
  collapsed and expanded, now shows a **last-7-days rhythm glance** so the recent shape of
  the habit is scannable without expanding. On the expanded card the strip is **horizontally
  scrollable** (rolling 28 days, pinned to today, week separators every 7 cells) so you can
  pan back and read earlier values. Frequency days render as filled/empty cells, quantitative
  days as proportional bars against target. The old expanded-row `WeekDots` / `QuantBars`
  are replaced (one visualisation, not two); the `THIS WEEK` text stat stays.
- **Confirm gate on the "Log a date…" picker for yes/no habits** (`FR-HAB-12`) — the picker
  now matches the quantitative flow. Tapping a date **selects** it (highlighted, not written);
  a rust **Log ${date}** button (or **Un-log ${date}** on an already-logged day) and a Cancel
  row appear below the calendar. The write only fires on confirm; tapping a different date
  swaps the selection, tapping the selected date clears it, Cancel dismisses. TalkBack
  announcements switch from *"Tap to log …"* to *"Tap to select … for logging"* accordingly.

## [2.6.0] — 2026-07-14

### Added
- **Choose your colour palette** (`FR-DESIGN-4`, `FR-SET-4`, `DM-PREF-1`) — Settings gains an
  **Appearance → Palette** row with five hand-tuned palettes: **Den** (the Fox Works original and
  default), **Blue**, **Green**, **Magenta**, **Teal**. Pick one and the whole app re-colours
  instantly — no restart. Each palette is a *translated* Den, not a random hue swap: warm-paper
  ancestry in the text tones, a distinct completion-green, a distinct overdue colour, and three
  still-separable theme accents in Directions. The choice is saved on the device (not synced) and
  survives a restart. Contrast on every text pair meets WCAG AA.
- **Explicit un-log on every habit surface** (`FR-HAB-9`) — a logged day can now be cleared from
  anywhere it was logged. The today pill re-labels **“Mark today done” ⇄ “Un-mark today”** on both
  the collapsed and expanded habit rows (frequency and quantitative). The amount sheet, reopened on
  an already-logged date, shows a **“Clear this log”** row. The *Log a date…* calendar marks logged
  days and announces **“Tap to un-log …”** on them. No confirmation dialog, no streak-guilt copy —
  a mis-log is one tap to undo.

### Changed
- **Overdue no longer nags about a recurring task whose next turn is already today** (`FR-PLAN-5`) —
  when a repeating task slipped but the series’ next occurrence is dated today, Planning hides the
  slipped one from *Overdue* (it’s not a decision — the next one is already on your desk). One-off
  overdue tasks are unaffected, and the hidden occurrence is still findable in All Tasks.
- **Right-to-left titles render correctly on the Backlog list** (`FR-DESIGN-3.5`) — a Backlog task
  titled in Hebrew or Arabic now lays out right-to-left, matching every other task surface. Chrome
  and TalkBack order are unchanged.

## [2.5.0] — 2026-07-13

### Added
- **Connect an existing goal to a theme, from either side** (`FR-DIR-8`) — the goal editor
  now exposes the full theme relation in **both create and edit** modes: a **primary theme**
  selector (including *No theme · orphan*) plus an **Also serves** multi-select, so a goal can
  serve any number of themes (`DM-GOAL-6`). The expanded body of an active theme gains a
  **Connect an existing goal** row alongside *Add a goal to this theme*; its picker lists
  connectable goals (orphans first, then goals owned by other themes), and connecting an orphan
  asks once whether this theme should become its primary. Shared goals in a theme's cluster gain
  an **unlink** affordance. The link lives only on the goal (`primaryThemeId` + `themeIds`); no
  schema change, no gamification copy.

### Changed
- **Backlog is now a state-scoped surface** (`FR-BACKLOG-5`) — a task created *from* the Backlog
  view (quick-add or the expand-to-full-form route) defaults to **Backlog** state and stays
  undated, so it lands in the someday pool instead of silently dropping into Today's Open list.
  Adds from Today, Planning and All Tasks are unchanged. Adding recurrence to a Backlog-defaulted
  task auto-promotes it to Open with today's date, since a recurring series can't be "someday"
  (`FR-BACKLOG-4`), with a one-line hint.

### Fixed
- **Add-button no longer overlaps the bottom nav** (`FR-NAV-8`) — the floating **+** on All Tasks
  and Backlog now clears the bottom tab bar, matching Today and Planning.
- **Bottom-nav taps never strand you on a reference view** (`FR-NAV-9`) — opening All Tasks or
  Backlog and then tapping a tab (e.g. Today → Backlog → Habits → Today) could leave the reference
  view stuck on top of the tab you selected. Tapping a tab now always lands on that tab, while
  ordinary within-tab state (scroll position, expanded rows) is preserved.

## [2.4.0] — 2026-07-12

### Added
- **Log a habit for a chosen date** (`FR-HAB-8`) — expanded habit cards gain a *Log a date…*
  affordance under *Mark today done* / *Log today*. A calendar sheet lets you pick any past
  day (up to today; future dates are visibly disabled) and log it directly — frequency
  habits toggle, quantitative habits open the amount sheet with any existing amount for
  that date pre-filled. The rest of the habit surface (week rate, arc, fresh start,
  history grid, direct-log path on today) is unchanged.
- **Positive completion chime on Done** (`FR-AUDIO-1`) — a short, soft two-note chime
  plays when a task moves *Open → Done* via a checkbox tap on Today, Planning (dated **and**
  overdue), and All Tasks. Routed through `USAGE_ASSISTANCE_SONIFICATION`, so the device's
  silent / Do Not Disturb profile is authoritative. A new **Sounds · Completion chime**
  toggle in Settings (default **ON**, key `chime_enabled`) lets you turn it off; visible
  completion feedback (checkbox fill, strike-through, Journey write) is unchanged either
  way. The chime is not gamification — it does not fire on undo, on `StateSheet` transitions
  to Done, on habit-log paths, or on Review/Journey scans (`DM-NOT`).

### Changed
- **Uniform chrome palette across the five tabs** (`FR-NAV-5`) — Habits, Directions and
  Journey now wear the same rust `RustHeader` as Today, Planning, All Tasks and Backlog,
  so switching tabs no longer swaps between rust and cream chrome. The Habits fresh-start
  banner and Directions accent stay green — the change is only the top-of-screen header.
- **Consistent nav affordance on All Tasks and Backlog** (`FR-NAV-6`) — the bottom tab bar
  (Today · Planning · Habits · Directions · Journey) and the hamburger menu are now present
  on All Tasks and Backlog, matching the primary five tabs. The **X close** returns you to
  wherever you came from (menu → the tab you were on; Planning "undated" chip → Planning).
- **Uniform title size across headers** (`FR-NAV-7`) — the "compact" (smaller) title styling
  is removed; every `RustHeader` now uses the same title size for a calmer, non-hierarchical
  read of the tabs. On Planning, the header is restructured so the kicker line carries the
  current date ("SUNDAY · JUL 12") and the title stays "Planning".
- **About visual design refresh** (`FR-ABOUT-2`) — the About screen uses three distinct
  type roles (serif "Produced by The Fox Works" · body "Implemented by Claude" · mono
  "Version 2.4.0"), a viewport-proportional Fox Works roundel that scales with screen
  size while staying inside a legible 96–240 dp band, and vertical centering that falls back
  to scrolling on very large font scales.
- **Overdue action-set + tappable checkbox in Planning** (`FR-PLAN-4`) — the overdue-row
  action-set now offers *Do Today · Reschedule · Change Status* (instead of the previous
  *Do Today · Reschedule · Someday · Drop*), and the overdue row's checkbox is directly
  tappable to mark the task Done in place — no editor round-trip. Change Status opens the
  full state sheet.

## [2.3.0] — 2026-07-11

### Added
- **About screen** (`FR-ABOUT-1`, `FR-NAV-4`) — a new **About** entry in the "Around the den"
  menu (Today · Planning · Habits · Directions · Journey · All Tasks) opens a reference
  screen that identifies the producer ("The Fox Works"), the implementer ("Claude"), and the
  running version (`Version X.Y.Z`, read from the shipped build), with the Fox Works roundel
  and a one-tap **Contact Us** mailto link to `thefoxworksdotnet@gmail.com`. If no email app
  is available, an inline hint appears instead of a crash.

## [2.2.0] — 2026-07-10

### Added
- **Edit a habit** (`FR-HAB-7`) — each habit card gains a pencil affordance that opens
  the editor in edit mode, pre-filled with the habit's name, kind, target and cue, with
  **Save** and **Delete this habit**.
- **Add a Goal from Directions** (`FR-DIR-7`) — the Directions hub's **Create** button now
  opens a "What are you adding?" chooser (**Add a goal** / **Add a theme**); the goal form
  carries the full goal detail (finish line, kind, steps, theme, commitment). Theme creation
  is preserved.
- **Global menu (hamburger)** (`FR-NAV-3`) — a traditional ☰ menu replaces the fox-logo
  menu trigger, present at a consistent position on **all five tabs** (Today, Planning,
  Habits, Directions, Journey) and opening the "Around the den" menu (All Tasks, Backlog,
  Settings). The fox mark remains as branding on identity surfaces.

### Fixed
- The full task editor opened from **Today** (via *Expand* or **+**) now defaults its
  **To Do Date to today**, matching the inline quick-add (extends `FR-TODAY-7`). Other
  capture surfaces stay undated (`FR-CAPTURE-2`).
- The hamburger sat at different heights on Today vs Planning and was missing from Habits,
  Directions and Journey — it is now anchored consistently and present on every tab.

## [2.1.0] — 2026-07-10

### Added
- **Today quick-add defaults to today** (`FR-TODAY-7`) — a task captured from Today lands
  dated for today so it appears in the Today list immediately.
- **Collapsed habit cards** (`FR-HAB-5`) — the Habits view now shows compact cards by
  default (name + log + expand), so several habits stay scannable at a glance.
- **Right-to-left text support** (`FR-DESIGN-3`) — user-authored text (task and habit
  titles, etc.) follows its own content direction, so Hebrew and other RTL text reads and
  aligns correctly.

### Fixed
- **Create-habit confirm button** (`FR-HAB-6`) — the confirmation button was unreadable /
  invisible once a name was entered. Root cause was a graphics-layer alpha dropping the
  button fill (not the color tokens); opacity is now baked into the colors so the enabled
  button always paints, meeting WCAG AA contrast.
- **Today RTL alignment** — Hebrew task titles in the Today list now right-align (matching
  the Habits list) instead of hugging the left.

## [2.0.0] — 2026-07-07

Full native Android rebuild — Kotlin + Jetpack Compose, Material 3, the "Den" theme —
carrying forward the behavioural and design spec of the TaskManager v1.1.0 web app under
the new name **Tzafon**. Local-first persistence (Room) behind repository interfaces.

### Added
- **Foundations & task model** — native app scaffold with v1.1.0 recurrence parity, the
  task state machine, and the action layer: Today, Planning, All Tasks, and quick capture
  (`M0`–`M2`).
- **Backlog** — a someday/maybe space, parked and unscheduled (`M3`, `FR-BACKLOG`).
- **Habits & Cues** — forgiving weekly-rate habits anchored to cues; no streaks, points,
  badges or adherence % by design (`M4`, `DM-HABIT`, `DM-CUE`).
- **Goals & attribution** — goals (stepped / amount / directional) that tasks and habits
  can serve (`M5`, `DM-GOAL`, `DM-ATTR`).
- **Themes & the Directions hub** — seasonal directions with a why; the compass thesis made
  literal (`M6`, `DM-THEME`, `FR-DIR`).
- **Review & Focus loops** — weekly review and focus flows, plus settings (`M7`).
- **Journey** — a reflective mirror of milestones, arcs and directions over time (`M8`,
  `FR-JOURNEY`).
- **Release readiness** — notifications, offline support, accessibility, and a signed
  release build (`M9`).
- **Cloud sync (behind the seam)** — Firebase Auth (Google sign-in) and offline-first
  Firestore sync, kept behind the repository interfaces (`M9b`).

[2.12.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.12.0
[2.11.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.11.0
[2.10.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.10.0
[2.9.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.9.0
[2.8.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.8.0
[2.7.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.7.0
[2.6.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.6.0
[2.5.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.5.0
[2.4.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.4.0
[2.3.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.3.0
[2.2.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.2.0
[2.1.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.1.0
[2.0.0]: https://github.com/DanielNakash/Tzafon/releases/tag/v2.0.0
