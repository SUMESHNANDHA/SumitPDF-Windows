# Privacy Policy — SumitPDF for Windows

**Last Updated:** December 2026  
**Developer:** Sumesh Nandha  
**Support Email:** `visioncrafters.global@gmail.com`

SumitPDF is built on a **100% offline-first, zero-tracking** architecture.

## 1. Local Document Processing
- All PDF viewing, merging, splitting, cropping, signing, redaction, encryption, compression, conversion, OCR, and comparison run **exclusively on your local Windows device**.
- Your documents, form data, passwords, and signatures are **never** uploaded to any cloud server.
- Local document caches (`%LOCALAPPDATA%\SumitPDF\indexed_docs\`, capped at 250 MB LRU) and preferences (`prefs.properties`) stay strictly on your machine.

## 2. Zero Telemetry & Zero Ads
- SumitPDF contains **no** analytics SDKs, crash-reporting telemetry, advertising networks, or background daemons.

## 3. User-Initiated Network Requests
Network access occurs **only** when you explicitly trigger one of these two optional actions:
1. **OCR Language Pack Download:** Clicking **Get** in *Searchable OCR* downloads the selected `.traineddata` model over HTTPS from `https://github.com/tesseract-ocr/tessdata_fast/raw/main/{code}.traineddata`. You can also import `.traineddata` files offline from disk.
2. **Check for Updates:** Clicking **Check for Updates** in *Settings* queries `https://api.github.com/repos/SUMESHNANDHA/SumitPDF-Windows/releases/latest` over HTTPS and opens the official GitHub Release page in your browser. Nothing is silently downloaded or executed.
