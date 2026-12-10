package com.example.network

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/**
 * 拼夕夕跨端云联动客户端（默认直连 https://pxx.syal.site，支持无服务端离线双模降级）
 *
 * 双模原理：
 * 1. 生成的【夕口令】同时包含 https://pxx.syal.site/k/<roomCode> 网页链接 与 ￥PXX-<roomCode>-<payload>￥ 离线编码签章。
 * 2. 当 https://pxx.syal.site 未部署或处于离线环境时：
 *    - 好友复制整段口令打开APP，剪贴板可直接从 <payload> 解码出邀请人尾号、砍价品类与当前民俗异变阶段，立即弹出帮砍弹窗并生成回执口令。
 * 3. 当用户将配套 /cloud-server 部署到 https://pxx.syal.site 后（无需重新打包APK）：
 *    - APP自动通过 HTTPS 同步房间状态，网页粘贴口令或另一台手机APP帮砍，发起方手机会在数秒内实时收到跨端助力与突脸异变事件！
 */
data class ShareTokenPayload(
    val roomCode: String,
    val inviterTail: String,
    val sceneType: String, // "SLASH" | "GROCERY" | "ORCHARD" | "ITEM"
    val itemTitle: String,
    val anomalyStage: Int,
    val isAckReceipt: Boolean = false,
    val helperAlias: String = ""
)

data class CloudAssistEvent(
    val helperAlias: String,
    val cutText: String,
    val folkloreNote: String,
    val timestampText: String
)

data class CloudRoomSnapshot(
    val roomCode: String,
    val onlineSynced: Boolean,
    val inviterTail: String,
    val sceneType: String,
    val itemTitle: String,
    val assistCount: Int,
    val remoteAssists: List<CloudAssistEvent>
)

object PxxCloudSyncClient {

    const val DEFAULT_BASE_URL = "https://pxx.syal.site"

    private val tokenRegex = Regex("""￥PXX-([A-Z0-9]{6})-([A-Za-z0-9_-]+)￥""")
    private val urlCodeRegex = Regex("""pxx\.syal\.site/k/([A-Za-z0-9]{6})""", RegexOption.IGNORE_CASE)

    fun generateRoomCode(deviceTail: String, salt: Int): String {
        val chars = "23456789ABCDEFGHJKLMNPQRSTUVWXYZ"
        var hash = (deviceTail.hashCode() xor (salt * 4404) xor (System.currentTimeMillis().toInt()))
        if (hash < 0) hash = -hash
        return buildString {
            repeat(6) {
                append(chars[hash % chars.length])
                hash /= 7
                hash = hash xor (it * 31 + 17)
                if (hash < 0) hash = -hash
            }
        }
    }

