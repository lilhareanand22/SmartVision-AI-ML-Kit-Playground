# 🏷️ Phase 4: Image Labeling

> **Phase**: 4  
> **Status**: Completed  
> **ML Kit API**: `com.google.mlkit:image-labeling` (`17.0.9`)  
> **Package**: `android.ai.smartvisionaimlkitplayground.feature.imagelabeling`  

---

## 1. What is ML Kit Image Labeling?

Google ML Kit **Image Labeling** is an on-device multi-label image classification API that identifies objects, locations, activities, animal species, food, and products—returning human-readable labels, entity indices, and confidence scores (`0.0f` to `1.0f`).

- **400+ Built-in Labels**: The default bundled model recognizes 400+ general-purpose entities from Google's Knowledge Graph.
- **Custom Model Extensible**: Supports swapping `ImageLabelerOptions` for `CustomImageLabelerOptions` to run domain-specific TFLite / AutoML Vision Edge models (e.g., plant diseases, industrial defects, retail SKUs) with the exact same `ImageLabeler` API.
- **100% On-Device**: Runs completely offline with zero cloud API costs.

---

## 2. How Does It Work Internally?

ML Kit Image Labeling runs a quantized MobileNet-based multi-label CNN classifier in native TFLite:

```
InputImage (YUV_420_888 / Bitmap)
        │
        ▼
[1. Preprocessing & Resize]
   Crops/resizes the image to the model's canonical input tensor
   (e.g., 224×224 RGB) and normalizes pixel intensities.
        │
        ▼
[2. MobileNet CNN Feature Extractor]
   Depthwise-separable convolutions extract spatial and semantic features
   in ~10–25 ms on mobile CPU/GPU/NNAPI.
        │
        ▼
[3. Multi-Label Sigmoid Classification Head]
   Outputs independent probability scores for 400+ Knowledge Graph classes
   (unlike single-label softmax, multiple labels like "Dog" + "Golden Retriever"
   + "Grass" can all score > 0.80 simultaneously).
        │
        ▼
[4. Threshold Filtering & Sorting]
   Returns `List<ImageLabel>` sorted descending by `confidence`.
```

---

## 3. Key Classes and Interfaces

| Class / Interface | Role |
|---|---|
| `ImageLabelerOptions.Builder()` | Configures `.setConfidenceThreshold(0.5f)` for the default 400-label model. |
| `ImageLabeling.getClient(options)` | Factory creating an `ImageLabeler` instance. |
| `ImageLabeler.process(InputImage)` | Asynchronously classifies the image and returns `Task<List<ImageLabel>>`. |
| `ImageLabel` | Result object exposing `text` (e.g. `"Coffee"`), `confidence` (`0f..1f`), and `index` (Knowledge Graph / labelmap index). |

---

## 4. Implementation Walkthrough

### 4.1 Domain Layer (`feature/imagelabeling/domain/`)
- `DetectedLabel(text, confidence, index)` & `ImageLabelingResult(labels, confidenceThreshold)`
- `ImageLabelingRepository` & `LabelImageUseCase`

### 4.2 Data & DI Layer (`feature/imagelabeling/data/` & `di/`)
- `ImageLabelingProcessor`:
  - **Key Optimization**: Instantiates a single `ImageLabeler` with a low internal threshold (`MIN_INTERNAL_THRESHOLD = 0.1f`) and applies the user's dynamic `confidenceThreshold` in Kotlin! This lets the user drag the Confidence Threshold `Slider` smoothly without tearing down and reloading the native TFLite model on every slider tick.
- `ImageLabelingRepositoryImpl` (`@DefaultDispatcher`) & `ImageLabelingModule` (`@ViewModelScoped`).

### 4.3 Presentation Layer (`feature/imagelabeling/presentation/`)
- `ImageLabelingContract` & `ImageLabelingViewModel`: Supports Live Camera + Gallery modes, dynamic confidence threshold slider (`10%` to `95%`), lens/flash toggles, and automatic re-evaluation on gallery images when the slider moves.
- `ImageLabelingScreen`: Displays live top-5 labels or full gallery label list inside `AnalysisResultCard` with animated, color-coded confidence bars.

---

## 5. Real-World Use Cases & Business Applications

1. **E-Commerce & Marketplaces**: Auto-suggest product category tags (`"Sneakers"`, `"Backpack"`, `"Watch"`) when sellers upload listing photos.
2. **Photo Gallery & Cloud Storage**: Build offline smart albums (*"Beach"*, *"Pets"*, *"Food"*) and enable local semantic photo search.
3. **Accessibility**: Generate spoken scene summaries via Android TTS for visually impaired users.
4. **Content Moderation**: Pre-screen user-uploaded images on-device before uploading to cloud storage, reducing bandwidth and moderation costs.
5. **Agriculture & Botany**: Swap in a custom TFLite model (`CustomImageLabelerOptions`) to classify crop diseases or plant species offline in rural fields.
6. **Insurance Claims**: Auto-categorize uploaded damage photos (e.g. `"Car"`, `"Bumper"`, `"Broken Glass"`).

