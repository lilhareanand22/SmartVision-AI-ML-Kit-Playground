# 🧪 Phase 16: Testing, Polish & Master Interview Guide

> **Phase**: 16 (Final Capstone)  
> **Status**: Completed  
> **Project**: SmartVision AI – ML Kit Playground  

---

## 1. Testing Strategy Overview

A production ML Kit application separates **deterministic domain/MVI logic** from **native JNI/CameraX hardware dependencies**:

| Layer | Test Type | What Is Verified |
|---|---|---|
| **Core MVI & Result** | Pure JUnit 4 (`BaseViewModelAndResultTest`) | `MlKitResult` functional operators (`map`, `onSuccess`, `onError`), atomic `setState` transitions. |
| **Home Dashboard** | Pure JUnit 4 (`HomeViewModelTest`) | All 15 features loaded, `FeatureCategory` filtering, search query filtering. |
| **Domain Use Cases & Math** | Pure JUnit 4 (15 feature test suites) | Blank-input short-circuiting (`Idle`), 10-message slicing (`SmartReply`), `SquatRepCounter` `atan2` angle & hysteresis, payload models. |
| **Data / ML Processors** | Instrumented Tests (`androidTest`) | Real `InputImage` inference on device/emulator (since ML Kit `.so` native libraries require Android runtime). |
| **Compose UI** | `createComposeRule()` | `FeatureCard`, `AnalysisResultCard`, `PermissionGate` states. |

### Running Verification Locally
```bash
./gradlew.bat testDebugUnitTest assembleDebug
```

---

## 2. Production Polish & Architectural Checklist

- ✅ **Zero Compiler Warnings**: All deprecation warnings (`hiltViewModel`, `TopAppBarDefaults`, `AutoMirrored` icons, `@param:` annotation targets) resolved.
- ✅ **Memory Leak Prevention**: Every ML Kit detector/recognizer/segmenter/translator calls `.close()` in `ViewModel.onCleared()`, and `CameraXManager` shuts down its `ExecutorService` and unbinds use cases in `DisposableEffect`.
- ✅ **Backpressure & Threading**: `STRATEGY_KEEP_ONLY_LATEST` + `AtomicBoolean` frame guards prevent frame queue buildup and OOMs; `DefaultDispatcher` is injected via Hilt for testability.
- ✅ **Offline & Play Services Parity**: Covers both bundled offline models (Phases 1–8, 10) and on-demand / Play Services models (Phases 9, 11, 12, 14, 15).

---

## 3. Master Interview Guide Index (200+ Questions Across All Phases)

Each phase document contains **10 deep-dive technical interview questions & answers** tailored for **Senior Android Engineer** and **Android Tech Lead** interviews:

