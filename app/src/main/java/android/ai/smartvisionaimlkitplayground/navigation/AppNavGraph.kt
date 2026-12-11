package android.ai.smartvisionaimlkitplayground.navigation

import android.ai.smartvisionaimlkitplayground.feature.barcodescanning.presentation.BarcodeScanningScreen
import android.ai.smartvisionaimlkitplayground.feature.digitalinkrec.presentation.DigitalInkScreen
import android.ai.smartvisionaimlkitplayground.feature.documentscanner.presentation.DocumentScannerScreen
import android.ai.smartvisionaimlkitplayground.feature.entityextraction.presentation.EntityExtractionScreen
import android.ai.smartvisionaimlkitplayground.feature.facedetection.presentation.FaceDetectionScreen
import android.ai.smartvisionaimlkitplayground.feature.facemesh.presentation.FaceMeshScreen
import android.ai.smartvisionaimlkitplayground.feature.home.HomeScreen
import android.ai.smartvisionaimlkitplayground.feature.home.HomeViewModel
import android.ai.smartvisionaimlkitplayground.feature.imagelabeling.presentation.ImageLabelingScreen
import android.ai.smartvisionaimlkitplayground.feature.languageid.presentation.LanguageIdScreen
import android.ai.smartvisionaimlkitplayground.feature.objectdetection.presentation.ObjectDetectionScreen
import android.ai.smartvisionaimlkitplayground.feature.posedetection.presentation.PoseDetectionScreen
import android.ai.smartvisionaimlkitplayground.feature.selfiesegmentation.presentation.SelfieSegmentationScreen
import android.ai.smartvisionaimlkitplayground.feature.smartreply.presentation.SmartReplyScreen
import android.ai.smartvisionaimlkitplayground.feature.textrecognition.presentation.TextRecognitionScreen
import android.ai.smartvisionaimlkitplayground.feature.translation.presentation.TranslationScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavGraph(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController()
) {
    val featuresByRoute = HomeViewModel.defaultFeatures.associateBy { it.route }

    NavHost(
        navController = navController,
        startDestination = Route.Home,
        modifier = modifier
    ) {
        composable<Route.Home> {
            HomeScreen(
                onNavigateToFeature = { route ->
                    navController.navigate(route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable<Route.TextRecognition> {
            TextRecognitionScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.BarcodeScanning> {
            BarcodeScanningScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.FaceDetection> {
            FaceDetectionScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.ImageLabeling> {
            ImageLabelingScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.ObjectDetection> {
            ObjectDetectionScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.PoseDetection> {
            PoseDetectionScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.SelfieSegmentation> {
            SelfieSegmentationScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.LanguageIdentification> {
            LanguageIdScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.Translation> {
            TranslationScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.SmartReply> {
            SmartReplyScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.DigitalInkRecognition> {
            DigitalInkScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.DocumentScanner> {
            DocumentScannerScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.FaceMeshDetection> {
            FaceMeshScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.EntityExtraction> {
            EntityExtractionScreen(
                onNavigateBack = { navController.navigateUp() }
            )
        }
        composable<Route.SubjectSegmentation> {
            FeaturePlaceholderScreen(
                feature = featuresByRoute.getValue(Route.SubjectSegmentation),
                onNavigateBack = { navController.navigateUp() }
            )
        }
    }
}
