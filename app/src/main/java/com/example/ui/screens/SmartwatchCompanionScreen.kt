package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.IslamicViewModel
import com.example.ui.IslamicViewModel.AppTab
import com.example.ui.theme.AmiriFontFamily
import java.util.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SmartwatchCompanionScreen(
    viewModel: IslamicViewModel,
    modifier: Modifier = Modifier
) {
    val isConnected by viewModel.isWatchConnected.collectAsStateWithLifecycle()
    val lastSync by viewModel.watchLastSync.collectAsStateWithLifecycle()
    val syncTasbeeh by viewModel.watchSyncTasbeehEnabled.collectAsStateWithLifecycle()
    val pushSalat by viewModel.watchPushSalatEnabled.collectAsStateWithLifecycle()
    val azkarReminders by viewModel.watchAzkarReminderEnabled.collectAsStateWithLifecycle()
    val hapticsEnabled by viewModel.watchHapticsEnabled.collectAsStateWithLifecycle()
    val activeNotification by viewModel.watchNotificationMsg.collectAsStateWithLifecycle()

    val currentZikr by viewModel.selectedZikr.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.calculatedPrayerTimes.collectAsStateWithLifecycle()

    // Simulator view state
    var simulatedWatchFaceTab by remember { mutableStateOf(1) } // 1: Tasbeeh, 2: Salat, 3: Notices

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("smartwatch_companion_screen")
    ) {
        val isWideScreen = maxWidth > 600.dp

        if (isWideScreen) {
            // Adaptive design for tablet / landscape mode
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Settings Control Panel (Left Pane)
                Column(
                    modifier = Modifier
                        .weight(1.2f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    WatchConnectionStatusCard(
                        isConnected = isConnected,
                        lastSync = lastSync,
                        onSyncNow = { viewModel.forceWatchSync() }
                    )

                    WatchTogglesCard(
                        syncTasbeeh = syncTasbeeh,
                        pushSalat = pushSalat,
                        azkarReminders = azkarReminders,
                        hapticsEnabled = hapticsEnabled,
                        onToggleTasbeeh = { viewModel.setWatchSyncTasbeeh(!syncTasbeeh) },
                        onToggleSalat = { viewModel.setWatchPushSalat(!pushSalat) },
                        onToggleAzkar = { viewModel.setWatchAzkarReminder(!azkarReminders) },
                        onToggleHaptics = { viewModel.setWatchHaptics(!hapticsEnabled) }
                    )

                    WatchCommandTriggersCard(
                        onTriggerNotice = { type -> viewModel.triggerWatchTestNotification(type) },
                        onDismissNotice = { viewModel.dismissWatchNotification() }
                    )
                }

                // Interactive Simulator (Right Pane)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "LIVE WATCH COMPANION SIMULATOR",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    SmartwatchSimulatorUnit(
                        activeFaceTab = simulatedWatchFaceTab,
                        onFaceTabChange = { simulatedWatchFaceTab = it },
                        currentZikr = currentZikr,
                        prayerTimes = prayerTimes,
                        activeNotification = activeNotification,
                        hapticsEnabled = hapticsEnabled,
                        onZikrClick = { viewModel.incrementCount() },
                        onDismissNotification = { viewModel.dismissWatchNotification() }
                    )
                }
            }
        } else {
            // Mobile portrait view - Scrollable layout stacked vertically
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    WatchConnectionStatusCard(
                        isConnected = isConnected,
                        lastSync = lastSync,
                        onSyncNow = { viewModel.forceWatchSync() }
                    )
                }

                // Interactive Smartwatch Unit
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "LIVE WATCH COMPANION SIMULATOR",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "Tap circle buttons or center display to interact",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        SmartwatchSimulatorUnit(
                            activeFaceTab = simulatedWatchFaceTab,
                            onFaceTabChange = { simulatedWatchFaceTab = it },
                            currentZikr = currentZikr,
                            prayerTimes = prayerTimes,
                            activeNotification = activeNotification,
                            hapticsEnabled = hapticsEnabled,
                            onZikrClick = { viewModel.incrementCount() },
                            onDismissNotification = { viewModel.dismissWatchNotification() }
                        )
                    }
                }

                item {
                    WatchTogglesCard(
                        syncTasbeeh = syncTasbeeh,
                        pushSalat = pushSalat,
                        azkarReminders = azkarReminders,
                        hapticsEnabled = hapticsEnabled,
                        onToggleTasbeeh = { viewModel.setWatchSyncTasbeeh(!syncTasbeeh) },
                        onToggleSalat = { viewModel.setWatchPushSalat(!pushSalat) },
                        onToggleAzkar = { viewModel.setWatchAzkarReminder(!azkarReminders) },
                        onToggleHaptics = { viewModel.setWatchHaptics(!hapticsEnabled) }
                    )
                }

                item {
                    WatchCommandTriggersCard(
                        onTriggerNotice = { type -> viewModel.triggerWatchTestNotification(type) },
                        onDismissNotice = { viewModel.dismissWatchNotification() }
                    )
                }
            }
        }
    }
}

