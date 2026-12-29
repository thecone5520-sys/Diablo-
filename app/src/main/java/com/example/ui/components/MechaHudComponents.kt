package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.model.CrosshairConfig
import com.example.model.CrosshairStyle
import com.example.ui.theme.ArmorPlate
import com.example.ui.theme.CryoCyan
import com.example.ui.theme.DiabloCrimson
import com.example.ui.theme.HudSilver
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SafeGreen
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.ThermalAmber
import com.example.ui.theme.TitaniumHull
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Sharp geometric mecha card with chamfered corners and optional glowing neon border.
 */
@Composable
fun MechaCard(
    modifier: Modifier = Modifier,
    glowColor: Color = SteelBorder,
    borderWidth: Dp = 1.dp,
    containerColor: Color = TitaniumHull.copy(alpha = 0.88f),
    cornerCut: Dp = 12.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier,
        shape = CutCornerShape(topStart = cornerCut, bottomEnd = cornerCut),
        color = containerColor,
        border = BorderStroke(
            width = borderWidth,
            brush = Brush.linearGradient(
                listOf(
                    glowColor.copy(alpha = 0.9f),
                    glowColor.copy(alpha = 0.25f),
                    glowColor.copy(alpha = 0.65f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

/**
 * Ultra-lightweight hexagonal HUD grid overlay drawn via Canvas.
 */
@Composable
fun HexHudGrid(
    modifier: Modifier = Modifier,
    lineColor: Color = CryoCyan.copy(alpha = 0.06f)
) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val hexRadius = 38.dp.toPx()
        val hexWidth = hexRadius * 1.732f
        val rowHeight = hexRadius * 1.5f
        val cols = (size.width / hexWidth).toInt() + 2
        val rows = (size.height / rowHeight).toInt() + 2
        val path = Path()

        for (r in 0..rows) {
            val cy = r * rowHeight
            val offsetX = if (r % 2 == 0) 0f else hexWidth / 2f
            for (c in 0..cols) {
                val cx = c * hexWidth + offsetX
                path.reset()
                for (i in 0 until 6) {
                    val angle = (PI / 3.0 * i - PI / 6.0)
                    val x = cx + (hexRadius * cos(angle)).toFloat()
                    val y = cy + (hexRadius * sin(angle)).toFloat()
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                path.close()
                drawPath(path, color = lineColor, style = Stroke(width = 1f))
            }
        }
    }
}

/**
 * Spinning cooling turbine fan blade animation inspired by RedMagic Game Space.
 * Automatically stops animating when [isActive] is false (background mode).
 */
@Composable
fun CoolingTurbineFan(
    accentColor: Color,
    isBoosting: Boolean,
    isActive: Boolean,
    rpmLabel: String,
    modifier: Modifier = Modifier
) {
    val angle = if (isActive) {
        val transition = rememberInfiniteTransition(label = "turbine")
        val duration = if (isBoosting) 360 else 1600
        val animated by transition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = duration, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "turbine_angle"
        )
        animated
    } else {
        0f
    }

    val pulse = if (isActive && isBoosting) {
        val transition = rememberInfiniteTransition(label = "pulse")
        val p by transition.animateFloat(
            initialValue = 0.65f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 520, easing = LinearEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "pulse_alpha"
        )
        p
    } else {
        0.85f
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val minDim = minOf(size.width, size.height)
            val radius = minDim / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer ambient glow halo
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.28f * pulse),
                        Color.Transparent
                    ),
                    center = center,
                    radius = radius
                ),
                radius = radius,
                center = center
            )

            // Outer segmented HUD ring
            drawArc(
                color = accentColor.copy(alpha = 0.85f),
                startAngle = -angle * 0.5f,
                sweepAngle = 250f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.9f, center.y - radius * 0.9f),
                size = Size(radius * 1.8f, radius * 1.8f),
                style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
            )
            drawArc(
                color = accentColor.copy(alpha = 0.35f),
                startAngle = -angle * 0.5f + 265f,
                sweepAngle = 75f,
                useCenter = false,
                topLeft = Offset(center.x - radius * 0.9f, center.y - radius * 0.9f),
                size = Size(radius * 1.8f, radius * 1.8f),
                style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
            )

            // Inner metallic housing ring
            drawCircle(
                color = ArmorPlate,
                radius = radius * 0.72f,
                center = center
            )
            drawCircle(
                color = accentColor.copy(alpha = 0.45f),
                radius = radius * 0.72f,
                center = center,
                style = Stroke(width = 1.5.dp.toPx())
            )

            // 9 curved turbine fan blades
            rotate(degrees = angle, pivot = center) {
                val bladeCount = 9
                val bladeLen = radius * 0.56f
                val bladePath = Path()
                for (i in 0 until bladeCount) {
                    rotate(degrees = i * (360f / bladeCount), pivot = center) {
                        bladePath.reset()
                        bladePath.moveTo(center.x, center.y - radius * 0.2f)
                        bladePath.quadraticTo(
                            center.x + bladeLen * 0.42f,
                            center.y - bladeLen * 0.65f,
                            center.x + bladeLen * 0.24f,
                            center.y - radius * 0.66f
                        )
                        bladePath.quadraticTo(
                            center.x - bladeLen * 0.06f,
                            center.y - bladeLen * 0.6f,
                            center.x - bladeLen * 0.1f,
                            center.y - radius * 0.2f
                        )
                        bladePath.close()
                        drawPath(
                            path = bladePath,
                            brush = Brush.linearGradient(
                                listOf(
                                    accentColor.copy(alpha = if (isBoosting) 0.95f else 0.72f),
                                    Color(0xFF283040)
                                )
                            )
                        )
                    }
                }
            }

            // Central reactor hub
            drawCircle(
                color = ObsidianVoid,
                radius = radius * 0.28f,
                center = center
            )
            drawCircle(
                color = accentColor,
                radius = radius * 0.28f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = if (isBoosting) "MAX" else "FAN",
                style = MaterialTheme.typography.labelSmall,
                color = accentColor
            )
            Text(
                text = rpmLabel.substringBefore(" "),
                style = MaterialTheme.typography.labelLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

/**
 * Dramatic radial radar sweep animation for One-Tap Boost Clean.
 */
@Composable
fun RadarCleanSweep(
    isScanning: Boolean,
    isActive: Boolean,
    accentColor: Color,
    centerLabel: String,
    centerSubLabel: String,
    modifier: Modifier = Modifier
) {
    val sweepAngle = if (isActive && isScanning) {
        val t = rememberInfiniteTransition(label = "radar")
        val a by t.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "radar_angle"
        )
        a
    } else {
        45f
    }

    val ringPulse = if (isActive && isScanning) {
        val t = rememberInfiniteTransition(label = "ring")
        val p by t.animateFloat(
            initialValue = 0.25f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 900, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "ring_pulse"
        )
        p
    } else {
        0f
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val radius = minOf(size.width, size.height) / 2f - 6.dp.toPx()
            val center = Offset(size.width / 2f, size.height / 2f)

            // Concentric radar rings
            listOf(0.35f, 0.65f, 0.95f).forEach { factor ->
                drawCircle(
                    color = accentColor.copy(alpha = 0.22f),
                    radius = radius * factor,
                    center = center,
                    style = Stroke(width = 1.2.dp.toPx())
                )
            }

            // Cross axis hairlines
            drawLine(
                color = accentColor.copy(alpha = 0.16f),
                start = Offset(center.x - radius, center.y),
                end = Offset(center.x + radius, center.y),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = accentColor.copy(alpha = 0.16f),
                start = Offset(center.x, center.y - radius),
                end = Offset(center.x, center.y + radius),
                strokeWidth = 1.dp.toPx()
            )

            // Rotating radar cone
            rotate(degrees = sweepAngle, pivot = center) {
                drawArc(
                    brush = Brush.sweepGradient(
                        0f to Color.Transparent,
                        0.72f to Color.Transparent,
                        0.96f to accentColor.copy(alpha = if (isScanning) 0.55f else 0.18f),
                        1f to accentColor.copy(alpha = if (isScanning) 0.92f else 0.3f)
                    ),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = true,
                    topLeft = Offset(center.x - radius, center.y - radius),
                    size = Size(radius * 2f, radius * 2f)
                )
            }

            if (ringPulse > 0f) {
                drawCircle(
                    color = accentColor.copy(alpha = (1f - ringPulse) * 0.8f),
                    radius = radius * ringPulse,
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx())
                )
            }

            // Center dark disc
            drawCircle(
                color = ObsidianVoid.copy(alpha = 0.9f),
                radius = radius * 0.42f,
                center = center
            )
            drawCircle(
                color = accentColor,
                radius = radius * 0.42f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = centerLabel,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = centerSubLabel,
                style = MaterialTheme.typography.labelSmall,
                color = HudSilver
            )
        }
    }
}

