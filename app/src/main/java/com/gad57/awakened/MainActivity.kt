package com.gad57.awakened

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.gad57.awakened.data.SessionManager
import com.gad57.awakened.ui.GameScreen
import com.gad57.awakened.ui.MainMenuScreen
import com.gad57.awakened.ui.SplashScreen
import com.gad57.awakened.ui.theme.AwakenedTheme
import com.gad57.awakened.utils.SoundManager
import com.gad57.awakened.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    private val viewModel by lazy { GameViewModel() }
    private lateinit var sessionManager: SessionManager
    private lateinit var soundManager: SoundManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        sessionManager = SessionManager(this)
        viewModel.setSessionManager(sessionManager)

        soundManager = SoundManager(this)
        soundManager.setVolume(0.4f)
        viewModel.setSoundManager(soundManager)

        soundManager.playTrack(R.raw.menu_theme)

        setContent {
            AwakenedTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var showSplash by remember { mutableStateOf(true) }

                    if (showSplash) {
                        SplashScreen(
                            onTimeout = { showSplash = false }
                        )
                    } else {
                        AppNavigation(viewModel, soundManager)
                    }
                }
            }
        }
    }

    override fun onPause() {
        super.onPause()
        soundManager.pause()
    }

    override fun onResume() {
        super.onResume()
        soundManager.resume()
    }

    override fun onDestroy() {
        super.onDestroy()
        soundManager.stop()
    }
}

@Composable
fun AppNavigation(
    viewModel: GameViewModel,
    soundManager: SoundManager
) {
    val navController = rememberNavController()
    val hasSavedGame = viewModel.hasSavedGame()

    NavHost(
        navController = navController,
        startDestination = "main_menu"
    ) {
        composable("main_menu") {
            MainMenuScreen(
                onStartGame = {
                    viewModel.startGame()
                    soundManager.playTrack(R.raw.act1_ambient)
                    navController.navigate("game_screen")
                },
                onLoadGame = { sessionId ->
                    viewModel.loadGame(sessionId)
                    val currentTurn = viewModel.getCurrentTurn()
                    when (currentTurn) {
                        in 0..20 -> soundManager.playTrack(R.raw.act1_ambient)
                        in 21..45 -> soundManager.playTrack(R.raw.act2_tension)
                        in 46..75 -> soundManager.playTrack(R.raw.act3_epic)
                        else -> soundManager.playTrack(R.raw.act4_final)
                    }
                    navController.navigate("game_screen")
                },
                onContinueGame = {
                    val sessionId = viewModel.getCurrentSessionId()
                    if (sessionId != null) {
                        viewModel.loadGame(sessionId)
                        val currentTurn = viewModel.getCurrentTurn()
                        when (currentTurn) {
                            in 0..20 -> soundManager.playTrack(R.raw.act1_ambient)
                            in 21..45 -> soundManager.playTrack(R.raw.act2_tension)
                            in 46..75 -> soundManager.playTrack(R.raw.act3_epic)
                            else -> soundManager.playTrack(R.raw.act4_final)
                        }
                        navController.navigate("game_screen")
                    }
                },
                hasSavedGame = hasSavedGame
            )
        }

        composable("game_screen") {
            GameScreen(
                viewModel = viewModel,
                onBack = {
                    soundManager.playTrack(R.raw.menu_theme)
                    navController.popBackStack()
                }
            )
        }
    }
}