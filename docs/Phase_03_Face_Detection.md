# 😊 Phase 3: Face Detection

> **Phase**: 3  
> **Status**: Completed  
> **ML Kit API**: `com.google.mlkit:face-detection` (`16.1.7`)  
> **Package**: `android.ai.smartvisionaimlkitplayground.feature.facedetection`  

---

## 1. What is ML Kit Face Detection?

Google ML Kit **Face Detection** is an on-device computer vision API that detects human faces in images and real-time video streams—providing bounding boxes, 10 key facial landmarks, 133 dense facial contour points, 3D head pose Euler angles, expression classification probabilities, and cross-frame tracking IDs.

- **Important Distinction**: ML Kit Face Detection performs **face detection** (finding *where* faces are and their geometry/expressions), **not** facial recognition (identifying *who* a person is).
- **100% On-Device**: Runs locally without network latency or uploading user biometrics to cloud servers.

---

## 2. How Does It Work Internally?

ML Kit Face Detection uses a multi-stage BlazeFace-inspired neural pipeline:

```
InputImage (YUV_420_888 / Bitmap)
        │
        ▼
[1. Face Proposal Network (BlazeFace CNN)]
   Rapidly locates face bounding boxes and 6 anchor keypoints
   respecting `minFaceSize` (default 0.10–0.15 of image width).
        │
        ▼
[2. Landmark & 133-Point Contour Regressor]
   Regresses 10 semantic landmarks (eyes, ears, cheeks, nose, mouth)
   and 15 contour polylines (133 points) around eyes, eyebrows, lips, nose, oval.
        │
        ▼
[3. Head Pose & Expression Classifier]
   Computes Euler angles (X=Pitch, Y=Yaw, Z=Roll) and probabilities
   for `smilingProbability`, `leftEyeOpenProbability`, `rightEyeOpenProbability`.
        │
        ▼
[4. Optical/IoU Frame Tracker (when enableTracking() is set)]
   Assigns a persistent `trackingId` to each face across consecutive video frames.
```

---

## 3. Key Classes and Interfaces

| Class / Interface | Role |
|---|---|
| `FaceDetectorOptions.Builder()` | Configures `performanceMode` (`FAST` vs `ACCURATE`), `landmarkMode`, `contourMode`, `classificationMode`, `minFaceSize`, and `enableTracking()`. |
| `FaceDetection.getClient(options)` | Factory creating a `FaceDetector`. |
| `FaceDetector.process(InputImage)` | Returns `Task<List<Face>>`. |
| `Face` | Result object containing `boundingBox`, `trackingId`, `headEulerAngleX/Y/Z`, `smilingProbability`, `leftEyeOpenProbability`, `rightEyeOpenProbability`, `getLandmark(type)`, and `getContour(type)`. |

---

## 4. Implementation Walkthrough

### 4.1 Domain Layer (`feature/facedetection/domain/`)
- `FacePerformanceMode` (`FAST`, `ACCURATE`)
- `DetectedFace`, `FaceLandmarkPoint`, `FaceContourGroup`, `FacePoint`, `FaceDetectionResult`
- `FaceDetectionRepository` & `DetectFacesUseCase`

### 4.2 Data & DI Layer (`feature/facedetection/data/` & `di/`)
- `FaceDetectionProcessor`: Caches `FaceDetector` per `FacePerformanceMode` with `LANDMARK_MODE_ALL`, `CONTOUR_MODE_ALL`, `CLASSIFICATION_MODE_ALL`, `minFaceSize = 0.15f`, and `enableTracking()`.
- `FaceDetectionRepositoryImpl` (`@DefaultDispatcher`) & `FaceDetectionModule` (`@ViewModelScoped`).

### 4.3 Presentation Layer (`feature/facedetection/presentation/`)
- `FaceDetectionContract` & `FaceDetectionViewModel`: Defaults to `LENS_FACING_FRONT` for selfie/face testing, guards live frames with `AtomicBoolean`, and releases resources in `onCleared()`.
- `FaceDetectionScreen`:
  - **Live Camera**: `PermissionGate(CAMERA)` → `CameraPreviewComposable` + `ResultOverlay` drawing bounding boxes (`OverlayCyan`), landmarks (`OverlayAmber`), and contour `Path` polylines (`OverlayGreen`) via `customDraw`, plus a live expression & head-pose card.
  - **Gallery**: `rememberGalleryBitmapPicker` + `AnalysisResultCard` per face showing smile/eye-open confidence bars, head pose Euler angles, and landmark/contour counts.

---

## 5. Real-World Use Cases & Business Applications

1. **Driver Drowsiness & Attention Monitoring**: Track `leftEyeOpenProbability`, `rightEyeOpenProbability`, and `headEulerAngleX` (nodding) in real time to alert fatigued drivers.
2. **KYC Liveness Detection**: Prompt users to "Smile", "Blink", or "Turn head left/right" (`headEulerAngleY`) to prevent photo-spoofing attacks during onboarding.
3. **Smart Camera & Photography**: Auto-trigger shutter when `smilingProbability > 0.85f` and both eyes are open (`> 0.7f`), eliminating blinked group photos.
4. **Video Conferencing & AR**: Use `boundingBox` and `FACE` contour to anchor virtual glasses, hats, or auto-frame/center the speaker.
5. **Accessibility**: Hands-free head-gesture navigation using `headEulerAngleY` (yaw) and `headEulerAngleX` (pitch).

