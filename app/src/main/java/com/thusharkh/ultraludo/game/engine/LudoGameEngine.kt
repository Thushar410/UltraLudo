package com.thusharkh.ultraludo.game.engine

import com.thusharkh.ultraludo.game.model.PlayerColor
import com.thusharkh.ultraludo.game.model.Token
import com.thusharkh.ultraludo.game.model.TokenState
import com.thusharkh.ultraludo.game.rules.LudoRuleConfig
import com.thusharkh.ultraludo.game.rules.LudoRules
import com.thusharkh.ultraludo.game.rules.MoveResult
import kotlin.random.Random

/**
 * Lifecycle phase of the current player's turn
 */
enum class TurnPhase {
    WAITING_FOR_ROLL,
    WAITING_FOR_TOKEN_SELECTION,
    MOVE_EXECUTED,
    GAME_OVER
}

/**
 * Immutable snapshot of the game state
 */
data class LudoGameState(
    val activePlayers: List<PlayerColor> = listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW, PlayerColor.BLUE),
    val currentTurnPlayer: PlayerColor = PlayerColor.RED,
    val turnPhase: TurnPhase = TurnPhase.WAITING_FOR_ROLL,
    val lastDiceRoll: Int? = null,
    val consecutiveSixes: Int = 0,
    val tokens: List<Token> = emptyList(),
    val legalTokens: List<Token> = emptyList(),
    val winner: PlayerColor? = null,
    val rankings: List<PlayerColor> = emptyList(),
    val statusMessage: String = "Roll the dice to start!",
    val isVsComputer: Boolean = false,
    val playerNames: Map<PlayerColor, String> = emptyMap()
)

/**
 * Deterministic Ludo Game Engine
 */
