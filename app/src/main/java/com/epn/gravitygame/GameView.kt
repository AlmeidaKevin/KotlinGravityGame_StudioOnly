package com.epn.gravitygame

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.MotionEvent
import android.view.View
import kotlin.math.roundToInt
import kotlin.random.Random

enum class GameState { IDLE, PLAYING, WON }

class GameView(
    context: Context,
    private val listener: GameViewListener
) : View(context) {

    private val ball = Ball()
    private val target = Target()
    private val obstacles = mutableListOf<GameObstacle>()

    private var sensorX = 0f
    private var sensorY = 0f

    private var score = 0
    private var lives = 3
    private var catches = 0
    private var requiredCatches = 3
    private var currentLevel = 1
    private var replayMode = false

    private var state = GameState.IDLE
    private var active = false
    private var hasSession = false
    private var pendingLevelSetup = false
    private var lastUpdateNanos = 0L
    private var readyPhraseIndex = 0

    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    private val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(88, 28, 135)
        textSize = 44f
        isFakeBoldText = true
    }

    private val readyPhrases = listOf(
        "\u00a1Prep\u00e1rate para rodar!",
        "Tu bolita ya quiere avanzar.",
        "Concentraci\u00f3n y buen pulso.",
        "\u00a1A esquivar con estilo!"
    )

    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(51, 65, 85)
        textSize = 30f
    }

    private val smallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(100, 116, 139)
        textSize = 24f
    }

    private val panelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(235, 255, 255, 255)
    }

    private val panelBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(196, 168, 255)
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(226, 232, 240)
        strokeWidth = 3f
    }

    // ---------- API pública usada por MainActivity ----------

    fun currentLevelNumber(): Int = currentLevel

    /** Activa/desactiva el procesamiento del juego (se llama al mostrar/ocultar la pantalla). */
    fun setActive(value: Boolean) {
        active = value
        if (value) {
            lastUpdateNanos = System.nanoTime()
            invalidate()
        }
    }

    /**
     * Se llama cuando el jugador pulsa "Continuar/Jugar" desde inicio.
     * Si ya había una partida en curso, no la reinicia: simplemente se vuelve a mostrar
     * exactamente en el mismo instante en que se dejó (pausa real).
     */
    fun resumeOrStartCurrent() {
        if (!hasSession) {
            startLevel(GameProgress.getCurrentLevel(context))
        }
        invalidate()
    }

    /**
     * Inicia (o reinicia) un nivel específico desde cero.
     * Si el nivel ya fue superado antes, entra en modo repetición (no suma puntaje ni progreso).
     */
    fun startLevel(levelNumber: Int) {
        val clamped = levelNumber.coerceIn(1, LevelFactory.LEVEL_COUNT)
        currentLevel = clamped
        replayMode = GameProgress.isLevelPassed(context, clamped)
        if (!replayMode) {
            GameProgress.setCurrentLevel(context, clamped)
        }
        requiredCatches = LevelFactory.requiredCatches(clamped)
        catches = 0
        score = 0
        lives = 3
        state = GameState.IDLE
        hasSession = true
        readyPhraseIndex = Random.nextInt(readyPhrases.size)

        if (width > 0 && height > 0) {
            setupLevelGeometry()
        } else {
            pendingLevelSetup = true
        }
        invalidate()
    }

    // ---------- Ciclo de vida interno ----------

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (pendingLevelSetup && w > 0 && h > 0) {
            pendingLevelSetup = false
            setupLevelGeometry()
        }
    }

    private fun setupLevelGeometry() {
        ball.position.set(width / 2f, LevelFactory.PLAY_AREA_TOP + 70f)
        obstacles.clear()
        obstacles.addAll(LevelFactory.buildObstacles(currentLevel, width, height))
        relocateTarget()
    }

    private fun relocateTarget() {
        val staticRects = obstacles.filterIsInstance<StaticBarObstacle>().map { it.rect }
        target.relocate(width, height, currentLevel, ball.position, staticRects)
    }

    fun updateSensorValues(x: Float, y: Float) {
        if (!active || state != GameState.PLAYING) return
        sensorX = x
        sensorY = y
        val now = System.nanoTime()
        var dt = (now - lastUpdateNanos) / 1_000_000_000f
        if (dt < 0f) dt = 0f
        if (dt > 0.05f) dt = 0.05f
        lastUpdateNanos = now
        updateGame(dt)
        invalidate()
    }

    private fun updateGame(dtSeconds: Float) {
        ball.update(sensorX, sensorY, width, height)
        obstacles.forEach { it.update(dtSeconds) }

        if (Collision.circleWithCircle(ball.position, ball.radius(), target.position, target.radius())) {
            catches++
            if (!replayMode) score += 100
            vibrate(35)
            if (catches >= requiredCatches) {
                onLevelWon()
                return
            } else {
                relocateTarget()
            }
        }

        for (obstacle in obstacles) {
            if (obstacle.collidesWith(ball)) {
                handleDeath()
                break
            }
        }
    }

    private fun handleDeath() {
        lives--
        score = (score - 10).coerceAtLeast(0)
        vibrate(120)
        if (lives <= 0) {
            // El nivel se reinicia por completo, incluyendo las vidas.
            lives = 3
        }
        ball.position.set(width / 2f, LevelFactory.PLAY_AREA_TOP + 70f)
    }

    private fun onLevelWon() {
        state = GameState.WON
        if (!replayMode) {
            GameProgress.markLevelPassed(context, currentLevel)
            if (currentLevel < LevelFactory.LEVEL_COUNT) {
                GameProgress.setCurrentLevel(context, currentLevel + 1)
            }
        }
        listener.onGameWon(
            currentLevel,
            score,
            catches,
            currentLevel >= LevelFactory.LEVEL_COUNT,
            replayMode
        )
        invalidate()
    }

    // ---------- Dibujo ----------

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawBackground(canvas)
        target.draw(canvas)
        obstacles.forEach { it.draw(canvas) }
        ball.draw(canvas)
        drawHeader(canvas)

        if (state == GameState.IDLE) drawStartOverlay(canvas)
        if (state == GameState.WON) drawWinDim(canvas)
    }

    private fun drawBackground(canvas: Canvas) {
        canvas.drawColor(Color.rgb(248, 250, 252))
        val step = 80
        var x = 0
        while (x < width) {
            canvas.drawLine(x.toFloat(), 0f, x.toFloat(), height.toFloat(), linePaint)
            x += step
        }
        var y = 0
        while (y < height) {
            canvas.drawLine(0f, y.toFloat(), width.toFloat(), y.toFloat(), linePaint)
            y += step
        }
    }

    private fun drawHeader(canvas: Canvas) {
        val panelBottom = HEADER_HEIGHT
        canvas.drawRoundRect(24f, 24f, width - 24f, panelBottom, 28f, 28f, panelPaint)
        canvas.drawRoundRect(24f, 24f, width - 24f, panelBottom, 28f, 28f, panelBorderPaint)

        val levelLabel = if (replayMode) "Nivel $currentLevel (Repetición)" else "Nivel $currentLevel"
        canvas.drawText(levelLabel, 48f, 72f, titlePaint)
        canvas.drawText(
            "Puntaje: $score    Meta: $catches/$requiredCatches",
            48f, 116f, textPaint
        )
        canvas.drawText(
            "Vidas: $lives    X: ${ball.position.x.roundToInt()}   Y: ${ball.position.y.roundToInt()}",
            48f, 158f, textPaint
        )
    }

    private fun drawStartOverlay(canvas: Canvas) {
        val box = RectF(48f, height * 0.22f, width - 48f, height * 0.86f)
        canvas.drawRoundRect(box, 36f, 36f, panelPaint)
        var ty = box.top + 80f
        canvas.drawText("Nivel $currentLevel — Toca para iniciar", box.left + 40f, ty, titlePaint)
        ty += 64f
        canvas.drawText("Inclina el celular para mover la bolita.", box.left + 40f, ty, textPaint)
        ty += 46f
        canvas.drawText("Atrapa el punto verde $requiredCatches veces para ganar.", box.left + 40f, ty, textPaint)
        ty += 46f
        canvas.drawText("¡Cuidado! Si tocas un obstáculo o una púa,", box.left + 40f, ty, textPaint)
        ty += 42f
        canvas.drawText("pierdes una vida, reinicias el nivel", box.left + 40f, ty, textPaint)
        ty += 42f
        canvas.drawText("y se te restan 10 puntos.", box.left + 40f, ty, textPaint)
        ty += 50f
        canvas.drawText(readyPhrases[readyPhraseIndex], box.left + 40f, ty, smallPaint)
        if (replayMode) {
            ty += 50f
            canvas.drawText("Modo repetición: el puntaje no cuenta.", box.left + 40f, ty, smallPaint)
        }
    }

    private fun drawWinDim(canvas: Canvas) {
        canvas.drawColor(Color.argb(150, 15, 23, 42))
    }

    // ---------- Entrada táctil ----------

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_DOWN) {
            if (state == GameState.IDLE && !pendingLevelSetup) {
                state = GameState.PLAYING
                lastUpdateNanos = System.nanoTime()
                invalidate()
            }
            return true
        }
        return true
    }

    private fun vibrate(milliseconds: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(milliseconds)
        }
    }

    companion object {
        private const val HEADER_HEIGHT = 190f
    }
}
