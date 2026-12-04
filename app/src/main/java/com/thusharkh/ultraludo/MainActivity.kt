package com.thusharkh.ultraludo

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thusharkh.ultraludo.audio.HapticsController
import com.thusharkh.ultraludo.settings.GameSettings
import com.thusharkh.ultraludo.settings.SettingsManager
import kotlinx.coroutines.launch
import com.thusharkh.ultraludo.ui.game.GameScreen
import com.thusharkh.ultraludo.ui.home.HomeScreen
import com.thusharkh.ultraludo.ui.navigation.Screen
import com.thusharkh.ultraludo.ui.splash.SplashScreen
import com.thusharkh.ultraludo.ui.theme.BackgroundDark
import com.thusharkh.ultraludo.ui.theme.BorderGlass
import com.thusharkh.ultraludo.ui.theme.BorderGold
import com.thusharkh.ultraludo.ui.theme.GoldDark
import com.thusharkh.ultraludo.ui.theme.GoldLight
import com.thusharkh.ultraludo.ui.theme.GoldPrimary
import com.thusharkh.ultraludo.ui.theme.LudoBlue
import com.thusharkh.ultraludo.ui.theme.LudoGreen
import com.thusharkh.ultraludo.ui.theme.LudoRed
import com.thusharkh.ultraludo.ui.theme.LudoYellow
import com.thusharkh.ultraludo.ui.theme.SurfaceDark
import com.thusharkh.ultraludo.ui.theme.SurfaceDarkElevated
import com.thusharkh.ultraludo.ui.theme.SurfaceGlass
import com.thusharkh.ultraludo.ui.theme.TextMuted
import com.thusharkh.ultraludo.ui.theme.TextPrimary
import com.thusharkh.ultraludo.ui.theme.TextSecondary
import com.thusharkh.ultraludo.ui.theme.UltraLudoTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            UltraLudoTheme {
                UltraLudoApp()
            }
        }
    }
}

@Composable
fun UltraLudoApp() {
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Splash) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        Crossfade(
            targetState = currentScreen,
            animationSpec = tween(350),
            label = "ScreenTransition"
        ) { screen ->
            when (screen) {
                is Screen.Splash -> {
                    SplashScreen(
                        onSplashFinished = {
                            currentScreen = Screen.Home
                        }
                    )
                }
                is Screen.Home -> {
                    HomeScreen(
                        onStartGame = { count, vsComp, names ->
                            currentScreen = Screen.Game(
                                playerCount = count,
                                vsComputer = vsComp,
                                playerNames = names
                            )
                        },
                        onNavigateSettings = {
                            currentScreen = Screen.Settings
                        }
                    )
                }
                is Screen.Game -> {
                    GameScreen(
                        gameConfig = screen,
                        onBackToHome = { currentScreen = Screen.Home }
                    )
                }
                is Screen.Rules -> {
                    currentScreen = Screen.Home
                }
                is Screen.Settings -> {
                    SettingsScreen(
                        onBackToHome = { currentScreen = Screen.Home }
                    )
                }
                is Screen.About -> {
                    currentScreen = Screen.Home
                }
            }
        }
    }
}

@Composable
private fun GamePreparationScreen(
    gameConfig: Screen.Game,
    onBackToHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = if (gameConfig.vsComputer) "VS COMPUTER MATCH" else "LOCAL MULTIPLAYER",
            fontSize = 22.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GoldLight,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = "${gameConfig.playerCount} Players Configured",
            fontSize = 14.sp,
            color = TextMuted
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Players Cards
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(SurfaceGlass)
                .border(1.dp, BorderGold.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                val colors = listOf(LudoRed, LudoGreen, LudoYellow, LudoBlue).take(gameConfig.playerCount)
                gameConfig.playerNames.take(gameConfig.playerCount).forEachIndexed { i, name ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(colors[i])
                        )
                        Spacer(modifier = Modifier.padding(horizontal = 6.dp))
                        Text(
                            text = name,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = TextPrimary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Board & Rules Engine Ready for Stage 3 & 4",
            fontSize = 12.sp,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = onBackToHome,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
        ) {
            Text(
                text = "RETURN TO MAIN MENU",
                color = BackgroundDark,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun SettingsScreen(
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val scope = rememberCoroutineScope()
    val settings by settingsManager.settingsFlow.collectAsState(initial = GameSettings())
    val hapticsController = remember { HapticsController(context) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = "SETTINGS",
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = GoldLight,
                letterSpacing = 2.sp
            )
            Text(
                text = "Audio & Gameplay Preferences",
                fontSize = 13.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(30.dp))

            // Settings List
            SettingsToggleRow(
                title = "Sound Effects",
                description = "Dice rolls, captures, and movement sounds",
                checked = settings.soundEnabled,
                onCheckedChange = {
                    hapticsController.click()
                    scope.launch { settingsManager.setSoundEnabled(it) }
                }
            )
            Spacer(modifier = Modifier.height(14.dp))
            SettingsToggleRow(
                title = "Background Music",
                description = "Ambient luxury soundtrack",
                checked = settings.musicEnabled,
                onCheckedChange = {
                    hapticsController.click()
                    scope.launch { settingsManager.setMusicEnabled(it) }
                }
            )
            Spacer(modifier = Modifier.height(14.dp))
            SettingsToggleRow(
                title = "Haptic Vibration",
                description = "Tactile feedback for button taps and dice landings",
                checked = settings.hapticsEnabled,
                onCheckedChange = {
                    hapticsController.click()
                    scope.launch { settingsManager.setHapticsEnabled(it) }
                }
            )
            Spacer(modifier = Modifier.height(14.dp))
            SettingsToggleRow(
                title = "High Quality Animations",
                description = "60 FPS Canvas particles and dynamic glowing effects",
                checked = settings.highQualityAnim,
                onCheckedChange = {
                    hapticsController.click()
                    scope.launch { settingsManager.setHighQualityAnim(it) }
                }
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    hapticsController.click()
                    onBackToHome()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
            ) {
                Text(
                    text = "SAVE & BACK TO MENU",
                    color = BackgroundDark,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 1.sp
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(SurfaceGlass)
            .border(1.dp, BorderGlass, RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = BackgroundDark,
                    checkedTrackColor = GoldPrimary,
                    uncheckedThumbColor = TextMuted,
                    uncheckedTrackColor = SurfaceDarkElevated
                )
            )
        }
    }
}
