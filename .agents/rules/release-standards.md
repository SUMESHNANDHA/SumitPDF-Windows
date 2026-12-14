# Release & Versioning Standards — SumitPDF-Windows

## 1. Strict Forward-Only Versioning (Never Roll Back)
- Version numbers must **only move forward** (`1.3.1` -> `1.3.2` -> `1.4.0`).
- **NEVER** downgrade, delete, or replace a published release tag with a lower version number (e.g., never roll back `1.3.1` to `1.2.2`), as Windows `.msi` upgrades and `winget` manifests require monotonic forward versions.

## 2. Release Cadence & Batching ("Commit Often, Tag Rarely")
- Regular code commits to `main` are encouraged, but public release tags (`v1.3.x`) must be batched into intentional updates spaced **5–7+ days apart** rather than pushed multiple times in a single day.
- Only issue an immediate out-of-cycle patch for critical blockers (startup crash, installer failure, or data/file corruption).
- **PATCH (`1.3.x`):** Bug fixes, stability improvements, security hardening, and UI polish.
- **MINOR (`1.4.0`):** Significant new user-facing features or major cross-platform parity milestones (never bump minor versions multiple times in the same day).
- **MAJOR (`2.0.0`):** Keep Windows and Android version numbers aligned on major releases.

## 3. Pre-Releases for CI / Test Binaries
- If a GitHub Actions build is needed for testing before a stable release is ready, tag it as a release candidate (e.g., `v1.3.2-rc.1`) and mark it as a GitHub **Pre-release** so the `Latest` badge stays pinned to the tested stable build.

## 4. Clean Two-Part Release Notes (`RELEASE_NOTES.md` & `CHANGELOG.md`)
Always use valid Markdown headings with two sections for every release:
1. `### Highlights`
   - Plain-language, outcome-focused bullet points written for everyday users, Google Play, and Microsoft Store listings.
   - Do **not** include internal class names, method names, or developer jargon.
2. `### Technical Notes`
   - 2–4 concise, component-level engineering bullets (PDFBox stream/XObject handling, Compose UI state, build/packaging updates) for GitHub developers and open-source reviewers.
   - Never dump raw Kotlin method names, internal variable names, or file-by-file commit logs.

Formatting rules for `RELEASE_NOTES.md`:
- Never repeat the release title line (e.g., `## SumitPDF for Windows v1.3.x`) at the top of `RELEASE_NOTES.md`.
- Never manually paste a `Full Changelog:` link inside `RELEASE_NOTES.md` (GitHub Actions appends it automatically via `generate_release_notes: true`).

## 5. Pre-Release, Privacy & Push Gate
- Before cutting or tagging any release (`v*`), update `CHANGELOG.md` and `RELEASE_NOTES.md` first, run `.\gradlew.bat :shared:desktopTest :desktopApp:desktopTest :desktopApp:compileKotlin`, and ensure version strings match across `desktopApp/build.gradle.kts`, `installer/setup.iss`, `README.md`, `SECURITY.md`, `USER_MANUAL.md`, and `DesktopLegalContent.kt`.
- **Strict Privacy Guardrail:** Never include personal employment, industry, employer, or location details in public repo files, docs, or release notes—identify the author strictly as `Sumesh Nandha` (`Vision Crafters`).
- **Explicit Confirmation Gate:** Always ask for explicit user confirmation before executing `git push` or `git tag`.
