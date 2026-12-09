# 📝 Phase 1: Text Recognition (OCR)

> **Phase**: 1  
> **Status**: Completed  
> **ML Kit APIs**: `com.google.mlkit:text-recognition` + `text-recognition-chinese` + `text-recognition-devanagari` + `text-recognition-japanese` + `text-recognition-korean`  
> **Package**: `android.ai.smartvisionaimlkitplayground.feature.textrecognition`  

---

## 1. What is ML Kit Text Recognition?

Google ML Kit **Text Recognition v2** is an on-device Optical Character Recognition (OCR) engine that extracts printed text from images and live camera video streams.

- **100% On-Device**: Runs locally using bundled TensorFlow Lite models—no internet connection or cloud API keys required, ensuring zero network latency and complete user privacy.
- **Multi-Script Support**: Supports Latin, Chinese, Devanagari (Hindi, Marathi, Sanskrit, Nepali), Japanese, and Korean scripts.
- **Hierarchical Output**: Returns structured text organized as **`Text` → `TextBlock` → `Line` → `Element` (word) → `Symbol`**, each with bounding boxes, corner points, recognized BCP-47 language codes, and confidence scores.

---

## 2. How Does It Work Internally?

ML Kit Text Recognition executes a multi-stage deep-learning pipeline in native C++ (TFLite + NNAPI/GPU delegate):

```
InputImage (YUV_420_888 / Bitmap / Uri)
        │
        ▼
[1. Text Detection (CNN / Region Proposal)]
   Locates oriented bounding boxes of text lines/regions in the image.
        │
        ▼
[2. Perspective & Orientation Normalization]
   Crops and deskews each detected text region.
        │
        ▼
[3. Sequence Recognition (CRNN + CTC / Transformer)]
   Reads character sequences for the configured script (Latin / CJK / Devanagari).
        │
        ▼
[4. Layout Grouping & Language Identification]
   Groups words (Elements) into Lines and Paragraphs (TextBlocks)
   and tags each block/line with recognizedLanguage (e.g. "en", "hi", "ja").
```

### On-Device Model Details
- **Bundled vs Unbundled**: We use the bundled artifacts (`16.0.1`), which embed the TFLite models directly in the APK so every script works offline immediately on first launch.
- **Minimum Character Size**: Characters should generally be at least `16×16` pixels (ideally `24×24` px) for reliable recognition.
- **Image Resolution**: Recommended `480×360` to `1280×720` for real-time camera frames; higher resolutions (e.g. `1920×1080`) improve small-text accuracy in still/gallery images at slightly higher latency.

---

## 3. Key Classes and Interfaces

| Class / Interface | Role |
|---|---|
| `TextRecognition.getClient(options)` | Factory creating a `TextRecognizer` instance for a specific script. |
| `TextRecognizerOptions` | Configuration for Latin script (`DEFAULT_OPTIONS`). |
| `ChineseTextRecognizerOptions`, `DevanagariTextRecognizerOptions`, `JapaneseTextRecognizerOptions`, `KoreanTextRecognizerOptions` | Script-specific option builders for CJK and Devanagari models. |
| `TextRecognizer.process(InputImage)` | Asynchronously runs OCR and returns `Task<Text>`. |
| `Text` | Root result containing `text` (full string) and `textBlocks: List<Text.TextBlock>`. |
| `Text.TextBlock` / `Text.Line` / `Text.Element` | Hierarchical nodes with `boundingBox`, `cornerPoints`, `recognizedLanguage`, and `confidence`. |

---

## 4. Implementation Walkthrough

### 4.1 Coroutine Bridge (`core/utils/TaskExtensions.kt`)
Bridges Google Play Services `Task<T>` to Kotlin `suspend` functions using `suspendCancellableCoroutine`:
```kotlin
suspend fun <T> Task<T>.awaitResult(): T
```

### 4.2 Domain Layer (`feature/textrecognition/domain/`)
- `TextScript` enum (`LATIN`, `CHINESE`, `DEVANAGARI`, `JAPANESE`, `KOREAN`)
- `RecognizedTextResult`, `RecognizedTextBlock`, `RecognizedTextLine`, `RecognizedTextElement`
- `TextRecognitionRepository` interface & `RecognizeTextUseCase`

