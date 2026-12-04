package com.thusharkh.ultraludo.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.thusharkh.ultraludo.audio.HapticsController
import com.thusharkh.ultraludo.audio.SoundController
import com.thusharkh.ultraludo.game.engine.TurnPhase
import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.settings.GameSettings
import com.thusharkh.ultraludo.settings.SettingsManager
import com.thusharkh.ultraludo.ui.components.LudoDiceView
import com.thusharkh.ultraludo.ui.navigation.Screen
import com.thusharkh.ultraludo.ui.theme.BackgroundDark
import com.thusharkh.ultraludo.ui.theme.BackgroundGradientBottom
import com.thusharkh.ultraludo.ui.theme.BackgroundGradientTop
import com.thusharkh.ultraludo.ui.theme.BorderGlass
import com.thusharkh.ultraludo.ui.theme.BorderGold
import com.thusharkh.ultraludo.ui.theme.GoldDark
import com.thusharkh.ultraludo.ui.theme.GoldLight
import com.thusharkh.ultraludo.ui.theme.GoldPrimary
import com.thusharkh.ultraludo.ui.theme.SurfaceDark
import com.thusharkh.ultraludo.ui.theme.SurfaceDarkElevated
import com.thusharkh.ultraludo.ui.theme.SurfaceGlass
import com.thusharkh.ultraludo.ui.theme.TextGold
import com.thusharkh.ultraludo.ui.theme.TextMuted
import com.thusharkh.ultraludo.ui.theme.TextPrimary
import com.thusharkh.ultraludo.ui.theme.TextSecondary

