# ✂️ Phase 15: Subject Segmentation

> **Phase**: 15  
> **Status**: Completed  
> **ML Kit API**: `com.google.android.gms:play-services-mlkit-subject-segmentation` (`16.0.0-beta1`)  
> **Package**: `android.ai.smartvisionaimlkitplayground.feature.subjectsegmentation`  

---

## 1. What is ML Kit Subject Segmentation?

Google ML Kit **Subject Segmentation** is a Google Play Services-backed on-device vision API that segments **multiple distinct foreground subjects** (people, pets, products, vehicles, objects) from the background in a static image.

- **Beyond Selfie Segmentation (Phase 7)**: While Selfie Segmentation segments only *people* (primarily in live streams), Subject Segmentation segments **any salient foreground subject** and can isolate **each subject individually** (`subjects: List<Subject>`) alongside a combined `foregroundBitmap`.
- **Unbundled via Play Services**: Keeps APK size tiny (~200 KB); the segmentation model is downloaded and managed by Google Play Services.

---

## 2. How Does It Work Internally?

```
InputImage (Bitmap / Photo / Captured Frame)
        │
        ▼
[1. Saliency & Instance Proposal Network]
   Identifies all salient foreground entities (people, pets, products)
   separately from background clutter.
        │
        ▼
[2. Per-Subject Alpha Matting & Refinement]
   Computes smooth per-pixel foreground confidence masks (`0.0f..1.0f`)
   for each individual subject and for the combined foreground.
        │
        ▼
[3. Cutout Compositing (`enableForegroundBitmap`, `enableSubjectBitmap`)]
   - `result.foregroundBitmap`: Full-image ARGB cutout with transparent background.
   - `result.subjects`: List of `Subject(startX, startY, width, height, bitmap)`.
```

---

## 3. Key Classes and Interfaces

| Class / Interface | Role |
|---|---|
| `SubjectSegmenterOptions.Builder()` | Configures `enableForegroundBitmap()`, `enableForegroundConfidenceMask()`, and `enableMultipleSubjects(...)`. |
| `SubjectSegmenterOptions.SubjectResultOptions` | Configures per-subject outputs (`enableSubjectBitmap()`, `enableConfidenceMask()`). |
| `SubjectSegmentation.getClient(options)` | Factory creating a `SubjectSegmenter`. |
| `SubjectSegmenter.process(InputImage)` | Returns `Task<SubjectSegmentationResult>`. |
| `Subject` | Exposes `startX`, `startY`, `width`, `height`, `bitmap` (cropped cutout), and `confidenceMask`. |

---

## 4. Implementation Walkthrough

### 4.1 Domain & Data Layer (`feature/subjectsegmentation/`)
- `SegmentedSubject(index, startX, startY, width, height, cutoutBitmap)` & `SubjectSegmentationResult(foregroundCutout, subjects)`.
- `SubjectSegmentationProcessor`: Enables both `enableForegroundBitmap()` and `enableMultipleSubjects(enableSubjectBitmap())`, returning both the combined cutout and every individual subject cutout.
- `SubjectSegmentationRepositoryImpl` (`@DefaultDispatcher`) & `SubjectSegmentationModule` (`@ViewModelScoped`).

### 4.2 Presentation Layer (`feature/subjectsegmentation/presentation/`)
- `SubjectSegmentationContract` & `SubjectSegmentationViewModel`: Supports both **Gallery** (`rememberGalleryBitmapPicker`) and **Capture Photo** (`CameraPreviewComposable` + `ImageCaptureHelper.captureBitmap`) modes, plus tapping individual subjects to isolate them.
- `SubjectSegmentationScreen`: Displays transparent-background cutouts over a dark slate backdrop and renders a horizontal strip of individual `Subject #1..N` cutout cards.

---

## 5. Real-World Use Cases & Business Applications

1. **E-Commerce & Marketplace Listings**: Automatically remove messy room backgrounds from seller product photos and place items on clean white/studio backdrops.
2. **Sticker & Meme Creators**: Long-press or tap any person, pet, or object in a photo to lift it as a transparent PNG sticker (just like Google Photos / iOS Visual Look Up).
3. **Photo Editing & Collage Apps**: Move, resize, or apply filters independently to `Subject #1` vs `Subject #2`.
4. **Virtual Staging & Interior Design**: Isolate furniture items cleanly for room previews.

