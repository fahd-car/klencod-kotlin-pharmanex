package com.pharmanex

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.pharmanex.ui.HomeScreen

class MainActivity : Activity() {

private lateinit var screenContainer: FrameLayout

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    window.statusBarColor = android.graphics.Color.rgb(16, 43, 78)
    window.navigationBarColor = android.graphics.Color.rgb(16, 43, 78)

    screenContainer = FrameLayout(this)

    showHome()

    setContentView(screenContainer)
}

private fun showHome() {

    screenContainer.removeAllViews()

    val home = HomeScreen.create(
        context = this,
        onDrugsClick = {
            showComingSoon("قسم الأدوية")
        },
        onGroupsClick = {
            showComingSoon("المجموعات الدوائية")
        }
    )

    screenContainer.addView(
        home,
        FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
    )
}

private fun showComingSoon(section: String) {

    Toast.makeText(
        this,
        "$section - قيد التطوير",
        Toast.LENGTH_SHORT
    ).show()
}

}