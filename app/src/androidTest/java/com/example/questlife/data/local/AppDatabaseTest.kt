package com.example.questlife.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private lateinit var db: AppDatabase

    @Before fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
    }

    @After fun closeDb() = db.close()

    @Test fun tasksAndHabitsPersistInDatabase() = runBlocking {
        db.tasks().insert(TaskEntity("task-1", "Проверка", null, "NONE", "OPEN", 1L, null))
        db.habits().insert(HabitEntity("habit-1", "Чтение", "COUNT", 10, "мин", "ACTIVE", 1L))

        assertEquals("Проверка", db.tasks().observeAll().first().single().title)
        assertEquals("Чтение", db.habits().observeAll().first().single().title)
    }
}
