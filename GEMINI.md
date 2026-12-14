# SumitPDF-Windows Workspace Instructions

- Follow [.agents/rules/release-standards.md](.agents/rules/release-standards.md) for all version bumps, `CHANGELOG.md` / `RELEASE_NOTES.md` updates, and GitHub tag releases:
  - **Forward-Only Versioning:** Version numbers must only move forward (`1.3.1` -> `1.3.2` -> `1.4.0`); never downgrade, delete, or replace a published release tag with a lower version.
  - **Cadence ("Commit Often, Tag Rarely"):** Batch public release tags **5–7+ days apart** (only out-of-cycle for startup crashes, installer failures, or data corruption); use `-rc.N` Pre-releases for CI test builds so `Latest` stays on the stable build.
  - **Clean Release Notes:** Use `### Highlights` (plain language) and `### Technical Notes` (2–4 concise component-level bullets—no raw method/variable dumps); never repeat the release title or add a `Full Changelog:` link in `RELEASE_NOTES.md`.
- Keep all PDF, OCR, signing, and conversion processing 100% offline with zero telemetry or background network calls.
- Run `.\gradlew.bat :shared:desktopTest :desktopApp:desktopTest :desktopApp:compileKotlin` before committing or tagging any release.
- Always ask the user for explicit confirmation before pushing any commits or creating/pushing tags to GitHub (`git push` / `git tag`).
- **Public Tone & Expectation Setting:** Avoid commercial hype (*"every PDF tool you need"*, *"all-in-one replacement"*). Frame SumitPDF honestly around deterministic local PDFBox/OCR workflows, distinguish mature tools from `(Beta)` features, and keep solo-builder + AI-assisted transparency matter-of-fact.
- **Strict Privacy Guardrail:** Never include personal employment, industry, employer, or location details in public repo files, docs, or release notes—identify the author strictly as `Sumesh Nandha` (`Vision Crafters`).
