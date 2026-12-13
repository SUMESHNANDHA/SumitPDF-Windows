# Contributing to SumitPDF for Windows

Thank you for your interest in contributing to **SumitPDF for Windows**!

## Project Scope & Non-Goals
- **Target Platform:** `SumitPDF-Windows` is focused strictly on **Windows 10 / 11 (x64)** desktop workstations.
- **100% Offline Architecture:** All PDF, OCR, signing, and conversion features run locally on the user's PC.
- **Non-Goals:** We do **not** accept PRs that add cloud accounts, remote document processing, telemetry, analytics, ads, or server backends.

## Prerequisites
- **JDK 17+** (64-bit)
- **Windows 10 / 11 (x64)** for running the Compose Desktop app and native Windows integrations
- **Git** (the Gradle wrapper `.\gradlew.bat` is included in the repository)

## Getting Started
```powershell
# Clone the repository
git clone https://github.com/SUMESHNANDHA/SumitPDF-Windows.git
cd SumitPDF-Windows

# Run all unit tests
.\gradlew.bat :shared:desktopTest :desktopApp:desktopTest

# Launch the desktop application
.\gradlew.bat :desktopApp:run
```

## Code Style & Architecture
- **Monorepo Layout:**
  - `:shared` (`commonMain` + `desktopMain` + `desktopTest`): Core PDFBox, Tess4J OCR, ZXing, Bouncy Castle X.509 signing, Office/HTML export/import engines, and Jewel-Toned Material 3 theme tokens.
  - `:desktopApp`: Compose Multiplatform Desktop UI (Ribbon, Home/Tools dashboard, 3-pane workstation, Windows native file dialogs).
- Follow standard Kotlin official code style (`kotlin.code.style=official`).
- Keep all PDF/file I/O off the UI thread (`Dispatchers.IO`).
- Do **not** introduce telemetry, analytics, ads, or unrequested background network calls.
- Do **not** reference third-party competitor brand names in code, UI, or documentation.

## Pull Request Expectations
1. Ensure `.\gradlew.bat :shared:desktopTest :desktopApp:desktopTest :desktopApp:compileKotlin` passes cleanly.
2. Add unit tests under `shared/src/desktopTest` for new engine or conversion logic.
3. Keep PRs focused and well-scoped with clear descriptions.
