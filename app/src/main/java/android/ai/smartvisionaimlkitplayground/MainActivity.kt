package android.ai.smartvisionaimlkitplayground

import android.ai.smartvisionaimlkitplayground.navigation.AppNavGraph
import android.ai.smartvisionaimlkitplayground.ui.theme.SmartVisionAIMLKitPlaygroundTheme
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SmartVisionAIMLKitPlaygroundTheme {
                AppNavGraph()
            }
        }
    }
}
