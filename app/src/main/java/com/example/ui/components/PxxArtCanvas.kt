package com.example.ui.components

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.PosterVisualType
import com.example.model.PxxProduct
import com.example.ui.theme.PxxGold
import com.example.ui.theme.PxxGroceryGreen
import com.example.ui.theme.PxxOrange
import com.example.ui.theme.PxxOrchardGreen
import com.example.ui.theme.PxxRechargeBlue
import com.example.ui.theme.PxxRed

// ============================================================================
// 1. 首页金刚区 5大高还原无Emoji定制图标（1:1对应参考图样式）
// ============================================================================

@Composable
fun QuickEntryIconFlashSale(modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(44.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // 左右红色闹钟双耳
            drawCircle(color = Color(0xFFFF4B3A), radius = w * 0.16f, center = Offset(w * 0.23f, h * 0.22f))
            drawCircle(color = Color(0xFFFF4B3A), radius = w * 0.16f, center = Offset(w * 0.77f, h * 0.22f))
            // 底部小支脚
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
            // 主圆盘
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
            // 树干
            val trunkPath = Path().apply {
                moveTo(w * 0.43f, h * 0.58f)
                lineTo(w * 0.57f, h * 0.58f)
                lineTo(w * 0.62f, h * 0.88f)
                lineTo(w * 0.38f, h * 0.88f)
                close()
            }
            drawPath(trunkPath, color = if (anomalyStage >= 3) Color(0xFF4A2525) else Color(0xFF8D5524))
            // 树冠三团绿叶
            val leafMain = if (anomalyStage >= 3) Color(0xFF236630) else PxxOrchardGreen
            val leafLight = if (anomalyStage >= 3) Color(0xFF338340) else Color(0xFF56D165)
            drawCircle(color = leafMain, radius = w * 0.22f, center = Offset(w * 0.33f, h * 0.46f))
            drawCircle(color = leafMain, radius = w * 0.22f, center = Offset(w * 0.67f, h * 0.46f))
            drawCircle(color = leafLight, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.34f))
            if (anomalyStage >= 2) {
                // 深层阶段浮现两颗暗红果实
                drawCircle(color = PxxRed, radius = 4f, center = Offset(w * 0.42f, h * 0.38f))
                drawCircle(color = PxxRed, radius = 4f, center = Offset(w * 0.58f, h * 0.44f))
            }
        }
        // 右上角红色【领】角标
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
// 2. 多多买菜 / 百亿补贴 横栏4联迷你商品缩略图
// ============================================================================

