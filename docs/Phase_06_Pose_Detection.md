# 🏃 Phase 6: Pose Detection

> **Phase**: 6  
> **Status**: Completed  
> **ML Kit APIs**: `com.google.mlkit:pose-detection` + `com.google.mlkit:pose-detection-accurate` (`18.0.0-beta5`)  
> **Package**: `android.ai.smartvisionaimlkitplayground.feature.posedetection`  

---

## 1. What is ML Kit Pose Detection?

Google ML Kit **Pose Detection** is an on-device full-body human pose estimation API that detects **33 skeletal landmarks (joints)** in 3D space (`x, y, z`) along with an `inFrameLikelihood` confidence score (`0.0f..1.0f`) in real time.

- **Two Model Variants**:
  - **Base (`pose-detection`)**: Lightweight, high-FPS model optimized for real-time mobile fitness and AR games.
  - **Accurate (`pose-detection-accurate`)**: Larger neural network offering higher joint precision (especially for occluded limbs or side-profile poses) at slightly higher latency.
- **Single-Person Focus**: Tracks the most prominent person in the frame.

---

## 2. How Does It Work Internally?

ML Kit Pose Detection uses Google's **BlazePose** two-stage architecture:

```
InputImage (YUV_420_888 / Bitmap)
        │
        ▼
[1. Person / Torso Detector]
   Locates the person's body region of interest (ROI) using face + shoulder/hip anchors
   (skipped on subsequent frames in STREAM_MODE by predicting ROI from the previous frame).
        │
        ▼
[2. 33-Landmark 3D Regressor (BlazePose)]
   Predicts (x, y, z) coordinates and `inFrameLikelihood` for 33 anatomical keypoints:
   Face (0–10), Upper Body (11–22), Lower Body (23–32).
        │
        ▼
[3. Temporal Smoothing (STREAM_MODE)]
   Applies a 1€ (One-Euro) low-pass filter across frames to reduce joint jitter.
```

### Coordinate System Notes
- **`x`, `y`**: In image pixel space (`0..width`, `0..height`).
- **`z`**: Relative depth with the **hip midpoint as the origin (`z = 0`)**; negative `z` means closer to the camera, scaled roughly in the same units as `x`.
- **`inFrameLikelihood`**: Probability (`0f..1f`) that the joint is actually visible inside the frame rather than hallucinated off-screen.

---

## 3. Key Classes and Interfaces

| Class / Interface | Role |
|---|---|
| `PoseDetectorOptions.Builder()` | Configures Base (fast) pose detector (`STREAM_MODE` or `SINGLE_IMAGE_MODE`). |
| `AccuratePoseDetectorOptions.Builder()` | Configures Accurate pose detector. |
| `PoseDetection.getClient(options)` | Factory creating a `PoseDetector`. |
| `PoseDetector.process(InputImage)` | Returns `Task<Pose>`. |
| `Pose` / `PoseLandmark` | Exposes `allPoseLandmarks`, `getPoseLandmark(type)`, `position3D` (`PointF3D`), and `inFrameLikelihood`. |

---

## 4. Implementation Walkthrough

### 4.1 Domain Layer (`feature/posedetection/domain/`)
- `PoseModelMode` (`BASE_FAST`, `ACCURATE`)
- `PoseLandmarkData(type, name, x, y, z, inFrameLikelihood)` & `PoseDetectionResult`
- `SquatRepCounter`: Pure Kotlin biomechanical state machine computing the interior knee angle (`Hip → Knee → Ankle`) via `atan2` and counting repetitions with hysteresis (`< 105°` enters squat, `> 155°` completes rep) to eliminate jitter double-counting.
- `PoseDetectionRepository` & `DetectPoseUseCase`

### 4.2 Data & DI Layer (`feature/posedetection/data/` & `di/`)
- `PoseDetectionProcessor`: Lazily caches one `PoseDetector` per `PoseModelMode` in `STREAM_MODE` and closes clients on destroy.
- `PoseDetectionRepositoryImpl` (`@DefaultDispatcher`) & `PoseDetectionModule` (`@ViewModelScoped`).

### 4.3 Presentation Layer (`feature/posedetection/presentation/`)
- `PoseDetectionContract` & `PoseDetectionViewModel`: Integrates `SquatRepCounter`, model mode switching, skeleton visibility toggle, and reset action.
- `PoseDetectionScreen`: Draws the 33-point skeleton (`OverlayCyan` left, `OverlayGreen` right, `OverlayAmber` torso/joints) on `ResultOverlay` (filtering out low-likelihood joints `< 0.5f`) and displays live **Reps**, **State**, **Knee Angle**, and **Confidence**.

---

## 5. Real-World Use Cases & Business Applications

1. **AI Fitness & Home Workout Apps**: Real-time rep counting (squats, push-ups, lunges) and posture form alerts (*"Keep your back straight"*, *"Go deeper"*).
2. **Physical Therapy & Rehabilitation**: Remote range-of-motion (ROM) measurement (e.g., shoulder abduction or knee flexion angles) for post-surgery recovery tracking.
3. **Sports Biomechanics**: Golf swing, tennis serve, or running gait analysis using joint angle trajectories.
4. **Yoga & Dance Coaching**: Compare user joint angles against target pose templates to score alignment.
5. **Workplace Ergonomics**: Detect slouching or neck tilt angles during desk work.
6. **Interactive Gaming**: Controller-free full-body motion games on Android TV or mobile.

