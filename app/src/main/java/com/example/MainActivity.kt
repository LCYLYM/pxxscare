package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.BottomTab
import com.example.model.SubScreen
import com.example.ui.components.ClipboardTokenModal
import com.example.ui.components.JumpscareOverlay
import com.example.ui.components.PxxBottomNavBar
import com.example.ui.components.ShareTokenDialog
import com.example.ui.screens.ChatDetailScreen
import com.example.ui.screens.ChatTabScreen
import com.example.ui.screens.GroceryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrchardScreen
import com.example.ui.screens.OrderLogisticsScreen
import com.example.ui.screens.ProductDetailScreen
import com.example.ui.screens.ProfileTabScreen
import com.example.ui.screens.PromoChannelScreen
import com.example.ui.screens.RechargeScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.SlashFreeScreen
import com.example.ui.screens.VideoTabScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.viewmodel.PxxViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: PxxViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        handleIncomingDeepLink(intent)

        setContent {
            val persisted by viewModel.persistedState.collectAsStateWithLifecycle()

            MyApplicationTheme(anomalyLevel = persisted.anomalyStage) {
                PxxRootApp(
                    viewModel = viewModel,
                    onCopyToSystemClipboard = { label, text ->
                        copyTextToClipboard(label, text)
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingDeepLink(intent)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            inspectSystemClipboard()
        }
    }

    private fun handleIncomingDeepLink(intent: Intent?) {
        val uriStr = intent?.dataString ?: return
        viewModel.inspectClipboardOrDeepLink(uriStr, forceEvenIfSelfCopied = true)
    }

    private fun inspectSystemClipboard() {
        try {
            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
            if (!cm.hasPrimaryClip()) return
            val item = cm.primaryClip?.getItemAt(0) ?: return
            val text = item.coerceToText(this)?.toString() ?: return
            if (text.contains("PXX-") || text.contains("pxx.syal.site", ignoreCase = true)) {
                viewModel.inspectClipboardOrDeepLink(text)
            }
        } catch (_: Throwable) {
            // 部分定制系统限制后台剪贴板时静默跳过
        }
    }

    private fun copyTextToClipboard(label: String, text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
    }
}

@Composable
fun PxxRootApp(
    viewModel: PxxViewModel,
    onCopyToSystemClipboard: (String, String) -> Unit
) {
    val persisted by viewModel.persistedState.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentSub = uiState.currentSubScreen

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (currentSub == SubScreen.None) {
                    PxxBottomNavBar(
                        currentTab = uiState.currentTab,
                        unreadChatCount = uiState.totalUnreadChats,
                        anomalyStage = persisted.anomalyStage,
                        onSelectTab = { viewModel.selectTab(it) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentSub) {
                    SubScreen.None -> {
                        when (uiState.currentTab) {
                            BottomTab.HOME -> HomeScreen(
                                selectedCategory = uiState.selectedHomeCategory,
                                anomalyStage = persisted.anomalyStage,
                                formatFlashTimer = { offset -> viewModel.formatFlashTimer(offset) },
                                onSelectCategory = { viewModel.selectHomeCategory(it) },
                                onOpenSubScreen = { viewModel.openSubScreen(it) },
                                onTriggerCameraScare = { type, msg -> viewModel.triggerJumpscare(type, msg) }
                            )

                            BottomTab.VIDEO -> VideoTabScreen(
                                anomalyStage = persisted.anomalyStage,
                                onShareVideoToken = { author ->
                                    viewModel.openShareSheet("SLASH", "${author}同款免单")
                                }
                            )

                            BottomTab.CHAT -> ChatTabScreen(
                                chatMessagesMap = uiState.chatMessagesMap,
                                readThreadIds = uiState.readThreadIds,
                                onOpenThread = { viewModel.openSubScreen(SubScreen.ChatDetail(it)) }
                            )

                            BottomTab.PROFILE -> ProfileTabScreen(
                                persistedState = persisted,
                                cloudOnline = uiState.cloudServerOnline,
                                onOpenSubScreen = { viewModel.openSubScreen(it) },
                                onOpenShareTest = { viewModel.openShareSheet("SLASH", "500元现金免单") },
                                onRefreshCloud = {
                                    viewModel.refreshCloudStatusAndRoom()
                                    viewModel.showToast("正在连接 ${persisted.serverBaseUrl} ...")
                                },
                                onUpdateServerUrl = { viewModel.updateServerUrl(it) },
                                onToggleSound = { viewModel.setSoundEnabled(it) },
                                onToggleHaptics = { viewModel.setHapticsEnabled(it) },
                                onToggleJumpscare = { viewModel.setJumpscareEnabled(it) },
                                onResetDisguise = { viewModel.resetToPureDisguise() }
                            )

                            BottomTab.COUPON -> {
                                // 点击中央领券直接打开 SlashFreeScreen
                            }
                        }
                    }

                    is SubScreen.SlashFree -> {
                        val (rem, ratio) = viewModel.getSlashRemainingAndProgress()
                        SlashFreeScreen(
                            slashCount = persisted.slashCount,
                            anomalyStage = persisted.anomalyStage,
                            remainingAmountText = rem,
                            progressRatio = ratio,
                            lastWheelResult = uiState.lastSlashWheelResult,
                            helpers = viewModel.getVisibleSlashHelpers(),
                            cloudOnline = uiState.cloudServerOnline,
                            roomCode = persisted.activeRoomCode,
                            onPerformSlash = { viewModel.performSlashCut() },
                            onShareSlashToken = { viewModel.openShareSheet("SLASH", "500元现金免单") },
                            onBack = { viewModel.navigateBack() }
                        )
                    }

                    is SubScreen.Orchard -> OrchardScreen(
                        waterCount = persisted.orchardWaterCount,
                        anomalyStage = persisted.anomalyStage,
                        waterGrams = uiState.orchardWaterGrams,
                        tasks = uiState.orchardTasks,
                        onWaterTree = { viewModel.waterOrchardTree() },
                        onClaimTask = { viewModel.claimOrchardTask(it) },
                        onInspectRipeFruit = { viewModel.inspectOrchardRipeFruit() },
                        onShareOrchard = { viewModel.openShareSheet("ORCHARD", "老宅果树合种") },
                        onBack = { viewModel.navigateBack() }
                    )

                    is SubScreen.Grocery -> GroceryScreen(
                        anomalyStage = persisted.anomalyStage,
                        distanceMeters = uiState.groceryDistanceMeters,
                        cart = uiState.groceryCart,
                        deviceTail = persisted.deviceTail,
                        onAddCart = { viewModel.addToGroceryCart(it) },
                        onRemoveCart = { viewModel.removeFromGroceryCart(it) },
                        onSubmitOrder = { viewModel.submitGroceryOrder() },
                        onTriggerLockerScare = { type, msg -> viewModel.triggerJumpscare(type, msg) },
                        onShareGrocery = { viewModel.openShareSheet("GROCERY", "幸福里B2冷柜次日自提") },
                        onBack = { viewModel.navigateBack() }
                    )

                    is SubScreen.ProductDetail -> ProductDetailScreen(
                        productId = currentSub.productId,
                        anomalyStage = persisted.anomalyStage,
                        deviceTail = persisted.deviceTail,
                        timerText = viewModel.formatFlashTimer(2),
                        onOpenChat = { threadId, prodId ->
                            viewModel.openSubScreen(SubScreen.ChatDetail(threadId, prodId))
                        },
                        onShareProduct = { prod -> viewModel.openShareSheet("ITEM", prod.posterHeadline, prod.id) },
                        onBuyerPhotoZoomScare = { type, whisper -> viewModel.onBuyerPhotoDeepInspect(type, whisper) },
                        onGroupBuyMatched = { msg -> viewModel.showToast(msg) },
                        onBack = { viewModel.navigateBack() }
                    )

                    is SubScreen.PromoChannel -> PromoChannelScreen(
                        channelType = currentSub.channelType,
                        anomalyStage = persisted.anomalyStage,
                        timerText = viewModel.formatFlashTimer(3),
                        onOpenProduct = { pid -> viewModel.openSubScreen(SubScreen.ProductDetail(pid)) },
                        onBack = { viewModel.navigateBack() }
                    )

                    is SubScreen.Recharge -> RechargeScreen(
                        deviceTail = persisted.deviceTail,
                        anomalyStage = persisted.anomalyStage,
                        onRechargeAction = { msg -> viewModel.showToast(msg) },
                        onBack = { viewModel.navigateBack() }
                    )

                    is SubScreen.ChatDetail -> ChatDetailScreen(
                        threadId = currentSub.threadId,
                        contextProductId = currentSub.contextProductId,
                        anomalyStage = persisted.anomalyStage,
                        isTyping = uiState.chatTypingThreadId == currentSub.threadId,
                        messages = uiState.chatMessagesMap[currentSub.threadId].orEmpty(),
                        onSelectPrompt = { script -> viewModel.sendQuickPrompt(currentSub.threadId, script) },
                        onSendFreeMessage = { text -> viewModel.sendFreeChatMessage(currentSub.threadId, text) },
                        onSendContextProduct = { prod -> viewModel.sendProductConsultCard(currentSub.threadId, prod) },
                        onBack = { viewModel.navigateBack() }
                    )

                    is SubScreen.Search -> SearchScreen(
                        query = uiState.searchQuery,
                        anomalyStage = persisted.anomalyStage,
                        onQueryChange = { viewModel.updateSearchQuery(it) },
                        onOpenProduct = { pid -> viewModel.openSubScreen(SubScreen.ProductDetail(pid)) },
                        onOpenGrocery = { viewModel.openSubScreen(SubScreen.Grocery) },
                        onBack = { viewModel.navigateBack() }
                    )

                    is SubScreen.OrderLogistics -> OrderLogisticsScreen(
                        orderId = currentSub.orderId,
                        anomalyStage = persisted.anomalyStage,
                        deviceTail = persisted.deviceTail,
                        onContactSupport = {
                            viewModel.openSubScreen(SubScreen.ChatDetail("thread_grocery_leader"))
                        },
                        onBack = { viewModel.navigateBack() }
                    )
                }
            }
        }

        ClipboardTokenModal(
            payload = uiState.detectedClipboardPayload,
            onConfirmAssist = {
                viewModel.confirmAssistClipboardToken { ackText ->
                    onCopyToSystemClipboard("pxx_ack", ackText)
                }
            },
            onDismiss = { viewModel.dismissDetectedClipboardModal() }
        )

        ShareTokenDialog(
            shareText = uiState.activeShareDialogText,
            sceneLabel = uiState.activeShareSceneLabel,
            cloudOnline = uiState.cloudServerOnline,
            serverUrl = persisted.serverBaseUrl,
            onCopyText = { text ->
                onCopyToSystemClipboard("pxx_share", text)
                viewModel.dismissShareSheet()
                viewModel.showToast("夕口令已复制！发给朋友或粘贴到 pxx.syal.site 即可联动")
            },
            onManualPasteInspect = { text ->
                viewModel.inspectClipboardOrDeepLink(text, forceEvenIfSelfCopied = true)
            },
            onDismiss = { viewModel.dismissShareSheet() }
        )

        AnimatedVisibility(
            visible = uiState.bannerToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(top = 10.dp, start = 16.dp, end = 16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xE61B1D1F))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text = uiState.bannerToast ?: "",
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        JumpscareOverlay(
            activeJumpscare = uiState.activeJumpscare,
            onFinished = { viewModel.clearJumpscare() }
        )
    }
}
