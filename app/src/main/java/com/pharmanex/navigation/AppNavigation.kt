package com.pharmanex.navigation

import android.app.Activity
import android.widget.FrameLayout
import android.widget.Toast

import com.pharmanex.models.Drug
import com.pharmanex.ui.HomeScreen
import com.pharmanex.ui.DrugScreen
import com.pharmanex.ui.DrugDetailsScreen
import com.pharmanex.ui.GroupsScreen
import com.pharmanex.ui.FavoritesScreen
import com.pharmanex.ui.SettingsScreen

class AppNavigation(
private val activity: Activity,
private val container: FrameLayout
) {

private val favorites = mutableListOf<Drug>()

private var currentScreen = "home"

private var selectedDrug: Drug? = null

fun start() {
    showHome()
}

private fun display(view: android.view.View) {
    container.removeAllViews()

    container.addView(
        view,
        FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT,
            FrameLayout.LayoutParams.MATCH_PARENT
        )
    )
}

fun showHome() {
    currentScreen = "home"

    display(
        HomeScreen.create(
            context = activity,
            onDrugsClick = { showDrugs() },
            onGroupsClick = { showGroups() }
        )
    )
}

fun showDrugs() {
    currentScreen = "drugs"

    display(
        DrugScreen.create(
            context = activity,

            onBack = {
                showHome()
            },

            onSearch = { query ->
                // البحث يتم داخل DrugScreen
            },

            onDrugClick = { drug ->
                showDrugDetails(drug)
            }
        )
    )
}

private fun showDrugDetails(drug: Drug) {
    selectedDrug = drug
    currentScreen = "drug_details"

    display(
        DrugDetailsScreen.create(
            context = activity,
            drug = drug,
            onBack = {
                showDrugs()
            }
        )
    )
}

fun showGroups() {
    currentScreen = "groups"

    display(
        GroupsScreen.create(
            context = activity,

            onBack = {
                showHome()
            },

            onGroupClick = { group ->
                Toast.makeText(
                    activity,
                    "$group - سيتم عرض العائلات الدوائية لاحقاً",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    )
}

fun showFavorites() {
    currentScreen = "favorites"

    display(
        FavoritesScreen.create(
            context = activity,
            favorites = favorites,

            onBack = {
                showHome()
            },

            onDrugClick = { drug ->
                showDrugDetails(drug)
            }
        )
    )
}

fun showSettings() {
    currentScreen = "settings"

    display(
        SettingsScreen.create(
            context = activity,
            onBack = {
                showHome()
            }
        )
    )
}

fun goBack() {
    when (currentScreen) {

        "home" -> activity.finish()

        "drugs",
        "groups",
        "favorites",
        "settings" -> showHome()

        "drug_details" -> showDrugs()

        else -> showHome()
    }
}

}