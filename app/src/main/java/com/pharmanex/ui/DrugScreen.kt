package com.pharmanex.ui

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

import com.pharmanex.data.FirebaseRepository
import com.pharmanex.models.Drug

object DrugScreen {

private const val NAVY = "#102B4E"
private const val TEAL = "#16A6A1"
private const val BG = "#F4F7FA"
private const val WHITE = "#FFFFFF"
private const val MUTED = "#7C8998"

fun create(
    context: Context,
    onBack: () -> Unit,
    onSearch: (String) -> Unit,
    onDrugClick: (Drug) -> Unit
): View {

    val repository = FirebaseRepository(context)
    val handler = Handler(Looper.getMainLooper())

    var searchRunnable: Runnable? = null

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
        text = "ابحث بالاسم العلمي أو التجاري أو المادة الفعالة."
        textSize = 13f
        setTextColor(Color.parseColor(MUTED))
    }

    val subtitleParams = LinearLayout.LayoutParams(-1, -2)
    subtitleParams.topMargin = dp(context, 8)
    content.addView(subtitle, subtitleParams)

    // Download section

    val downloadCard = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
        background = rounded(context, WHITE, 16)
        setPadding(
            dp(context, 16), dp(context, 16),
            dp(context, 16), dp(context, 16)
        )
        elevation = dp(context, 2).toFloat()
    }

    val downloadTitle = TextView(context).apply {
        text = "قاعدة بيانات الأدوية"
        textSize = 17f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    downloadCard.addView(downloadTitle)

    val downloadDescription = TextView(context).apply {
        text = "نزّل بيانات الأدوية واحفظها في هاتفك للبحث دون إنترنت."
        textSize = 12f
        setTextColor(Color.parseColor(MUTED))
    }

    val descriptionParams = LinearLayout.LayoutParams(-1, -2)
    descriptionParams.topMargin = dp(context, 7)
    downloadCard.addView(downloadDescription, descriptionParams)

    val status = TextView(context).apply {
        text = if (repository.hasCachedData()) {
            "البيانات المحفوظة: ${repository.getCachedCount()} دواء"
        } else {
            "لم يتم تنزيل البيانات بعد."
        }

        textSize = 13f
        setTextColor(Color.parseColor(TEAL))
        typeface = Typeface.DEFAULT_BOLD
    }

    val statusParams = LinearLayout.LayoutParams(-1, -2)
    statusParams.topMargin = dp(context, 12)
    downloadCard.addView(status, statusParams)

    val downloadButton = Button(context).apply {
        text = if (repository.hasCachedData()) {
            "تحديث بيانات الأدوية"
        } else {
            "تنزيل بيانات الأدوية"
        }

        setTextColor(Color.WHITE)
        setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(
                Color.parseColor(TEAL)
            )
        )
    }

    val buttonParams = LinearLayout.LayoutParams(-1, -2)
    buttonParams.topMargin = dp(context, 12)
    downloadCard.addView(downloadButton, buttonParams)

    val downloadParams = LinearLayout.LayoutParams(-1, -2)
    downloadParams.topMargin = dp(context, 20)
    content.addView(downloadCard, downloadParams)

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

    // Results

    val resultsTitle = TextView(context).apply {
        text = "نتائج البحث"
        textSize = 18f
        setTextColor(Color.parseColor(NAVY))
        typeface = Typeface.DEFAULT_BOLD
    }

    val resultsParams = LinearLayout.LayoutParams(-1, -2)
    resultsParams.topMargin = dp(context, 25)
    content.addView(resultsTitle, resultsParams)

    val resultsContainer = LinearLayout(context).apply {
        orientation = LinearLayout.VERTICAL
    }

    val empty = TextView(context).apply {
        text = if (repository.hasCachedData()) {
            "اكتب اسم الدواء لبدء البحث."
        } else {
            "يرجى تنزيل بيانات الأدوية أولاً."
        }

        textSize = 13f
        setTextColor(Color.parseColor(MUTED))
        gravity = Gravity.CENTER
        setPadding(
            dp(context, 12), dp(context, 30),
            dp(context, 12), dp(context, 30)
        )
    }

    resultsContainer.addView(empty)
    content.addView(resultsContainer)

    // Display results

    fun displayResults(drugs: List<Drug>) {

        resultsContainer.removeAllViews()

        if (drugs.isEmpty()) {

            val message = TextView(context).apply {
                text = "لم يتم العثور على أدوية مطابقة."
                textSize = 14f
                setTextColor(Color.parseColor(MUTED))
                gravity = Gravity.CENTER
                setPadding(
                    dp(context, 12), dp(context, 25),
                    dp(context, 12), dp(context, 25)
                )
            }

            resultsContainer.addView(message)
            return
        }

        for (drug in drugs) {

            val card = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(context, WHITE, 14)
                setPadding(
                    dp(context, 15), dp(context, 15),
                    dp(context, 15), dp(context, 15)
                )
                elevation = dp(context, 2).toFloat()
                isClickable = true
                isFocusable = true

                setOnClickListener {
                    onDrugClick(drug)
                }
            }

            val tradeName = TextView(context).apply {
                text = drug.trade_name.ifBlank {
                    drug.scientific_name
                }
                textSize = 16f
                setTextColor(Color.parseColor(NAVY))
                typeface = Typeface.DEFAULT_BOLD
            }

            val scientificName = TextView(context).apply {
                text = "الاسم العلمي: ${drug.scientific_name}"
                textSize = 13f
                setTextColor(Color.parseColor(TEAL))
            }

            val form = TextView(context).apply {
                text = "الشكل الدوائي: ${drug.dosage_form}"
                textSize = 12f
                setTextColor(Color.parseColor(MUTED))
            }

            val agent = TextView(context).apply {
                text = "الوكيل: ${drug.agent}"
                textSize = 12f
                setTextColor(Color.parseColor(MUTED))
            }

            card.addView(tradeName)
            card.addView(space(context, 7))
            card.addView(scientificName)
            card.addView(space(context, 5))
            card.addView(form)
            card.addView(space(context, 4))
            card.addView(agent)

            val cardParams = LinearLayout.LayoutParams(-1, -2)
            cardParams.topMargin = dp(context, 10)

            resultsContainer.addView(card, cardParams)
        }
    }

    // Download button action

    downloadButton.setOnClickListener {

        downloadButton.isEnabled = false
        downloadButton.text = "جارٍ تنزيل البيانات..."

        status.text = "يرجى الانتظار، يتم الاتصال بـ Firebase..."
        status.setTextColor(Color.parseColor(NAVY))

        repository.downloadAndCacheDrugs(

            onSuccess = { count ->

                downloadButton.isEnabled = true
                downloadButton.text = "تحديث بيانات الأدوية"

                status.text = "تم حفظ $count دواء في الهاتف بنجاح."
                status.setTextColor(Color.parseColor(TEAL))

                val query = input.text.toString().trim()

                if (query.isNotEmpty()) {
                    displayResults(
                        repository.searchCachedDrugs(query)
                    )
                } else {
                    resultsContainer.removeAllViews()
                    resultsContainer.addView(empty)
                }
            },

            onError = { error ->

                downloadButton.isEnabled = true

                downloadButton.text = if (repository.hasCachedData()) {
                    "إعادة محاولة التحديث"
                } else {
                    "إعادة محاولة التنزيل"
                }

                status.text = "فشل التنزيل: $error"
                status.setTextColor(Color.RED)
            }
        )
    }

    // Local search

    input.addTextChangedListener(object : TextWatcher {

        override fun beforeTextChanged(
            s: CharSequence?,
            start: Int,
            count: Int,
            after: Int
        ) {}

        override fun onTextChanged(
            s: CharSequence?,
            start: Int,
            before: Int,
            count: Int
        ) {

            val query = s?.toString()?.trim() ?: ""

            searchRunnable?.let {
                handler.removeCallbacks(it)
            }

            if (query.isEmpty()) {
                resultsContainer.removeAllViews()
                resultsContainer.addView(empty)
                return
            }

            onSearch(query)

            val runnable = Runnable {

                if (!repository.hasCachedData()) {

                    resultsContainer.removeAllViews()

                    val message = TextView(context).apply {
                        text = "نزّل بيانات الأدوية أولاً للبحث."
                        textSize = 14f
                        setTextColor(Color.parseColor(MUTED))
                        gravity = Gravity.CENTER
                        setPadding(
                            dp(context, 10), dp(context, 20),
                            dp(context, 10), dp(context, 20)
                        )
                    }

                    resultsContainer.addView(message)
                    return@Runnable
                }

                displayResults(
                    repository.searchCachedDrugs(query)
                )
            }

            searchRunnable = runnable
            handler.postDelayed(runnable, 350)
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
    return (
        value * context.resources.displayMetrics.density
    ).toInt()
}

}