package com.epn.gravitygame

import android.graphics.RectF
import kotlin.random.Random

/**
 * Genera los obstáculos de cada nivel de forma aleatoria, aumentando
 * la dificultad (cantidad y velocidad de obstáculos) según el número de nivel.
 */
object LevelFactory {

    const val LEVEL_COUNT = 10

    // Debe coincidir con el área que GameView reserva para el panel superior.
    const val PLAY_AREA_TOP = 210f
    private const val PLAY_AREA_BOTTOM_MARGIN = 40f

    /** Cuántas veces hay que atrapar el punto verde para ganar el nivel. */
    fun requiredCatches(level: Int): Int = 3 + (level - 1) / 3

    fun buildObstacles(level: Int, width: Int, height: Int): List<GameObstacle> {
        val obstacles = mutableListOf<GameObstacle>()
        if (width <= 0 || height <= 0) return obstacles

        val rnd = Random(System.nanoTime())
        val w = width.toFloat()
        val h = height.toFloat()
        val playTop = PLAY_AREA_TOP
        val playBottom = h - PLAY_AREA_BOTTOM_MARGIN
        val playHeight = (playBottom - playTop).coerceAtLeast(260f)

        val difficulty = (level - 1).coerceIn(0, LEVEL_COUNT - 1)
        val staticBars = 2 + difficulty / 2
        val linearObstacles = 1 + difficulty / 2
        val orbitObstacles = difficulty / 2
        val spikeSideCount = (1 + difficulty / 2).coerceAtMost(4)
        val speedMultiplier = 1f + difficulty * 0.15f

        val bandCount = (staticBars + linearObstacles + orbitObstacles).coerceAtLeast(1)
        val bandHeight = playHeight / (bandCount + 1)
        var bandIndex = 1

        repeat(staticBars) {
            val bandY = playTop + bandHeight * bandIndex
            bandIndex++
            val barWidth = w * (0.26f + rnd.nextFloat() * 0.16f)
            val startX = rnd.nextFloat() * (w - barWidth)
            val rect = RectF(startX, bandY - 14f, startX + barWidth, bandY + 14f)
            obstacles.add(StaticBarObstacle(rect))
        }

        repeat(linearObstacles) {
            val bandY = playTop + bandHeight * bandIndex
            bandIndex++
            val horizontal = rnd.nextBoolean()
            if (horizontal) {
                val barWidth = w * 0.22f
                val rangeStart = w * 0.08f
                val rangeEnd = w * 0.92f
                val speed = (120f + rnd.nextFloat() * 90f) * speedMultiplier
                obstacles.add(
                    LinearMovingObstacle(barWidth, 32f, Axis.HORIZONTAL, rangeStart, rangeEnd, speed, bandY)
                )
            } else {
                val barHeight = h * 0.18f
                val rangeStart = (bandY - bandHeight * 0.45f).coerceAtLeast(playTop)
                val rangeEnd = (bandY + bandHeight * 0.45f).coerceAtMost(playBottom - barHeight)
                val fixedX = w * (0.22f + rnd.nextFloat() * 0.56f)
                val speed = (100f + rnd.nextFloat() * 70f) * speedMultiplier
                if (rangeEnd > rangeStart) {
                    obstacles.add(
                        LinearMovingObstacle(32f, barHeight, Axis.VERTICAL, rangeStart, rangeEnd, speed, fixedX)
                    )
                }
            }
        }

        repeat(orbitObstacles) {
            val bandY = playTop + bandHeight * bandIndex
            bandIndex++
            val centerX = w * (0.3f + rnd.nextFloat() * 0.4f)
            val orbitRadius = 60f + rnd.nextFloat() * 40f
            val angularSpeed = (1.2f + rnd.nextFloat() * 0.9f) * speedMultiplier
            obstacles.add(
                OrbitObstacle(
                    Vector2(centerX, bandY),
                    orbitRadius,
                    22f,
                    angularSpeed,
                    rnd.nextFloat() * 6.28f
                )
            )
        }

        val sides = listOf(Side.LEFT, Side.RIGHT, Side.TOP, Side.BOTTOM).shuffled(rnd).take(spikeSideCount)
        sides.forEach { side ->
            val spikeCount = 4 + difficulty / 2
            val center = when (side) {
                Side.LEFT -> Vector2(0f, playTop + playHeight * (0.3f + rnd.nextFloat() * 0.4f))
                Side.RIGHT -> Vector2(w, playTop + playHeight * (0.3f + rnd.nextFloat() * 0.4f))
                Side.TOP -> Vector2(w * (0.3f + rnd.nextFloat() * 0.4f), playTop)
                Side.BOTTOM -> Vector2(w * (0.3f + rnd.nextFloat() * 0.4f), playBottom)
            }
            val radius = 70f + rnd.nextFloat() * 30f
            obstacles.add(SpikeArcObstacle(side, center, radius, spikeCount))
        }

        return obstacles
    }
}
