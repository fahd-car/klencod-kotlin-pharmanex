package com.pharmanex.data

import android.content.Context
import android.util.Log
import com.google.firebase.database.FirebaseDatabase
import com.pharmanex.models.Drug
import com.pharmanex.models.DrugFamilyItem
import com.pharmanex.models.DrugGroupItem
import com.pharmanex.models.SyncState
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class FirebaseRepository(private val context: Context) {

    private val prefs = context.getSharedPreferences("pharmanax_prefs", Context.MODE_PRIVATE)
    private val cacheFile = File(context.filesDir, "pharmanax_cache.json")

    private val db by lazy {
        FirebaseDatabase.getInstance("https://pharmanex-60f28-default-rtdb.firebaseio.com")[span_1](start_span)[span_1](end_span)
    }

    fun getLocalVersion(): Int = prefs.getInt("local_version", 0)

    private fun setLocalVersion(version: Int) {
        prefs.edit().putInt("local_version", version).apply()
    }

    suspend fun checkSyncState(hasInternet: Boolean): SyncState {
        val localVersion = getLocalVersion()
        if (!cacheFile.exists()) {
            return SyncState.FIRST_DOWNLOAD
        }
        if (!hasInternet) {
            return SyncState.HIDDEN
        }
        return try {
            val snap = db.getReference("PharmaNax/System/Version/data_version").get().await()
            val remoteVersion = (snap.value as? Number)?.toInt() ?: localVersion
            when {
                localVersion == 0 -> SyncState.FIRST_DOWNLOAD
                remoteVersion > localVersion -> SyncState.NEW_UPDATE
                else -> SyncState.HIDDEN
            }
        } catch (e: Exception) {
            Log.e("FirebaseRepository", "checkSyncState failed", e)
            if (localVersion == 0) SyncState.FIRST_DOWNLOAD else SyncState.HIDDEN
        }
    }

    suspend fun downloadAndCacheAll(): Result<Int> = runCatching {
        val rootSnap = db.getReference("PharmaNax").get().await()
        if (!rootSnap.exists()) {
            error("العقدة PharmaNax غير موجودة أو لا توجد صلاحية قراءة")
        }

        val versionSnap = rootSnap.child("System/Version/data_version").value
        val remoteVersion = (versionSnap as? Number)?.toInt() ?: (getLocalVersion() + 1)

        val medicinesSnap = rootSnap.child("Medicines")
        val brandsList = mutableListOf<Drug>()
        val groupsList = mutableListOf<DrugGroupItem>()

        // قراءة Brands
        for (child in medicinesSnap.child("Brands").children) {
            val map = child.value as? Map<*, *> ?: continue
            brandsList.add(
                Drug(
                    id = child.key ?: "",
                    brandName = map["brand_name"]?.toString() ?: map["brandName"]?.toString() ?: "",
                    scientificName = map["scientific_name"]?.toString() ?: map["scientificName"]?.toString() ?: "",
                    agentName = map["agent_name"]?.toString() ?: map["agentName"]?.toString() ?: "",
                    dosageForm = map["dosage_form"]?.toString() ?: map["dosageForm"]?.toString() ?: "",
                    packageInfo = map["package_info"]?.toString() ?: map["packageInfo"]?.toString() ?: "",
                    groupId = map["group_id"]?.toString() ?: "",
                    familyId = map["family_id"]?.toString() ?: "",
                    mechanism = map["mechanism"]?.toString() ?: "",
                    indications = map["indications"]?.toString() ?: "",
                    sideEffects = map["side_effects"]?.toString() ?: "",
                    contraindications = map["contraindications"]?.toString() ?: "",
                    pregnancySafety = map["pregnancy_safety"]?.toString() ?: ""
                )
            )
        }

        // قراءة Groups + Families
        val familiesByGroup = mutableMapOf<String, MutableList<DrugFamilyItem>>()
        for (famChild in medicinesSnap.child("Families").children) {
            val fMap = famChild.value as? Map<*, *> ?: continue
            val gId = fMap["group_id"]?.toString() ?: continue
            familiesByGroup.getOrPut(gId) { mutableListOf() }.add(
                DrugFamilyItem(
                    id = famChild.key ?: "",
                    nameAr = fMap["name_ar"]?.toString() ?: "",
                    nameEn = fMap["name_en"]?.toString() ?: ""
                )
            )
        }

        for (grpChild in medicinesSnap.child("Groups").children) {
            val gMap = grpChild.value as? Map<*, *> ?: continue
            val id = grpChild.key ?: ""
            groupsList.add(
                DrugGroupItem(
                    id = id,
                    nameAr = gMap["name_ar"]?.toString() ?: "",
                    nameEn = gMap["name_en"]?.toString() ?: "",
                    families = familiesByGroup[id].orEmpty()
                )
            )
        }

        writeCache(brandsList, groupsList)
        setLocalVersion(remoteVersion)
        remoteVersion
    }

    fun loadCachedDrugs(): List<Drug> {
        if (!cacheFile.exists()) return emptyList()
        val root = JSONObject(cacheFile.readText())
        val arr = root.optJSONArray("drugs") ?: return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            Drug(
                id = o.optString("id"),
                brandName = o.optString("brandName"),
                scientificName = o.optString("scientificName"),
                agentName = o.optString("agentName"),
                dosageForm = o.optString("dosageForm"),
                packageInfo = o.optString("packageInfo"),
                groupId = o.optString("groupId"),
                familyId = o.optString("familyId"),
                mechanism = o.optString("mechanism"),
                indications = o.optString("indications"),
                sideEffects = o.optString("sideEffects"),
                contraindications = o.optString("contraindications"),
                pregnancySafety = o.optString("pregnancySafety")
            )
        }
    }

    fun loadCachedGroups(): List<DrugGroupItem> {
        if (!cacheFile.exists()) return emptyList()
        val root = JSONObject(cacheFile.readText())
        val arr = root.optJSONArray("groups") ?: return emptyList()
        return (0 until arr.length()).map { i ->
            val o = arr.getJSONObject(i)
            val fArr = o.optJSONArray("families") ?: JSONArray()
            val fams = (0 until fArr.length()).map { j ->
                val f = fArr.getJSONObject(j)
                DrugFamilyItem(f.optString("id"), f.optString("nameAr"), f.optString("nameEn"))
            }
            DrugGroupItem(o.optString("id"), o.optString("nameAr"), o.optString("nameEn"), fams)
        }
    }

    private fun writeCache(drugs: List<Drug>, groups: List<DrugGroupItem>) {
        val root = JSONObject()
        val dArr = JSONArray()
        drugs.forEach { d ->
            dArr.put(JSONObject().apply {
                put("id", d.id); put("brandName", d.brandName); put("scientificName", d.scientificName)
                put("agentName", d.agentName); put("dosageForm", d.dosageForm); put("packageInfo", d.packageInfo)
                put("groupId", d.groupId); put("familyId", d.familyId); put("mechanism", d.mechanism)
                put("indications", d.indications); put("sideEffects", d.sideEffects)
                put("contraindications", d.contraindications); put("pregnancySafety", d.pregnancySafety)
            })
        }
        val gArr = JSONArray()
        groups.forEach { g ->
            val fArr = JSONArray()
            g.families.forEach { f ->
                fArr.put(JSONObject().apply {
                    put("id", f.id); put("nameAr", f.nameAr); put("nameEn", f.nameEn)
                })
            }
            gArr.put(JSONObject().apply {
                put("id", g.id); put("nameAr", g.nameAr); put("nameEn", g.nameEn); put("families", fArr)
            })
        }
        root.put("drugs", dArr)
        root.put("groups", gArr)
        cacheFile.writeText(root.toString())
    }
}
