package com.epn.gravitygame

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Todo obstáculo del juego sabe actualizarse (para los que se mueven),
 * detectar colisión con la bolita y dibujarse.
 */
sealed class GameObstacle {
    abstract fun update(dtSeconds: Float)
    abstract fun collidesWith(ball: Ball): Boolean
    abstract fun draw(canvas: Canvas)
}

/** Barra fija (comportamiento del obstáculo original). */
class StaticBarObstacle(val rect: RectF) : GameObstacle() {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(239, 68, 68) }

    override fun update(dtSeconds: Float) = Unit

    override fun collidesWith(ball: Ball): Boolean =
        Collision.circleWithRect(ball.position, ball.radius(), rect)

    override fun draw(canvas: Canvas) {
        canvas.drawRoundRect(rect, 22f, 22f, paint)
    }
}

enum class Axis { HORIZONTAL, VERTICAL }

/** Obstáculo rectangular que se mueve de un lado a otro en un patrón lineal. */
class LinearMovingObstacle(
    private val barWidth: Float,
    private val barHeight: Float,
    private val axis: Axis,
    private val rangeStart: Float,
    private val rangeEnd: Float,
    private val speed: Float,
    private val fixedCoord: Float
) : GameObstacle() {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(220, 38, 38) }
    val rect = RectF()
    private var pos: Float
    private var direction = 1f

    init {
        pos = rangeStart
        updateRect()
    }

    private fun updateRect() {
        if (axis == Axis.HORIZONTAL) {
            rect.set(pos, fixedCoord - barHeight / 2f, pos + barWidth, fixedCoord + barHeight / 2f)
        } else {
            rect.set(fixedCoord - barWidth / 2f, pos, fixedCoord + barWidth / 2f, pos + barHeight)
        }
    }

    override fun update(dtSeconds: Float) {
        val travel = if (axis == Axis.HORIZONTAL) barWidth else barHeight
        val maxPos = (rangeEnd - travel).coerceAtLeast(rangeStart)
        pos += direction * speed * dtSeconds
        if (pos >= maxPos) {
            pos = maxPos
            direction = -1f
        } else if (pos <= rangeStart) {
            pos = rangeStart
            direction = 1f
        }
        updateRect()
    }

    override fun collidesWith(ball: Ball): Boolean =
        Collision.circleWithRect(ball.position, ball.radius(), rect)

    override fun draw(canvas: Canvas) {
        canvas.drawRoundRect(rect, 18f, 18f, paint)
    }
}

/** Obstáculo circular que gira alrededor de un centro fijo. */
class OrbitObstacle(
    private val center: Vector2,
    private val orbitRadius: Float,
    private val objRadius: Float,
    private val angularSpeed: Float,
    startAngle: Float
) : GameObstacle() {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(190, 24, 93) }
    private val trailPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(70, 190, 24, 93)
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    val position = Vector2()
    private var angle = startAngle

    init {
        updatePosition()
    }

    private fun updatePosition() {
        position.x = center.x + orbitRadius * cos(angle)
        position.y = center.y + orbitRadius * sin(angle)
    }

    override fun update(dtSeconds: Float) {
        angle += angularSpeed * dtSeconds
        updatePosition()
    }

    override fun collidesWith(ball: Ball): Boolean =
        Collision.circleWithCircle(ball.position, ball.radius(), position, objRadius)

    override fun draw(canvas: Canvas) {
        canvas.drawCircle(center.x, center.y, orbitRadius, trailPaint)
        canvas.drawCircle(position.x, position.y, objRadius, paint)
    }
}

enum class Side { LEFT, RIGHT, TOP, BOTTOM }

/**
 * Medio círculo de púas pegado a uno de los bordes de la pantalla.
 * Es estático, pero obliga a esquivar una zona amplia del borde.
 */
class SpikeArcObstacle(
    private val side: Side,
    private val center: Vector2,
    private val arcRadius: Float,
    spikeCount: Int
) : GameObstacle() {

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(127, 29, 29) }
    private val tips = mutableListOf<Vector2>()
    private val tipHitRadius = 20f
    private val safeSpikeCount = spikeCount.coerceIn(3, 9)

    init {
        buildTips()
    }

    private fun baseAngleRange(): Pair<Float, Float> = when (side) {
        Side.LEFT -> Pair(-80f, 80f)
        Side.RIGHT -> Pair(100f, 260f)
        Side.TOP -> Pair(10f, 170f)
        Side.BOTTOM -> Pair(190f, 350f)
    }

    private fun buildTips() {
        tips.clear()
        val (startDeg, endDeg) = baseAngleRange()
        for (i in 0 until safeSpikeCount) {
            val t = if (safeSpikeCount == 1) 0.5f else i / (safeSpikeCount - 1).toFloat()
            val deg = startDeg + (endDeg - startDeg) * t
            val rad = Math.toRadians(deg.toDouble())
            val tipX = center.x + arcRadius * cos(rad).toFloat()
            val tipY = center.y + arcRadius * sin(rad).toFloat()
            tips.add(Vector2(tipX, tipY))
        }
    }

    override fun update(dtSeconds: Float) = Unit

    override fun collidesWith(ball: Ball): Boolean {
        for (tip in tips) {
            if (Collision.circleWithCircle(ball.position, ball.radius(), tip, tipHitRadius)) {
                return true
            }
        }
        return false
    }

    override fun draw(canvas: Canvas) {
        for (tip in tips) {
            val dx = tip.x - center.x
            val dy = tip.y - center.y
            val len = sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
            val dirX = dx / len
            val dirY = dy / len
            val normalX = -dirY
            val normalY = dirX
            val baseWidth = 16f
            val baseDistance = 26f
            val baseCx = tip.x - dirX * baseDistance
            val baseCy = tip.y - dirY * baseDistance

            val path = Path()
            path.moveTo(tip.x, tip.y)
            path.lineTo(baseCx + normalX * baseWidth, baseCy + normalY * baseWidth)
            path.lineTo(baseCx - normalX * baseWidth, baseCy - normalY * baseWidth)
            path.close()
            canvas.drawPath(path, paint)
        }
    }
}
