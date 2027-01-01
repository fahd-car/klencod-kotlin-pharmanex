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
import com.pharmanex.models.DrugFamilyItem
import com.pharmanex.models.DrugGroupItem

@Composable
fun GroupsScreen(
    repository: FirebaseRepository,
    onOpenDetails: (String) -> Unit,
    onBackToHome: () -> Unit
) {
    val groups = remember { repository.loadCachedGroups() }
    val allDrugs = remember { repository.loadCachedDrugs() }

    var selectedGroup by remember { mutableStateOf<DrugGroupItem?>(null) }
    var selectedFamily by remember { mutableStateOf<DrugFamilyItem?>(null) }
    var selectedScientific by remember { mutableStateOf<String?>(null) }
    var search by remember { mutableStateOf("") }

    BackHandler {
        when {
            selectedScientific != null -> selectedScientific = null
            selectedFamily != null -> selectedFamily = null
            selectedGroup != null -> selectedGroup = null
            else -> onBackToHome()
        }
    }

    Column(Modifier.fillMaxSize().padding(12.dp)) {
        OutlinedTextField(
            value = search,
            onValueChange = { search = it },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = {
                Text(
                    when {
                        selectedScientific != null -> "بحث عن اسم تجاري..."
                        selectedFamily != null -> "بحث عن اسم علمي..."
                        selectedGroup != null -> "بحث عن عائلة (من أول حرف)..."
                        else -> "بحث عن مجموعة (من أول كلمة)..."
                    }
                )
            }
        )

        Spacer(Modifier.height(10.dp))

        when {
            selectedScientific != null -> {
                val brands = allDrugs.filter {
                    it.scientificName == selectedScientific &&
                        it.brandName.startsWith(search.trim(), ignoreCase = true)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(brands, key = { it.id }) { d ->
                        Card(Modifier.fillMaxWidth().clickable { onOpenDetails(d.id) }) {
                            Text(
                                "${d.brandName}  |  ${d.dosageForm}  |  ${d.packageInfo}",
                                modifier = Modifier.padding(14.dp),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            selectedFamily != null -> {
                val generics = allDrugs
                    .filter { it.familyId == selectedFamily!!.id }
                    .map { it.scientificName }
                    .distinct()
                    .filter { it.startsWith(search.trim(), ignoreCase = true) }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(generics) { sci ->
                        Card(Modifier.fillMaxWidth().clickable { search = ""; selectedScientific = sci }) {
                            Text(sci, modifier = Modifier.padding(14.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            selectedGroup != null -> {
                val fams = selectedGroup!!.families.filter {
                    it.nameAr.startsWith(search.trim(), ignoreCase = true) ||
                        it.nameEn.startsWith(search.trim(), ignoreCase = true)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(fams, key = { it.id }) { fam ->
                        Card(Modifier.fillMaxWidth().clickable { search = ""; selectedFamily = fam }) {
                            Text("${fam.nameAr} (${fam.nameEn})", modifier = Modifier.padding(14.dp))
                        }
                    }
                }
            }
            else -> {
                val filteredGroups = groups.filter {
                    val firstWordAr = it.nameAr.trim().substringBefore(" ")
                    val firstWordEn = it.nameEn.trim().substringBefore(" ")
                    val q = search.trim()
                    q.isEmpty() || firstWordAr.startsWith(q, true) || firstWordEn.startsWith(q, true)
                }
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filteredGroups, key = { it.id }) { grp ->
                        Card(Modifier.fillMaxWidth().clickable { search = ""; selectedGroup = grp }) {
                            Text("${grp.nameAr} (${grp.nameEn})", modifier = Modifier.padding(14.dp))
                        }
                    }
                }
            }
        }
    }
}
