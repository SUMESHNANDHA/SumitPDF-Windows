# SumitPDF for Windows — User Manual (`v1.3.0`)

Welcome to **SumitPDF for Windows**, a fast, free, and **100% offline** PDF editor, reader, signer, OCR tool, and converter. Your documents never leave your PC.

---

## 1. Installation & First Launch

Choose the version that suits you best:
- **Windows Installer (`.exe`) — Recommended:** Installs SumitPDF for your user account (or system-wide), adds Start Menu shortcuts, and associates `.pdf` files.
- **Enterprise MSI (`.msi`):** For IT administrators and silent deployment (`msiexec /i SumitPDF-1.3.0.msi /qn`).
- **Portable ZIP (`.zip`):** No installation needed. Extract to any folder or USB drive—your settings and temporary data stay inside `.\data\`.

> **First-time Windows SmartScreen note:** If Windows shows *"Windows protected your PC"*, click **More info → Run anyway** (or verify the file against `SHA256SUMS.txt`).

---

## 2. Simple Mode vs. Advanced Mode

At the top-right of the window, you can switch between two modes anytime:
- **Simple Mode:** Shows the **8 everyday essentials** (*Merge PDFs*, *Split PDF*, *Compress PDF*, *Make Scans Searchable*, *Convert PDF*, *Edit, Sign & Redact*, *Photos to PDF*, *Password Protect*) and hides niche tools so the screen stays clutter-free.
- **Advanced Mode:** Unlocks all **25+ tools**, including Fillable Form Designer, Digital Certificate Signing, Legal Numbering (Bates), PDF/A Archiving, Compare Two PDFs, Batch Folder Processing, and Automated Workflows.

*(Tip: Even in Simple Mode, typing any keyword in the Home search bar finds all tools.)*

---

## 3. Touring the Workspace

1. **Top Ribbon & Tabs:**
   - **Home:** Open, Save As, Print, and reading/view controls (document-only buttons stay hidden until a PDF is open).
   - **Annotate & Sign:** Add text, highlights, pencil drawings, stamps, signatures, sticky notes, and true redactions (with specialized shapes, measurements, and fillable forms under **More (Beta)**).
   - **Organize:** Page Grid, Merge, Split, Delete, Crop & Resize, Lock Edits, Watermarks, Headers & Legal Numbering.
   - **Convert & OCR:** Make Scans Searchable, Export to Word/Excel/Images, Photos to PDF, Word & Clipboard to PDF, Create Blank PDF.
   - **Protect & Batch:** Compress PDF, Password Protect, Clean & Archive, Repair, Compare, Certificate Sign, QR Code, Batch Process, Workflows.
   - **Settings:** Quick access to Theme, Windows Hello Lock, Cache, Updates, Feedback, Privacy, and About.
2. **Left Navigation Pane** *(toggle with top-right icon)*:
   - **Pages:** Visual page thumbnails—click any page to jump to it.
   - **Contents:** Table of Contents (headings) for quick navigation.
   - **Bookmarks:** Your saved page bookmarks.
   - **Layers:** Show or hide PDF layers.
   - **Files:** View and save embedded file attachments.
3. **Center Multi-Tab Canvas:**
   - Open multiple PDFs in browser-style tabs.
   - Drag and drop `.pdf` files directly onto the window from File Explorer.
4. **Right Inspector Pane** *(toggle with top-right icon)*:
   - **Options:** Shows settings for the active tool (or Workspace Settings when no tool is selected).
   - **Properties:** File name, page count, file size, rotation, SHA-256 fingerprint, and Delete Page.
   - **Find:** Search for text inside the active PDF and jump straight to matches.
5. **Bottom Status Bar:**
   - **Left:** `100% Offline • Local Only` and active file size.
   - **Right:** Status messages (with **Open File** / **Show in Folder** after saving or exporting), page size badge (e.g., `A4`, `Letter`, or `W × H mm`), `Page X of Y` controls, zoom (`-`, `%`, `+`), and **Fit Width**.

---

## 4. Opening, Reading & Keyboard Shortcuts

- **Open a PDF:** Click **Open PDF (`Ctrl+O`)**, click **or Browse Folder**, or drag a PDF onto the Home screen.
- **Comfortable Reading:**
  - **Two-Page View:** Read pages side-by-side like a book.
  - **Dark Page:** Invert page colors for late-night reading.
  - **Easy Read:** Reflow dense text to fit your screen width.
  - **Read Aloud:** Have Windows read the current page out loud.
  - **Split View:** Open a second PDF side-by-side.
  - **Full Screen (`F11`):** Distraction-free presentation mode (`Esc` to exit).

| Shortcut | Action | Shortcut | Action |
| :--- | :--- | :--- | :--- |
| `Ctrl + O` | Open PDF | `Ctrl + W` | Close current tab |
| `Ctrl + S` | Save | `Ctrl + Tab` | Switch to next tab |
| `Ctrl + Shift + S` | Save As | `Ctrl + Scroll` | Smooth zoom in / out |
| `Ctrl + F` | Find text | `PageUp / PageDown` | Previous / Next page |
| `Ctrl + P` | Print | `Delete` | Delete selected annotation (or selected page) |
| `F11` | Full Screen | `Esc` | Exit Full Screen |

---

## 5. Annotating, Signing & Redacting

1. Open the **Annotate & Sign** tab on the ribbon.
2. Pick a core tool: **Hand**, **Select**, **Add Text** (click page to type; double-click to edit), **Highlight**, **Pencil**, **Stamp / Sign**, **Sticky Note**, or **True Redact**.
3. In **Advanced** mode, you also get **Underline**, **Strike**, **Eraser**, **Rectangle**, **Oval**, **Arrow**, **Comments**, plus **More (Beta)** for **Polygon (Beta)**, **Cloud (Beta)**, **Measure Distance (Beta)**, **Measure Area (Beta)**, and **Fillable Forms (Beta)**.
4. Click or drag on the page to place your markup, or press `Delete` to remove a selected annotation.
5. Click **Apply & Save** on the ribbon when ready to write your edits permanently into a PDF.

### Signatures & Redaction
- **Handwritten / Image Signature:** Open **Edit, Sign & Redact** → import or save a signature image in the Signature Vault, then click on the page to place it.
- **Digital Certificate Sign (`.pfx` / `.p12`):** In **Protect & Batch → Certificate Sign**, select your `.pfx`/`.p12` certificate and enter its password to cryptographically sign the PDF.
- **True Redact:** Unlike drawing a black rectangle, **True Redact** permanently removes the underlying text and graphics from the selected area before saving.

---

## 6. Organizing & Branding Pages

- **Page Grid:** View all pages as a grid to reorder, rotate, or delete pages visually.
- **Merge PDFs:** Queue multiple PDFs and combine them into a single file.
- **Split PDF:** Extract specific page ranges, split into single pages, split by page count, split by top-level headings, or split by max file size.
- **Crop & Resize:** Trim margins, auto-trim white space, make all pages A4 size, or **Lock Edits Permanently (Flatten)** so form fields and signatures cannot be changed.
- **Page Numbers & Watermark:** Add diagonal text watermarks, page numbers, headers/footers, or sequential **Legal Numbering (Bates)**.

---

## 7. Converting & Recognizing Text (OCR)

- **Make Scans Searchable (OCR):**
  - Turns scanned images or non-selectable PDFs into searchable PDFs 100% offline.
  - Manage language packs in the tool panel (download optional `tessdata_fast` packs or import `.traineddata` files locally).
- **Convert PDF:** Export PDFs to **Word (`.docx`)**, **Excel (`.xlsx`)**, **CSV**, **Plain Text (`.txt`)**, **Markdown (`.md`)**, **HTML**, **XML**, **EPUB**, or **Rich Text (`.rtf`)**.
- **PDF to Images:** Save every page as **PNG** or **JPG** into a folder.
- **Create PDFs:**
  - **Photos to PDF:** Turn PNG/JPG images into an A4 PDF.
  - **Word & Clipboard to PDF:** Convert `.docx`, `.xlsx`, `.pptx`, `.html`, `.csv`, `.md`, `.txt`, or your Windows clipboard into a PDF.
  - **Create Blank PDF:** Generate notes PDFs or lined/grid paper templates.

---

## 8. Compressing, Protecting & Batch Processing

- **Compress PDF:** Shrink large PDFs using plain-English presets:
  - **Balanced (Auto)** — Smart shrink with sharp text
  - **Extra Small (`< 500 KB`)** — For strict upload portals
  - **Email Friendly (`< 1 MB`)** — Best for Gmail & Outlook
  - **Standard Share (`< 2 MB`)** — Great quality & smaller size
  - **High Quality (`< 5 MB`)** — Light compression for big files
  - **Custom Target Size** — Enter any number and pick **MB** or **KB**
- **Password Protect:** Lock a PDF with 256-bit encryption (and optional Print/Copy/Modify permissions) or unlock a password-protected PDF.
- **Clean & Archive:** Strip metadata, **Remove All Hidden Data** (sanitization), convert to **Long-Term Archive (PDF/A)**, **Deep Clean File Size**, or **Repair Damaged PDF**.
- **Compare Two PDFs:** Spot text and visual differences between two PDF drafts.
- **Batch Process & Automated Workflows:** Run compression, metadata cleaning, OCR, watermarking, Bates numbering, or password protection across an entire folder at once, or chain multiple steps together in **Automated Workflows**.

---

## 9. Settings, Privacy & Support

Open the **Options** tab in the right-hand panel (with no tool active) to configure:
- **Appearance:** Switch between **Light**, **Dark**, and **AMOLED** themes.
- **Security & Behavior:**
  - **Simple Mode:** Show only essential everyday tools.
  - **Windows Hello Lock:** Optional privacy lock requiring Windows fingerprint, face, or PIN when opening SumitPDF.
  - **Ask Before Downloading OCR Packs:** Confirm before fetching language packs.
- **Maintenance & System:** **Clear Cache**, **Check for Updates** (opens GitHub Releases), and **Set as Default PDF App**.
- **Help & Legal:** **Send Feedback**, **Report an Issue**, **Privacy Policy**, **About SumitPDF**, and **Save Error Report** (exports technical diagnostics without any document names or file contents).

Need help? Email `visioncrafters.global@gmail.com` or open an issue on [GitHub](https://github.com/SUMESHNANDHA/SumitPDF-Windows/issues).
