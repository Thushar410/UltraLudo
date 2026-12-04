package com.thusharkh.ultraludo.ui.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.MusicOff
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.automirrored.filled.VolumeMute
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thusharkh.ultraludo.audio.HapticsController
import com.thusharkh.ultraludo.audio.SoundController
import com.thusharkh.ultraludo.settings.GameSettings
import com.thusharkh.ultraludo.settings.SettingsManager
import kotlinx.coroutines.launch
import com.thusharkh.ultraludo.ui.components.AboutDeveloperModal
import com.thusharkh.ultraludo.ui.components.DecorativeBoardPreview
import com.thusharkh.ultraludo.ui.components.LudoTokenView
import com.thusharkh.ultraludo.ui.components.PlayerRealm
import com.thusharkh.ultraludo.ui.components.PlayerSelectModal
import com.thusharkh.ultraludo.ui.components.PremiumMenuButton
import com.thusharkh.ultraludo.ui.components.RulesModal
import com.thusharkh.ultraludo.ui.theme.BackgroundDark
import com.thusharkh.ultraludo.ui.theme.BackgroundGradientBottom
import com.thusharkh.ultraludo.ui.theme.BackgroundGradientTop
import com.thusharkh.ultraludo.ui.theme.BorderGlass
import com.thusharkh.ultraludo.ui.theme.BorderGold
import com.thusharkh.ultraludo.ui.theme.GoldDark
import com.thusharkh.ultraludo.ui.theme.GoldLight
import com.thusharkh.ultraludo.ui.theme.GoldPrimary
import com.thusharkh.ultraludo.ui.theme.LudoBlue
import com.thusharkh.ultraludo.ui.theme.LudoGreen
import com.thusharkh.ultraludo.ui.theme.LudoRed
import com.thusharkh.ultraludo.ui.theme.LudoYellow
import com.thusharkh.ultraludo.ui.theme.SurfaceDarkElevated
import com.thusharkh.ultraludo.ui.theme.SurfaceGlass
import com.thusharkh.ultraludo.ui.theme.TextMuted
import com.thusharkh.ultraludo.ui.theme.TextPrimary
import com.thusharkh.ultraludo.ui.theme.TextSecondary

