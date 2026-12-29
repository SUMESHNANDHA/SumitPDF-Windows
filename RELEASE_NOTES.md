### Highlights
- **Drag-and-Drop Page Rearranging:** Drag and drop any page card freely in **Page Grid** to reorder pages, with a horizontally scrollable toolbar and a move-down (`↓`) control in the **Page Organizer** panel.
- **Multi-File Selection for Merge & Photos:** Select multiple PDFs or images at once in **Merge PDFs** and **Photos to PDF**, with reorder (`↑`/`↓`), remove, and clear controls on the Merge queue.
- **300+ Page OCR Memory Offloading:** Improved memory handling during large **Make Scans Searchable (OCR)** runs so huge scanned documents stay off the heap.
- **Cleaner Lock/Unlock & Error Messages:** Opening **Lock / Unlock PDF** from Home no longer asks you to open a PDF first, and delete/save/print errors now show clear plain-English messages.

### Technical Notes
- **Page Grid & Safe Save (`VisualPageOrganizerView`, `DesktopWorkspaceState`, `DesktopToolsPanel`):** Added pointer drag reordering (`detectDragGestures` + layout bounds tracking), horizontal toolbar scrolling, and staged temp-file replacement when saving organized pages over an open PDF.
- **Multi-File Dialog & OCR Memory (`DesktopFileDialogs`, `DesktopOcrEngine`):** Added `pickMultipleFiles` via `FileDialog.isMultipleMode`, and enabled `MemoryUsageSetting.setupTempFileOnly()` with per-page `rendered.flush()` in the OCR loop.
- **Error & Copy Polish (`DesktopWorkspaceState`):** Routed `deletePage`, `saveCopy`, and `printActive` failures through `friendlyError` and aligned the Advanced Mode status message.