/**
 * 20-band real-time audio equalizer visualizer driven by VoiceChangerEngine spectrum output.
 */
@Composable
fun AudioEqualizerVisualizer(
    bands: List<Float>,
    primaryColor: Color,
    secondaryColor: Color = CryoCyan,
    isLive: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val count = bands.size.coerceAtLeast(1)
        val gap = 4.dp.toPx()
        val barWidth = ((size.width - gap * (count - 1)) / count).coerceAtLeast(2f)
        val centerY = size.height / 2f

        for (i in 0 until count) {
            val energy = bands[i].coerceIn(0.05f, 1.0f)
            val barHeight = (size.height * energy).coerceAtLeast(6.dp.toPx())
            val x = i * (barWidth + gap)
            val y = centerY - barHeight / 2f

            val ratio = i.toFloat() / count
            val barColor = if (ratio < 0.5f) primaryColor else secondaryColor

            // Subtle ambient bar glow
            if (isLive && energy > 0.25f) {
                drawRoundRect(
                    color = barColor.copy(alpha = 0.28f),
                    topLeft = Offset(x - 1.dp.toPx(), y - 2.dp.toPx()),
                    size = Size(barWidth + 2.dp.toPx(), barHeight + 4.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
            }

            drawRoundRect(
                brush = Brush.verticalGradient(
                    listOf(
                        barColor,
                        barColor.copy(alpha = 0.45f),
                        barColor
                    )
                ),
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(3.dp.toPx())
            )
        }
    }
}

/**
 * Mini scrolling latency line chart for the Live Ping Graph & Network Monitor.
 */
@Composable
fun PingLineGraph(
    samples: List<Int>,
    modifier: Modifier = Modifier
) {
    val latest = samples.lastOrNull() ?: 24
    val lineColor = when {
        latest <= 40 -> SafeGreen
        latest <= 85 -> ThermalAmber
        else -> DiabloCrimson
    }

    Canvas(modifier = modifier) {
        if (samples.size < 2) return@Canvas
        val maxVal = (samples.maxOrNull() ?: 80).coerceAtLeast(60).toFloat()
        val minVal = 0f
        val stepX = size.width / (samples.size - 1)

        // Subtle horizontal grid lines
        listOf(0.25f, 0.5f, 0.75f).forEach { frac ->
            val gy = size.height * frac
            drawLine(
                color = SteelBorder.copy(alpha = 0.4f),
                start = Offset(0f, gy),
                end = Offset(size.width, gy),
                strokeWidth = 1f
            )
        }

        val linePath = Path()
        val fillPath = Path()
        samples.forEachIndexed { idx, value ->
            val x = idx * stepX
            val norm = ((value - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
            val y = size.height - norm * (size.height - 10.dp.toPx()) - 4.dp.toPx()
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, size.height)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(size.width, size.height)
        fillPath.close()

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                listOf(lineColor.copy(alpha = 0.35f), Color.Transparent)
            )
        )
        drawPath(
            path = linePath,
            color = lineColor,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
        )

        // Glowing dot on latest reading
        val lastNorm = ((latest - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
        val lastY = size.height - lastNorm * (size.height - 10.dp.toPx()) - 4.dp.toPx()
        drawCircle(
            color = lineColor.copy(alpha = 0.35f),
            radius = 8.dp.toPx(),
            center = Offset(size.width, lastY)
        )
        drawCircle(
            color = lineColor,
            radius = 3.5.dp.toPx(),
            center = Offset(size.width, lastY)
        )
    }
}

/**
 * Purely visual RGB Crosshair reticle renderer (used both in-app preview & floating HUD).
 */
@Composable
fun CrosshairReticle(
    config: CrosshairConfig,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size((config.sizeDp * 2f).dp)) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val r = (config.sizeDp.dp.toPx() * 0.65f)
        val color = config.activeColor.copy(alpha = config.alpha)
        val stroke = 2.5.dp.toPx()

        when (config.style) {
            CrosshairStyle.DOT -> {
                drawCircle(color = color.copy(alpha = 0.25f), radius = r * 0.45f, center = Offset(cx, cy))
                drawCircle(color = color, radius = r * 0.22f, center = Offset(cx, cy))
            }
            CrosshairStyle.PLUS -> {
                val gap = r * 0.28f
                drawLine(color, Offset(cx - r, cy), Offset(cx - gap, cy), stroke, StrokeCap.Round)
                drawLine(color, Offset(cx + gap, cy), Offset(cx + r, cy), stroke, StrokeCap.Round)
                drawLine(color, Offset(cx, cy - r), Offset(cx, cy - gap), stroke, StrokeCap.Round)
                drawLine(color, Offset(cx, cy + gap), Offset(cx, cy + r), stroke, StrokeCap.Round)
            }
            CrosshairStyle.CIRCLE -> {
                drawCircle(color = color, radius = r * 0.72f, center = Offset(cx, cy), style = Stroke(stroke))
                drawCircle(color = color, radius = 2.2.dp.toPx(), center = Offset(cx, cy))
            }
            CrosshairStyle.DYNAMIC -> {
                drawCircle(color = color, radius = r * 0.58f, center = Offset(cx, cy), style = Stroke(stroke))
                val inner = r * 0.26f
                val outer = r * 1.1f
                drawLine(color, Offset(cx - outer, cy), Offset(cx - inner, cy), stroke, StrokeCap.Round)
                drawLine(color, Offset(cx + inner, cy), Offset(cx + outer, cy), stroke, StrokeCap.Round)
                drawLine(color, Offset(cx, cy - outer), Offset(cx, cy - inner), stroke, StrokeCap.Round)
                drawLine(color, Offset(cx, cy + inner), Offset(cx, cy + outer), stroke, StrokeCap.Round)
                drawCircle(color = color, radius = 2.2.dp.toPx(), center = Offset(cx, cy))
            }
        }
    }
}

@Composable
fun MetricPill(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(CutCornerShape(topStart = 8.dp, bottomEnd = 8.dp))
            .background(ArmorPlate.copy(alpha = 0.85f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(accentColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = HudSilver
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = Color.White
        )
    }
}

@Composable
fun HudSectionHeader(
    title: String,
    tag: String? = null,
    accentColor: Color = CryoCyan,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(18.dp)
                    .background(accentColor)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White
            )
        }
        if (tag != null) {
            Text(
                text = tag,
                style = MaterialTheme.typography.labelSmall,
                color = accentColor,
                modifier = Modifier
                    .background(accentColor.copy(alpha = 0.14f), CutCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
    }
}
