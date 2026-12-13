<div align="center">
  <img src="docs/assets/sumitpdf-banner.svg" alt="SumitPDF for Windows" style="max-width: 100%; height: auto;" width="880" />
  <br /><br />

  [![Latest Release](https://img.shields.io/github/v/release/SUMESHNANDHA/SumitPDF-Windows?style=for-the-badge&color=0D9488)](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/latest)
  [![License: MIT](https://img.shields.io/badge/License-MIT-1E293B?style=for-the-badge)](LICENSE)
  [![Platform](https://img.shields.io/badge/Windows-10%20%7C%2011%20(x64)-0078D4?style=for-the-badge&logo=windows)](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases)
  [![Offline](https://img.shields.io/badge/Offline-Local%20Processing-059669?style=for-the-badge)](PRIVACY.md)

  <p>
    <strong>Keep your sensitive PDFs off random websites.</strong><br />
    Every PDF tool you need—compress, merge, edit, sign, redact, OCR, and convert—in one native Windows app with no file limits, no upload queues, and zero cloud uploads.
  </p>

  <p>
    <a href="#download--install-v130"><strong>Download</strong></a> •
    <a href="#what-you-can-do">Features</a> •
    <a href="#keyboard-shortcuts">Shortcuts</a> •
    <a href="PRIVACY.md">Privacy</a> •
    <a href="#technical-stack--build-from-source">Build from Source</a>
  </p>
</div>

---

## Screenshots

| Light Mode (Warm Archival Stone) | Dark Mode |
| :---: | :---: |
| <img src="docs/assets/workstation-light.jpg" alt="SumitPDF Light Mode" style="max-width: 100%; height: auto;" /> | <img src="docs/assets/workstation-dark.jpg" alt="SumitPDF Dark Mode" style="max-width: 100%; height: auto;" /> |

<details>
<summary>View AMOLED Black Mode</summary>
<br />
<img src="docs/assets/workstation-amoled.jpg" alt="SumitPDF AMOLED Black Mode" style="max-width: 100%; height: auto;" />
</details>

## About SumitPDF

**SumitPDF for Windows** gives you every everyday and professional PDF tool in one clean, fast desktop app—without paywalls, account logins, or sending your private files to any server.

Whether you need to read a long report in dark mode, sign a contract, turn a scanned PDF into searchable text, merge invoices, black out sensitive information, or shrink a large PDF for email, everything runs **locally on your computer**.

---

## What You Can Do

- **Read & View Comfortably:** Open multiple PDFs in browser-style tabs, compare two files side-by-side (**Split View**), switch to **Two-Page View**, **Dark Page**, **Easy Read**, or **Full Screen (`F11`)**, and even have documents **Read Aloud**.
- **Edit, Mark Up & Measure:** Highlight text, add sticky notes, draw shapes and arrows, insert images, add watermarks or headers/footers, and measure distances or areas on drawings.
- **Organize Pages:** Reorder pages by dragging thumbnails, rotate, crop margins, make mixed pages uniform A4 size, merge multiple PDFs/images, or split a PDF into separate files.
- **Recognize Text (OCR) & Convert:** Turn scanned documents into searchable PDFs offline, export PDFs to **Word (`.docx`)**, **Excel (`.xlsx`)**, images, plain text, HTML, and **Long-Term Archive (PDF/A)**, or convert photos and Office files into PDFs.
- **Sign, Fill Forms & Protect:** Create and fill interactive forms (**Fillable Forms**), place handwritten or image signatures, sign with a `.pfx`/`.p12` digital certificate, **Password Protect** files with 256-bit encryption, permanently **True Redact** sensitive text, and **Clean & Archive** (**Remove All Hidden Data**).
- **Compress & Batch Process:** Use **Compress PDF** to shrink large files to email-friendly targets (`< 1 MB`, `< 2 MB`, or custom `MB`/`KB`), apply **Legal Numbering (Bates)**, and run **Automated Workflows** across entire folders of PDFs.

---

## Download & Install (`v1.3.0`)

Choose the package that fits your workflow from the **[Latest GitHub Release](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/latest)**:

| Package | Best For | Direct Download |
| :--- | :--- | :--- |
| **Windows Installer (`.exe`) — Recommended** | Standard per-user or system-wide install with Start Menu shortcuts & `.pdf` file association | [Download `SumitPDF-Setup-1.3.0-x64.exe`](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/download/v1.3.0/SumitPDF-Setup-1.3.0-x64.exe) |
| **Enterprise MSI (`.msi`)** | IT deployment, Group Policy, and silent installs (`msiexec /i ... /qn`) | [Download `SumitPDF-1.3.0.msi`](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/download/v1.3.0/SumitPDF-1.3.0.msi) |
| **Portable ZIP (`.zip`)** | USB drives or no-install use — keeps all settings & data inside `.\data\` | [Download `SumitPDF-Portable-1.3.0-x64.zip`](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/download/v1.3.0/SumitPDF-Portable-1.3.0-x64.zip) |
| **Checksums** | Verify file integrity after downloading | [View `SHA256SUMS.txt`](https://github.com/SUMESHNANDHA/SumitPDF-Windows/releases/download/v1.3.0/SHA256SUMS.txt) |

> **First-time install note:** Because SumitPDF is a newly released open-source app awaiting code-signing approval, Windows SmartScreen may show *"Windows protected your PC"*. Click **More info → Run anyway** to install, or verify your download with `SHA256SUMS.txt`.

> **System Requirements:** Windows 10 or Windows 11 (`x64`). Java and Tesseract OCR are bundled—no extra runtime downloads required.

---

## Keyboard Shortcuts

| Shortcut | Action | Shortcut | Action |
| :--- | :--- | :--- | :--- |
| `Ctrl + O` | Open PDF | `Ctrl + W` | Close current tab |
| `Ctrl + S` | Save | `Ctrl + Tab` | Switch to next tab |
| `Ctrl + Shift + S` | Save As | `Ctrl + Scroll` | Smooth zoom in / out |
| `Ctrl + F` | Find text | `F11` | Full-screen presentation mode |
| `Ctrl + P` | Print | `Delete` | Remove selected page |

---

## Technical Stack & Build from Source

SumitPDF is built with **Kotlin Multiplatform** and **Compose Multiplatform Desktop (JVM 17+)** inside a unified monorepo (`:shared` + `:desktopApp`), sharing business logic with the Android app.

### Prerequisites
- **JDK 17+** (Temurin / OpenJDK `x64`)
- **Inno Setup 6** (`iscc`) *(optional, only needed to build the `.exe` installer)*

### Build & Test Commands
```powershell
# Run shared & desktop unit tests
.\gradlew.bat :shared:desktopTest :desktopApp:desktopTest

# Launch the desktop app locally
.\gradlew.bat :desktopApp:run

# Build the self-contained Windows app image & .msi installer
.\gradlew.bat :desktopApp:createDistributable :desktopApp:packageMsi "-PappVersion=1.3.0"

# Package the Inno Setup .exe installer (outputs dist\SumitPDF-Setup-1.3.0-x64.exe)
iscc /DAppVersion=1.3.0 installer\setup.iss
```

---

## Code Signing Policy

Free code signing provided by [SignPath.io](https://signpath.io/), certificate by [SignPath Foundation](https://signpath.org/).

### Project Roles
* **Committers and reviewers:** [Sumesh Nandha (`@SUMESHNANDHA`)](https://github.com/SUMESHNANDHA)
* **Approvers:** [Sumesh Nandha (`@SUMESHNANDHA`)](https://github.com/SUMESHNANDHA)

Release binaries are built exclusively via GitHub Actions from tagged commits in this repository. Only approved release workflows can submit artifacts for signing.

> *Note:* Until SignPath signing is enabled on the release workflow, official binaries are unsigned—verify `SHA256SUMS.txt` (`Get-FileHash <file> -Algorithm SHA256`) and click **More info → Run anyway** if Windows SmartScreen appears.

---

## Open-Source Dependencies & Licenses

SumitPDF for Windows is released under the **[MIT License](LICENSE)**. All bundled libraries use permissive open-source licenses (Apache-2.0, MIT, BSD-3-Clause) with zero GPL/AGPL dependencies. See [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for full details and attribution notices.

> **Trademark Notice:** The MIT License covers the source code only and does not grant permission to use the **SumitPDF** name, **Vision Crafters** brand, or official app icons/logos on modified forks or commercial redistributions without prior written permission.

---

## Privacy, Security & Support

- **User Manual:** Step-by-step guide for every tool and shortcut — read [USER_MANUAL.md](USER_MANUAL.md).
- **Privacy:** 100% offline processing with zero analytics, zero ads, and zero document uploads. Read [PRIVACY.md](PRIVACY.md).
- **Security:** Report security issues or malformed-PDF parser bugs privately via [SECURITY.md](SECURITY.md).
- **Contributing:** PRs and bug reports are welcome—see [CONTRIBUTING.md](CONTRIBUTING.md).
- **Developer:** Sumesh Nandha (`Vision Crafters`) · `visioncrafters.global@gmail.com`
