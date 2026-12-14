## SumitPDF for Windows v1.3.0

### Highlights
- **Select & Act on Text Anywhere:** Drag across text on any PDF page to pop up a quick toolbar with **Copy**, **Highlight**, **Underline**, and **Find**.
- **Smarter Office & Clipboard Conversion:** Automatically picks Landscape for spreadsheets and presentations (and Portrait for documents) with a manual override, and warns you upfront if a file is encrypted or protected.
- **More Paper Templates & QR Codes:** Added **Cornell Notes** and **Music Staff** templates with selectable paper tint (White or Warm Cream) and line spacing, plus **Wi-Fi** and **Contact vCard** builders in **QR Code Studio**.
- **Built-In Image Resizer & Converter:** Resize, compress, and convert batches of images (`PNG`, `JPG`, `WEBP`) right inside **Photos to PDF**.
- **Cleaner Light & Dark Themes:** Streamlined to two crisp themes (**Light** and **Dark**) with a 1-click toggle in the top bar.
- **Scanned-PDF Helper & Dynamic Stamps:** Automatically detects scanned PDFs in **Convert PDF** with a 1-click **Run Searchable OCR First** button, and adds 1-tap dated stamps (`APPROVED`, `CONFIDENTIAL`, `DRAFT`, `PAID`, `DATE`).
- **Faster, More Reliable Merging:** Improved handling for large PDFs and empty-file protection so merges never fail unexpectedly.

### Technical Notes
- **Compose Desktop UI & Reactivity:** Converted `DesktopWorkspaceState.activeTabUri` from a `StateFlow.value` getter into a Compose `mutableStateOf<String?>` so `DesktopRibbonBar` and `BottomStatusBar` recompose reliably under Strong Skipping Mode; added `TextSelectionState` + `PDFTextStripperByArea` region extraction (`PdfBoxDesktopSession.extractTextInNormalizedRect`), fixed floating selection bar right-edge clamping, and switched `LeftDocumentRail` tabs to single-line `horizontalScroll`.
- **Theme & Preferences:** Simplified `AppThemeMode` to `LIGHT` and `DARK` (unified `#000000` / `#0A0B0E` / `#2DD4BF` palette) with backward-compatible mapping of legacy `AMOLED_BLACK` preferences in `DesktopPreferences`.
- **PDF / Office / Image Engines:** Added `DesktopDocToPdfConverter.isEncryptedOrDrmProtected` (OLE2 `EncryptedPackage` / `EncryptionInfo` check) and `landscapeOverride`; added `DesktopPdfManipulator.batchConvertImages`; hardened `mergePdfs` with `MemoryUsageSetting.setupMixed(64 MB)` + 0-byte file validation and excluded the newly mirrored file from `DesktopIndexedCache.trimIndexedCacheIfNeeded`.
- **Verification:** Added Phase 2 and merge-guard tests in `DesktopEndToEndAuditTest` (`:shared:desktopTest` and `:desktopApp:desktopTest` passing).
