package com.epn.gravitygame

interface GameViewListener {
    /** El jugador tocó el botón de pausa dentro del juego. */
    fun onPauseRequested()

    /** El jugador ganó el nivel actual. */
    fun onGameWon(level: Int, score: Int, catches: Int, isFinalLevel: Boolean, replayMode: Boolean)
}
