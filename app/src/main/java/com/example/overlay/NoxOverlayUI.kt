package com.example.overlay

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.with
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlin.random.Random
import com.example.ui.theme.*

enum class OverlayState { NORMAL, BATTERY, STORAGE, CPU }

data class PanelData(
    val title: String = "",
    val value: String = "",
    val description: String = "",
    val countdown: Int = 0
)

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun NoxOverlayUI(
    overlayState: OverlayState,
    panelData: PanelData,
    onDrag: (Float, Float) -> Unit
) {
    MyApplicationTheme {
        Box(
            modifier = Modifier
                .wrapContentSize()
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x, dragAmount.y)
                    }
                },
            contentAlignment = Alignment.CenterStart
        ) {
            AnimatedContent(
                targetState = overlayState,
                transitionSpec = {
                    (slideInHorizontally(
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        )
                    ) { width -> -width } + fadeIn(
                        animationSpec = spring(stiffness = Spring.StiffnessLow)
                    )).with(
                        slideOutHorizontally(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioNoBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) { width -> -width } + fadeOut(
                            animationSpec = spring(stiffness = Spring.StiffnessMedium)
                        )
                    )
                },
                label = "overlay_transition"
            ) { state ->
                when (state) {
                    OverlayState.NORMAL -> NoxEyes()
                    OverlayState.BATTERY -> BatteryPanel(panelData)
                    OverlayState.STORAGE -> StoragePanel(panelData)
                    OverlayState.CPU -> CpuPanel(panelData)
                }
            }
        }
    }
}

