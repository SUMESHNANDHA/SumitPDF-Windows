## SumitPDF for Windows v1.3.1

### Highlights
- **Dedicated Hand Tool (No Accidental Page Sliding):** Added an explicit **Hand** tool next to **Select** on the ribbon so dragging only pans the page when **Hand** is active—never while selecting text, highlighting, drawing shapes, or redacting.
- **Drag-to-Draw Redactions, Highlights & Shapes:** Click and drag directly on any page to size **True Redact** boxes, **Highlights**, **Underlines**, **Strikethroughs**, **Rectangles**, **Ovals**, **Arrows**, and **Clouds** cleanly.
- **Live Stamp & Text Preview + Undo (`Ctrl+Z`):** Stamp labels (like `APPROVED — 2026-12-14`) and text overlays now render visibly inside their preview boxes on the page, with 1-click **Undo (`Ctrl+Z`)** and **Clear** controls.
- **Crisp Windows 11 Tool Controls:** Replaced oversized pill buttons and wrapped labels in tool panels with clean, single-line segmented controls and `6.dp` Windows 11 buttons, and removed unsupported `WEBP` export from Image Lab (`PNG` and `JPG` work 100% natively).

### Technical Notes
- **Canvas Interaction & Rendering (`DesktopComponents.kt`, `DesktopWorkspaceState.kt`):** Added `CanvasOverlayMode.HAND`, scoped outer canvas `detectDragGestures` strictly to `HAND`, added `addDragOverlayBox` with live drag previews for box/line markups and redactions, added double-tap completion for polygons/area measurements, added `pendingUndoStack` (`undoLastPendingEdit` / `clearPendingEdits` + `Ctrl+Z` in `Main.kt`), rendered `TextStamp` and `PdfTextEditItem` text via `TextMeasurer.drawText`, added `.clipToBounds()` on `CenterPdfCanvas`, and tightened `LeftDocumentRail` tab padding so all 5 tabs fit.
- **Fluent Controls (`DesktopToolsPanel.kt`):** Replaced Material 3 pill `Button`/`OutlinedButton` defaults with `6.dp` Fluent wrappers and `FluentSegmentedRow` (`maxLines = 1, softWrap = false`), replaced the duplicate 13-button list in `Edit, Sign & Redact` with a contextual Active Tool + Undo/Clear header, and removed `WEBP` from Image Lab UI.