class LudoGameEngine(
    playerCount: Int = 4,
    val isVsComputer: Boolean = false,
    playerNamesList: List<String> = emptyList(),
    val config: LudoRuleConfig = LudoRuleConfig()
) {
    private val activePlayers: List<PlayerColor> = when (playerCount) {
        2 -> listOf(PlayerColor.RED, PlayerColor.YELLOW) // Opposite sides for optimal 2-player balance
        3 -> listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW)
        else -> listOf(PlayerColor.RED, PlayerColor.GREEN, PlayerColor.YELLOW, PlayerColor.BLUE)
    }

    private val playerNamesMap: Map<PlayerColor, String> = activePlayers.mapIndexed { idx, color ->
        color to (playerNamesList.getOrNull(idx) ?: "${color.title} Player")
    }.toMap()

    var state: LudoGameState = createInitialState()
        private set

    /**
     * Initializes a fresh game board
     */
    private fun createInitialState(): LudoGameState {
        val initialTokens = activePlayers.flatMap { color ->
            List(4) { id ->
                Token(
                    id = id,
                    playerColor = color,
                    state = TokenState.YARD,
                    isHighlighted = false
                )
            }
        }

        return LudoGameState(
            activePlayers = activePlayers,
            currentTurnPlayer = activePlayers.first(),
            turnPhase = TurnPhase.WAITING_FOR_ROLL,
            lastDiceRoll = null,
            consecutiveSixes = 0,
            tokens = initialTokens,
            legalTokens = emptyList(),
            winner = null,
            rankings = emptyList(),
            statusMessage = "${playerNamesMap[activePlayers.first()] ?: "Red"}'s turn to roll!",
            isVsComputer = isVsComputer,
            playerNames = playerNamesMap
        )
    }

    /**
     * Rolls the dice (supports forced values for deterministic testing)
     */
    fun rollDice(overrideValue: Int? = null): Int {
        if (state.turnPhase != TurnPhase.WAITING_FOR_ROLL || state.winner != null) {
            return state.lastDiceRoll ?: 1
        }

        val diceValue = overrideValue ?: (Random.nextInt(6) + 1)
        val isSix = diceValue == 6
        val newConsecutiveSixes = if (isSix) state.consecutiveSixes + 1 else 0

        // Rule: 3 consecutive sixes penalty
        if (newConsecutiveSixes >= config.maxConsecutiveSixes) {
            val penalizedState = state.copy(
                lastDiceRoll = diceValue,
                consecutiveSixes = 0,
                statusMessage = "3 Consecutive Sixes! Turn forfeited."
            )
            state = penalizedState
            advanceTurn()
            return diceValue
        }

        // Find legal moves for active player
        val playerTokens = state.tokens.filter { it.playerColor == state.currentTurnPlayer }
        val legalTokens = LudoRules.getLegalTokens(playerTokens, diceValue, config)

        if (legalTokens.isEmpty()) {
            // No legal moves possible
            state = state.copy(
                lastDiceRoll = diceValue,
                consecutiveSixes = newConsecutiveSixes,
                legalTokens = emptyList(),
                tokens = state.tokens.map { it.copy(isHighlighted = false) },
                statusMessage = "${state.currentTurnPlayer.title} rolled $diceValue. No legal moves."
            )
            advanceTurn()
        } else {
            // Highlight legal tokens on the board
            val legalIds = legalTokens.map { it.id }.toSet()
            val updatedTokens = state.tokens.map { token ->
                if (token.playerColor == state.currentTurnPlayer && token.id in legalIds) {
                    token.copy(isHighlighted = true)
                } else {
                    token.copy(isHighlighted = false)
                }
            }

            val highlightedLegalTokens = updatedTokens.filter {
                it.playerColor == state.currentTurnPlayer && it.id in legalIds
            }

            val isCurrentBot = isVsComputer && state.currentTurnPlayer != PlayerColor.RED
            val playerName = playerNamesMap[state.currentTurnPlayer] ?: state.currentTurnPlayer.title
            val statusMsg = if (isCurrentBot) {
                "$playerName rolled $diceValue! Computer is moving..."
            } else {
                "$playerName rolled $diceValue! Select a token to move."
            }

            state = state.copy(
                turnPhase = TurnPhase.WAITING_FOR_TOKEN_SELECTION,
                lastDiceRoll = diceValue,
                consecutiveSixes = newConsecutiveSixes,
                tokens = updatedTokens,
                legalTokens = highlightedLegalTokens,
                statusMessage = statusMsg
            )
        }

        return diceValue
    }

    /**
     * Executes movement for a selected token
     */
    fun selectToken(tokenId: Int): MoveResult {
        if (state.turnPhase != TurnPhase.WAITING_FOR_TOKEN_SELECTION || state.winner != null) {
            return MoveResult.Invalid("Not currently in token selection phase")
        }

        val diceValue = state.lastDiceRoll ?: return MoveResult.Invalid("No active dice roll")
        val tokenToMove = state.tokens.find {
            it.playerColor == state.currentTurnPlayer && it.id == tokenId
        } ?: return MoveResult.Invalid("Token not found")

        val result = LudoRules.executeMove(
            tokenToMove = tokenToMove,
            diceValue = diceValue,
            allTokens = state.tokens,
            config = config
        )

        when (result) {
            is MoveResult.Success -> {
                // Update tokens: replace moved token and reset any captured tokens
                val capturedIds = result.capturedTokens.map { it.playerColor to it.id }.toSet()
                val updatedTokens = state.tokens.map { t ->
                    if (t.playerColor == result.updatedToken.playerColor && t.id == result.updatedToken.id) {
                        result.updatedToken
                    } else if ((t.playerColor to t.id) in capturedIds) {
                        // Return captured token to yard
                        t.copy(
                            state = TokenState.YARD,
                            trackIndex = -1,
                            homePathIndex = -1,
                            stepCount = 0,
                            isHighlighted = false
                        )
                    } else {
                        t.copy(isHighlighted = false)
                    }
                }

                // Check winning condition
                val playerTokens = updatedTokens.filter { it.playerColor == state.currentTurnPlayer }
                val hasPlayerWon = playerTokens.all { it.isFinished }

                if (hasPlayerWon) {
                    val newRankings = state.rankings + state.currentTurnPlayer
                    state = state.copy(
                        tokens = updatedTokens,
                        turnPhase = TurnPhase.GAME_OVER,
                        winner = state.winner ?: state.currentTurnPlayer,
                        rankings = newRankings,
                        statusMessage = "VICTORY! ${state.playerNames[state.currentTurnPlayer]} has won the game!"
                    )
                    return result
                }

                // Determine bonus turn or advance turn
                if (result.grantsBonusTurn) {
                    state = state.copy(
                        tokens = updatedTokens,
                        turnPhase = TurnPhase.WAITING_FOR_ROLL,
                        legalTokens = emptyList(),
                        statusMessage = if (result.capturedTokens.isNotEmpty()) {
                            "Captured opponent! Bonus roll awarded to ${state.currentTurnPlayer.title}!"
                        } else {
                            "Bonus turn awarded to ${state.currentTurnPlayer.title}!"
                        }
                    )
                } else {
                    state = state.copy(
                        tokens = updatedTokens,
                        legalTokens = emptyList()
                    )
                    advanceTurn()
                }
            }
            is MoveResult.Invalid -> {
                state = state.copy(statusMessage = result.reason)
            }
        }

        return result
    }

    /**
     * Cycles turn to the next active player who has not finished all tokens
     */
    fun advanceTurn() {
        if (state.winner != null && state.activePlayers.all { p -> state.tokens.filter { it.playerColor == p }.all { it.isFinished } }) {
            state = state.copy(turnPhase = TurnPhase.GAME_OVER)
            return
        }

        val currentIndex = state.activePlayers.indexOf(state.currentTurnPlayer)
        var nextIndex = (currentIndex + 1) % state.activePlayers.size

        // Skip players who have already finished all 4 tokens
        for (i in 0 until state.activePlayers.size) {
            val candidate = state.activePlayers[nextIndex]
            val candidateFinished = state.tokens.filter { it.playerColor == candidate }.all { it.isFinished }
            if (!candidateFinished) {
                break
            }
            nextIndex = (nextIndex + 1) % state.activePlayers.size
        }

        val nextPlayer = state.activePlayers[nextIndex]
        state = state.copy(
            currentTurnPlayer = nextPlayer,
            turnPhase = TurnPhase.WAITING_FOR_ROLL,
            lastDiceRoll = null,
            consecutiveSixes = 0,
            legalTokens = emptyList(),
            tokens = state.tokens.map { it.copy(isHighlighted = false) },
            statusMessage = "${state.playerNames[nextPlayer] ?: nextPlayer.title}'s turn to roll!"
        )
    }

    /**
     * Restarts the game with fresh state
     */
    fun restart() {
        state = createInitialState()
    }
}
