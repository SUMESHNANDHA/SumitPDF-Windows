# SumitPDF for Windows

**SumitPDF** is a fast, 100% offline-first desktop PDF workstation for Windows built with **Kotlin Multiplatform + Compose Multiplatform Desktop (JVM 17+)** and **Apache PDFBox**.

## Key Features
- **3-Pane Desktop Workstation:** Collapsible left document rail (thumbnails, hierarchical TOC, bookmarks), center multi-tab canvas (`Ctrl+Scroll` zoom, drag-to-pan, 2-page book spread, Night filter, OS drag-and-drop), and inline right inspector.
- **All 25+ Tools Unlocked & Free:** Merge, Split/Extract, Burst, Crop & Auto-Trim, Watermark, Page Numbers, Bates Numbering, AES-256 Lock/Unlock, Metadata Strip, True Rasterized Redaction, PDF/A, Repair, Images <-> PDF, Rich Text & Paper Templates, Visual + Text Compare, QR Code Studio, and Batch Folder Processing.
- **Foxit-Style Desktop Markups & Forms:** Inline Stamps, Text Overlays, Highlights, Shapes (Rectangles/Arrows), Sticky Notes, AcroForm filling, and Form Field creation.
- **Offline Multi-Script OCR:** Tess4J + `tessdata_fast` with `Bidi` RTL reordering.
- **Windows Hello App Lock:** Optional startup verification via Windows `UserConsentVerifier`.

## Build from Source

### Prerequisites
- **JDK 17+** (64-bit)
- **Inno Setup 6** (`iscc`) — optional, only needed to build the Windows `.exe` installer locally.

### Commands
```powershell
# Run unit tests
.\gradlew.bat :shared:desktopTest

# Launch the desktop application
.\gradlew.bat :desktopApp:run

# Build the self-contained Windows app-image (distributable)
.\gradlew.bat :desktopApp:createDistributable "-PappVersion=1.0.0"

# Package the Windows installer (outputs dist/SumitPDF-Setup-1.0.0-x64.exe)
iscc /DAppVersion=1.0.0 installer\setup.iss
```

### Portable Mode
GitHub Releases also ship `SumitPDF-Portable-<Version>-x64.zip`. When `portable.txt` sits next to `SumitPDF.exe` (included in the portable ZIP), SumitPDF stores all caches, OCR packs, and preferences in a local `.\data\` folder instead of `%LOCALAPPDATA%\SumitPDF`.

## Code Signing Policy
Official Windows releases of SumitPDF are built exclusively from tagged source commits in this repository via **GitHub Actions** (`windows-latest`), never on developer workstations. Release binaries are submitted for free open-source Authenticode code signing via **SignPath Foundation**, with signing requests reviewed and approved by the project maintainer (**SUMESHNANDHA**).

## Developer & Support
- **Developer:** Sumesh Nandha
- **Support & Feedback:** `visioncrafters.global@gmail.com`
- **Issues & Bug Reports:** [GitHub Issues](https://github.com/SUMESHNANDHA/SumitPDF-Windows/issues)
- **License:** [MIT](LICENSE) — Copyright © 2026 SUMESH NANDHA
