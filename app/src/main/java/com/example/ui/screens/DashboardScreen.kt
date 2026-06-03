package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.IslamicViewModel
import com.example.ui.IslamicViewModel.AppTab
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.UrduFontFamily
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: IslamicViewModel,
    modifier: Modifier = Modifier
) {
    val currentZikr by viewModel.selectedZikr.collectAsStateWithLifecycle()
    val allZikrs by viewModel.allZikrs.collectAsStateWithLifecycle()
    val connState by viewModel.bleController.connectionState.collectAsStateWithLifecycle()
    val connDevice by viewModel.bleController.connectedDevice.collectAsStateWithLifecycle()
    val prayerTimes by viewModel.calculatedPrayerTimes.collectAsStateWithLifecycle()
    val latestRead by viewModel.latestBookmark.collectAsStateWithLifecycle()
    val locationName by viewModel.locationName.collectAsStateWithLifecycle()

    val totalTodayCount = remember(allZikrs) {
        allZikrs.sumOf { it.currentCount }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming & Header Banner with Islamic geometry pattern styling
        item {
            HeaderSection(viewModel = viewModel)
        }

        // Firebase Cloud Sync configuration panel
        item {
            CloudSyncCard(viewModel = viewModel)
        }

        // Today's Totals summary card
        item {
            DailyTasbeehSummaryCard(
                totalCount = totalTodayCount,
                activeZikrName = currentZikr?.arabic ?: "SubhanAllah",
                activeZikrCount = currentZikr?.currentCount ?: 0,
                onNavigateToCounter = { viewModel.setTab(AppTab.TASBEEH) }
            )
        }

        // Quick Prayer Times Widget View
        item {
            LocalPrayerWidget(
                times = prayerTimes,
                locationName = locationName,
                onNavigateToPrayers = { viewModel.setTab(AppTab.PRAYER_TIMES) }
            )
        }

        // Connected BLE ring status widget
        item {
            ConnectedDeviceWidget(
                state = connState,
                device = connDevice,
                onClickManage = { viewModel.setTab(AppTab.TASBEEH) }
            )
        }

        // Smartwatch Companion control widget
        item {
            SmartwatchWidget(
                onClickManage = { viewModel.setTab(AppTab.WATCH) }
            )
        }

        // Resume Reading Quran Shortcut Widget
        item {
            ResumeQuranWidget(
                latestRead = latestRead,
                onNavigateToQuran = { viewModel.setTab(AppTab.QURAN) }
            )
        }

        // Feature Grid Options Shortcuts
        item {
            FeatureShortcutsGrid(onNavigate = { viewModel.setTab(it) })
        }
    }
}