@Composable
fun GameScreen(
    gameConfig: Screen.Game,
    onBackToHome: () -> Unit
) {
    val context = LocalContext.current
    val soundController = remember { SoundController(context) }
    val hapticsController = remember { HapticsController(context) }
    val settingsManager = remember { SettingsManager(context) }
    val settings by settingsManager.settingsFlow.collectAsState(initial = GameSettings())

    LaunchedEffect(settings) {
        soundController.soundEnabled = settings.soundEnabled
        hapticsController.hapticsEnabled = settings.hapticsEnabled
    }

    DisposableEffect(Unit) {
        onDispose {
            soundController.release()
        }
    }

    val viewModel = remember(gameConfig) {
        GameViewModel(
            playerCount = gameConfig.playerCount,
            vsComputer = gameConfig.vsComputer,
            playerNames = gameConfig.playerNames,
            soundController = soundController,
            hapticsController = hapticsController
        )
    }

    // Keep controllers in sync if re-created
    viewModel.soundController = soundController
    viewModel.hapticsController = hapticsController

    val state by viewModel.gameState.collectAsState()
    val isRolling by viewModel.isRolling.collectAsState()
    val animatingToken by viewModel.animatingToken.collectAsState()
    val animatingPos by viewModel.animatingPos.collectAsState()
    val animatingHopScale by viewModel.animatingHopScale.collectAsState()

    val activePlayer = state.currentTurnPlayer
    val isComputerTurn = gameConfig.vsComputer && activePlayer != PlayerColor.RED
    val canRollDice = state.turnPhase == TurnPhase.WAITING_FOR_ROLL && !isRolling && animatingToken == null && !isComputerTurn

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(BackgroundGradientTop, BackgroundDark, BackgroundGradientBottom)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Top Bar: Back, Brand, Restart
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Exit Button
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceGlass)
                        .border(1.dp, BorderGlass, RoundedCornerShape(12.dp))
                        .clickable(onClick = onBackToHome),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = GoldLight,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Title Pill
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceGlass)
                        .border(1.dp, BorderGlass, RoundedCornerShape(14.dp))
                        .padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(activePlayer.mainColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ULTRA LUDO",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                        color = GoldLight
                    )
                }

                // Restart Match Button
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(SurfaceGlass)
                        .border(1.dp, BorderGlass, RoundedCornerShape(12.dp))
                        .clickable { viewModel.onRestart() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Restart",
                        tint = GoldLight,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // 2. Top Player Stations Row (Top-Left: RED, Top-Right: GREEN)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Top-Left: RED
                PlayerStation(
                    playerColor = PlayerColor.RED,
                    playerName = state.playerNames[PlayerColor.RED] ?: "Red",
                    finishedCount = state.tokens.count { it.playerColor == PlayerColor.RED && it.isFinished },
                    isActive = activePlayer == PlayerColor.RED,
                    isBot = false,
                    isDiceOnLeft = false,
                    diceValue = state.lastDiceRoll,
                    isRolling = isRolling,
                    canRoll = canRollDice && activePlayer == PlayerColor.RED,
                    onRollRequested = { viewModel.onRollDice() }
                )

                // Top-Right: GREEN
                if (state.activePlayers.contains(PlayerColor.GREEN)) {
                    PlayerStation(
                        playerColor = PlayerColor.GREEN,
                        playerName = state.playerNames[PlayerColor.GREEN] ?: "Green",
                        finishedCount = state.tokens.count { it.playerColor == PlayerColor.GREEN && it.isFinished },
                        isActive = activePlayer == PlayerColor.GREEN,
                        isBot = gameConfig.vsComputer,
                        isDiceOnLeft = true,
                        diceValue = state.lastDiceRoll,
                        isRolling = isRolling,
                        canRoll = canRollDice && activePlayer == PlayerColor.GREEN,
                        onRollRequested = { viewModel.onRollDice() }
                    )
                } else {
                    Spacer(modifier = Modifier.size(10.dp))
                }
            }

            // 3. The Canvas Board with Step Animations & Particle FX
            Box(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                LudoBoardView(
                    tokens = state.tokens,
                    activePlayer = activePlayer,
                    onTokenClicked = { token ->
                        if (!isComputerTurn) {
                            viewModel.onTokenSelected(token, isBotCall = false)
                        }
                    },
                    animatingToken = animatingToken,
                    animatingPos = animatingPos,
                    animatingHopScale = animatingHopScale,
                    particleSystem = viewModel.particleSystem
                )
            }

            // 4. Bottom Player Stations Row (Bottom-Left: BLUE, Bottom-Right: YELLOW)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Bottom-Left: BLUE
                if (state.activePlayers.contains(PlayerColor.BLUE)) {
                    PlayerStation(
                        playerColor = PlayerColor.BLUE,
                        playerName = state.playerNames[PlayerColor.BLUE] ?: "Blue",
                        finishedCount = state.tokens.count { it.playerColor == PlayerColor.BLUE && it.isFinished },
                        isActive = activePlayer == PlayerColor.BLUE,
                        isBot = gameConfig.vsComputer,
                        isDiceOnLeft = false,
                        diceValue = state.lastDiceRoll,
                        isRolling = isRolling,
                        canRoll = canRollDice && activePlayer == PlayerColor.BLUE,
                        onRollRequested = { viewModel.onRollDice() }
                    )
                } else {
                    Spacer(modifier = Modifier.size(10.dp))
                }

                // Bottom-Right: YELLOW
                if (state.activePlayers.contains(PlayerColor.YELLOW)) {
                    PlayerStation(
                        playerColor = PlayerColor.YELLOW,
                        playerName = state.playerNames[PlayerColor.YELLOW] ?: "Yellow",
                        finishedCount = state.tokens.count { it.playerColor == PlayerColor.YELLOW && it.isFinished },
                        isActive = activePlayer == PlayerColor.YELLOW,
                        isBot = gameConfig.vsComputer,
                        isDiceOnLeft = true,
                        diceValue = state.lastDiceRoll,
                        isRolling = isRolling,
                        canRoll = canRollDice && activePlayer == PlayerColor.YELLOW,
                        onRollRequested = { viewModel.onRollDice() }
                    )
                } else {
                    Spacer(modifier = Modifier.size(10.dp))
                }
            }

            // 5. Status & Turn Guidance Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(SurfaceGlass)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(listOf(activePlayer.lightColor, activePlayer.mainColor)),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .padding(horizontal = 14.dp, vertical = 9.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = state.statusMessage,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (state.lastDiceRoll == 6) GoldLight else TextPrimary,
                            maxLines = 1
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        val guidanceText = when {
                            animatingToken != null -> "Token advancing along track..."
                            isComputerTurn -> "${state.playerNames[activePlayer] ?: activePlayer.title} (Computer) is moving..."
                            state.turnPhase == TurnPhase.WAITING_FOR_TOKEN_SELECTION -> "Tap your glowing token on the board!"
                            canRollDice -> "Tap your dice at ${activePlayer.title} station to roll!"
                            else -> "Waiting for move..."
                        }
                        Text(
                            text = guidanceText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (canRollDice || state.turnPhase == TurnPhase.WAITING_FOR_TOKEN_SELECTION) GoldPrimary else TextMuted
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(activePlayer.mainColor.copy(alpha = 0.25f))
                            .border(1.dp, activePlayer.mainColor, RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (isComputerTurn) "BOT" else "YOU",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black,
                            color = activePlayer.lightColor,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }
        }

        // 5. Game Over / Victory Modal with Live Confetti Shower
        if (state.turnPhase == TurnPhase.GAME_OVER && state.winner != null) {
            val winner = state.winner!!

            // Background Confetti Shower
            Canvas(modifier = Modifier.fillMaxSize()) {
                viewModel.particleSystem.update(size.height)
                viewModel.particleSystem.render(this)
            }

            Dialog(onDismissRequest = { /* Require button click */ }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(28.dp))
                        .background(SurfaceDark)
                        .border(2.dp, BorderGold, RoundedCornerShape(28.dp))
                        .padding(28.dp)
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(GoldLight, GoldPrimary, GoldDark))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Trophy",
                                tint = BackgroundDark,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "CHAMPION!",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            color = GoldLight
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${state.playerNames[winner]} wins the match!",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = winner.lightColor
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.onRestart() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = GoldPrimary)
                        ) {
                            Text(
                                text = "PLAY AGAIN",
                                color = BackgroundDark,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Button(
                            onClick = onBackToHome,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceDarkElevated)
                        ) {
                            Text(
                                text = "MAIN MENU",
                                color = TextSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerStation(
    playerColor: PlayerColor,
    playerName: String,
    finishedCount: Int,
    isActive: Boolean,
    isBot: Boolean,
    isDiceOnLeft: Boolean,
    diceValue: Int?,
    isRolling: Boolean,
    canRoll: Boolean,
    onRollRequested: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if (isDiceOnLeft) Arrangement.End else Arrangement.Start
    ) {
        if (isActive && isDiceOnLeft) {
            LudoDiceView(
                diceValue = diceValue,
                playerColor = playerColor,
                isRolling = isRolling,
                canRoll = canRoll,
                onRollRequested = onRollRequested,
                diceSize = 52.dp
            )
            Spacer(modifier = Modifier.width(6.dp))
        }

        // Player Info Card
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(14.dp))
                .background(if (isActive) playerColor.mainColor.copy(alpha = 0.22f) else SurfaceGlass)
                .border(
                    width = if (isActive) 2.dp else 1.dp,
                    color = if (isActive) playerColor.mainColor else BorderGlass,
                    shape = RoundedCornerShape(14.dp)
                )
                .padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Color Pip with Avatar Icon
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(playerColor.mainColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isBot) Icons.Default.SmartToy else Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column {
                    Text(
                        text = playerName,
                        fontSize = 11.sp,
                        fontWeight = if (isActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isActive) playerColor.lightColor else TextPrimary,
                        maxLines = 1
                    )
                    Text(
                        text = "$finishedCount/4 Finished",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isActive) GoldLight else TextMuted
                    )
                }
            }
        }

        if (isActive && !isDiceOnLeft) {
            Spacer(modifier = Modifier.width(6.dp))
            LudoDiceView(
                diceValue = diceValue,
                playerColor = playerColor,
                isRolling = isRolling,
                canRoll = canRoll,
                onRollRequested = onRollRequested,
                diceSize = 52.dp
            )
        }
    }
}