---

## 6. Performance Considerations

- **Single `ImageLabeler` + Kotlin Thresholding**: Never recreate `ImageLabeler` on every slider `onValueChange` event; keep a low native threshold (`0.1f`) and filter in Kotlin.
- **Recommended Image Size**: `480×360` is sufficient for whole-image classification (since the CNN downsamples to `224×224` anyway). Sending 4K bitmaps wastes preprocessing CPU time without improving accuracy.
- **Close on Destroy**: Always call `labeler.close()` in `ViewModel.onCleared()`.

---

## 7. Top 10 Interview Questions & Answers

### Q1: Why does ML Kit Image Labeling use Sigmoid outputs rather than a single Softmax layer?
**Answer**:
Softmax forces all class probabilities to sum to `1.0`, assuming each image belongs to *exactly one* mutually exclusive class. Real-world photos contain multiple co-occurring concepts (e.g., `"Dog"`, `"Grass"`, `"Outdoor"`, `"Pet"`). Independent **Sigmoid** activations per class allow multiple labels to simultaneously report high confidence (`> 0.80`).

---

### Q2: How does Image Labeling differ from Object Detection (Phase 5)?
**Answer**:
- **Image Labeling**: Whole-image classification—returns *what* concepts appear in the image (`"Coffee"`, `"Laptop"`) **without** bounding boxes or tracking IDs.
- **Object Detection**: Localization + classification—returns **where** up to 5 distinct objects are (`Rect` bounding boxes), their tracking IDs across frames, and coarse categories.

---

### Q3: Why is `480×360` often better than `1920×1080` for Image Labeling?
**Answer**:
Classification CNNs (like MobileNet) resize the input tensor to a small fixed grid (typically `224×224`). Passing a `1920×1080` image forces extra CPU/GPU downsampling work on every frame with zero accuracy benefit over `480×360`.

---

### Q4: How do you integrate a custom TensorFlow Lite model into ML Kit Image Labeling?
**Answer**:
1. Bundle your quantized `.tflite` model (with TFLite Task Library metadata / embedded `labels.txt`) in `app/src/main/assets/` and add `noCompress += "tflite"` in `build.gradle.kts`.
2. Build a `LocalModel` (`LocalModel.Builder().setAssetFilePath("my_model.tflite").build()`).
3. Use `CustomImageLabelerOptions.Builder(localModel).setConfidenceThreshold(0.5f).setMaxResultCount(5).build()`.
4. Pass it to `ImageLabeling.getClient(customOptions)`—keeping the exact same `ImageLabeler` and `ImageLabel` API!

---

### Q5: Why did we avoid recreating `ImageLabeler` when the user drags the confidence threshold `Slider`?
**Answer**:
`ImageLabeling.getClient(...)` initializes native TFLite interpreter buffers and loads model weights. Recreating it 60 times per second during a slider drag causes severe jank and memory churn. Setting `MIN_INTERNAL_THRESHOLD = 0.1f` once and filtering in Kotlin (`confidence >= threshold`) makes slider updates instantaneous.

---

### Q6: What is the `index` field on `ImageLabel` used for?
**Answer**:
`ImageLabel.index` is a stable integer ID mapping to the label's position in the model's labelmap (e.g. Knowledge Graph MID or custom `labels.txt` line index). It is ideal for localization/translation lookup tables or analytics keys, since `text` is always English in the base model.

---

### Q7: How does ML Kit Image Labeling handle non-English apps?
**Answer**:
The base bundled model's `ImageLabel.text` is always in English. To localize labels for users, map `ImageLabel.index` to localized string resources or pipe `text` through ML Kit On-Device Translation (Phase 9).

---

### Q8: What happens if you run Image Labeling on a `Bitmap` with `Hardware` config (`Bitmap.Config.HARDWARE`)?
**Answer**:
`InputImage.fromBitmap()` requires software-accessible pixel memory (`ARGB_8888`). Passing a `HARDWARE` bitmap (returned by `ImageDecoder` unless `ALLOCATOR_SOFTWARE` is specified) throws an `IllegalArgumentException`. Our `BitmapUtils.uriToBitmap()` explicitly sets `decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE`.

---

### Q9: How would you combine Image Labeling with CameraX to avoid flickering UI labels at 30 FPS?
**Answer**:
Apply temporal smoothing:
- Keep a sliding window of the last `N` (e.g., 5) frames.
- Compute exponential moving average (EMA) or majority-vote confidence per label `index` before displaying it in the UI.

---

### Q10: When should you use Firebase / Cloud Vision Labeling instead of on-device ML Kit Image Labeling?
**Answer**:
Use Cloud Vision when you need **10,000+ fine-grained entity classes** (specific landmarks, logos, exact dog breeds, celebrity/brand recognition) or when APK size constraints prevent bundling a custom model, and network connectivity is guaranteed.
