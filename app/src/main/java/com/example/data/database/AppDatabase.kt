package com.example.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.QuranBookmark
import com.example.data.model.Zikr
import com.example.data.model.ZikrHistory
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [Zikr::class, ZikrHistory::class, QuranBookmark::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun islamicDao(): IslamicDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "islamic_smart_tasbeeh_db"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback(
            private val scope: CoroutineScope
        ) : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    scope.launch(Dispatchers.IO) {
                        populateDatabase(database.islamicDao())
                    }
                }
            }

            suspend fun populateDatabase(dao: IslamicDao) {
                // Populate default commonly used Tasbeeh & Azkar
                val defaultZikrs = listOf(
                    Zikr(
                        arabic = "سُبْحَانَ اللَّهِ",
                        urdu = "allah pak hai (Glory be to Allah)",
                        english = "SubhanAllah (Glory be to Allah)",
                        targetCount = 33,
                        category = "Popular"
                    ),
                    Zikr(
                        arabic = "الْحَمْدُ لِلَّهِ",
                        urdu = "Sub tareefen Allah ke liye hain",
                        english = "Alhamdulillah (All praise is due to Allah)",
                        targetCount = 33,
                        category = "Popular"
                    ),
                    Zikr(
                        arabic = "اللَّهُ أَكْبَرُ",
                        urdu = "Allah sab se bada hai",
                        english = "Allahu Akbar (Allah is the Greatest)",
                        targetCount = 34,
                        category = "Popular"
                    ),
                    Zikr(
                        arabic = "لَا إِلٰهَ إِلَّا اللَّهُ",
                        urdu = "Allah ke siwa koi mabood nahi",
                        english = "La ilaha illallah (There is no god but Allah)",
                        targetCount = 100,
                        category = "Popular"
                    ),
                    Zikr(
                        arabic = "أَسْتَغْفِرُ اللَّهَ",
                        urdu = "Main Allah se mafi mangta hoon",
                        english = "Astaghfirullah (I seek forgiveness from Allah)",
                        targetCount = 100,
                        category = "Popular"
                    ),
                    Zikr(
                        arabic = "جَزَى اللَّهُ عَنَّا مُحَمَّدًا صَلَّى اللَّهُ عَلَيْهِ وَسَلَّمَ مَا هُوَ أَهْلُهُ",
                        urdu = "Allah hamari taraf se Muhammad (SAW) ko ajar de jo unke shayan-e-shan hai",
                        english = "Jazallahu anna Muhammadan (SAW) ma huwa ahluh",
                        targetCount = 10,
                        category = "Popular"
                    ),
                    Zikr(
                        arabic = "اللَّهُمَّ صَلِّ عَلَىٰ مُحَمَّدٍ",
                        urdu = "Ay Allah! Rehmat bhej Muhammad (SAW) par",
                        english = "Allahumma Salli Ala Muhammad (O Allah, send blessings on Muhammad)",
                        targetCount = 100,
                        category = "Durood"
                    ),
                    Zikr(
                        arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ",
                        urdu = "Na neki ki quwwat hai na burai se bachne ki taqat magar Allah ki taufiq se",
                        english = "La hawla wa la quwwata illa billah",
                        targetCount = 100,
                        category = "General"
                    ),
                    Zikr(
                        arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ ، سُبْحَانَ اللَّهِ الْعَظِيمِ",
                        urdu = "Allah pak hai apni tareef ke sath, Allah pak hai jo azmat wala hai",
                        english = "SubhanAllahi wa bihamdihi, SubhanAllahil Azeem",
                        targetCount = 100,
                        category = "Morning / Evening"
                    )
                )

                for (z in defaultZikrs) {
                    dao.insertZikr(z)
                }
            }
        }
    }
}
