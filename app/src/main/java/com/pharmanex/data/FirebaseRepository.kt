package com.pharmanex.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import com.google.firebase.database.FirebaseDatabase
import com.pharmanex.models.Drug

class FirebaseRepository(context: Context) {

private val database = FirebaseDatabase.getInstance()
private val drugsReference = database.reference

private val preferences = context.applicationContext
    .getSharedPreferences("pharmanex_drugs_cache", Context.MODE_PRIVATE)

companion object {
    private const val CACHE_KEY = "drugs_data"
    private const val COUNT_KEY = "drugs_count"
}

// تنزيل البيانات من Firebase وحفظها في الهاتف
fun downloadAndCacheDrugs(
    onSuccess: (Int) -> Unit,
    onError: (String) -> Unit
) {

    drugsReference.get()
        .addOnSuccessListener { snapshot ->

            val drugs = mutableListOf<Drug>()

            for (item in snapshot.children) {

                val status = item.child("review_status")
                    .getValue(String::class.java)

                if (status == "under_review") {
                    continue
                }

                val drug = item.getValue(Drug::class.java)

                if (drug != null) {
                    drugs.add(drug)
                }
            }

            try {

                val jsonArray = JSONArray()

                for (drug in drugs) {
                    jsonArray.put(drugToJson(drug))
                }

                preferences.edit()
                    .putString(CACHE_KEY, jsonArray.toString())
                    .putInt(COUNT_KEY, drugs.size)
                    .apply()

                onSuccess(drugs.size)

            } catch (exception: Exception) {

                onError(
                    exception.message ?: "تعذر حفظ البيانات في الهاتف"
                )
            }
        }
        .addOnFailureListener { exception ->

            onError(
                exception.message ?: "تعذر الاتصال بقاعدة البيانات"
            )
        }
}

// قراءة البيانات المحفوظة داخل الهاتف
fun getCachedDrugs(): List<Drug> {

    val jsonString = preferences.getString(CACHE_KEY, null)
        ?: return emptyList()

    return try {

        val jsonArray = JSONArray(jsonString)
        val drugs = mutableListOf<Drug>()

        for (i in 0 until jsonArray.length()) {

            val item = jsonArray.getJSONObject(i)
            drugs.add(jsonToDrug(item))
        }

        drugs

    } catch (exception: Exception) {

        emptyList()
    }
}

// البحث في البيانات المحلية دون إنترنت
fun searchCachedDrugs(query: String): List<Drug> {

    if (query.isBlank()) {
        return emptyList()
    }

    val searchText = query.trim()

    return getCachedDrugs().filter { drug ->

        drug.scientific_name.contains(
            searchText,
            ignoreCase = true
        ) ||

        drug.trade_name.contains(
            searchText,
            ignoreCase = true
        ) ||

        drug.active_ingredient.contains(
            searchText,
            ignoreCase = true
        )
    }
}

// عدد الأدوية المحفوظة
fun getCachedCount(): Int {
    return preferences.getInt(COUNT_KEY, 0)
}

// معرفة هل توجد بيانات محفوظة
fun hasCachedData(): Boolean {
    return preferences.contains(CACHE_KEY)
}

private fun drugToJson(drug: Drug): JSONObject {

    return JSONObject().apply {

        put("id", drug.id)
        put("scientific_name", drug.scientific_name)
        put("trade_name", drug.trade_name)
        put("active_ingredient", drug.active_ingredient)
        put("drug_group", drug.drug_group)
        put("sub_group", drug.sub_group)
        put("dosage_form", drug.dosage_form)
        put("strength", drug.strength)
        put("package_size", drug.package_size)
        put("manufacturer", drug.manufacturer)
        put("agent", drug.agent)
        put("uses", drug.uses)
        put("mechanism_of_action", drug.mechanism_of_action)
        put("dosage", drug.dosage)
        put("side_effects", drug.side_effects)
        put("contraindications", drug.contraindications)
        put("warnings", drug.warnings)
        put("interactions", drug.interactions)
        put("pregnancy_safety", drug.pregnancy_safety)
        put("breastfeeding", drug.breastfeeding)
        put("renal_impairment", drug.renal_impairment)
        put("hepatic_impairment", drug.hepatic_impairment)
        put("half_life", drug.half_life)
        put("review_status", drug.review_status)
    }
}

private fun jsonToDrug(json: JSONObject): Drug {

    return Drug(

        id = json.optInt("id"),
        scientific_name = json.optString("scientific_name"),
        trade_name = json.optString("trade_name"),
        active_ingredient = json.optString("active_ingredient"),
        drug_group = json.optString("drug_group"),
        sub_group = json.optString("sub_group"),
        dosage_form = json.optString("dosage_form"),
        strength = json.optString("strength"),
        package_size = json.optString("package_size"),
        manufacturer = json.optString("manufacturer"),
        agent = json.optString("agent"),
        uses = json.optString("uses"),
        mechanism_of_action = json.optString("mechanism_of_action"),
        dosage = json.optString("dosage"),
        side_effects = json.optString("side_effects"),
        contraindications = json.optString("contraindications"),
        warnings = json.optString("warnings"),
        interactions = json.optString("interactions"),
        pregnancy_safety = json.optString("pregnancy_safety"),
        breastfeeding = json.optString("breastfeeding"),
        renal_impairment = json.optString("renal_impairment"),
        hepatic_impairment = json.optString("hepatic_impairment"),
        half_life = json.optString("half_life"),
        review_status = json.optString("review_status")
    )
}

}