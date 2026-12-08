# Student Renewal Reminders — Project Context

A complete, plain-language reference for the person who maintains this app. It explains what the app is, how it is built, where everything lives, how the data works, what every screen does, and the decisions and loose ends to keep in mind.

**Last updated:** 6 December 2026
**Code version label:** 3.0 (the files say 3.0, but the code already contains the "3.1" new-column features — see *Known issues* and *Version history*).

---

## 1. What this app is

A Windows desktop app for university staff to track international students' **visa renewals**. For each student it keeps their details, their visa and passport expiry dates, which renewal documents are still missing, how far along their renewal is, and when to email them a reminder. It can draft reminder emails, show a dashboard, export a PDF to present to a manager, and pop up a daily "due today" reminder.

It is used by **one person** on **one computer**. There is no shared database and no login. The master student list comes from an Excel file that staff export from another system; this app **imports** that file.

It replaces an older Python version (`RenewalReminder v2.6.py`, kept in the Project for reference). Same look and features, rewritten in Java.

---

## 2. Quick facts

| Thing | Detail |
|---|---|
| Language | Java 21 (Swing desktop UI) |
| Outside libraries | **None.** Everything (Excel reading, PDF writing, JSON) is hand-written in the `rr` package. |
| Build tool | `build.bat` (double-click on Windows). Uses the JDK's `jpackage`. |
| Installer tool | WiX Toolset 3 (optional — only needed to make `Setup.exe`). |
| Runs on | Windows (the daily notification and installer are Windows-only). |
| Where the code is | `src/rr/*.java` — about 20 small files. |
| Where data is saved | `%APPDATA%\StudentRenewalReminders\renewal_data.json` |
| Students in the real file | ~239 (one real export had 240 rows because a "NO" counter row is ignored). |

---

## 3. How to build and deploy

### The normal build (what you do)
1. Close the app if it is open.
2. Double-click **`build.bat`** in the `App project` folder.
3. Wait a few minutes. When it says **"All done"**, the app is ready.

What you get:
- `dist\Student Renewal Reminders\Student Renewal Reminders.exe` — the app itself, runs **without installing**.
- `dist\setup\Student Renewal Reminders Setup.exe` — the installer (only if WiX is present).

