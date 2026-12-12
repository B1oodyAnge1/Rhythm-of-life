package com.example.questlife.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

@RunWith(AndroidJUnit4::class)
class QuestLifeRepositoryTest {
    private lateinit var db: AppDatabase
    private lateinit var repository: QuestLifeRepository

    @Before fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        repository = QuestLifeRepository(db)
    }

    @After fun closeDb() = db.close()

    @Test fun taskCompletionCanBeReversedWithoutRewards() = runBlocking {
        repository.addTask("Проверка", LocalDate.now(), "NONE")
        val task = db.tasks().observeAll().first().single()

        repository.setTaskCompleted(task.id, true)
        repository.setTaskCompleted(task.id, true)
        assertEquals("COMPLETED", db.tasks().find(task.id)?.status)

        repository.setTaskCompleted(task.id, false)
        assertEquals("OPEN", db.tasks().find(task.id)?.status)
        assertEquals(null, db.tasks().find(task.id)?.completedAt)
    }

    @Test fun missingTaskIsRejected() = runBlocking {
        assertThrows(NoSuchElementException::class.java) {
            runBlocking { repository.setTaskCompleted("missing-task", true) }
        }
    }

    @Test fun unsupportedTaskStateIsRejected() = runBlocking {
        db.tasks().insert(
            TaskEntity("archived-task", "Архив", null, "LOW", "ARCHIVED", 1L, null)
        )
        assertThrows(IllegalStateException::class.java) {
            runBlocking { repository.setTaskCompleted("archived-task", true) }
        }
        assertEquals("ARCHIVED", db.tasks().find("archived-task")?.status)
    }

    @Test fun habitProgressReplacesValueForSameDay() = runBlocking {
        repository.addHabit("Чтение", "COUNT", 10, "мин")
        val habit = db.habits().observeAll().first().single()
        val date = LocalDate.now()

        repository.setHabitProgress(habit.id, date, 5)
        repository.setHabitProgress(habit.id, date, 8)

        assertEquals(8, db.habits().progress(habit.id, date.toString())?.actualValue)
    }

    @Test fun habitProgressIsCappedAtTarget() = runBlocking {
        repository.addHabit("Чтение", "COUNT", 10, "мин")
        val habit = db.habits().observeAll().first().single()
        val date = LocalDate.now()

        repository.setHabitProgress(habit.id, date, 15)

        assertEquals(10, db.habits().progress(habit.id, date.toString())?.actualValue)
    }

    @Test fun negativeHabitProgressIsRejected() = runBlocking {
        repository.addHabit("Чтение", "COUNT", 10, "мин")
        val habit = db.habits().observeAll().first().single()

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.setHabitProgress(habit.id, LocalDate.now(), -1) }
        }
        assertEquals(null, db.habits().progress(habit.id, LocalDate.now().toString()))
    }

    @Test fun missingHabitIsRejected() = runBlocking {
        assertThrows(NoSuchElementException::class.java) {
            runBlocking { repository.setHabitProgress("missing-habit", LocalDate.now(), 1) }
        }
    }

    @Test fun familyGoalRequiresSeparateConfirmation() = runBlocking {
        repository.addFamilyGoal("Уборка", 1)
        val goal = db.familyGoals().observeAll().first().single()

        repository.incrementFamilyGoal(goal.id)
        assertEquals("PENDING_CONFIRMATION", db.familyGoals().find(goal.id)?.status)

        repository.confirmFamilyGoalCompletion(goal.id)
        assertEquals("COMPLETED", db.familyGoals().find(goal.id)?.status)
    }

    @Test fun familyGoalDoesNotOverflowAtIntegerLimit() = runBlocking {
        val goal = FamilyGoalEntity(
            id = "max-goal",
            title = "Граничное значение",
            targetValue = Int.MAX_VALUE,
            currentValue = Int.MAX_VALUE,
            status = "PENDING_CONFIRMATION",
            createdAt = System.currentTimeMillis()
        )
        db.familyGoals().insert(goal)

        repository.incrementFamilyGoal(goal.id)

        assertEquals(Int.MAX_VALUE, db.familyGoals().find(goal.id)?.currentValue)
        assertEquals("PENDING_CONFIRMATION", db.familyGoals().find(goal.id)?.status)
    }
}