| Phase | Topic | Learning & Interview Guide |
|---|---|---|
| **0A** | Version Catalog & Gradle 9 + KSP | [Phase_0A_Version_Catalog_and_Gradle_Setup.md](Phase_0A_Version_Catalog_and_Gradle_Setup.md) |
| **0B** | Hilt DI & MVI Base Infrastructure | [Phase_0B_Hilt_and_MVI_Infrastructure.md](Phase_0B_Hilt_and_MVI_Infrastructure.md) |
| **0C** | Runtime Permission System | [Phase_0C_Permission_Handling_System.md](Phase_0C_Permission_Handling_System.md) |
| **0D** | CameraX & Image Input Pipeline | [Phase_0D_CameraX_and_Image_Input_Pipeline.md](Phase_0D_CameraX_and_Image_Input_Pipeline.md) |
| **0E** | Core UI Components & Compose Canvas | [Phase_0E_Core_UI_Components_and_Theme.md](Phase_0E_Core_UI_Components_and_Theme.md) |
| **0F** | Type-Safe Navigation & Home Dashboard | [Phase_00_Project_Foundation.md](Phase_00_Project_Foundation.md) |
| **1** | Text Recognition (OCR) | [Phase_01_Text_Recognition.md](Phase_01_Text_Recognition.md) |
| **2** | Barcode Scanning | [Phase_02_Barcode_Scanning.md](Phase_02_Barcode_Scanning.md) |
| **3** | Face Detection | [Phase_03_Face_Detection.md](Phase_03_Face_Detection.md) |
| **4** | Image Labeling | [Phase_04_Image_Labeling.md](Phase_04_Image_Labeling.md) |
| **5** | Object Detection & Tracking | [Phase_05_Object_Detection.md](Phase_05_Object_Detection.md) |
| **6** | Pose Detection | [Phase_06_Pose_Detection.md](Phase_06_Pose_Detection.md) |
| **7** | Selfie Segmentation | [Phase_07_Selfie_Segmentation.md](Phase_07_Selfie_Segmentation.md) |
| **8** | Language Identification | [Phase_08_Language_Identification.md](Phase_08_Language_Identification.md) |
| **9** | On-Device Translation | [Phase_09_Translation.md](Phase_09_Translation.md) |
| **10** | Smart Reply | [Phase_10_Smart_Reply.md](Phase_10_Smart_Reply.md) |
| **11** | Digital Ink Recognition | [Phase_11_Digital_Ink_Recognition.md](Phase_11_Digital_Ink_Recognition.md) |
| **12** | Document Scanner | [Phase_12_Document_Scanner.md](Phase_12_Document_Scanner.md) |
| **13** | Face Mesh Detection | [Phase_13_Face_Mesh_Detection.md](Phase_13_Face_Mesh_Detection.md) |
| **14** | Entity Extraction | [Phase_14_Entity_Extraction.md](Phase_14_Entity_Extraction.md) |
| **15** | Subject Segmentation | [Phase_15_Subject_Segmentation.md](Phase_15_Subject_Segmentation.md) |

---

## 4. Top 10 Cross-Cutting Tech Lead Interview Scenarios

### Scenario 1: Designing an End-to-End "Smart Receipt & Expense" Pipeline
**Question**: How would you combine multiple ML Kit APIs to scan a crumpled foreign-language receipt into structured expense fields?  
**Answer**:
1. **Document Scanner** (`SCANNER_MODE_FULL`) deskews the receipt and removes shadows.
2. **Text Recognition** extracts `TextBlock`s offline.
3. **Language ID** detects the receipt language; **On-Device Translation** translates line items if needed.
4. **Entity Extraction** pulls out `MoneyEntity` (total amount + currency), `DateTimeEntity` (purchase date), and `TYPE_ADDRESS` (merchant address).

### Scenario 2: Bundled vs Unbundled (Play Services) Decision Matrix
**Question**: Your app has a strict 15 MB APK size limit on Play Store, yet needs OCR, Barcode Scanning, and Document Scanning. How do you architect it?  
**Answer**:
Use **Play Services (unbundled)** variants (`play-services-mlkit-text-recognition`, `play-services-mlkit-barcode-scanning`, `play-services-mlkit-document-scanner`) + `ModuleInstallClient` to pre-fetch models on Wi-Fi after install, keeping APK overhead under 1 MB.

### Scenario 3: Avoiding CameraX + ML Kit OOMs on Low-RAM (2 GB) Devices
**Answer**:
- Pass `YUV_420_888` `ImageProxy` directly to `InputImage.fromMediaImage()` (zero-copy).
- Set `STRATEGY_KEEP_ONLY_LATEST` + `AtomicBoolean` guard and always close `ImageProxy` in `finally`.
- Scope ML Kit detectors to `@ViewModelScoped` and call `.close()` in `onCleared()` so models aren't kept alive across unrelated screens.

### Scenario 4: Coordinating Multiple ML Models in One Camera Session
**Answer**:
Never run 3 heavy detectors on the same frame synchronously. Run a fast **trigger** model first (e.g., `ObjectDetector` or `FaceDetector` in `FAST` mode), and only invoke heavier downstream models (e.g., `TextRecognizer` on a cropped ROI) when a target is detected.

### Scenario 5: Testing ML Kit Features in CI/CD Without Physical Devices
**Answer**:
Keep `domain/` and `presentation/` MVI contracts pure Kotlin (using domain models instead of `com.google.mlkit.*` result classes). Test all UseCases, ViewModels, and state reducers in fast JVM unit tests (`./gradlew testDebugUnitTest`), and run processor smoke tests with Robolectric or Firebase Test Lab instrumented devices.
