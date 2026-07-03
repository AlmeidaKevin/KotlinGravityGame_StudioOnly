package com.epn.gravitygame

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import kotlin.math.max
import kotlin.math.min

class Ball(
    var position: Vector2 = Vector2(250f, 350f),
    // Tamaño original 42f, aumentado 0.5 (50%) más grande => 63f
    private val radius: Float = 63f
) {
    // Color púrpura claro para la bolita
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(196, 168, 255)
    }

    private val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(147, 97, 235)
        style = Paint.Style.STROKE
        strokeWidth = 5f
    }

    private val shinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 255, 255, 255)
    }

    fun radius(): Float = radius

    fun update(sensorX: Float, sensorY: Float, width: Int, height: Int) {
        position.x += sensorX * SPEED
        position.y += sensorY * SPEED

        // Nunca dejar que la bolita salga de los bordes de la pantalla
        position.x = max(radius, min(width - radius, position.x))
        position.y = max(radius, min(height - radius, position.y))
    }

    fun draw(canvas: Canvas) {
        canvas.drawCircle(position.x, position.y, radius, paint)
        canvas.drawCircle(position.x, position.y, radius, outlinePaint)
        canvas.drawCircle(position.x - radius / 3, position.y - radius / 3, radius / 4, shinePaint)
    }

    companion object {
        private const val SPEED = 7.5f
    }
}
