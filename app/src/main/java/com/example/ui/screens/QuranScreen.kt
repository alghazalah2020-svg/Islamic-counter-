package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.IslamicViewModel
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.UrduFontFamily
import com.example.util.QuranData
import com.example.util.SurahMetadata

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuranScreen(
    viewModel: IslamicViewModel,
    modifier: Modifier = Modifier
) {
    val selectedSurah by viewModel.selectedSurah.collectAsStateWithLifecycle()
    val ayahs by viewModel.currentAyahs.collectAsStateWithLifecycle()
    val bookmarks by viewModel.quranBookmarks.collectAsStateWithLifecycle()
    val query by viewModel.quranSearchQuery.collectAsStateWithLifecycle()

    // Audio states
    val isPlaying by viewModel.isAudioPlaying.collectAsStateWithLifecycle()
    val audioProgress by viewModel.audioProgress.collectAsStateWithLifecycle()
    val reciter by viewModel.currentReciter.collectAsStateWithLifecycle()
    val activeAyahNum by viewModel.activeAyahAudioNumber.collectAsStateWithLifecycle()

    var isSurahPickerExpanded by remember { mutableStateOf(false) }
    var isReciterPickerExpanded by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .testTag("quran_screen"),
        bottomBar = {
            // Persistent Floating Recitation Audio Player
            AudioPlayerControlPanel(
                isPlaying = isPlaying,
                progress = audioProgress,
                reciter = reciter,
                activeAyah = activeAyahNum,
                onTogglePlay = { viewModel.toggleAudioPlayback() },
                onSkipPrev = { viewModel.skipPrevAudio() },
                onSkipNext = { viewModel.skipNextAudio() },
                onChooseReciter = { isReciterPickerExpanded = true }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Surah Dropdown Navigator row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .clickable { isSurahPickerExpanded = true }
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.MenuBook, "Surahs", tint = MaterialTheme.colorScheme.primary)
                    Column {
                        Text(
                            text = "${selectedSurah.number}. ${selectedSurah.name}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedSurah.type} • ${selectedSurah.totalAyahs} Ayahs",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Icon(Icons.Default.ArrowDropDown, "Select Surah", tint = MaterialTheme.colorScheme.primary)
                }

                // Calligraphic Arabic title representation
                Text(
                    text = selectedSurah.arabicName,
                    fontFamily = AmiriFontFamily,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Search Filter input across verses text
            OutlinedTextField(
                value = query,
                onValueChange = { viewModel.setQuranQuery(it) },
                placeholder = { Text("Search English/Urdu translations...") },
                leadingIcon = { Icon(Icons.Default.Search, "Search Icon") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setQuranQuery("") }) {
                            Icon(Icons.Default.Clear, "Clear")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary
                )
            )

            // Ayahs list feed
            if (ayahs.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No verses matched your search query", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 12.dp)
                ) {
                    items(ayahs, key = { "${it.surahNumber}_${it.ayahNumber}" }) { ayah ->
                        val isBookmarked = bookmarks.any { it.surahNumber == ayah.surahNumber && it.ayahNumber == ayah.ayahNumber && it.id != 9999 }
                        val isPlayingAudioCurrentLine = isPlaying && activeAyahNum == ayah.ayahNumber

                        AyahCard(
                            ayah = ayah,
                            surahName = selectedSurah.name,
                            surahNameUrdu = selectedSurah.urduName,
                            isBookmarked = isBookmarked,
                            isPlayingNow = isPlayingAudioCurrentLine,
                            onToggleBookmark = {
                                viewModel.toggleBookmark(
                                    surahNum = ayah.surahNumber,
                                    surahName = selectedSurah.name,
                                    surahNameUrdu = selectedSurah.urduName,
                                    ayahNum = ayah.ayahNumber
                                )
                            }
                        )
                    }
                }
            }
        }

        // Surah Selection List Modal
        if (isSurahPickerExpanded) {
            AlertDialog(
                onDismissRequest = { isSurahPickerExpanded = false },
                title = { Text("Select Surah") },
                text = {
                    Box(modifier = Modifier.heightIn(max = 400.dp)) {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(QuranData.surahList) { s ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            viewModel.selectSurah(s)
                                            isSurahPickerExpanded = false
                                        },
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selectedSurah.number == s.number)
                                            MaterialTheme.colorScheme.primaryContainer
                                        else
                                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${s.number}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                            }

                                            Column {
                                                Text(s.name, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = "${s.type} • ${s.totalAyahs} Ayahs",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }

                                        Text(
                                            text = s.arabicName,
                                            fontFamily = AmiriFontFamily,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { isSurahPickerExpanded = false }) { Text("Dismiss") }
                }
            )
        }

        // Reciters Selection List Modal
        if (isReciterPickerExpanded) {
            AlertDialog(
                onDismissRequest = { isReciterPickerExpanded = false },
                title = { Text("Select Reciter") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(
                            "Sheikh Mishary Al-Afasy",
                            "Sheikh Abdul Rahman Al-Sudais",
                            "Sheikh Saad Al-Ghamdi"
                        ).forEach { rec ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        viewModel.selectReciter(rec)
                                        isReciterPickerExpanded = false
                                    },
                                colors = CardDefaults.cardColors(
                                    containerColor = if (rec == reciter)
                                        MaterialTheme.colorScheme.primaryContainer
                                    else
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                )
                            ) {
                                Text(
                                    text = rec,
                                    modifier = Modifier.padding(14.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (rec == reciter) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { isReciterPickerExpanded = false }) { Text("Dismiss") }
                }
            )
        }
    }
}

