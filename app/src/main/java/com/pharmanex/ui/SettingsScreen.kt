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

object SettingsScreen {

private const val NAVY = "#102B4E"
private const val TEAL = "#16A6A1"
private const val BG = "#F4F7FA"
private const val WHITE = "#FFFFFF"
private const val MUTED = "#7C8998"

fun create(
    context: Context,
    onBack: () -> Unit
): View {

    val root = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.parseColor(BG))
    }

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
        text = "الإعدادات"
        textSize = 21f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    header.addView(title)

    root.addView(header)

    val scroll = ScrollView(context)

    val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 20), dp(context, 24),
            dp(context, 20), dp(context, 25))
    }

    val heading = TextView(context).apply {
        text = "إعدادات التطبيق"
        textSize = 22f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    content.addView(heading)

    val subtitle = TextView(context).apply {
        text = "تحكم في تفضيلات استخدام PharmaNex."
        textSize = 13f
        setTextColor(Color.parseColor(MUTED))
    }

    val subParams = LinearLayout.LayoutParams(-1, -2)
    subParams.topMargin = dp(context, 7)
    content.addView(subtitle, subParams)

    content.addView(space(context, 25))

    // Language
    content.addView(settingCard(
        context,
        "🌐",
        "لغة التطبيق",
        "العربية والإنجليزية"
    ))

    content.addView(space(context, 12))

    // Appearance
    content.addView(settingCard(
        context,
        "🎨",
        "المظهر",
        "إعدادات الألوان والوضع الليلي"
    ))

    content.addView(space(context, 12))

    // Database
    content.addView(settingCard(
        context,
        "☁️",
        "قاعدة البيانات",
        "معلومات تحديث بيانات الأدوية"
    ))

    content.addView(space(context, 12))

    // About
    content.addView(settingCard(
        context,
        "ℹ️",
        "حول التطبيق",
        "PharmaNex Pharmaceutical Reference"
    ))

    content.addView(space(context, 30))

    val version = TextView(context).apply {
        text = "PharmaNex\nالإصدار 1.0.0"
        textSize = 13f
        setTextColor(Color.parseColor(MUTED))
        gravity = Gravity.CENTER
    }

    content.addView(version)

    scroll.addView(content)

    root.addView(scroll, LinearLayout.LayoutParams(
        -1, 0, 1f
    ))

    return root
}

private fun settingCard(
    context: Context,
    icon: String,
    title: String,
    description: String
): LinearLayout {

    val card = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = rounded(context, WHITE, 17)
        setPadding(dp(context, 15), dp(context, 17),
            dp(context, 15), dp(context, 17))
        elevation = dp(context, 2).toFloat()
    }

    val iconView = TextView(context).apply {
        text = icon
        textSize = 23f
        gravity = Gravity.CENTER
        background = rounded(context, "#EAF7F6", 13)
    }

    card.addView(iconView, LinearLayout.LayoutParams(
        dp(context, 52), dp(context, 52)
    ))

    val details = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 13), 0, 0, 0)
    }

    val titleView = TextView(context).apply {
        text = title
        textSize = 15f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    val descriptionView = TextView(context).apply {
        text = description
        textSize = 11f
        setTextColor(Color.parseColor(MUTED))
    }

    details.addView(titleView)
    details.addView(space(context, 5))
    details.addView(descriptionView)

    card.addView(details)

    return card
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