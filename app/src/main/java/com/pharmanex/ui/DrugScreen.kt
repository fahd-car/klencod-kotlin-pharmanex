package com.pharmanex.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pharmanex.data.FirebaseRepository

@Composable
fun DrugScreen(
    repository: FirebaseRepository,
    onOpenDetails: (String) -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    val allDrugs = remember { repository.loadCachedDrugs() }
    var query by remember { mutableStateOf("") }

    val filtered = remember(query, allDrugs) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) allDrugs
        else allDrugs.filter {
            it.brandName.lowercase().startsWith(q) ||
                it.scientificName.lowercase().startsWith(q) ||
                it.agentName.lowercase().startsWith(q)
        }
    }

    val palette = listOf(Color(0xFFE3F2FD), Color(0xFFE8F5E9), Color(0xFFFFF3E0), Color(0xFFF3E5F5))

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            label = { Text("بحث من أول حرف (تجاري، علمي، وكيل)") }
        )

        Spacer(Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(filtered, key = { _, d -> d.id }) { index, drug ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .clickable { onOpenDetails(drug.id) },
                    colors = CardDefaults.cardColors(containerColor = palette[index % palette.size])
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
                        Text("${drug.brandName}  |  ${drug.dosageForm}  |  ${drug.packageInfo}", fontWeight = FontWeight.Bold)
                        Text("الاسم العلمي: ${drug.scientificName}")
                        Text("الوكيل: ${drug.agentName}", color = Color.DarkGray)
                    }
                }
            }
        }
    }
}
