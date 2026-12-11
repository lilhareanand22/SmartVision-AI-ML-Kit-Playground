# 🖼️ Phase 7: Selfie Segmentation

> **Phase**: 7  
> **Status**: Completed  
> **ML Kit API**: `com.google.mlkit:segmentation-selfie` (`16.0.0-beta6`)  
> **Package**: `android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation`  

---

## 1. What is ML Kit Selfie Segmentation?

Google ML Kit **Selfie Segmentation** is an on-device semantic segmentation API that separates the foreground person(s) from the background in images and live camera video streams. For every pixel in the output mask, it outputs a floating-point confidence (`0.0f` = background, `1.0f` = person).

- **100% On-Device**: Runs locally in real time without cloud calls.
- **Two Modes**:
  - `STREAM_MODE`: Optimized for low-latency video frames (e.g., video conferencing virtual backgrounds) using temporal smoothing across frames.
  - `SINGLE_IMAGE_MODE`: Optimized for static portrait photos with sharper edge segmentation.

---

## 2. How Does It Work Internally?

Selfie Segmentation runs a lightweight encoder-decoder U-Net / MobileNetV3 segmentation model in TFLite:

```
InputImage (YUV_420_888 / Bitmap)
        │
        ▼
[1. Resize to Network Input (256×256)]
   Downsamples frame to fixed tensor dimensions for fast inference.
        │
        ▼
[2. Encoder-Decoder U-Net + Temporal Skip Connections (STREAM_MODE)]
   Predicts per-pixel foreground probability (`0.0f..1.0f`).
   In `STREAM_MODE`, blends the previous frame's mask to prevent boundary flicker.
        │
        ▼
[3. Mask Output (`SegmentationMask`)]
   - With `.enableRawSizeMask()`: returns raw `256×256` `FloatBuffer` (ultra-fast).
   - Without `.enableRawSizeMask()`: upsamples bilinearly to full `InputImage` dimensions.
```

---

## 3. Key Classes and Interfaces

| Class / Interface | Role |
|---|---|
| `SelfieSegmenterOptions.Builder()` | Configures `STREAM_MODE` vs `SINGLE_IMAGE_MODE` and `.enableRawSizeMask()`. |
| `Segmentation.getClient(options)` | Factory creating a `Segmenter`. |
| `Segmenter.process(InputImage)` | Returns `Task<SegmentationMask>`. |
| `SegmentationMask` | Exposes `width`, `height`, and `buffer` (`ByteBuffer` containing `Float` values in row-major order). |

---

## 4. Implementation Walkthrough

### 4.1 Domain Layer (`feature/selfiesegmentation/domain/`)
- `SegmentationMode` (`STREAM`, `SINGLE_IMAGE`)
- `SegmentationEffectMode` (`MASK_OVERLAY`, `BACKGROUND_DIM`, `BACKGROUND_COLOR`, `GREEN_SCREEN`)
- `SegmentationMaskResult(maskBitmap, maskWidth, maskHeight, foregroundRatio, mode)`
- `SelfieSegmentationRepository` & `SegmentSelfieUseCase`

### 4.2 Data & DI Layer (`feature/selfiesegmentation/data/` & `di/`)
- `SelfieSegmentationProcessor`:
  - Uses `.enableRawSizeMask()` so the buffer is compact (`256×256`) and builds an `ARGB_8888` `Bitmap` on `@DefaultDispatcher` in a single loop while computing `foregroundRatio`.
  - Uses smooth alpha blending (`(bgConfidence * 255).toInt()`) so edges around hair and shoulders blend naturally instead of harsh binary jagged edges!
- `SelfieSegmentationRepositoryImpl` (`@DefaultDispatcher`) & `SelfieSegmentationModule` (`@ViewModelScoped`).

### 4.3 Presentation Layer (`feature/selfiesegmentation/presentation/`)
- `SelfieSegmentationContract` & `SelfieSegmentationViewModel`: Defaults to `LENS_FACING_FRONT`, switches automatically between `STREAM` (Live Camera) and `SINGLE_IMAGE` (Gallery), and supports 4 live effect chips.
- `SelfieSegmentationScreen`: Draws `maskBitmap` over `CameraPreviewComposable` inside `ResultOverlay` using `withTransform { scale(-1f, 1f, pivot = center) }` when `isFrontCamera` is true.

---

## 5. Real-World Use Cases & Business Applications

1. **Video Conferencing (Meet / Zoom / Teams)**: Real-time background blur or virtual office replacement.
2. **Portrait Photography**: Apply synthetic bokeh/depth-of-field blur exclusively to background pixels (`bgConfidence`).
3. **E-Commerce & Virtual Try-On**: Isolate shoppers from cluttered rooms or swap in clean studio backdrops.
4. **Live Streaming & Creator Tools**: Green-screen-free chroma key compositing for mobile streamers.
5. **Privacy Redaction**: Blur/obscure everything behind the speaker during remote customer support or telehealth calls.

