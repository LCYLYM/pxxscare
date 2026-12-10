package com.example.network

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.nio.charset.StandardCharsets

/**
 * 拼夕夕纯口令无服务端状态传递协议 (Stateless Token-Embedded Sync v2)
 *
 * 核心设计：
 * 1. 所有拼单上下文（房间码、发起人尾号、场景、商品ID、累计刀数、民俗侵蚀阶段、完整帮砍人接力链）
 *    直接编码进【夕口令】`￥PXX-<code>-<base64url>￥` 以及静态网页参数 `https://pxx.syal.site/?pxx=<base64url>`。
 * 2. 无需任何后端数据库或云服务器，直接托管在 GitHub Pages 静态网页即可实现：
 *    - APP 复制夕口令 -> 网页打开链接或粘贴口令立即解码还原完整助力榜与进度；
 *    - 网页帮砍 -> 自动把新帮砍人压入接力链生成【回执/接力夕口令】并支持 `pxx://share?pxx=...` 一键唤醒 APP；
 *    - APP 剪贴板识别回执或接力口令 -> 自动合并所有好友助力记录与民俗异变状态！
 */
data class CloudAssistEvent(
    val helperAlias: String,
    val cutText: String,
    val folkloreNote: String,
    val timestampText: String
)

data class ShareTokenPayload(
    val roomCode: String,
    val inviterTail: String,
    val sceneType: String, // "SLASH" | "GROCERY" | "ORCHARD" | "ITEM"
    val itemTitle: String,
    val productId: String = "",
    val cutCount: Int = 1,
    val anomalyStage: Int = 1,
    val isAckReceipt: Boolean = false,
    val helperAlias: String = "",
    val helperChain: List<CloudAssistEvent> = emptyList()
)

object PxxCloudSyncClient {

    const val DEFAULT_BASE_URL = "https://pxx.syal.site"

    private val tokenRegex = Regex("""￥PXX-([A-Z0-9]{6})-([A-Za-z0-9_-]+)￥""")
    private val queryParamRegex = Regex("""[?#&]pxx=([A-Za-z0-9_-]+)""")
    private val legacyUrlCodeRegex = Regex("""pxx\.syal\.site/k/([A-Za-z0-9]{6})""", RegexOption.IGNORE_CASE)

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

    fun encodePayloadBase64(payload: ShareTokenPayload): String {
        val chainArr = JSONArray()
        payload.helperChain.take(8).forEach { ev ->
            chainArr.put("${ev.helperAlias.replace("|", "")}|${ev.cutText}|${ev.folkloreNote.replace("|", "")}")
        }
        val json = JSONObject().apply {
            put("v", 2)
            put("r", payload.roomCode)
            put("u", payload.inviterTail)
            put("t", payload.sceneType)
            put("i", payload.itemTitle.take(20))
            if (payload.productId.isNotBlank()) put("p", payload.productId)
            put("c", payload.cutCount)
            put("s", payload.anomalyStage)
            put("a", if (payload.isAckReceipt) 1 else 0)
            if (payload.helperAlias.isNotBlank()) put("h", payload.helperAlias.take(12))
            if (chainArr.length() > 0) put("l", chainArr)
        }
        return Base64.encodeToString(
            json.toString().toByteArray(StandardCharsets.UTF_8),
            Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING
        )
    }

    /** 生成内嵌完整状态链的纯静态双端通用【夕口令】（同时支持剪贴板识别与 GitHub Pages 直接点开） */
    fun buildClipboardShareText(
        payload: ShareTokenPayload,
        baseUrl: String = DEFAULT_BASE_URL
    ): String {
        val encoded = encodePayloadBase64(payload)
        val cleanBase = baseUrl.trimEnd('/')
        val webLink = "$cleanBase/?pxx=$encoded"
        return if (payload.isAckReceipt) {
            "【拼夕夕】${payload.helperAlias.ifBlank { "同城好友" }}已帮尾号${payload.inviterTail}应下一刀（累计${payload.helperChain.size}人应声），复制整段文字打开拼夕夕APP或点开 $webLink 查收助力回执 ￥PXX-${payload.roomCode}-${encoded}￥"
        } else {
            val actionCopy = when (payload.sceneType) {
                "GROCERY" -> "正在幸福里B2冷柜凑单次日自提《${payload.itemTitle}》，差1人免配送费"
                "ORCHARD" -> "在夕夕果园种的老宅果树仅差最后1瓢夜露成熟，帮TA浇水领整箱红果"
                "ITEM" -> "发起《${payload.itemTitle}》两人拼团，差1人成团交接"
                else -> "正在参加【现金500元免单】，仅差最后0.01元即可打款到账"
            }
            "【拼夕夕】尾号${payload.inviterTail}的好友${actionCopy}！复制整段话打开拼夕夕APP，或直接点开网页 $webLink 帮TA砍一刀 ￥PXX-${payload.roomCode}-${encoded}￥"
        }
    }