@Composable
fun HomeScreen(
    onStartGame: (playerCount: Int, vsComputer: Boolean, playerNames: List<String>) -> Unit,
    onNavigateSettings: () -> Unit
) {
    val context = LocalContext.current
    val settingsManager = remember { SettingsManager(context) }
    val scope = rememberCoroutineScope()
    val settings by settingsManager.settingsFlow.collectAsState(initial = GameSettings())
    val soundController = remember { SoundController(context) }
    val hapticsController = remember { HapticsController(context) }

    // Dialog States
    var showPlayerSelect by remember { mutableStateOf(false) }
    var isVsComputerSelected by remember { mutableStateOf(false) }
    var showRulesModal by remember { mutableStateOf(false) }
    var showAboutModal by remember { mutableStateOf(false) }

    val isSoundEnabled = settings.soundEnabled
    val isMusicEnabled = settings.musicEnabled

    // Ambient background animation
    val infiniteTransition = rememberInfiniteTransition(label = "HomeAmbient")
    val floatY by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "TokenFloat"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BackgroundGradientTop, BackgroundDark, BackgroundGradientBottom)
                )
            )
    ) {
        // Subtle ambient light particles in background
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0x22FFD700), Color.Transparent),
                    center = Offset(size.width * 0.5f, size.height * 0.28f),
                    radius = size.width * 0.7f
                ),
                radius = size.width * 0.7f,
                center = Offset(size.width * 0.5f, size.height * 0.28f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. Top Bar with Brand & Audio Toggles
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Brand pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceGlass)
                        .border(1.dp, BorderGlass, RoundedCornerShape(12.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(GoldPrimary)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ULTRA LUDO",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = TextPrimary
                    )
                }

                // Audio Quick Controls
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Sound FX Toggle
                    QuickIconButton(
                        icon = if (isSoundEnabled) Icons.AutoMirrored.Filled.VolumeUp else Icons.AutoMirrored.Filled.VolumeMute,
                        isActive = isSoundEnabled,
                        onClick = {
                            hapticsController.click()
                            scope.launch { settingsManager.setSoundEnabled(!isSoundEnabled) }
                        }
                    )
                    // Music Toggle
                    QuickIconButton(
                        icon = if (isMusicEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                        isActive = isMusicEnabled,
                        onClick = {
                            hapticsController.click()
                            scope.launch { settingsManager.setMusicEnabled(!isMusicEnabled) }
                        }
                    )
                    // Settings
                    QuickIconButton(
                        icon = Icons.Default.Settings,
                        isActive = false,
                        onClick = {
                            hapticsController.click()
                            onNavigateSettings()
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // 2. Hero Board Preview with 4 Floating Realm Tokens
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                // Center Board Preview
                DecorativeBoardPreview()

                // 4 Floating Realm Tokens orbiting the board preview
                // Red Token (Top Left)
                LudoTokenView(
                    realm = PlayerRealm.RED,
                    size = 38.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 6.dp, y = (6f + floatY).dp)
                )
                // Green Token (Top Right)
                LudoTokenView(
                    realm = PlayerRealm.GREEN,
                    size = 38.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = (-6).dp, y = (6f - floatY).dp)
                )
                // Yellow Token (Bottom Right)
                LudoTokenView(
                    realm = PlayerRealm.YELLOW,
                    size = 38.dp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = (-6).dp, y = ((-6f) + floatY).dp)
                )
                // Blue Token (Bottom Left)
                LudoTokenView(
                    realm = PlayerRealm.BLUE,
                    size = 38.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = 6.dp, y = ((-6f) - floatY).dp)
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Subtitle
            Text(
                text = "SELECT GAME MODE",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(14.dp))

            // 3. Action Menu Buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Play Now (Quick Start)
                PremiumMenuButton(
                    title = "PLAY NOW",
                    subtitle = "Instant 4-Player Classic Battle",
                    icon = Icons.Default.PlayArrow,
                    accentColor = GoldPrimary,
                    onClick = {
                        onStartGame(4, false, listOf("Player 1", "Player 2", "Player 3", "Player 4"))
                    }
                )

                // Local Multiplayer
                PremiumMenuButton(
                    title = "LOCAL MULTIPLAYER",
                    subtitle = "Pass & Play with Friends on 1 Device",
                    icon = Icons.Default.Person,
                    accentColor = LudoBlue,
                    onClick = {
                        isVsComputerSelected = false
                        showPlayerSelect = true
                    }
                )

                // Play vs Computer
                PremiumMenuButton(
                    title = "PLAY VS COMPUTER",
                    subtitle = "Challenge Smart AI Bot Opponents",
                    icon = Icons.Default.SmartToy,
                    accentColor = LudoGreen,
                    onClick = {
                        isVsComputerSelected = true
                        showPlayerSelect = true
                    }
                )

                // Game Rules
                PremiumMenuButton(
                    title = "GAME RULES",
                    subtitle = "Learn Movement, Stars & Winning",
                    icon = Icons.Default.Info,
                    accentColor = LudoYellow,
                    onClick = { showRulesModal = true }
                )

                // About Developer
                PremiumMenuButton(
                    title = "ABOUT DEVELOPER",
                    subtitle = "Developed by Thushar K H",
                    icon = Icons.Default.Info,
                    accentColor = GoldLight,
                    onClick = { showAboutModal = true }
                )
            }

            Spacer(modifier = Modifier.height(26.dp))

            // 4. Developer Branding Footer
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceGlass)
                    .border(1.dp, BorderGold.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
                    .clickable { showAboutModal = true }
                    .padding(vertical = 12.dp, horizontal = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "ULTRA LUDO",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Developed by Thushar K H",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 1.sp,
                        color = GoldLight
                    )
                }
            }
        }

        // Modals
        if (showPlayerSelect) {
            PlayerSelectModal(
                isVsComputer = isVsComputerSelected,
                onDismiss = { showPlayerSelect = false },
                onStartMatch = { count, vsComp, names ->
                    showPlayerSelect = false
                    onStartGame(count, vsComp, names)
                }
            )
        }

        if (showRulesModal) {
            RulesModal(onDismiss = { showRulesModal = false })
        }

        if (showAboutModal) {
            AboutDeveloperModal(onDismiss = { showAboutModal = false })
        }
    }
}

@Composable
private fun QuickIconButton(
    icon: ImageVector,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (isActive) SurfaceDarkElevated else Color(0x22131D31))
            .border(
                1.dp,
                if (isActive) GoldPrimary.copy(alpha = 0.5f) else BorderGlass,
                RoundedCornerShape(10.dp)
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isActive) GoldPrimary else TextMuted,
            modifier = Modifier.size(18.dp)
        )
    }
}
