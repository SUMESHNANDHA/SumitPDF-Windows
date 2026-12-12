<div align="center">
  <img src="docs/assets/sumitpdf-banner.svg" alt="SumitPDF for Windows Banner" width="880" />
  <br /><br />
  <a href="https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/latest"><img src="https://img.shields.io/github/v/release/SUMESHNANDHA/SumitPDF-Windows?style=for-the-badge&color=0D9488" alt="Release" /></a>
  <img src="https://img.shields.io/badge/Platform-Windows%20x64-0D9488?style=for-the-badge" alt="Platform" />
  <a href="LICENSE"><img src="https://img.shields.io/badge/License-MIT-2563EB?style=for-the-badge" alt="License: MIT" /></a>
  <a href="PRIVACY.md"><img src="https://img.shields.io/badge/Privacy-100%25%20Offline-059669?style=for-the-badge" alt="100% Offline" /></a>
</div>

<br />

## About SumitPDF

**SumitPDF for Windows** is a fast, 100% offline-first desktop PDF workstation built with **Kotlin Multiplatform + Compose Multiplatform Desktop (JVM 17+)** and **Apache PDFBox** (derived from SumitPDF for Android).

Mainstream PDF editors often lock routine tasks—such as merging, compressing to portal size limits, signing, converting to Office formats, or running OCR—behind expensive subscriptions, intrusive ads, or cloud uploads. **SumitPDF** provides every tool completely free, with **zero ads, zero telemetry, zero watermarks, and strictly local on-device processing**.

---

## Screenshots

| Warm Archival Stone (Light Mode) | Dark / AMOLED Mode — Split View & Page Grid |
| :---: | :---: |
| ![Main 3-Pane Workstation in Warm Archival Stone Light mode](docs/assets/workstation-light.png) | ![Dark / AMOLED Mode with 2-File Split View & Page Organizer](docs/assets/workstation-dark-split.png) |

---

## Download & Install (Windows x64)

Download directly from [**GitHub Releases (v1.1.0)**](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/latest):

| Package | Download Link | Best For | Details |
| :--- | :--- | :--- | :--- |
| **Windows Installer (`.exe`)** | [SumitPDF-Setup-1.1.0-x64.exe](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/download/v1.1.0/SumitPDF-Setup-1.1.0-x64.exe) | Most users (**Recommended**) | Inno Setup installer; supports non-admin per-user or system-wide install, `.pdf` file association, and *"Open with SumitPDF"* context menu. |
| **Enterprise MSI (`.msi`)** | [SumitPDF-1.1.0.msi](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/download/v1.1.0/SumitPDF-1.1.0.msi) | IT / Managed deployment | Standard Windows Installer `.msi` package. |
| **Portable Edition (`.zip`)** | [SumitPDF-Portable-1.1.0-x64.zip](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/download/v1.1.0/SumitPDF-Portable-1.1.0-x64.zip) | USB / Zero-install use | Extract and run `SumitPDF.exe`. Includes `portable.txt` so caches, OCR packs, and settings stay in `.\data\`. |
| **SHA-256 Checksums** | [SHA256SUMS.txt](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/download/v1.1.0/SHA256SUMS.txt) | Integrity verification | Official SHA-256 hashes for all release packages. |

To verify a downloaded file in PowerShell:
```powershell
Get-FileHash .\SumitPDF-Setup-1.1.0-x64.exe -Algorithm SHA256
```

---

## Features at a Glance

- **Tabbed Ribbon & 3-Pane Desktop Workstation:**
  - **Home / Tools Dashboard:** Wide visual grid of all tools + Recent Documents.
  - **Left Document Rail (`240.dp`):** Page thumbnails, TOC Bookmarks Editor, **PDF Layers (OCG)** toggle panel, and **Embedded Attachments** extractor.
  - **Center Multi-Tab Canvas:** Browser-style tabs, **2-File Side-by-Side Split View**, **Text Reflow Reader View**, **Full-Screen Presentation (`F11`)**, **Read Out Loud (TTS)**, `Ctrl + Scroll` zoom, drag-to-pan, 2-page Book Spread, Night filter, password unlock, and OS `.pdf` drag-and-drop.
  - **Contextual Right Inspector:** Inline tool options, `Find` (`Ctrl+F`) search results, Document Properties, and Settings.
- **Combine & Organize:** **Visual Thumbnail Page Grid** (multi-select, move, rotate, duplicate, insert blank/external PDF), Merge PDFs, Split by range, Burst, Page Count, Max File Size, or Bookmarks, Crop & Auto-Trim, Normalize A4, Flatten Forms/Annotations, Watermarks, 3-Zone Headers/Footers, Page Numbers, and Bates Numbering.
- **Edit, Comment, Measure & Forms:** Text overlays, Highlight, Underline, Strikethrough, Squiggly, Freehand Pencil, Eraser, Stamps & Dynamic Date Stamps, **Signature Image Vault**, Shapes (Rectangle, Oval, Arrow, Callout, Polygon, Cloud), Sticky Notes, **Calibrated Distance / Perimeter / Area Measurement**, Comment Manager (filter/sort/CSV), True Rasterized Redaction, and **AcroForm Designer** (Text, Checkbox, Radio, Dropdown, ListBox, Signature + CSV/XFDF import & export).
- **Convert & OCR:** Multi-script Searchable OCR (**Tess4J** + `tessdata_fast` + `Bidi` RTL), Export to `.html`, `.xml`, `.docx`, `.xlsx`, `.csv` (table clustering), `.epub`, `.md`, `.txt`, `.rtf`, `.png`/`.jpg`, plus **Office/HTML/Clipboard → PDF**, Photos to PDF, and Markdown/Paper Templates.
- **Protect, Optimize, Batch & Macros:** Vector-safe Target-Size Compression (`< 500 KB` to `< 5 MB`), Unused Object Purge, AES-256 Lock/Unlock with granular permissions, **X.509 `.pfx`/`.p12` Cryptographic Digital Signatures**, Full Document Sanitization, PDF/A archival & **PDF/A-1b Validation**, PDF Repair, Visual + Text Compare PDFs, QR Code Studio, **Batch Folder Wizard** (Compress, Clean, Export, Bates, OCR, Watermark, Encrypt), and **Macro Action Chains**.
- **Security & Privacy:** Optional **Windows Hello** startup lock, zero telemetry, and local-only processing.

---

## Keyboard Shortcuts

| Shortcut | Action |
| :--- | :--- |
| `Ctrl + O` | Open PDF |
| `Ctrl + S` / `Ctrl + Shift + S` | Save / Save As |
| `Ctrl + F` | Find text in PDF |
| `Ctrl + P` | Print PDF |
| `Ctrl + W` | Close active tab |
| `Ctrl + Tab` / `Ctrl + Shift + Tab` | Switch tabs |
| `Ctrl + Scroll` | Zoom in / out |
| `PageUp` / `PageDown` | Previous / Next page |
| `Delete` | Delete current page |

---

## Build from Source

### Prerequisites
- **JDK 17+** (64-bit)
- **Inno Setup 6** (`iscc`) — optional, only needed to build `SumitPDF-Setup-<Version>-x64.exe` locally.

### Commands
```powershell
# Run unit tests
.\gradlew.bat :shared:desktopTest

