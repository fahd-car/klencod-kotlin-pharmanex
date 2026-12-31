package com.pharmanex

import android.app.Activity
import android.os.Bundle
import android.widget.FrameLayout
import com.pharmanex.navigation.AppNavigation

class MainActivity : Activity() {

private lateinit var navigation: AppNavigation
private lateinit var screenContainer: FrameLayout

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)

    window.statusBarColor = android.graphics.Color.rgb(16, 43, 78)
    window.navigationBarColor = android.graphics.Color.rgb(16, 43, 78)

    screenContainer = FrameLayout(this)

    navigation = AppNavigation(
        activity = this,
        container = screenContainer
    )

    setContentView(screenContainer)

    navigation.start()
}

@Deprecated("Deprecated in Android")
override fun onBackPressed() {
    navigation.goBack()
}

}