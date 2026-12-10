package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PersistedPxxState
import com.example.data.PxxCatalogData
import com.example.model.ChatMessage
import com.example.model.QuickReplyScript
import com.example.model.SubScreen
import com.example.ui.theme.PxxBgGray
import com.example.ui.theme.PxxCardWhite
import com.example.ui.theme.PxxDivider
import com.example.ui.theme.PxxGold
import com.example.ui.theme.PxxGroceryGreen
import com.example.ui.theme.PxxRed
import com.example.ui.theme.PxxTextMuted
import com.example.ui.theme.PxxTextPrimary

// ============================================================================
// 1. 夕夕视频（刷视频领现金卡死在 99.9% + 监控回放与高赞民俗提醒热评）
// ============================================================================

@Composable
fun VideoTabScreen(
    anomalyStage: Int,
    onShareVideoToken: (String) -> Unit
) {
    var currentIdx by remember { mutableIntStateOf(0) }
    val video = PxxCatalogData.videos[currentIdx % PxxCatalogData.videos.size]
    val isEerie = anomalyStage >= 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1012))
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // 监控感动态场景画布
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (video.sceneIndex) {
                0 -> {
                    // 卧室老樟木穿衣镜夜视视角
                    drawRect(Brush.verticalGradient(listOf(Color(0xFF131A17), Color(0xFF0B0E0D))))
                    drawRoundRect(Color(0xFF3E2C1E), Offset(w * 0.30f, h * 0.18f), Size(w * 0.40f, h * 0.50f), CornerRadius(8f, 8f))
                    drawRect(Color(0xFF1D2926), Offset(w * 0.33f, h * 0.21f), Size(w * 0.34f, h * 0.44f))
                    drawCircle(Color(0xFFBDC4BE), radius = w * 0.055f, center = Offset(w * 0.52f, h * 0.36f))
                    drawRoundRect(Color(0xFF111615), Offset(w * 0.44f, h * 0.42f), Size(w * 0.16f, h * 0.22f))
                }
                1 -> {
                    // B2地下车库3号冷柜监控视角
                    drawRect(Brush.verticalGradient(listOf(Color(0xFF12171B), Color(0xFF0A0D10))))
                    drawRoundRect(Color(0xFFB0BEC5), Offset(w * 0.22f, h * 0.44f), Size(w * 0.48f, h * 0.24f), CornerRadius(6f, 6f))
                    // 顶开一条黑缝的冰柜盖
                    drawRect(Color(0xFF050505), Offset(w * 0.24f, h * 0.43f), Size(w * 0.44f, 9f))
                    drawRoundRect(Color(0xFF8E1612), Offset(w * 0.74f, h * 0.35f), Size(w * 0.12f, h * 0.28f))
                }
                else -> {
                    // 凌晨房间衣柜门微开伸手视角
                    drawRect(Brush.verticalGradient(listOf(Color(0xFF1A1212), Color(0xFF0B0808))))
                    drawRect(Color(0xFF2D221E), Offset(w * 0.24f, h * 0.16f), Size(w * 0.52f, h * 0.56f))
                    drawRect(Color(0xFF060606), Offset(w * 0.49f, h * 0.16f), Size(18f, h * 0.56f))
                    drawOval(Color(0xFFC9C4B8), Offset(w * 0.47f, h * 0.42f), Size(32f, 14f))
                }
            }
        }

        // 左上角刷视频领现金挂件（永远卡在19.99/20.00元）
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(14.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xAA000000))
                .border(1.dp, PxxGold, RoundedCornerShape(50))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(18.dp).clip(CircleShape).background(PxxGold),
                contentAlignment = Alignment.Center
            ) {
                Text("¥", color = PxxRed, fontSize = 11.sp, fontWeight = FontWeight.Black)
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (isEerie) "领现金卡在 19.999元 · 夜间监控回放" else "刷视频领20元：已攒 19.99 元",
                color = PxxGold,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold
            )
        }

        // 右侧上下切视频与分享按钮栏
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            VideoActionPill("赞 ${video.likeCount}") { }
            VideoActionPill("评 ${video.commentCount}") { }
            VideoActionPill("发口令") { onShareVideoToken(video.authorName) }
            Button(
                onClick = { currentIdx = (currentIdx + 1) % PxxCatalogData.videos.size },
                colors = ButtonDefaults.buttonColors(containerColor = PxxRed),
                shape = RoundedCornerShape(50),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                modifier = Modifier.testTag("next_video_btn")
            ) {
                Text("下一条", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // 底部作者文案 + 置顶网友神评框
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE608090A))))
                .padding(start = 14.dp, end = 88.dp, bottom = 16.dp, top = 24.dp)
        ) {
            Text(video.authorName, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isEerie) video.anomalyTitle else video.title,
                color = Color(0xFFEAEAEA),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0x33FFFFFF))
                    .padding(9.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val comments = if (isEerie) video.anomalyComments else video.topComments
                comments.forEach { c ->
                    Text(
                        text = c,
                        color = if (isEerie) Color(0xFFFFCDD2) else Color(0xFFFFF9C4),
                        fontSize = 11.5.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun VideoActionPill(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0x66000000))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 7.dp)
    ) {
        Text(label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

// ============================================================================
// 2. 聊天列表（23条未读红点）与互动式客服/买菜团长对话页
// ============================================================================

@Composable
fun ChatTabScreen(
    chatMessagesMap: Map<String, List<ChatMessage>>,
    readThreadIds: Set<String>,
    onOpenThread: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PxxBgGray)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(PxxCardWhite)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("聊天", fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = PxxTextPrimary)
        }
        HorizontalDivider(color = PxxDivider)

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(PxxCatalogData.chatThreads) { thread ->
                val msgs = chatMessagesMap[thread.id].orEmpty()
                val lastMsg = msgs.lastOrNull()
                val unread = if (readThreadIds.contains(thread.id)) 0 else thread.unreadCount

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PxxCardWhite)
                        .testTag("chat_thread_${thread.id}")
                        .clickable { onOpenThread(thread.id) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 头像圆标
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when (thread.avatarSeed) {
                                    1 -> PxxRed
                                    2 -> Color(0xFF1976D2)
                                    3 -> PxxGroceryGreen
                                    else -> Color(0xFF455A64)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = thread.title.take(1),
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(thread.title, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = PxxTextPrimary)
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(Color(0xFFFFF2F1))
                                        .padding(horizontal = 4.dp, vertical = 1.dp)
                                ) {
                                    Text(thread.roleTag, color = PxxRed, fontSize = 9.5.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Text(lastMsg?.timestamp ?: "10:48", fontSize = 11.sp, color = PxxTextMuted)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = lastMsg?.content ?: "",
                                fontSize = 12.5.sp,
                                color = Color(0xFF666666),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (unread > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(PxxRed)
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(unread.toString(), color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                HorizontalDivider(color = PxxDivider, thickness = 0.6.dp)
            }
        }
    }
}

@Composable
fun ChatDetailScreen(
    threadId: String,
    messages: List<ChatMessage>,
    onSelectPrompt: (QuickReplyScript) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val thread = remember(threadId) {
        PxxCatalogData.chatThreads.find { it.id == threadId } ?: PxxCatalogData.chatThreads.first()
    }

    Column(modifier = Modifier.fillMaxSize().background(PxxBgGray)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("chat_detail_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
            }
            Column {
                Text(thread.title, fontSize = 15.5.sp, fontWeight = FontWeight.Bold)
                Text("${thread.roleTag} · 正在输入状态监控中", fontSize = 10.5.sp, color = PxxTextMuted)
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { msg ->
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = if (msg.fromSelf) Alignment.End else Alignment.Start
                ) {
                    Text(
                        text = "${msg.senderLabel} · ${msg.timestamp}",
                        fontSize = 10.5.sp,
                        color = PxxTextMuted,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    msg.fromSelf -> PxxRed
                                    msg.isSystemAlert -> Color(0xFFFFF0EE)
                                    else -> Color.White
                                }
                            )
                            .border(
                                width = if (msg.isSystemAlert) 1.dp else 0.dp,
                                color = if (msg.isSystemAlert) PxxRed else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Text(
                            text = msg.content,
                            fontSize = 13.5.sp,
                            color = when {
                                msg.fromSelf -> Color.White
                                msg.isSystemAlert -> Color(0xFF7D110C)
                                else -> PxxTextPrimary
                            },
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        }

        // 底部快捷追问选项栏
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Text("点击向对方发送追问：", fontSize = 11.5.sp, color = PxxTextMuted)
            thread.quickPrompts.forEachIndexed { idx, prompt ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF5F4))
                        .border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(8.dp))
                        .testTag("quick_prompt_$idx")
                        .clickable { onSelectPrompt(prompt) }
                        .padding(horizontal = 12.dp, vertical = 9.dp)
                ) {
                    Text(
                        text = prompt.userText,
                        fontSize = 13.sp,
                        color = PxxRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

// ============================================================================
// 3. 个人中心（订单异常物流、pxx.syal.site跨端配置、突脸音效开关、一键恢复初始伪装）
// ============================================================================

@Composable
fun ProfileTabScreen(
    persistedState: PersistedPxxState,
    cloudOnline: Boolean,
    onOpenSubScreen: (SubScreen) -> Unit,
    onOpenShareTest: () -> Unit,
    onRefreshCloud: () -> Unit,
    onUpdateServerUrl: (String) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleJumpscare: (Boolean) -> Unit,
    onResetDisguise: () -> Unit
) {
    var serverInput by remember(persistedState.serverBaseUrl) {
        mutableStateOf(persistedState.serverBaseUrl)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(PxxBgGray),
        contentPadding = PaddingValues(bottom = 20.dp)
    ) {
        // 用户头部卡片
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PxxCardWhite)
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFEBEE))
                            .border(1.5.dp, PxxRed, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = persistedState.deviceTail.takeLast(2),
                            color = PxxRed,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "138****${persistedState.deviceTail}",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = PxxTextPrimary
                        )
                        Text(
                            text = if (persistedState.anomalyStage >= 2) {
                                "收货地址：幸福里7栋 · 房门未反锁"
                            } else {
                                "省钱月卡生效中 · 本月已省 142.00 元"
                            },
                            fontSize = 12.sp,
                            color = if (persistedState.anomalyStage >= 2) PxxRed else PxxTextMuted
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFFFF2F1))
                        .clickable(onClick = onOpenShareTest)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("夕口令", color = PxxRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // 我的订单与异常物流入口
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PxxCardWhite)
                    .padding(14.dp)
            ) {
                Text("我的订单（点击查看实时夜派轨迹）", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                PxxCatalogData.orders.forEach { ord ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFFF8F8F8))
                            .clickable { onOpenSubScreen(SubScreen.OrderLogistics(ord.id)) }
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ord.shopName, fontSize = 11.5.sp, color = PxxTextMuted)
                            Text(ord.itemTitle, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(ord.statusLabel, color = PxxRed, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // 云端联动状态与 pxx.syal.site 服务面板
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PxxCardWhite)
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("跨端联动（纯口令状态链 · 免服务端）", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = if (cloudOnline) "Pages网页已上线" else "纯口令直连就绪",
                        color = if (cloudOnline) PxxGroceryGreen else Color(0xFFE65100),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "全部拼单进度与帮砍人记录直接内嵌在【夕口令】编码中，无需任何后端服务器；网页端可直接用 GitHub Pages 静态托管在 https://pxx.syal.site ，APP与网页复制粘贴口令即可双向完整传递状态。本机房间：#${persistedState.activeRoomCode}",
                    fontSize = 11.5.sp,
                    color = PxxTextMuted,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = serverInput,
                        onValueChange = { serverInput = it },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { onUpdateServerUrl(serverInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = PxxRed)
                    ) {
                        Text("保存域名", fontSize = 12.sp)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = onRefreshCloud, modifier = Modifier.weight(1f)) {
                        Text("检测Pages网页", fontSize = 12.sp)
                    }
                    Button(
                        onClick = onOpenShareTest,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6A00)),
                        modifier = Modifier.weight(1.2f)
                    ) {
                        Text("生成/粘贴夕口令", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        // 导演控制与一键恢复初始伪装（方便拿给朋友整蛊体验前重置！）
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PxxCardWhite)
                    .padding(14.dp)
            ) {
                Text(
                    text = "体验控制（当前异变侵蚀度：${persistedState.anomalyPoints}/100 · 阶段 ${persistedState.anomalyStage}）",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                SettingToggleRow("突发高能突脸镜头（猫眼/红马甲/镜面）", persistedState.jumpscareEnabled, onToggleJumpscare)
                SettingToggleRow("民俗梆子与环境音效", persistedState.soundEnabled, onToggleSound)
                SettingToggleRow("心跳与冲击震动反馈", persistedState.hapticsEnabled, onToggleHaptics)

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = onResetDisguise,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF263238)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("reset_disguise_btn")
                ) {
                    Text(
                        text = "一键恢复100%正常拼夕夕日常伪装（交给朋友前点此）",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, fontSize = 13.sp, color = PxxTextPrimary)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun OrderLogisticsScreen(
    orderId: String,
    anomalyStage: Int,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val order = remember(orderId) {
        PxxCatalogData.orders.find { it.id == orderId } ?: PxxCatalogData.orders.first()
    }
    val traces = if (anomalyStage >= 1) order.anomalyTrace + order.normalTrace else order.normalTrace

    Column(modifier = Modifier.fillMaxSize().background(PxxBgGray)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
            }
            Text("订单物流轨迹", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("${order.shopName} · ${order.statusLabel}", fontSize = 13.sp, color = PxxRed, fontWeight = FontWeight.Bold)
            Text("${order.itemTitle}（实付 ${order.pricePaid}）", fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            HorizontalDivider(color = PxxDivider)
            traces.forEachIndexed { idx, line ->
                Text(
                    text = line,
                    fontSize = 13.sp,
                    color = if (idx == 0) PxxRed else Color(0xFF444444),
                    fontWeight = if (idx == 0) FontWeight.SemiBold else FontWeight.Normal,
                    lineHeight = 19.sp
                )
            }
        }
    }
}
