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

object GroupsScreen {

private const val NAVY = "#102B4E"
private const val TEAL = "#16A6A1"
private const val BG = "#F4F7FA"
private const val WHITE = "#FFFFFF"
private const val MUTED = "#7C8998"

data class Group(
    val icon: String,
    val name: String,
    val description: String
)

private val groups = listOf(
    Group("🫃", "أدوية الجهاز الهضمي", "المعدة والأمعاء والكبد"),
    Group("🦠", "المضادات الحيوية", "مضادات البكتيريا والعدوى"),
    Group("❤️", "أدوية القلب والضغط", "القلب والأوعية الدموية"),
    Group("🧠", "أدوية الجهاز العصبي", "الصرع والأعصاب والدماغ"),
    Group("🩸", "أدوية السكري", "الإنسولين وأدوية خفض السكر"),
    Group("🌿", "أدوية الحساسية", "مضادات الهيستامين"),
    Group("💊", "المسكنات ومضادات الالتهاب", "تسكين الألم والالتهاب"),
    Group("🫁", "أدوية الجهاز التنفسي", "الربو والسعال والحساسية التنفسية"),
    Group("🧴", "أدوية الجلد", "الكريمات والمراهم والمستحضرات الجلدية"),
    Group("👁️", "أدوية العيون", "قطرات ومراهم العيون"),
    Group("🧬", "أدوية الهرمونات", "الهرمونات والغدد الصماء"),
    Group("🦴", "أدوية العظام والمفاصل", "أمراض المفاصل والعظام")
)

fun create(
    context: Context,
    onBack: () -> Unit,
    onGroupClick: (String) -> Unit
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
        text = "المجموعات الدوائية"
        textSize = 20f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER_VERTICAL
    }

    header.addView(title)

    root.addView(header)

    val scroll = ScrollView(context)

    val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(dp(context, 18), dp(context, 22),
            dp(context, 18), dp(context, 25))
    }

    val heading = TextView(context).apply {
        text = "تصفح حسب المجموعة"
        textSize = 21f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    content.addView(heading)

    val subtitle = TextView(context).apply {
        text = "اختر المجموعة الدوائية لاستكشاف العائلات والأدوية التابعة لها."
        textSize = 13f
        setTextColor(Color.parseColor(MUTED))
    }

    val subParams = LinearLayout.LayoutParams(-1, -2)
    subParams.topMargin = dp(context, 8)
    content.addView(subtitle, subParams)

    val count = TextView(context).apply {
        text = "${groups.size} مجموعة دوائية"
        textSize = 12f
        setTextColor(Color.parseColor(TEAL))
        typeface = Typeface.DEFAULT_BOLD
    }

    val countParams = LinearLayout.LayoutParams(-1, -2)
    countParams.topMargin = dp(context, 20)
    content.addView(count, countParams)

    groups.forEach { group ->

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(context, WHITE, 17)
            setPadding(dp(context, 14), dp(context, 15),
                dp(context, 14), dp(context, 15))
            elevation = dp(context, 2).toFloat()
            isClickable = true
            isFocusable = true
        }

        val icon = TextView(context).apply {
            text = group.icon
            textSize = 25f
            gravity = Gravity.CENTER
            background = rounded(context, "#EAF7F6", 14)
        }

        card.addView(icon, LinearLayout.LayoutParams(
            dp(context, 55), dp(context, 55)
        ))

        val details = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 12), 0, 0, 0)
        }

        val groupName = TextView(context).apply {
            text = group.name
            textSize = 15f
            setTextColor(Color.parseColor(NAVY))
            typeface = Typeface.DEFAULT_BOLD
        }

        val groupDescription = TextView(context).apply {
            text = group.description
            textSize = 11f
            setTextColor(Color.parseColor(MUTED))
        }

        details.addView(groupName)
        details.addView(space(context, 5))
        details.addView(groupDescription)

        card.addView(details, LinearLayout.LayoutParams(
            0, -2, 1f
        ))

        val arrow = TextView(context).apply {
            text = "‹"
            textSize = 28f
            setTextColor(Color.parseColor(TEAL))
        }

        card.addView(arrow)

        card.setOnClickListener {
            onGroupClick(group.name)
        }

        val cardParams = LinearLayout.LayoutParams(-1, -2)
        cardParams.topMargin = dp(context, 12)

        content.addView(card, cardParams)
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