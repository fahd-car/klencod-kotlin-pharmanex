package com.pharmanex.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pharmanex.data.FirebaseRepository

@Composable
fun DrugDetailsScreen(
    repository: FirebaseRepository,
    drugId: String,
    onBack: () -> Unit
) {
    BackHandler { onBack() }

    val drug = remember(drugId) { repository.loadCachedDrugs().firstOrNull { it.id == drugId } }

    if (drug == null) {
        Box(Modifier.fillMaxSize().padding(16.dp)) { Text("لم يتم العثور على بيانات الدواء") }
        return
    }

    val sections = listOf(
        "الاسم التجاري" to "${drug.brandName}  •  ${drug.dosageForm}  •  ${drug.packageInfo}",
        "الوكيل" to drug.agentName,
        "الاسم العلمي" to drug.scientificName,
        "آلية العمل" to drug.mechanism,
        "الاستخدام" to drug.indications,
        "الآثار الجانبية" to drug.sideEffects,
        "موانع الاستخدام" to drug.contraindications,
        "الأمان للحامل" to drug.pregnancySafety
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(sections) { (title, value) ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(title, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(value.ifBlank { "غير متوفر" })
                }
            }
        }
    }
}
