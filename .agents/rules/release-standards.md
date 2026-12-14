# Release & Versioning Standards — SumitPDF-Windows

## 1. Semantic Versioning Discipline (`MAJOR.MINOR.PATCH`)
- **PATCH bumps (`v1.3.1`, `v1.3.2`):** Use for bug fixes, stability improvements, security hardening, and UI polish.
- **MINOR bumps (`v1.4.0`):** Reserve for significant new user-facing features or major cross-platform parity milestones. Never bump minor versions multiple times in the same day.
- **MAJOR bumps (`v2.0.0`):** Keep Windows and Android version numbers aligned on major milestones.

## 2. Two-Part Release Notes & Changelog Standard
Maintain both `CHANGELOG.md` and `RELEASE_NOTES.md` with two clear sections for every release:

1. `### Highlights`
   - Plain-language, outcome-focused bullet points written for everyday users, Google Play, and Microsoft Store listings.
   - Do **not** include internal class names, method names, or developer jargon.
2. `### Technical Notes`
   - Concrete engineering changes (PDFBox stream/XObject handling, Compose UI state, build/packaging updates) for GitHub developers and open-source reviewers.

## 3. Pre-Release Gate
Before cutting or tagging any release (`v*`), always update `CHANGELOG.md` and `RELEASE_NOTES.md` first, run `:shared:desktopTest` and `:desktopApp:desktopTest`, and ensure version strings match across `desktopApp/build.gradle.kts`, `installer/setup.iss`, `README.md`, `SECURITY.md`, `USER_MANUAL.md`, and `DesktopLegalContent.kt`.