    /** 从剪贴板文本、`https://pxx.syal.site/?pxx=...` 或 `pxx://share?pxx=...` 无服务端解码完整状态 */
    fun parseFromClipboardOrUri(rawText: String): ShareTokenPayload? {
        if (rawText.isBlank()) return null

        val tokenMatch = tokenRegex.find(rawText)
        if (tokenMatch != null) {
            val fallbackCode = tokenMatch.groupValues[1]
            val b64 = tokenMatch.groupValues[2]
            return decodeBase64Payload(b64, fallbackCode)
        }

        val queryMatch = queryParamRegex.find(rawText)
        if (queryMatch != null) {
            val b64 = queryMatch.groupValues[1]
            return decodeBase64Payload(b64, "4404AA")
        }

        val legacyMatch = legacyUrlCodeRegex.find(rawText)
        if (legacyMatch != null) {
            val code = legacyMatch.groupValues[1].uppercase()
            return ShareTokenPayload(
                roomCode = code,
                inviterTail = "4404",
                sceneType = "SLASH",
                itemTitle = "500元现金免单",
                anomalyStage = 1
            )
        }
        return null
    }

    private fun decodeBase64Payload(b64: String, fallbackCode: String): ShareTokenPayload {
        return try {
            val decoded = String(Base64.decode(b64, Base64.URL_SAFE), StandardCharsets.UTF_8)
            val obj = JSONObject(decoded)
            val chainList = mutableListOf<CloudAssistEvent>()
            val arr = obj.optJSONArray("l")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val parts = arr.optString(i, "").split("|")
                    if (parts.isNotEmpty() && parts[0].isNotBlank()) {
                        chainList.add(
                            CloudAssistEvent(
                                helperAlias = parts.getOrElse(0) { "同城好友" },
                                cutText = parts.getOrElse(1) { "-0.009元" },
                                folkloreNote = parts.getOrElse(2) { "口令跨端应声" },
                                timestampText = "刚刚"
                            )
                        )
                    }
                }
            }
            val helperAlias = obj.optString("h", "")
            val isAck = obj.optInt("a", 0) == 1
            if (isAck && helperAlias.isNotBlank() && chainList.none { it.helperAlias == helperAlias }) {
                chainList.add(
                    0,
                    CloudAssistEvent(
                        helperAlias = helperAlias,
                        cutText = "-0.009元",
                        folkloreNote = "回执口令已应约 · 替号主分担半柱香",
                        timestampText = "刚刚"
                    )
                )
            }
            ShareTokenPayload(
                roomCode = obj.optString("r", fallbackCode),
                inviterTail = obj.optString("u", "4404"),
                sceneType = obj.optString("t", "SLASH"),
                itemTitle = obj.optString("i", "500元现金免单"),
                productId = obj.optString("p", ""),
                cutCount = obj.optInt("c", 1),
                anomalyStage = obj.optInt("s", 1),
                isAckReceipt = isAck,
                helperAlias = helperAlias,
                helperChain = chainList
            )
        } catch (_: Throwable) {
            ShareTokenPayload(
                roomCode = fallbackCode,
                inviterTail = "4404",
                sceneType = "SLASH",
                itemTitle = "500元现金免单",
                anomalyStage = 1
            )
        }
    }

    /** 探测 GitHub Pages 静态网页端 (`https://pxx.syal.site/manifest.json` 或首页) 是否已发布上线 */
    suspend fun pingStaticPagesOnline(baseUrl: String = DEFAULT_BASE_URL): Boolean = withContext(Dispatchers.IO) {
        try {
            val clean = baseUrl.trimEnd('/')
            val conn = (URL("$clean/manifest.json").openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 2200
                readTimeout = 2500
                setRequestProperty("User-Agent", "PxxAndroid/2.0")
            }
            try {
                conn.responseCode in 200..299
            } finally {
                conn.disconnect()
            }
        } catch (_: Throwable) {
            false
        }
    }

    fun serializeHelpersToJson(list: List<CloudAssistEvent>): String {
        val arr = JSONArray()
        list.take(15).forEach { ev ->
            arr.put(
                JSONObject().apply {
                    put("a", ev.helperAlias)
                    put("c", ev.cutText)
                    put("n", ev.folkloreNote)
                    put("t", ev.timestampText)
                }
            )
        }
        return arr.toString()
    }

    fun deserializeHelpersFromJson(raw: String): List<CloudAssistEvent> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val o = arr.optJSONObject(i) ?: continue
                    add(
                        CloudAssistEvent(
                            helperAlias = o.optString("a", "同城好友"),
                            cutText = o.optString("c", "-0.009元"),
                            folkloreNote = o.optString("n", "口令跨端应声"),
                            timestampText = o.optString("t", "刚刚")
                        )
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }
}
