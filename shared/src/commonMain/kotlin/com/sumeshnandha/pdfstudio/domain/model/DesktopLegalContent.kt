package com.sumeshnandha.pdfstudio.domain.model

object DesktopLegalContent {
    const val APP_NAME = "SumitPDF for Windows"
    const val DEVELOPER = "Sumesh Nandha (Vision Crafters)"
    const val SUPPORT_EMAIL = "visioncrafters.global@gmail.com"
    const val COPYRIGHT_LINE = "Copyright © 2026 SUMESH NANDHA"
    const val GITHUB_URL = "https://github.com/SUMESHNANDHA/SumitPDF-Windows"
    const val GITHUB_ISSUES_URL = "https://github.com/SUMESHNANDHA/SumitPDF-Windows/issues"

    val ABOUT_TEXT = """
        $APP_NAME (v1.3.2)
        An offline-first PDF reader, page organizer, OCR converter, and signing utility for Windows. Zero ads, zero accounts, and zero cloud uploads.

        Maintained independently as an MIT open-source project. Core reading, page organization, OCR/conversion, compression, true redaction, and signing are deterministic and mature; Polygon/Cloud shapes, measurement, and Fillable Forms are marked (Beta).

        Version: v1.3.2
        License: MIT Open Source License
        Developer: $DEVELOPER
        Support: $SUPPORT_EMAIL
        Repository: $GITHUB_URL
        $COPYRIGHT_LINE
    """.trimIndent()

    val PRIVACY_POLICY = """
        PRIVACY POLICY — SUMIT PDF (WINDOWS)

        Last Updated: December 2026
        Developer: $DEVELOPER

        1. 100% ON-DEVICE PROCESSING
        SumitPDF is built as an offline-first document workspace. All PDF viewing, merging, splitting, cropping, signing, redaction, compression, conversion, and OCR happen locally on your Windows PC. Your documents are never uploaded to any server.

        2. ZERO ANALYTICS, ZERO ADS, ZERO TRACKING
        SumitPDF contains no advertising SDKs, no crash-reporting trackers, and no user behavior analytics. No account or sign-in is required.

        3. LOCAL STORAGE & FILE ACCESS
        The app accesses only the files and folders you explicitly open, drop onto the window, or select via Windows file dialogs. Recent file references, bookmarks, preferences, and temporary thumbnail caches (automatically capped at 250 MB) are stored locally in %LOCALAPPDATA%\SumitPDF (or .\data\ in Portable Mode).

        4. OPTIONAL NETWORK REQUESTS
        Network access occurs strictly when you explicitly trigger:
        • Optional Tesseract OCR language pack downloads (tessdata_fast) from GitHub. You can alternatively import .traineddata files completely offline.
        • Optional "Check for Updates" querying GitHub Releases and opening the release page in your browser.

        5. ERROR REPORTS
        If you click "Save Error Report", a local non-PII technical log (app version, OS, JVM memory, and technical status—never your document names, file contents, Windows username, or PC name) is saved for you to review before sharing with support.

        6. CONTACT
        Questions or feedback? Email $SUPPORT_EMAIL
    """.trimIndent()

    val TERMS_AND_CONDITIONS = """
        TERMS & CONDITIONS — SUMIT PDF (WINDOWS)

        Last Updated: December 2026
        Developer: $DEVELOPER
        License: MIT Open Source License

        1. ACCEPTANCE & LICENSE
        SumitPDF for Windows is open-source software licensed under the MIT License. By using SumitPDF, you agree to these terms.

        2. OFFLINE USE & FILE BACKUPS
        Editing operations such as merging, splitting, reorganizing pages, compressing, flattening, redacting, and stripping metadata modify or generate PDF files. Always keep a backup copy of original documents before making changes. If you lock a PDF with a password and forget it, the password cannot be recovered through the app or developer.

        3. REDACTION & SIGNATURES DISCLAIMER
        • Redaction & Metadata: Review exported files carefully before sharing confidential, legal, or sensitive information to confirm that intended redactions and metadata removals meet your needs.
        • Signatures & Stamps: Visual signatures, ink strokes, and stamps added in the app do not constitute certified digital identity services or legal advice.

        4. NO WARRANTY & LIMITATION OF LIABILITY
        SumitPDF is provided "AS IS" without warranties of any kind. To the fullest extent permitted by law, the developer is not liable for any damages or file loss arising from use of the app.

        5. CONTACT
        Support & Feedback: $SUPPORT_EMAIL
    """.trimIndent()

    val OPEN_SOURCE_LICENSES = """
        OPEN-SOURCE LICENSES — SUMIT PDF (WINDOWS)

        • Apache PDFBox (org.apache.pdfbox:pdfbox)
          Licensed under the Apache License, Version 2.0.

        • Tess4J (net.sourceforge.tess4j:tess4j) & Tesseract OCR
          Licensed under the Apache License, Version 2.0.

        • Kotlin & Compose Multiplatform Desktop
          Licensed under the Apache License, Version 2.0.

        • ZXing Core (com.google.zxing:core)
          Licensed under the Apache License, Version 2.0.

        • Bouncy Castle PKIX/CMS (org.bouncycastle:bcpkix-jdk18on)
          Licensed under the MIT License.
    """.trimIndent()
}
