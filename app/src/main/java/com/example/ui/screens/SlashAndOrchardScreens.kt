package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.PxxCatalogData
import com.example.model.OrchardTask
import com.example.model.SlashHelperRecord
import com.example.ui.theme.PxxGold
import com.example.ui.theme.PxxOrchardGreen
import com.example.ui.theme.PxxRed
import kotlinx.coroutines.delay

// ============================================================================
// 1. 砍一刀 · 免单领现（真实大红包金币插画 -> 烛光红手印替身草人契纸异变 + 跨端夕口令邀友替砍）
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

    val isEerieRitual = slashCount >= 3 || anomalyStage >= 3
    val bgTop = if (isEerieRitual) Color(0xFF540C09) else Color(0xFFE02E24)
    val bgBottom = if (isEerieRitual) Color(0xFF1E0505) else Color(0xFFB5160E)
    val bannerRes = if (isEerieRitual) R.drawable.pxx_slash_banner_eerie else R.drawable.pxx_slash_banner_normal

    val prizeTitle = when {
        slashCount >= 5 -> "今晚子时替身免单契（已按手印锁单）"
        isEerieRitual -> "500.00元买路零钱（差一分尾子压箱底）"
        else -> "500.00元现金大红包（满额直接打款零钱）"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(bgTop, bgBottom)))
            .windowInsetsPadding(WindowInsets.statusBars)
    ) {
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
                text = if (isEerieRitual) "砍价借运 · 房间#$roomCode" else "砍价免费拿 · 现金直提",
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
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFFFBF2))
                        .border(2.dp, PxxGold, RoundedCornerShape(16.dp)),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // 顶部 16:9 真实主视觉横幅（喜庆金币大红包 -> 烛光红手印草人契纸）
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
                    ) {
                        Image(
                            painter = painterResource(id = bannerRes),
                            contentDescription = prizeTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x52000000),
                                            Color.Transparent,
                                            Color(0xF5FFFBF2)
                                        )
                                    )
                                )
                        )
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xDE7A0C08))
                                .border(1.dp, PxxGold, RoundedCornerShape(50))
                                .padding(horizontal = 12.dp, vertical = 3.5.dp)
                        ) {
                            Text(
                                text = prizeTitle,
                                color = PxxGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 2.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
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
                            color = if (isEerieRitual) Color(0xFF8E1610) else Color(0xFF888888),
                            fontSize = 11.sp
                        )

                        if (lastWheelResult != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFFFFF3E0))
                                    .border(1.dp, Color(0xFFFFE0B2), RoundedCornerShape(8.dp))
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
            }

            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x2B000000))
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
// 2. 夕夕果园（真实晴朗红富士果园 -> 子时7栋后院挂红布条老歪脖槐树全景图 + 裂果特写）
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
    var showWaterRipple by remember { mutableStateOf(false) }

    LaunchedEffect(showWaterRipple) {
        if (showWaterRipple) {
            delay(720L)
            showWaterRipple = false
        }
    }

    val rippleScale by animateFloatAsState(
        targetValue = if (showWaterRipple) 2.1f else 0.4f,
        animationSpec = tween(durationMillis = 700),
        label = "orchard_ripple_scale"
    )
    val rippleAlpha by animateFloatAsState(
        targetValue = if (showWaterRipple) 0f else 0.9f,
        animationSpec = tween(durationMillis = 700),
        label = "orchard_ripple_alpha"
    )

    val infinitePulse = rememberInfiniteTransition(label = "fruit_pulse")
    val pulseScale by infinitePulse.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fruit_pulse_scale"
    )

    val isNightHuai = waterCount >= 3 || anomalyStage >= 2
    val bgResId = if (isNightHuai) R.drawable.pxx_orchard_night_huai else R.drawable.pxx_orchard_day
    val feeds = if (isNightHuai) PxxCatalogData.orchardFeedAnomaly else PxxCatalogData.orchardFeedNormal

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF6F6F4))
    ) {
        // 上半部全画幅真实果园 / 子时老槐树互动舞台
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(355.dp)
                .background(Color(0xFF18221B))
        ) {
            Image(
                painter = painterResource(id = bgResId),
                contentDescription = if (isNightHuai) "老宅歪脖槐树" else "洛川苹果园",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )

            // 顶底渐变暗角，衬托顶部导航与底部水滴栏
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0x75000000),
                                Color.Transparent,
                                Color.Transparent,
                                Color(0xAD000000)
                            )
                        )
                    )
            )

            // 顶部导航与树种铭牌
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("orchard_back_btn")) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "返回",
                        tint = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color(0x8F000000))
                        .border(0.8.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(50))
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isNightHuai) {
                            "品种：幸福里7栋地基老歪脖槐（已挂红布条）"
                        } else {
                            "品种：洛川脆甜红富士（成熟度 98.${(waterCount + 4).coerceAtMost(9)}%）"
                        },
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onShareOrchard) {
                    Icon(
                        Icons.Outlined.Share,
                        contentDescription = "合种分享",
                        tint = PxxGold
                    )
                }
            }

            // 浇水地面水波纹动效
            if (showWaterRipple) {
                Canvas(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = (-22).dp, y = 64.dp)
                        .size(96.dp, 40.dp)
                        .graphicsLayer {
                            scaleX = rippleScale
                            scaleY = rippleScale
                            alpha = rippleAlpha
                        }
                ) {
                    drawOval(
                        color = Color(0xFFB3E5FC),
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height),
                        style = Stroke(width = 4f)
                    )
                }
            }

            // 点击树上裂开红果“摘果验熟”隐藏高能交互点
            if (waterCount >= 2 || anomalyStage >= 1) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(x = 12.dp, y = (-8).dp)
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xE07A0E0A))
                        .border(1.5.dp, PxxGold, RoundedCornerShape(50))
                        .testTag("orchard_inspect_fruit_btn")
                        .clickable(onClick = onInspectRipeFruit)
                        .padding(horizontal = 13.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "第4颗红果裂开了 · 点击凑近看看",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            // 底部水滴统计与浇水主按钮
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0x9E000000))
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
                        showWaterRipple = true
                        onWaterTree()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isNightHuai) Color(0xFF8B1813) else Color(0xFF1E88E5)
                    ),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .height(46.dp)
                        .testTag("orchard_water_btn")
                ) {
                    Text(
                        text = if (isNightHuai) "浇一瓢子时生水 (-10g)" else "浇水 10g（加速成熟）",
                        fontSize = 13.sp,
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
