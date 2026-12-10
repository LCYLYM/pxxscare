package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.data.PxxCatalogData
import com.example.model.OrchardTask
import com.example.model.SlashHelperRecord
import com.example.ui.theme.PxxGold
import com.example.ui.theme.PxxOrchardGreen
import com.example.ui.theme.PxxRed

// ============================================================================
// 1. 砍一刀 · 免单领现（民间“买命钱/借寿留一分尾子”芝诺悖论 + 跨端夕口令邀友替砍）
// ============================================================================

@Composable
fun SlashFreeScreen(
    slashCount: Int,
    anomalyStage: Int,
    remainingAmountText: String,
    progressRatio: Float,
    lastWheelResult: String?,
    helpers: List<SlashHelperRecord>,
    cloudOnline: Boolean,
    roomCode: String,
    onPerformSlash: () -> Unit,
    onShareSlashToken: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val bgTop = if (anomalyStage >= 3) Color(0xFF6B0F0B) else Color(0xFFE02E24)
    val bgBottom = if (anomalyStage >= 3) Color(0xFF2B0706) else Color(0xFFB5160E)

    val prizeTitle = when {
        slashCount >= 5 -> "今晚子时替身免单契（已按手印锁单）"
        slashCount >= 3 -> "500.00元买路零钱（差一分尾子压箱底）"
        else -> "500.00元现金大红包（满额直接打款零钱）"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
        // 顶部栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("slash_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回", tint = Color.White)
            }
            Text(
                text = if (anomalyStage >= 3) "砍价借运 · 房间#$roomCode" else "砍价免费拿 · 现金直提",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold
            )
            IconButton(onClick = onShareSlashToken, modifier = Modifier.testTag("slash_top_share_btn")) {
                Icon(Icons.Outlined.Share, contentDescription = "分享夕口令", tint = PxxGold)
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 主免单进度白金大卡
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFFBF2))
                        .border(2.dp, PxxGold, RoundedCornerShape(16.dp))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFFFEBEE))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = prizeTitle,
                            color = PxxRed,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "已砍 499.${if (slashCount == 0) "50" else "99"}+ 元，仅差最后",
                        color = Color(0xFF444444),
                        fontSize = 13.sp
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = remainingAmountText,
                            color = PxxRed,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = " 元",
                            color = PxxRed,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 5.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progressRatio },
                        color = PxxRed,
                        trackColor = Color(0xFFFFCDD2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(50))
                    )
                    Spacer(modifier = Modifier.height(5.dp))
                    Text(
                        text = "当前进度 ${(progressRatio * 100f)}%，老规矩留一分尾子需活人应声",
                        color = if (slashCount >= 3) Color(0xFF8E1610) else Color(0xFF888888),
                        fontSize = 11.sp
                    )

                    if (lastWheelResult != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFFFF3E0))
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = lastWheelResult,
                                color = Color(0xFFB71C1C),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // 本机直接再砍一刀按钮
                    Button(
                        onClick = onPerformSlash,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxxRed,
                            contentColor = PxxGold
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("slash_action_btn")
                    ) {
                        Text(
                            text = when {
                                slashCount == 0 -> "免费砍第一刀（必得大额暴击）"
                                slashCount < 4 -> "再砍一刀 冲刺免单提现"
                                else -> "按红手印继续强砍尾款（已砍${slashCount}刀）"
                            },
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // 跨端拉真人好友复制口令 / pxx.syal.site 联动按钮
                    Button(
                        onClick = onShareSlashToken,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PxxGold,
                            contentColor = Color(0xFF6B100A)
                        ),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .testTag("slash_share_friend_btn")
                    ) {
                        Text(
                            text = if (cloudOnline) {
                                "复制夕口令拉好友替砍（pxx.syal.site已连线）"
                            } else {
                                "复制夕口令发给朋友帮砍（支持剪贴板识别）"
                            },
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            // 好友助力榜（混排真实云端好友 + 民俗诡异邻居/通讯录奶）
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x24000000))
                        .border(1.dp, Color(0x44FFD54F), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = "好友助力记录（共 ${helpers.size} 人应声）",
                        color = PxxGold,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    helpers.forEachIndexed { idx, record ->
                        if (idx > 0) {
                            HorizontalDivider(
                                color = Color.White.copy(alpha = 0.12f),
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.helperName,
                                    color = if (record.isAnomalous) Color(0xFFFFCDD2) else Color.White,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = record.timeAndLocation,
                                    color = Color.White.copy(alpha = 0.76f),
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = record.cutAmountText,
                                color = PxxGold,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}

// ============================================================================
// 2. 夕夕果园（民间忌讳：“院中不种老歪脖槐”，子时浇生水、枝挂红布条、剖果睁眼突脸）
// ============================================================================

@Composable
fun OrchardScreen(
    waterCount: Int,
    anomalyStage: Int,
    waterGrams: Int,
    tasks: List<OrchardTask>,
    onWaterTree: () -> Unit,
    onClaimTask: (String) -> Unit,
    onInspectRipeFruit: () -> Unit,
    onShareOrchard: () -> Unit,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    var kettlePouring by remember { mutableStateOf(false) }
    val kettleTilt by animateFloatAsState(
        targetValue = if (kettlePouring) -28f else 0f,
        animationSpec = tween(260),
        label = "kettle_tilt"
    )

    val isNightHuai = waterCount >= 3 || anomalyStage >= 2
    val skyColors = if (isNightHuai) {
        listOf(Color(0xFF141B17), Color(0xFF232C22), Color(0xFF2C261A))
    } else {
        listOf(Color(0xFF7FD8FF), Color(0xFFC4F0FF), Color(0xFFD8F5C8))
    }

    val feeds = if (isNightHuai) PxxCatalogData.orchardFeedAnomaly else PxxCatalogData.orchardFeedNormal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(skyColors.last())
    ) {
        // 上半部全画布果园互动场景
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(350.dp)
                .background(Brush.verticalGradient(skyColors))
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            // 顶部导航与树种铭牌
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("orchard_back_btn")) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = if (isNightHuai) Color.White else Color(0xFF1E3A1E)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x55000000))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isNightHuai) {
                            "品种：幸福里7栋地基老歪脖槐（已挂红布条）"
                        } else {
                            "品种：洛川脆甜红富士（成熟度 98.${(waterCount + 4).coerceAtMost(9)}%）"
                        },
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onShareOrchard) {
                    Icon(
                        Icons.Outlined.Share,
                        contentDescription = "合种分享",
                        tint = if (isNightHuai) PxxGold else Color(0xFF1E3A1E)
                    )
                }
            }

            // 果树、泥坡、红布条、红果与蔓延树根绘制
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                // 远景草坡/黄土坡
                drawOval(
                    color = if (isNightHuai) Color(0xFF2B271D) else Color(0xFF7CCB5C),
                    topLeft = Offset(-w * 0.15f, h * 0.68f),
                    size = Size(w * 1.3f, h * 0.50f)
                )
                // 树干（异变后变成嶙峋歪脖槐树干）
                val trunk = Path().apply {
                    moveTo(w * 0.44f, h * 0.45f)
                    lineTo(w * 0.56f, h * 0.45f)
                    lineTo(w * (if (isNightHuai) 0.63f else 0.59f), h * 0.78f)
                    lineTo(w * 0.39f, h * 0.78f)
                    close()
                }
                drawPath(trunk, color = if (isNightHuai) Color(0xFF2A1D19) else Color(0xFF7B4B27))

                // 异变阶段：黑褐色树根突破泥土往下爬出画布边缘
                if (waterCount >= 2 || anomalyStage >= 2) {
                    val rootCount = (waterCount + 2).coerceAtMost(7)
                    for (i in 0 until rootCount) {
                        val rx = w * (0.28f + i * 0.08f)
                        val rootPath = Path().apply {
                            moveTo(w * 0.50f, h * 0.76f)
                            quadraticTo(rx, h * 0.88f, rx + (i - 3) * 14f, h)
                        }
                        drawPath(rootPath, color = Color(0xFF1A110F), style = Stroke(width = 7f))
                    }
                }

                // 树冠
                val canopyColor = if (isNightHuai) Color(0xFF1F3824) else PxxOrchardGreen
                drawCircle(canopyColor, radius = w * 0.17f, center = Offset(w * 0.36f, h * 0.39f))
                drawCircle(canopyColor, radius = w * 0.17f, center = Offset(w * 0.64f, h * 0.40f))
                drawCircle(
                    color = if (isNightHuai) Color(0xFF29462E) else Color(0xFF52CC62),
                    radius = w * 0.20f,
                    center = Offset(w * 0.50f, h * 0.30f)
                )

                // 树枝下垂的民俗【红布条】（老槐树压胜条）
                if (isNightHuai) {
                    val ribbonXs = listOf(0.32f, 0.47f, 0.66f)
                    ribbonXs.forEach { rx ->
                        drawLine(
                            color = Color(0xFFC61A15),
                            start = Offset(w * rx, h * 0.46f),
                            end = Offset(w * rx - 6f, h * 0.61f),
                            strokeWidth = 6f
                        )
                    }
                }

                // 树上红果
                val fruitPositions = listOf(
                    Offset(w * 0.38f, h * 0.34f),
                    Offset(w * 0.53f, h * 0.27f),
                    Offset(w * 0.61f, h * 0.38f),
                    Offset(w * 0.46f, h * 0.42f)
                )
                fruitPositions.forEachIndexed { idx, pos ->
                    drawCircle(color = Color(0xFFD6241E), radius = 16f, center = pos)
                    if (isNightHuai && idx == 3) {
                        // 第4颗果实浮现一道竖缝白光
                        drawLine(Color(0xFFF5F0E1), Offset(pos.x, pos.y - 8f), Offset(pos.x, pos.y + 8f), strokeWidth = 3f)
                    }
                }
            }

            // 点击树上果实“摘果验熟”隐藏高能交互点
            if (waterCount >= 2 || anomalyStage >= 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(bottom = 52.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xBB7F100C))
                        .border(1.dp, PxxGold, RoundedCornerShape(50))
                        .testTag("orchard_inspect_fruit_btn")
                        .clickable(onClick = onInspectRipeFruit)
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "第4颗红果裂开了 · 点击凑近看看",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // 右下角水壶浇水主按钮
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x66000000))
                        .padding(horizontal = 12.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = if (isNightHuai) "剩余生水：${waterGrams}g（已浇${waterCount}次）" else "剩余水滴：${waterGrams}g（每次10g）",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Button(
                    onClick = {
                        kettlePouring = !kettlePouring
                        onWaterTree()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isNightHuai) Color(0xFF8B1813) else Color(0xFF1E88E5)
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("orchard_water_btn")
                ) {
                    Text(
                        text = if (isNightHuai) "浇一瓢子时生水 (-10g)" else "浇水 10g（加速成熟）",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }

        // 下半部：果园邻居动态 + 领水滴任务清单
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFF6F6F4)),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(12.dp)
                ) {
                    Text(
                        text = if (isNightHuai) "同栋果园异动记录" else "果园邻居动态",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1F1F1F)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    feeds.forEach { line ->
                        Text(
                            text = "· $line",
                            fontSize = 12.sp,
                            color = if (isNightHuai) Color(0xFF6E1612) else Color(0xFF555555),
                            lineHeight = 18.sp,
                            modifier = Modifier.padding(vertical = 2.dp)
                        )
                    }
                }
            }

            item {
                Text(
                    text = if (isNightHuai) "子时养槐领水任务" else "做任务免费领水滴",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF222222),
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            items(tasks) { task ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isNightHuai) task.anomalyTitle else task.normalTitle,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF202020)
                        )
                        Text(
                            text = "奖励 +${task.rewardGrams}g 水滴",
                            fontSize = 11.5.sp,
                            color = PxxOrchardGreen
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onClaimTask(task.id) },
                        enabled = !task.completed,
                        colors = ButtonDefaults.buttonColors(containerColor = PxxOrchardGreen),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.height(38.dp)
                    ) {
                        Text(
                            text = if (task.completed) "已应允" else "领水滴",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
