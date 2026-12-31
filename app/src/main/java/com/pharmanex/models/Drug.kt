package com.pharmanex.models

data class Drug(

val id: Int = 0,

val scientific_name: String = "",

val trade_name: String = "",

val active_ingredient: String = "",

val drug_group: String = "",

val sub_group: String = "",

val dosage_form: String = "",

val strength: String = "",

val package_size: String = "",

val manufacturer: String = "",

val agent: String = "",

val uses: String = "",

val mechanism_of_action: String = "",

val dosage: String = "",

val side_effects: String = "",

val contraindications: String = "",

val warnings: String = "",

val interactions: String = "",

val pregnancy_safety: String = "",

val breastfeeding: String = "",

val renal_impairment: String = "",

val hepatic_impairment: String = "",

val half_life: String = "",

val review_status: String = "under_review"

)