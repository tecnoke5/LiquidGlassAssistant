package com.liquidassistant.app

import android.os.Build
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class NotchState { COLLAPSED, LISTENING, THINKING, REPLYING }

@Composable
fun DynamicNotchBubble(
    state: NotchState,
    audioLevel: Float,
    statusText: String,
    onToggleListen: () -> Unit
) {
    val isExpanded = state != NotchState.COLLAPSED

    val springSpec = spring<Dp>(
        dampingRatio = 0.62f,
        stiffness = 380f
    )

    val width by animateDpAsState(
        targetValue = when (state) {
            NotchState.COLLAPSED -> 112.dp
            NotchState.LISTENING -> 215.dp
            NotchState.THINKING -> 225.dp
            NotchState.REPLYING -> 320.dp
        },
        animationSpec = springSpec,
        label = "notchWidth"
    )

    val height by animateDpAsState(
        targetValue = when (state) {
            NotchState.COLLAPSED -> 34.dp
            NotchState.LISTENING -> 148.dp
            NotchState.THINKING -> 148.dp
            NotchState.REPLYING -> 172.dp
        },
        animationSpec = springSpec,
        label = "notchHeight"
    )

    val cornerRadius by animateDpAsState(
        targetValue = if (isExpanded) 52.dp else 20.dp,
        animationSpec = springSpec,
        label = "notchCorner"
    )

    val expandProgress by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = spring(dampingRatio = 0.7f, stiffness = 300f),
        label = "expandProgress"
    )

    var time by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(isExpanded) {
        if (isExpanded) {
            var lastFrame = withFrameNanos { it }
            while (true) {
                val now = withFrameNanos { it }
                time += (now - lastFrame) / 1_000_000_000f
                lastFrame = now
            }
        }
    }

    val shader = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            LiquidGlassSiriShader.create()
        } else {
            null
        }
    }

    Box(
        modifier = Modifier
            .padding(top = 6.dp)
            .size(width = width, height = height)
            .clip(RoundedCornerShape(cornerRadius))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggleListen
            ),
        contentAlignment = Alignment.BottomCenter
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && shader != null) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                shader.setFloatUniform("iResolution", size.width, size.height)
                shader.setFloatUniform("iTime", time)
                shader.setFloatUniform("iAudioLevel", audioLevel.coerceIn(0f, 1f))
                shader.setFloatUniform("iExpand", expandProgress)
                drawRect(brush = ShaderBrush(shader))
            }
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xF5000000),
                                Color(0xCC1E1038),
                                Color(0x99FF2A85)
                            )
                        )
                    )
            )
        }

        if (isExpanded && statusText.isNotEmpty()) {
            Text(
                text = statusText,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                textAlign = TextAlign.Center,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
            )
        }
    }
}
