package com.example.questlife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.example.questlife.data.local.AppDatabase
import com.example.questlife.data.local.QuestLifeRepository
import com.example.questlife.ui.QuestLifeRoot
import com.example.questlife.ui.AppPalette
import com.example.questlife.ui.questLifeColorScheme

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS life_areas (id TEXT NOT NULL, name TEXT NOT NULL, colorHex TEXT NOT NULL, sortOrder INTEGER NOT NULL, createdAt INTEGER NOT NULL, PRIMARY KEY(id))")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_life_areas_sortOrder ON life_areas(sortOrder)")
        db.execSQL("CREATE TABLE IF NOT EXISTS life_goals (id TEXT NOT NULL, areaId TEXT NOT NULL, title TEXT NOT NULL, targetValue INTEGER NOT NULL, currentValue INTEGER NOT NULL, status TEXT NOT NULL, createdAt INTEGER NOT NULL, deadline TEXT, PRIMARY KEY(id), FOREIGN KEY(areaId) REFERENCES life_areas(id) ON UPDATE NO ACTION ON DELETE RESTRICT)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_life_goals_areaId ON life_goals(areaId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_life_goals_status ON life_goals(status)")
    }
}

private val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            "CREATE TABLE habits_new (id TEXT NOT NULL, title TEXT NOT NULL, inputType TEXT NOT NULL, targetValue INTEGER NOT NULL, unitLabel TEXT NOT NULL, status TEXT NOT NULL, createdAt INTEGER NOT NULL, PRIMARY KEY(id))"
        )
        db.execSQL(
            "INSERT INTO habits_new (id, title, inputType, targetValue, unitLabel, status, createdAt) SELECT id, title, inputType, targetValue, unitLabel, status, createdAt FROM habits"
        )
        db.execSQL("DROP TABLE habits")
        db.execSQL("ALTER TABLE habits_new RENAME TO habits")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_habits_status ON habits(status)")
        db.execSQL("DROP TABLE IF EXISTS xp_ledger")
        db.execSQL("DROP TABLE IF EXISTS quests")
        db.execSQL("DROP TABLE IF EXISTS user_profiles")
    }
}

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "questlife-local.db"
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()

        val repository = QuestLifeRepository(database)
        setContent {
            val preferences = remember {
                applicationContext.getSharedPreferences("questlife_settings", MODE_PRIVATE)
            }
            var darkTheme by remember {
                mutableStateOf(preferences.getBoolean("dark_theme", false))
            }
            var palette by remember {
                mutableStateOf(AppPalette.fromName(preferences.getString("color_palette", "TEAL") ?: "TEAL"))
            }
            MaterialTheme(colorScheme = questLifeColorScheme(darkTheme, palette)) {
                QuestLifeRoot(
                    repository = repository,
                    darkTheme = darkTheme,
                    palette = palette,
                    onDarkThemeChange = {
                        darkTheme = it
                        preferences.edit().putBoolean("dark_theme", it).apply()
                    },
                    onPaletteChange = {
                        palette = it
                        preferences.edit().putString("color_palette", it.name).apply()
                    }
                )
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        database.close()
    }
}
