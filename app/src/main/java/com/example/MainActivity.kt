package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ai.configureAppCheck
import com.example.data.repository.TourRepository
import com.example.ui.components.rememberTourAtmosphereController
import com.example.ui.screens.MainTourScreen
import com.example.ui.screens.StopDetailScreen
import com.example.ui.screens.StopEditorScreen
import com.example.ui.screens.WebsitePreviewScreen
import com.example.ui.theme.ElAshrafTourTheme
import com.example.ui.viewmodel.TourViewModel

const val ROUTE_MAP_TOUR = "map_tour"
const val ROUTE_STOP_DETAIL = "stop_detail/{stopId}"
const val ROUTE_STOP_EDITOR = "stop_editor?stopId={stopId}"
const val ROUTE_WEBSITE_PREVIEW = "website_preview"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        configureAppCheck(this, intent)
        enableEdgeToEdge()
        setContent {
            ElAshrafTourTheme {
                OfflineTourHost()
            }
        }
    }
}

@Composable
private fun OfflineTourHost() {
    val context = LocalContext.current
    val navController = rememberNavController()

    val tourViewModel: TourViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                TourViewModel(repository = TourRepository(app))
            }
        }
    )

    val preferences by tourViewModel.preferences.collectAsStateWithLifecycle()
    val isNarrationSpeaking by tourViewModel.isNarrationSpeaking.collectAsStateWithLifecycle()
    val isSoundtrackPausedForCapture by tourViewModel.isSoundtrackPausedForCapture.collectAsStateWithLifecycle()
    val atmosphereController = rememberTourAtmosphereController(
        context = context,
        musicEnabled = preferences.backgroundMusicEnabled,
        sfxEnabled = preferences.transitionSfxEnabled,
        isDucked = isNarrationSpeaking,
        isTemporarilyPaused = isSoundtrackPausedForCapture
    )

    NavHost(
        navController = navController,
        startDestination = ROUTE_MAP_TOUR
    ) {
        composable(ROUTE_MAP_TOUR) {
            MainTourScreen(
                viewModel = tourViewModel,
                onOpenStopDetail = { stopId ->
                    navController.navigate("stop_detail/$stopId")
                },
                onAddNewStop = {
                    navController.navigate("stop_editor")
                },
                onEditStop = { stopId ->
                    navController.navigate("stop_editor?stopId=$stopId")
                },
                onOpenWebsitePreview = {
                    navController.navigate(ROUTE_WEBSITE_PREVIEW)
                },
                onFlightTransitionStart = {
                    atmosphereController.playTransitionWhoosh()
                },
                onPreviewTransitionWhoosh = {
                    atmosphereController.playTransitionWhoosh(enabled = true)
                }
            )
        }

        composable(ROUTE_WEBSITE_PREVIEW) {
            WebsitePreviewScreen(
                viewModel = tourViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = ROUTE_STOP_DETAIL,
            arguments = listOf(navArgument("stopId") { type = NavType.StringType })
        ) { backStackEntry ->
            val stopId = backStackEntry.arguments?.getString("stopId").orEmpty()
            StopDetailScreen(
                stopId = stopId,
                viewModel = tourViewModel,
                onBack = { navController.popBackStack() },
                onEditStop = { editId ->
                    navController.navigate("stop_editor?stopId=$editId")
                }
            )
        }

        composable(
            route = ROUTE_STOP_EDITOR,
            arguments = listOf(
                navArgument("stopId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            val stopId = backStackEntry.arguments?.getString("stopId")
            StopEditorScreen(
                stopId = stopId,
                viewModel = tourViewModel,
                onBack = { navController.popBackStack() },
                onDeleted = {
                    navController.popBackStack(ROUTE_MAP_TOUR, inclusive = false)
                }
            )
        }
    }
}
