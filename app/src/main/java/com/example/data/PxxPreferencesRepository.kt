package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.network.CloudAssistEvent
import com.example.network.PxxCloudSyncClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

private val Context.pxxDataStore: DataStore<Preferences> by preferencesDataStore(name = "pxx_state_prefs")

data class PersistedPxxState(
    val anomalyPoints: Int = 0,
    val slashCount: Int = 0,
    val orchardWaterCount: Int = 0,
    val groceryOrderCount: Int = 0,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val jumpscareEnabled: Boolean = true,
    val serverBaseUrl: String = PxxCloudSyncClient.DEFAULT_BASE_URL,
    val deviceTail: String = "4404",
    val activeRoomCode: String = "",
    val savedTokenAssists: List<CloudAssistEvent> = emptyList()
) {
    // 0: 100%正常表层伪装, 1: 细微违和, 2: 民俗忌讳显露, 3: 借运替身深层, 4: 锁单同化
    val anomalyStage: Int
        get() = when {
            anomalyPoints >= 76 -> 4
            anomalyPoints >= 48 -> 3
            anomalyPoints >= 22 -> 2
            anomalyPoints >= 9 -> 1
            else -> 0
        }
}

class PxxPreferencesRepository(private val context: Context) {

    private object Keys {
        val ANOMALY_POINTS = intPreferencesKey("anomaly_points")
        val SLASH_COUNT = intPreferencesKey("slash_count")
        val ORCHARD_WATER_COUNT = intPreferencesKey("orchard_water_count")
        val GROCERY_ORDER_COUNT = intPreferencesKey("grocery_order_count")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val JUMPSCARE_ENABLED = booleanPreferencesKey("jumpscare_enabled")
        val SERVER_BASE_URL = stringPreferencesKey("server_base_url")
        val DEVICE_TAIL = stringPreferencesKey("device_tail")
        val ACTIVE_ROOM_CODE = stringPreferencesKey("active_room_code")
        val SAVED_ASSISTS_JSON = stringPreferencesKey("saved_assists_json")
    }

    val stateFlow: Flow<PersistedPxxState> = context.pxxDataStore.data.map { prefs ->
        val tail = prefs[Keys.DEVICE_TAIL] ?: "4404"
        val assistsJson = prefs[Keys.SAVED_ASSISTS_JSON] ?: ""
        PersistedPxxState(
            anomalyPoints = prefs[Keys.ANOMALY_POINTS] ?: 0,
            slashCount = prefs[Keys.SLASH_COUNT] ?: 0,
            orchardWaterCount = prefs[Keys.ORCHARD_WATER_COUNT] ?: 0,
            groceryOrderCount = prefs[Keys.GROCERY_ORDER_COUNT] ?: 0,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            jumpscareEnabled = prefs[Keys.JUMPSCARE_ENABLED] ?: true,
            serverBaseUrl = prefs[Keys.SERVER_BASE_URL] ?: PxxCloudSyncClient.DEFAULT_BASE_URL,
            deviceTail = tail,
            activeRoomCode = prefs[Keys.ACTIVE_ROOM_CODE] ?: "",
            savedTokenAssists = PxxCloudSyncClient.deserializeHelpersFromJson(assistsJson)
        )
    }

    suspend fun ensureDeviceIdentity() {
        context.pxxDataStore.edit { prefs ->
            if (prefs[Keys.DEVICE_TAIL].isNullOrBlank()) {
                val rand = Random.nextInt(1000, 9999).toString()
                prefs[Keys.DEVICE_TAIL] = rand
            }
            if (prefs[Keys.ACTIVE_ROOM_CODE].isNullOrBlank()) {
                val tail = prefs[Keys.DEVICE_TAIL] ?: "4404"
                prefs[Keys.ACTIVE_ROOM_CODE] = PxxCloudSyncClient.generateRoomCode(tail, 1)
            }
        }
    }

