package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PxxCatalogData
import com.example.model.PxxProduct
import com.example.ui.theme.PxxGold
import com.example.ui.theme.PxxOrchardGreen
import com.example.ui.theme.PxxRechargeBlue
import com.example.ui.theme.PxxRed

// ============================================================================
// 1. 首页金刚区 5大高还原无Emoji定制UI图标（保留动态异变文字“领->熟”、“免->替”）
// ============================================================================

@Composable
fun QuickEntryIconFlashSale(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(color = Color(0xFFFF4B3A), radius = w * 0.16f, center = Offset(w * 0.23f, h * 0.22f))
            drawCircle(color = Color(0xFFFF4B3A), radius = w * 0.16f, center = Offset(w * 0.77f, h * 0.22f))
            drawLine(
                color = Color(0xFFD8281B),
                start = Offset(w * 0.30f, h * 0.82f),
                end = Offset(w * 0.22f, h * 0.92f),
                strokeWidth = 5f
            )
            drawLine(
                color = Color(0xFFD8281B),
                start = Offset(w * 0.70f, h * 0.82f),
                end = Offset(w * 0.78f, h * 0.92f),
                strokeWidth = 5f
            )
            drawCircle(
                brush = Brush.verticalGradient(listOf(Color(0xFFFF5E4D), Color(0xFFE02E24))),
                radius = w * 0.39f,
                center = Offset(w * 0.5f, h * 0.53f)
            )
        }
        Text(
            text = "秒",
            color = Color.White,
            fontSize = 17.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.offset(y = 1.dp)
        )
    }
}

@Composable
fun QuickEntryIconRecharge(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF42A5FF), PxxRechargeBlue)),
                topLeft = Offset(w * 0.16f, h * 0.08f),
                size = Size(w * 0.68f, h * 0.84f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            drawRoundRect(
                color = Color(0xFF7CC4FF),
                topLeft = Offset(w * 0.23f, h * 0.16f),
                size = Size(w * 0.54f, h * 0.56f),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawCircle(color = Color.White, radius = 3.5f, center = Offset(w * 0.5f, h * 0.81f))
        }
        Text(
            text = "充",
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier.offset(y = (-3).dp)
        )
    }
}

@Composable
fun QuickEntryIconOrchard(anomalyStage: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(46.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val trunkPath = Path().apply {
                moveTo(w * 0.43f, h * 0.58f)
                lineTo(w * 0.57f, h * 0.58f)
                lineTo(w * 0.62f, h * 0.88f)
                lineTo(w * 0.38f, h * 0.88f)
                close()
            }
            drawPath(trunkPath, color = if (anomalyStage >= 3) Color(0xFF4A2525) else Color(0xFF8D5524))
            val leafMain = if (anomalyStage >= 3) Color(0xFF236630) else PxxOrchardGreen
            val leafLight = if (anomalyStage >= 3) Color(0xFF338340) else Color(0xFF56D165)
            drawCircle(color = leafMain, radius = w * 0.22f, center = Offset(w * 0.33f, h * 0.46f))
            drawCircle(color = leafMain, radius = w * 0.22f, center = Offset(w * 0.67f, h * 0.46f))
            drawCircle(color = leafLight, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.34f))
            if (anomalyStage >= 2) {
                drawCircle(color = PxxRed, radius = 4f, center = Offset(w * 0.42f, h * 0.38f))
                drawCircle(color = PxxRed, radius = 4f, center = Offset(w * 0.58f, h * 0.44f))
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomEnd = 6.dp, bottomStart = 2.dp))
                .background(PxxRed)
                .padding(horizontal = 3.5.dp, vertical = 1.dp)
        ) {
            Text(
                text = if (anomalyStage >= 4) "熟" else "领",
                color = Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.Bold,
                lineHeight = 10.sp
            )
        }
    }
}

