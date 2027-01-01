package com.pharmanex.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pharmanex.data.FirebaseRepository
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    repository: FirebaseRepository,
    onBackToHome: () -> Unit
) {
    BackHandler { onBackToHome() }

    val scope = rememberCoroutineScope()
    var localVersion by remember { mutableIntStateOf(repository.getLocalVersion()) }
    var statusMessage by remember { mutableStateOf("") }
    var isSyncing by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("الإعدادات", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("التطبيق: Pharma Nax", fontWeight = FontWeight.Bold)
                Text("نسخة البيانات المحلية: $localVersion")
                Text("وضع القراءة: بدون إنترنت (بعد التنزيل)")
            }
        }

        Button(
            enabled = !isSyncing,
            onClick = {
                scope.launch {
                    isSyncing = true
                    statusMessage = "جاري التحقق والتحديث..."
                    val result = repository.downloadAndCacheAll()
                    statusMessage = if (result.isSuccess) {
                        localVersion = repository.getLocalVersion()
                        "تم تحديث البيانات المحلية بنجاح."
                    } else {
                        "تعذر التحديث: تحقق من الاتصال بالإنترنت."
                    }
                    isSyncing = false
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (isSyncing) "جاري التحديث..." else "فرض تحديث البيانات من Firebase")
        }

        if (statusMessage.isNotBlank()) {
            Text(statusMessage)
        }
    }
}
