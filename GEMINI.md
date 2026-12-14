# SumitPDF-Windows Workspace Instructions

- Follow [.agents/rules/release-standards.md](.agents/rules/release-standards.md) for all version bumps, `CHANGELOG.md` / `RELEASE_NOTES.md` updates, and GitHub tag releases.
- Keep all PDF, OCR, signing, and conversion processing 100% offline with zero telemetry or background network calls.
- Run `.\gradlew.bat :shared:desktopTest :desktopApp:desktopTest :desktopApp:compileKotlin` before committing or tagging any release.
