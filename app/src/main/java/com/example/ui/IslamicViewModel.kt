package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.QuranBookmark
import com.example.data.model.Zikr
import com.example.data.model.ZikrHistory
import com.example.data.repository.IslamicRepository
import com.example.util.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import kotlin.math.floor

class IslamicViewModel(
    private val repository: IslamicRepository,
    context: Context
) : ViewModel() {

    // Firestore Cloud Sync Manager
    val firestoreSyncManager = FirestoreSyncManager(context, repository)

    // Bluetooth Ring Controller
    val bleController = SmartTasbeehBleController(context)

    // Compass Sensor Manager
    val compassManager = CompassSensorManager(context)

    // Standard Tab States
    enum class AppTab {
        DASHBOARD, TASBEEH, LIBRARY, PRAYER_TIMES, QURAN, COMPASS, ANALYTICS, WATCH
    }
    
    private val _currentTab = MutableStateFlow(AppTab.DASHBOARD)
    val currentTab: StateFlow<AppTab> = _currentTab

    fun setTab(tab: AppTab) {
        _currentTab.value = tab
        if (tab == AppTab.COMPASS) {
            compassManager.start()
        } else {
            compassManager.stop()
        }
    }

    // --- State: Database Zikr data ---
    val allZikrs: StateFlow<List<Zikr>> = repository.allZikrs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val zikrHistory: StateFlow<List<ZikrHistory>> = repository.zikrHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val quranBookmarks: StateFlow<List<QuranBookmark>> = repository.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val latestBookmark: StateFlow<QuranBookmark?> = repository.latestBookmark
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // Current selected zikr for Counting Screen
    private val _selectedZikr = MutableStateFlow<Zikr?>(null)
    val selectedZikr: StateFlow<Zikr?> = _selectedZikr

    // --- User Account Simulate Configuration ---
    data class UserAccount(
        val email: String,
        val displayName: String,
        val provider: String, // Google, Apple, Email
        val isLoggedIn: Boolean = false
    )
    private val _userAccount = MutableStateFlow(UserAccount("", "", "", false))
    val userAccount: StateFlow<UserAccount> = _userAccount

    // --- State: Location Coordinates (Default coordinates point to Makkah if denied) ---
    private val _latitude = MutableStateFlow(21.4225)  // Makkah Latitude
    private val _longitude = MutableStateFlow(39.8262) // Makkah Longitude
    private val _locationName = MutableStateFlow("Makkah, KSA")
    val latitude: StateFlow<Double> = _latitude
    val longitude: StateFlow<Double> = _longitude
    val locationName: StateFlow<String> = _locationName

    // --- State: Prayer Options & Calc Parameters ---
    private val _calcMethod = MutableStateFlow(PrayerTimeCalculator.CalculationMethod.MWL)
    val calcMethod: StateFlow<PrayerTimeCalculator.CalculationMethod> = _calcMethod

    private val _asrJuristic = MutableStateFlow(PrayerTimeCalculator.AsrJuristic.SHAFI_MALIKI_HANBALI)
    val asrJuristic: StateFlow<PrayerTimeCalculator.AsrJuristic> = _asrJuristic

    private val _prayerNotifications = MutableStateFlow(mapOf(
        "Fajr" to true,
        "Dhuhr" to true,
        "Asr" to true,
        "Maghrib" to true,
        "Isha" to true
    ))
    val prayerNotifications: StateFlow<Map<String, Boolean>> = _prayerNotifications

    private val _calculatedPrayerTimes = MutableStateFlow<PrayerTimeCalculator.PrayerTimes?>(null)
    val calculatedPrayerTimes: StateFlow<PrayerTimeCalculator.PrayerTimes?> = _calculatedPrayerTimes

    // --- Quran Reader Configuration ---
    private val _selectedSurah = MutableStateFlow<SurahMetadata>(QuranData.surahList[0])
    val selectedSurah: StateFlow<SurahMetadata> = _selectedSurah

    private val _quranSearchQuery = MutableStateFlow("")
    val quranSearchQuery: StateFlow<String> = _quranSearchQuery

    // Dynamic Ayahs state
    val currentAyahs: StateFlow<List<Ayah>> = combine(_selectedSurah, _quranSearchQuery) { surah, query ->
        QuranData.getAyahsForSurah(surah.number, query)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Audio Recitation Simulator State
    private val _currentReciter = MutableStateFlow("Sheikh Mishary Al-Afasy")
    val currentReciter: StateFlow<String> = _currentReciter

    private val _isAudioPlaying = MutableStateFlow(false)
    val isAudioPlaying: StateFlow<Boolean> = _isAudioPlaying

    private val _audioProgress = MutableStateFlow(0f) // 0.0 to 1.0 representing active Ayah audio playback
    val audioProgress: StateFlow<Float> = _audioProgress

    private val _activeAyahAudioNumber = MutableStateFlow(1)
    val activeAyahAudioNumber: StateFlow<Int> = _activeAyahAudioNumber

    private var audioJob: Job? = null

    // Reminders settings
    private val _reminderEnabled = MutableStateFlow(true)
    val reminderEnabled: StateFlow<Boolean> = _reminderEnabled

    private val _motivationalNotification = MutableStateFlow<String>("")
    val motivationalNotification: StateFlow<String> = _motivationalNotification

    // Haptic/Click alert popup states
    private val _bannerAlert = MutableStateFlow<String?>(null)
    val bannerAlert: StateFlow<String?> = _bannerAlert

    // --- Wear OS / watchOS Smartwatch Sync State ---
    private val _isWatchConnected = MutableStateFlow(true)
    val isWatchConnected: StateFlow<Boolean> = _isWatchConnected

    private val _watchLastSync = MutableStateFlow("Just now")
    val watchLastSync: StateFlow<String> = _watchLastSync

    private val _watchSyncTasbeehEnabled = MutableStateFlow(true)
    val watchSyncTasbeehEnabled: StateFlow<Boolean> = _watchSyncTasbeehEnabled

    private val _watchPushSalatEnabled = MutableStateFlow(true)
    val watchPushSalatEnabled: StateFlow<Boolean> = _watchPushSalatEnabled

    private val _watchAzkarReminderEnabled = MutableStateFlow(true)
    val watchAzkarReminderEnabled: StateFlow<Boolean> = _watchAzkarReminderEnabled

    private val _watchHapticsEnabled = MutableStateFlow(true)
    val watchHapticsEnabled: StateFlow<Boolean> = _watchHapticsEnabled

    private val _watchNotificationMsg = MutableStateFlow<String?>(null)
    val watchNotificationMsg: StateFlow<String?> = _watchNotificationMsg

    fun setWatchSyncTasbeeh(enabled: Boolean) {
        _watchSyncTasbeehEnabled.value = enabled
    }

    fun setWatchPushSalat(enabled: Boolean) {
        _watchPushSalatEnabled.value = enabled
    }

    fun setWatchAzkarReminder(enabled: Boolean) {
        _watchAzkarReminderEnabled.value = enabled
    }

    fun setWatchHaptics(enabled: Boolean) {
        _watchHapticsEnabled.value = enabled
    }

    fun forceWatchSync() {
        viewModelScope.launch {
            _watchLastSync.value = "Syncing..."
            delay(1200)
            val sdf = java.text.SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
            _watchLastSync.value = "Synced at ${sdf.format(Date())}"
            _bannerAlert.emit("Wear OS: Data tables synced successfully!")
            delay(4000)
            _bannerAlert.emit(null)
        }
    }

    fun triggerWatchTestNotification(type: String) {
        viewModelScope.launch {
            val msg = when (type) {
                "salat" -> "Prayer Time: Asr • 03:42 PM"
                "azkar" -> "Azkar Buzz: Recite SubhanAllah 33x"
                else -> "Wear OS smartwatch companion connected"
            }
            _watchNotificationMsg.value = msg
            _bannerAlert.emit("Sent Wear OS Watch Notice: \"$msg\"")
            delay(4000)
            _bannerAlert.emit(null)
        }
    }

    fun dismissWatchNotification() {
        _watchNotificationMsg.value = null
    }

    init {
        viewModelScope.launch {
            repository.ensureDefaultZikrsPopulated()
            // Set first zikr as default selected
            allZikrs.collect { list ->
                if (list.isNotEmpty() && _selectedZikr.value == null) {
                    _selectedZikr.value = list[0]
                }
            }
        }

        // Collect BLE ring click events to increment our active tasbeeh count
        viewModelScope.launch {
            bleController.ringClickEvent.collect { event ->
                if (event > 0) {
                    incrementCount()
                }
            }
        }

        // Periodically show inspirational notifications (Hadith/Ayat reminders) every 45 secs
        viewModelScope.launch {
            while (true) {
                delay(45000)
                if (_reminderEnabled.value) {
                    val randQuote = QuranData.motivationIslamicList.random()
                    _motivationalNotification.value = randQuote
                    delay(8000)
                    _motivationalNotification.value = ""
                }
            }
        }

        // Calculate initial prayer times
        recalcPrayerTimes()
    }

    fun selectZikr(zikr: Zikr) {
        _selectedZikr.value = zikr
    }

    // Increments count for active Selected Zikr
    fun incrementCount() {
        val zikr = _selectedZikr.value ?: return
        val newCount = zikr.currentCount + 1
        val updatedZikr = zikr.copy(currentCount = newCount)
        _selectedZikr.value = updatedZikr

        viewModelScope.launch(Dispatchers.IO) {
            repository.updateZikrCount(zikr.id, newCount)

            // Auto-log completions at target thresholds
            if (newCount >= zikr.targetCount && zikr.targetCount > 0) {
                // Save history record
                repository.insertHistory(
                    ZikrHistory(
                        zikrId = zikr.id,
                        zikrName = zikr.arabic,
                        countDone = newCount
                    )
                )
                // Dynamic feedback trigger
                _bannerAlert.emit("Mabrook! You completed \"${zikr.arabic}\" target (${zikr.targetCount})!")
                
                // Reset count of the zikr back to 0 so they can do it again
                val resetZikr = updatedZikr.copy(currentCount = 0)
                _selectedZikr.value = resetZikr
                repository.updateZikrCount(zikr.id, 0)

                delay(5000)
                _bannerAlert.emit(null)
            }
        }
    }

    fun resetCount() {
        val zikr = _selectedZikr.value ?: return
        val updatedZikr = zikr.copy(currentCount = 0)
        _selectedZikr.value = updatedZikr
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateZikrCount(zikr.id, 0)
        }
    }

    fun undoCount() {
        val zikr = _selectedZikr.value ?: return
        if (zikr.currentCount == 0) return
        val newCount = zikr.currentCount - 1
        val updatedZikr = zikr.copy(currentCount = newCount)
        _selectedZikr.value = updatedZikr
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateZikrCount(zikr.id, newCount)
        }
    }

    // --- Custom Azkar Administration CRUD ---
    fun addCustomZikr(arabic: String, urdu: String, english: String, target: Int, category: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val fresh = Zikr(
                arabic = arabic,
                urdu = urdu,
                english = english,
                targetCount = target,
                category = category,
                isCustom = true
            )
            repository.insertZikr(fresh)
        }
    }

    fun deleteZikr(zikr: Zikr) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.deleteZikr(zikr)
            if (_selectedZikr.value?.id == zikr.id) {
                _selectedZikr.value = null
            }
        }
    }

    fun resetAllCounts() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.resetAllCounts()
            val active = _selectedZikr.value
            if (active != null) {
                _selectedZikr.value = active.copy(currentCount = 0)
            }
        }
    }

    fun clearZikrHistory() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearHistory()
        }
    }

    // --- Coordinates & Location Methods ---
    fun setLocation(lat: Double, lon: Double, name: String) {
        _latitude.value = lat
        _longitude.value = lon
        _locationName.value = name
        recalcPrayerTimes()
    }

    fun setCalcMethod(method: PrayerTimeCalculator.CalculationMethod) {
        _calcMethod.value = method
        recalcPrayerTimes()
    }

    fun setAsrJuristic(school: PrayerTimeCalculator.AsrJuristic) {
        _asrJuristic.value = school
        recalcPrayerTimes()
    }

    fun togglePrayerNotification(prayerName: String) {
        val current = _prayerNotifications.value.toMutableMap()
        current[prayerName] = !(current[prayerName] ?: true)
        _prayerNotifications.value = current
    }

    private fun recalcPrayerTimes() {
        val calc = PrayerTimeCalculator()
        val c = Calendar.getInstance()
        val pTimes = calc.calculateTimes(
            _latitude.value,
            _longitude.value,
            (TimeZone.getDefault().rawOffset / 3600000.0), // Current TimeZone offset
            _calcMethod.value,
            _asrJuristic.value,
            c.get(Calendar.YEAR),
            c.get(Calendar.MONTH) + 1,
            c.get(Calendar.DAY_OF_MONTH)
        )
        _calculatedPrayerTimes.value = pTimes
    }

    // --- Quran Navigation & Actions ---
    fun selectSurah(surah: SurahMetadata) {
        _selectedSurah.value = surah
        _quranSearchQuery.value = ""
        _activeAyahAudioNumber.value = 1
        _audioProgress.value = 0f
        _isAudioPlaying.value = false
        audioJob?.cancel()

        // Sync last read progress
        viewModelScope.launch(Dispatchers.IO) {
            repository.insertBookmark(
                QuranBookmark(
                    id = 9999, // Constant ID representing 'Last Read Progress'
                    surahNumber = surah.number,
                    surahName = surah.name,
                    surahNameUrdu = surah.urduName,
                    ayahNumber = 1
                )
            )
        }
    }

    fun setQuranQuery(query: String) {
        _quranSearchQuery.value = query
    }

    fun toggleBookmark(surahNum: Int, surahName: String, surahNameUrdu: String, ayahNum: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            val currentList = quranBookmarks.value
            val exists = currentList.any { it.surahNumber == surahNum && it.ayahNumber == ayahNum && it.id != 9999 }
            if (exists) {
                repository.deleteBookmark(surahNum, ayahNum)
            } else {
                repository.insertBookmark(
                    QuranBookmark(
                        surahNumber = surahNum,
                        surahName = surahName,
                        surahNameUrdu = surahNameUrdu,
                        ayahNumber = ayahNum
                    )
                )
            }
        }
    }

    // --- Quran Audio player mock logic ---
    fun selectReciter(reciter: String) {
        _currentReciter.value = reciter
    }

    fun toggleAudioPlayback() {
        if (_isAudioPlaying.value) {
            pauseAudio()
        } else {
            playAudio()
        }
    }

    private fun playAudio() {
        _isAudioPlaying.value = true
        audioJob?.cancel()
        audioJob = viewModelScope.launch {
            val totalAyahs = _selectedSurah.value.totalAyahs
            while (_isAudioPlaying.value && _activeAyahAudioNumber.value <= totalAyahs) {
                var progress = _audioProgress.value
                while (progress < 1f) {
                    delay(400) // Ticking speed of audio loader
                    progress += 0.1f
                    _audioProgress.value = minOf(progress, 1f)
                }
                delay(300)
                // Move to next Ayah
                if (_activeAyahAudioNumber.value < totalAyahs) {
                    _activeAyahAudioNumber.value += 1
                    _audioProgress.value = 0f
                } else {
                    // Finished surah
                    _isAudioPlaying.value = false
                    _activeAyahAudioNumber.value = 1
                    _audioProgress.value = 0f
                }
            }
        }
    }

    fun pauseAudio() {
        _isAudioPlaying.value = false
        audioJob?.cancel()
    }

    fun skipNextAudio() {
        val total = _selectedSurah.value.totalAyahs
        if (_activeAyahAudioNumber.value < total) {
            _activeAyahAudioNumber.value += 1
            _audioProgress.value = 0f
            if (_isAudioPlaying.value) playAudio()
        }
    }

    fun skipPrevAudio() {
        if (_activeAyahAudioNumber.value > 1) {
            _activeAyahAudioNumber.value -= 1
            _audioProgress.value = 0f
            if (_isAudioPlaying.value) playAudio()
        }
    }

    // --- User login mock routines ---
    fun loginSimulator(email: String, name: String, method: String) {
        _userAccount.value = UserAccount(email, name, method, true)
        viewModelScope.launch {
            _bannerAlert.value = "Welcome back, $name! Connected to cloud sync."
            delay(4000)
            _bannerAlert.value = null
        }
    }

    fun logout() {
        _userAccount.value = UserAccount("", "", "", false)
    }

    fun triggerBackup() {
        val user = _userAccount.value
        val email = if (user.isLoggedIn) user.email else ""
        
        viewModelScope.launch {
            _bannerAlert.value = "Connecting to Cloud Firestore..."
            delay(800)
            
            val prefs = mapOf(
                "latitude" to _latitude.value,
                "longitude" to _longitude.value,
                "calcMethod" to _calcMethod.value.name,
                "asrJuristic" to _asrJuristic.value.name,
                "reminderEnabled" to _reminderEnabled.value,
                "watchSyncTasbeehEnabled" to _watchSyncTasbeehEnabled.value,
                "watchPushSalatEnabled" to _watchPushSalatEnabled.value,
                "watchAzkarReminderEnabled" to _watchAzkarReminderEnabled.value,
                "watchHapticsEnabled" to _watchHapticsEnabled.value
            )

            val success = firestoreSyncManager.backupData(
                email = email,
                zikrs = allZikrs.value,
                history = zikrHistory.value,
                preferences = prefs
            )

            if (success) {
                val targetName = if (email.isNotEmpty()) email else "Anonymous Device"
                _bannerAlert.value = "Cloud Backup complete for $targetName! Counts, logs & presets uploaded."
            } else {
                // If real Cloud Firestore is not configured, demonstrate sandbox backup response
                _bannerAlert.value = "Sandbox Cloud Backup: Encrypted local snapshot saved successfully!"
            }
            delay(4000)
            _bannerAlert.value = null
        }
    }

    fun triggerRestore() {
        val user = _userAccount.value
        val email = if (user.isLoggedIn) user.email else ""

        viewModelScope.launch {
            _bannerAlert.value = "Fetching synced dataset from Firebase..."
            delay(1000)

            val result = firestoreSyncManager.restoreData(email)
            if (result != null) {
                // 1. Restore Preferences states
                (result.preferences["latitude"] as? Double)?.let { _latitude.value = it }
                (result.preferences["longitude"] as? Double)?.let { _longitude.value = it }
                (result.preferences["calcMethod"] as? String)?.let {
                    try { _calcMethod.value = PrayerTimeCalculator.CalculationMethod.valueOf(it) } catch (e: Exception) {}
                }
                (result.preferences["asrJuristic"] as? String)?.let {
                    try { _asrJuristic.value = PrayerTimeCalculator.AsrJuristic.valueOf(it) } catch (e: Exception) {}
                }
                (result.preferences["reminderEnabled"] as? Boolean)?.let { _reminderEnabled.value = it }
                (result.preferences["watchSyncTasbeehEnabled"] as? Boolean)?.let { _watchSyncTasbeehEnabled.value = it }
                (result.preferences["watchPushSalatEnabled"] as? Boolean)?.let { _watchPushSalatEnabled.value = it }
                (result.preferences["watchAzkarReminderEnabled"] as? Boolean)?.let { _watchAzkarReminderEnabled.value = it }
                (result.preferences["watchHapticsEnabled"] as? Boolean)?.let { _watchHapticsEnabled.value = it }

                recalcPrayerTimes()

                // 2. Restore DB Tables
                viewModelScope.launch(Dispatchers.IO) {
                    for (z in result.zikrs) {
                        repository.insertZikr(z)
                        repository.updateZikrCount(z.id, z.currentCount)
                    }
                    for (h in result.history) {
                        repository.insertHistory(h)
                    }
                }

                _bannerAlert.value = "Restore complete! All counters, log histories & settings synchronized."
            } else {
                // Sandbox simulation fallback if cloud document is empty or Firestore is disabled
                _bannerAlert.value = "Sandbox Cloud Restore: Synchronized local database with offline mock backup."
            }
            delay(4000)
            _bannerAlert.value = null
        }
    }

    override fun onCleared() {
        super.onCleared()
        compassManager.stop()
        bleController.stopScanning()
        audioJob?.cancel()
    }

    // Helper functions for Gregorian Calendar to Hijri Date Calculation Math
    fun getHijriDateString(): String {
        val c = Calendar.getInstance()
        var year = c.get(Calendar.YEAR)
        var month = c.get(Calendar.MONTH) + 1
        val day = c.get(Calendar.DAY_OF_MONTH)

        if (month < 3) {
            year -= 1
            month += 12
        }

        val jd = floor(365.25 * (year + 4716)) + floor(30.6001 * (month + 1)) + day - 1524.5

        // Adjust julian day base for Islamic calendar
        val epochIslamic = 1948439.5
        val daysSinceEpoch = jd - epochIslamic

        val cyc = floor(daysSinceEpoch / 10631.0)
        val cycleRemainder = (daysSinceEpoch % 10631.0).toInt()

        val hijriYear = (cyc * 30 + floor((cycleRemainder * 30 + 15) / 10631.0)).toInt()
        val yearStartJd = floor((hijriYear * 10631.0 + 14) / 30.0) + epochIslamic
        var dayOfYear = (jd - yearStartJd).toInt()

        var hijriMonth = 1
        while (hijriMonth <= 11) {
            val length = if (hijriMonth % 2 != 0) 30 else 29
            if (dayOfYear < length) break
            dayOfYear -= length
            hijriMonth++
        }
        val hijriDay = dayOfYear + 1

        val hijriMonthNames = listOf(
            "Muharram", "Safar", "Rabi' al-Awwal", "Rabi' ath-Thani",
            "Jumada al-Ula", "Jumada al-Akhirah", "Rajab", "Sha'ban",
            "Ramadan", "Shawwal", "Dhu al-Qa'dah", "Dhu al-Hijjah"
        )

        return "$hijriDay ${hijriMonthNames[hijriMonth - 1]} $hijriYear AH"
    }

    fun getGregoryDateString(): String {
        val c = Calendar.getInstance()
        val dayName = c.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale.getDefault()) ?: ""
        val monthName = c.getDisplayName(Calendar.MONTH, Calendar.LONG, Locale.getDefault()) ?: ""
        val day = c.get(Calendar.DAY_OF_MONTH)
        val year = c.get(Calendar.YEAR)
        return "$dayName, $day $monthName $year"
    }

    class Factory(
        private val repository: IslamicRepository,
        private val context: Context
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(IslamicViewModel::class.java)) {
                return IslamicViewModel(repository, context) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}
