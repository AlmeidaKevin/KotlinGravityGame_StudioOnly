package com.epn.gravitygame

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.widget.Button
import android.widget.TextView

/**
 * Funciones de ayuda para crear botones y textos con un estilo visual
 * consistente en toda la app, sin depender de layouts XML ni librerías externas.
 */
object UiHelpers {

    val purple = Color.rgb(124, 58, 237)
    val purpleDark = Color.rgb(88, 28, 135)
    val purpleLight = Color.rgb(237, 233, 254)
    val ballPurple = Color.rgb(196, 168, 255)
    val darkText = Color.rgb(15, 23, 42)
    val bodyTextColor = Color.rgb(71, 85, 105)
    val successGreen = Color.rgb(22, 163, 74)
    val successLight = Color.rgb(220, 252, 231)

    fun roundedDrawable(color: Int, radius: Float): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radius
            setColor(color)
        }
    }

    /** Degradado vertical para dar personalidad a los fondos de pantalla. */
    fun screenGradient(topColor: Int, bottomColor: Int): GradientDrawable {
        return GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(topColor, bottomColor)
        )
    }

    /** Círculo de color sólido, usado como insignia/mascota. */
    fun circleDrawable(color: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(color)
        }
    }

    /** Círculo con borde, útil para insignias de nivel. */
    fun ringDrawable(fillColor: Int, strokeColor: Int, strokeWidthPx: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(fillColor)
            setStroke(strokeWidthPx, strokeColor)
        }
    }

    fun primaryButton(context: Context, label: String): Button {
        return Button(context).apply {
            text = label
            isAllCaps = false
            setTextColor(Color.WHITE)
            textSize = 18f
            setPadding(40, 34, 40, 34)
            background = roundedDrawable(purple, 28f)
            elevation = 6f
        }
    }

    fun secondaryButton(
        context: Context,
        label: String,
        bgColor: Int = Color.rgb(226, 232, 240),
        textColor: Int = darkText
    ): Button {
        return Button(context).apply {
            text = label
            isAllCaps = false
            setTextColor(textColor)
            textSize = 17f
            setPadding(34, 28, 34, 28)
            background = roundedDrawable(bgColor, 24f)
            elevation = 3f
        }
    }

    fun dangerButton(context: Context, label: String): Button {
        return secondaryButton(
            context,
            label,
            bgColor = Color.rgb(254, 226, 226),
            textColor = Color.rgb(153, 27, 27)
        )
    }

    fun titleText(context: Context, text: String, size: Float = 28f, color: Int = darkText): TextView {
        return TextView(context).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
            setTypeface(typeface, Typeface.BOLD)
        }
    }

    fun bodyText(context: Context, text: String, size: Float = 15f, color: Int = bodyTextColor): TextView {
        return TextView(context).apply {
            this.text = text
            textSize = size
            setTextColor(color)
            gravity = Gravity.CENTER
        }
    }
}
