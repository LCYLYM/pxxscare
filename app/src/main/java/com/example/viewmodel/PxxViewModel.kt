package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PersistedPxxState
import com.example.data.PxxCatalogData
import com.example.data.PxxPreferencesRepository
import com.example.model.ActiveJumpscare
import com.example.model.BottomTab
import com.example.model.ChatMessage
import com.example.model.JumpscareType
import com.example.model.OrchardTask
import com.example.model.PromoChannelType
import com.example.model.QuickReplyScript
import com.example.model.SlashHelperRecord
import com.example.model.SubScreen
import com.example.network.CloudAssistEvent
import com.example.network.PxxCloudSyncClient
import com.example.network.ShareTokenPayload
import com.example.util.PxxSoundEngine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TransientUiState(
    val currentTab: BottomTab = BottomTab.HOME,
    val subScreenStack: List<SubScreen> = emptyList(),
    val selectedHomeCategory: String = "推荐",
    val tenthSecondRemaining: Long = 35977L, // 00:59:57.7
    val orchardTasks: List<OrchardTask> = PxxCatalogData.initialOrchardTasks,
    val orchardWaterGrams: Int = 60,
    val groceryCart: Map<String, Int> = emptyMap(),
    val groceryDistanceMeters: Int = 18,
    val chatMessagesMap: Map<String, List<ChatMessage>> = PxxCatalogData.chatThreads.associate { it.id to it.initialMessages },
    val readThreadIds: Set<String> = emptySet(),
    val activeJumpscare: ActiveJumpscare? = null,
    val detectedClipboardPayload: ShareTokenPayload? = null,
    val activeShareDialogText: String? = null,
    val activeShareSceneLabel: String = "",
    val cloudServerOnline: Boolean = false,
    val remoteCloudAssists: List<CloudAssistEvent> = emptyList(),
    val lastSlashWheelResult: String? = null,
    val bannerToast: String? = null,
    val searchQuery: String = ""
) {
    val currentSubScreen: SubScreen
        get() = subScreenStack.lastOrNull() ?: SubScreen.None

    val totalUnreadChats: Int
        get() = PxxCatalogData.chatThreads.sumOf { thread ->
            if (readThreadIds.contains(thread.id)) 0 else thread.unreadCount
        }
}

class PxxViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PxxPreferencesRepository(application)
    val soundEngine = PxxSoundEngine(application)

    val persistedState: StateFlow<PersistedPxxState> = repository.stateFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = PersistedPxxState()
    )

    private val _uiState = MutableStateFlow(TransientUiState())
    val uiState: StateFlow<TransientUiState> = _uiState.asStateFlow()

    private var lastHandledClipboardRaw: String = ""
    private var lastSelfCopiedRaw: String = ""

    init {
        viewModelScope.launch {
            repository.ensureDeviceIdentity()
        }
        viewModelScope.launch {
            persistedState.collect { state ->
                soundEngine.hapticsEnabled = state.hapticsEnabled
                soundEngine.soundEnabled = state.soundEnabled
            }
        }
        // 0.1秒高频电商倒计时驱动（1:1还原 00:59:57.7 跳字感）
        viewModelScope.launch {
            while (true) {
                delay(100L)
                _uiState.update { s ->
                    val next = if (s.tenthSecondRemaining > 12L) s.tenthSecondRemaining - 1L else 35999L
                    s.copy(tenthSecondRemaining = next)
                }
            }
        }
        // 后台非阻塞探测 pxx.syal.site 服务连通性与房间实时跨端帮砍轮询
        viewModelScope.launch {
            delay(600L)
            refreshCloudStatusAndRoom()
            while (true) {
                delay(5500L)
                val sub = _uiState.value.currentSubScreen
                if (sub == SubScreen.SlashFree || _uiState.value.activeShareDialogText != null) {
                    refreshCloudStatusAndRoom()
                }
            }
        }
    }

    fun formatFlashTimer(offsetTenths: Int = 0): String {
        val stage = persistedState.value.anomalyStage
        val raw = (_uiState.value.tenthSecondRemaining + offsetTenths).coerceAtLeast(0L)
        if (stage >= 4 && (raw / 10) % 9L == 0L) {
            return "03:44:04.4"
        }
        val tenths = raw % 10
        val totalSec = raw / 10
        val sec = totalSec % 60
        val min = (totalSec / 60) % 60
        val hr = totalSec / 3600
        return "%02d:%02d:%02d.%d".format(hr, min, sec, tenths)
    }

    fun selectTab(tab: BottomTab) {
        soundEngine.vibrateLight()
        if (tab == BottomTab.COUPON) {
            openSubScreen(SubScreen.SlashFree)
        } else {
            _uiState.update { it.copy(currentTab = tab, subScreenStack = emptyList()) }
        }
    }

    fun openSubScreen(screen: SubScreen) {
        soundEngine.vibrateLight()
        _uiState.update { state ->
            val updatedDist = if (screen == SubScreen.Grocery) {
                when (state.groceryDistanceMeters) {
                    18 -> 9
                    9 -> 3
                    else -> 0
                }
            } else state.groceryDistanceMeters

            val updatedRead = if (screen is SubScreen.ChatDetail) {
                state.readThreadIds + screen.threadId
            } else state.readThreadIds

            state.copy(
                subScreenStack = state.subScreenStack + screen,
                groceryDistanceMeters = updatedDist,
                readThreadIds = updatedRead
            )
        }
    }

    fun navigateBack(): Boolean {
        val stack = _uiState.value.subScreenStack
        return if (stack.isNotEmpty()) {
            _uiState.update { it.copy(subScreenStack = stack.dropLast(1)) }
            true
        } else if (_uiState.value.currentTab != BottomTab.HOME) {
            _uiState.update { it.copy(currentTab = BottomTab.HOME) }
            true
        } else {
            false
        }
    }

    fun selectHomeCategory(cat: String) {
        soundEngine.vibrateLight()
        _uiState.update { it.copy(selectedHomeCategory = cat) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun showToast(msg: String) {
        _uiState.update { it.copy(bannerToast = msg) }
        viewModelScope.launch {
            delay(2800L)
            _uiState.update { if (it.bannerToast == msg) it.copy(bannerToast = null) else it }
        }
    }

    fun triggerJumpscare(type: JumpscareType, whisper: String) {
        if (!persistedState.value.jumpscareEnabled) {
            soundEngine.playFolkloreKnock()
            showToast(whisper)
            return
        }
        soundEngine.playJumpscareSting()
        _uiState.update {
            it.copy(activeJumpscare = ActiveJumpscare(type = type, flashWhisper = whisper))
        }
    }

    fun clearJumpscare() {
        _uiState.update { it.copy(activeJumpscare = null) }
    }

    // ========================================================================
    // 砍一刀核心逻辑（芝诺悖论小数位 + 民俗借运异变 + 第5刀静默突脸）
    // ========================================================================
    fun performSlashCut() {
        val currentSlash = persistedState.value.slashCount
        val nextCutIndex = currentSlash + 1
        viewModelScope.launch {
            repository.recordSlash(anomalyDelta = if (nextCutIndex >= 3) 9 else 5)
        }

        when {
            nextCutIndex <= 2 -> {
                soundEngine.playCoinDing()
                val msg = if (nextCutIndex == 1) "暴击砍掉 0.40 元！仅差最后 0.10 元" else "好运连连砍掉 0.09 元！仅差 0.01 元"
                _uiState.update { it.copy(lastSlashWheelResult = msg) }
            }
            nextCutIndex == 3 -> {
                soundEngine.playCoinDing()
                _uiState.update { it.copy(lastSlashWheelResult = "抽中【红绳压岁铜钱碎片】，砍掉 0.009 元") }
            }
            nextCutIndex == 4 -> {
                soundEngine.playFolkloreKnock()
                _uiState.update { it.copy(lastSlashWheelResult = "抽中【替身草人纸样 x1】，附近空置房已自动应单") }
            }
            nextCutIndex == 5 -> {
                // 经典恐怖节奏：先给0.55秒诡异空拍延迟，再突然猫眼突脸，随后秒切喜庆电商提示
                _uiState.update { it.copy(lastSlashWheelResult = "正在连接门外附近设备...") }
                viewModelScope.launch {
                    soundEngine.playFolkloreKnock()
                    delay(580L)
                    triggerJumpscare(
                        type = JumpscareType.PEEPHOLE_FACE,
                        whisper = "差一分钱也是买命钱，谁让你一直点的？"
                    )
                    delay(850L)
                    _uiState.update {
                        it.copy(lastSlashWheelResult = "网络开小差啦亲~ 仅差 0.00001 元，快复制夕口令找朋友替您应一刀吧")
                    }
                }
            }
            else -> {
                soundEngine.playFolkloreKnock()
                _uiState.update {
                    it.copy(lastSlashWheelResult = "尾款不足 0.000001 元，已登记您今晚子时生辰作保（不可撤回）")
                }
            }
        }
    }

    fun getSlashRemainingAndProgress(): Pair<String, Float> {
        val cuts = persistedState.value.slashCount + _uiState.value.remoteCloudAssists.size
        return when (cuts) {
            0 -> "0.50" to 0.9990f
            1 -> "0.10" to 0.9998f
            2 -> "0.01" to 0.9999f
            3 -> "0.001" to 0.99995f
            4 -> "0.0001" to 0.99998f
            else -> "0.00001" to 0.99999f
        }
    }

    fun getVisibleSlashHelpers(): List<SlashHelperRecord> {
        val cuts = persistedState.value.slashCount
        val remoteRecords = _uiState.value.remoteCloudAssists.map { ev ->
            SlashHelperRecord(
                helperName = "跨端好友「${ev.helperAlias}」",
                timeAndLocation = "${ev.timestampText} · ${ev.folkloreNote}",
                cutAmountText = ev.cutText,
                isAnomalous = true
            )
        }
        val localCount = (cuts + 1).coerceIn(1, PxxCatalogData.slashHelperPool.size)
        return remoteRecords + PxxCatalogData.slashHelperPool.take(localCount)
    }

    // ========================================================================
    // 夕夕果园（门前老歪脖槐）互动
    // ========================================================================
    fun waterOrchardTree() {
        val currentGrams = _uiState.value.orchardWaterGrams
        if (currentGrams < 10) {
            showToast("水滴不足10g，请先完成下方领水任务")
            return
        }
        val nextCount = persistedState.value.orchardWaterCount + 1
        if (nextCount <= 2) {
            soundEngine.playCoinDing()
        } else {
            soundEngine.playFolkloreKnock()
        }
        _uiState.update { it.copy(orchardWaterGrams = (it.orchardWaterGrams - 10).coerceAtLeast(0)) }
        viewModelScope.launch {
            repository.recordOrchardWater(anomalyDelta = 8)
        }
        if (nextCount == 4) {
            showToast("果树品种已更新：幸福里7栋地基老歪脖槐（已挂红布条）")
        }
    }

    fun claimOrchardTask(taskId: String) {
        val task = _uiState.value.orchardTasks.find { it.id == taskId } ?: return
        if (task.completed) return
        soundEngine.playCoinDing()
        _uiState.update { state ->
            state.copy(
                orchardWaterGrams = state.orchardWaterGrams + task.rewardGrams,
                orchardTasks = state.orchardTasks.map {
                    if (it.id == taskId) it.copy(completed = true) else it
                }
            )
        }
        viewModelScope.launch {
            repository.addAnomalyPoints(6)
        }
    }

    fun inspectOrchardRipeFruit() {
        viewModelScope.launch {
            repository.addAnomalyPoints(8)
        }
        triggerJumpscare(
            type = JumpscareType.ORCHARD_HUAI_EYE,
            whisper = "树根扎进你屋地板底下了，别摘红布条系着的果子"
        )
    }

    // ========================================================================
    // 夕夕买菜自提点互动
    // ========================================================================
    fun addToGroceryCart(itemId: String) {
        soundEngine.playCoinDing()
        _uiState.update { state ->
            val current = state.groceryCart[itemId] ?: 0
            state.copy(groceryCart = state.groceryCart + (itemId to (current + 1)))
        }
    }

    fun removeFromGroceryCart(itemId: String) {
        soundEngine.vibrateLight()
        _uiState.update { state ->
            val current = state.groceryCart[itemId] ?: 0
            val nextMap = if (current <= 1) state.groceryCart - itemId else state.groceryCart + (itemId to (current - 1))
            state.copy(groceryCart = nextMap)
        }
    }

    fun submitGroceryOrder() {
        soundEngine.playFolkloreKnock()
        viewModelScope.launch {
            repository.recordGroceryOrder(anomalyDelta = 12)
        }
        _uiState.update { it.copy(groceryCart = emptyMap(), groceryDistanceMeters = 0) }
    }

    // ========================================================================
    // 聊天客服 / 团长对话交互
    // ========================================================================
    fun sendQuickPrompt(threadId: String, script: QuickReplyScript) {
        soundEngine.vibrateLight()
        val stage = persistedState.value.anomalyStage
        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            fromSelf = true,
            senderLabel = "我",
            content = script.userText,
            timestamp = "刚刚"
        )
        _uiState.update { state ->
            val old = state.chatMessagesMap[threadId].orEmpty()
            state.copy(chatMessagesMap = state.chatMessagesMap + (threadId to (old + userMsg)))
        }

        viewModelScope.launch {
            repository.addAnomalyPoints(7)
            delay(650L)
            val useAnomaly = stage >= 1
            val replyText = if (useAnomaly) script.anomalyReply else script.normalReply
            val replyMsg = ChatMessage(
                id = "r_${System.currentTimeMillis()}",
                fromSelf = false,
                senderLabel = "对方",
                content = replyText,
                timestamp = if (stage >= 3) "03:44" else "刚刚",
                isSystemAlert = stage >= 3
            )
            soundEngine.playFolkloreKnock()
            _uiState.update { state ->
                val old = state.chatMessagesMap[threadId].orEmpty()
                state.copy(chatMessagesMap = state.chatMessagesMap + (threadId to (old + replyMsg)))
            }
            if (useAnomaly && script.triggerJumpscareOnHighAnomaly != null) {
                delay(900L)
                triggerJumpscare(
                    type = script.triggerJumpscareOnHighAnomaly,
                    whisper = "别问了，他就在门外听着呢"
                )
            }
        }
    }

    fun onBuyerPhotoDeepInspect(jumpscareType: JumpscareType) {
        viewModelScope.launch {
            repository.addAnomalyPoints(8)
        }
        triggerJumpscare(
            type = jumpscareType,
            whisper = "你在看晒图里的反光，反光里的人也在看你"
        )
    }

    // ========================================================================
    // 剪贴板【夕口令】识别 + https://pxx.syal.site 跨端联动
    // ========================================================================
    fun openShareSheet(sceneType: String, itemTitle: String) {
        val state = persistedState.value
        val roomCode = state.activeRoomCode.ifBlank {
            PxxCloudSyncClient.generateRoomCode(state.deviceTail, 1)
        }
        val payload = ShareTokenPayload(
            roomCode = roomCode,
            inviterTail = state.deviceTail,
            sceneType = sceneType,
            itemTitle = itemTitle,
            anomalyStage = state.anomalyStage
        )
        val shareText = PxxCloudSyncClient.buildClipboardShareText(payload, state.serverBaseUrl)
        lastSelfCopiedRaw = shareText
        _uiState.update {
            it.copy(
                activeShareDialogText = shareText,
                activeShareSceneLabel = itemTitle
            )
        }
        viewModelScope.launch {
            val synced = PxxCloudSyncClient.createOrSyncRoom(payload, state.serverBaseUrl)
            _uiState.update { it.copy(cloudServerOnline = synced || it.cloudServerOnline) }
        }
    }

    fun dismissShareSheet() {
        _uiState.update { it.copy(activeShareDialogText = null) }
    }

    /** 当APP获得窗口焦点或收到DeepLink时检查剪贴板/链接口令 */
    fun inspectClipboardOrDeepLink(rawText: String, forceEvenIfSelfCopied: Boolean = false) {
        val trimmed = rawText.trim()
        if (trimmed.isBlank()) return
        if (!forceEvenIfSelfCopied && (trimmed == lastHandledClipboardRaw || trimmed == lastSelfCopiedRaw)) {
            return
        }
        val parsed = PxxCloudSyncClient.parseFromClipboardOrUri(trimmed) ?: return
        lastHandledClipboardRaw = trimmed
        soundEngine.playCoinDing()
        _uiState.update { it.copy(detectedClipboardPayload = parsed) }
    }

    fun dismissDetectedClipboardModal() {
        _uiState.update { it.copy(detectedClipboardPayload = null) }
    }

    /** 好友端点击“立即帮TA砍一刀 / 应约拼单”：同步至 pxx.syal.site 并生成回执口令 */
    fun confirmAssistClipboardToken(onCopyReceiptToClipboard: (String) -> Unit) {
        val payload = _uiState.value.detectedClipboardPayload ?: return
        val myTail = persistedState.value.deviceTail
        _uiState.update { it.copy(detectedClipboardPayload = null) }

        if (payload.isAckReceipt) {
            // 收到好友发回的离线回执口令！直接计入当前助力榜并触发异变
            val helperLabel = payload.helperAlias.ifBlank { "尾号$myTail" }
            val newEvent = CloudAssistEvent(
                helperAlias = helperLabel,
                cutText = "-0.009元",
                folkloreNote = "回执口令已应约 · 替您分担半柱香",
                timestampText = "刚刚"
            )
            soundEngine.playFolkloreKnock()
            _uiState.update {
                it.copy(remoteCloudAssists = listOf(newEvent) + it.remoteCloudAssists)
            }
            openSubScreen(SubScreen.SlashFree)
            showToast("好友「$helperLabel」已通过口令替您应下一刀！")
            return
        }

        viewModelScope.launch {
            repository.addAnomalyPoints(10)
            val baseUrl = persistedState.value.serverBaseUrl
            val snap = PxxCloudSyncClient.submitAssistToCloud(
                roomCode = payload.roomCode,
                helperAlias = "尾号$myTail",
                anomalyStage = persistedState.value.anomalyStage,
                baseUrl = baseUrl
            )
            // 同时生成一份离线也可回传的回执口令写入剪贴板
            val ackPayload = payload.copy(
                isAckReceipt = true,
                helperAlias = "尾号$myTail"
            )
            val ackText = PxxCloudSyncClient.buildClipboardShareText(ackPayload, baseUrl)
            lastSelfCopiedRaw = ackText
            onCopyReceiptToClipboard(ackText)

            soundEngine.playFolkloreKnock()
            if (snap != null) {
                _uiState.update { it.copy(cloudServerOnline = true) }
                showToast("已通过 pxx.syal.site 实时帮尾号${payload.inviterTail}应下一刀！")
            } else {
                showToast("已帮砍成功！回执夕口令已复制，可发回给好友查收")
            }
            delay(500L)
            if (payload.anomalyStage >= 2 || persistedState.value.anomalyStage >= 2) {
                triggerJumpscare(
                    type = JumpscareType.PEEPHOLE_FACE,
                    whisper = "别人的买命单你也敢随便点？今晚算你一份"
                )
            }
        }
    }

    fun refreshCloudStatusAndRoom() {
        viewModelScope.launch {
            val state = persistedState.value
            val healthy = PxxCloudSyncClient.pingServerHealth(state.serverBaseUrl)
            if (!healthy) {
                _uiState.update { it.copy(cloudServerOnline = false) }
                return@launch
            }
            val prevCount = _uiState.value.remoteCloudAssists.size
            val snap = if (state.activeRoomCode.isNotBlank()) {
                PxxCloudSyncClient.fetchRoomSnapshot(state.activeRoomCode, state.serverBaseUrl)
            } else null

            _uiState.update { ui ->
                ui.copy(
                    cloudServerOnline = true,
                    remoteCloudAssists = snap?.remoteAssists ?: ui.remoteCloudAssists
                )
            }
            if (snap != null && snap.remoteAssists.size > prevCount) {
                val newest = snap.remoteAssists.firstOrNull()
                soundEngine.playFolkloreKnock()
                showToast("云端实时联动：${newest?.helperAlias ?: "好友"} 在 pxx.syal.site 替您砍了一刀！")
            }
        }
    }

    // ========================================================================
    // 个人中心设置与一键恢复日常伪装
    // ========================================================================
    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHapticsEnabled(enabled) }
    }

    fun setJumpscareEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setJumpscareEnabled(enabled) }
    }

    fun updateServerUrl(url: String) {
        viewModelScope.launch {
            repository.setServerBaseUrl(url)
            delay(150L)
            refreshCloudStatusAndRoom()
            showToast("云联动域名已保存")
        }
    }

    fun resetToPureDisguise() {
        viewModelScope.launch {
            repository.resetAllToDisguise()
            _uiState.update {
                TransientUiState(
                    currentTab = BottomTab.HOME,
                    cloudServerOnline = it.cloudServerOnline,
                    bannerToast = "已恢复100%正常拼夕夕伪装状态，可放心交给朋友体验"
                )
            }
        }
    }
}