    /** 生成可复制发给微信/QQ好友或粘贴到 https://pxx.syal.site 的高还原拼夕夕口令 */
    fun buildClipboardShareText(
        payload: ShareTokenPayload,
        baseUrl: String = DEFAULT_BASE_URL
    ): String {
        val json = JSONObject().apply {
            put("r", payload.roomCode)
            put("u", payload.inviterTail)
            put("t", payload.sceneType)
            put("i", payload.itemTitle.take(18))
            put("s", payload.anomalyStage)
            put("a", if (payload.isAckReceipt) 1 else 0)
            put("h", payload.helperAlias.take(12))
        }
        val encoded = Base64.encodeToString(
            json.toString().toByteArray(StandardCharsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
        val cleanBase = baseUrl.trimEnd('/')
        return if (payload.isAckReceipt) {
            "【拼夕夕】我已帮尾号${payload.inviterTail}完成拼单应约，复制整段文字打开拼夕夕查收助力回执 ${cleanBase}/k/${payload.roomCode} ￥PXX-${payload.roomCode}-${encoded}￥"
        } else {
            val actionCopy = when (payload.sceneType) {
                "GROCERY" -> "正在幸福里B2冷柜凑单次日自提《${payload.itemTitle}》，差1人免配送费"
                "ORCHARD" -> "在夕夕果园种的果树仅差最后1滴夜露成熟，帮TA浇水免费领整箱水果"
                "ITEM" -> "发起《${payload.itemTitle}》两人拼团，差1人0.01元成团发货"
                else -> "正在参加【现金500元免单】，仅差最后0.01元即可提现到账"
            }
            "【拼夕夕】尾号${payload.inviterTail}的好友${actionCopy}！复制整段话打开拼夕夕APP，或点击 ${cleanBase}/k/${payload.roomCode} 帮TA砍一刀 ￥PXX-${payload.roomCode}-${encoded}￥"
        }
    }

    /** 从剪贴板文本或深链URL中解析夕口令（离线也可完整解析） */
    fun parseFromClipboardOrUri(rawText: String): ShareTokenPayload? {
        if (rawText.isBlank()) return null
        val match = tokenRegex.find(rawText)
        if (match != null) {
            val code = match.groupValues[1]
            val b64 = match.groupValues[2]
            return try {
                val decoded = String(
                    Base64.decode(b64, Base64.URL_SAFE),
                    StandardCharsets.UTF_8
                )
                val obj = JSONObject(decoded)
                ShareTokenPayload(
                    roomCode = obj.optString("r", code),
                    inviterTail = obj.optString("u", "4404"),
                    sceneType = obj.optString("t", "SLASH"),
                    itemTitle = obj.optString("i", "500元现金免单"),
                    anomalyStage = obj.optInt("s", 1),
                    isAckReceipt = obj.optInt("a", 0) == 1,
                    helperAlias = obj.optString("h", "")
                )
            } catch (_: Throwable) {
                ShareTokenPayload(
                    roomCode = code,
                    inviterTail = "4404",
                    sceneType = "SLASH",
                    itemTitle = "500元现金免单",
                    anomalyStage = 1
                )
            }
        }
        val urlMatch = urlCodeRegex.find(rawText)
        if (urlMatch != null) {
            val code = urlMatch.groupValues[1].uppercase()
            return ShareTokenPayload(
                roomCode = code,
                inviterTail = "4404",
                sceneType = "SLASH",
                itemTitle = "好友分享拼单",
                anomalyStage = 1
            )
        }
        return null
    }

    /** 向 https://pxx.syal.site 创建或更新分享房间（若未部署则在2.4秒内静默降级为离线口令模式） */
    suspend fun createOrSyncRoom(
        payload: ShareTokenPayload,
        baseUrl: String = DEFAULT_BASE_URL
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val endpoint = "${baseUrl.trimEnd('/')}/api/v1/rooms"
            val body = JSONObject().apply {
                put("roomCode", payload.roomCode)
                put("inviterTail", payload.inviterTail)
                put("sceneType", payload.sceneType)
                put("itemTitle", payload.itemTitle)
                put("anomalyStage", payload.anomalyStage)
            }
            val resp = requestJson(endpoint, "POST", body)
            resp?.optBoolean("ok", false) == true
        } catch (_: Throwable) {
            false
        }
    }

    /** 好友端（APP或网页）提交“帮砍一刀 / 应约拼单”到 https://pxx.syal.site */
    suspend fun submitAssistToCloud(
        roomCode: String,
        helperAlias: String,
        anomalyStage: Int,
        baseUrl: String = DEFAULT_BASE_URL
    ): CloudRoomSnapshot? = withContext(Dispatchers.IO) {
        try {
            val endpoint = "${baseUrl.trimEnd('/')}/api/v1/rooms/$roomCode/assist"
            val body = JSONObject().apply {
                put("helperAlias", helperAlias)
                put("anomalyStage", anomalyStage)
            }
            val resp = requestJson(endpoint, "POST", body) ?: return@withContext null
            parseRoomSnapshot(resp)
        } catch (_: Throwable) {
            null
        }
    }

    /** 轮询查询 https://pxx.syal.site 上是否有真实好友在网页或另一台手机帮砍了当前房间 */
    suspend fun fetchRoomSnapshot(
        roomCode: String,
        baseUrl: String = DEFAULT_BASE_URL
    ): CloudRoomSnapshot? = withContext(Dispatchers.IO) {
        try {
            val endpoint = "${baseUrl.trimEnd('/')}/api/v1/rooms/$roomCode"
            val resp = requestJson(endpoint, "GET", null) ?: return@withContext null
            parseRoomSnapshot(resp)
        } catch (_: Throwable) {
            null
        }
    }

    /** 检测 https://pxx.syal.site 服务是否已上线 */
    suspend fun pingServerHealth(baseUrl: String = DEFAULT_BASE_URL): Boolean = withContext(Dispatchers.IO) {
        try {
            val endpoint = "${baseUrl.trimEnd('/')}/api/v1/health"
            val resp = requestJson(endpoint, "GET", null)
            resp?.optBoolean("ok", false) == true
        } catch (_: Throwable) {
            false
        }
    }

    private fun parseRoomSnapshot(resp: JSONObject): CloudRoomSnapshot? {
        val room = resp.optJSONObject("room") ?: return null
        val arr = room.optJSONArray("assists") ?: JSONArray()
        val list = mutableListOf<CloudAssistEvent>()
        for (i in 0 until arr.length()) {
            val item = arr.optJSONObject(i) ?: continue
            list.add(
                CloudAssistEvent(
                    helperAlias = item.optString("helperAlias", "同城好友"),
                    cutText = item.optString("cutText", "-0.009元"),
                    folkloreNote = item.optString("folkloreNote", "刚刚 · 跨端应约帮砍"),
                    timestampText = item.optString("timeText", "刚刚")
                )
            )
        }
        return CloudRoomSnapshot(
            roomCode = room.optString("roomCode", ""),
            onlineSynced = true,
            inviterTail = room.optString("inviterTail", "4404"),
            sceneType = room.optString("sceneType", "SLASH"),
            itemTitle = room.optString("itemTitle", "500元现金免单"),
            assistCount = list.size,
            remoteAssists = list
        )
    }

    private fun requestJson(urlStr: String, method: String, body: JSONObject?): JSONObject? {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = method
            connectTimeout = 2400
            readTimeout = 2800
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "PxxAndroid/1.0")
            if (body != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
            }
        }
        return try {
            if (body != null) {
                OutputStreamWriter(conn.outputStream, StandardCharsets.UTF_8).use { writer ->
                    writer.write(body.toString())
                    writer.flush()
                }
            }
            val code = conn.responseCode
            if (code in 200..299) {
                val text = conn.inputStream.bufferedReader(StandardCharsets.UTF_8).use { it.readText() }
                JSONObject(text)
            } else {
                null
            }
        } finally {
            conn.disconnect()
        }
    }
}
