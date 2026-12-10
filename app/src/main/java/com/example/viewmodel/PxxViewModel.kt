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
import com.example.model.PxxProduct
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
    val chatTypingThreadId: String? = null,
    val activeJumpscare: ActiveJumpscare? = null,
    val detectedClipboardPayload: ShareTokenPayload? = null,
    val activeShareDialogText: String? = null,
    val activeShareSceneLabel: String = "",
    val cloudServerOnline: Boolean = false,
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
        viewModelScope.launch {
            while (true) {
                delay(100L)
                _uiState.update { s ->
                    val next = if (s.tenthSecondRemaining > 12L) s.tenthSecondRemaining - 1L else 35999L
                    s.copy(tenthSecondRemaining = next)
                }
            }
        }
        viewModelScope.launch {
            delay(700L)
            refreshCloudStatusAndRoom()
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
    // 砍一刀核心逻辑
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
                soundEngine.playFolkloreKnock()
                _uiState.update { it.copy(lastSlashWheelResult = "抽中【红绳压口铜钱碎片】，砍掉 0.009 元") }
            }
            nextCutIndex == 4 -> {
                soundEngine.playFolkloreKnock()
                _uiState.update { it.copy(lastSlashWheelResult = "抽中【替身草人纸样 x1】，对门空置房已自动应单") }
            }
            nextCutIndex == 5 -> {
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
        val state = persistedState.value
        val cuts = state.slashCount + state.savedTokenAssists.size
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
        val state = persistedState.value
        val remoteRecords = state.savedTokenAssists.map { ev ->
            SlashHelperRecord(
                helperName = "口令好友「${ev.helperAlias}」",
                timeAndLocation = "${ev.timestampText} · ${ev.folkloreNote}",
                cutAmountText = ev.cutText,
                isAnomalous = true
            )
        }
        val localCount = (state.slashCount + 1).coerceIn(1, PxxCatalogData.slashHelperPool.size)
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
        if (nextCount == 3) {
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
    // 聊天客服 / 团长对话交互（支持快捷追问、自由输入提问、发送商品咨询卡）
    // ========================================================================
    private fun dispatchChatExchange(
        threadId: String,
        userText: String,
        normalReply: String,
        anomalyReply: String,
        scareOnAnomaly: JumpscareType? = null
    ) {
        soundEngine.vibrateLight()
        val stage = persistedState.value.anomalyStage
        val threadTitle = PxxCatalogData.chatThreads.find { it.id == threadId }?.title ?: "对方"
        val userMsg = ChatMessage(
            id = "u_${System.currentTimeMillis()}",
            fromSelf = true,
            senderLabel = "我",
            content = userText,
            timestamp = "刚刚"
        )
        _uiState.update { state ->
            val old = state.chatMessagesMap[threadId].orEmpty()
            state.copy(
                chatMessagesMap = state.chatMessagesMap + (threadId to (old + userMsg)),
                chatTypingThreadId = threadId
            )
        }

        viewModelScope.launch {
            repository.addAnomalyPoints(7)
            delay(650L)
            val useAnomaly = stage >= 1
            val replyText = if (useAnomaly) anomalyReply else normalReply
            val replyMsg = ChatMessage(
                id = "r_${System.currentTimeMillis()}",
                fromSelf = false,
                senderLabel = threadTitle,
                content = replyText,
                timestamp = if (useAnomaly) "03:44" else "刚刚",
                isSystemAlert = useAnomaly
            )
            soundEngine.playFolkloreKnock()
            _uiState.update { state ->
                val old = state.chatMessagesMap[threadId].orEmpty()
                state.copy(
                    chatMessagesMap = state.chatMessagesMap + (threadId to (old + replyMsg)),
                    chatTypingThreadId = null
                )
            }
            if (useAnomaly && scareOnAnomaly != null) {
                delay(850L)
                triggerJumpscare(
                    type = scareOnAnomaly,
                    whisper = "别问了，他就在门外听着呢"
                )
            }
        }
    }

    fun sendQuickPrompt(threadId: String, script: QuickReplyScript) {
        dispatchChatExchange(
            threadId = threadId,
            userText = script.userText,
            normalReply = script.normalReply,
            anomalyReply = script.anomalyReply,
            scareOnAnomaly = script.triggerJumpscareOnHighAnomaly
        )
    }

    fun sendFreeChatMessage(threadId: String, rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val thread = PxxCatalogData.chatThreads.find { it.id == threadId } ?: PxxCatalogData.chatThreads.first()
        val scare = if (text.contains("谁") || text.contains("退") || text.contains("死")) JumpscareType.PEEPHOLE_FACE else null
        dispatchChatExchange(
            threadId = threadId,
            userText = text,
            normalReply = thread.autoFallbackNormal,
            anomalyReply = thread.autoFallbackEerie,
            scareOnAnomaly = scare
        )
    }

    fun sendProductConsultCard(threadId: String, product: PxxProduct) {
        dispatchChatExchange(
            threadId = threadId,
            userText = "咨询商品：《${product.posterHeadline}》 ¥${product.priceText}",
            normalReply = "亲亲，这款商品现在拼单享限时补贴价，今天拍下今晚就能安排同城出库哦。",
            anomalyReply = "亲亲，您看的这件《${product.posterHeadline}》正好有一件幸福里同单元未签收的现成包裹，今晚03:44直接给您转放门口地垫哈。",
            scareOnAnomaly = product.buyerPhotoJumpscare
        )
    }

    fun onBuyerPhotoDeepInspect(jumpscareType: JumpscareType, whisper: String = "你在看晒图里的反光，反光里的人也在看你") {
        viewModelScope.launch {
            repository.addAnomalyPoints(8)
        }
        triggerJumpscare(
            type = jumpscareType,
            whisper = whisper
        )
    }

    // ========================================================================
    // 纯口令无服务端状态链整合
    // ========================================================================
    fun openShareSheet(sceneType: String, itemTitle: String, productId: String = "") {
        val state = persistedState.value
        val roomCode = state.activeRoomCode.ifBlank {
            PxxCloudSyncClient.generateRoomCode(state.deviceTail, 1)
        }
        val payload = ShareTokenPayload(
            roomCode = roomCode,
            inviterTail = state.deviceTail,
            sceneType = sceneType,
            itemTitle = itemTitle,
            productId = productId,
            cutCount = (state.slashCount + state.savedTokenAssists.size).coerceAtLeast(1),
            anomalyStage = state.anomalyStage,
            helperChain = state.savedTokenAssists
        )
        val shareText = PxxCloudSyncClient.buildClipboardShareText(payload, state.serverBaseUrl)
        lastSelfCopiedRaw = shareText
        _uiState.update {
            it.copy(
                activeShareDialogText = shareText,
                activeShareSceneLabel = itemTitle
            )
        }
    }

    fun dismissShareSheet() {
        _uiState.update { it.copy(activeShareDialogText = null) }
    }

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

    fun confirmAssistClipboardToken(onCopyReceiptToClipboard: (String) -> Unit) {
        val payload = _uiState.value.detectedClipboardPayload ?: return
        val state = persistedState.value
        val myTail = state.deviceTail
        _uiState.update { it.copy(detectedClipboardPayload = null) }

        val isOwnRoomReceipt = payload.isAckReceipt && payload.roomCode.isNotBlank() && payload.roomCode == state.activeRoomCode
        if (isOwnRoomReceipt) {
            val incomingChain = payload.helperChain.ifEmpty {
                listOf(
                    CloudAssistEvent(
                        helperAlias = payload.helperAlias.ifBlank { "同城拼友" },
                        cutText = "-0.009元",
                        folkloreNote = "回执口令已应约 · 替您分担半柱香",
                        timestampText = "刚刚"
                    )
                )
            }
            viewModelScope.launch {
                repository.mergeTokenAssists(incomingChain, payload.anomalyStage)
            }
            soundEngine.playFolkloreKnock()
            openSubScreen(SubScreen.SlashFree)
            showToast("已从口令合并 ${incomingChain.size} 位好友应声记录！")
            return
        }

        val myEvent = CloudAssistEvent(
            helperAlias = "尾号$myTail",
            cutText = if (payload.cutCount >= 2) "-0.0001元" else "-0.009元",
            folkloreNote = "APP剪贴板应声 · 已替号主按手印作保",
            timestampText = "刚刚"
        )
        val updatedChain = (listOf(myEvent) + payload.helperChain).take(8)
        val ackPayload = payload.copy(
            cutCount = payload.cutCount + 1,
            anomalyStage = (maxOf(payload.anomalyStage, state.anomalyStage) + 1).coerceAtMost(4),
            isAckReceipt = true,
            helperAlias = "尾号$myTail",
            helperChain = updatedChain
        )
        val ackText = PxxCloudSyncClient.buildClipboardShareText(ackPayload, state.serverBaseUrl)
        lastSelfCopiedRaw = ackText
        onCopyReceiptToClipboard(ackText)

        viewModelScope.launch {
            repository.addAnomalyPoints(10)
            soundEngine.playFolkloreKnock()
            showToast("已帮砍成功！内嵌接力记录的回执口令已自动复制，发回给好友即可入账")
            delay(480L)
            if (payload.anomalyStage >= 1 || state.anomalyStage >= 1) {
                triggerJumpscare(
                    type = JumpscareType.PEEPHOLE_FACE,
                    whisper = "别人的买命尾款你也敢应？回执口令已经替你签好字了"
                )
            }
        }
    }

    fun refreshCloudStatusAndRoom() {
        viewModelScope.launch {
            val online = PxxCloudSyncClient.pingStaticPagesOnline(persistedState.value.serverBaseUrl)
            _uiState.update { it.copy(cloudServerOnline = online) }
        }
    }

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
            showToast("GitHub Pages 网页域名已更新")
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
