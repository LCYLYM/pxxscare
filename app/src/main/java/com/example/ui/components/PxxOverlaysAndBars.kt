package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.model.BottomTab
import com.example.network.ShareTokenPayload
import com.example.ui.theme.PxxCardWhite
import com.example.ui.theme.PxxDivider
import com.example.ui.theme.PxxGold
import com.example.ui.theme.PxxPromoMagenta
import com.example.ui.theme.PxxRed
import com.example.ui.theme.PxxTextSecondary

/**
 * 1:1 复刻参考图底部五栏导航：
 * [首页(红色五角小屋)] [多多/夕夕视频(角标3)] [12.12 点我领券] [聊天(角标23)] [个人中心(圆脸轮廓)]
 */
@Composable
fun PxxBottomNavBar(
    currentTab: BottomTab,
    unreadChatCount: Int,
    anomalyStage: Int,
    onSelectTab: (BottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = PxxCardWhite,
        shadowElevation = 6.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)) {
            HorizontalDivider(thickness = 0.6.dp, color = PxxDivider)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 1. 首页
                BottomNavSlot(
                    label = "首页",
                    selected = currentTab == BottomTab.HOME,
                    testTag = "nav_tab_home",
                    onClick = { onSelectTab(BottomTab.HOME) },
                    modifier = Modifier.weight(1f)
                ) { active ->
                    Canvas(modifier = Modifier.size(24.dp)) {
                        val w = size.width
                        val h = size.height
                        val house = Path().apply {
                            moveTo(w * 0.50f, h * 0.10f)
                            lineTo(w * 0.90f, h * 0.44f)
                            lineTo(w * 0.90f, h * 0.88f)
                            lineTo(w * 0.10f, h * 0.88f)
                            lineTo(w * 0.10f, h * 0.44f)
                            close()
                        }
                        if (active) {
                            drawPath(house, color = PxxRed)
                            drawRoundRect(
                                color = Color.White,
                                topLeft = Offset(w * 0.41f, h * 0.56f),
                                size = Size(w * 0.18f, h * 0.32f),
                                cornerRadius = CornerRadius(4f, 4f)
                            )
                        } else {
                            drawPath(house, color = Color(0xFF666666), style = Stroke(width = 3.5f))
                        }
                    }
                }

                // 2. 夕夕视频（带右上红圈数字 3）
                BottomNavSlot(
                    label = "夕夕视频",
                    selected = currentTab == BottomTab.VIDEO,
                    badgeCount = 3,
                    testTag = "nav_tab_video",
                    onClick = { onSelectTab(BottomTab.VIDEO) },
                    modifier = Modifier.weight(1f)
                ) { active ->
                    val strokeColor = if (active) PxxRed else Color(0xFF666666)
                    Canvas(modifier = Modifier.size(24.dp)) {
                        val w = size.width
                        val h = size.height
                        drawRoundRect(
                            color = strokeColor,
                            topLeft = Offset(w * 0.14f, h * 0.18f),
                            size = Size(w * 0.72f, h * 0.66f),
                            cornerRadius = CornerRadius(8f, 8f),
                            style = Stroke(width = 3.5f)
                        )
                        val play = Path().apply {
                            moveTo(w * 0.42f, h * 0.36f)
                            lineTo(w * 0.66f, h * 0.51f)
                            lineTo(w * 0.42f, h * 0.66f)
                            close()
                        }
                        drawPath(play, color = strokeColor)
                    }
                }

                // 3. 中央醒目 12.12 点我领券（进入砍一刀免单）
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .minimumInteractiveComponentSize()
                        .testTag("nav_tab_coupon")
                        .clickable { onSelectTab(BottomTab.COUPON) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (anomalyStage >= 4) "03:44" else "12.12",
                        color = PxxPromoMagenta,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 19.sp
                    )
                    Text(
                        text = if (anomalyStage >= 3) "点我应单" else "点我领券",
                        color = PxxTextSecondary,
                        fontSize = 10.5.sp
                    )
                }

                // 4. 聊天（带右上红圈未读 23）
                BottomNavSlot(
                    label = "聊天",
                    selected = currentTab == BottomTab.CHAT,
                    badgeCount = if (unreadChatCount > 0) unreadChatCount else null,
                    testTag = "nav_tab_chat",
                    onClick = { onSelectTab(BottomTab.CHAT) },
                    modifier = Modifier.weight(1f)
                ) { active ->
                    val strokeColor = if (active) PxxRed else Color(0xFF666666)
                    Canvas(modifier = Modifier.size(24.dp)) {
                        val w = size.width
                        val h = size.height
                        drawOval(
                            color = strokeColor,
                            topLeft = Offset(w * 0.12f, h * 0.16f),
                            size = Size(w * 0.76f, h * 0.64f),
                            style = Stroke(width = 3.5f)
                        )
                        drawCircle(strokeColor, radius = 2.4f, center = Offset(w * 0.36f, h * 0.48f))
                        drawCircle(strokeColor, radius = 2.4f, center = Offset(w * 0.50f, h * 0.48f))
                        drawCircle(strokeColor, radius = 2.4f, center = Offset(w * 0.64f, h * 0.48f))
                    }
                }

                // 5. 个人中心（1:1还原参考图圆形表情轮廓图标）
                BottomNavSlot(
                    label = "个人中心",
                    selected = currentTab == BottomTab.PROFILE,
                    testTag = "nav_tab_profile",
                    onClick = { onSelectTab(BottomTab.PROFILE) },
                    modifier = Modifier.weight(1f)
                ) { active ->
                    val strokeColor = if (active) PxxRed else Color(0xFF666666)
                    Canvas(modifier = Modifier.size(24.dp)) {
                        val w = size.width
                        val h = size.height
                        drawCircle(
                            color = strokeColor,
                            radius = w * 0.38f,
                            center = Offset(w * 0.5f, h * 0.5f),
                            style = Stroke(width = 3.5f)
                        )
                        if (anomalyStage >= 3) {
                            // 深层阶段小人眼睛变黑点直视
                            drawCircle(PxxRed, radius = 3f, center = Offset(w * 0.38f, h * 0.45f))
                            drawCircle(PxxRed, radius = 3f, center = Offset(w * 0.62f, h * 0.45f))
                        } else {
                            drawLine(strokeColor, Offset(w * 0.36f, h * 0.43f), Offset(w * 0.41f, h * 0.48f), strokeWidth = 3f)
                            drawLine(strokeColor, Offset(w * 0.64f, h * 0.43f), Offset(w * 0.59f, h * 0.48f), strokeWidth = 3f)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BottomNavSlot(
    label: String,
    selected: Boolean,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badgeCount: Int? = null,
    icon: @Composable (Boolean) -> Unit
) {
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .testTag(testTag)
            .clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(contentAlignment = Alignment.Center) {
            icon(selected)
            if (badgeCount != null && badgeCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .offset(x = 8.dp, y = (-4).dp)
                        .clip(CircleShape)
                        .background(PxxRed)
                        .border(1.dp, Color.White, CircleShape)
                        .padding(horizontal = 4.5.dp, vertical = 0.5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = badgeCount.toString(),
                        color = Color.White,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 11.sp
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (selected) PxxRed else PxxTextSecondary,
            fontSize = 10.5.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

/**
 * 剪贴板识别到【夕口令】或 https://pxx.syal.site 分享链接时自动弹出的高还原拼单弹窗
 */
@Composable
fun ClipboardTokenModal(
    payload: ShareTokenPayload?,
    onConfirmAssist: () -> Unit,
    onDismiss: () -> Unit
) {
    if (payload == null) return

    Dialog(onDismissRequest = onDismiss) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFFE52E24), Color(0xFFB81710))
                    )
                )
                .border(2.dp, PxxGold, RoundedCornerShape(18.dp))
                .padding(20.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x33000000))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (payload.isAckReceipt) "已识别剪贴板助力回执" else "已自动识别剪贴板拼夕夕口令",
                        color = PxxGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = if (payload.isAckReceipt) {
                        "好友「${payload.helperAlias.ifBlank { "同城拼友" }}」已帮您应下一刀"
                    } else {
                        "尾号 ${payload.inviterTail} 邀您帮砍一刀"
                    },
                    color = Color.White,
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .padding(12.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "拼单项目：${payload.itemTitle}",
                            color = Color(0xFF1E1E1E),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (payload.anomalyStage >= 2) {
                                "房间号 #${payload.roomCode} · 点击即默认替发起人分担今晚子时尾款"
                            } else {
                                "口令房间 #${payload.roomCode} · 仅差最后 0.01 元即可成团领现"
                            },
                            color = PxxRed,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onConfirmAssist,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PxxGold,
                        contentColor = Color(0xFF7A100A)
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_clipboard_assist_btn")
                ) {
                    Text(
                        text = if (payload.isAckReceipt) "立即拆开回执入账" else "帮TA砍一刀（跨端联动）",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "暂不帮砍",
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 12.sp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clickable(onClick = onDismiss)
                        .padding(6.dp)
                )
            }
        }
    }
}

