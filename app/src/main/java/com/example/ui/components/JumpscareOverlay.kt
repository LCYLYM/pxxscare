package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.ActiveJumpscare
import com.example.model.JumpscareType
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * 电影级高反差民俗突脸惊吓层（安全不闪白屏、不频闪伤眼、不锁死设备）：
 * 采用突发广角猫眼/镜面逼近镜头（90ms极速冲镜 + 轻微镜头震颤），780ms后戛然而止切回正常喜庆电商界面，制造强烈心理反差。
 */
@Composable
fun JumpscareOverlay(
    activeJumpscare: ActiveJumpscare?,
    onFinished: () -> Unit
) {
    if (activeJumpscare == null) return

    val scaleAnim = remember(activeJumpscare) { Animatable(0.72f) }
    val shakeAnim = remember(activeJumpscare) { Animatable(0f) }

    LaunchedEffect(activeJumpscare) {
        scaleAnim.animateTo(
            targetValue = 1.24f,
            animationSpec = spring(
                dampingRatio = 0.42f,
                stiffness = Spring.StiffnessHigh
            )
        )
    }

    LaunchedEffect(activeJumpscare) {
        repeat(6) { idx ->
            shakeAnim.animateTo(if (idx % 2 == 0) 14f else -14f, tween(38))
        }
        shakeAnim.animateTo(0f, tween(40))
        delay(540)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xF5070809))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(shakeAnim.value.roundToInt(), (-shakeAnim.value * 0.6f).roundToInt()) }
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                }
        ) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val cy = h * 0.46f

            when (activeJumpscare.type) {
                JumpscareType.PEEPHOLE_FACE -> {
                    // 防盗门猫眼鱼眼窥视突脸：外圈幽暗金属铜环，中央极近苍白人脸贴死玻璃
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF282D2A), Color(0xFF0E1110), Color(0xFF030303)),
                            center = Offset(cx, cy),
                            radius = w * 0.48f
                        ),
                        radius = w * 0.48f,
                        center = Offset(cx, cy)
                    )
                    // 贴在猫眼玻璃上的变形苍白面孔
                    drawOval(
                        color = Color(0xFFD2CFC4),
                        topLeft = Offset(cx - w * 0.31f, cy - w * 0.38f),
                        size = Size(w * 0.62f, w * 0.78f)
                    )
                    // 湿黑乱发垂落
                    for (i in -5..5) {
                        val xOff = cx + i * w * 0.055f
                        drawLine(
                            color = Color(0xFF0D0E10),
                            start = Offset(xOff, cy - w * 0.40f),
                            end = Offset(xOff + (i * 5f), cy - w * 0.06f),
                            strokeWidth = 14f
                        )
                    }
                    // 极度瞪大贴近镜头的双目（一只极大鱼眼放大，瞳孔漆黑带暗红血丝圈）
                    drawCircle(Color(0xFF1A1414), radius = w * 0.115f, center = Offset(cx - w * 0.13f, cy - w * 0.04f))
                    drawCircle(Color(0xFFEAE6DC), radius = w * 0.098f, center = Offset(cx - w * 0.13f, cy - w * 0.04f))
                    drawCircle(Color(0xFF080808), radius = w * 0.064f, center = Offset(cx - w * 0.12f, cy - w * 0.04f))
                    drawCircle(Color(0xFF7A1111), radius = w * 0.020f, center = Offset(cx - w * 0.12f, cy - w * 0.04f))

                    drawCircle(Color(0xFF1A1414), radius = w * 0.095f, center = Offset(cx + w * 0.14f, cy - w * 0.03f))
                    drawCircle(Color(0xFFEAE6DC), radius = w * 0.080f, center = Offset(cx + w * 0.14f, cy - w * 0.03f))
                    drawCircle(Color(0xFF080808), radius = w * 0.052f, center = Offset(cx + w * 0.13f, cy - w * 0.03f))

                    // 僵硬张开的黑洞口部
                    drawOval(
                        color = Color(0xFF140909),
                        topLeft = Offset(cx - w * 0.09f, cy + w * 0.14f),
                        size = Size(w * 0.18f, w * 0.15f)
                    )
                    // 猫眼外层铜圈阴影遮罩
                    drawCircle(
                        color = Color(0xFF1E1A16),
                        radius = w * 0.47f,
                        center = Offset(cx, cy),
                        style = Stroke(width = 28f)
                    )
                }

                JumpscareType.COLD_LOCKER_LEADER -> {
                    // B2地下车库冷柜红马甲团长猛然歪脖贴脸（脖子倾斜38度 + 红工装马甲 + 冷雾）
                    drawRect(
                        brush = Brush.verticalGradient(listOf(Color(0xFF08100E), Color(0xFF14221F), Color(0xFF060808)))
                    )
                    // 红马甲肩膀
                    val vest = Path().apply {
                        moveTo(cx - w * 0.42f, h * 0.85f)
                        lineTo(cx - w * 0.25f, cy + w * 0.18f)
                        lineTo(cx + w * 0.25f, cy + w * 0.18f)
                        lineTo(cx + w * 0.42f, h * 0.85f)
                        close()
                    }
                    drawPath(vest, color = Color(0xFF8F1612))
                    // 诡异歪斜40度的青灰色头部
                    drawOval(
                        color = Color(0xFFBDC4BE),
                        topLeft = Offset(cx - w * 0.22f, cy - w * 0.34f),
                        size = Size(w * 0.50f, w * 0.62f)
                    )
                    // 全黑无眼白双洞眼与暗红嘴角弧线
                    drawOval(
                        color = Color(0xFF090A0A),
                        topLeft = Offset(cx - w * 0.11f, cy - w * 0.13f),
                        size = Size(w * 0.13f, w * 0.09f)
                    )
                    drawOval(
                        color = Color(0xFF090A0A),
                        topLeft = Offset(cx + w * 0.09f, cy - w * 0.06f),
                        size = Size(w * 0.13f, w * 0.09f)
                    )
                    val grin = Path().apply {
                        moveTo(cx - w * 0.10f, cy + w * 0.12f)
                        quadraticTo(cx + w * 0.03f, cy + w * 0.25f, cx + w * 0.17f, cy + w * 0.15f)
                    }
                    drawPath(grin, color = Color(0xFF3A0A0A), style = Stroke(width = 12f))
                }

                JumpscareType.MIRROR_DELAY_FACE, JumpscareType.CHARGER_SHELL_SHADOW -> {
                    // 镜面/亮面外壳反光裂纹突脸：幽暗镜框+裂纹+耳根咧嘴倒影
                    drawRoundRect(
                        color = Color(0xFF151C21),
                        topLeft = Offset(w * 0.08f, h * 0.12f),
                        size = Size(w * 0.84f, h * 0.74f),
                        cornerRadius = CornerRadius(18f, 18f)
                    )
                    drawOval(
                        color = Color(0xFFC9C5BA),
                        topLeft = Offset(cx - w * 0.27f, cy - w * 0.35f),
                        size = Size(w * 0.54f, w * 0.70f)
                    )
                    // 倒影怪异上翻白眼与极细针尖瞳孔
                    drawCircle(Color.White, radius = w * 0.082f, center = Offset(cx - w * 0.12f, cy - w * 0.06f))
                    drawCircle(Color.Black, radius = w * 0.018f, center = Offset(cx - w * 0.12f, cy - w * 0.09f))
                    drawCircle(Color.White, radius = w * 0.082f, center = Offset(cx + w * 0.12f, cy - w * 0.06f))
                    drawCircle(Color.Black, radius = w * 0.018f, center = Offset(cx + w * 0.12f, cy - w * 0.09f))

                    // 咧到耳根的深黑笑口
                    val wideSmile = Path().apply {
                        moveTo(cx - w * 0.20f, cy + w * 0.08f)
                        quadraticTo(cx, cy + w * 0.30f, cx + w * 0.20f, cy + w * 0.08f)
                        quadraticTo(cx, cy + w * 0.20f, cx - w * 0.20f, cy + w * 0.08f)
                        close()
                    }
                    drawPath(wideSmile, Color(0xFF120707))
                    // 玻璃蛛网裂痕线
                    drawLine(Color.White.copy(alpha = 0.55f), Offset(cx, cy - w * 0.04f), Offset(w * 0.12f, h * 0.18f), strokeWidth = 3f)
                    drawLine(Color.White.copy(alpha = 0.50f), Offset(cx, cy - w * 0.04f), Offset(w * 0.88f, h * 0.28f), strokeWidth = 2.5f)
                    drawLine(Color.White.copy(alpha = 0.45f), Offset(cx, cy - w * 0.04f), Offset(w * 0.22f, h * 0.80f), strokeWidth = 3f)
                }

                JumpscareType.ORCHARD_HUAI_EYE -> {
                    // 老槐树红果剖开：果肉内突然睁开一只缠绕黑发的巨眼
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xFF9C1612), Color(0xFF470807), Color(0xFF080505)),
                            center = Offset(cx, cy),
                            radius = w * 0.46f
                        ),
                        radius = w * 0.46f,
                        center = Offset(cx, cy)
                    )
                    drawOval(
                        color = Color(0xFFE8E2D5),
                        topLeft = Offset(cx - w * 0.30f, cy - w * 0.16f),
                        size = Size(w * 0.60f, w * 0.32f)
                    )
                    drawCircle(Color(0xFF5A100E), radius = w * 0.13f, center = Offset(cx, cy))
                    drawCircle(Color(0xFF070707), radius = w * 0.07f, center = Offset(cx, cy))
                    // 果核周围缠绕的黑发丝
                    for (i in 0..9) {
                        drawLine(
                            color = Color(0xFF0B0B0C),
                            start = Offset(cx - w * 0.36f + i * 22f, cy - w * 0.28f),
                            end = Offset(cx + w * 0.28f - i * 18f, cy + w * 0.30f),
                            strokeWidth = 4.5f
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 88.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = activeJumpscare.flashWhisper,
                color = Color(0xFFE8DED8),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}
