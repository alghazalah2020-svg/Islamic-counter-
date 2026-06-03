package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.IslamicViewModel
import com.example.util.PrayerTimeCalculator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerTimesScreen(
    viewModel: IslamicViewModel,
    modifier: Modifier = Modifier
) {
    val times by viewModel.calculatedPrayerTimes.collectAsStateWithLifecycle()
    val method by viewModel.calcMethod.collectAsStateWithLifecycle()
    val asrJuristic by viewModel.asrJuristic.collectAsStateWithLifecycle()
    val notifications by viewModel.prayerNotifications.collectAsStateWithLifecycle()
    val coordsName by viewModel.locationName.collectAsStateWithLifecycle()
    val latitude by viewModel.latitude.collectAsStateWithLifecycle()
    val longitude by viewModel.longitude.collectAsStateWithLifecycle()

    var isMethodExpanded by remember { mutableStateOf(false) }
    var isJuristicExpanded by remember { mutableStateOf(false) }
    var isConfiguringCoords by remember { mutableStateOf(false) }

    // Coordinates fields
    var customLatText by remember { mutableStateOf(latitude.toString()) }
    var customLonText by remember { mutableStateOf(longitude.toString()) }
    var customLocNameText by remember { mutableStateOf(coordsName) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("prayer_times_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // GPS / Coordinates selector Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.LocationOn, "Coords", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Text(text = coordsName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Lat: ${String.format("%.4f", latitude)} | Lon: ${String.format("%.4f", longitude)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    FilledTonalButton(
                        onClick = { isConfiguringCoords = true },
                        colors = ButtonDefaults.filledTonalButtonColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f))
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Location", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Set Location", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        // Daily Calculation times list
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(16.dp)),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "TODAY'S TIMETABLE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (times != null) {
                        PrayerTimeRow("Fajr", times!!.fajr, notifications["Fajr"] ?: true, onToggle = { viewModel.togglePrayerNotification("Fajr") })
                        PrayerTimeRow("Sunrise", times!!.sunrise, false, isDecoration = true)
                        PrayerTimeRow("Dhuhr", times!!.dhuhr, notifications["Dhuhr"] ?: true, onToggle = { viewModel.togglePrayerNotification("Dhuhr") })
                        PrayerTimeRow("Asr", times!!.asr, notifications["Asr"] ?: true, onToggle = { viewModel.togglePrayerNotification("Asr") })
                        PrayerTimeRow("Maghrib", times!!.maghrib, notifications["Maghrib"] ?: true, onToggle = { viewModel.togglePrayerNotification("Maghrib") })
                        PrayerTimeRow("Isha", times!!.isha, notifications["Isha"] ?: true, onToggle = { viewModel.togglePrayerNotification("Isha") })
                    } else {
                        Text(
                            text = "Computing solar times...",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Calculations configurations options selectors
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(1.dp, RoundedCornerShape(12.dp)),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text(
                        text = "CALCULATION CONFIGURATIONS",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    // Method Configuration Selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isMethodExpanded = true }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Calculation Method", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            Text(text = when(method) {
                                PrayerTimeCalculator.CalculationMethod.MWL -> "Muslim World League (Fajr 18 / Isha 17)"
                                PrayerTimeCalculator.CalculationMethod.ISNA -> "ISNA (Fajr 15 / Isha 15)"
                                PrayerTimeCalculator.CalculationMethod.EGYPT -> "Egypt Authority (Fajr 19.5 / Isha 17.5)"
                                PrayerTimeCalculator.CalculationMethod.KARACHI -> "Karachi Univ (Fajr 18 / Isha 18)"
                                PrayerTimeCalculator.CalculationMethod.UMM_AL_QURA -> "Umm al-Qura, Makkah"
                            }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ArrowDropDown, "Select Method")
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                    // Asr shadow rule selector
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { isJuristicExpanded = true }
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Asr Juristic Method", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold)
                            Text(text = when(asrJuristic) {
                                PrayerTimeCalculator.AsrJuristic.HANAFI -> "Hanafi (Double Shadow rule)"
                                PrayerTimeCalculator.AsrJuristic.SHAFI_MALIKI_HANBALI -> "Standard / Shafi'i, Maliki, Hanbali (Single Shadow)"
                            }, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.Default.ArrowDropDown, "Select Juristic")
                    }
                }
            }
        }

        // Method Selector Dialog
        item {
            if (isMethodExpanded) {
                AlertDialog(
                    onDismissRequest = { isMethodExpanded = false },
                    title = { Text("Select Calculation System") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrayerTimeCalculator.CalculationMethod.values().forEach { m ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.setCalcMethod(m)
                                            isMethodExpanded = false
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (m == method)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Text(
                                        text = m.name + " (" + when(m) {
                                            PrayerTimeCalculator.CalculationMethod.MWL -> "Muslim World League"
                                            PrayerTimeCalculator.CalculationMethod.ISNA -> "North America ISNA"
                                            PrayerTimeCalculator.CalculationMethod.EGYPT -> "Egyptian Authority"
                                            PrayerTimeCalculator.CalculationMethod.KARACHI -> "Karachi (University of Islamic Sciences)"
                                            PrayerTimeCalculator.CalculationMethod.UMM_AL_QURA -> "Umm al-Qura, Makkah"
                                        } + ")",
                                        modifier = Modifier.padding(14.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (m == method) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { isMethodExpanded = false }) { Text("Cancel") }
                    }
                )
            }
        }

        // Asr School Selector Dialog
        item {
            if (isJuristicExpanded) {
                AlertDialog(
                    onDismissRequest = { isJuristicExpanded = false },
                    title = { Text("Select Asr Jurisprudence Rule") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PrayerTimeCalculator.AsrJuristic.values().forEach { school ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.setAsrJuristic(school)
                                            isJuristicExpanded = false
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (school == asrJuristic)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Text(
                                        text = when(school) {
                                            PrayerTimeCalculator.AsrJuristic.HANAFI -> "Hanafi (Shadow ratio factor = 2)"
                                            PrayerTimeCalculator.AsrJuristic.SHAFI_MALIKI_HANBALI -> "Shafi'i, Maliki, Hanbali (Shadow ratio factor = 1)"
                                        },
                                        modifier = Modifier.padding(14.dp),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (school == asrJuristic) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { isJuristicExpanded = false }) { Text("Cancel") }
                    }
                )
            }
        }

        // Coordinates Edit Dialog Modal
        item {
            if (isConfiguringCoords) {
                AlertDialog(
                    onDismissRequest = { isConfiguringCoords = false },
                    title = { Text("Set Custom Geographical Coords") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Text(
                                text = "Choose preset or enter custom latitude & longitude values:",
                                style = MaterialTheme.typography.bodySmall
                            )

                            // Quick Presets
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                PresetBtn("Makkah", 21.4225, 39.8262, "Makkah, KSA") { lat, lon, name ->
                                    customLatText = lat.toString()
                                    customLonText = lon.toString()
                                    customLocNameText = name
                                }
                                PresetBtn("Karachi", 24.8607, 67.0011, "Karachi, Pakistan") { lat, lon, name ->
                                    customLatText = lat.toString()
                                    customLonText = lon.toString()
                                    customLocNameText = name
                                }
                                PresetBtn("London", 51.5074, -0.1278, "London, UK") { lat, lon, name ->
                                    customLatText = lat.toString()
                                    customLonText = lon.toString()
                                    customLocNameText = name
                                }
                            }

                            OutlinedTextField(
                                value = customLocNameText,
                                onValueChange = { customLocNameText = it },
                                label = { Text("Location Name") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = customLatText,
                                onValueChange = { customLatText = it },
                                label = { Text("Latitude") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = customLonText,
                                onValueChange = { customLonText = it },
                                label = { Text("Longitude") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                val latDouble = customLatText.toDoubleOrNull() ?: 21.4225
                                val lonDouble = customLonText.toDoubleOrNull() ?: 39.8123
                                viewModel.setLocation(latDouble, lonDouble, customLocNameText)
                                isConfiguringCoords = false
                            }
                        ) {
                            Text("Update Location")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { isConfiguringCoords = false }) { Text("Cancel") }
                    }
                )
            }
        }
    }
}

@Composable
fun RowScope.PresetBtn(
    label: String,
    lat: Double,
    lon: Double,
    name: String,
    onSelect: (Double, Double, String) -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
            .clickable { onSelect(lat, lon, name) }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

@Composable
fun PrayerTimeRow(
    name: String,
    time: String,
    notificationEnabled: Boolean,
    isDecoration: Boolean = false,
    onToggle: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Icon(
                imageVector = when(name) {
                    "Fajr" -> Icons.Outlined.Brightness3
                    "Sunrise" -> Icons.Outlined.LightMode
                    "Dhuhr" -> Icons.Outlined.WbSunny
                    "Asr" -> Icons.Outlined.WbCloudy
                    "Maghrib" -> Icons.Outlined.NightsStay
                    else -> Icons.Outlined.Bedtime
                },
                contentDescription = name,
                tint = if (isDecoration) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )

            Text(
                text = name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = time,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Black,
                color = if (isDecoration) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
            )

            if (!isDecoration && onToggle != null) {
                IconButton(onClick = onToggle) {
                    Icon(
                        imageVector = if (notificationEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                        contentDescription = "Toggle Notification Alarms",
                        tint = if (notificationEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            } else if (isDecoration) {
                Spacer(modifier = Modifier.width(48.dp)) // Maintain horizontal alignment balance
            }
        }
    }
}
