# 📦 Phase 5: Object Detection & Tracking

> **Phase**: 5  
> **Status**: Completed  
> **ML Kit API**: `com.google.mlkit:object-detection` (`17.0.2`)  
> **Package**: `android.ai.smartvisionaimlkitplayground.feature.objectdetection`  

---

## 1. What is ML Kit Object Detection & Tracking?

Google ML Kit **Object Detection & Tracking** is an on-device computer vision API that localizes up to **5 prominent objects** in an image or live camera stream, assigns persistent **tracking IDs** across video frames, and optionally classifies each object into coarse categories (**Fashion Good**, **Food**, **Home Good**, **Place**, **Plant**).

- **100% On-Device**: Runs locally in real time without network calls.
- **Two Detector Modes**:
  - `STREAM_MODE`: Low-latency detection + cross-frame tracking IDs for live CameraX streams.
  - `SINGLE_IMAGE_MODE`: Higher-accuracy detection for static gallery/captured photos (no tracking IDs).
- **Custom Model Ready**: Supports `CustomObjectDetectorOptions` for domain-specific TFLite object detectors (e.g., retail products, medical supplies).

---

## 2. How Does It Work Internally?

ML Kit Object Detection & Tracking runs a two-stage detection + tracking pipeline:

```
InputImage (YUV_420_888 / Bitmap)
        │
        ▼
[1. Region Proposal & Bounding Box Regressor (MobileNet-SSD)]
   Detects up to 5 prominent foreground objects (or 1 primary object
   when `enableMultipleObjects()` is omitted).
        │
        ▼
[2. Cross-Frame Tracker (STREAM_MODE only)]
   Uses IoU (Intersection-over-Union) + lightweight appearance embeddings
   to maintain stable `trackingId`s across frames and smooth bounding boxes.
        │
        ▼
[3. Coarse Classifier (when enableClassification() is set)]
   Crops each detected box and classifies it into 5 coarse categories:
   Fashion Good, Food, Home Good, Place, or Plant (with confidence score).
```

---

## 3. Key Classes and Interfaces

| Class / Interface | Role |
|---|---|
| `ObjectDetectorOptions.Builder()` | Configures `STREAM_MODE` vs `SINGLE_IMAGE_MODE`, `enableMultipleObjects()`, and `enableClassification()`. |
| `ObjectDetection.getClient(options)` | Factory creating an `ObjectDetector`. |
| `ObjectDetector.process(InputImage)` | Returns `Task<List<DetectedObject>>`. |
| `DetectedObject` | Exposes `boundingBox` (`Rect`), `trackingId` (`Int?`), and `labels: List<DetectedObject.Label>`. |

---

## 4. Implementation Walkthrough

### 4.1 Domain Layer (`feature/objectdetection/domain/`)
- `ObjectDetectionConfig(isStreamMode, enableMultipleObjects, enableClassification)`
- `DetectedObjectInfo(trackingId, boundingBox, labels)` & `ObjectLabel(text, confidence, index)`
- `ObjectDetectionRepository` & `DetectObjectsUseCase`

### 4.2 Data & DI Layer (`feature/objectdetection/data/` & `di/`)
- `ObjectDetectionProcessor`: Caches `ObjectDetector` instances keyed by `ObjectDetectionConfig` in a `ConcurrentHashMap`, automatically using `STREAM_MODE` for live camera frames and `SINGLE_IMAGE_MODE` for gallery photos.
- `ObjectDetectionRepositoryImpl` (`@DefaultDispatcher`) & `ObjectDetectionModule` (`@ViewModelScoped`).

### 4.3 Presentation Layer (`feature/objectdetection/presentation/`)
- `ObjectDetectionContract` & `ObjectDetectionViewModel`: Provides Live Stream + Gallery modes, **Multi-Object (Max 5) vs Single Object** toggle, **Classification** toggle, and color-coded bounding boxes per `trackingId`.
- `ObjectDetectionScreen`: Renders `CameraPreviewComposable` + `ResultOverlay` with distinct `OverlayAmber`/`OverlayCyan`/`OverlayGreen`/`OverlayMagenta` boxes per tracked object and live `AnalysisResultCard`s.

---

## 5. Real-World Use Cases & Business Applications

1. **Visual Product Search (E-Commerce)**: Point camera at an item (e.g., shoe or chair), track its bounding box smoothly (`trackingId`), crop the box, and send only that crop to a visual search backend.
2. **Warehouse & Inventory Counting**: Track packages on a conveyor belt with persistent `trackingId`s so the same box isn't counted twice.
3. **Augmented Reality Anchoring**: Anchor floating 3D labels or price tags to tracked objects as the user pans their phone.
4. **Smart Camera Auto-Crop**: Detect the single most prominent object (`SINGLE_IMAGE_MODE` without `enableMultipleObjects()`) to auto-crop product photos.
5. **Retail Shelf Auditing**: Detect products with a custom TFLite model (`CustomObjectDetectorOptions`) to flag out-of-stock facings offline.

