# 📄 Phase 12: Document Scanner

> **Phase**: 12  
> **Status**: Completed  
> **ML Kit API**: `com.google.android.gms:play-services-mlkit-document-scanner` (`16.0.0`)  
> **Package**: `android.ai.smartvisionaimlkitplayground.feature.documentscanner`  

---

## 1. What is ML Kit Document Scanner?

Google ML Kit **Document Scanner** is a turnkey, Google Play Services-backed scanning solution that provides a complete UI flow—**no custom CameraX code or camera permission needed in your app!**

- **Zero Camera Boilerplate**: Launches a Google-hosted scanner activity via `IntentSender`, which handles camera preview, auto-capture, corner adjustment, perspective de-warping, shadow/stain removal, and multi-page PDF/JPEG export.
- **Tiny APK Footprint**: Models and UI live inside Google Play Services (~200 KB client library in your APK).
- **Privacy First**: Processing happens entirely on-device inside Play Services; only the resulting `content://` URIs are returned to your app.

---

## 2. How Does It Work Internally?

```
Your App (GmsDocumentScanning.getClient(options))
        │
        ▼ getStartScanIntent(activity)
[Google Play Services Scanner Activity]
  1. Live Edge Detection (quadrilateral contour tracking)
  2. Auto-Capture on steady frame + Perspective Dewarping
  3. AI Image Enhancement (SCANNER_MODE_FULL: shadow/finger/stain removal)
  4. Multi-page Reordering & Export (JPEG pages + PDF file)
        │
        ▼ ActivityResultContracts.StartIntentSenderForResult
Your App (GmsDocumentScanningResult.fromActivityResultIntent(data))
  -> `pages: List<Page>` (JPEG `content://` URIs)
  -> `pdf: Pdf?` (PDF `content://` URI + `pageCount`)
```

---

## 3. Key Classes and Interfaces

| Class / Interface | Role |
|---|---|
| `GmsDocumentScannerOptions.Builder()` | Configures `SCANNER_MODE_FULL` / `BASE_WITH_FILTER` / `BASE`, `setPageLimit()`, `setGalleryImportAllowed()`, and `setResultFormats(RESULT_FORMAT_JPEG, RESULT_FORMAT_PDF)`. |
| `GmsDocumentScanning.getClient(options)` | Factory creating a `GmsDocumentScanner`. |
| `GmsDocumentScanner.getStartScanIntent(activity)` | Returns `Task<IntentSender>` to launch the scanner flow. |
| `GmsDocumentScanningResult.fromActivityResultIntent(intent)` | Parses `pages` (JPEG URIs) and `pdf` (URI + `pageCount`). |

---

## 4. Implementation Walkthrough

### 4.1 Domain & Data Layer (`feature/documentscanner/`)
- `ScannerModeOption` (`FULL`, `BASE_WITH_FILTER`, `BASE`), `ScannedPage`, `ScannedDocumentResult`.
- `DocumentScannerClientFactory`: Builds `GmsDocumentScannerOptions`, awaits `getStartScanIntent(activity)`, and parses `GmsDocumentScanningResult` into `ScannedDocumentResult`.

### 4.2 Presentation Layer (`feature/documentscanner/presentation/`)
- `DocumentScannerContract` & `DocumentScannerViewModel`: Manages scanner mode, page limit (`1..10`), gallery import toggle, `LaunchScannerIntent`, and PDF Open/Share effects.
- `DocumentScannerScreen`: Uses `rememberLauncherForActivityResult(ActivityResultContracts.StartIntentSenderForResult())`, renders scanned JPEG pages via Coil `AsyncImage`, and provides **Open PDF** (`Intent.ACTION_VIEW`) and **Share PDF** (`Intent.ACTION_SEND`) with `FLAG_GRANT_READ_URI_PERMISSION`.

---

## 5. Real-World Use Cases & Business Applications

1. **Expense & Invoice Management**: Scan multi-page receipts with shadow/crease removal and export directly to PDF.
2. **Banking & Insurance Claims**: Capture ID cards, checks, and policy forms cleanly without blurry corners.
3. **Healthcare & Telemedicine**: Digitize prescriptions, lab reports, and referral letters for patient portals.
4. **Legal & Real Estate**: Scan signed multi-page contracts on site and share clean PDFs immediately.
5. **Education**: Digitize handwritten notes and textbook pages into readable PDFs.

---

## 6. Performance & Production Considerations

- **No `CAMERA` Permission Needed in App**: Because the scanner UI runs inside Google Play Services, your app does not even need `CAMERA` permission strictly for this flow (though our playground declares it for Phases 1–7).
- **URI Persistence**: Returned `content://` URIs are temporary to your app's cache/session; if you need long-term storage, copy the stream via `contentResolver.openInputStream(uri)` into `context.filesDir` or upload immediately.
- **Play Services Requirement**: Requires Google Play Services on the device (not available on pure AOSP/China devices without GMS).

