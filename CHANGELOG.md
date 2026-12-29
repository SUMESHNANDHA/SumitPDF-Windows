# Changelog

All notable changes to **SumitPDF for Windows** are documented in this file.

## [1.3.3] - 2026-12-29

### Highlights
- **Drag-and-Drop Page Rearranging:** Drag and drop any page card freely in **Page Grid** to reorder pages, with a horizontally scrollable toolbar and a move-down (`↓`) control in the **Page Organizer** panel.
- **Multi-File Selection for Merge & Photos:** Select multiple PDFs or images at once in **Merge PDFs** and **Photos to PDF**, with reorder (`↑`/`↓`), remove, and clear controls on the Merge queue.
- **300+ Page OCR Memory Offloading:** Improved memory handling during large **Make Scans Searchable (OCR)** runs so huge scanned documents stay off the heap.
- **Cleaner Lock/Unlock & Error Messages:** Opening **Lock / Unlock PDF** from Home no longer asks you to open a PDF first, and delete/save/print errors now show clear plain-English messages.

### Technical Notes
- **Page Grid & Safe Save (`VisualPageOrganizerView`, `DesktopWorkspaceState`, `DesktopToolsPanel`):** Added pointer drag reordering (`detectDragGestures` + layout bounds tracking), horizontal toolbar scrolling, and staged temp-file replacement when saving organized pages over an open PDF.
- **Multi-File Dialog & OCR Memory (`DesktopFileDialogs`, `DesktopOcrEngine`):** Added `pickMultipleFiles` via `FileDialog.isMultipleMode`, and enabled `MemoryUsageSetting.setupTempFileOnly()` with per-page `rendered.flush()` in the OCR loop.
- **Error & Copy Polish (`DesktopWorkspaceState`):** Routed `deletePage`, `saveCopy`, and `printActive` failures through `friendlyError` and aligned the Advanced Mode status message.

## [1.3.2] - 2026-12-14

### Highlights
- **Focused `Annotate & Sign` Workspace:** Renamed `Comment & Edit` to **Annotate & Sign**, streamlined the default ribbon to the 8 everyday tools, and grouped **Polygon**, **Cloud**, **Measure Distance**, **Measure Area**, and **Fillable Forms** under **More (Beta)**.
- **Fixed Annotations, Redaction & Text Boxes:** Added arrowheads to **Arrow** shapes, fixed **Oval** drag previews, made **True Redact** previews translucent so text stays readable before saving, added click-to-type/double-click editing for text boxes and **Sticky Notes**, and prioritized annotation deletion on `Delete`.
- **Instant File Dialogs & Faster Rendering:** Replaced slow PowerShell file pickers with instant native Windows dialogs, added a 180 MB progressive page cache with debounced zoom re-rendering, and sped up **Comments** with in-memory reads and pending-note support.
- **Lock / Unlock PDF & UI Polish:** Added a dedicated **Remove Password** mode with a file picker for locked PDFs/statements, fixed Dark Mode heading contrast, widened the left tab rail so **Files** isn't clipped, and updated **All Settings** to a gear icon.

### Technical Notes
- **Rendering & Caching (`PdfBoxDesktopSession`, `DesktopWorkspaceState`, `DesktopComponents`):** Added a per-document serialized `renderDispatcher`, two-tier progressive rendering (`72` DPI preview → crisp target DPI with `±1` neighbor pre-warming), a `180 MB` byte-bounded `LruPageBitmapCache`, deferred `graphicsLayer` zoom scaling with `180 ms` re-render debounce, and G1GC JVM tuning.
- **Native Dialogs & Safe Save (`DesktopFileDialogs`, `DesktopWorkspaceState`):** Replaced `powershell.exe` subprocesses with native `java.awt.FileDialog` and an `AtomicBoolean` single-flight guard, and added staged atomic replacement when saving markups/redactions over an open PDF.
- **Ribbon, Comments & Positioning:** Scoped `Annotate & Sign` + `More (Beta)` in the ribbon, unified pending + saved annotations in the **Comments** panel, and aligned `README.md`, `USER_MANUAL.md`, and the in-app **About** dialog around deterministic local PDFBox/OCR workflows.

