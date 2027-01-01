package com.pharmanex.ui

import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pharmanex.data.FirebaseRepository
import com.pharmanex.models.SyncState
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    repository: FirebaseRepository,
    onOpenDrugs: () -> Unit,
    onOpenGroups: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var syncState by remember { mutableStateOf(SyncState.HIDDEN) }
    var isDownloading by remember { mutableStateOf(false) }

    fun hasInternet(): Boolean {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val cap = cm.getNetworkCapabilities(cm.activeNetwork) ?: return false
        return cap.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    LaunchedEffect(Unit) {
        syncState = repository.checkSyncState(hasInternet())
    }

    val infiniteTransition = rememberInfiniteTransition(label = "logo")
    val rectColor by infiniteTransition.animateColor(
        initialValue = Color(0xFF0D47A1),
        targetValue = Color(0xFF00897B),
        animationSpec = infiniteRepeatable(tween(2200), RepeatMode.Reverse),
        label = "rectColor"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FA))
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // الصف العلوي: زر التحميل/التحديث الذكي في الأعلى
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            if (syncState != SyncState.HIDDEN) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Button(
                        enabled = !isDownloading,
                        onClick = {
                            scope.launch {
                                isDownloading = true
                                repository.downloadAndCacheAll().onSuccess {
                                    syncState = SyncState.HIDDEN
                                }
                                isDownloading = false
                            }
                        }
                    ) {
                        Text(if (isDownloading) "جاري التنزيل..." else "تنزيل البيانات")
                    }
                    if (syncState == SyncState.NEW_UPDATE) {
                        Text("تحديث جديد", color = Color(0xFFD32F2F), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))

        // 1) مستطيل بألوان متحركة: فارماء ناكس Pharma Nax
        Box(
            modifier = Modifier
                .fillMaxWidth(0.88f)
                .height(74.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(rectColor),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "فارماء ناكس Pharma Nax",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
        }

        Spacer(Modifier.height(36.dp))

        // 2) كبسولة دواء: الأدوية
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(68.dp)
                .clip(CircleShape)
                .background(Color(0xFF1565C0))
                .clickable { onOpenDrugs() },
            contentAlignment = Alignment.Center
        ) {
            Text("💊 الأدوية", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }

        Spacer(Modifier.height(22.dp))

        // 3) نصف الجسم العلوي: المجموعات الدوائية
        Box(
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(92.dp)
                .clip(RoundedCornerShape(topStart = 48.dp, topEnd = 48.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
                .background(Color(0xFF00796B))
                .clickable { onOpenGroups() },
            contentAlignment = Alignment.Center
        ) {
            Text("🫀 المجموعات الدوائية", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        }
    }
}
