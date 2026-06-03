package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.IslamicViewModel
import com.example.util.PrayerTimeCalculator
import kotlin.math.abs

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompassScreen(
    viewModel: IslamicViewModel,
    modifier: Modifier = Modifier
) {
    val latitude by viewModel.latitude.collectAsStateWithLifecycle()
    val longitude by viewModel.longitude.collectAsStateWithLifecycle()
    val locationName by viewModel.locationName.collectAsStateWithLifecycle()

    val compassManager = viewModel.compassManager
    val deviceHeading by compassManager.azimuthFlow.collectAsStateWithLifecycle()
    val isSensorAvailable by compassManager.isSensorAvailable.collectAsStateWithLifecycle()
    val compassAccuracy by compassManager.accuracyFlow.collectAsStateWithLifecycle()

    // Calculated target Qibla angle from current location vs Kaaba coords
    val qiblaAngle = remember(latitude, longitude) {
        val calc = PrayerTimeCalculator()
        calc.calculateQiblaDirection(latitude, longitude).toFloat()
    }

    // Relative angle between device alignment and the Kaaba path
    val relativeKabaaAngle = remember(deviceHeading, qiblaAngle) {
        val diff = qiblaAngle - deviceHeading
        (diff + 360f) % 360f
    }

    // Is aligned with a tolerance of 3 degrees?
    val isAligned = remember(relativeKabaaAngle) {
        relativeKabaaAngle < 4f || relativeKabaaAngle > 356f
    }

    // Slider state for emulator testing simulation
    var simulateSliderVal by remember { mutableStateOf(deviceHeading) }

    // Haptic feedback alert on alignment transition
    val hapticAlert = remember(isAligned) { isAligned }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("compass_screen"),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Location parameters highlight
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "CALCULATING QIBLA FOR",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = locationName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Qibla: ${String.format("%.1f", qiblaAngle)}°",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // Live Alignment Alert Ribbon banner
        item {
            AnimatedContent(
                targetState = isAligned,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "aligned_banner"
            ) { aligned ->
                if (aligned) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Aligned",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Qibla Aligned! Facing Kaaba",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                } else {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CompassCalibration,
                                contentDescription = "Calibrate",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Rotate device to align with Mosque Icon",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Beautiful Graphical Compass Dial
        item {
            Box(
                modifier = Modifier
                    .size(280.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                // Background compass concentric graphics
                Canvas(modifier = Modifier.size(240.dp)) {
                    val r = size.minDimension / 2f
                    drawCircle(
                        color = Color.LightGray.copy(alpha = 0.15f),
                        radius = r - 10f,
                        style = strokeStyle()
                    )
                }

                // Rotating Dial: Rotates counter to device heading to align magnetic North
                RotatingCompassDial(
                    heading = deviceHeading,
                    targetQibla = qiblaAngle,
                    isAligned = isAligned
                )

                // Stationary Center Pointer (always points toward device front top)
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isAligned) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surface
                        )
                        .shadow(2.dp, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mosque,
                        contentDescription = "Mosque marker",
                        tint = if (isAligned) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Compass Slider/Simulator details (for testing inside Android Studio headless emulator visual feeds)
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Browser Emulator Dial Simulator",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = "Simulates physical device rotation to test green alignment locking states",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Slider(
                        value = simulateSliderVal,
                        onValueChange = {
                            simulateSliderVal = it
                            compassManager.simulateHeading(it)
                        },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            activeTrackColor = MaterialTheme.colorScheme.primary,
                            inactiveTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                            thumbColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("North (0°)", style = MaterialTheme.typography.labelSmall)
                        Text(
                            text = "Simulator heading: ${simulateSliderVal.toInt()}°",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text("360°", style = MaterialTheme.typography.labelSmall)
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant, thickness = 1.dp)

                    Text(
                        text = "Simulate Sensor Accuracy State",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val accuracyOptions = listOf(
                            Triple(0, "Critical", MaterialTheme.colorScheme.errorContainer),
                            Triple(1, "Low", Color(0xFFFFF3E0)),
                            Triple(2, "Optimal", Color(0xFFE8F5E9)),
                            Triple(3, "High", MaterialTheme.colorScheme.primaryContainer)
                        )
                        accuracyOptions.forEach { (status, label, color) ->
                            val isSelected = compassAccuracy == status
                            Button(
                                onClick = { compassManager.simulateAccuracy(status) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else color,
                                    contentColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                ),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                                modifier = Modifier
                                    .height(28.dp)
                                    .testTag("simulate_acc_$label")
                            ) {
                                Text(label, fontSize = 10.sp)
                            }
                        }
                        
                        FilledTonalIconButton(
                            onClick = { compassManager.resetAccuracySimulation() },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = "Reset Sim", modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }

        // Compass Calibration Guide with live figure-8 tracing animation
        item {
            val isLowAccuracy = compassAccuracy == 0 || compassAccuracy == 1
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("calibration_guide_card"),
                colors = CardDefaults.cardColors(
                    containerColor = if (isLowAccuracy) 
                        MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.15f) 
                    else 
                        MaterialTheme.colorScheme.surface
                ),
                border = BorderStroke(
                    width = 1.5.dp,
                    color = if (isLowAccuracy) 
                        MaterialTheme.colorScheme.error.copy(alpha = 0.4f) 
                    else 
                        MaterialTheme.colorScheme.outlineVariant
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isLowAccuracy) Icons.Filled.CompassCalibration else Icons.Filled.NetworkCheck,
                                contentDescription = "Calibration Icon",
                                tint = if (isLowAccuracy) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Compass Calibration",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isLowAccuracy) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        
                        val (statusText, statusColor) = when (compassAccuracy) {
                            0 -> "Critical (Unreliable)" to MaterialTheme.colorScheme.error
                            1 -> "Low Precision" to Color(0xFFEAA135)
                            2 -> "Optimal" to Color(0xFF2E7D32)
                            else -> "High Precision" to MaterialTheme.colorScheme.primary
                        }
                        
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(statusColor.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    
                    AnimatedContent(
                        targetState = isLowAccuracy,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "calibration_instruct"
                    ) { low ->
                        if (low) {
                            Text(
                                text = "High magnetic interference page warnings! Readings are currently unstable or skewed. Follow the figure-8 tracing trajectory shown below to fully calibrate device internal magnetometer sensors.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            Text(
                                text = "Your compass sensors are currently calibrated nicely. Avoid metallic phone cases, magnetic snaps, or high-voltage lines which might bend natural geometric fields.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // High fidelity smooth drawing figure-8 Lemniscate guide loop animation
                    InfinityLoopAnimation(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                    )
                    
                    Text(
                        text = "Trace device flat in an infinite '∞' loop pattern несколько times to reorient sensors.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun InfinityLoopAnimation(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "infinity_loop")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * Math.PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "loop_progress"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
    ) {
        val width = size.width
        val height = size.height
        val centerX = width / 2f
        val centerY = height / 2f

        val sizeX = (width - 100.dp.toPx()) / 2f
        val sizeY = (height - 30.dp.toPx()) / 2f

        // Draw static background figure-8 infinity track
        val trackPath = Path()
        for (i in 0..100) {
            val t = (i.toFloat() / 100f) * (2 * Math.PI).toFloat()
            val x = centerX + sizeX * kotlin.math.sin(t).toFloat()
            val y = centerY + sizeY * (kotlin.math.sin(2.0 * t).toFloat() / 1.5f)
            if (i == 0) {
                trackPath.moveTo(x, y)
            } else {
                trackPath.lineTo(x, y)
            }
        }
        trackPath.close()

        drawPath(
            path = trackPath,
            color = Color.LightGray.copy(alpha = 0.3f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(15f, 15f), 0f)
            )
        )

        drawPath(
            path = trackPath,
            color = Color(0xFFEAA135).copy(alpha = 0.08f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(
                width = 16f
            )
        )

        // Find current animated indicator coordinate and tangent steering rotation
        val tVal = progress.toDouble()
        val currentX = centerX + sizeX * kotlin.math.sin(tVal).toFloat()
        val currentY = centerY + sizeY * (kotlin.math.sin(2.0 * tVal).toFloat() / 1.5f)

        val dx = sizeX * kotlin.math.cos(tVal)
        val dy = sizeY * (kotlin.math.cos(2.0 * tVal) * 2.0 / 1.5)
        val angleRad = kotlin.math.atan2(dy, dx)
        val angleDeg = Math.toDegrees(angleRad).toFloat()

        // Guidance radar pulse glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFEAA135).copy(alpha = 0.5f),
                    Color(0xFFEAA135).copy(alpha = 0.0f)
                ),
                center = Offset(currentX, currentY),
                radius = 32.dp.toPx()
            ),
            radius = 32.dp.toPx(),
            center = Offset(currentX, currentY)
        )

        // Draw miniature phone frame
        val phoneWidth = 26.dp.toPx()
        val phoneHeight = 44.dp.toPx()

        rotate(degrees = angleDeg + 90f, pivot = Offset(currentX, currentY)) {
            // Shadow drop
            drawRoundRect(
                color = Color.Black.copy(alpha = 0.2f),
                topLeft = Offset(currentX - phoneWidth / 2f, currentY - phoneHeight / 2f + 3f),
                size = Size(phoneWidth, phoneHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            // Casing outer
            drawRoundRect(
                color = Color(0xFFEAA135),
                topLeft = Offset(currentX - phoneWidth / 2f, currentY - phoneHeight / 2f),
                size = Size(phoneWidth, phoneHeight),
                cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
            )
            // Screen inner frame
            drawRoundRect(
                color = Color.White,
                topLeft = Offset(currentX - phoneWidth / 2f + 2f, currentY - phoneHeight / 2f + 2f),
                size = Size(phoneWidth - 4f, phoneHeight - 8f),
                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            )
            // Home touch bar
            drawLine(
                color = Color(0xFFEAA135),
                start = Offset(currentX - 5f, currentY + phoneHeight / 2f - 3f),
                end = Offset(currentX + 5f, currentY + phoneHeight / 2f - 3f),
                strokeWidth = 3f
            )
            // Forward compass radar indicator dot
            drawCircle(
                color = Color(0xFF2E7D32),
                radius = 4f,
                center = Offset(currentX, currentY - 10f)
            )
        }
    }
}

private fun strokeStyle() = androidx.compose.ui.graphics.drawscope.Stroke(
    width = 4f,
    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
)

@Composable
fun RotatingCompassDial(
    heading: Float,
    targetQibla: Float,
    isAligned: Boolean
) {
    // Smooth magnetic dampening animations resembling actual oil-filled compass indicators
    val animatedHeading by animateFloatAsState(
        targetValue = heading,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = Spring.StiffnessLow),
        label = "compass_rot"
    )

    val primaryGreenStyle = MaterialTheme.colorScheme.primary
    val goldAccentStyle = MaterialTheme.colorScheme.tertiary

    Canvas(
        modifier = Modifier
            .size(240.dp)
            .rotate(-animatedHeading) // Pivots dial based on orientation
    ) {
        val radius = size.minDimension / 2f
        val cnt = Offset(size.width / 2f, size.height / 2f)

        // Draw North standard marker pointer
        val northPath = Path().apply {
            moveTo(cnt.x, cnt.y - radius + 15f)
            lineTo(cnt.x - 12f, cnt.y - radius + 40f)
            lineTo(cnt.x + 12f, cnt.y - radius + 40f)
            close()
        }
        drawPath(northPath, color = Color.Red)

        // Draw compass cardinal marks
        drawContext.canvas.nativeCanvas.apply {
            // Drawn using coordinate translates
        }

        // Draw custom direction targets ticks
        drawCircle(
            color = primaryGreenStyle.copy(alpha = 0.8f),
            radius = radius - 15f,
            style = strokeStyle()
        )

        // Draw Qibla Direction target arrow line from compass center pivoting to Kabaa angle
        rotate(targetQibla) {
            // Draw Qibla gold line
            drawLine(
                color = goldAccentStyle,
                start = cnt,
                end = Offset(cnt.x, cnt.y - radius + 30f),
                strokeWidth = 6f
            )

            // Draw Mosque layout indicator on the dial
            drawCircle(
                color = if (isAligned) primaryGreenStyle else goldAccentStyle,
                radius = 16f,
                center = Offset(cnt.x, cnt.y - radius + 30f)
            )
        }
    }
}