## [1.3.1] - 2026-12-14

### Highlights
- **Dedicated Hand Tool:** Added an explicit **Hand** tool next to **Select** on the ribbon so dragging only pans the page when **Hand** is active—never while selecting text, highlighting, drawing shapes, or redacting.
- **Drag-to-Draw Redactions, Highlights & Shapes:** Click and drag directly on any page to size **True Redact** boxes, **Highlights**, **Underlines**, **Strikethroughs**, **Rectangles**, **Ovals**, **Arrows**, and **Clouds** cleanly.
- **Live Stamp & Text Preview + Undo (`Ctrl+Z`):** Stamp labels and text overlays render visibly inside their preview boxes on the page, with 1-click **Undo (`Ctrl+Z`)** and **Clear** controls.
- **Windows 11 Tool Controls:** Replaced oversized pill buttons and wrapped labels in tool panels with single-line segmented controls and crisp `6.dp` Windows 11 buttons, and scoped Image Lab exports to native **PNG** and **JPG**.

### Technical Notes
- **Canvas Interaction & Rendering:** Scoped outer-canvas panning strictly to the **Hand** tool, added drag-to-size preview geometry for box/line markups and redactions, added double-tap polygon completion, added a pending edit undo stack (`Ctrl+Z`), and clipped the center PDF canvas bounds.
- **Fluent UI Controls:** Standardized tool panel buttons and segmented selectors on Windows 11 Fluent geometry and replaced the duplicate markup list with a contextual active-tool header.

## [1.3.0] - 2026-12-13

### Highlights
- **Select & Act on Text Anywhere:** Drag across text on any PDF page to pop up a quick toolbar with **Copy**, **Highlight**, **Underline**, and **Find**.
- **Smarter Office & Clipboard Conversion:** Automatically picks Landscape for spreadsheets and presentations (and Portrait for documents) with a manual override, and warns upfront if a file is encrypted or protected.
- **More Paper Templates & QR Codes:** Added **Cornell Notes** and **Music Staff** templates with selectable paper tint and line spacing, plus **Wi-Fi** and **Contact vCard** builders in **QR Code Studio**.
- **Built-In Image Resizer & Converter:** Resize, compress, and convert batches of images right inside **Photos to PDF**.
- **Cleaner Light & Dark Themes:** Streamlined to two crisp themes (**Light** and **Dark**) with a 1-click toggle in the top bar.
- **Scanned-PDF Helper & Dynamic Stamps:** Automatically detects scanned PDFs in **Convert PDF** with a 1-click **Run Searchable OCR First** button, and adds 1-tap dated stamps (`APPROVED`, `CONFIDENTIAL`, `DRAFT`, `PAID`, `DATE`).
- **Faster, More Reliable Merging:** Improved memory handling for large PDFs and empty-file protection so merges never fail unexpectedly.

### Technical Notes
- **Compose Desktop UI:** Improved active-tab state reactivity across the ribbon and status bar, added region-based PDF text extraction for drag selection, clamped floating selection toolbars, and enabled horizontal scrolling on the left navigation tabs.
- **Theme & Engine Hardening:** Unified the theme system to **Light** and **Dark** (mapping legacy theme preferences cleanly), added early DRM/encryption detection for Office inputs, added batch image conversion, and configured mixed memory buffering with 0-byte guards for PDF merging.

## [1.0.0] - 2026-12-12

### Highlights
- **Initial Public Release:** Launched **SumitPDF for Windows** under the MIT License with 100% offline PDF viewing, page organization, compression, offline Tesseract OCR, Word/Excel/image conversion, digital certificate signing, true content-stream redaction, and automated batch workflows.

### Technical Notes
- **Desktop Architecture & Packaging:** Built on Kotlin Multiplatform and Compose Multiplatform Desktop (JVM 17+) using Apache PDFBox and Tess4J, with automated GitHub Actions builds producing the Inno Setup `.exe`, `.msi`, portable `.zip`, and `SHA256SUMS.txt`.