---

## 6. Performance Considerations

- **Enable Only Needed Outputs**: `enableForegroundBitmap()` and `enableSubjectBitmap()` allocate ARGB `Bitmap`s for every subject. If you only need masks for a custom shader, use `enableForegroundConfidenceMask()` instead.
- **Downscale Very Large Photos**: `BitmapUtils.uriToBitmap(..., maxDimension = 1920)` prevents excessive memory usage when Play Services generates multiple subject bitmaps.
- **Close Segmenter**: Call `segmenter.close()` in `ViewModel.onCleared()`.

---

## 7. Top 10 Interview Questions & Answers

### Q1: Compare Selfie Segmentation (Phase 7) vs Subject Segmentation (Phase 15).
**Answer**:
- **Selfie Segmentation**: Optimized for real-time 30 FPS video (`STREAM_MODE`), segments **people only** into a single foreground/background mask, bundled in APK.
- **Subject Segmentation**: Designed for **still images**, segments **any salient objects** (people, pets, products), returns **per-subject bounding boxes + individual cutouts**, delivered via Google Play Services.

---

### Q2: Why does `SubjectSegmentation` not have a `STREAM_MODE`?
**Answer**:
Instance-level multi-subject saliency + alpha matting is significantly heavier than single-person 256×256 selfie segmentation, targeting high-quality still-photo cutout accuracy rather than 30 FPS live video.

---

### Q3: What do `subject.startX` and `subject.startY` represent?
**Answer**:
Unlike `result.foregroundBitmap` (which has the same width/height as the original image), each `Subject.bitmap` is tightly cropped to that subject's bounding box (`width × height`). `startX` and `startY` give the top-left offset in the original image so you can composite or reposition the subject accurately.

---

### Q4: How do you check if Google Play Services has the Subject Segmentation module ready on a device?
**Answer**:
Use `ModuleInstall.getClient(context).areModulesAvailable(segmenter)` (from `com.google.android.gms:play-services-base`) and trigger `installModules()` with a progress listener if the optional Play Services module hasn't been downloaded yet.

---

### Q5: What are the minimum device requirements for ML Kit Subject Segmentation?
**Answer**:
Requires Google Play Services and Android 7.0+ (API 24+) with sufficient RAM (typically >= 2 GB) for the Play Services segmentation module.

---

### Q6: How do you save a segmented `cutoutBitmap` as a transparent PNG sticker?
**Answer**:
Use `bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)` (never JPEG, because JPEG drops the alpha transparency channel!).

---

### Q7: How does `SubjectResultOptions.enableSubjectBitmap()` differ from `enableForegroundBitmap()`?
**Answer**:
- `enableForegroundBitmap()`: Produces one combined cutout containing *all* foreground subjects together.
- `enableSubjectBitmap()` (inside `enableMultipleSubjects`): Produces a separate cropped cutout `Bitmap` for *each* detected subject (`Subject #1`, `Subject #2`, etc.).

---

### Q8: How did we support both Camera Capture and Gallery in Subject Segmentation?
**Answer**:
In `Capture Photo` mode, `CameraPreviewComposable(enableImageCapture = true)` binds `ImageCapture`; tapping Capture invokes `ImageCaptureHelper.captureBitmap(cameraXManager)` (using `suspendCancellableCoroutine`), switches to the result view, and runs `SegmentSubjectsUseCase` on the captured `Bitmap`.

---

### Q9: What happens if a photo has no clear foreground subject (e.g., a blank wall or landscape)?
**Answer**:
`result.subjects` is empty (`subjectCount == 0`) and `foregroundBitmap` may be empty/fully transparent, so the UI falls back cleanly without crashing.

---

### Q10: How can you combine Subject Segmentation (Phase 15) with Image Labeling (Phase 4)?
**Answer**:
Pass each individual `subject.cutoutBitmap` (with a solid background or directly as `InputImage.fromBitmap`) into `ImageLabeler` to auto-tag each isolated sticker/product (e.g., `Subject #1 -> "Cat"`, `Subject #2 -> "Sofa"`).
