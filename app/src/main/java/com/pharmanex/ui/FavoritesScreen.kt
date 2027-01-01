package com.pharmanex.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.clickable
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
fun FavoritesScreen(
    repository: FirebaseRepository,
    favoriteIds: Set<String>,
    onOpenDetails: (String) -> Unit,
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    val favoriteDrugs = remember(favoriteIds) {
        repository.loadCachedDrugs().filter { it.id in favoriteIds }
    }

    Column(modifier = Modifier.fillMaxSize().padding(12.dp)) {
        Text("المفضلة", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))

        if (favoriteDrugs.isEmpty()) {
            Text("لا توجد أدوية محفوظة في المفضلة بعد.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(favoriteDrugs, key = { it.id }) { drug ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenDetails(drug.id) }
                    ) {
                        Column(Modifier.padding(14.dp)) {
                            Text(drug.brandName, fontWeight = FontWeight.Bold)
                            Text("الاسم العلمي: ${drug.scientificName}")
                            Text("الوكيل: ${drug.agentName}")
                        }
                    }
                }
            }
        }
    }
}