@Composable
fun WatchConnectionStatusCard(
    isConnected: Boolean,
    lastSync: String,
    onSyncNow: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            if (isConnected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                            else MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Watch,
                        contentDescription = "Watch Sync status icon",
                        tint = if (isConnected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isConnected) Color(0xFF50DBAC) else Color.Red
                                )
                        )
                        Text(
                            text = if (isConnected) "Smartwatch Linked" else "Smartwatch Disconnected",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "Last synced: $lastSync",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onSyncNow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Sync,
                    contentDescription = "Force database tables transfer watch",
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Sync", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun WatchTogglesCard(
    syncTasbeeh: Boolean,
    pushSalat: Boolean,
    azkarReminders: Boolean,
    hapticsEnabled: Boolean,
    onToggleTasbeeh: () -> Unit,
    onToggleSalat: () -> Unit,
    onToggleAzkar: () -> Unit,
    onToggleHaptics: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SYNCHRONIZATION PREFERENCES",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            WatchToggleItem(
                title = "Continuous Tasbih Sync",
                description = "Updating clicks on screen or watch crown immediately registers in the shared SQLite database.",
                enabled = syncTasbeeh,
                onClick = onToggleTasbeeh
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

            WatchToggleItem(
                title = "Push Salat Reminders",
                description = "Forward prayers timetables alarms directly to Wear OS and Apple Watch notification stacks.",
                enabled = pushSalat,
                onClick = onToggleSalat
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

            WatchToggleItem(
                title = "Daily Azkar Prompts",
                description = "Sync morning/evening azkar reminders to watch with gentle wrist vibrations.",
                enabled = azkarReminders,
                onClick = onToggleAzkar
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))

            WatchToggleItem(
                title = "Rotary Haptic Feedback",
                description = "Utilize smart wearable's custom haptic motors to trigger satisfying micro-buzzes on clicks.",
                enabled = hapticsEnabled,
                onClick = onToggleHaptics
            )
        }
    }
}

@Composable
fun WatchToggleItem(
    title: String,
    description: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = { onClick() }
        )
    }
}

@Composable
fun WatchCommandTriggersCard(
    onTriggerNotice: (String) -> Unit,
    onDismissNotice: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "SIMULATION CONTROL CORRIDOR",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary
            )
            Text(
                text = "Dispatch test signals to your simulated wrist watch module below:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onTriggerNotice("salat") },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = "Test Salat Alarm",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Salat Alarm",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = { onTriggerNotice("azkar") },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = "Test Azkar Reminder",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        "Azkar Buzz",
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedButton(
                onClick = onDismissNotice,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.15f))
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsOff,
                    contentDescription = "Clear Wear OS active alert stack",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Dismiss/Clear Watch Alert Stack", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun SmartwatchSimulatorUnit(
    activeFaceTab: Int,
    onFaceTabChange: (Int) -> Unit,
    currentZikr: com.example.data.model.Zikr?,
    prayerTimes: com.example.util.PrayerTimeCalculator.PrayerTimes?,
    activeNotification: String?,
    hapticsEnabled: Boolean,
    onZikrClick: () -> Unit,
    onDismissNotification: () -> Unit
) {
    // Elegant Black circular Pixel Watch outline with shadow
    Box(
        modifier = Modifier
            .size(280.dp)
            .shadow(16.dp, CircleShape)
            .border(8.dp, Color(0xFF1E1E1E), CircleShape) // outer physical casing bevel
            .border(14.dp, Color(0xFF0F0F0F), CircleShape) // inner bezel border
            .clip(CircleShape)
            .background(Color(0xFF050505)), // Amoled deep black watch display region
        contentAlignment = Alignment.Center
    ) {
        // WearOS interactive circular UI Screen
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Status bar at the top of the watch display
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Wifi,
                    contentDescription = "Wifi",
                    tint = Color.White.copy(alpha = 0.4f),
                    modifier = Modifier.size(10.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "10:47",
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(6.dp))
                Icon(
                    imageVector = Icons.Default.BatteryChargingFull,
                    contentDescription = "Battery charge",
                    tint = Color(0xFF50DBAC),
                    modifier = Modifier.size(10.dp)
                )
            }

            // Watch Face Content Body based on selected Tab
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                // If there is an active alert pushed from the phone, show alert screen overlaying first!
                if (activeNotification != null) {
                    WatchAlertScreen(
                        message = activeNotification,
                        onDismiss = onDismissNotification
                    )
                } else {
                    when (activeFaceTab) {
                        1 -> WatchTasbeehFace(
                            zikrName = currentZikr?.arabic ?: "SubhanAllah",
                            englishName = currentZikr?.english ?: "Glory be to Allah",
                            currentCount = currentZikr?.currentCount ?: 0,
                            targetCount = currentZikr?.targetCount ?: 33,
                            haptics = hapticsEnabled,
                            onIncrement = onZikrClick
                        )

                        2 -> WatchPrayerFace(times = prayerTimes)

                        3 -> WatchNotificationsListFace(
                            activeNotice = activeNotification
                        )
                    }
                }
            }

            // Circular Wear OS mini Navigation Bar Dot controllers at bottom
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                IconButton(
                    onClick = { onFaceTabChange(1) },
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (activeFaceTab == 1 && activeNotification == null)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else Color.White.copy(alpha = 0.05f)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Fingerprint,
                        contentDescription = "Watch Tasbih Screen",
                        tint = if (activeFaceTab == 1 && activeNotification == null)
                            MaterialTheme.colorScheme.primary
                        else Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(12.dp)
                    )
                }

                IconButton(
                    onClick = { onFaceTabChange(2) },
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (activeFaceTab == 2 && activeNotification == null)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else Color.White.copy(alpha = 0.05f)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = "Watch Prayer times tile",
                        tint = if (activeFaceTab == 2 && activeNotification == null)
                            MaterialTheme.colorScheme.primary
                        else Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(12.dp)
                    )
                }

                IconButton(
                    onClick = { onFaceTabChange(3) },
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (activeFaceTab == 3 && activeNotification == null)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                            else Color.White.copy(alpha = 0.05f)
                        )
                ) {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Watch notification log face",
                        tint = if (activeFaceTab == 3 && activeNotification == null)
                            MaterialTheme.colorScheme.primary
                        else Color.White.copy(alpha = 0.4f),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WatchTasbeehFace(
    zikrName: String,
    englishName: String,
    currentCount: Int,
    targetCount: Int,
    haptics: Boolean,
    onIncrement: () -> Unit
) {
    var rippleActive by remember { mutableStateOf(false) }
    val scaleFactor by animateFloatAsState(
        targetValue = if (rippleActive) 1.08f else 1.0f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        finishedListener = { rippleActive = false }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clickable {
                rippleActive = true
                onIncrement()
            },
        contentAlignment = Alignment.Center
    ) {
        // High-contrast outer loading arc ring simulating Galaxy Watch progress indicator
        val sweepAngle = if (targetCount > 0) {
            (currentCount.toFloat() / targetCount.toFloat()) * 360f
        } else {
            0f
        }

        // Circular background card
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF00523B).copy(alpha = 0.3f),
                            Color.Transparent
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(12.dp)
            ) {
                Text(
                    text = zikrName,
                    fontFamily = AmiriFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF50DBAC),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = englishName,
                    fontSize = 8.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                // Huge Count indicator
                Text(
                    text = "$currentCount",
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    modifier = Modifier.rotate(scaleFactor * 1.5f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "GOAL:",
                        fontSize = 7.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                    Text(
                        text = "$targetCount",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC59B27) // Gold goal
                    )
                }

                Text(
                    text = "TAP WATCH TO COUNT",
                    fontSize = 6.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF50DBAC).copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    }
}

