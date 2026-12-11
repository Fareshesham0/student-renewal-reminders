# Student Renewal Reminders - project notes (current: version 3.2, Java)

Replaces the old Python app (RenewalReminder v2.6/v2.7 .py). Same look and features, rewritten in Java (Swing) with no outside libraries.

## How it is built
- Double-click `build.bat` in the project folder (works with spaces in the path). It finds or installs JDK 21, compiles `src/rr`, and makes `dist\Student Renewal Reminders\Student Renewal Reminders.exe` (runs without installing).
- Setup.exe is optional: install WiX Toolset 3.14 as administrator, then run `build.bat` again -> `dist\setup\`.
- GitHub: `.github/workflows/build-installer.yml` builds the app folder (zip) and Setup.exe on GitHub (Windows runner) whenever a tag like `v3.2` is pushed, or by hand from the Actions tab, and attaches them to a Release. Never commit student data (`.gitignore` blocks json/xlsx/csv).
- `build_log.txt` is written on every run; send it when something fails.

## Data
- `%APPDATA%\StudentRenewalReminders\renewal_data.json` (students, history, notes, settings). Daily auto backups `renewal_auto_YYYYMMDD.json`, 14 days.
- Old Python data: converted from the SQLite backup into `renewal_from_old_app.json`, loaded with Restore.

## Decisions to keep
- No startup PIN, no shared database (one person, shares Excel), no WhatsApp, no email attachments yet.
- No auto-archive: a student whose renewal is Done stays in the list so "Next renewal" can start the next cycle. Archiving is manual only. Only passport expiry is tracked (no insurance / programme end date).
- Version number never shown in the app UI (only in file names and a first-line comment). Each version gets its own folder: Student Renewal Reminders 3.0, 3.1, 3.2.
- Dates and the 12-month chart follow each computer's clock; the app refreshes when the day changes.
- Renewal status order: Not yet, Waiting for documents, Collected, Submitted to EMGS, EMGS request passport, EMGS issue, Done (plus Complete and Online payment columns). "Not yet", post-submission EMGS statuses, and "Done" students are not counted as missing documents.
- Follow-ups were removed completely (the office does not do them): no card, filter, column, form field, email template or stored date. Old follow-up data is dropped the next time the file is saved. A saved "Follow-up" email template from the old built-in set is hidden automatically.
- Study status: In Study, Defer (NonMC), Deferred (UnReg), VIVA (PG), Extended VIVA (PG), Study Completed, Quitted. Study Completed and Quitted ("finished") students stay in lists, filters and the PDF (even if archived) but never count as emails due, missing documents, passports expiring or ready to start.
- Filters "All students", "Completed", "Quitted" include archived students; other views hide archived; "Archived students" shows only archived. There is no "Done (archived)" filter.
- "Next renewal" button (Students group): for ticked or selected students (archived ones too) it asks for the new visa expiry (must be later than the current one), then resets progress to "Not yet", documents, passport returned and email sent, restores archived students, writes history lines and offers one Undo. Completed/Quitted students are skipped.
- Remove and Bulk actions work on all ticked rows (one confirm, one Undo).
- The how-to guide opens on the first run only (setting `help_seen`); the box "Show this guide when the app starts" turns it back on. After that the "Due today" popup shows once a day.
- Daily notification / Due today list = visa emails to send, visas expired or within 30 days, renewals ready to start.
- UI symbols must exist in Segoe UI (use square/triangle shapes, not moon, tick-box or warning glyphs).

## Not verified on Windows by Claude
Daily notification toast and the 09:00 scheduled task, Setup.exe build.
- Dashboard "Export PDF" (PdfExport.java) has no student limit and includes: 5 summary cards, every country, renewal progress, study status counts (all students, archived too), visa expiries by month, then a table of students with a "What needs doing" box. It draws A4 landscape pages as images inside a minimal hand-written PDF (no libraries). Always light colours, independent of dark mode.

## Version 3.1 - new column layout (Dec 2026)
- Import file layout: title line, blank line, header row (auto-detected), columns NO (ignored), STUDENT ID, STUDENT NAME, CITIZENSHIP STS, passport number, GENDER, INTAKE SEMESTER, INTAKE ADMISSION, PROGRAMME TITLE, MODE, STUDENT STATUS, ADDRESS01, ADDRESS02, CITY, STATE, POSTCODE, HP NUMBER, EMAIL ADD (UniKL/student email), EMAIL1 ADD (personal email), Passport Expiry Dat, Visa Expiry Date.
- Student has new fields: gender (Female/Male), intakeSemester, intakeAdmission, programme, mode (free text), address1/address2/city/state/postcode (list shows them as one combined Home address, sorted by state, city, street), personalEmail. `email` is the UniKL email. Old single-line addresses move into Address 1 when loaded.
- Visa expiry and passport expiry accept any text. Real dates still drive reminders/warnings; text is kept and ignored by the date logic.
- Study statuses: In Study, Defer (NonMC), Deferred (UnReg), VIVA (PG), Extended VIVA (PG), Study Completed, Quitted. Old Studying/Defer/Completed are converted on load (Util.migrateStudyStatus). Study Completed and Quitted count as finished.
- Email drafts have a "Send to" choice: UniKL email, Personal email or Both.
- Export and the blank import template use the new columns. Sample file: Sample students new layout.xlsx (fake data).
