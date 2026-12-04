package com.thusharkh.ultraludo.ui.navigation

sealed class Screen {
    object Splash : Screen()
    object Home : Screen()
    data class Game(
        val playerCount: Int = 4,
        val vsComputer: Boolean = false,
        val playerNames: List<String> = listOf("Player 1", "Player 2", "Player 3", "Player 4")
    ) : Screen()
    object Rules : Screen()
    object Settings : Screen()
    object About : Screen()
}
