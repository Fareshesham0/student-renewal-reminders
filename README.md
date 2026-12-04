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
Push a tag such as `v3.0` (or run the workflow by hand from the **Actions** tab). The workflow in `.github/workflows/build-installer.yml` builds the installer on a Windows runner and attaches it to a Release.

```
git tag v3.0
git push origin v3.0
```

## Privacy
Student data lives in `%APPDATA%\StudentRenewalReminders` on the user's PC and is never part of this repository. `.gitignore` blocks `.json`, `.xlsx`, `.csv`, `.docx` and `.pdf` files so a student list can't be committed by accident.

See `docs/USER_GUIDE.txt` for the user guide and `PROJECT_NOTES.md` for design decisions.

## New column layout (3.1)
Import files can have a title line and blank line above the headings; the header row is found automatically. Supported columns: student ID, name, citizenship, passport number, gender, intake semester and admission, programme title, mode, student status, address parts (joined into one Home address), HP number, UniKL email, personal email, passport expiry and visa expiry (dates or any text).