@Composable
fun NoxEyes() {
    // Blinking animation
    var isBlinking by remember { mutableStateOf(false) }
    val blinkAnim by animateFloatAsState(
        targetValue = if (isBlinking) 0.1f else 1f,
        animationSpec = tween(100, easing = LinearEasing),
        label = "blink"
    )

    // Look animation
    var lookOffsetX by remember { mutableStateOf(0f) }
    val lookAnim by animateFloatAsState(
        targetValue = lookOffsetX,
        animationSpec = tween(500, easing = FastOutSlowInEasing),
        label = "look"
    )

    LaunchedEffect(Unit) {
        while (true) {
            delay(Random.nextLong(2000, 5000))
            isBlinking = true
            delay(100)
            isBlinking = false

            if (Random.nextBoolean()) {
                lookOffsetX = Random.nextInt(-10, 11).toFloat()
            }
        }
    }

    Box(
        modifier = Modifier
            .size(80.dp)
            .padding(8.dp)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val eyeWidth = 24.dp.toPx()
            val eyeHeight = 36.dp.toPx() * blinkAnim
            val eyeSpacing = 40.dp.toPx()

            val leftEyeCenter = Offset(size.width / 2 - eyeSpacing / 2, size.height / 2)
            val rightEyeCenter = Offset(size.width / 2 + eyeSpacing / 2, size.height / 2)

            // Draw eyes outline
            drawRoundRect(
                color = NeonCyan,
                topLeft = Offset(leftEyeCenter.x - eyeWidth / 2, leftEyeCenter.y - eyeHeight / 2),
                size = Size(eyeWidth, eyeHeight),
                cornerRadius = CornerRadius(12.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
            drawRoundRect(
                color = NeonCyan,
                topLeft = Offset(rightEyeCenter.x - eyeWidth / 2, rightEyeCenter.y - eyeHeight / 2),
                size = Size(eyeWidth, eyeHeight),
                cornerRadius = CornerRadius(12.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )

            // Draw pupils
            if (blinkAnim > 0.5f) {
                drawCircle(
                    color = NeonCyan,
                    radius = 4.dp.toPx(),
                    center = leftEyeCenter.copy(x = leftEyeCenter.x + lookAnim)
                )
                drawCircle(
                    color = NeonCyan,
                    radius = 4.dp.toPx(),
                    center = rightEyeCenter.copy(x = rightEyeCenter.x + lookAnim)
                )
            }

            // Draw eyebrows
            val browWidth = 28.dp.toPx()
            val browHeight = 6.dp.toPx()
            val browOffset = 22.dp.toPx()
            
            val leftBrowPath = Path().apply {
                moveTo(leftEyeCenter.x - browWidth / 2, leftEyeCenter.y - browOffset)
                lineTo(leftEyeCenter.x + browWidth / 2, leftEyeCenter.y - browOffset + 4.dp.toPx())
            }
            drawPath(leftBrowPath, color = NeonCyan, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))

            val rightBrowPath = Path().apply {
                moveTo(rightEyeCenter.x - browWidth / 2, rightEyeCenter.y - browOffset + 4.dp.toPx())
                lineTo(rightEyeCenter.x + browWidth / 2, rightEyeCenter.y - browOffset)
            }
            drawPath(rightBrowPath, color = NeonCyan, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
        }
    }
}

@Composable
fun PanelContainer(panelData: PanelData, content: @Composable () -> Unit) {
    Row(
        modifier = Modifier
            .padding(8.dp)
            .shadow(16.dp, RoundedCornerShape(16.dp))
            .clip(RoundedCornerShape(16.dp))
            .background(CyberSurface.copy(alpha = 0.9f))
            .border(2.dp, NeonCyan, RoundedCornerShape(16.dp))
            .padding(16.dp)
            .width(280.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.size(64.dp)) {
            content()
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = panelData.title, color = NeonCyan, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = panelData.value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(4.dp))
            Text(text = panelData.description, color = Color.Gray, fontSize = 12.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Tutup dalam: ${panelData.countdown}", color = NeonCyanDark, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun BatteryPanel(panelData: PanelData) {
    val infiniteTransition = rememberInfiniteTransition()
    val glowAnim by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "battery_glow"
    )

    PanelContainer(panelData) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bw = 30.dp.toPx()
            val bh = 50.dp.toPx()
            val left = (size.width - bw) / 2
            val top = (size.height - bh) / 2
            
            // Battery body
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(left, top),
                size = Size(bw, bh),
                cornerRadius = CornerRadius(4.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )
            // Battery cap
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(left + bw / 3, top - 4.dp.toPx()),
                size = Size(bw / 3, 4.dp.toPx()),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
            
            // Battery level (red if low)
            val levelHeight = bh * 0.15f // simulated 15%
            drawRoundRect(
                color = CyberRed.copy(alpha = glowAnim),
                topLeft = Offset(left + 2.dp.toPx(), top + bh - levelHeight - 2.dp.toPx()),
                size = Size(bw - 4.dp.toPx(), levelHeight),
                cornerRadius = CornerRadius(2.dp.toPx())
            )
        }
    }
}

@Composable
fun StoragePanel(panelData: PanelData) {
    val infiniteTransition = rememberInfiniteTransition()
    val progressAnim by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ), label = "storage_anim"
    )

    PanelContainer(panelData) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sw = 50.dp.toPx()
            val sh = 30.dp.toPx()
            val left = (size.width - sw) / 2
            val top = (size.height - sh) / 2

            drawRoundRect(
                color = NeonCyan,
                topLeft = Offset(left, top),
                size = Size(sw, sh),
                cornerRadius = CornerRadius(4.dp.toPx()),
                style = Stroke(width = 2.dp.toPx())
            )

            // Data blocks moving in
            val blockX = left + sw - (progressAnim * sw)
            if (blockX > left) {
                drawRect(
                    color = NeonCyan.copy(alpha = 0.5f),
                    topLeft = Offset(blockX, top + 4.dp.toPx()),
                    size = Size(6.dp.toPx(), sh - 8.dp.toPx())
                )
            }
        }
    }
}

@Composable
fun CpuPanel(panelData: PanelData) {
    val infiniteTransition = rememberInfiniteTransition()
    val heatAnim by infiniteTransition.animateFloat(
        initialValue = 0.6f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ), label = "cpu_heat"
    )

    PanelContainer(panelData) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val tw = 12.dp.toPx()
            val th = 50.dp.toPx()
            val left = (size.width - tw) / 2
            val top = (size.height - th) / 2

            // Bulb
            drawCircle(
                color = Color.White,
                radius = 12.dp.toPx(),
                center = Offset(size.width / 2, top + th),
                style = Stroke(width = 2.dp.toPx())
            )
            // Tube
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(left, top),
                size = Size(tw, th),
                cornerRadius = CornerRadius(tw / 2),
                style = Stroke(width = 2.dp.toPx())
            )

            // Liquid
            val fillHeight = th * heatAnim
            drawRoundRect(
                color = CyberRed,
                topLeft = Offset(left + 2.dp.toPx(), top + th - fillHeight),
                size = Size(tw - 4.dp.toPx(), fillHeight),
                cornerRadius = CornerRadius(tw / 2 - 2.dp.toPx())
            )
            drawCircle(
                color = CyberRed,
                radius = 10.dp.toPx(),
                center = Offset(size.width / 2, top + th)
            )
        }
    }
}
