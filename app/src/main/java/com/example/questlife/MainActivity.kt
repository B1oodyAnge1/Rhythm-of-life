package com.example.questlife

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.room.Room
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import com.example.questlife.data.local.AppDatabase
import com.example.questlife.data.local.QuestLifeRepository
import com.example.questlife.ui.QuestLifeRoot

class MainActivity : ComponentActivity() {
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            "questlife-local.db"
        ).build()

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
