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

object DrugDetailsScreen {

private const val NAVY = "#102B4E"
private const val TEAL = "#16A6A1"
private const val BG = "#F4F7FA"
private const val WHITE = "#FFFFFF"
private const val MUTED = "#7C8998"

fun create(
    context: Context,
    drug: Drug,
    onBack: () -> Unit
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
            dp(context, 18), dp(context, 14),
            dp(context, 18), dp(context, 14)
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

    val headerTitle = TextView(context).apply {
        text = "تفاصيل الدواء"
        textSize = 20f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    header.addView(headerTitle)
    root.addView(header)

    // Scroll content
    val scroll = ScrollView(context)

    val content = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(
            dp(context, 18), dp(context, 20),
            dp(context, 18), dp(context, 30)
        )
    }

    // Drug identity card
    val identityCard = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(context, WHITE, 18)
        setPadding(
            dp(context, 18), dp(context, 20),
            dp(context, 18), dp(context, 20)
        )
        elevation = dp(context, 2).toFloat()
    }

    val tradeName = TextView(context).apply {
        text = drug.trade_name.ifBlank {
            "الاسم التجاري غير متوفر"
        }
        textSize = 20f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    val scientificName = TextView(context).apply {
        text = drug.scientific_name.ifBlank {
            "الاسم العلمي غير متوفر"
        }
        textSize = 16f
        setTextColor(Color.parseColor(TEAL))
    }

    identityCard.addView(tradeName)
    identityCard.addView(space(context, 9))
    identityCard.addView(scientificName)

    addField(identityCard, context, "المادة الفعالة", drug.active_ingredient)
    addField(identityCard, context, "التركيز", drug.strength)
    addField(identityCard, context, "الشكل الدوائي", drug.dosage_form)
    addField(identityCard, context, "حجم العبوة", drug.package_size)
    addField(identityCard, context, "الشركة المصنعة", drug.manufacturer)
    addField(identityCard, context, "الوكيل", drug.agent)

    content.addView(identityCard)

    // Medical information sections
    addSection(
        content, context,
        "المجموعة الدوائية",
        listOf(
            "المجموعة الرئيسية" to drug.drug_group,
            "المجموعة الفرعية" to drug.sub_group
        )
    )

    addSection(
        content, context,
        "الاستخدامات الطبية",
        listOf("الاستخدامات" to drug.uses)
    )

    addSection(
        content, context,
        "آلية العمل",
        listOf("آلية العمل" to drug.mechanism_of_action)
    )

    addSection(
        content, context,
        "الجرعات",
        listOf("الجرعة" to drug.dosage)
    )

    addSection(
        content, context,
        "السلامة والتحذيرات",
        listOf(
            "الآثار الجانبية" to drug.side_effects,
            "موانع الاستعمال" to drug.contraindications,
            "التحذيرات" to drug.warnings
        )
    )

    addSection(
        content, context,
        "التداخلات الدوائية",
        listOf("التداخلات" to drug.interactions)
    )

    addSection(
        content, context,
        "الحمل والرضاعة",
        listOf(
            "الحمل" to drug.pregnancy_safety,
            "الرضاعة" to drug.breastfeeding
        )
    )

    addSection(
        content, context,
        "تأثير الدواء على أعضاء الجسم",
        listOf(
            "قصور الكلى" to drug.renal_impairment,
            "قصور الكبد" to drug.hepatic_impairment,
            "نصف العمر" to drug.half_life
        )
    )

    scroll.addView(content)

    root.addView(
        scroll,
        LinearLayout.LayoutParams(-1, 0, 1f)
    )

    return root
}

private fun addSection(
    parent: LinearLayout,
    context: Context,
    title: String,
    fields: List<Pair<String, String>>
) {

    val availableFields = fields.filter {
        it.second.isNotBlank()
    }

    if (availableFields.isEmpty()) return

    val card = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(context, WHITE, 16)
        setPadding(
            dp(context, 16), dp(context, 16),
            dp(context, 16), dp(context, 16)
        )
        elevation = dp(context, 1).toFloat()
    }

    val heading = TextView(context).apply {
        text = title
        textSize = 17f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    card.addView(heading)
    card.addView(space(context, 12))

    availableFields.forEach { field ->
        addField(card, context, field.first, field.second)
    }

    val params = LinearLayout.LayoutParams(-1, -2)
    params.topMargin = dp(context, 14)

    parent.addView(card, params)
}

private fun addField(
    parent: LinearLayout,
    context: Context,
    title: String,
    value: String
) {

    if (value.isBlank()) return

    val label = TextView(context).apply {
        text = title
        textSize = 13f
        setTextColor(Color.parseColor(TEAL))
        typeface = Typeface.DEFAULT_BOLD
    }

    val text = TextView(context).apply {
        text = value
        textSize = 14f
        setTextColor(Color.parseColor(NAVY))
        setPadding(0, dp(context, 4), 0, dp(context, 5))
    }

    parent.addView(label)
    parent.addView(text)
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
    return (
        value * context.resources.displayMetrics.density
    ).toInt()
}

}