package com.example.questlife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.questlife.data.local.AppDatabase
import com.example.questlife.data.local.QuestLifeRepository
import com.example.questlife.ui.QuestLifeRoot

private val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS life_areas (id TEXT NOT NULL, name TEXT NOT NULL, colorHex TEXT NOT NULL, sortOrder INTEGER NOT NULL, createdAt INTEGER NOT NULL, PRIMARY KEY(id))")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_life_areas_sortOrder ON life_areas(sortOrder)")
        db.execSQL("CREATE TABLE IF NOT EXISTS life_goals (id TEXT NOT NULL, areaId TEXT NOT NULL, title TEXT NOT NULL, targetValue INTEGER NOT NULL, currentValue INTEGER NOT NULL, status TEXT NOT NULL, createdAt INTEGER NOT NULL, deadline TEXT, PRIMARY KEY(id), FOREIGN KEY(areaId) REFERENCES life_areas(id) ON UPDATE NO ACTION ON DELETE RESTRICT)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_life_goals_areaId ON life_goals(areaId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS index_life_goals_status ON life_goals(status)")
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
        ).addMigrations(MIGRATION_1_2).build()

        val repository = QuestLifeRepository(database)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = Color(0xFF287D76), secondary = Color(0xFF287D76))) {
                QuestLifeRoot(repository = repository)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        database.close()
    }
}
