package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBars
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PersistedPxxState
import com.example.data.PxxCatalogData
import com.example.model.ChatMessage
import com.example.model.PxxProduct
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
// 1. 夕夕视频（全画幅真实监控夜视场景 + 缓慢推镜与扫描线 + 点赞/评论抽屉互动）
// ============================================================================

@Composable
fun VideoTabScreen(
    anomalyStage: Int,
    onShareVideoToken: (String) -> Unit
) {
    var currentIdx by remember { mutableIntStateOf(0) }
    var commentsExpanded by remember { mutableStateOf(true) }
    var likedIds by remember { mutableStateOf(setOf<String>()) }

    val video = PxxCatalogData.videos[currentIdx % PxxCatalogData.videos.size]
    val isEerie = anomalyStage >= 1
    val isLiked = likedIds.contains(video.id)

    val driftAnim = rememberInfiniteTransition(label = "video_drift")
    val driftScale by driftAnim.animateFloat(
        initialValue = 1.01f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "video_drift_scale"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B0D0F))
    ) {
        // 全画幅真实监控 / 夜视短视频画面
        Image(
            painter = painterResource(id = video.imageResId),
            contentDescription = video.authorName,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = driftScale
                    scaleY = driftScale
                }
        )

        // 细微监控扫描线纹理
        Canvas(modifier = Modifier.fillMaxSize()) {
            val h = size.height
            var y = 0f
            while (y < h) {
                drawLine(
                    color = Color.Black.copy(alpha = 0.14f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1.5f
                )
                y += 8f
            }
        }

        // 上下渐变遮罩保证文字清晰
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x8A000000),
                            Color.Transparent,
                            Color.Transparent,
                            Color(0xEB06080A)
                        )
                    )
                )
        )

        // 顶部领现金挂件与监控机位时码
        Row(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xB8000000))
                    .border(1.dp, PxxGold, RoundedCornerShape(50))
                    .padding(horizontal = 11.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(17.dp).clip(CircleShape).background(PxxGold),
                    contentAlignment = Alignment.Center
                ) {
                    Text("¥", color = PxxRed, fontSize = 10.5.sp, fontWeight = FontWeight.Black)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isEerie) "领现金卡在 19.999元 · 夜间监控" else "刷视频领20元：已攒 19.99 元",
                    color = PxxGold,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0x9E000000))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF66BB6A))
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = video.camCode,
                    color = Color(0xFFA5D6A7),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 右侧互动胶囊栏
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            VideoActionPill(
                label = "${if (isLiked) "已赞" else "赞"} ${video.likeCount}",
                highlighted = isLiked,
                onClick = {
                    likedIds = if (isLiked) likedIds - video.id else likedIds + video.id
                }
            )
            VideoActionPill(
                label = "评 ${video.commentCount}",
                highlighted = false,
                onClick = { commentsExpanded = !commentsExpanded }
            )
            VideoActionPill(
                label = "发口令",
                highlighted = false,
                goldText = true,
                onClick = { onShareVideoToken(video.authorName) }
            )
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
                .padding(start = 14.dp, end = 88.dp, bottom = 16.dp, top = 24.dp)
        ) {
            Text(video.authorName, color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isEerie) video.anomalyTitle else video.title,
                color = Color(0xFFF0F0F0),
                fontSize = 13.sp,
                lineHeight = 18.sp
            )
            if (commentsExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(9.dp))
                        .background(Color(0xB8101214))
                        .border(0.8.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(9.dp))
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
}

