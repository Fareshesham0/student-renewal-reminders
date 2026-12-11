# Student Renewal Reminders

A Windows desktop app for university staff to track international students' visa renewals and reminder emails. Written in Java 21 (Swing) with no outside libraries. All data stays on the computer; there is no online database.

## Features
- Import students from Excel, CSV or Word, with column matching and a preview
- Dashboard: emails due, missing documents, passports expiring, visa expiries by month, students by country
- Renewal progress and study status (Studying, Defer, Completed, Quitted), document checklist, notes and history
- Email drafts from editable templates (opens your own mail app)
- Daily reminders (Windows Task Scheduler, 09:00) and a "Due today" list
- One-click PDF dashboard report, Excel exports and monthly reports
- Automatic daily backups, optional second backup folder, restore, undo
- Light and dark themes

## Download
Go to **Releases** and download `Student Renewal Reminders Setup.exe` (installer) or the portable `.zip`.
Windows may show "Windows protected your PC" because the app is not code-signed: choose *More info*, then *Run anyway*.

## Build it yourself
Needs JDK 21 (and WiX Toolset 3.14 for the installer). On Windows, double-click `build.bat`.
Output: `dist\Student Renewal Reminders\` (portable app) and `dist\setup\` (installer).

## Automatic builds on GitHub
Push a tag such as `v3.2` (or run the workflow by hand from the **Actions** tab). The workflow in `.github/workflows/build-installer.yml` builds the installer on a Windows runner and attaches it to a Release.

```
git tag v3.2
git push origin v3.2
```

## Privacy
Student data lives in `%APPDATA%\StudentRenewalReminders` on the user's PC and is never part of this repository. `.gitignore` blocks `.json`, `.xlsx`, `.csv`, `.docx` and `.pdf` files so a student list can't be committed by accident.

See `docs/USER_GUIDE.txt` for the user guide and `PROJECT_NOTES.md` for design decisions.

## What's new in 3.2
- **Consistent `dd/MM/yyyy` dates**: email draft placeholders (`{visa_expiry}`, `{reminder_date}`, `{passport_expiry}`) and Excel date exports now use `dd/mm/yyyy`, and 2-digit year dates (such as `15/03/27`) parse cleanly.
- **Reliability & error surfacing**: all remaining dialogs (student form, missing documents, next renewal, email templates, reminder timing) now show an error if saving fails; orphaned contact notes for deleted students are pruned when Undo is cleared.
- **Faster live search & importer fix**: search pre-indexes note and history matches, and re-importing a single-line `Home address` compares against the combined address without false update flags.
- **Dashboard**: "Renewal done" in the Application status pipeline is now clickable.
- **Unit tests**: added `src/test/AppTest.java` (zero-dependency Java 21 tests).

## What's new in 3.1
- **New import layout**: title line and blank line above the headings are found automatically. Columns: student ID, name, citizenship, passport number, gender, intake semester and admission, programme title, mode, student status, address parts (joined into one Home address), HP number, UniKL email, personal email, passport expiry and visa expiry (dates or any text).
- **Study statuses**: In Study, Defer (NonMC), Deferred (UnReg), VIVA (PG), Extended VIVA (PG), Study Completed, Quitted. Study Completed and Quitted show green and get no reminders.
- **Complete (Yes/No)** replaces the Missing documents column. Complete = Yes is the only thing that finishes a renewal: the row turns green and the student leaves the reminder lists.
- **Application status** (was Renewal progress) is a label only, with two new steps: EMGS request passport and EMGS issue. Choosing Done does not remove a student from the reminders.
- **Online payment** column (Yes/No).
- **Mode** can be picked (By Research, By Course work, Other) or typed straight in the list.
- **Dates** show as dd/mm/yyyy in the list, details, dashboard and PDF.
- Email drafts can go to the UniKL email, personal email or both.
- `build.bat` builds into `dist_new_<number>` if the old `dist` folder is locked.

See `CONTEXT.md` for a full description of the project.
