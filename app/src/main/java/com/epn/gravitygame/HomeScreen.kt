package com.epn.gravitygame

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Pantalla de inicio: mascota + nombre del juego + instrucciones con personalidad
 * y 3 botones (Niveles, Continuar/Jugar, Salir).
 */
class HomeScreen(
    context: Context,
    private val onLevelsClick: () -> Unit,
    private val onPlayClick: () -> Unit,
    private val onExitClick: () -> Unit
) : FrameLayout(context) {

    private val continueButton: Button
    private val taglineView: TextView

    init {
        background = UiHelpers.screenGradient(Color.rgb(237, 233, 254), Color.rgb(248, 250, 252))

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(72, 40, 72, 60)
        }

        // Mascota: una bolita púrpura gigante con su brillo, igual a la del juego.
        val mascot = FrameLayout(context).apply {
            background = UiHelpers.ringDrawable(UiHelpers.ballPurple, UiHelpers.purple, 6)
        }
        val shine = FrameLayout(context).apply {
            background = UiHelpers.circleDrawable(Color.argb(190, 255, 255, 255))
        }
        val shineLp = FrameLayout.LayoutParams(34, 34, Gravity.TOP or Gravity.START).apply {
            topMargin = 26
            leftMargin = 26
        }
        mascot.addView(shine, shineLp)
        val mascotLp = LinearLayout.LayoutParams(150, 150).apply { bottomMargin = 24 }

        val title = UiHelpers.titleText(context, "Gravity Ball Kotlin", 34f, UiHelpers.purpleDark)
        taglineView = UiHelpers.bodyText(
            context,
            "\u00A1Inclina, esquiva y atrapa tu camino a la victoria!",
            16f,
            UiHelpers.purple
        )

        val subtitle = UiHelpers.bodyText(
            context,
            "C\u00f3mo jugar:\nInclina el celular para mover la bolita.\n" +
                "Atrapa los puntos verdes para sumar puntos.\n" +
                "\u00a1Cuidado! Si tocas un obst\u00e1culo o una p\u00faa,\n" +
                "pierdes una vida y reinicias el nivel.",
            15f
        )

        val levelsButton = UiHelpers.secondaryButton(context, "\uD83D\uDCCB  Niveles")
        val playButton = UiHelpers.primaryButton(context, "\u25B6  Jugar")
        val exitButton = UiHelpers.dangerButton(context, "\uD83D\uDEAA  Salir")
        continueButton = playButton

        levelsButton.setOnClickListener { onLevelsClick() }
        playButton.setOnClickListener { onPlayClick() }
        exitButton.setOnClickListener { onExitClick() }

        val titleLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        val taglineLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 10; bottomMargin = 26 }
        val subtitleLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply {
            topMargin = 4
            bottomMargin = 44
        }
        val buttonLp1 = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )
        val buttonLp2 = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 22 }
        val buttonLp3 = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 22 }

        content.addView(mascot, mascotLp)
        content.addView(title, titleLp)
        content.addView(taglineView, taglineLp)
        content.addView(subtitle, subtitleLp)
        content.addView(levelsButton, buttonLp1)
        content.addView(playButton, buttonLp2)
        content.addView(exitButton, buttonLp3)

        addView(
            content,
            FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT,
                Gravity.CENTER
            )
        )
    }

    /** Actualiza el texto del botón de jugar y el tagline según si ya hay una partida en curso. */
    fun refresh(context: Context) {
        val hasProgress = GameProgress.getCurrentLevel(context) > 1 || GameProgress.hasAnyProgress(context)
        if (hasProgress) {
            continueButton.text = "\u25B6  Continuar"
            taglineView.text = "Tu bolita te est\u00e1 esperando... \u00a1sigue rodando!"
        } else {
            continueButton.text = "\u25B6  Jugar"
            taglineView.text = "\u00A1Inclina, esquiva y atrapa tu camino a la victoria!"
        }
    }
}