---

## 6. Performance Considerations

- **Always Use `enableRawSizeMask()` for Live Video**: Converting a full `1280×720` (`921,600` floats) buffer on the CPU every frame takes ~15–25 ms and allocates ~3.7 MB per frame. Using `.enableRawSizeMask()` (`256×256` = `65,536` floats) is **14× faster** and hardware GPU/Canvas upscaling handles the rest smoothly!
- **Rewind `ByteBuffer` Before Reading**: Always call `mask.buffer.rewind()` before reading `buffer.float` so the buffer position starts at index `0`.
- **Smooth Alpha Feathering**: Map `bgConfidence` continuously (`0f..1f` → `0..255` alpha) rather than hard-thresholding at `0.5f` for cleaner hair/shoulder edges.

---

## 7. Top 10 Interview Questions & Answers

### Q1: Why is `enableRawSizeMask()` critical for real-time 30 FPS Selfie Segmentation?
**Answer**:
Without `enableRawSizeMask()`, ML Kit upsamples the `256×256` neural network output to match the full `InputImage` resolution (e.g. `1280×720`) in native memory, producing ~14× more pixels to iterate over in Kotlin. Enabling `enableRawSizeMask()` returns the raw `256×256` float buffer, cutting CPU pixel-loop time from ~20 ms down to <2 ms while letting the GPU scale the mask texture smoothly.

---

### Q2: How do you read `SegmentationMask.buffer` correctly in Kotlin?
**Answer**:
`SegmentationMask.buffer` is a direct `ByteBuffer` holding 32-bit IEEE 754 floats (`4` bytes per pixel) in row-major order. Always call `buffer.rewind()` first, then read `val fgConfidence = buffer.float` for each of the `width * height` pixels.

---

### Q3: How does `STREAM_MODE` differ from `SINGLE_IMAGE_MODE` in Selfie Segmentation?
**Answer**:
- `STREAM_MODE`: Incorporates temporal smoothing across consecutive frames so background edges don't shimmer or flicker during live video.
- `SINGLE_IMAGE_MODE`: Runs independent per-image segmentation without temporal history, yielding sharper single-photo edges.

---

### Q4: How do you implement smooth background blur (Portrait Mode) using the segmentation mask?
**Answer**:
1. Create a blurred copy of the original image (via `RenderEffect.createBlurEffect` on API 31+ or a fast downscale-upscale/ScriptIntrinsicBlur on older APIs).
2. Composite pixel-by-pixel (or in a custom AGSL `RuntimeShader` on Android 13+) using linear interpolation: `output = lerp(blurredBg, sharpFg, fgConfidence)`.

---

### Q5: How does AGSL (`RuntimeShader`) on Android 13+ accelerate Selfie Segmentation effects?
**Answer**:
Instead of looping over `IntArray` pixels on the CPU, you upload the `256×256` mask as an `ALPHA_8` `BitmapShader` and run a 10-line AGSL fragment shader on the GPU—achieving 60/120 FPS background blur, bokeh, and virtual background compositing with near-zero CPU overhead.

---

### Q6: What is the difference between Selfie Segmentation (Phase 7) and Subject Segmentation (Phase 15)?
**Answer**:
- **Selfie Segmentation**: Segments **people** (primarily selfies/portraits) into a single foreground vs background mask; bundled (~2 MB).
- **Subject Segmentation**: Segments **any prominent subjects** (people, pets, products, objects) and can isolate **individual** subject masks separately; delivered via Google Play Services.

---

### Q7: Why must front-camera `maskBitmap` be mirrored horizontally when drawn over `PreviewView`?
**Answer**:
`PreviewView` mirrors the front-facing camera preview horizontally, whereas `ImageProxy` (and therefore `SegmentationMask`) is unmirrored. Wrapping `drawImage` in `withTransform({ scale(scaleX = -1f, scaleY = 1f, pivot = center) })` aligns the mask pixels with the mirrored preview.

---

### Q8: How do you avoid `BufferUnderflowException` when reading `SegmentationMask.buffer`?
**Answer**:
Ensure you call `buffer.rewind()` before reading, verify you read exactly `mask.width * mask.height` floats (`buffer.float`), and never read the buffer from multiple threads concurrently.

---

### Q9: What happens if there is no person in the frame during Selfie Segmentation?
**Answer**:
ML Kit still returns a `SegmentationMask` of `width × height` floats, where every pixel's foreground confidence is close to `0.0f` (`foregroundRatio ≈ 0%`).

---

### Q10: How can you reduce memory churn when converting `SegmentationMask` to `Bitmap` at 30 FPS?
**Answer**:
Reuse a single pre-allocated `IntArray(maskWidth * maskHeight)` and a mutable `Bitmap` (`bitmap.setPixels(...)`) across frames instead of allocating a new `IntArray` and `Bitmap` 30 times per second.
