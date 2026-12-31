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

object HomeScreen {

    private const val NAVY = "#102B4E"
    private const val TEAL = "#16A6A1"
    private const val BG = "#F4F7FA"
    private const val WHITE = "#FFFFFF"
    private const val TEXT = "#26364A"
    private const val MUTED = "#7C8998"

    fun create(
        context: Context,
        onDrugsClick: () -> Unit,
        onGroupsClick: () -> Unit
    ): View {

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor(BG))
        }

        val scroll = ScrollView(context)

        val content = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 20), dp(context, 18),
                dp(context, 20), dp(context, 25))
        }

        // Header
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val logo = TextView(context).apply {
            text = "P"
            textSize = 25f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            typeface = Typeface.DEFAULT_BOLD
            background = rounded(context, TEAL, 16)
        }

        header.addView(logo, LinearLayout.LayoutParams(
            dp(context, 52), dp(context, 52)
        ))

        val brand = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 12), 0, 0, 0)
        }

        brand.addView(label(context, "PharmaNex", 21f, NAVY, true))
        brand.addView(label(context, "PHARMACEUTICAL REFERENCE", 9f, MUTED))

        header.addView(brand, LinearLayout.LayoutParams(
            0, -2, 1f
        ))

        val language = TextView(context).apply {
            text = "عربي"
            textSize = 13f
            setTextColor(Color.parseColor(NAVY))
            gravity = Gravity.CENTER
            background = rounded(context, WHITE, 12)
            setPadding(dp(context, 14), dp(context, 9),
                dp(context, 14), dp(context, 9))
        }

        header.addView(language)

        content.addView(header)

        // Welcome card
        val welcome = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = rounded(context, NAVY, 22)
            setPadding(dp(context, 20), dp(context, 22),
                dp(context, 20), dp(context, 22))
        }

        val welcomeTitle = label(
            context, "مرحباً بك في PharmaNex", 21f, WHITE, true
        )

        val welcomeText = label(
            context,
            "مرجعك الدوائي الذكي للوصول إلى المعلومات الدوائية بسهولة.",
            14f, "#DCE8F2"
        )

        welcome.addView(welcomeTitle)
        welcome.addView(space(context, 10))
        welcome.addView(welcomeText)

        val badge = TextView(context).apply {
            text = "مرجع دوائي متكامل"
            textSize = 12f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
            background = rounded(context, TEAL, 20)
            setPadding(dp(context, 14), dp(context, 9),
                dp(context, 14), dp(context, 9))
        }

        val badgeParams = LinearLayout.LayoutParams(
            -2, -2
        )
        badgeParams.topMargin = dp(context, 18)
        welcome.addView(badge, badgeParams)

        addSection(content, welcome, 24)

        // Main title
        content.addView(label(
            context, "استكشف المرجع الدوائي", 19f, NAVY, true
        ))

        content.addView(label(
            context, "اختر القسم الذي تريد استكشافه", 13f, MUTED
        ))

        content.addView(space(context, 16))

        // Drug card
        val drugsCard = categoryCard(
            context,
            "💊",
            "الأدوية",
            "ابحث عن الأدوية بالاسم العلمي أو التجاري",
            TEAL
        )

        drugsCard.setOnClickListener { onDrugsClick() }

        content.addView(drugsCard)

        content.addView(space(context, 14))

        // Groups card
        val groupsCard = categoryCard(
            context,
            "🧬",
            "المجموعات الدوائية",
            "استكشف العائلات والمجموعات الدوائية",
            NAVY
        )

        groupsCard.setOnClickListener { onGroupsClick() }

        content.addView(groupsCard)

        content.addView(space(context, 25))

        // Information section
        content.addView(label(
            context, "مميزات PharmaNex", 18f, NAVY, true
        ))

        content.addView(space(context, 12))

        content.addView(featureCard(
            context, "🔎", "بحث دوائي", "الوصول السريع إلى معلومات الأدوية"
        ))

        content.addView(space(context, 10))

        content.addView(featureCard(
            context, "📚", "مرجع علمي", "معلومات دوائية منظمة وسهلة الاستخدام"
        ))

        content.addView(space(context, 10))

        content.addView(featureCard(
            context, "⭐", "المفضلة", "الاحتفاظ بالأدوية التي تحتاج إليها"
        ))

        content.addView(space(context, 25))

        val footer = label(
            context,
            "PharmaNex • Your Pharmaceutical Reference",
            11f, MUTED
        )
        footer.gravity = Gravity.CENTER
        content.addView(footer)

        scroll.addView(content)

        root.addView(scroll, LinearLayout.LayoutParams(
            -1, 0, 1f
        ))

        return root
    }

    private fun categoryCard(
        context: Context,
        icon: String,
        title: String,
        description: String,
        color: String
    ): LinearLayout {

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(context, WHITE, 20)
            setPadding(dp(context, 16), dp(context, 20),
                dp(context, 16), dp(context, 20))
            elevation = dp(context, 2).toFloat()
        }

        val iconBox = TextView(context).apply {
            text = icon
            textSize = 27f
            gravity = Gravity.CENTER
            background = rounded(context, "#EAF7F6", 15)
        }

        card.addView(iconBox, LinearLayout.LayoutParams(
            dp(context, 62), dp(context, 62)
        ))

        val details = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 14), 0, 0, 0)
        }

        details.addView(label(context, title, 17f, color, true))
        details.addView(space(context, 7))
        details.addView(label(context, description, 12f, MUTED))

        card.addView(details, LinearLayout.LayoutParams(
            0, -2, 1f
        ))

        val arrow = label(context, "‹", 30f, color, true)
        card.addView(arrow)

        return card
    }

    private fun featureCard(
        context: Context,
        icon: String,
        title: String,
        description: String
    ): LinearLayout {

        val card = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = rounded(context, WHITE, 16)
            setPadding(dp(context, 14), dp(context, 14),
                dp(context, 14), dp(context, 14))
        }

        card.addView(label(context, icon, 23f, TEAL))

        val details = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(context, 12), 0, 0, 0)
        }

        details.addView(label(context, title, 14f, NAVY, true))
        details.addView(space(context, 4))
        details.addView(label(context, description, 11f, MUTED))

        card.addView(details)

        return card
    }

    private fun addSection(
        parent: LinearLayout,
        view: View,
        top: Int
    ) {
        val params = LinearLayout.LayoutParams(-1, -2)
        params.topMargin = dp(parent.context, top)
        parent.addView(view, params)
    }

    private fun label(
        context: Context,
        value: String,
        size: Float,
        color: String,
        bold: Boolean = false
    ): TextView {
        return TextView(context).apply {
            text = value
            textSize = size
            setTextColor(Color.parseColor(color))
            typeface = if (bold) Typeface.DEFAULT_BOLD
                       else Typeface.DEFAULT
        }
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