---

## 6. Performance Considerations

- **Always Use `STREAM_MODE` for CameraX**: `SINGLE_IMAGE_MODE` runs heavier refinement per frame and disables tracking IDs, causing noticeable lag in live video.
- **Disable Classification If Not Needed**: If you only need bounding boxes (e.g., to crop and run your own classifier or OCR), omitting `enableClassification()` saves an extra CNN pass per object.
- **Cap at 5 Objects**: The base model tracks at most 5 objects simultaneously to guarantee real-time frame rates on mobile devices.

---

## 7. Top 10 Interview Questions & Answers

### Q1: What is the key difference between `STREAM_MODE` and `SINGLE_IMAGE_MODE` in ML Kit Object Detection?
**Answer**:
- `STREAM_MODE`: Optimized for low-latency video frames; assigns persistent `trackingId`s across frames and smooths bounding-box jitter, at the cost of slightly lower per-frame precision when an object first appears.
- `SINGLE_IMAGE_MODE`: Optimized for static images; produces tighter bounding boxes and higher classification recall on the first pass, with `trackingId` always `null`.

---

### Q2: Why does the base ML Kit Object Detector only output 5 coarse categories (Fashion, Food, Home Good, Place, Plant)?
**Answer**:
It is designed as a **general-purpose region localizer + coarse filter** (e.g., *"this looks like Food, crop it and send it to a nutrition API"*). For fine-grained classification (e.g., *"Espresso"* vs *"Cappuccino"*), combine it with **Image Labeling** (Phase 4) or plug in a custom TFLite model via `CustomObjectDetectorOptions`.

---

### Q3: How does `trackingId` behave when an object leaves the camera frame and re-enters?
**Answer**:
`trackingId` is a short-term session ID maintained by the frame-to-frame tracker. Once an object leaves the frame (or tracking is lost for several frames), its `trackingId` is retired; re-entering assigns a new `trackingId`.

---

### Q4: Why can `DetectedObject.labels` be empty even when `enableClassification()` is enabled?
**Answer**:
If the object doesn't match any of the 5 coarse categories above ML Kit's internal confidence threshold (or if the object is too blurry/occluded), ML Kit still returns the `DetectedObject` with its `boundingBox` and `trackingId`, but `labels` will be an empty list.

---

### Q5: How do you assign consistent colors to tracked objects across frames in Compose?
**Answer**:
Map `(obj.trackingId ?: index).mod(palette.size)` to a fixed color palette (`OverlayAmber`, `OverlayCyan`, `OverlayGreen`, `OverlayMagenta`). Because `trackingId` persists across frames, each physical object keeps the exact same bounding-box color as it moves!

---

### Q6: How do you use a custom TFLite object detection model with ML Kit?
**Answer**:
1. Bundle a TFLite object detection model (with `TFLite Task Library` metadata) in `assets/`.
2. Create `LocalModel.Builder().setAssetFilePath("custom_obj.tflite").build()`.
3. Build `CustomObjectDetectorOptions.Builder(localModel).setDetectorMode(STREAM_MODE).enableClassification().setMaxPerObjectLabelCount(3).build()`.
4. Call `ObjectDetection.getClient(customOptions)`.

---

### Q7: Why does `ObjectDetectionProcessor` cache detectors by `ObjectDetectionConfig`?
**Answer**:
Toggling `Multi-Object` or `Classification` changes `ObjectDetectorOptions`. Caching one `ObjectDetector` per `ObjectDetectionConfig` data class (`ConcurrentHashMap<ObjectDetectionConfig, ObjectDetector>`) avoids reloading native models when toggling back and forth, while still closing all cached detectors in `onCleared()`.

---

### Q8: How would you crop a `Bitmap` to a `DetectedObject`'s `boundingBox` safely without crashing?
**Answer**:
Always clamp `boundingBox` coordinates to `[0, bitmap.width]` and `[0, bitmap.height]` before calling `Bitmap.createBitmap(source, left, top, width, height)`, because ML Kit bounding boxes can occasionally extend slightly outside image bounds!

---

### Q9: What happens if you enable `STREAM_MODE` on a single gallery image?
**Answer**:
In `STREAM_MODE`, the first frame initializes tracking state and may return fewer or less refined detections on a cold pass. Always switch to `SINGLE_IMAGE_MODE` when processing static gallery or captured photos.

---

### Q10: How does Object Detection complement Barcode Scanning or Text Recognition in production apps?
**Answer**:
In a **Visual Search + OCR** pipeline, Object Detection localizes the product box first; the app then crops that region and runs OCR/Barcode Scanning *only* on the cropped region—reducing false positives from background clutter!
