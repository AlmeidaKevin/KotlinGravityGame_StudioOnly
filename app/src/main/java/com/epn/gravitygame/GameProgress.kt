package com.epn.gravitygame

import android.content.Context

/**
 * Guarda el progreso del jugador (niveles superados y nivel actual) usando
 * SharedPreferences para que persista aunque se cierre la app.
 */
object GameProgress {

    private const val PREFS = "gravity_game_progress"
    private const val KEY_MAX_UNLOCKED = "max_unlocked"
    private const val KEY_CURRENT_LEVEL = "current_level"
    private const val KEY_PASSED_PREFIX = "passed_"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Nivel más alto que el jugador puede jugar (1 = solo el primer nivel disponible). */
    fun getMaxUnlocked(context: Context): Int = prefs(context).getInt(KEY_MAX_UNLOCKED, 1)

    /** Nivel en el que el jugador se quedó jugando (para el botón Continuar). */
    fun getCurrentLevel(context: Context): Int = prefs(context).getInt(KEY_CURRENT_LEVEL, 1)

    fun setCurrentLevel(context: Context, level: Int) {
        prefs(context).edit().putInt(KEY_CURRENT_LEVEL, level).apply()
    }

    fun isLevelPassed(context: Context, level: Int): Boolean =
        prefs(context).getBoolean(KEY_PASSED_PREFIX + level, false)

    fun markLevelPassed(context: Context, level: Int) {
        val prefsInstance = prefs(context)
        val editor = prefsInstance.edit()
        editor.putBoolean(KEY_PASSED_PREFIX + level, true)
        val maxUnlocked = prefsInstance.getInt(KEY_MAX_UNLOCKED, 1)
        if (level >= maxUnlocked) {
            editor.putInt(KEY_MAX_UNLOCKED, (level + 1).coerceAtMost(LevelFactory.LEVEL_COUNT))
        }
        editor.apply()
    }

    fun hasAnyProgress(context: Context): Boolean {
        for (level in 1..LevelFactory.LEVEL_COUNT) {
            if (isLevelPassed(context, level)) return true
        }
        return false
    }
}