@Composable
fun AyahCard(
    ayah: com.example.util.Ayah,
    surahName: String,
    surahNameUrdu: String,
    isBookmarked: Boolean,
    isPlayingNow: Boolean,
    onToggleBookmark: () -> Unit
) {
    var isTafsirExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(if (isPlayingNow) 3.dp else 1.dp, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isPlayingNow)
                MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)
            else
                MaterialTheme.colorScheme.surface
        ),
        border = if (isPlayingNow) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Verse Header bar: Number, Bookmark & Tafsir toggler
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Verse ${ayah.ayahNumber}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Tafsir toggle btn
                    IconButton(onClick = { isTafsirExpanded = !isTafsirExpanded }) {
                        Icon(
                            imageVector = if (isTafsirExpanded) Icons.Filled.Info else Icons.Outlined.Info,
                            contentDescription = "Tafsir Info",
                            tint = if (isTafsirExpanded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    // Bookmark toggle btn
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = "Bookmark Verse",
                            tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // Arabic text (Large, Centered Amiri font)
            Text(
                text = ayah.text,
                fontFamily = AmiriFontFamily,
                fontSize = 24.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )

            // Urdu Translation (Right aligned Urdu font script)
            Text(
                text = ayah.translationUrdu,
                fontFamily = UrduFontFamily,
                fontSize = 18.sp,
                lineHeight = 30.sp,
                color = MaterialTheme.colorScheme.secondary,
                textAlign = TextAlign.Right,
                modifier = Modifier.fillMaxWidth()
            )

            // English Translation (Left aligned English font)
            Text(
                text = ayah.translationEnglish,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Expandable Tafsir box
            AnimatedVisibility(
                visible = isTafsirExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.08f)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(Icons.Filled.MenuBook, "Tafsir Book icon", tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Tafsir Commentary",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }
                        Text(
                            text = ayah.tafsir,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AudioPlayerControlPanel(
    isPlaying: Boolean,
    progress: Float,
    reciter: String,
    activeAyah: Int,
    onTogglePlay: () -> Unit,
    onSkipPrev: () -> Unit,
    onSkipNext: () -> Unit,
    onChooseReciter: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .shadow(4.dp, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Ticker seek slider representing ayah listening ticks
            LinearProgressIndicator(
                progress = progress,
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Info block
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.clickable { onChooseReciter() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = reciter,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Icon(Icons.Default.ArrowDropDown, "Select Reciter dropdown", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    }
                    Text(
                        text = "Reciting Verse $activeAyah",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Playback button tools
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onSkipPrev) {
                        Icon(Icons.Filled.SkipPrevious, "Previous Verse")
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .clickable { onTogglePlay() },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Play / Pause recitation",
                            tint = Color.White
                        )
                    }

                    IconButton(onClick = onSkipNext) {
                        Icon(Icons.Filled.SkipNext, "Next Verse")
                    }
                }
            }
        }
    }
}
