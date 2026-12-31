package com.pharmanex.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.pharmanex.models.Drug

object FavoritesScreen {

private const val NAVY = "#102B4E"
private const val TEAL = "#16A6A1"
private const val BG = "#F4F7FA"
private const val WHITE = "#FFFFFF"
private const val MUTED = "#7C8998"

fun create(
    context: Context,
    favorites: List<Drug> = emptyList(),
    onBack: () -> Unit,
    onDrugClick: (Drug) -> Unit
): View {

    val root = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.parseColor(BG))
    }

    // Header
    val header = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(context, 18), dp(context, 16),
            dp(context, 18), dp(context, 16))
        setBackgroundColor(Color.WHITE)
    }

    val back = TextView(context).apply {
        text = "‹"
        textSize = 32f
        setTextColor(Color.parseColor(NAVY))
        gravity = Gravity.CENTER
        setOnClickListener { onBack() }
    }

    header.addView(back, LinearLayout.LayoutParams(
        dp(context, 42), dp(context, 45)
    ))

    val title = TextView(context).apply {
        text = "المفضلة"
        textSize = 21f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    header.addView(title)

    root.addView(header)

    val scroll = ScrollView(context)

    val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 20), dp(context, 25),
            dp(context, 20), dp(context, 25))
    }

    val heading = TextView(context).apply {
        text = "أدويتك المفضلة"
        textSize = 22f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    content.addView(heading)

    val subtitle = TextView(context).apply {
        text = "الأدوية التي تحتفظ بها للوصول إليها بسرعة."
        textSize = 13f
        setTextColor(Color.parseColor(MUTED))
    }

    val subParams = LinearLayout.LayoutParams(-1, -2)
    subParams.topMargin = dp(context, 7)
    content.addView(subtitle, subParams)

    content.addView(space(context, 25))

    if (favorites.isEmpty()) {

        val emptyCard = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            background = rounded(context, WHITE, 22)
            setPadding(dp(context, 20), dp(context, 40),
                dp(context, 20), dp(context, 40))
        }

        val icon = TextView(context).apply {
            text = "☆"
            textSize = 65f
            setTextColor(Color.parseColor(TEAL))
            gravity = Gravity.CENTER
        }

        emptyCard.addView(icon)

        val emptyTitle = TextView(context).apply {
            text = "لا توجد أدوية مفضلة"
            textSize = 17f
            setTextColor(Color.parseColor(NAVY))
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
        }

        emptyCard.addView(space(context, 12))
        emptyCard.addView(emptyTitle)

        val emptyText = TextView(context).apply {
            text = "عندما تضيف دواءً إلى المفضلة، سيظهر هنا."
            textSize = 12f
            setTextColor(Color.parseColor(MUTED))
            gravity = Gravity.CENTER
        }

        emptyCard.addView(space(context, 8))
        emptyCard.addView(emptyText)

        content.addView(emptyCard)

    } else {

        favorites.forEach { drug ->

            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(context, WHITE, 16)
                setPadding(dp(context, 16), dp(context, 16),
                    dp(context, 16), dp(context, 16))
                isClickable = true
                isFocusable = true
                elevation = dp(context, 2).toFloat()
            }

            val name = TextView(context).apply {
                text = drug.scientific_name
                textSize = 16f
                setTextColor(Color.parseColor(NAVY))
                typeface = Typeface.DEFAULT_BOLD
            }

            val trade = TextView(context).apply {
                text = drug.trade_name
                textSize = 13f
                setTextColor(Color.parseColor(TEAL))
            }

            val form = TextView(context).apply {
                text = drug.dosage_form
                textSize = 12f
                setTextColor(Color.parseColor(MUTED))
            }

            card.addView(name)
            card.addView(space(context, 7))
            card.addView(trade)
            card.addView(space(context, 5))
            card.addView(form)

            card.setOnClickListener {
                onDrugClick(drug)
            }

            val params = LinearLayout.LayoutParams(-1, -2)
            params.bottomMargin = dp(context, 12)

            content.addView(card, params)
        }
    }

    scroll.addView(content)

    root.addView(scroll, LinearLayout.LayoutParams(
        -1, 0, 1f
    ))

    return root
}

private fun space(context: Context, height: Int): View {
    return View(context).apply {
        layoutParams = LinearLayout.LayoutParams(
            1, dp(context, height)
        )
    }
}

private fun rounded(
    context: Context,
    color: String,
    radius: Int
): GradientDrawable {
    return GradientDrawable().apply {
        setColor(Color.parseColor(color))
        cornerRadius = dp(context, radius).toFloat()
    }
}

private fun dp(context: Context, value: Int): Int {
    return (value * context.resources.displayMetrics.density).toInt()
}

}