# Launch the desktop application
.\gradlew.bat :desktopApp:run

# Build the self-contained Windows app-image & MSI
.\gradlew.bat :desktopApp:createDistributable :desktopApp:packageMsi "-PappVersion=1.1.0"

# Package the Inno Setup installer (outputs dist\SumitPDF-Setup-1.1.0-x64.exe)
iscc /DAppVersion=1.1.0 installer\setup.iss
```

---

## Code Signing Policy
Official Windows releases of SumitPDF are built reproducibly from tagged source commits in this repository via **GitHub Actions** (`windows-latest`), never on developer workstations. We are applying for free open-source Authenticode code signing via **SignPath Foundation** (with signing requests reviewed and approved by `SUMESHNANDHA`).

Until SignPath signing is enabled, official release binaries are unsigned: verify your download against `SHA256SUMS.txt` attached to the release, and if Windows SmartScreen appears, click **More info → Run anyway**.

---

## Open-Source Dependencies & Licenses
All third-party libraries used in SumitPDF for Windows are permissively licensed:
- **Apache PDFBox** (`org.apache.pdfbox:pdfbox`) — Apache-2.0
- **Tess4J & Tesseract OCR** (`net.sourceforge.tess4j:tess4j`) — Apache-2.0
- **Kotlin & Compose Multiplatform Desktop** — Apache-2.0
- **ZXing Core** (`com.google.zxing:core`) — Apache-2.0
- **Bouncy Castle PKIX/CMS** (`org.bouncycastle:bcpkix-jdk18on`) — MIT

---

## Privacy, Developer & Support
- **Privacy Policy:** [PRIVACY.md](PRIVACY.md) — 100% offline processing, zero ads, zero tracking.
- **Developer:** Sumesh Nandha
- **Support & Feedback:** `visioncrafters.global@gmail.com`
- **Issues & Bug Reports:** [GitHub Issues](https://github.com/SUMESHNANDHA/SumitPDF-Windows/issues)
- **License:** [MIT](LICENSE) — Copyright © 2026 SUMESH NANDHA
