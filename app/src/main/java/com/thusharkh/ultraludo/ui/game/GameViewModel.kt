package com.thusharkh.ultraludo.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.thusharkh.ultraludo.audio.HapticsController
import com.thusharkh.ultraludo.audio.SoundController
import com.thusharkh.ultraludo.game.ai.LudoBotAI
import com.thusharkh.ultraludo.game.animation.GameParticleSystem
import com.thusharkh.ultraludo.game.animation.TokenAnimator
import com.thusharkh.ultraludo.game.engine.LudoGameEngine
import com.thusharkh.ultraludo.game.engine.LudoGameState
import com.thusharkh.ultraludo.game.engine.TurnPhase
import com.thusharkh.ultraludo.game.model.BoardPath
import com.thusharkh.ultraludo.game.model.BoardPoint
import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.game.model.Token
import com.thusharkh.ultraludo.game.rules.MoveResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.sin

class GameViewModel(
    val playerCount: Int = 4,
    val vsComputer: Boolean = false,
    val playerNames: List<String> = emptyList(),
    var soundController: SoundController? = null,
    var hapticsController: HapticsController? = null
) : ViewModel() {

    private val engine = LudoGameEngine(
        playerCount = playerCount,
        isVsComputer = vsComputer,
        playerNamesList = playerNames
    )

    private val _gameState = MutableStateFlow(engine.state)
    val gameState: StateFlow<LudoGameState> = _gameState.asStateFlow()

    private val _isRolling = MutableStateFlow(false)
    val isRolling: StateFlow<Boolean> = _isRolling.asStateFlow()

    // Animation Drivers for Step-by-Step Movement
    private val _animatingToken = MutableStateFlow<Pair<PlayerColor, Int>?>(null)
    val animatingToken: StateFlow<Pair<PlayerColor, Int>?> = _animatingToken.asStateFlow()

    private val _animatingPos = MutableStateFlow<BoardPoint?>(null)
    val animatingPos: StateFlow<BoardPoint?> = _animatingPos.asStateFlow()

    private val _animatingHopScale = MutableStateFlow(1f)
    val animatingHopScale: StateFlow<Float> = _animatingHopScale.asStateFlow()

    // Lightweight Canvas Particle FX System
    val particleSystem = GameParticleSystem()

    private var botJob: Job? = null

    init {
        checkBotTurn(engine.state)
    }

    /**
     * Triggers the physical dice roll sequence
     */
    fun onRollDice() {
        if (_isRolling.value || _animatingToken.value != null || _gameState.value.turnPhase != TurnPhase.WAITING_FOR_ROLL) {
            return
        }

        viewModelScope.launch {
            _isRolling.value = true
            soundController?.play(SoundController.SoundEffect.DICE_ROLL)
            hapticsController?.diceRoll()

            // Allow dice rotation and bounce physics animation to run for 650ms
            delay(650)

            // Evaluate dice roll in the deterministic rules engine
            engine.rollDice()
            _isRolling.value = false
            _gameState.value = engine.state

            val currentState = engine.state

            // If it's a Human turn and exactly one legal token is movable, automatically select it
            val isHumanTurn = !vsComputer || currentState.currentTurnPlayer == PlayerColor.RED
            if (isHumanTurn && currentState.turnPhase == TurnPhase.WAITING_FOR_TOKEN_SELECTION && currentState.legalTokens.size == 1) {
                val singleToken = currentState.legalTokens.first()
                delay(350)
                onTokenSelected(singleToken)
            } else {
                checkBotTurn(currentState)
            }
        }
    }

    /**
     * Executes move with step-by-step jumping animation along the track
     */
    fun onTokenSelected(token: Token, isBotCall: Boolean = false) {
        if (_isRolling.value || _animatingToken.value != null || _gameState.value.turnPhase != TurnPhase.WAITING_FOR_TOKEN_SELECTION) {
            return
        }

        val isBotTurn = vsComputer && _gameState.value.currentTurnPlayer != PlayerColor.RED
        // Strictly prevent human taps from moving computer tokens
        if (isBotTurn && !isBotCall) {
            return
        }

        // Only allow moving tokens belonging to the current player that are in the legal moves list
        val isLegal = _gameState.value.legalTokens.any { it.id == token.id && it.playerColor == token.playerColor }
        if (token.playerColor != _gameState.value.currentTurnPlayer || !isLegal) {
            return
        }

        val diceValue = _gameState.value.lastDiceRoll ?: return
        hapticsController?.click()

        viewModelScope.launch {
            // 1. Calculate the exact sequence of waypoints for the path
            val waypoints = TokenAnimator.calculateMoveWaypoints(token, diceValue)
            _animatingToken.value = Pair(token.playerColor, token.id)

            // 2. Smoothly animate between each waypoint
            for (w in 0 until waypoints.size - 1) {
                val from = waypoints[w]
                val to = waypoints[w + 1]

                // Play hop sound effect per cell step
                soundController?.play(SoundController.SoundEffect.TOKEN_HOP, 0.65f)

                // Sub-frame interpolation for 60 FPS fluidity
                val subSteps = 5
                for (s in 1..subSteps) {
                    val t = s / subSteps.toFloat()
                    val curX = from.x + (to.x - from.x) * t
                    val curY = from.y + (to.y - from.y) * t
                    // Parabolic jumping arc
                    val hop = 1.0f + 0.32f * sin(t * Math.PI.toFloat())

                    _animatingPos.value = BoardPoint(curX, curY)
                    _animatingHopScale.value = hop
                    delay(22) // ~110ms total per cell
                }
            }

            // 3. Complete the move inside the rules engine
            val result = engine.selectToken(token.id)

            // 4. Trigger Audio & Particle FX
            if (result is MoveResult.Success) {
                val destPixel = BoardPath.getTokenBoardPosition(result.updatedToken)
                val approxPixelX = destPixel.x * 24f
                val approxPixelY = destPixel.y * 24f

                if (result.capturedTokens.isNotEmpty()) {
                    // Audio & Haptic Impact on capture
                    soundController?.play(SoundController.SoundEffect.TOKEN_CAPTURE)
                    hapticsController?.capture()
                    particleSystem.spawnCaptureSparks(approxPixelX, approxPixelY, token.playerColor.mainColor)
                    delay(250)
                }

                if (result.reachedHome) {
                    // Golden starburst on center finish
                    soundController?.play(SoundController.SoundEffect.WIN_FANFARE, 0.8f)
                    particleSystem.spawnHomeFinishStarburst(approxPixelX, approxPixelY)
                    delay(200)
                }

                if (engine.state.winner != null) {
                    // Fullscreen celebration fanfare and confetti
                    soundController?.play(SoundController.SoundEffect.WIN_FANFARE)
                    hapticsController?.victory()
                    particleSystem.spawnVictoryConfetti(1080f)
                }
            }

            // 5. Clean up animation drivers and commit state
            _animatingToken.value = null
            _animatingPos.value = null
            _animatingHopScale.value = 1f
            _gameState.value = engine.state

            // Check if next turn belongs to computer AI bot
            checkBotTurn(engine.state)
        }
    }

    /**
     * Checks if current turn is a Computer Bot and triggers automated turn
     */
    private fun checkBotTurn(state: LudoGameState) {
        if (!vsComputer || state.currentTurnPlayer == PlayerColor.RED || state.winner != null) {
            return
        }

        botJob?.cancel()
        botJob = viewModelScope.launch {
            if (state.turnPhase == TurnPhase.WAITING_FOR_ROLL && !_isRolling.value && _animatingToken.value == null) {
                delay(750) // Natural thinking pause before bot rolls
                onRollDice()
            } else if (state.turnPhase == TurnPhase.WAITING_FOR_TOKEN_SELECTION && state.legalTokens.isNotEmpty() && _animatingToken.value == null) {
                delay(550) // Bot evaluates optimal move
                val dice = state.lastDiceRoll ?: return@launch
                val bestToken = LudoBotAI.selectBestMove(state, state.legalTokens, dice)
                if (bestToken != null) {
                    onTokenSelected(bestToken, isBotCall = true)
                }
            }
        }
    }

    /**
     * Restarts match with fresh board
     */
    fun onRestart() {
        botJob?.cancel()
        engine.restart()
        _isRolling.value = false
        _animatingToken.value = null
        _animatingPos.value = null
        _animatingHopScale.value = 1f
        _gameState.value = engine.state
        checkBotTurn(engine.state)
    }

    override fun onCleared() {
        super.onCleared()
        botJob?.cancel()
    }
}
