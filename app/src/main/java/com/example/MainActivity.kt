package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.AppDatabase
import com.example.data.repository.IslamicRepository
import com.example.ui.IslamicViewModel
import com.example.ui.IslamicViewModel.AppTab
import com.example.ui.screens.*
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Room database lazy initializations
        val database = AppDatabase.getDatabase(applicationContext, lifecycleScope)
        val repository = IslamicRepository(database.islamicDao())

        // ViewModel Provider
        val viewModel = ViewModelProvider(
            this,
            IslamicViewModel.Factory(repository, applicationContext)
        )[IslamicViewModel::class.java]

        setContent {
            var darkThemeMode by remember { mutableStateOf(true) }

            MyApplicationTheme(darkTheme = darkThemeMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScaffold(
                        viewModel = viewModel,
                        darkThemeActive = darkThemeMode,
                        onThemeToggle = { darkThemeMode = !darkThemeMode }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    viewModel: IslamicViewModel,
    darkThemeActive: Boolean,
    onThemeToggle: () -> Unit
) {
    val activeTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val motivationMsg by viewModel.motivationalNotification.collectAsStateWithLifecycle()
    val bannerAlertMsg by viewModel.bannerAlert.collectAsStateWithLifecycle()
    val userProfile by viewModel.userAccount.collectAsStateWithLifecycle()

    var isAccountDialogShowing by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var nameInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.BrightnessAuto,
                            contentDescription = "Logo Star icon",
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Text(
                            text = "Smart Tasbeeh",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp
                        )
                    }
                },
                actions = {
                    // Smartwatch companion quick toggle button
                    IconButton(onClick = { viewModel.setTab(AppTab.WATCH) }) {
                        Icon(
                            imageVector = if (activeTab == AppTab.WATCH) Icons.Filled.Watch else Icons.Outlined.Watch,
                            contentDescription = "Smartwatch Companion",
                            tint = if (activeTab == AppTab.WATCH) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }

                    // Dark theme toggler
                    IconButton(onClick = onThemeToggle) {
                        Icon(
                            imageVector = if (darkThemeActive) Icons.Default.LightMode else Icons.Default.DarkMode,
                            contentDescription = "Toggle night theme mode"
                        )
                    }

                    // Account sync login status icon
                    IconButton(onClick = { isAccountDialogShowing = true }) {
                        Icon(
                            imageVector = if (userProfile.isLoggedIn) Icons.Filled.CloudDone else Icons.Default.AccountCircle,
                            contentDescription = "Account Sync Cloud",
                            tint = if (userProfile.isLoggedIn) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceColorAtElevation(2.dp)
                )
            )
        },
        bottomBar = {
            val navItemColors = NavigationBarItemDefaults.colors(
                selectedIconColor = MaterialTheme.colorScheme.primary,
                unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                selectedTextColor = MaterialTheme.colorScheme.primary,
                unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f)
            )

            // M3 Navigation Bar supporting custom notch/navigation inset paddings
            NavigationBar(
                modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                containerColor = MaterialTheme.colorScheme.background,
                tonalElevation = 0.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == AppTab.DASHBOARD,
                    onClick = { viewModel.setTab(AppTab.DASHBOARD) },
                    icon = { Icon(Icons.Outlined.Dashboard, "Dashboard Tab") },
                    label = { Text("Hub") },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = activeTab == AppTab.TASBEEH,
                    onClick = { viewModel.setTab(AppTab.TASBEEH) },
                    icon = { Icon(Icons.Outlined.Fingerprint, "Tasbeeh Clicker") },
                    label = { Text("Tasbih") },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = activeTab == AppTab.LIBRARY,
                    onClick = { viewModel.setTab(AppTab.LIBRARY) },
                    icon = { Icon(Icons.Outlined.FilterVintage, "Library Custom Azkar") },
                    label = { Text("Azkar") },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = activeTab == AppTab.PRAYER_TIMES,
                    onClick = { viewModel.setTab(AppTab.PRAYER_TIMES) },
                    icon = { Icon(Icons.Outlined.AccessTime, "Prayer Timetables Tab") },
                    label = { Text("Salat") },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = activeTab == AppTab.QURAN,
                    onClick = { viewModel.setTab(AppTab.QURAN) },
                    icon = { Icon(Icons.Outlined.Book, "Full Quran Reader Tab") },
                    label = { Text("Quran") },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = activeTab == AppTab.COMPASS,
                    onClick = { viewModel.setTab(AppTab.COMPASS) },
                    icon = { Icon(Icons.Outlined.CompassCalibration, "Qibla Direction Compass Tab") },
                    label = { Text("Qibla") },
                    colors = navItemColors
                )

                NavigationBarItem(
                    selected = activeTab == AppTab.ANALYTICS,
                    onClick = { viewModel.setTab(AppTab.ANALYTICS) },
                    icon = { Icon(Icons.Outlined.Analytics, "Zikr Stats Analytics Tab") },
                    label = { Text("Stats") },
                    colors = navItemColors
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Screen contents renderer utilizing animated transitions
            AnimatedContent(
                targetState = activeTab,
                transitionSpec = {
                    (fadeIn() + slideInVertically { it / 6 }) togetherWith (fadeOut() + slideOutVertically { -it / 6 })
                },
                label = "screentab_state"
            ) { tab ->
                when (tab) {
                    AppTab.DASHBOARD -> DashboardScreen(viewModel = viewModel)
                    AppTab.TASBEEH -> TasbeehScreen(viewModel = viewModel)
                    AppTab.LIBRARY -> AzkarLibraryScreen(viewModel = viewModel)
                    AppTab.PRAYER_TIMES -> PrayerTimesScreen(viewModel = viewModel)
                    AppTab.QURAN -> QuranScreen(viewModel = viewModel)
                    AppTab.COMPASS -> CompassScreen(viewModel = viewModel)
                    AppTab.ANALYTICS -> AnalyticsScreen(viewModel = viewModel)
                    AppTab.WATCH -> SmartwatchCompanionScreen(viewModel = viewModel)
                }
            }

            // High priority floating completion banner alerts
            if (bannerAlertMsg != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .align(Alignment.TopCenter)
                        .shadow(8.dp, RoundedCornerShape(12.dp))
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success tick",
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = bannerAlertMsg!!,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Low priority motivational notifications (Hadith / Quran verses of the day)
            AnimatedVisibility(
                visible = motivationMsg.isNotEmpty(),
                enter = slideInVertically { -it } + fadeIn(),
                exit = slideOutVertically { -it } + fadeOut(),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
                    .align(Alignment.BottomCenter)
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.tertiary, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.tertiary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Stars,
                                contentDescription = "Reminder",
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "DAILY INSPIRATIONAL REFLECTION",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = motivationMsg,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    // Account Sync Simulator Dialog
    if (isAccountDialogShowing) {
        AlertDialog(
            onDismissRequest = { isAccountDialogShowing = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.Backup, "Cloud Sync", tint = MaterialTheme.colorScheme.primary)
                    Text("Islamic Cloud Sync Engine")
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                    if (userProfile.isLoggedIn) {
                        Text(
                            text = "Connected Account: \n${userProfile.displayName} (${userProfile.email})",
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Automatic synchronization with smart tasbeeh rings and historic logs is active on Apple and Android databases.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { viewModel.triggerBackup() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Backup")
                            }
                            Button(
                                onClick = { viewModel.triggerRestore() },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Restore")
                            }
                        }
                    } else {
                        Text(
                            text = "Register or sign in to sync counts securely across all your Android & iOS devices.",
                            style = MaterialTheme.typography.bodySmall
                        )

                        OutlinedTextField(
                            value = nameInput,
                            onValueChange = { nameInput = it },
                            label = { Text("Display Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = emailInput,
                            onValueChange = { emailInput = it },
                            label = { Text("Email Address") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text(
                            text = "Or quickly sign in with alternative authentication:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilledTonalButton(
                                onClick = {
                                    viewModel.loginSimulator("google-servant@gmail.com", "Brother Abdullah", "Google")
                                    isAccountDialogShowing = false
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Default.Verified, "Google", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Google Sync", fontSize = 11.sp)
                            }

                            FilledTonalButton(
                                onClick = {
                                    viewModel.loginSimulator("apple-servant@icloud.com", "Sister Fatima", "Apple")
                                    isAccountDialogShowing = false
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Icon(Icons.Default.Shield, "Apple", modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Apple Sync", fontSize = 11.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (userProfile.isLoggedIn) {
                    Button(
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        onClick = {
                            viewModel.logout()
                            isAccountDialogShowing = false
                        }
                    ) {
                        Text("Log Out", color = Color.White)
                    }
                } else {
                    Button(
                        onClick = {
                            if (emailInput.contains("@") && nameInput.trim().isNotEmpty()) {
                                viewModel.loginSimulator(emailInput, nameInput, "Email")
                                isAccountDialogShowing = false
                            }
                        }
                    ) {
                        Text("Register Link")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { isAccountDialogShowing = false }) {
                    Text("Close")
                }
            }
        )
    }
}
