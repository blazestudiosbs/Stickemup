package com.example.stickemup

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import android.util.Log
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.stickemup.game.engine.GameViewModel
import com.example.stickemup.game.ui.GameScreen
import com.example.stickemup.ui.screens.CreditsScreen
import com.example.stickemup.ui.screens.MenuScreen
import com.example.stickemup.ui.screens.OptionsMenuScreen
import com.example.stickemup.ui.screens.ShopScreen
import com.example.stickemup.ui.screens.UnlockDialog
import com.example.stickemup.ui.screens.WeaponSelectionScreen
import com.example.stickemup.ui.theme.StickEmUpTheme

enum class Screen {
    MENU, GAME, SHOP, WEAPON_SELECTION, OPTIONS, CREDITS
}

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StickEmUpTheme {
                val viewModel: GameViewModel = viewModel()
                var currentScreen by rememberSaveable { mutableStateOf(Screen.MENU) }
                
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    when (currentScreen) {
                        Screen.MENU -> MenuScreen(
                            onStartGame = { 
                                Log.d("STICKEMUP", "Menu: Start Game clicked")
                                viewModel.setPaused(true)
                                currentScreen = Screen.WEAPON_SELECTION 
                            },
                            onOpenShop = { 
                                currentScreen = Screen.SHOP 
                            },
                            onOpenOptions = { 
                                currentScreen = Screen.OPTIONS 
                            },
                            onOpenCredits = {
                                currentScreen = Screen.CREDITS
                            },
                            onOpenSecretLevel = {
                                Log.d("STICKEMUP", "Menu: Secret Level triggered")
                                if (viewModel.isLevelLocked(5)) {
                                    viewModel.requestUnlock()
                                } else {
                                    viewModel.jumpToLevel(5) // Index 5 is Level 6
                                    viewModel.setPaused(false)
                                    currentScreen = Screen.GAME
                                }
                            },
                            viewModel = viewModel
                        )
                        Screen.WEAPON_SELECTION -> WeaponSelectionScreen(
                            onBack = { currentScreen = Screen.MENU },
                            onStartGame = { 
                                try {
                                    Log.d("STICKEMUP_DEBUG", "WeaponSelection: DEPLOY MISSION button clicked")
                                    viewModel.resetGame()
                                    Log.d("STICKEMUP_DEBUG", "WeaponSelection: resetGame() finished, setting screen to Screen.GAME")
                                    viewModel.setPaused(false)
                                    currentScreen = Screen.GAME 
                                } catch (e: Exception) {
                                    Log.e("STICKEMUP_DEBUG", "WeaponSelection: CRASH in onStartGame lambda", e)
                                }
                            }
                        )
                        Screen.OPTIONS -> OptionsMenuScreen(
                            onBack = { currentScreen = Screen.MENU }
                        )
                        Screen.GAME -> GameScreen(
                            onBackToMenu = { 
                                viewModel.setPaused(true)
                                currentScreen = Screen.MENU 
                            },
                            viewModel = viewModel
                        )
                        Screen.SHOP -> ShopScreen(
                            onBack = { currentScreen = Screen.MENU }
                        )
                        Screen.CREDITS -> CreditsScreen(
                            onBack = { currentScreen = Screen.MENU }
                        )
                    }

                    val unlockRequested by viewModel.unlockRequested.collectAsState()
                    if (unlockRequested) {
                        UnlockDialog(
                            billing = viewModel.billing,
                            onDismiss = { viewModel.dismissUnlock() }
                        )
                    }
                }
            }
        }
    }
}
