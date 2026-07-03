package com.epn.gravitygame

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.sqrt
import kotlin.random.Random

class Target(
    var position: Vector2 = Vector2(650f, 650f),
    private val radius: Float = 36f
) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(34, 197, 94)
    }

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(22, 101, 52)
        style = Paint.Style.STROKE
        strokeWidth = 8f
    }

    fun radius(): Float = radius

    /**
     * Reubica el punto verde. Entre más alto el nivel, aparece más lejos de la bolita
     * y en un margen más ajustado a los bordes, evitando quedar encima de obstáculos fijos.
     */
    fun relocate(
        width: Int,
        height: Int,
        level: Int = 1,
        avoid: Vector2? = null,
        staticRects: List<RectF> = emptyList()
    ) {
        if (width <= 0 || height <= 0) return

        val margin = (100 - (level - 1) * 5).coerceAtLeast(56)
        val topMargin = LevelFactory.PLAY_AREA_TOP.toInt() + 40
        val safeTop = topMargin.coerceAtMost(height - margin - 1)
        val minDistance = 200f + (level - 1) * 24f

        var bestX = position.x
        var bestY = position.y
        var bestDistance = -1f

        repeat(30) {
            val x = Random.nextInt(margin, (width - margin).coerceAtLeast(margin + 1)).toFloat()
            val y = Random.nextInt(safeTop, (height - margin).coerceAtLeast(safeTop + 1)).toFloat()

            val candidateRect = RectF(x - radius - 12f, y - radius - 12f, x + radius + 12f, y + radius + 12f)
            val overlapsObstacle = staticRects.any { RectF.intersects(it, candidateRect) }
            if (overlapsObstacle) return@repeat

            val distance = if (avoid != null) {
                val dx = x - avoid.x
                val dy = y - avoid.y
                sqrt(dx * dx + dy * dy)
            } else {
                Float.MAX_VALUE
            }

            if (distance >= minDistance) {
                position.x = x
                position.y = y
                return
            }
            if (distance > bestDistance) {
                bestDistance = distance
                bestX = x
                bestY = y
            }
        }

        // Si no se encontró un punto ideal en los intentos, se usa el mejor candidato hallado.
        position.x = bestX
        position.y = bestY
    }

    fun draw(canvas: Canvas) {
        canvas.drawCircle(position.x, position.y, radius, paint)
        canvas.drawCircle(position.x, position.y, radius + 10f, ringPaint)
    }
}
