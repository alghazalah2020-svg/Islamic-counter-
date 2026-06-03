package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import android.util.Log
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Zikr
import com.example.ui.IslamicViewModel
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.UrduFontFamily
import com.example.util.SmartTasbeehDevice
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasbeehScreen(
    viewModel: IslamicViewModel,
    modifier: Modifier = Modifier
) {
    val currentZikr by viewModel.selectedZikr.collectAsStateWithLifecycle()
    val allZikrs by viewModel.allZikrs.collectAsStateWithLifecycle()
    val connState by viewModel.bleController.connectionState.collectAsStateWithLifecycle()
    val connDevice by viewModel.bleController.connectedDevice.collectAsStateWithLifecycle()
    val scannedDevices by viewModel.bleController.scannedDevices.collectAsStateWithLifecycle()

    val scope = rememberCoroutineScope()
    var isHistoryPickerExpanded by remember { mutableStateOf(false) }
    var isBlePanelExpanded by remember { mutableStateOf(false) }
    var deviceSearchQuery by remember { mutableStateOf("") }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("tasbeeh_screen"),
        contentPadding = PaddingValues(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Active Zikr Selector Block
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "ACTIVE TASBEEH",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isHistoryPickerExpanded = true }
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = currentZikr?.arabic ?: "Select Tasbeeh",
                                fontFamily = AmiriFontFamily,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = currentZikr?.english ?: "Tap to choose from collection",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Select Zikr",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (isHistoryPickerExpanded) {
                        AlertDialog(
                            onDismissRequest = { isHistoryPickerExpanded = false },
                            title = { Text("Select Tasbeeh / Azkar") },
                            text = {
                                Box(modifier = Modifier.heightIn(max = 300.dp)) {
                                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        items(allZikrs) { z ->
                                            Card(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        viewModel.selectZikr(z)
                                                        isHistoryPickerExpanded = false
                                                    },
                                                colors = CardDefaults.cardColors(
                                                    containerColor = if (currentZikr?.id == z.id)
                                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                                    else
                                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                                )
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(12.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = z.arabic,
                                                            fontFamily = AmiriFontFamily,
                                                            fontSize = 18.sp,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = z.english,
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    Text(
                                                        text = "Target: ${z.targetCount}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.primary,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = { isHistoryPickerExpanded = false }) {
                                    Text("Dismiss")
                                }
                            }
                        )
                    }
                }
            }
        }

        // Tactile Round Counter Block
        item {
            Box(
                modifier = Modifier
                    .padding(vertical = 12.dp)
                    .size(280.dp)
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                // Background decorative glowing circles
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                    Color.Transparent
                                )
                            )
                        )
                )

                // The Big Counting physical button style
                ClickableRoundRingButton(
                    count = currentZikr?.currentCount ?: 0,
                    target = currentZikr?.targetCount ?: 100,
                    onTap = { viewModel.incrementCount() }
                )
            }
        }

        // Action Toolbar (Undo, Reset, BLE settings)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Reset Button
                ButtonColumn(
                    icon = Icons.Outlined.RestartAlt,
                    label = "Reset",
                    onClick = { viewModel.resetCount() }
                )

                // Bluetooth Manage ring button
                ButtonColumn(
                    icon = if (connState == com.example.util.SmartTasbeehBleController.ConnectionState.CONNECTED)
                        Icons.Filled.BluetoothConnected
                    else
                        Icons.Outlined.Bluetooth,
                    label = "Smart Ring",
                    tint = if (connState == com.example.util.SmartTasbeehBleController.ConnectionState.CONNECTED)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.onSurface,
                    onClick = { isBlePanelExpanded = true }
                )

                // Undo Button
                ButtonColumn(
                    icon = Icons.Outlined.Undo,
                    label = "Undo",
                    onClick = { viewModel.undoCount() }
                )
            }
        }

        // Bluetooth control panel modal/sheet
        item {
            if (isBlePanelExpanded) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Tasbeeh Ring Bluetooth Scanner",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { isBlePanelExpanded = false }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Close Scanner")
                            }
                        }

                        // Scanning loading indicators
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalButton(
                                onClick = { viewModel.bleController.startScanning() },
                                colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Scan icon")
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Scan Nearby Device")
                            }

                            if (connState == com.example.util.SmartTasbeehBleController.ConnectionState.SCANNING) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                Text("Searching...", style = MaterialTheme.typography.bodySmall)
                            }
                        }

                        // Currently connected device highlight
                        if (connState == com.example.util.SmartTasbeehBleController.ConnectionState.CONNECTED && connDevice != null) {
                            ListItem(
                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                headlineContent = { Text(connDevice!!.name, fontWeight = FontWeight.Bold) },
                                supportingContent = { Text("MAC Address: ${connDevice!!.address} • Battery: ${connDevice!!.battery}%") },
                                leadingContent = { Icon(Icons.Default.Tv, contentDescription = "Active Ring Connected", tint = MaterialTheme.colorScheme.primary) },
                                trailingContent = {
                                    IconButton(onClick = { viewModel.bleController.disconnectDevice() }) {
                                        Icon(Icons.Default.UsbOff, contentDescription = "Disconnect")
                                    }
                                }
                            )

                            // Simulator hardware remote click action button container
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.12f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, MaterialTheme.colorScheme.tertiary, RoundedCornerShape(12.dp))
                            ) {
                                Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = "Virtual Ring Click Simulator",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                    Text(
                                        text = "Tests dynamic click signals (since physical rings aren't attached inside emulator)",
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(bottom = 8.dp),
                                        textAlign = TextAlign.Center
                                    )
                                    Button(
                                        onClick = { viewModel.bleController.simulateRingCountIncrement() },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
                                    ) {
                                        Icon(Icons.Default.Tv, contentDescription = "Simulate click")
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Tap Virtual Ring Button", color = Color.Black)
                                    }
                                }
                            }
                        }

                        // Scanned Devices List & Filter
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Scanned Devices:", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            if (scannedDevices.isNotEmpty()) {
                                Text(
                                    text = "${scannedDevices.size} found",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        // Search Input
                        OutlinedTextField(
                            value = deviceSearchQuery,
                            onValueChange = { deviceSearchQuery = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("device_search_input"),
                            placeholder = { Text("Search by name or brand (e.g., Bstwsh)...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search ring icon") },
                            trailingIcon = {
                                if (deviceSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { deviceSearchQuery = "" }) {
                                        Icon(Icons.Default.Clear, contentDescription = "Clear search query")
                                    }
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                            )
                        )

                        val filteredDevices = remember(scannedDevices, deviceSearchQuery) {
                            scannedDevices.filter {
                                it.name.contains(deviceSearchQuery, ignoreCase = true) ||
                                        it.brand.contains(deviceSearchQuery, ignoreCase = true) ||
                                        it.address.contains(deviceSearchQuery, ignoreCase = true)
                            }
                        }

                        if (scannedDevices.isEmpty()) {
                            Text("No devices scanned yet. Click 'Scan Nearby Device' to begin.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else if (filteredDevices.isEmpty()) {
                            Text("No devices match your search query.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            Box(modifier = Modifier.heightIn(max = 180.dp)) {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    items(filteredDevices) { d ->
                                        ListItem(
                                            modifier = Modifier.clickable { viewModel.bleController.connectDevice(d) },
                                            headlineContent = {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                    Text(d.name)
                                                    if (d.brand.equals("Bstwsh", ignoreCase = true)) {
                                                        Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                                                            Text("BW01 Supported", color = MaterialTheme.colorScheme.onPrimaryContainer, fontSize = 8.sp, modifier = Modifier.padding(2.dp))
                                                        }
                                                    }
                                                }
                                            },
                                            supportingContent = { Text("${d.brand} • ${d.address}") },
                                            leadingContent = { Icon(Icons.Default.Bluetooth, contentDescription = "Scanned Ring Bluetooth", tint = MaterialTheme.colorScheme.secondary) },
                                            trailingContent = {
                                                if (connState == com.example.util.SmartTasbeehBleController.ConnectionState.CONNECTING) {
                                                    CircularProgressIndicator(modifier = Modifier.size(16.dp))
                                                } else {
                                                    Text("Pair", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ClickableRoundRingButton(
    count: Int,
    target: Int,
    onTap: () -> Unit
) {
    val view = LocalView.current
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "click_scale"
    )

    Card(
        modifier = Modifier
            .size(240.dp)
            .scale(scale)
            .clickable {
                isPressed = true
                
                // Trigger precise haptic feedback mimicking physical beads
                try {
                    val nextCount = count + 1
                    if (nextCount > 0 && (nextCount == target || nextCount % 33 == 0 || nextCount % 100 == 0)) {
                        // Stronger rewarding tactile milestone feedback when completing a round or reaching a standard interval
                        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O_MR1) {
                            view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                        } else {
                            view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        }
                    } else {
                        // Standard snappy micro-bead click feedback ticks
                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                    }
                } catch (e: Exception) {
                    Log.e("TasbeehHaptic", "Haptic feedback error: ${e.message}")
                }

                onTap()
                isPressed = false
            }
            .shadow(12.dp, CircleShape),
        shape = CircleShape,
        border = BorderStroke(4.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.surface,
                            MaterialTheme.colorScheme.surfaceVariant
                        )
                    )
                )
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "$count",
                style = MaterialTheme.typography.displayLarge.copy(fontSize = 64.sp),
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "of $target",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = "Tap Button",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
fun ButtonColumn(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint)
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = tint
        )
    }
}
