# 🎨 Phase 0E: Core UI Components & Material 3 Theme

> **Phase**: 0E  
> **Status**: Completed  
> **Project**: SmartVision AI – ML Kit Playground  
> **Package**: `android.ai.smartvisionaimlkitplayground`  

---

## 1. Overview & Architecture Philosophy

A consistent, responsive, and reusable UI toolkit ensures that all 15 ML Kit feature screens share a cohesive Material 3 design language without duplicating Canvas math, confidence bars, loading states, error handling, or input source sheets.

Phase 0E delivers:
1. **Branded Material 3 Theme** (`Color.kt`, `Theme.kt`, `Type.kt`): Indigo/Cobalt primary, Vision Cyan secondary, Neural Violet tertiary, and semantic ML confidence/overlay colors.
2. **Core Reusable Composables (`core/ui/`)**:
   - `FeatureCard` — Dashboard card with icon container, category badge, title, and description.
   - `ResultOverlay` & `CoordinateMapper` — Compose `Canvas` overlay aligning ML Kit bounding boxes, labels, landmarks, and custom vector drawings with CameraX `PreviewView`.
   - `AnalysisResultCard` — Structured prediction list with animated confidence bars (`ConfidenceHigh` / `ConfidenceMedium` / `ConfidenceLow`).
   - `LoadingIndicator` — Pulsing progress state for model downloads and inference.
   - `ErrorDisplay` — Unified error state with optional retry action.
   - `ImageSourceSelectorSheet` — Material 3 `ModalBottomSheet` for choosing Live Camera, Still Capture, or Gallery Photo Picker.

---

## 2. Implementation Walkthrough

### 2.1 Material 3 Theme (`ui/theme/`)
- `Color.kt`: Defines light/dark color tokens (`PrimaryLight`/`Dark`, `SecondaryLight`/`Dark`, `TertiaryLight`/`Dark`) plus semantic ML colors (`ConfidenceHigh`, `ConfidenceMedium`, `ConfidenceLow`, `OverlayCyan`, `OverlayGreen`, `OverlayAmber`, `OverlayMagenta`).
- `Theme.kt`: Configures `SmartVisionAIMLKitPlaygroundTheme` with `lightColorScheme` / `darkColorScheme` (and optional `dynamicColor`).
- `Type.kt`: Defines a clean Material 3 `Typography` scale (`headlineMedium`, `titleLarge`, `titleMedium`, `bodyLarge`, `bodyMedium`, `labelMedium`, `labelSmall`).

### 2.2 `ResultOverlay` & `CoordinateMapper` (`core/ui/ResultOverlay.kt`)
ML Kit returns bounding boxes (`android.graphics.Rect`) and landmarks in the **rotated sensor image coordinate space** (e.g., `480×640`), whereas `PreviewView` renders on screen at a different aspect ratio (e.g., `1080×2200`) using `FILL_CENTER`.

`CoordinateMapper` solves this cleanly:
```kotlin
val scale = max(canvasWidth / imageWidth, canvasHeight / imageHeight)
val offsetX = (canvasWidth - imageWidth * scale) / 2f
val offsetY = (canvasHeight - imageHeight * scale) / 2f
```
- `mapX(x)` applies `x * scale + offsetX` and mirrors horizontally (`canvasWidth - mapped`) when `frameInfo.isFrontCamera` is `true`.
- `ResultOverlay` uses `rememberTextMeasurer()` + `drawText()` to render crisp bounding box labels directly inside Compose `Canvas` without inflating Android `TextView`s on every camera frame.

### 2.3 `AnalysisResultCard` (`core/ui/AnalysisResultCard.kt`)
- Renders `List<AnalysisItem>` with `animateFloatAsState` for smooth confidence progress bars.
- Color-codes confidence tiers: `>= 75%` (Green), `45%–74%` (Amber), `< 45%` (Red).

### 2.4 `FeatureCard`, `LoadingIndicator`, `ErrorDisplay`, `ImageSourceSelectorSheet`
- `FeatureCard`: Elevated Material 3 card with tinted icon container and pill badge.
- `LoadingIndicator`: `rememberInfiniteTransition` pulsing label alongside `CircularProgressIndicator`.
- `ErrorDisplay`: Centered error icon, message, and conditional Retry `Button`.
- `ImageSourceSelectorSheet`: `ModalBottomSheet` presenting `ImageSourceOption` (`LIVE_CAMERA`, `CAPTURE_PHOTO`, `GALLERY`).

---

## 3. Verification & Validation

Verified with Gradle:
```bash
./gradlew.bat compileDebugKotlin
```
**Outcome**: `BUILD SUCCESSFUL in 26s` with zero warnings and zero errors.

---

## 4. Real-World Use Cases & Business Applications

1. **AR & Camera Overlays**: Using `Canvas` + `TextMeasurer` in `ResultOverlay` keeps frame-by-frame bounding box rendering at 60 FPS without triggering Compose layout/measure passes for dozens of `Box`/`Text` composables per frame.
2. **Confidence-Driven UX**: Color-coded confidence bars in `AnalysisResultCard` help users and QA teams immediately gauge model certainty (e.g., deciding whether to auto-accept an OCR scan vs. prompting manual review).
3. **Consistent Multi-Modal Input**: `ImageSourceSelectorSheet` standardizes how users switch between real-time scanning, high-res photo capture, and gallery import across Vision features.

