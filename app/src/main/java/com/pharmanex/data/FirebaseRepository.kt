package com.pharmanex.data

import com.google.firebase.database.FirebaseDatabase
import com.pharmanex.models.Drug

class FirebaseRepository {

private val database = FirebaseDatabase.getInstance()
private val drugsReference = database.reference

fun getApprovedDrugs(
    onSuccess: (List<Drug>) -> Unit,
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

            onSuccess(drugs)
        }
        .addOnFailureListener { exception ->
            onError(exception.message ?: "تعذر تحميل الأدوية")
        }
}

fun searchDrugs(
    query: String,
    onSuccess: (List<Drug>) -> Unit,
    onError: (String) -> Unit
) {
    if (query.isBlank()) {
        onSuccess(emptyList())
        return
    }

    getApprovedDrugs(
        onSuccess = { drugs ->

            val searchText = query.trim()

            val results = drugs.filter { drug ->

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

            onSuccess(results)
        },
        onError = onError
    )
}

}