@Composable
fun HeaderSection(viewModel: IslamicViewModel) {
    val hDate = viewModel.getHijriDateString()
    val gDate = viewModel.getGregoryDateString()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF00523B)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF00523B), // Primary Container background green
                            Color(0xFF0A261E)  // Deepest dark forest green gradient
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Stars,
                        contentDescription = "Mosque ornament",
                        tint = MaterialTheme.colorScheme.primary, // Luminous mint green
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = "Assalamu Alaikum",
                        color = Color(0xFFE1E3E0), // Precise grey text for contrast
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = hDate,
                    color = MaterialTheme.colorScheme.primary, // #50DBAC Luminous Mint
                    fontSize = 24.sp,
                    fontFamily = AmiriFontFamily,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.fillMaxWidth()
                )
                
                Text(
                    text = gDate,
                    color = Color(0xFF96F7D2), // Minty Sage text
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun DailyTasbeehSummaryCard(
    totalCount: Int,
    activeZikrName: String,
    activeZikrCount: Int,
    onNavigateToCounter: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToCounter() }
            .shadow(2.dp, RoundedCornerShape(16.dp)),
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "TODAY'S TOTAL TASBEEH",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$totalCount clicks",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = activeZikrName,
                        fontFamily = AmiriFontFamily,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "($activeZikrCount)",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AllInclusive,
                    contentDescription = "Active Tasbeh Counter",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun LocalPrayerWidget(
    times: com.example.util.PrayerTimeCalculator.PrayerTimes?,
    locationName: String,
    onNavigateToPrayers: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToPrayers() }
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccessTime,
                        contentDescription = "Prayer Times Icon",
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Prayer Times",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = locationName,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.SemiBold
                )
            }

            if (times != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    PrayerSmallItem("Fajr", times.fajr)
                    PrayerSmallItem("Dhuhr", times.dhuhr)
                    PrayerSmallItem("Asr", times.asr)
                    PrayerSmallItem("Maghrib", times.maghrib)
                    PrayerSmallItem("Isha", times.isha)
                }
            } else {
                Text(
                    text = "Loading prayer times...",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun PrayerSmallItem(name: String, time: String) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = time,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun ConnectedDeviceWidget(
    state: com.example.util.SmartTasbeehBleController.ConnectionState,
    device: com.example.util.SmartTasbeehDevice?,
    onClickManage: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickManage() }
            .shadow(1.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (state == com.example.util.SmartTasbeehBleController.ConnectionState.CONNECTED)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (state == com.example.util.SmartTasbeehBleController.ConnectionState.CONNECTED)
                            Icons.Filled.BluetoothConnected
                        else
                            Icons.Filled.BluetoothSearching,
                        contentDescription = "Bluetooth Status",
                        tint = if (state == com.example.util.SmartTasbeehBleController.ConnectionState.CONNECTED)
                            Color.White
                        else
                            MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = if (state == com.example.util.SmartTasbeehBleController.ConnectionState.CONNECTED)
                            "Smart Ring Connected"
                        else
                            "No Smart Ring Connected",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (state == com.example.util.SmartTasbeehBleController.ConnectionState.CONNECTED)
                            "${device?.name} • Battery ${device?.battery}% • Sync OK"
                        else
                            "Tap to scan and connect smart tasbeeh ring",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Manage Ring",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun ResumeQuranWidget(
    latestRead: com.example.data.model.QuranBookmark?,
    onNavigateToQuran: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onNavigateToQuran() }
            .shadow(2.dp, RoundedCornerShape(16.dp)),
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Book,
                        contentDescription = "Book icon",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "LAST READ PROGRESS",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Text(
                    text = latestRead?.surahName ?: "Surah Al-Fatihah",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Surah ${latestRead?.surahNumber ?: 1} • Ayah ${latestRead?.ayahNumber ?: 1}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Button(
                onClick = onNavigateToQuran,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Text("Resume", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
fun FeatureShortcutsGrid(onNavigate: (AppTab) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Ecosystem Quick Features",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShortcutItem(
                name = "Manual Tasbih",
                desc = "Tap counter",
                icon = Icons.Outlined.Fingerprint,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(AppTab.TASBEEH) }
            )
            ShortcutItem(
                name = "Live Compass",
                desc = "Qibla angle",
                icon = Icons.Outlined.CompassCalibration,
                color = MaterialTheme.colorScheme.tertiary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(AppTab.COMPASS) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ShortcutItem(
                name = "Azkar Vault",
                desc = "Morning/Evening",
                icon = Icons.Outlined.ListAlt,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(AppTab.LIBRARY) }
            )
            ShortcutItem(
                name = "Zikr Stats",
                desc = "Full analytics",
                icon = Icons.Outlined.BarChart,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
                onClick = { onNavigate(AppTab.ANALYTICS) }
            )
        }
    }
}

@Composable
fun ShortcutItem(
    name: String,
    desc: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable { onClick() }
            .shadow(1.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = name,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun SmartwatchWidget(
    onClickManage: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClickManage() }
            .shadow(1.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Watch,
                        contentDescription = "Smartwatch Companion",
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column {
                    Text(
                        text = "Smartwatch Companion",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Wear OS • watchOS Sync Active (Live Simulator)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Manage Watch Companion",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CloudSyncCard(
    viewModel: IslamicViewModel,
    modifier: Modifier = Modifier
) {
    val userAccount by viewModel.userAccount.collectAsStateWithLifecycle()
    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }
    var isSigningIn by remember { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(2.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CloudQueue,
                    contentDescription = "Cloud Icon",
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Firebase Cloud Sync",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.weight(1f))
                val isOnline = viewModel.firestoreSyncManager.isCloudAvailable()
                Badge(
                    containerColor = if (isOnline) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                ) {
                    Text(
                        text = if (isOnline) "Firestore Active" else "Offline Sandbox",
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOnline) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer
                    )
                }
            }

            if (!userAccount.isLoggedIn) {
                // Intro text
                Text(
                    text = "Secure your tasbeeh counts, history, and preferences across all devices in real-time.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (isSigningIn) {
                    // Sign-in Form
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text("Display Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cloud_name_input"),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Email Address") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("cloud_email_input"),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { isSigningIn = false },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                if (emailInput.isNotEmpty() && nameInput.isNotEmpty()) {
                                    viewModel.loginSimulator(emailInput, nameInput, "Email Link")
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cloud_login_button"),
                            enabled = emailInput.isNotEmpty() && nameInput.isNotEmpty()
                        ) {
                            Text("Connect")
                        }
                    }
                } else {
                    // Action triggers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.loginSimulator("anonymous_device@tasbeeh.com", "Guest Pilgrim", "Anonymous Device")
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cloud_anon_button")
                        ) {
                            Icon(Icons.Default.Devices, contentDescription = "Device Sync")
                            Spacer(Modifier.width(4.dp))
                            Text("Sync Anon", fontSize = 11.sp, maxLines = 1)
                        }

                        Button(
                            onClick = { isSigningIn = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Login, contentDescription = "Email Sync")
                            Spacer(Modifier.width(4.dp))
                            Text("Sync Email", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            } else {
                // User is connected to cloud sync
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Connected as: ${userAccount.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Cloud Account: ${userAccount.email}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { viewModel.triggerBackup() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cloud_backup_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Icon(Icons.Default.CloudUpload, contentDescription = "Backup icon")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Backup", fontSize = 12.sp)
                        }

                        OutlinedButton(
                            onClick = { viewModel.triggerRestore() },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("cloud_restore_button")
                        ) {
                            Icon(Icons.Default.CloudDownload, contentDescription = "Restore icon")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Restore", fontSize = 12.sp)
                        }
                    }

                    TextButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier
                            .align(Alignment.End)
                            .testTag("cloud_logout_button")
                    ) {
                        Text("Disconnect Account & Sign Out", color = MaterialTheme.colorScheme.error, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}