---

## 7. Top 10 Interview Questions & Answers

### Q1: Why does ML Kit Document Scanner use `IntentSender` instead of a composable/view or `ImageAnalysis.Analyzer`?
**Answer**:
The Document Scanner UI and heavy AI models (shadow/stain removal, perspective dewarping) are hosted inside **Google Play Services** (`com.google.android.gms`). Launching via `IntentSender` runs the scanner in Play Services' process and returns only the final cropped JPEG/PDF `content://` URIs, keeping your APK small and avoiding camera permission/lifecycle complexity.

---

### Q2: Compare `SCANNER_MODE_FULL`, `SCANNER_MODE_BASE_WITH_FILTER`, and `SCANNER_MODE_BASE`.
**Answer**:
- `FULL`: Includes ML-powered shadow removal, stain/finger cleaning, auto-crop, perspective correction, and filters.
- `BASE_WITH_FILTER`: Includes auto-crop, rotation, and color/grayscale filters (no ML cleaning).
- `BASE`: Basic manual/auto crop and rotation only.

---

### Q3: How do you export both individual page images and a combined multi-page PDF?
**Answer**:
Pass both formats to `.setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG, GmsDocumentScannerOptions.RESULT_FORMAT_PDF)`. `GmsDocumentScanningResult` then populates both `result.pages` (one JPEG URI per page) and `result.pdf` (a single combined PDF URI + `pageCount`).

---

### Q4: Why must `Intent.FLAG_GRANT_READ_URI_PERMISSION` be added when opening or sharing the returned PDF URI?
**Answer**:
The PDF URI is a scoped `content://` URI owned by Play Services / your app's FileProvider scope. External PDF viewers or share targets do not have direct filesystem access and will throw a `SecurityException` unless `FLAG_GRANT_READ_URI_PERMISSION` grants temporary read access.

---

### Q5: What is the minimum RAM requirement for ML Kit Document Scanner?
**Answer**:
Google Play Services Document Scanner requires devices with at least **1.7 GB RAM** (and Android 5.0+ / API 21+) for full ML cleaning; on lower-end or non-GMS devices, `getStartScanIntent()` fails, so apps should catch exceptions gracefully and offer a fallback (e.g., standard CameraX + `ImageCapture`).

---

### Q6: How do you combine Document Scanner (Phase 12) with Text Recognition (Phase 1)?
**Answer**:
Pass each scanned JPEG `page.imageUri` directly into `InputImage.fromFilePath(context, page.imageUri)` and feed it to `TextRecognitionProcessor`! Because Document Scanner already deskewed and removed shadows, OCR accuracy improves dramatically.

---

### Q7: How does `setGalleryImportAllowed(true)` work?
**Answer**:
It adds a gallery/photo picker button directly inside the Google Document Scanner UI, allowing users to import existing photos and apply the same perspective crop and AI shadow-removal filters.

---

### Q8: Should you store the returned `content://` URIs in a Room database for later offline viewing?
**Answer**:
No—temporary `content://` URIs from external intents may expire or be purged from cache. Copy the PDF/JPEG bytes to your app's private `filesDir` first and store the local file path.

---

### Q9: How do you handle user cancellation in `StartIntentSenderForResult`?
**Answer**:
Check `activityResult.resultCode == Activity.RESULT_OK`. If `RESULT_CANCELED`, reset state to `MlKitResult.Idle` without showing an error screen.

---

### Q10: When would you build a custom CameraX scanner instead of using `GmsDocumentScanning`?
**Answer**:
Build a custom CameraX pipeline when you need:
- Full brand UI customization (custom overlays, embedded view inside a bottom sheet).
- Support for non-GMS devices (AOSP, Huawei, Fire OS).
- Real-time barcode/OCR overlays *during* the live camera preview before capture.