@Composable
fun WatchPrayerFace(
    times: com.example.util.PrayerTimeCalculator.PrayerTimes?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "SALAT TILES",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF96F7D2),
            modifier = Modifier.padding(bottom = 6.dp)
        )

        if (times != null) {
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Next Prayer showcase
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF00523B))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "NEXT: ASR • 03:42 PM",
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF50DBAC)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Compact watch vertical timings
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    WatchPrayerMiniRow("Fajr", times.fajr)
                    WatchPrayerMiniRow("Dhuhr", times.dhuhr)
                    WatchPrayerMiniRow("Asr", times.asr)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    WatchPrayerMiniRow("Maghrib", times.maghrib)
                    WatchPrayerMiniRow("Isha", times.isha)
                }
            }
        } else {
            Text(
                text = "Calculating...",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun WatchPrayerMiniRow(label: String, valStr: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            fontSize = 7.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.4f)
        )
        Text(
            text = valStr,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun WatchNotificationsListFace(
    activeNotice: String?
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.ChatBubble,
            contentDescription = "Alert notifications on watch",
            tint = Color(0xFFC59B27),
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "ALERTS LIST",
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White.copy(alpha = 0.4f)
        )

        Spacer(modifier = Modifier.height(6.dp))

        if (activeNotice != null) {
            Text(
                text = activeNotice,
                fontSize = 9.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                lineHeight = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        } else {
            Text(
                text = "No active reminders or prayer buzzes queued on wrist.",
                fontSize = 8.sp,
                color = Color.White.copy(alpha = 0.5f),
                textAlign = TextAlign.Center,
                lineHeight = 10.sp
            )
        }
    }
}

@Composable
fun WatchAlertScreen(
    message: String,
    onDismiss: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0F0000).copy(alpha = 0.9f)) // Dark reddish alerts background
            .clickable { onDismiss() }
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Color.Red.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Vibration,
                    contentDescription = "Haptic Vibration",
                    tint = Color.Red,
                    modifier = Modifier.size(14.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "WRIST BUZZ",
                fontSize = 8.sp,
                fontWeight = FontWeight.Black,
                color = Color.Red
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = message,
                fontSize = 10.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF50DBAC))
                    .clickable { onDismiss() }
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "DISMISS",
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Black
                )
            }
        }
    }
}