@Composable
fun MiniStripProductThumb(seed: Int, anomalyStage: Int, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .size(54.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFF9F9F9))
    ) {
        val w = size.width
        val h = size.height
        when (seed % 8) {
            0 -> {
                // 红黑礼盒箱装（对应 16.99）
                drawRoundRect(
                    color = Color(0xFF1F1F1F),
                    topLeft = Offset(w * 0.14f, h * 0.15f),
                    size = Size(w * 0.48f, h * 0.56f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = Color(0xFFC61C18),
                    topLeft = Offset(w * 0.28f, h * 0.36f),
                    size = Size(w * 0.58f, h * 0.46f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }
            1 -> {
                // 黑色连帽长款外套（对应 21.99）
                val coat = Path().apply {
                    moveTo(w * 0.38f, h * 0.15f)
                    lineTo(w * 0.62f, h * 0.15f)
                    lineTo(w * 0.82f, h * 0.55f)
                    lineTo(w * 0.70f, h * 0.60f)
                    lineTo(w * 0.66f, h * 0.86f)
                    lineTo(w * 0.34f, h * 0.86f)
                    lineTo(w * 0.30f, h * 0.60f)
                    lineTo(w * 0.18f, h * 0.55f)
                    close()
                }
                drawPath(coat, color = Color(0xFF222326))
                if (anomalyStage >= 3) {
                    drawCircle(color = Color(0xFFD9CFC5), radius = 4f, center = Offset(w * 0.5f, h * 0.13f))
                }
            }
            2 -> {
                // 白色双管烘鞋器（对应 29.49）
                drawLine(Color(0xFF777A80), Offset(w * 0.42f, h * 0.22f), Offset(w * 0.42f, h * 0.62f), strokeWidth = 7f)
                drawLine(Color(0xFF777A80), Offset(w * 0.64f, h * 0.22f), Offset(w * 0.64f, h * 0.62f), strokeWidth = 7f)
                drawRoundRect(
                    color = Color(0xFFEAECEF),
                    topLeft = Offset(w * 0.25f, h * 0.55f),
                    size = Size(w * 0.54f, h * 0.26f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
            }
            3 -> {
                // 迷彩厚棉衣（对应 59.49）
                drawRoundRect(
                    color = Color(0xFF3C473B),
                    topLeft = Offset(w * 0.24f, h * 0.18f),
                    size = Size(w * 0.52f, h * 0.68f),
                    cornerRadius = CornerRadius(10f, 10f)
                )
                drawCircle(Color(0xFF6B7768), radius = 7f, center = Offset(w * 0.42f, h * 0.44f))
                drawCircle(Color(0xFF232822), radius = 8f, center = Offset(w * 0.58f, h * 0.62f))
            }
            4 -> {
                // 蓝粉盒装洁牙片（对应 12.1）
                drawRoundRect(
                    color = Color(0xFF81B9E8),
                    topLeft = Offset(w * 0.16f, h * 0.14f),
                    size = Size(w * 0.34f, h * 0.72f),
                    cornerRadius = CornerRadius(4f, 4f)
                )
                drawRoundRect(
                    color = Color(0xFFF39BB2),
                    topLeft = Offset(w * 0.54f, h * 0.26f),
                    size = Size(w * 0.28f, h * 0.58f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
            5 -> {
                // 黑猫眼洗发露单瓶（对应 23.6）
                drawRoundRect(
                    color = Color(0xFF1C1D1F),
                    topLeft = Offset(w * 0.34f, h * 0.28f),
                    size = Size(w * 0.32f, h * 0.60f),
                    cornerRadius = CornerRadius(12f, 12f)
                )
                drawCircle(Color(0xFF1C1D1F), radius = w * 0.13f, center = Offset(w * 0.5f, h * 0.23f))
                drawCircle(Color.White, radius = 3.2f, center = Offset(w * 0.45f, h * 0.23f))
                drawCircle(Color.White, radius = 3.2f, center = Offset(w * 0.55f, h * 0.23f))
            }
            6 -> {
                // 黑色电源充电器（对应 54.4）
                drawRoundRect(
                    color = Color(0xFF2A2C30),
                    topLeft = Offset(w * 0.26f, h * 0.22f),
                    size = Size(w * 0.48f, h * 0.56f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawCircle(Color(0xFFE02E24), radius = 3.5f, center = Offset(w * 0.38f, h * 0.36f))
            }
            else -> {
                // 双屏折叠旗舰手机（对应 13999）
                drawRoundRect(
                    color = Color(0xFF3E3159),
                    topLeft = Offset(w * 0.15f, h * 0.16f),
                    size = Size(w * 0.35f, h * 0.68f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawRoundRect(
                    color = Color(0xFF6B4E90),
                    topLeft = Offset(w * 0.51f, h * 0.16f),
                    size = Size(w * 0.34f, h * 0.68f),
                    cornerRadius = CornerRadius(6f, 6f)
                )
                drawCircle(Color(0xFF1A1625), radius = 7f, center = Offset(w * 0.32f, h * 0.34f))
            }
        }
    }
}

// ============================================================================
// 3. 瀑布流商品高还原国内电商【主图海报】（完全杜绝灰底占位块与Emoji）
// ============================================================================

@Composable
fun ProductPosterCanvas(
    product: PxxProduct,
    anomalyStage: Int,
    modifier: Modifier = Modifier
) {
    when (product.posterType) {
        PosterVisualType.CHARGER_48V -> Charger48VPoster(product, anomalyStage, modifier)
        PosterVisualType.CAT_SHAMPOO -> CatShampooPoster(product, anomalyStage, modifier)
        else -> GenericEcommercePoster(product, anomalyStage, modifier)
    }
}

@Composable
private fun Charger48VPoster(
    product: PxxProduct,
    anomalyStage: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A1424), Color(0xFF123458), Color(0xFF0A1C36))
                )
            )
    ) {
        // 科技光圈与充电器本体绘制
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            // 底部科技发光椭圆台
            drawOval(
                color = Color(0xFF2884E8).copy(alpha = 0.35f),
                topLeft = Offset(w * 0.08f, h * 0.64f),
                size = Size(w * 0.84f, h * 0.20f)
            )
            // 黑色石墨烯充电器外壳
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF262A30), Color(0xFF121417))),
                topLeft = Offset(w * 0.18f, h * 0.38f),
                size = Size(w * 0.64f, h * 0.33f),
                cornerRadius = CornerRadius(14f, 14f)
            )
            // 48V 红字数码区 + 绿灯/异常双红灯
            drawCircle(
                color = if (anomalyStage >= 2) PxxRed else Color(0xFF39E655),
                radius = 5f,
                center = Offset(w * 0.68f, h * 0.45f)
            )
            // 黄色高压警示贴条
            drawRoundRect(
                color = Color(0xFFE6D13A),
                topLeft = Offset(w * 0.24f, h * 0.61f),
                size = Size(w * 0.22f, h * 0.05f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            drawRoundRect(
                color = Color(0xFFE6D13A),
                topLeft = Offset(w * 0.56f, h * 0.61f),
                size = Size(w * 0.20f, h * 0.05f),
                cornerRadius = CornerRadius(3f, 3f)
            )
            // 侵蚀阶段2+：充电器亮面外壳浮现微弱人影轮廓
            if (anomalyStage >= 2) {
                drawCircle(
                    color = Color.White.copy(alpha = 0.11f),
                    radius = w * 0.055f,
                    center = Offset(w * 0.50f, h * 0.49f)
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.09f),
                    topLeft = Offset(w * 0.43f, h * 0.54f),
                    size = Size(w * 0.14f, h * 0.12f),
                    cornerRadius = CornerRadius(8f, 8f)
                )
            }
            // 右下三个接口特写圆圈（品字口/红圆口/蓝三孔）
            val centers = listOf(0.51f to Color(0xFF333840), 0.68f to Color(0xFFD63835), 0.85f to Color(0xFF3958B8))
            centers.forEach { (cx, tint) ->
                drawCircle(color = Color(0xFF90CAF9), radius = w * 0.072f, center = Offset(w * cx, h * 0.82f))
                drawCircle(color = tint, radius = w * 0.058f, center = Offset(w * cx, h * 0.82f))
            }
        }

        // 左上大字卖点排版（1:1还原截图）
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp)
        ) {
            Text(
                text = product.posterHeadline,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Black
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Brush.horizontalGradient(listOf(Color(0xFFFF5722), Color(0xFFFF8F00))))
                    .padding(horizontal = 7.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = product.posterSubPill,
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "智能充电  稳定输出\n接口通用  充满自停",
                color = Color(0xFFB3E5FC),
                fontSize = 8.5.sp,
                lineHeight = 11.sp
            )
        }

        // 充电器上的 48V 红字标识
        Text(
            text = if (anomalyStage >= 3) "03:44" else "48V",
            color = Color(0xFFFF3D32),
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .padding(start = 42.dp, bottom = 6.dp)
        )

        // 底部蓝色警示条
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(Color(0xFF0D47A1).copy(alpha = 0.88f))
                .padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            Text(
                text = if (anomalyStage >= 3) "拔断电源后若红灯仍亮请勿触碰外壳" else product.posterFooter,
                color = Color.White,
                fontSize = 8.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CatShampooPoster(
    product: PxxProduct,
    anomalyStage: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFD6E6EA), Color(0xFFEAF3F5), Color(0xFFC8E3B0))
                )
            )
    ) {
        // 绘制右侧两瓶黑猫大眼洗发露（侵蚀度高时瞳孔凝视偏移）
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val bottleCenters = listOf(w * 0.63f, w * 0.83f)
            bottleCenters.forEachIndexed { idx, cx ->
                // 黑瓶身
                drawRoundRect(
                    color = Color(0xFF1A1C1E),
                    topLeft = Offset(cx - w * 0.085f, h * 0.36f),
                    size = Size(w * 0.17f, h * 0.42f),
                    cornerRadius = CornerRadius(18f, 18f)
                )
                // 猫头套盖
                drawCircle(color = Color(0xFF181A1C), radius = w * 0.075f, center = Offset(cx, h * 0.29f))
                // 猫耳朵三角
                val leftEar = Path().apply {
                    moveTo(cx - w * 0.068f, h * 0.26f)
                    lineTo(cx - w * 0.045f, h * 0.18f)
                    lineTo(cx - w * 0.015f, h * 0.23f)
                    close()
                }
                val rightEar = Path().apply {
                    moveTo(cx + w * 0.068f, h * 0.26f)
                    lineTo(cx + w * 0.045f, h * 0.18f)
                    lineTo(cx + w * 0.015f, h * 0.23f)
                    close()
                }
                drawPath(leftEar, Color(0xFF181A1C))
                drawPath(rightEar, Color(0xFF181A1C))
                // 大圆白眼与黑瞳（深层阶段变成细竖瞳或死死盯向正前方）
                val eyeY = h * 0.29f
                drawCircle(Color.White, radius = w * 0.028f, center = Offset(cx - w * 0.03f, eyeY))
                drawCircle(Color.White, radius = w * 0.028f, center = Offset(cx + w * 0.03f, eyeY))
                val pupilColor = if (anomalyStage >= 3 && idx == 1) PxxRed else Color(0xFF111111)
                val pupilOffset = if (anomalyStage >= 2) -1.5f else 0f
                drawCircle(pupilColor, radius = w * 0.015f, center = Offset(cx - w * 0.03f + pupilOffset, eyeY))
                drawCircle(pupilColor, radius = w * 0.015f, center = Offset(cx + w * 0.03f + pupilOffset, eyeY))
                // 瓶身绿色牛油果装饰贴
                drawCircle(Color(0xFF8BC34A), radius = w * 0.035f, center = Offset(cx, h * 0.56f))
            }
        }

        // 顶部标题行
        Text(
            text = product.posterHeadline,
            color = Color(0xFF1D2226),
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.dp, end = 8.dp)
        )

        // 左侧【买2瓶赠】白色展示小卡 + 红色圆章
        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(start = 8.dp, top = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .width(72.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color.White)
                    .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(6.dp))
                    .padding(vertical = 4.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(PxxRed)
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text("买2瓶赠", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = if (anomalyStage >= 3) "镜前凝视盖" else "价值59元套头",
                        color = Color(0xFF444444),
                        fontSize = 7.5.sp,
                        maxLines = 1
                    )
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFB71C1C)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("持久\n留香", color = Color.White, fontSize = 7.sp, lineHeight = 8.sp, textAlign = TextAlign.Center)
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.5.dp, PxxRed, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text("新品", color = PxxRed, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // 底部绿草卖点横栏（还原截图 "专注行业30年 | 改善发丝光泽"）
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xFF7CB342))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "专注30年",
                color = Color(0xFF1B330E),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.Black
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFDCE775))
                    .padding(horizontal = 7.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = if (anomalyStage >= 3) "关灯后请摘下瓶盖" else "改善发丝光泽",
                    color = Color(0xFF212121),
                    fontSize = 9.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun GenericEcommercePoster(
    product: PxxProduct,
    anomalyStage: Int,
    modifier: Modifier = Modifier
) {
    val bgPalette = when (product.posterType) {
        PosterVisualType.SEVEN_DAY_MEAL -> listOf(Color(0xFFFBF7EE), Color(0xFFEFE5CE))
        PosterVisualType.BLACK_PARKA -> listOf(Color(0xFFF2F3F5), Color(0xFFDCE0E6))
        PosterVisualType.SHOE_DRYER -> listOf(Color(0xFFEEF5FF), Color(0xFFD7E8FF))
        PosterVisualType.FOLD_PHONE -> listOf(Color(0xFF1E172E), Color(0xFF362754))
        PosterVisualType.WOOD_MIRROR -> listOf(Color(0xFFF6EFE8), Color(0xFFE5D5C5))
        PosterVisualType.RED_STRING_COIN -> listOf(Color(0xFFFFF4F2), Color(0xFFF3DDD7))
        PosterVisualType.WIRELESS_DOORBELL -> listOf(Color(0xFFF0F4F8), Color(0xFFD9E4EE))
        else -> listOf(Color(0xFFF4F1EC), Color(0xFFE2DDD5))
    }
    val isDarkBg = product.posterType == PosterVisualType.FOLD_PHONE

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(1f)
            .background(Brush.verticalGradient(bgPalette))
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (product.posterType) {
                PosterVisualType.SEVEN_DAY_MEAL -> {
                    for (i in 0..2) {
                        drawRoundRect(
                            color = Color(0xFFD7A86E),
                            topLeft = Offset(w * (0.20f + i * 0.21f), h * 0.42f),
                            size = Size(w * 0.18f, h * 0.30f),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
                PosterVisualType.BLACK_PARKA -> {
                    drawRoundRect(
                        color = Color(0xFF202225),
                        topLeft = Offset(w * 0.28f, h * 0.32f),
                        size = Size(w * 0.44f, h * 0.48f),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    if (anomalyStage >= 2) {
                        drawCircle(Color(0xFFD6CEC2), radius = w * 0.06f, center = Offset(w * 0.5f, h * 0.28f))
                    }
                }
                PosterVisualType.SHOE_DRYER -> {
                    drawLine(Color(0xFF5D6470), Offset(w * 0.40f, h * 0.36f), Offset(w * 0.40f, h * 0.68f), strokeWidth = 14f)
                    drawLine(Color(0xFF5D6470), Offset(w * 0.60f, h * 0.36f), Offset(w * 0.60f, h * 0.68f), strokeWidth = 14f)
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.26f, h * 0.63f),
                        size = Size(w * 0.48f, h * 0.17f),
                        cornerRadius = CornerRadius(16f, 16f)
                    )
                }
                PosterVisualType.FOLD_PHONE -> {
                    drawRoundRect(
                        color = Color(0xFF533E7A),
                        topLeft = Offset(w * 0.22f, h * 0.34f),
                        size = Size(w * 0.27f, h * 0.46f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawRoundRect(
                        color = Color(0xFF8163B5),
                        topLeft = Offset(w * 0.51f, h * 0.34f),
                        size = Size(w * 0.27f, h * 0.46f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                }
                PosterVisualType.WOOD_MIRROR -> {
                    drawRoundRect(
                        color = Color(0xFF8D5B38),
                        topLeft = Offset(w * 0.32f, h * 0.28f),
                        size = Size(w * 0.36f, h * 0.54f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    drawRoundRect(
                        brush = Brush.linearGradient(listOf(Color(0xFFD9E7F0), Color(0xFFB0C4D1))),
                        topLeft = Offset(w * 0.35f, h * 0.31f),
                        size = Size(w * 0.30f, h * 0.48f),
                        cornerRadius = CornerRadius(4f, 4f)
                    )
                    drawCircle(
                        color = Color(0xFF1A1E22).copy(alpha = if (anomalyStage >= 1) 0.55f else 0.16f),
                        radius = w * 0.055f,
                        center = Offset(w * 0.50f, h * 0.48f)
                    )
                    drawRoundRect(
                        color = Color(0xFF1A1E22).copy(alpha = if (anomalyStage >= 1) 0.55f else 0.16f),
                        topLeft = Offset(w * 0.43f, h * 0.54f),
                        size = Size(w * 0.14f, h * 0.22f),
                        cornerRadius = CornerRadius(10f, 10f)
                    )
                }
                PosterVisualType.RED_STRING_COIN -> {
                    // 红绳编织圆环 + 古铜方孔压胜钱
                    drawCircle(
                        color = if (anomalyStage >= 2) Color(0xFF6B110D) else Color(0xFFC61C18),
                        radius = w * 0.23f,
                        center = Offset(w * 0.50f, h * 0.54f),
                        style = Stroke(width = 14f)
                    )
                    drawCircle(
                        color = if (anomalyStage >= 2) Color(0xFF6D7A5E) else Color(0xFFC59B38),
                        radius = w * 0.12f,
                        center = Offset(w * 0.50f, h * 0.72f)
                    )
                    drawRect(
                        color = Color(0xFF2B1B18),
                        topLeft = Offset(w * 0.465f, h * 0.685f),
                        size = Size(w * 0.07f, w * 0.07f)
                    )
                }
                PosterVisualType.WIRELESS_DOORBELL -> {
                    // 室内插电响铃 + 门外自发电按压开关
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.22f, h * 0.34f),
                        size = Size(w * 0.32f, h * 0.44f),
                        cornerRadius = CornerRadius(16f, 16f)
                    )
                    drawCircle(
                        color = if (anomalyStage >= 2) PxxRed else Color(0xFF29B6F6),
                        radius = w * 0.07f,
                        center = Offset(w * 0.38f, h * 0.56f),
                        style = Stroke(width = 5f)
                    )
                    drawRoundRect(
                        color = Color(0xFFF7F9FA),
                        topLeft = Offset(w * 0.60f, h * 0.44f),
                        size = Size(w * 0.18f, h * 0.32f),
                        cornerRadius = CornerRadius(12f, 12f)
                    )
                    drawCircle(
                        color = if (anomalyStage >= 2) PxxRed else Color(0xFFB0BEC5),
                        radius = 5f,
                        center = Offset(w * 0.69f, h * 0.60f)
                    )
                }
                else -> {
                    drawRoundRect(
                        color = Color(0xFF6D5D53),
                        topLeft = Offset(w * 0.16f, h * 0.54f),
                        size = Size(w * 0.68f, h * 0.12f),
                        cornerRadius = CornerRadius(8f, 8f)
                    )
                    if (anomalyStage >= 2) {
                        for (i in 0..3) {
                            drawOval(
                                color = Color(0xFFD8D0C8),
                                topLeft = Offset(w * (0.48f + i * 0.05f), h * 0.65f),
                                size = Size(w * 0.035f, h * 0.07f)
                            )
                        }
                    }
                }
            }
            // 右上爆款角标盾牌
            drawRoundRect(
                color = PxxRed,
                topLeft = Offset(w * 0.74f, h * 0.06f),
                size = Size(w * 0.20f, h * 0.14f),
                cornerRadius = CornerRadius(8f, 8f),
                style = Stroke(width = 0f)
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(9.dp)
        ) {
            Text(
                text = product.posterHeadline,
                color = if (isDarkBg) Color.White else Color(0xFF1A1A1A),
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Black,
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (isDarkBg) PxxGold else PxxRed)
                    .padding(horizontal = 6.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = product.posterSubPill,
                    color = if (isDarkBg) Color(0xFF1A1A1A) else Color.White,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }

        Text(
            text = "热销",
            color = Color.White,
            fontSize = 8.5.sp,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 11.dp, end = 15.dp)
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(if (isDarkBg) Color(0xFF120D1D) else Color(0xFF263238).copy(alpha = 0.88f))
                .padding(horizontal = 7.dp, vertical = 4.dp)
        ) {
            Text(
                text = product.posterFooter,
                color = Color.White,
                fontSize = 8.5.sp,
                fontWeight = FontWeight.Medium,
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
