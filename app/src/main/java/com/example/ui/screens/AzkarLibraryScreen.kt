package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Zikr
import com.example.ui.IslamicViewModel
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.UrduFontFamily

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AzkarLibraryScreen(
    viewModel: IslamicViewModel,
    modifier: Modifier = Modifier
) {
    val allZikrs by viewModel.allZikrs.collectAsStateWithLifecycle()
    val activeZikr by viewModel.selectedZikr.collectAsStateWithLifecycle()

    var isAddingZikr by remember { mutableStateOf(false) }

    // Forms Inputs
    var arabicText by remember { mutableStateOf("") }
    var urduText by remember { mutableStateOf("") }
    var englishText by remember { mutableStateOf("") }
    var targetText by remember { mutableStateOf("33") }
    var categorySelected by remember { mutableStateOf("General") }

    var activeCategoryTab by remember { mutableStateOf("All") }
    val categories = listOf("All", "Popular", "Morning / Evening", "Durood", "General", "Custom")

    val filteredZikrs = remember(allZikrs, activeCategoryTab) {
        if (activeCategoryTab == "All") allZikrs else allZikrs.filter {
            if (activeCategoryTab == "Custom") it.isCustom else it.category.contains(activeCategoryTab, true)
        }
    }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("azkar_library_screen"),
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { isAddingZikr = true },
                icon = { Icon(Icons.Default.Add, "Add Custom Zikr") },
                text = { Text("Add Custom") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Import / Export Simulation Toolbar
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "External Backup Tools",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(
                            onClick = { viewModel.loginSimulator("demo@ faith.org", "Faithful Servant", "Email") }
                        ) {
                            Icon(Icons.Filled.CloudUpload, contentDescription = "Export")
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export JSON")
                        }
                    }
                }
            }

            // Categories Filter row
            Text(
                text = "Filter Categories",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            ScrollableTabRow(
                selectedTabIndex = categories.indexOf(activeCategoryTab).coerceAtLeast(0),
                edgePadding = 0.dp,
                divider = {},
                containerColor = Color.Transparent,
                indicator = {}
            ) {
                categories.forEach { cat ->
                    val isSelected = activeCategoryTab == cat
                    Tab(
                        selected = isSelected,
                        onClick = { activeCategoryTab = cat },
                        text = {
                            Text(
                                text = cat,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        modifier = Modifier
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                else Color.Transparent
                            )
                    )
                }
            }

            // Azkars dynamic results
            if (filteredZikrs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AllInclusive,
                            contentDescription = "Empty Tasbeeh",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "No customized azkars in this category.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredZikrs, key = { it.id }) { zikr ->
                        val isActive = activeZikr?.id == zikr.id
                        
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateItemPlacement()
                                .clickable {
                                    viewModel.selectZikr(zikr)
                                    viewModel.setTab(IslamicViewModel.AppTab.TASBEEH)
                                }
                                .shadow(if (isActive) 3.dp else 1.dp, RoundedCornerShape(12.dp)),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isActive)
                                    MaterialTheme.colorScheme.primaryContainer
                                else
                                    MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(MaterialTheme.colorScheme.secondaryContainer)
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = zikr.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }

                                    if (zikr.isCustom) {
                                        IconButton(
                                            onClick = { viewModel.deleteZikr(zikr) },
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = "Delete Zikr",
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }

                                // Arabic text (Large, centered Amiri font)
                                Text(
                                    text = zikr.arabic,
                                    fontFamily = AmiriFontFamily,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    textAlign = TextAlign.Right,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // Urdu script (Beautiful Nastaliq font decoration)
                                if (zikr.urdu.isNotEmpty()) {
                                    Text(
                                        text = zikr.urdu,
                                        fontFamily = UrduFontFamily,
                                        fontSize = 18.sp,
                                        color = MaterialTheme.colorScheme.secondary,
                                        textAlign = TextAlign.Right,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }

                                // English transliteration description
                                Text(
                                    text = zikr.english,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Target Goal: ${zikr.targetCount}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = if (isActive) "Active Count: ${zikr.currentCount}" else "Tap to use",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Create Custom Zikr Dialogue Modal popups
            if (isAddingZikr) {
                AlertDialog(
                    onDismissRequest = { isAddingZikr = false },
                    title = { Text("Add Custom Azkar / Dua") },
                    text = {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedTextField(
                                value = arabicText,
                                onValueChange = { arabicText = it },
                                label = { Text("Arabic Text (سُبْحَانَ اللَّهِ)") },
                                placeholder = { Text("Enter Arabic Script") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = urduText,
                                onValueChange = { urduText = it },
                                label = { Text("Urdu Translation") },
                                placeholder = { Text("ترجمہ لکھیں") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = englishText,
                                onValueChange = { englishText = it },
                                label = { Text("English Meaning / Transliteration") },
                                placeholder = { Text("Enter English translation") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = targetText,
                                onValueChange = { targetText = it },
                                label = { Text("Target Goal Limit (e.g. 100)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Simple category select options
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("General", "Popular", "Durood").forEach { cat ->
                                    val isSelected = categorySelected == cat
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.surfaceVariant
                                            )
                                            .clickable { categorySelected = cat }
                                            .padding(8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cat,
                                            color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                if (arabicText.trim().isNotEmpty()) {
                                    val targetInt = targetText.toIntOrNull() ?: 100
                                    viewModel.addCustomZikr(
                                        arabic = arabicText,
                                        urdu = urduText,
                                        english = englishText,
                                        target = targetInt,
                                        category = categorySelected
                                    )
                                    // Reset inputs
                                    arabicText = ""
                                    urduText = ""
                                    englishText = ""
                                    targetText = "33"
                                    isAddingZikr = false
                                }
                            }
                        ) {
                            Text("Save")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { isAddingZikr = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}