---

## 6. Performance Considerations

- **Use `STREAM_MODE` for Video**: Reuses previous-frame ROI tracking and applies temporal jitter smoothing, cutting per-frame latency significantly vs `SINGLE_IMAGE_MODE`.
- **Filter by `inFrameLikelihood >= 0.5f`**: BlazePose always outputs all 33 landmarks—even if feet are out of frame. Always check `inFrameLikelihood` before drawing bones or computing exercise angles.
- **Hysteresis in Rep Counters**: Never count reps at a single threshold (e.g. `angle < 120°`), as noisy predictions near 120° will rapidly increment the counter. Always use separate down (`< 105°`) and up (`> 155°`) thresholds.

---

## 7. Top 10 Interview Questions & Answers

### Q1: How does `STREAM_MODE` make BlazePose faster than `SINGLE_IMAGE_MODE`?
**Answer**:
In `STREAM_MODE`, BlazePose only runs the full-frame person detector on the first frame (or when tracking is lost). On subsequent frames, it derives the person ROI directly from the previous frame's hip/shoulder landmarks and applies temporal smoothing, avoiding redundant full-image person detection.

---

### Q2: How do you compute the angle of a joint (e.g., knee flexion) from 2D/3D pose landmarks?
**Answer**:
Given three landmarks `first` (Hip), `mid` (Knee), and `last` (Ankle), compute the difference of `atan2` vectors from `mid`:
```kotlin
val radians = atan2(last.y - mid.y, last.x - mid.x) - atan2(first.y - mid.y, first.x - mid.x)
var degrees = abs(Math.toDegrees(radians)).toFloat()
if (degrees > 180f) degrees = 360f - degrees
```
Or use the 3D dot product `acos((v1 · v2) / (|v1| * |v2|))` when `z` depth is reliable.

---

### Q3: What does `inFrameLikelihood` represent, and why is it critical?
**Answer**:
`inFrameLikelihood` (`0.0f..1.0f`) estimates the probability that a landmark is physically visible within the camera frame. Because BlazePose's regressor always outputs 33 points, occluded or off-screen joints (e.g., ankles during an upper-body shot) have guessed coordinates with low `inFrameLikelihood` (`< 0.5f`). Ignoring `inFrameLikelihood` draws distorted skeletons and corrupts rep counters.

---

### Q4: What is the origin and scale of the `z` coordinate in `PoseLandmark.position3D`?
**Answer**:
The origin (`z = 0`) is the midpoint between the person's left and right hips. Negative `z` values indicate the joint is closer to the camera than the hips, and positive `z` values indicate farther away, scaled approximately in the same pixel units as `x`.

---

### Q5: When should you choose `pose-detection` (Base) vs `pose-detection-accurate`?
**Answer**:
- **Base**: Use for real-time 30 FPS mobile workouts, fast camera tracking, and mid/low-tier devices where responsiveness matters most.
- **Accurate**: Use for rehabilitation/biomechanics analysis, static photo evaluation, or complex side-view poses where joint precision outweighs extra ~15–30 ms latency.

---

### Q6: Why does `SquatRepCounter` use two different angle thresholds (`105°` down and `155°` up)?
**Answer**:
This pattern is called **hysteresis** (Schmitt trigger). If you used a single threshold (e.g. `120°`), minor sensor/model noise oscillating between `119°` and `121°` would trigger false reps. Separate down/up thresholds require a full range of motion.

---

### Q7: Can ML Kit Pose Detection track multiple people simultaneously?
**Answer**:
No. ML Kit Pose Detection is designed for **single-person** pose estimation (tracking the most prominent person in the frame) to keep latency low for fitness/AR use cases. For multi-person tracking, you would pair an object/person detector with per-crop pose estimation or use MoveNet MultiPose (TFLite).

---

### Q8: Why is hardware-level `ImageAnalysis` resolution `480×360` or `640×480` often recommended for Pose Detection?
**Answer**:
BlazePose internally resizes the person crop to `256×256`. Feeding `480×360` or `720p` frames gives plenty of detail for accurate joint regression while keeping YUV-to-tensor preprocessing fast enough for 30+ FPS.

---

### Q9: How would you prevent false reps when a user walks away from the camera?
**Answer**:
Combine three guards:
1. Check `inFrameLikelihood >= 0.6f` on Hip, Knee, and Ankle.
2. Require minimum bounding/limb pixel length (e.g., hip-to-ankle distance > 15% of frame height).
3. Require the squat-down state to persist for at least `N` consecutive frames (temporal debouncing) before arming the rep completion.

---

### Q10: How do you ensure front-camera skeleton overlays match the mirrored preview?
**Answer**:
`CoordinateMapper` checks `frameInfo.isFrontCamera` and mirrors X coordinates (`canvasWidth - mappedX`) for every `mapper.mapPoint(x, y)` call in `ResultOverlay`, keeping both joint circles and `drawLine` bones aligned with the mirrored `PreviewView`.