---

## 5. Performance & Compose Best Practices

- **Defer State Reads to Draw Phase**: `ResultOverlay` reads `boxes` and `points` inside `Canvas { ... }` (the Draw phase), skipping Composition and Layout phases when bounding boxes update 30 times per second.
- **Avoid Dynamic `Text` Composables Over Live Video**: Drawing labels via `TextMeasurer` inside `Canvas` avoids creating/destroying layout nodes on every frame.
- **Use `rememberTextMeasurer()`**: Reuses text layout caches across frames.

---

## 6. Top 10 Technical Interview Questions & Answers

### Q1: Why is drawing bounding boxes inside Compose `Canvas` faster than positioning `Box`/`Text` composables with `Modifier.offset`?
**Answer**:
Jetpack Compose has three phases: **Composition → Layout → Drawing**. Positioning `Box` composables with dynamic `offset` or `size` modifiers for 20+ detected text blocks every 33 ms triggers recomposition and/or relayout of the UI tree on every frame. Drawing directly inside `Canvas` executes only in the **Drawing phase**, completely bypassing Composition and Layout when only coordinates change.

---

### Q2: How does `rememberTextMeasurer()` work in Jetpack Compose?
**Answer**:
`rememberTextMeasurer()` creates and remembers a `TextMeasurer` backed by an internal LRU layout cache (`cacheSize = 8` by default). When `textMeasurer.measure(...)` is called inside `Canvas` with identical text and style, it returns the cached `TextLayoutResult`, avoiding expensive font shaping and glyph measurement on every frame.

---

### Q3: How do Compose `animateFloatAsState` and `rememberInfiniteTransition` handle animation lifecycles?
**Answer**:
Both are backed by Compose's `MonotonicFrameClock`, which synchronizes with the display's VSYNC (`Choreographer`). When the composable leaves the composition tree (e.g., user navigates away or `LoadingIndicator` is replaced by results), the underlying `Animatable` coroutine is automatically cancelled, preventing leaks or wasted CPU cycles.

---

### Q4: Why do we mirror only the X coordinate (`canvasWidth - mappedX`) for front-facing cameras?
**Answer**:
Front-facing cameras (`LENS_FACING_FRONT`) render a mirrored preview in `PreviewView` so the user sees a natural mirror image. However, the raw sensor buffer (`ImageProxy`) delivered to ML Kit is *not* mirrored. Mirroring X in `CoordinateMapper` aligns ML Kit's detections with what the user sees on screen.

---

### Q5: What is the difference between `MaterialTheme.colorScheme` dynamic colors and custom brand palettes?
**Answer**:
`dynamicDarkColorScheme` / `dynamicLightColorScheme` (Android 12+) derives Material 3 tonal palettes from the user's wallpaper. While great for system apps, brand-heavy or specialized tools (like an AI Playground) often set `dynamicColor = false` by default so brand semantics (e.g., high-contrast AI Indigo and Cyan overlays) remain consistent across devices.

---

### Q6: Why does `ModalBottomSheet` require `@OptIn(ExperimentalMaterial3Api::class)`?
**Answer**:
Material 3's `ModalBottomSheet` and `SheetState` APIs are marked `@ExperimentalMaterial3Api` in Compose Material 3 while Google finalizes edge-to-edge predictive back and partial-expansion behaviors. Opting in locally at the composable wrapper isolates the experimental API surface from the rest of the app.

---

### Q7: How does `Modifier.clip(RoundedCornerShape(...))` interact with `LinearProgressIndicator`?
**Answer**:
Applying `.clip(RoundedCornerShape(3.dp))` before or on `LinearProgressIndicator` clips both the track and the active indicator bar to rounded pill edges cleanly, ensuring consistent Material 3 styling regardless of indicator width.

---

### Q8: Why should `AnalysisItem` and `OverlayBox` be immutable `data class`es?
**Answer**:
Immutable `data class`es containing only `val` properties of stable types (`String`, `Float?`, `Color`) are inferred as **stable** by the Compose Compiler. This allows Compose to skip recomposing `AnalysisResultRow` or `FeatureCard` when their inputs haven't changed (`equals()` returns `true`).

---

### Q9: What is the benefit of `ElevatedCard` with `onClick` vs `Card` + `Modifier.clickable`?
**Answer**:
`ElevatedCard(onClick = ...)` handles Material 3 ripple indication, semantics (`Role.Button`), minimum touch target sizing, and elevation state changes (pressed/hovered) automatically, ensuring full accessibility and TalkBack compliance.

---

### Q10: How would you optimize `ResultOverlay` if an ML Kit model (like Face Mesh) outputs 468 points per frame?
**Answer**:
1. Reuse a pre-allocated `FloatArray` or `PointF` buffer instead of allocating 468 `OverlayPoint` objects every frame.
2. Use `drawPoints(points, PointMode.Points, ...)` in `Canvas` instead of 468 separate `drawCircle(...)` calls, batching all vertices into a single Skia/Impeller draw call.