### 4.3 Data Layer (`feature/textrecognition/data/`)
- `TextRecognitionProcessor`: Lazily creates and caches one `TextRecognizer` per `TextScript` in a `ConcurrentHashMap`, maps `Text` → `RecognizedTextResult`, and closes all native recognizers in `close()`.
- `TextRecognitionRepositoryImpl`: Executes recognition on `@DefaultDispatcher`, returning `MlKitResult.Success` or `MlKitResult.Error` while rethrowing `CancellationException`.
- `TextRecognitionModule`: Hilt `@Binds` module scoped to `ViewModelComponent`.

### 4.4 Presentation Layer (`feature/textrecognition/presentation/`)
- `TextRecognitionContract`: `TextInputMode` (`LIVE_CAMERA`, `GALLERY`), `TextRecognitionUiState`, `TextRecognitionIntent`, `TextRecognitionEffect` (`CopyToClipboard`, `ShowMessage`).
- `TextRecognitionViewModel`: Uses `AtomicBoolean(false)` (`isProcessingFrame`) to drop overlapping frames cleanly while guaranteeing `onComplete()` closes `ImageProxy`, and releases `CameraXManager` + `RecognizeTextUseCase` in `onCleared()`.
- `TextRecognitionScreen`:
  - **Live Camera**: `PermissionGate(CAMERA)` → `CameraPreviewComposable` + `ResultOverlay` drawing bounding boxes for each `RecognizedTextBlock` + Lens/Flash controls + live text bottom card.
  - **Gallery**: `rememberGalleryBitmapPicker` + `AnalysisResultCard`-style extracted text card + one-tap Copy to Clipboard.

---

## 5. Real-World Use Cases & Business Applications

1. **Expense & Receipt Digitization**: Extract merchant names, line items, dates, and totals from crumpled receipts offline before syncing structured JSON.
2. **Business Card & Contact Scanning**: Parse names, job titles, emails, and phone numbers (often paired with Phase 14 Entity Extraction) to auto-populate CRM or phone contacts.
3. **Banking & KYC Verification**: Read National IDs, Passports, or Driver's Licenses on-device without sending sensitive PII images to third-party servers.
4. **Logistics & Warehouse Operations**: Read shipping labels, serial numbers, and container IDs in low-connectivity warehouses.
5. **Parking & Toll ANPR**: Real-time license plate recognition on edge devices.
6. **Healthcare & Pharmacy**: Scan prescription labels and medication bottles to warn about drug interactions or set dosage reminders.
7. **Travel & Accessibility**: Point-and-translate street signs/menus (paired with Phase 9 On-Device Translation) or read printed text aloud via TTS for visually impaired users.

---

## 6. Performance Considerations

- **Reuse `TextRecognizer` Instances**: Creating a `TextRecognizer` loads native TFLite weights into memory. Cache instances per script instead of recreating on every frame, and call `recognizer.close()` in `ViewModel.onCleared()`.
- **Frame Throttling**: Guard `ImageAnalysis` with `AtomicBoolean` (`isProcessingFrame`) alongside `STRATEGY_KEEP_ONLY_LATEST` so slow OCR frames (~50–120 ms) never queue up or cause backpressure stalls.
- **Resolution Trade-offs**: Higher resolution improves small-font accuracy but increases inference time quadratically. `1280×720` or `720×480` is ideal for live camera OCR.

---

## 7. Top 10 Interview Questions & Answers

### Q1: What is the hierarchy of objects returned by ML Kit's `Text` result?
**Answer**:
`Text` (full recognized string) → `TextBlock` (paragraph/logical block) → `Line` (single line of text) → `Element` (word or contiguous token) → `Symbol` (individual character in v2). Each level provides `text`, `boundingBox`, `cornerPoints`, and (at line/element/symbol levels) `confidence` and `angle`.

---