@Composable
fun QuickEntryIconNineNine(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFFFF3E0), Color(0xFFFFE0B2))))
            .border(1.5.dp, Color(0xFFFF8A50), RoundedCornerShape(10.dp)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "打破\n底价",
            color = PxxRed,
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun QuickEntryIconSlashFree(anomalyStage: Int, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    modifier = Modifier
                        .size(19.dp)
                        .clip(CircleShape)
                        .background(PxxRed),
                    contentAlignment = Alignment.Center
                ) {
                    Text("5折", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.ExtraBold)
                }
                Box(
                    modifier = Modifier
                        .size(19.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFFFFEEF2)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (anomalyStage >= 3) "替" else "免",
                        color = Color(0xFFE61E50),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Box(
                    modifier = Modifier
                        .size(19.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFD84315)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("砍", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
                Box(
                    modifier = Modifier
                        .size(19.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(Color(0xFFFFB300)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("券", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

// ============================================================================
// 2. 夕夕买菜 / 百亿补贴 横栏4联真实摄影商品缩略图
// ============================================================================

@Composable
fun MiniStripProductThumb(seed: Int, anomalyStage: Int, modifier: Modifier = Modifier) {
    val resList = PxxCatalogData.stripThumbResIds
    val resId = resList[seed.mod(resList.size)]
    val eerieMatrix = if (anomalyStage >= 3) {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.75f) })
    } else null

    Box(
        modifier = modifier
            .size(56.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFF7F7F8))
            .border(0.8.dp, Color(0xFFEEEEEE), RoundedCornerShape(6.dp))
    ) {
        Image(
            painter = painterResource(id = resId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            colorFilter = eerieMatrix,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// ============================================================================
// 3. 瀑布流与详情页真实 AI 商业摄影【主图海报】+ 锐利促销叠层 + 3秒凝视残影渗透
// ============================================================================

@Composable
fun ProductPosterCanvas(
    product: PxxProduct,
    anomalyStage: Int,
    modifier: Modifier = Modifier,
    isDetailMain: Boolean = false,
    stareMutated: Boolean = false
) {
    val isEerie = anomalyStage >= 3 || (isDetailMain && stareMutated)
    val showGhostBleed = isDetailMain && (stareMutated || anomalyStage >= 3)
    val ghostAlpha by animateFloatAsState(
        targetValue = if (showGhostBleed) 0.48f else 0f,
        animationSpec = tween(durationMillis = 1050),
        label = "poster_ghost_bleed"
    )
    val ghostScale by animateFloatAsState(
        targetValue = if (showGhostBleed) 1.05f else 1.0f,
        animationSpec = tween(durationMillis = 2200),
        label = "poster_ghost_scale"
    )
    val photoFilter = if (isEerie) {
        ColorFilter.colorMatrix(ColorMatrix().apply { setToSaturation(0.78f) })
    } else null

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(Color(0xFF191B1E))
    ) {
        Image(
            painter = painterResource(id = product.posterResId),
            contentDescription = product.posterHeadline,
            contentScale = ContentScale.Crop,
            colorFilter = photoFilter,
            modifier = Modifier.fillMaxSize()
        )

        if (isDetailMain && ghostAlpha > 0.01f) {
            Image(
                painter = painterResource(id = product.buyerPhotoResId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        alpha = ghostAlpha
                        scaleX = ghostScale
                        scaleY = ghostScale
                    }
            )
        }

        // 顶部渐变暗角衬底，保证电商卖点文字在任何摄影图上清晰锐利
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(68.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xBA0A0E14), Color(0x4D0A0E14), Color.Transparent)
                    )
                )
        )

        // 左上角卖点主标题 + 渐变胶囊副标题
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(horizontal = 8.dp, vertical = 7.dp)
        ) {
            Text(
                text = product.posterHeadline,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(
                        Brush.horizontalGradient(
                            if (isEerie) listOf(Color(0xFF8B1510), Color(0xFF4E0A07))
                            else listOf(Color(0xFFFF5722), PxxRed)
                        )
                    )
                    .padding(horizontal = 6.5.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = product.posterSubPill,
                    color = Color.White,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        // 右上角爆款/异变角标
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(7.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(if (isEerie) Color(0xFF4A0B09) else PxxRed)
                .border(0.8.dp, PxxGold.copy(alpha = 0.72f), RoundedCornerShape(4.dp))
                .padding(horizontal = 5.5.dp, vertical = 2.dp)
        ) {
            Text(
                text = if (isEerie) product.anomalyBadge else product.posterBadge,
                color = if (isEerie) PxxGold else Color.White,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // 底部卖点/禁忌提示条
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(
                    if (isEerie) Color(0xE65E0D0A) else Color(0xD614191F)
                )
                .padding(horizontal = 7.dp, vertical = 4.dp)
        ) {
            Text(
                text = if (isEerie) product.anomalyPosterFooter else product.posterFooter,
                color = if (isEerie) Color(0xFFFFE082) else Color.White,
                fontSize = 9.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// ============================================================================
// 4. 无Emoji纯矢量闪电小图标（用于限时折扣与明天自提）
// ============================================================================

@Composable
fun LightningBoltBadge(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(11.dp)) {
        val w = size.width
        val h = size.height
        val bolt = Path().apply {
            moveTo(w * 0.62f, 0f)
            lineTo(w * 0.14f, h * 0.56f)
            lineTo(w * 0.48f, h * 0.56f)
            lineTo(w * 0.34f, h)
            lineTo(w * 0.88f, h * 0.42f)
            lineTo(w * 0.54f, h * 0.42f)
            close()
        }
        drawPath(bolt, color = tint)
    }
}
