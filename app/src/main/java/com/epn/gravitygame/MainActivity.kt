package com.epn.gravitygame

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import kotlin.random.Random

class MainActivity : Activity(), SensorEventListener, GameViewListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null

    private lateinit var gameView: GameView
    private lateinit var homeScreen: HomeScreen
    private lateinit var levelSelectScreen: LevelSelectScreen

    private lateinit var gameContainer: FrameLayout
    private lateinit var pauseButton: Button
    private lateinit var overlayScrim: View

    private lateinit var winOverlay: LinearLayout
    private lateinit var winTitle: TextView
    private lateinit var winSubtitle: TextView
    private lateinit var winNextButton: Button
    private lateinit var winRepeatButton: Button

    private lateinit var pauseOverlay: LinearLayout
    private lateinit var pauseSubtitle: TextView
    private lateinit var pauseContinueButton: Button
    private lateinit var pauseExitButton: Button

    private enum class Screen { HOME, LEVELS, GAME }
    private var currentScreen = Screen.HOME

    private val winPhrases = listOf(
        "Tu bolita rod\u00f3 con estilo hasta la meta.",
        "Esquivaste todo como una leyenda.",
        "\u00a1Nivel dominado sin despeinarte!",
        "La gravedad no tuvo oportunidad contra ti."
    )

    private val pausePhrases = listOf(
        "Tu bolita se qued\u00f3 flotando, esper\u00e1ndote.",
        "Respira hondo, la partida sigue aqu\u00ed.",
        "Todo en pausa: obst\u00e1culos, vidas y puntaje.",
        "Vuelve cuando quieras, nada se pierde."
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        window.setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN)

        val root = FrameLayout(this)

        gameView = GameView(this, this)

        gameContainer = FrameLayout(this)
        gameContainer.addView(
            gameView,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )

        pauseButton = UiHelpers.secondaryButton(this, "\u23F8").apply {
            setOnClickListener { showPauseOverlay() }
        }
        val pauseLp = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT,
            FrameLayout.LayoutParams.WRAP_CONTENT,
            Gravity.TOP or Gravity.END
        ).apply {
            topMargin = 40
            rightMargin = 32
        }
        gameContainer.addView(pauseButton, pauseLp)

        overlayScrim = View(this).apply {
            setBackgroundColor(Color.argb(150, 15, 23, 42))
            visibility = View.GONE
            isClickable = true
            isFocusable = true
        }
        gameContainer.addView(
            overlayScrim,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )

        buildWinOverlay()
        gameContainer.addView(
            winOverlay,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )
        winOverlay.visibility = View.GONE

        buildPauseOverlay()
        gameContainer.addView(
            pauseOverlay,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )
        pauseOverlay.visibility = View.GONE

        homeScreen = HomeScreen(
            this,
            onLevelsClick = { showLevels() },
            onPlayClick = { showGame() },
            onExitClick = { finishAffinity() }
        )

        levelSelectScreen = LevelSelectScreen(
            this,
            onHomeClick = { showHome() },
            onLevelSelected = { level ->
                gameView.startLevel(level)
                showGame()
            }
        )

        val matchParent = FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )

        root.addView(gameContainer, FrameLayout.LayoutParams(matchParent))
        root.addView(levelSelectScreen, FrameLayout.LayoutParams(matchParent))
        root.addView(homeScreen, FrameLayout.LayoutParams(matchParent))

        setContentView(root)
        showHome()

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelerometer == null) {
            Toast.makeText(this, "Este dispositivo no tiene acelerómetro", Toast.LENGTH_LONG).show()
        }
    }

    // ---------- Construcción de overlays ----------

    private fun buildWinOverlay() {
        winOverlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(56, 56, 56, 56)
            background = UiHelpers.roundedDrawable(Color.WHITE, 36f)
            elevation = 14f
        }

        winTitle = UiHelpers.titleText(this, "\uD83C\uDF89 \u00a1Felicidades, ganaste!", 24f, UiHelpers.purpleDark)
        winSubtitle = UiHelpers.bodyText(this, "", 16f)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        winRepeatButton = UiHelpers.secondaryButton(this, "\uD83D\uDD01  Repetir")
        winNextButton = UiHelpers.primaryButton(this, "\u23ED  Siguiente")

        winRepeatButton.setOnClickListener {
            gameView.startLevel(gameView.currentLevelNumber())
            hideWinOverlay()
        }
        winNextButton.setOnClickListener {
            val next = gameView.currentLevelNumber() + 1
            hideWinOverlay()
            if (next > LevelFactory.LEVEL_COUNT) {
                showHome()
            } else {
                gameView.startLevel(next)
            }
        }

        val repeatLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginEnd = 16 }
        val nextLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginStart = 16 }

        row.addView(winRepeatButton, repeatLp)
        row.addView(winNextButton, nextLp)

        val titleLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        val subtitleLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 12
            bottomMargin = 28
        }

        winOverlay.addView(winTitle, titleLp)
        winOverlay.addView(winSubtitle, subtitleLp)
        winOverlay.addView(row)
    }

    private fun buildPauseOverlay() {
        pauseOverlay = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(56, 56, 56, 56)
            background = UiHelpers.roundedDrawable(Color.WHITE, 36f)
            elevation = 14f
        }

        val pauseTitle = UiHelpers.titleText(this, "\u23F8 Juego en pausa", 23f, UiHelpers.purpleDark)
        pauseSubtitle = UiHelpers.bodyText(this, "", 15f)

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        pauseExitButton = UiHelpers.dangerButton(this, "\uD83D\uDEAA  Salir")
        pauseContinueButton = UiHelpers.primaryButton(this, "\u25B6  Continuar")

        pauseExitButton.setOnClickListener {
            hidePauseOverlay()
            showHome()
        }
        pauseContinueButton.setOnClickListener {
            hidePauseOverlay()
            gameView.setActive(true)
        }

        val exitLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginEnd = 16 }
        val continueLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { marginStart = 16 }

        row.addView(pauseExitButton, exitLp)
        row.addView(pauseContinueButton, continueLp)

        val titleLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        val subtitleLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 12
            bottomMargin = 28
        }

        pauseOverlay.addView(pauseTitle, titleLp)
        pauseOverlay.addView(pauseSubtitle, subtitleLp)
        pauseOverlay.addView(row)
    }

    private fun hideWinOverlay() {
        winOverlay.visibility = View.GONE
        overlayScrim.visibility = View.GONE
    }

    private fun hidePauseOverlay() {
        pauseOverlay.visibility = View.GONE
        overlayScrim.visibility = View.GONE
    }

    /** Pausa el juego, congela la partida y muestra el mensaje con Salir/Continuar. */
    private fun showPauseOverlay() {
        if (currentScreen != Screen.GAME) return
        if (winOverlay.visibility == View.VISIBLE) return
        gameView.setActive(false)
        pauseSubtitle.text = pausePhrases[Random.nextInt(pausePhrases.size)]
        overlayScrim.visibility = View.VISIBLE
        pauseOverlay.visibility = View.VISIBLE
    }

    // ---------- Navegación entre pantallas ----------

    private fun showHome() {
        currentScreen = Screen.HOME
        gameView.setActive(false)
        hidePauseOverlay()
        hideWinOverlay()
        gameContainer.visibility = View.GONE
        levelSelectScreen.visibility = View.GONE
        homeScreen.refresh(this)
        homeScreen.visibility = View.VISIBLE
    }

    private fun showLevels() {
        currentScreen = Screen.LEVELS
        gameView.setActive(false)
        hidePauseOverlay()
        hideWinOverlay()
        gameContainer.visibility = View.GONE
        homeScreen.visibility = View.GONE
        levelSelectScreen.refresh(this)
        levelSelectScreen.visibility = View.VISIBLE
    }

    private fun showGame() {
        currentScreen = Screen.GAME
        homeScreen.visibility = View.GONE
        levelSelectScreen.visibility = View.GONE
        gameContainer.visibility = View.VISIBLE
        gameView.resumeOrStartCurrent()
        gameView.setActive(true)
    }

    // ---------- GameViewListener ----------

    override fun onPauseRequested() {
        showPauseOverlay()
    }

    override fun onGameWon(level: Int, score: Int, catches: Int, isFinalLevel: Boolean, replayMode: Boolean) {
        winTitle.text = if (isFinalLevel) {
            "\uD83C\uDFC6 \u00a1Completaste todos los niveles!"
        } else {
            "\uD83C\uDF89 \u00a1Felicidades, ganaste!"
        }
        val phrase = winPhrases[Random.nextInt(winPhrases.size)]
        val replayNote = if (replayMode) "\n(Modo repetición: el puntaje no cuenta)" else ""
        winSubtitle.text = "Nivel $level superado — Puntaje: $score\n$phrase$replayNote"
        winNextButton.text = if (isFinalLevel) "\uD83C\uDFE0  Menú" else "\u23ED  Siguiente"
        overlayScrim.visibility = View.VISIBLE
        winOverlay.visibility = View.VISIBLE
    }

    // ---------- Ciclo de vida / sensores ----------

    override fun onResume() {
        super.onResume()
        accelerometer?.also { sensor ->
            sensorManager.registerListener(this, sensor, SensorManager.SENSOR_DELAY_GAME)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        event ?: return
        val x = -event.values[0]
        val y = event.values[1]
        gameView.updateSensorValues(x, y)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    override fun onBackPressed() {
        when {
            pauseOverlay.visibility == View.VISIBLE -> {
                hidePauseOverlay()
                showHome()
            }
            currentScreen == Screen.GAME -> showHome()
            currentScreen == Screen.LEVELS -> showHome()
            else -> super.onBackPressed()
        }
    }
}