### Q2: How do `TextRecognizerOptions` differ from `ChineseTextRecognizerOptions` / `DevanagariTextRecognizerOptions`?
**Answer**:
Text Recognition v2 splits models by script family to keep model size and accuracy optimal. `TextRecognizerOptions.DEFAULT_OPTIONS` handles Latin-script languages; `ChineseTextRecognizerOptions`, `DevanagariTextRecognizerOptions`, `JapaneseTextRecognizerOptions`, and `KoreanTextRecognizerOptions` load specialized character sets and language models for those scripts (each also supports basic Latin characters).

---

### Q3: Why must `TextRecognizer.close()` be called when the screen or ViewModel is destroyed?
**Answer**:
`TextRecognizer` allocates native C++ TFLite interpreter buffers and model weights outside the JVM garbage-collected heap. Failing to call `close()` in `ViewModel.onCleared()` leaks native memory until the process terminates, which can trigger `OutOfMemoryError` or Low Memory Killer (LMK) termination on lower-RAM devices.

---

### Q4: How do you prevent `CancellationException` from being swallowed inside a repository `try/catch` block?
**Answer**:
In Kotlin Coroutines, structured cancellation relies on `CancellationException` propagating up the coroutine hierarchy. Catching generic `Exception` converts cancellation into `MlKitResult.Error` and prevents the parent coroutine from cancelling cleanly. Always explicitly rethrow `CancellationException` before `catch (e: Exception)`.

---

### Q5: How does `ImageAnalysis` backpressure interact with `TextRecognizer` latency?
**Answer**:
If OCR takes 80 ms per frame (~12 FPS) while the camera produces 30 FPS, `STRATEGY_KEEP_ONLY_LATEST` holds at most one pending frame and drops intermediate frames until `imageProxy.close()` is called. Combined with an `AtomicBoolean` guard in the ViewModel, we ensure only one ML Kit `process()` task runs at a time.

---

### Q6: What is the difference between `boundingBox` and `cornerPoints` on a `TextBlock`?
**Answer**:
`boundingBox` is an axis-aligned `android.graphics.Rect` enclosing the detected text. `cornerPoints` is an `Array<Point>` of the 4 vertices of the potentially rotated/tilted quadrilateral around the text. For skewed documents or rotated signs, `cornerPoints` fits the text tighter than `boundingBox`.

---

### Q7: When would you choose ML Kit Text Recognition vs Cloud Vision API (or Gemini Multimodal)?
**Answer**:
- **ML Kit On-Device**: Zero network latency, works offline, zero per-call cost, strong privacy (PII never leaves device), ideal for live camera OCR and standard printed text.
- **Cloud Vision / Gemini**: Complex handwritten cursive documents, heavily degraded/low-contrast scans, table/key-value semantic understanding (invoices/forms), or languages not supported by on-device scripts (e.g., Arabic/Cyrillic).

---

### Q8: Why shouldn't you run `TextRecognizer.process()` with a `MutableState` `Bitmap` directly on the Main Thread?
**Answer**:
While `process()` executes inference asynchronously on ML Kit's internal worker threads, preparing the `InputImage` (or decoding/scaling a large `Bitmap` from URI) on the Main Thread can cause UI jank (`Choreographer` skipped frames). Decoding and invoking the repository on `Dispatchers.IO` / `Dispatchers.Default` keeps the UI thread at 60/120 FPS.

---

### Q9: How do you handle front-camera mirroring for OCR overlays?
**Answer**:
Front cameras display a horizontally mirrored preview in `PreviewView`, while the raw `ImageProxy` is unmirrored. `CoordinateMapper` mirrors X (`canvasWidth - mappedX`) when `frameInfo.isFrontCamera` is `true` so bounding boxes align with the mirrored preview—note that text itself would look backwards in a front camera unless physically mirrored.

---

### Q10: How can you extract structured fields (like emails, phone numbers, or dates) from raw OCR `fullText`?
**Answer**:
Instead of fragile regexes alone, you can pipe `RecognizedTextResult.fullText` directly into **ML Kit Entity Extraction** (Phase 14) on-device, which uses trained NLP models to extract dates, addresses, phone numbers, URLs, IBANs, and currency amounts across multiple languages.