---

## 6. Performance Considerations

- **Disable Unused Features in Production**: Contour detection (`CONTOUR_MODE_ALL`) and `PERFORMANCE_MODE_ACCURATE` increase latency. If you only need bounding boxes + smile detection, disable contours and use `PERFORMANCE_MODE_FAST`.
- **`minFaceSize`**: Increasing `minFaceSize` from `0.1f` to `0.15f`–`0.25f` reduces false positives on background crowds and speeds up the proposal stage.
- **Contour Limit**: ML Kit contour detection detects contours for up to **5 faces** in an image (prioritizing the largest/most prominent faces).

---

## 7. Top 10 Interview Questions & Answers

### Q1: What is the difference between Face Detection and Face Recognition?
**Answer**:
- **Face Detection** (ML Kit): Locates faces, landmarks, contours, and expressions in an image—answering *"Is there a face, where is it, and is it smiling?"*
- **Face Recognition**: Extracts a 128D/512D biometric embedding vector and compares it against a database to answer *"Who is this person?"* ML Kit does not perform face recognition for privacy/bias reasons.

---

### Q2: Explain `headEulerAngleX`, `headEulerAngleY`, and `headEulerAngleZ`.
**Answer**:
- **X (Pitch)**: Nodding up/down (rotation around the horizontal X-axis).
- **Y (Yaw)**: Turning head left/right (rotation around the vertical Y-axis).
- **Z (Roll)**: Tilting head toward left/right shoulder (rotation around the Z-axis pointing out of the camera).

---

### Q3: Why can `smilingProbability` or `leftEyeOpenProbability` return `null` (or `-1.0f` in older versions)?
**Answer**:
Classification probabilities are only computed when `CLASSIFICATION_MODE_ALL` is enabled **and** the face is sufficiently frontal/unoccluded. If a face is in profile (high Yaw angle) or partially cut off at the frame edge, ML Kit cannot reliably classify expressions and returns `null`.

---

### Q4: How does `enableTracking()` work across video frames?
**Answer**:
When `enableTracking()` is enabled, ML Kit associates faces between consecutive frames using bounding-box overlap and appearance cues, assigning each face a consistent integer `trackingId`. Note that `trackingId` is not a permanent biometric ID—if the face leaves the frame and re-enters, it receives a new `trackingId`.

---

### Q5: When should you use `PERFORMANCE_MODE_FAST` vs `PERFORMANCE_MODE_ACCURATE`?
**Answer**:
- `FAST`: Optimized for 30 FPS real-time camera streams, selfie filters, and tracking.
- `ACCURATE`: Optimized for still/gallery photos or smaller/tilted faces where 20–50 ms extra latency is acceptable for higher recall.

---

### Q6: How many contour points does ML Kit Face Detection provide vs Face Mesh Detection (Phase 13)?
**Answer**:
- **Face Detection**: **133** 2D contour points across 15 facial features (oval, eyebrows, eyes, nose, lips, cheeks), up to 5 faces.
- **Face Mesh Detection**: **468** 3D points (`x, y, z`) with full triangle topology for dense 3D surface reconstruction and AR masks.

---

### Q7: Why is `CONTOUR_MODE_ALL` often paired with `PERFORMANCE_MODE_FAST`?
**Answer**:
Contour regression runs on top of the detected face crop. Google recommends `PERFORMANCE_MODE_FAST` when running real-time contours so total per-frame latency stays within the ~33 ms budget for smooth 30 FPS camera previews.

---

### Q8: How do you implement a reliable "Blink to verify liveness" check using ML Kit?
**Answer**:
Observe `leftEyeOpenProbability` and `rightEyeOpenProbability` across consecutive frames with the same `trackingId`:
1. Confirm eyes start open (`> 0.7f`).
2. Detect a dip where both drop below `< 0.25f` for 1–5 frames.
3. Confirm eyes return to open (`> 0.7f`) within ~1 second.
Tracking the state machine per `trackingId` prevents spoofing with a static printed photo.

---

### Q9: Why does front-camera contour drawing need X-mirroring in `CoordinateMapper`?
**Answer**:
`PreviewView` mirrors the front camera horizontally so the user sees a natural reflection, whereas `ImageProxy` buffers remain unmirrored. Without `canvasWidth - mappedX` in `CoordinateMapper`, moving your head right would move the drawn contours left.

---

### Q10: How do you avoid GC thrashing when drawing 133 contour points per frame in Compose?
**Answer**:
Draw contours inside `Canvas` (Draw phase only) using `Path` and `Stroke`, and guard frame processing with `AtomicBoolean` + `STRATEGY_KEEP_ONLY_LATEST` so UI recompositions are limited to completed inference results rather than queued frames.