@Composable
private fun VideoActionPill(
    label: String,
    highlighted: Boolean,
    goldText: Boolean = false,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(if (highlighted) PxxRed.copy(alpha = 0.9f) else Color(0x9E000000))
            .border(
                0.8.dp,
                when {
                    highlighted -> PxxRed
                    goldText -> PxxGold.copy(alpha = 0.6f)
                    else -> Color.White.copy(alpha = 0.25f)
                },
                RoundedCornerShape(50)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 11.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            color = if (goldText) PxxGold else Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

// ============================================================================
// 2. 聊天列表（真实AI头像）与互动式客服/买菜团长对话页（支持发商品卡、正在输入与自由提问）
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
                    Image(
                        painter = painterResource(id = thread.avatarResId),
                        contentDescription = thread.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .border(0.8.dp, Color(0xFFEEEEEE), RoundedCornerShape(10.dp))
                    )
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
    contextProductId: String?,
    anomalyStage: Int,
    isTyping: Boolean,
    messages: List<ChatMessage>,
    onSelectPrompt: (QuickReplyScript) -> Unit,
    onSendFreeMessage: (String) -> Unit,
    onSendContextProduct: (PxxProduct) -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val thread = remember(threadId) {
        PxxCatalogData.chatThreads.find { it.id == threadId } ?: PxxCatalogData.chatThreads.first()
    }
    val contextProduct = remember(contextProductId) {
        contextProductId?.let { pid -> PxxCatalogData.products.find { it.id == pid } }
    }
    var freeInput by remember { mutableStateOf("") }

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
            Image(
                painter = painterResource(id = thread.avatarResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(9.dp))
            Column {
                Text(thread.title, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = if (isTyping) "对方正在输入..." else "${thread.roleTag} · 在线",
                    fontSize = 10.5.sp,
                    color = if (isTyping) PxxRed else PxxGroceryGreen
                )
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (contextProduct != null) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                            .border(1.dp, Color(0xFFFFE0DE), RoundedCornerShape(10.dp))
                            .padding(9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = contextProduct.posterResId),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(6.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (anomalyStage >= 2) contextProduct.anomalyTitle else contextProduct.normalTitle,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text("¥${contextProduct.priceText}", fontSize = 12.sp, color = PxxRed, fontWeight = FontWeight.ExtraBold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFFFFF2F1))
                                .border(1.dp, PxxRed, RoundedCornerShape(50))
                                .clickable { onSendContextProduct(contextProduct) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("发商品", color = PxxRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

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
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = if (msg.fromSelf) Arrangement.End else Arrangement.Start
                    ) {
                        if (!msg.fromSelf) {
                            Image(
                                painter = painterResource(id = thread.avatarResId),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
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
        }

        // 底部快捷追问选项栏 + 自由输入框
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("点击快捷追问，或直接输入问题：", fontSize = 11.sp, color = PxxTextMuted)
            thread.quickPrompts.forEachIndexed { idx, prompt ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFFF5F4))
                        .border(1.dp, Color(0xFFFFCDD2), RoundedCornerShape(8.dp))
                        .testTag("quick_prompt_$idx")
                        .clickable { onSelectPrompt(prompt) }
                        .padding(horizontal = 11.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = prompt.userText,
                        fontSize = 12.5.sp,
                        color = PxxRed,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(top = 2.dp)
            ) {
                OutlinedTextField(
                    value = freeInput,
                    onValueChange = { freeInput = it },
                    placeholder = { Text("输入想问客服/团长的话...", fontSize = 12.sp) },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = {
                        val trimmed = freeInput.trim()
                        if (trimmed.isNotEmpty()) {
                            freeInput = ""
                            onSendFreeMessage(trimmed)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PxxRed),
                    shape = RoundedCornerShape(50)
                ) {
                    Text("发送", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ============================================================================
// 3. 个人中心与订单夜派物流时间线（带真实商品/生鲜包裹缩略图）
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
                            .clip(RoundedCornerShape(9.dp))
                            .background(Color(0xFFF8F8F8))
                            .clickable { onOpenSubScreen(SubScreen.OrderLogistics(ord.id)) }
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(id = ord.thumbResId),
                            contentDescription = ord.itemTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(7.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ord.shopName, fontSize = 11.5.sp, color = PxxTextMuted)
                                Text("${ord.statusLabel} >", color = PxxRed, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = ord.itemTitle,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = (if (persistedState.anomalyStage >= 1) ord.anomalyTrace else ord.normalTrace).first(),
                                fontSize = 11.5.sp,
                                color = if (persistedState.anomalyStage >= 1) Color(0xFF8A1C17) else Color(0xFF555555),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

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

                SettingToggleRow("突发高能突脸镜头（猫眼/红马甲/镜面/门缝）", persistedState.jumpscareEnabled, onToggleJumpscare)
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
    deviceTail: String,
    onContactSupport: () -> Unit,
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                }
                Text("订单夜派轨迹", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Text(
                text = "催派件",
                color = PxxRed,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clickable(onClick = onContactSupport)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = order.thumbResId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(62.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("${order.shopName} · ${order.statusLabel}", fontSize = 12.sp, color = PxxRed, fontWeight = FontWeight.Bold)
                    Text(order.itemTitle, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                    Text("承运人：${order.courierText} · 实付 ${order.pricePaid}", fontSize = 11.5.sp, color = PxxTextMuted)
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White)
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("实时派送节点（尾号 $deviceTail）", fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                HorizontalDivider(color = PxxDivider)
                traces.forEachIndexed { idx, line ->
                    Row(verticalAlignment = Alignment.Top) {
                        Box(
                            modifier = Modifier
                                .padding(top = 5.dp)
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(if (idx == 0) PxxRed else Color(0xFFCCCCCC))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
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
    }
}
