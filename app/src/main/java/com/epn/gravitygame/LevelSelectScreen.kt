package com.epn.gravitygame

import android.content.Context
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

/**
 * Pantalla que lista todos los niveles que el jugador ya superó, para poder
 * volver a jugarlos (sin que eso incremente su puntaje/progreso).
 * Tiene un botón en la parte superior derecha para volver a inicio.
 */
class LevelSelectScreen(
    context: Context,
    private val onHomeClick: () -> Unit,
    private val onLevelSelected: (Int) -> Unit
) : FrameLayout(context) {

    private val listContainer: LinearLayout
    private val progressLabel: TextView

    init {
        background = UiHelpers.screenGradient(Color.rgb(243, 232, 255), Color.rgb(248, 250, 252))

        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(32, 56, 32, 4)
        }

        val title = UiHelpers.titleText(context, "\uD83C\uDFC6 Niveles superados", 22f, UiHelpers.purpleDark).apply {
            gravity = Gravity.START
        }
        val titleLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)

        val homeButton = UiHelpers.secondaryButton(context, "\uD83C\uDFE0")
        homeButton.setOnClickListener { onHomeClick() }
        val homeButtonLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        header.addView(title, titleLp)
        header.addView(homeButton, homeButtonLp)

        progressLabel = UiHelpers.bodyText(context, "", 14f, UiHelpers.purple).apply {
            gravity = Gravity.START
        }
        val progressLp = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { setMargins(32, 0, 32, 16) }

        listContainer = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 8, 32, 32)
        }

        val scroll = ScrollView(context)
        scroll.addView(
            listContainer,
            ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
        )

        val rootColumn = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
        }
        rootColumn.addView(
            header,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        )
        rootColumn.addView(progressLabel, progressLp)
        rootColumn.addView(
            scroll,
            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f)
        )

        addView(
            rootColumn,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT)
        )
    }

    /** Reconstruye la lista de niveles a partir del progreso guardado. */
    fun refresh(context: Context) {
        listContainer.removeAllViews()
        val maxUnlocked = GameProgress.getMaxUnlocked(context)
        val passedCount = (1..LevelFactory.LEVEL_COUNT).count { GameProgress.isLevelPassed(context, it) }
        progressLabel.text = when {
            passedCount == 0 -> "Todav\u00eda no has superado ning\u00fan nivel. \u00a1Vamos por el primero!"
            passedCount >= LevelFactory.LEVEL_COUNT -> "\u00a1Incre\u00edble! Superaste los $passedCount niveles \uD83C\uDF89"
            else -> "Llevas $passedCount de ${LevelFactory.LEVEL_COUNT} niveles superados"
        }

        if (passedCount == 0) {
            val empty = UiHelpers.bodyText(
                context,
                "Cada nivel que superes aparecer\u00e1 aqu\u00ed\ncon su propia insignia. \u00a1Suerte, valiente!",
                15f
            )
            val emptyLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 48 }
            listContainer.addView(empty, emptyLp)
            return
        }

        for (level in 1..LevelFactory.LEVEL_COUNT) {
            val passed = GameProgress.isLevelPassed(context, level)
            val locked = level > maxUnlocked
            val row = buildRow(context, level, passed, locked)
            val rowLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = 14 }
            listContainer.addView(row, rowLp)
        }
    }

    private fun buildRow(context: Context, level: Int, passed: Boolean, locked: Boolean): LinearLayout {
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(20, 20, 28, 20)
            background = UiHelpers.roundedDrawable(
                if (passed) UiHelpers.purpleLight else Color.rgb(241, 245, 249),
                20f
            )
            elevation = if (passed) 3f else 0f
        }

        // Insignia circular con el número del nivel (o candado si está bloqueado).
        val badge = FrameLayout(context).apply {
            background = if (passed) {
                UiHelpers.circleDrawable(UiHelpers.purple)
            } else {
                UiHelpers.circleDrawable(Color.rgb(203, 213, 225))
            }
        }
        val badgeLp = LinearLayout.LayoutParams(72, 72).apply { rightMargin = 20 }
        val badgeText = UiHelpers.bodyText(
            context,
            if (passed) "$level" else "\uD83D\uDD12",
            if (passed) 20f else 16f,
            Color.WHITE
        )
        badge.addView(
            badgeText,
            FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER)
        )
        row.addView(badge, badgeLp)

        val labelColor = if (passed) UiHelpers.purpleDark else Color.rgb(148, 163, 184)
        val labelText = if (passed) "Nivel $level \u2705" else "Nivel $level"
        val statusText = if (passed) "Toca para volver a jugarlo" else if (!locked) "En progreso" else "Bloqueado"
        val textColumn = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }
        val label = UiHelpers.bodyText(context, labelText, 17f, labelColor).apply { gravity = Gravity.START }
        val status = UiHelpers.bodyText(context, statusText, 12f, Color.rgb(148, 163, 184)).apply {
            gravity = Gravity.START
        }
        textColumn.addView(label)
        textColumn.addView(status, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT
        ).apply { topMargin = 2 })
        val textColumnLp = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        row.addView(textColumn, textColumnLp)

        if (passed) {
            val playIcon = UiHelpers.bodyText(context, "\u25B6", 18f, UiHelpers.purple)
            row.addView(playIcon)
            row.isClickable = true
            row.setOnClickListener { onLevelSelected(level) }
        }

        return row
    }
}
