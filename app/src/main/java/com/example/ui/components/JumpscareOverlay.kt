package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.ActiveJumpscare
import com.example.model.JumpscareType
import com.example.ui.theme.PxxRed
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

/**
 * 真实摄影级中式民俗模拟恐怖特写层（安全不闪白屏、不频闪伤眼、不锁死设备）：
 * 全量采用高细节暗部校准真实民俗恐怖摄影特写（7种独立场景：防盗门猫眼鱼眼、B2红马甲歪头、裂纹照骨镜、
 * 充电器亮面外壳反光、老槐裂果黑发眼、入户门缝四指窥视、黑袖红绳压口铜钱），冲镜震颤后切回日常喜庆界面。
 */
@Composable
fun JumpscareOverlay(
    activeJumpscare: ActiveJumpscare?,
    onFinished: () -> Unit
) {
    if (activeJumpscare == null) return

    val scaleAnim = remember(activeJumpscare) { Animatable(0.84f) }
    val shakeAnim = remember(activeJumpscare) { Animatable(0f) }

    val imageResId = remember(activeJumpscare.type) {
        when (activeJumpscare.type) {
            JumpscareType.PEEPHOLE_FACE -> R.drawable.pxx_scare_peephole_face
            JumpscareType.COLD_LOCKER_LEADER -> R.drawable.pxx_scare_cold_locker_leader
            JumpscareType.MIRROR_DELAY_FACE -> R.drawable.pxx_scare_mirror_delay_face
            JumpscareType.CHARGER_SHELL_SHADOW -> R.drawable.pxx_scare_charger_shell_shadow
            JumpscareType.ORCHARD_HUAI_EYE -> R.drawable.pxx_scare_orchard_huai_eye
            JumpscareType.DOOR_GAP_FINGERS -> R.drawable.pxx_scare_door_gap_fingers
            JumpscareType.RED_THREAD_HAND -> R.drawable.pxx_scare_red_thread_hand
        }
    }

    LaunchedEffect(activeJumpscare) {
        scaleAnim.animateTo(
            targetValue = 1.12f,
            animationSpec = spring(
                dampingRatio = 0.48f,
                stiffness = Spring.StiffnessHigh
            )
        )
    }

    LaunchedEffect(activeJumpscare) {
        repeat(6) { idx ->
            shakeAnim.animateTo(if (idx % 2 == 0) 12f else -12f, tween(36))
        }
        shakeAnim.animateTo(0f, tween(40))
        delay(820)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFA050607))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
    ) {
        Image(
            painter = painterResource(id = imageResId),
            contentDescription = "异常视觉特写",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .offset { IntOffset(shakeAnim.value.roundToInt(), (-shakeAnim.value * 0.55f).roundToInt()) }
                .graphicsLayer {
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                }
        )

        // 暗角遮罩突出视觉中心与底部低语字幕可读性
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0x66000000),
                            Color.Transparent,
                            Color(0xCC040506)
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(start = 20.dp, end = 20.dp, bottom = 74.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xD808080A))
                .border(1.dp, PxxRed.copy(alpha = 0.58f), RoundedCornerShape(10.dp))
                .padding(horizontal = 16.dp, vertical = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = activeJumpscare.flashWhisper,
                color = Color(0xFFF3ECE6),
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 20.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
