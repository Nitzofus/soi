package com.tuapp.productividad.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "productividad_config")

data class Stage(
    val id: String,
    val timeSeconds: Int,
    val message: String,
    val audioFileName: String
)

class ConfigPreferences(private val context: Context) {

    companion object {
        private val STAGES_KEY = stringPreferencesKey("stages")
        private val BLOCKED_APPS_KEY = stringPreferencesKey("blocked_apps")
        private val BLOCKED_URLS_KEY = stringPreferencesKey("blocked_urls")
    }

    fun getStagesFlow(): Flow<List<Stage>> =
        context.dataStore.data.map { prefs ->
            parseStages(prefs[STAGES_KEY] ?: "[]")
        }

    suspend fun getStages(): List<Stage> =
        context.dataStore.data.map { prefs ->
            parseStages(prefs[STAGES_KEY] ?: "[]")
        }.first()

    suspend fun addStage(timeSeconds: Int, message: String, audioFileName: String) {
        context.dataStore.edit { prefs ->
            val stages = parseStages(prefs[STAGES_KEY] ?: "[]").toMutableList()
            stages.add(Stage(UUID.randomUUID().toString(), timeSeconds, message, audioFileName))
            prefs[STAGES_KEY] = serializeStages(stages)
        }
    }

    suspend fun updateStage(id: String, timeSeconds: Int, message: String, audioFileName: String) {
        context.dataStore.edit { prefs ->
            val stages = parseStages(prefs[STAGES_KEY] ?: "[]").toMutableList()
            val idx = stages.indexOfFirst { it.id == id }
            if (idx != -1) {
                stages[idx] = stages[idx].copy(
                    timeSeconds = timeSeconds,
                    message = message,
                    audioFileName = audioFileName
                )
                prefs[STAGES_KEY] = serializeStages(stages)
            }
        }
    }

    suspend fun removeStage(id: String) {
        context.dataStore.edit { prefs ->
            val stages = parseStages(prefs[STAGES_KEY] ?: "[]").filter { it.id != id }
            prefs[STAGES_KEY] = serializeStages(stages)
        }
    }

    suspend fun setStages(stages: List<Stage>) {
        context.dataStore.edit { prefs ->
            prefs[STAGES_KEY] = serializeStages(stages)
        }
    }

    fun getBlockedAppsFlow(): Flow<List<String>> =
        context.dataStore.data.map { prefs ->
            parseStringList(prefs[BLOCKED_APPS_KEY] ?: "[]")
        }

    suspend fun getBlockedApps(): List<String> =
        context.dataStore.data.map { prefs ->
            parseStringList(prefs[BLOCKED_APPS_KEY] ?: "[]")
        }.first()

    suspend fun addBlockedApp(packageName: String) {
        context.dataStore.edit { prefs ->
            val apps = parseStringList(prefs[BLOCKED_APPS_KEY] ?: "[]").toMutableList()
            if (!apps.contains(packageName)) {
                apps.add(packageName)
                prefs[BLOCKED_APPS_KEY] = serializeStringList(apps)
            }
        }
    }

    suspend fun removeBlockedApp(packageName: String) {
        context.dataStore.edit { prefs ->
            val apps = parseStringList(prefs[BLOCKED_APPS_KEY] ?: "[]").filter { it != packageName }
            prefs[BLOCKED_APPS_KEY] = serializeStringList(apps)
        }
    }

    suspend fun setBlockedApps(apps: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[BLOCKED_APPS_KEY] = serializeStringList(apps)
        }
    }

    fun getBlockedUrlsFlow(): Flow<List<String>> =
        context.dataStore.data.map { prefs ->
            parseStringList(prefs[BLOCKED_URLS_KEY] ?: "[]")
        }

    suspend fun getBlockedUrls(): List<String> =
        context.dataStore.data.map { prefs ->
            parseStringList(prefs[BLOCKED_URLS_KEY] ?: "[]")
        }.first()

    suspend fun addBlockedUrl(url: String) {
        context.dataStore.edit { prefs ->
            val urls = parseStringList(prefs[BLOCKED_URLS_KEY] ?: "[]").toMutableList()
            if (!urls.contains(url)) {
                urls.add(url)
                prefs[BLOCKED_URLS_KEY] = serializeStringList(urls)
            }
        }
    }

    suspend fun removeBlockedUrl(url: String) {
        context.dataStore.edit { prefs ->
            val urls = parseStringList(prefs[BLOCKED_URLS_KEY] ?: "[]").filter { it != url }
            prefs[BLOCKED_URLS_KEY] = serializeStringList(urls)
        }
    }

    suspend fun setBlockedUrls(urls: List<String>) {
        context.dataStore.edit { prefs ->
            prefs[BLOCKED_URLS_KEY] = serializeStringList(urls)
        }
    }

    private fun parseStages(json: String): List<Stage> {
        val arr = JSONArray(json)
        return (0 until arr.length()).map { i ->
            val obj = arr.getJSONObject(i)
            Stage(
                id = obj.getString("id"),
                timeSeconds = obj.getInt("timeSeconds"),
                message = obj.getString("message"),
                audioFileName = obj.getString("audioFileName")
            )
        }
    }

    private fun serializeStages(stages: List<Stage>): String {
        val arr = JSONArray()
        stages.forEach { s ->
            arr.put(JSONObject().apply {
                put("id", s.id)
                put("timeSeconds", s.timeSeconds)
                put("message", s.message)
                put("audioFileName", s.audioFileName)
            })
        }
        return arr.toString()
    }

    private fun parseStringList(json: String): List<String> {
        val arr = JSONArray(json)
        return (0 until arr.length()).map { arr.getString(it) }
    }

    private fun serializeStringList(list: List<String>): String {
        val arr = JSONArray()
        list.forEach { arr.put(it) }
        return arr.toString()
    }
}