/**
 * 分享【夕口令】与手动粘贴核验口令弹窗（同时对接 https://pxx.syal.site 与剪贴板）
 */
@Composable
fun ShareTokenDialog(
    shareText: String?,
    sceneLabel: String,
    cloudOnline: Boolean,
    serverUrl: String,
    onCopyText: (String) -> Unit,
    onManualPasteInspect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    if (shareText == null) return
    var manualInput by remember { mutableStateOf("") }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "夕口令跨端分享 · $sceneLabel",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Black,
                        color = PxxRed
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (cloudOnline) Color(0xFFE8F5E9) else Color(0xFFFFF3E0))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (cloudOnline) "网页端已上线" else "纯口令零服务端",
                            color = if (cloudOnline) Color(0xFF2E7D32) else Color(0xFFE65100),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 160.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFF7F7F7))
                        .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(8.dp))
                        .verticalScroll(rememberScrollState())
                        .padding(10.dp)
                ) {
                    Text(
                        text = shareText,
                        fontSize = 12.sp,
                        color = Color(0xFF333333),
                        lineHeight = 17.sp
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "用法：全部进度与帮砍接力名单已直接压入夕口令，无需后端服务器。好友复制后打开APP会自动识别弹窗，或直接点开口令中的 $serverUrl 静态网页即可跨端帮砍回传。",
                    fontSize = 11.sp,
                    color = Color(0xFF757575),
                    lineHeight = 15.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { onCopyText(shareText) },
                    colors = ButtonDefaults.buttonColors(containerColor = PxxRed),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("copy_share_token_btn")
                ) {
                    Text("一键复制夕口令去发给好友", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = PxxDivider)
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "收到好友口令？也可直接粘贴在下方核验：",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF333333)
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = manualInput,
                    onValueChange = { manualInput = it },
                    placeholder = { Text("粘贴包含 ￥PXX-...￥ 或 pxx.syal.site 的口令", fontSize = 11.5.sp) },
                    singleLine = false,
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manual_token_input")
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                    ) {
                        Text("关闭", color = Color(0xFF555555))
                    }
                    Button(
                        onClick = {
                            val target = manualInput.ifBlank { shareText }
                            onDismiss()
                            onManualPasteInspect(target)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF6A00)),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(44.dp)
                            .testTag("verify_pasted_token_btn")
                    ) {
                        Text(
                            text = if (manualInput.isBlank()) "本机模拟识别测试" else "识别口令帮砍",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
