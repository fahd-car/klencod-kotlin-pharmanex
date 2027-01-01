package com.pharmanex.models

data class Drug(
    val id: String = "",
    val brandName: String = "",
    val scientificName: String = "",
    val agentName: String = "",
    val dosageForm: String = "",
    val packageInfo: String = "",
    val groupId: String = "",
    val groupName: String = "",
    val familyId: String = "",
    val familyName: String = "",
    val mechanism: String = "",
    val indications: String = "",
    val sideEffects: String = "",
    val contraindications: String = "",
    val pregnancySafety: String = "",
    val isFavorite: Boolean = false
)

data class DrugGroupItem(
    val id: String = "",
    val nameAr: String = "",
    val nameEn: String = "",
    val families: List<DrugFamilyItem> = emptyList()
)

data class DrugFamilyItem(
    val id: String = "",
    val nameAr: String = "",
    val nameEn: String = ""
)

enum class SyncState {
    HIDDEN,
    FIRST_DOWNLOAD,
    NEW_UPDATE
}
