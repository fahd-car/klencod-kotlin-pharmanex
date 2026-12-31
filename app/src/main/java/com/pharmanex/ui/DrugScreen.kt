package com.pharmanex.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

object DrugScreen {

private const val NAVY = "#102B4E"
private const val TEAL = "#16A6A1"
private const val BG = "#F4F7FA"
private const val WHITE = "#FFFFFF"
private const val MUTED = "#7C8998"

fun create(
    context: Context,
    onBack: () -> Unit,
    onSearch: (String) -> Unit
): View {

    val root = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setBackgroundColor(Color.parseColor(BG))
    }

    // Header
    val header = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(
            dp(context, 18), dp(context, 18),
            dp(context, 18), dp(context, 18)
        )
        setBackgroundColor(Color.WHITE)
    }

    val back = TextView(context).apply {
        text = "‹"
        textSize = 32f
        setTextColor(Color.parseColor(NAVY))
        gravity = Gravity.CENTER
        setOnClickListener { onBack() }
    }

    header.addView(
        back,
        LinearLayout.LayoutParams(
            dp(context, 42), dp(context, 45)
        )
    )

    val title = TextView(context).apply {
        text = "الأدوية"
        textSize = 21f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
        gravity = Gravity.CENTER_VERTICAL
    }

    header.addView(title)
    root.addView(header)

    val scroll = ScrollView(context)

    val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(
            dp(context, 20), dp(context, 22),
            dp(context, 20), dp(context, 25)
        )
    }

    val heading = TextView(context).apply {
        text = "ابحث عن الدواء"
        textSize = 22f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    content.addView(heading)

    val subtitle = TextView(context).apply {
        text = "اكتب الاسم العلمي أو التجاري للوصول إلى معلومات الدواء."
        textSize = 13f
        setTextColor(Color.parseColor(MUTED))
    }

    val subtitleParams = LinearLayout.LayoutParams(-1, -2)
    subtitleParams.topMargin = dp(context, 8)
    content.addView(subtitle, subtitleParams)

    // Search box
    val searchBox = LinearLayout(context).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        background = rounded(context, WHITE, 16)
        setPadding(
            dp(context, 14), dp(context, 4),
            dp(context, 14), dp(context, 4)
        )
        elevation = dp(context, 2).toFloat()
    }

    val searchIcon = TextView(context).apply {
        text = "⌕"
        textSize = 28f
        setTextColor(Color.parseColor(TEAL))
    }

    searchBox.addView(searchIcon)

    val input = EditText(context).apply {
        hint = "الاسم العلمي أو التجاري..."
        textSize = 14f
        setTextColor(Color.parseColor(NAVY))
        setHintTextColor(Color.parseColor(MUTED))
        background = null
        setSingleLine(true)
        setPadding(
            dp(context, 10), dp(context, 12),
            dp(context, 5), dp(context, 12)
        )
    }

    searchBox.addView(
        input,
        LinearLayout.LayoutParams(0, -2, 1f)
    )

    val searchParams = LinearLayout.LayoutParams(-1, -2)
    searchParams.topMargin = dp(context, 22)
    content.addView(searchBox, searchParams)

    // Search information card
    val infoCard = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(context, "#E7F6F5", 16)
        setPadding(
            dp(context, 16), dp(context, 16),
            dp(context, 16), dp(context, 16)
        )
    }

    val infoTitle = TextView(context).apply {
        text = "بحث دوائي ذكي"
        textSize = 15f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    val infoText = TextView(context).apply {
        text = "يمكنك البحث باستخدام الاسم العلمي أو الاسم التجاري أو جزء من اسم الدواء."
        textSize = 12f
        setTextColor(Color.parseColor(MUTED))
    }

    infoCard.addView(infoTitle)
    infoCard.addView(space(context, 7))
    infoCard.addView(infoText)

    val infoParams = LinearLayout.LayoutParams(-1, -2)
    infoParams.topMargin = dp(context, 20)
    content.addView(infoCard, infoParams)

    // Results title
    val resultsTitle = TextView(context).apply {
        text = "نتائج البحث"
        textSize = 18f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    val resultsParams = LinearLayout.LayoutParams(-1, -2)
    resultsParams.topMargin = dp(context, 25)
    content.addView(resultsTitle, resultsParams)

    val empty = TextView(context).apply {
        text = "اكتب اسم الدواء في مربع البحث لعرض النتائج."
        textSize = 13f
        setTextColor(Color.parseColor(MUTED))
        gravity = Gravity.CENTER
        setPadding(
            dp(context, 12), dp(context, 30),
            dp(context, 12), dp(context, 30)
        )
    }

    content.addView(empty)

    input.addTextChangedListener(object : TextWatcher {

        override fun beforeTextChanged(
            s: CharSequence?, start: Int,
            count: Int, after: Int
        ) {}

        override fun onTextChanged(
            s: CharSequence?, start: Int,
            before: Int, count: Int
        ) {
            val query = s?.toString()?.trim() ?: ""
            if (query.isNotEmpty()) {
                onSearch(query)
            }
        }

        override fun afterTextChanged(s: Editable?) {}
    })

    scroll.addView(content)

    root.addView(
        scroll,
        LinearLayout.LayoutParams(-1, 0, 1f)
    )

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