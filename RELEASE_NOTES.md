### Highlights
- **Multiple Pages per Sheet (N-up PDF):** Arrange 2, 4, 6, 9, or a custom grid of pages onto a single A4 portrait or landscape sheet from **Crop & Resize**.
- **Stitch Pages into One Image:** Export all pages of a PDF together into a single PNG or JPG sheet (1–4 columns) from **PDF to Images**.
- **Batch Remove Password:** Unlock an entire folder of password-protected PDFs at once in **Batch Process**.
- **Windows Right-Click & Recent-File Quick Actions:** Added a cascading `SumitPDF` context menu for `.pdf` files in File Explorer (`Open`, `Compress PDF`, `Remove Password / Unlock`, `Make Searchable (OCR)`, `Merge PDFs`) and quick `Compress`, `Unlock`, and `OCR` buttons on Recent File cards.
- **Safer Caching, Shortcuts & Redaction:** Stopped duplicating opened PDFs into the app cache and stopped writing Read Aloud text to temp files; added optional metadata removal on **True Redact** with sharper `200 DPI` crop/rotation handling; made `Ctrl+S` save pending edits and added a page-delete confirmation dialog.
- **Improved Compression, Compare & Text Overlays:** Skipped transparent/tiny images during compression, switched PDF text comparison to line-by-line diffing, added PDF/A-1b tagging, restored text edit colors, and added system Unicode font fallback for non-ASCII text.
- **Workspace Persistence:** Remembers window size and recent files across launches and displays a `• ` dot on the active tab when edits are pending.

### Technical Notes
- **Privacy & Storage (`PdfBoxDesktopSession`, `DesktopTtsPlayer`, `DesktopIndexedCache`):** Replaced full PDF cache mirroring with SHA-256 hashing of the source file, piped Read Aloud text over `stdin`, and removed unused thumbnail cache directories.
- **Engine Quality & New Tools (`DesktopPdfManipulator`, `DesktopCompressionAndCompare`, `DesktopHighDemandEngine`, `DesktopPdfExporter`):** Added `setupTempFileOnly()` offloading and bitmap `.flush()`, crop/rotation-aware `200 DPI` redaction with optional metadata stripping, PDF/A-1b XMP tags, Unicode TTF loading with BiDi reordering, line-by-line diffing, N-up PDF imposition, single-sheet image stitching, and batch unlocking.
- **Desktop Integration & UX (`Main`, `DesktopWorkspaceState`, `DesktopToolsPanel`, `HomeToolsDashboard`, `installer/setup.iss`):** Added `--tool=` CLI routing with a cascading Explorer submenu, persisted window dimensions and recent files in preferences, moved editing shortcuts off `onPreviewKeyEvent` so text fields consume keys safely, and wired all new controls and unsaved tab indicators.