    suspend fun addAnomalyPoints(delta: Int) {
        context.pxxDataStore.edit { prefs ->
            val current = prefs[Keys.ANOMALY_POINTS] ?: 0
            prefs[Keys.ANOMALY_POINTS] = (current + delta).coerceIn(0, 100)
        }
    }

    suspend fun mergeTokenAssists(newEvents: List<CloudAssistEvent>, minStage: Int) {
        context.pxxDataStore.edit { prefs ->
            val existing = PxxCloudSyncClient.deserializeHelpersFromJson(prefs[Keys.SAVED_ASSISTS_JSON] ?: "")
            val merged = (newEvents + existing).distinctBy { "${it.helperAlias}_${it.cutText}" }.take(15)
            prefs[Keys.SAVED_ASSISTS_JSON] = PxxCloudSyncClient.serializeHelpersToJson(merged)
            val currentPoints = prefs[Keys.ANOMALY_POINTS] ?: 0
            val stageFloors = intArrayOf(0, 9, 22, 48, 76)
            val targetFloor = stageFloors[minStage.coerceIn(0, 4)]
            prefs[Keys.ANOMALY_POINTS] = maxOf(currentPoints + 8, targetFloor).coerceIn(0, 100)
        }
    }

    suspend fun recordSlash(anomalyDelta: Int) {
        context.pxxDataStore.edit { prefs ->
            val nextSlash = (prefs[Keys.SLASH_COUNT] ?: 0) + 1
            val currentAnomaly = prefs[Keys.ANOMALY_POINTS] ?: 0
            prefs[Keys.SLASH_COUNT] = nextSlash
            prefs[Keys.ANOMALY_POINTS] = (currentAnomaly + anomalyDelta).coerceIn(0, 100)
        }
    }

    suspend fun recordOrchardWater(anomalyDelta: Int) {
        context.pxxDataStore.edit { prefs ->
            val nextWater = (prefs[Keys.ORCHARD_WATER_COUNT] ?: 0) + 1
            val currentAnomaly = prefs[Keys.ANOMALY_POINTS] ?: 0
            prefs[Keys.ORCHARD_WATER_COUNT] = nextWater
            prefs[Keys.ANOMALY_POINTS] = (currentAnomaly + anomalyDelta).coerceIn(0, 100)
        }
    }

    suspend fun recordGroceryOrder(anomalyDelta: Int) {
        context.pxxDataStore.edit { prefs ->
            val nextOrders = (prefs[Keys.GROCERY_ORDER_COUNT] ?: 0) + 1
            val currentAnomaly = prefs[Keys.ANOMALY_POINTS] ?: 0
            prefs[Keys.GROCERY_ORDER_COUNT] = nextOrders
            prefs[Keys.ANOMALY_POINTS] = (currentAnomaly + anomalyDelta).coerceIn(0, 100)
        }
    }

    suspend fun setServerBaseUrl(url: String) {
        context.pxxDataStore.edit { prefs ->
            prefs[Keys.SERVER_BASE_URL] = url.trim().ifBlank { PxxCloudSyncClient.DEFAULT_BASE_URL }
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.pxxDataStore.edit { prefs -> prefs[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.pxxDataStore.edit { prefs -> prefs[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setJumpscareEnabled(enabled: Boolean) {
        context.pxxDataStore.edit { prefs -> prefs[Keys.JUMPSCARE_ENABLED] = enabled }
    }

    suspend fun resetAllToDisguise() {
        context.pxxDataStore.edit { prefs ->
            prefs[Keys.ANOMALY_POINTS] = 0
            prefs[Keys.SLASH_COUNT] = 0
            prefs[Keys.ORCHARD_WATER_COUNT] = 0
            prefs[Keys.GROCERY_ORDER_COUNT] = 0
            prefs[Keys.SAVED_ASSISTS_JSON] = ""
            val tail = prefs[Keys.DEVICE_TAIL] ?: "4404"
            prefs[Keys.ACTIVE_ROOM_CODE] = PxxCloudSyncClient.generateRoomCode(tail, Random.nextInt(999))
        }
    }
}