### What `build.bat` does, step by step
1. **Finds Java (JDK 21).** If missing, it tries to install Temurin JDK 21 with `winget`. Manual download: https://adoptium.net
2. **Compiles** everything in `src\rr` into `build\classes`, then packs it into a `.jar`.
3. **Makes the app folder** with `jpackage --type app-image`.
4. **Makes `Setup.exe`** with `jpackage --type exe` (needs WiX Toolset 3.14 — https://github.com/wixtoolset/wix3/releases).
- A `build_log.txt` is written every run. **If a build fails, that file has the reason.**

### The "dist is locked" fix (important)
If the old app is still running (or Windows is still holding the old `dist` folder), the old build would fail with *"Access is denied"* on the `runtime\bin` DLLs. The current `build.bat` handles this:
- It first tries to close the running app and delete `dist`.
- If `dist` still can't be removed, it builds into a **new folder named `dist_new_<number>`** next to it instead of failing, and prints where the new app is.
- You can delete the leftover `dist` folder later, after a restart.

**So if you don't see a new app in `dist`, look for a `dist_new_...` folder.** The cleanest fix is always: close the app first, then build.

### GitHub build (automatic installer)
- `.github/workflows/build-installer.yml` builds the app folder (zip) and `Setup.exe` on a GitHub Windows runner, and attaches them to a **Release**.
- It runs when a tag like `v3.0` is pushed, or by hand from the **Actions** tab.
- **Student data is never committed** — `.gitignore` blocks `.json`, `.xlsx`, `.csv`.
- Reminder: tags can't currently be pushed from the automated tooling (a `403`), so to cut a release you create the tag/release from the GitHub website.

### Running / reading the code without building
Open the `App project` folder in **VS Code**, install the "Extension Pack for Java" when offered, and press **F5** to run. The `.vscode` folder is set up for one-click run/build.

### Windows "unknown publisher" warning
The app isn't digitally signed, so Windows may say *"Windows protected your PC."* Click **More info → Run anyway**. This is expected.

---

## 4. Where all the copies live (so you don't get confused)

There are several copies of this project. Keeping them straight matters.

| Location | What it is |
|---|---|
| `D:\test\New Folder\Student Renewal Reminders 3.0\App project\` | **Your real working project** on the laptop. Build from here. |
| `D:\test\GitHub upload\GitHub upload\` | A second copy prepared for uploading to GitHub. |
| `D:\app\student-renewal-reminders-main\...\dist\...\student renewal reminders.exe` | A **separate, older built app**. Editing source does **not** change this. Ignore it unless you deliberately want to replace it. |
| GitHub repo (branch `main`) | The shared code online; GitHub Actions builds installers from it. |
| Claude Project (`java/src/rr/*`, `java/README.txt`, `java/build.bat`, `claude/PROJECT_NOTES.md`) | The copy Claude reads/writes across sessions. |

**Key point:** changing the source code only changes a build after you run `build.bat` again. The running `.exe` is a separate, already-built copy. When Claude edits the code, it updates the source in these folders, GitHub, and the Project — but **you still have to rebuild** to get a new app.

---

## 5. Where the data lives

All data is in one JSON file:

```
C:\Users\<you>\AppData\Roaming\StudentRenewalReminders\renewal_data.json
```

It holds **students, change history, contact notes, and settings**. Plain text, human-readable.

- **Saving is safe:** the app writes a temporary file first, then renames it, so a crash can't corrupt the file.
- **Automatic backups:** one file per day, `renewal_auto_YYYYMMDD.json`, in a `backups` subfolder. The last **14** are kept (adjustable). An optional **second backup folder** (USB / OneDrive) can be set in Auto backup settings.
- **Backup-before-restore:** restoring a backup first saves a safety copy (`renewal_backup_before_restore_...json`).
- **Unreadable file:** if the data file can't be read, the app keeps a copy next to it (`renewal_data_unreadable_...json`) and warns you, rather than losing it.
- Installing a new version **keeps** your data. Uninstalling does **not** delete it. The installer contains no student data.
- Old Python data was converted once into `renewal_from_old_app.json` and loaded with **Restore**.

---

## 6. The student record (what is stored per student)

Each student has these details (field names in brackets are what appears in the JSON):

**Identity & contact**
- Name (`name`), Student ID (`student_id`), Country / citizenship (`country`), Gender (`gender` — Female/Male)
- UniKL / student email (`email`), Personal email (`personal_email`), HP number / phone (`phone`)
- Address kept as parts: Address 1, Address 2, City, State, Postcode (`address1`, `address2`, `city`, `state`, `postcode`). The list shows these as **one combined Home address**; open a student to see them separately. Old single-line addresses are moved into **Address 1** when loaded.

**Study & programme**
- Student status (`study_status`), Intake semester (`intake_semester`), Intake admission (`intake_admission`), Programme title (`programme`), Mode (`mode` — free text, e.g. "By Research").

**Visa / passport / renewal**
- Visa expiry (`visa_expiry`), Passport number (`passport_number`), Passport expiry (`passport_expiry`).
  - Visa and passport expiry accept **any text**. A real date drives the reminders and warnings; free text is kept but ignored by the date logic.
- Renewal status (`renewal_status`), plus whether the passport was returned (`passport_returned`) and whether a reminder email was sent (`email_sent`, `email_sent_date`).

**Document checklist** (each is received/not): Passport (`checklist_passport_received`), Visa copy (`visa_copy_received`), Attendance slip (`attendance_slip_received`), Last result (`last_result_received`), Other required documents (`other_documents_received`), plus free-text extra items (`custom_missing_documents`).

- **Archived** (`archived`) — hidden from most views but kept.

---

## 7. Statuses and colours (the rules that drive everything)

### Study status (7 options)
`In Study`, `Defer (NonMC)`, `Deferred (UnReg)`, `VIVA (PG)`, `Extended VIVA (PG)`, `Study Completed`, `Quitted`.
- Old names (Studying, Defer, Completed, etc.) are **converted automatically** on load.
- **"Finished" = Study Completed or Quitted.** Finished students stay in the lists, filters and PDF, but are **left out of all reminders**: no emails due, no missing-documents chasing, no visa/passport warnings. In the list they show **green** (like "sent") with **no ▲**, and they are skipped by the "Next renewal" action.

### Renewal status (5 steps, in order)
`Not yet` → `Waiting for documents` → `Collected` → `Submitted to EMGS` → `Done`.
- "Not yet" students are **not** counted as missing documents.

### Row colours and the ▲ mark
- **Green** = email already sent, **or** student is finished (Completed/Quitted).
- **Red / ▲** = reminder date has passed (and not sent), or the visa is expired/within 30 days, or the passport is within ~6 months of expiry.
- **Yellow** = due within 30 days.
- **Grey** = later / nothing due.
- A red **▲** appears next to a name, a visa date, or a passport date when that item needs attention.

### Timing numbers
- **Visa reminder:** default **3 months** before expiry (adjustable 0–24 in *Reminder timing*).
- **Visa "soon":** expired or within **30 days**.
- **Passport warning:** within **183 days** (~6 months).

---

## 8. What each screen and button does

The window has two tabs: **Dashboard** and **Student list**.

### Dashboard
Summary cards (due / need docs / waiting / collected / submitted / done), a country breakdown, renewal-progress and study-status counts, visa expiries by month, and **Export PDF**.

### Student list — top buttons
- **Students group:** Import, Add, Edit, Remove, Bulk actions, **Next renewal**.
  - *Next renewal* — for ticked/selected students, asks for the new visa expiry (must be later than the current one), then resets progress to "Not yet", clears documents/passport-returned/email-sent, restores archived students, writes history, and offers one Undo. Finished students are skipped.
  - *Remove* and *Bulk actions* work on all ticked rows, with one confirm and one Undo.
- **Export group:** Full list, Shown only (Excel/CSV export using the current column layout).
- **Current view:** the filter dropdown + Country filter.
- **Email and reminders:** Draft email, Email templates, Reminder timing, **Start due renewals** (moves "Not yet" students whose reminder date has arrived to "Waiting for documents"), Enable/Turn off daily notifications.
- **Data:** Reports, Back up, Auto backup, Restore.
- **Find:** searches names, IDs, emails, countries, notes, activity notes and history.

### Student list — the table
- **Tick boxes** to pick students; the header tick box selects all shown. Hold Ctrl/Shift to select rows.
- **Editable in place:** Study status, Passport returned, Renewal progress (click the cell, a dropdown opens).
- **Double-click** a non-editable cell opens full student details.
- **Click the "Missing documents" cell** opens the missing-documents window (checklist). That window now has **Uncheck all / Check all** buttons so you can clear every box in one click, then Save to mark everything received.
- Columns can be reordered, resized, sorted (click a header), and scrolled left/right; the layout is remembered.

### Filters available
Today, All students, each study status, Reminders due, Upcoming reminders, Not yet, Waiting for documents, Submitted to EMGS, Passport not returned, Missing documents, Ready to submit, Waiting for passport return, Passport expiring (6 months), Visa expiring (30 days), Archived students, and one "<Month> renewals" per month.
- "All students", "Study Completed" and "Quitted" include archived students; most other views hide archived; "Archived students" shows only archived.

### First run & daily popup
- The **how-to guide** opens on the very first run only (then it's off unless you tick "Show this guide when the app starts").
- After that, a **"Due today"** list pops up once a day when you open the app (visa emails to send, visas expired or within 30 days, renewals ready to start).

---

## 9. Importing the Excel file

### The real column layout
The export staff use has a **title line**, a **blank line**, then the header row (the app finds the header row automatically, scanning the first 15 rows). Columns:

`NO` (ignored), `STUDENT ID`, `STUDENT NAME`, `CITIZENSHIP STS`, passport number, `GENDER`, `INTAKE SEMESTER`, `INTAKE ADMISSION`, `PROGRAMME TITLE`, `MODE`, `STUDENT STATUS`, `ADDRESS01`, `ADDRESS02`, `CITY`, `STATE`, `POSTCODE`, `HP NUMBER`, `EMAIL ADD` (UniKL/student email), `EMAIL1 ADD` (personal email), `Passport Expiry Dat`, `Visa Expiry Date`.

- Column names are matched for you (many spellings are recognised), and you can check/adjust the mapping in a preview before importing.
- Files can be **.xlsx**, **.csv**, or **.docx** (table).

### Date handling on import
- Real dates in many formats (and Excel serial numbers) are turned into `yyyy-MM-dd`.
- **Excel date serials** (like `45931`) in *Intake admission / Intake semester* are converted to a readable date (e.g. "1 Jul 2026"). Any other text is kept as written. (Earlier imports that saved the raw `45931` are also fixed when the file is loaded.)
- Visa/passport expiry keep free text if it isn't a real date.

### Matching & duplicates
- A student is matched to an existing one mainly by **Student ID**, otherwise by **name + passport number**.
- Rows that already exist are marked **Duplicate** (or **Update** if a detail differs); genuinely new rows are **New**; a row with no name is **Incomplete**.
- Import fills an Undo list, so a whole import can be undone.

---

## 10. Reminder emails

- **Draft email** opens drafts in your normal mail app (via `mailto:`). For several students you can choose: one email with everyone in **To**, one with everyone in **BCC**, or **a separate personalised draft per student**.
- **Send to** choice: UniKL email, Personal email, or Both.
- **Templates** (editable, under *Email templates*). Two built-in defaults: *"Visa renewal reminder"* and *"Documents missing"*.
- **Placeholders** you can use in a template: `{name}`, `{email}`, `{visa_expiry}`, `{reminder_date}`, `{missing_documents}`, `{passport_expiry}`.
- There is no email attachment support and no WhatsApp (by decision).

---

## 11. Daily notifications (Windows only)

- Click **Enable daily notifications**. The app creates a **Windows Task Scheduler** task named *"Student Renewal Reminders Daily Notifications"* that runs every day at **9:00 AM** while you're signed in.
- The task runs the app with `--notify-check`, which shows a Windows **toast** if anything is due, at most once a day.
- If the app is rebuilt/moved, it re-points the task at the new copy automatically.
- This is Windows-only (uses `schtasks` and PowerShell for the toast).

---

## 12. Reports and PDF

- **Reports** (Data group) exports Excel sheets including country-by-progress and upcoming "Not yet" students.
- **Dashboard → Export PDF** makes a clean **A4 landscape PDF** to present to a manager: summary cards, every country, renewal progress, study-status counts (all students, archived included), visa expiries by month, then a student table with a "What needs doing" box. It has **no student limit**. The PDF is drawn by hand (no PDF library) and is always light-coloured, even in dark mode.

---

## 13. File-by-file guide (`src/rr/`)

| File | What it does |
|---|---|
| `Main.java` | Starts the app. Also handles `--notify-check` for the daily task. Holds the version comment. |
| `App.java` | The main window: both tabs, the table, all the buttons, filters, sorting, columns, counts, and the row-colour / ▲ logic (`tag()` and `text()`). The biggest file. |
| `Student.java` | One student record: all the fields, `toMap`/`fromMap` (JSON), `fullAddress()`, and load-time migrations (old address, Excel date serials, old study-status names). |
| `Util.java` | Shared constants (study statuses, renewal statuses, genders, modes, months) and the core rules: `finished`, `emailDue`, `visaSoon`, `readyToStart`, `passportSoon`, date parsing, Excel-serial conversion, country grouping, CSV parsing. |
| `Store.java` | Loads/saves the JSON data file, history, notes, settings, backups, restore, Undo support. |
| `Importer.java` | Matches spreadsheet columns to fields, finds the header row, builds the import preview, applies imports. |
| `Xlsx.java` | Reads `.xlsx` (and `.docx` tables) with no library. Writes Excel for exports/reports. |
| `Json.java` | Tiny JSON reader/writer (no library). |
| `Mail.java` | Email templates, placeholders, and building `mailto:` drafts. |
| `Notifier.java` | Creates/removes the Windows daily task and shows the toast. |
| `Dashboard.java` | The Dashboard tab (cards, charts, counts). |
| `PdfExport.java` | Writes the presentation PDF by hand. |
| `Dialogs.java` | Per-student dialogs: add/edit form, details, notes, history, missing documents, bulk actions, next renewal, email draft, templates, reminder timing. |
| `DataDialogs.java` | Data-related dialogs: import column mapping, export, reports, backup settings, restore list, file pickers. |
| `Ui.java`, `FlatUI.java`, `Theme.java` | The look and feel: fonts, colours, buttons, cards, light/dark theme. |
| `Images.java` | The app logo/icon. |

---

## 14. Settings stored in the data file

These live under `settings` in the JSON and are set automatically as you use the app:

`theme`, `visa_reminder_months`, `last_view_filter`, `last_sort_column`, `last_sort_reverse`, `last_column_order`, `last_known_columns`, `last_column_widths`, `help_seen`, `show_help_on_start`, `last_due_popup`, `last_notification_date`, `notification_task_command`, `last_backup_at`, `last_auto_backup_at`, `last_auto_backup_path`, `auto_backup_enabled`, `auto_backup_dir`, `auto_backup_dir2`, `auto_backup_keep`, `auto_backup_error`, `email_templates`, `email_cc`, `last_email_template`, `email_send_to`.

---

## 15. Design decisions to keep

- One person, one computer. No startup PIN, no shared database, no WhatsApp, no email attachments.
- **No auto-archive.** A student whose renewal is "Done" stays in the list so "Next renewal" can start the next cycle. Archiving is manual.
- Only **passport expiry** is tracked (no insurance / programme-end date).
- The **version number is never shown in the app UI** (only in file names and a first-line comment). Each version gets its own folder (Student Renewal Reminders 3.0, 3.1, …).
- Dates and the 12-month chart follow the **computer's clock**; the app refreshes when the day changes.
- **Follow-ups were removed entirely** (the office doesn't do them). Old follow-up data is dropped on the next save; the retired "Follow-up" email template is hidden automatically.
- UI symbols must exist in **Segoe UI** (use square/triangle shapes, not moon/tick-box/warning glyphs).

---

## 16. Known issues and to-do

- **Version label is stale.** The code is labelled **3.0** (`Main.java` comment and `build.bat` `APPVER`) but already contains the "3.1" new-column layout and later fixes. Decide whether to bump the label to 3.1 in `Main.java` and `build.bat`, and consider a new folder "Student Renewal Reminders 3.1".
- **`java/build.bat` in the Claude Project was out of date** (old version, no `dist_new_...` fallback). It is being brought in line with the real one on your D: drive and GitHub. The real/GitHub `build.bat` is the correct one.
- **Not verified on Windows by Claude:** the daily notification toast and the 9:00 scheduled task, and the `Setup.exe` (WiX) build. These are built and compiled, but Claude cannot run Windows to confirm them end to end.
- **GitHub release/tag:** tags can't be pushed by the tooling (403), so cut releases from the GitHub website (push a `v3.x` tag or run the Actions workflow by hand).
- **Stray folder:** `D:\test\Student Renewal Reminders 3.0\` (if still present) is a leftover and can be removed.
- **"Excel 240 vs app 239" is not a bug:** the real export has a "NO" counter column and the count differs because a non-student row is skipped; 239 students is correct.

---

## 17. Version history (changelog)

**"3.1" new column layout (Dec 2026, still labelled 3.0 in code)**
- New import layout with a title line + blank line above the headers (found automatically).
- New fields: gender, intake semester, intake admission, programme, mode, address parts (Address 1/2, City, State, Postcode) shown as one Home address, UniKL email + personal email.
- Visa/passport expiry accept any text; real dates still drive reminders.
- Study statuses expanded to the current 7; old names migrate on load.
- Email "Send to": UniKL / Personal / Both.
- Export and the blank import template use the new columns. Sample file: *Sample students new layout.xlsx* (fake data).
- Excel date serials (45931) converted to readable dates on import and on load.
- Study Completed / Quitted show green, no ▲, and are excluded from all reminders, the dashboard month chart, the upcoming list and PDF month counts.
- Missing-documents window gained **Uncheck all / Check all** buttons.
- `build.bat` falls back to `dist_new_<number>` when `dist` is locked.

**3.0**
- No more auto-archive when a renewal is Done; archive manually.
- **Next renewal** button: set a new visa expiry and tracking restarts (archived restored, undo available).
- Study status gained Completed and Quitted (kept in lists, filters, PDF).
- Follow-ups removed from the whole app.
- Remove and Bulk actions work on all ticked students, with Undo.
- How-to guide opens on first run only; "Due today" then shows once a day.
- PDF has no student limit and shows study status.
- Dashboard → Export PDF (A4 landscape summary) added.

**2.9**
- "Due today" list opens once a day (visa emails, visas expired/within 30 days, renewals ready to start).
- "Start due renewals" button.
- Red ▲ for visas expired/within 30 days; "Visa expiring (30 days)" filter.
- Auto backup can also copy to a second folder (USB / OneDrive).
- Reports: "Country by progress" and "Not yet (upcoming)" sheets.
- Search also looks in notes, activity notes and history.
- Daily notification fixed for folder names with spaces.

**Earlier**
- Rewritten from the Python app (`RenewalReminder v2.6/2.7.py`) into Java/Swing with no outside libraries, keeping the same look and features.
