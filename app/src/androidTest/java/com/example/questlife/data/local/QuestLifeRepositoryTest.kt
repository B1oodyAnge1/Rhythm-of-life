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

    @Test fun taskCompletionAndReversalUseCompensatingLedgerEntries() = runBlocking {
        repository.initialize()
        repository.addTask("Проверка", LocalDate.now(), "NONE")
        val task = db.tasks().observeAll().first().single()

        repository.setTaskCompleted(task.id, true)
        repository.setTaskCompleted(task.id, true)
        assertEquals(500L, db.xpLedger().total("local-user"))
        assertEquals(1, db.queryLedgerCountForTest())

        repository.setTaskCompleted(task.id, false)
        assertEquals(0L, db.xpLedger().total("local-user"))
        assertEquals(2, db.queryLedgerCountForTest())
    }

    @Test fun completingAgainAfterReversalCreatesANewLedgerRevision() = runBlocking {
        repository.initialize()
        repository.addTask("Повтор", null, "NONE")
        val task = db.tasks().observeAll().first().single()

        repository.setTaskCompleted(task.id, true)
        repository.setTaskCompleted(task.id, false)
        repository.setTaskCompleted(task.id, true)

        assertEquals(500L, db.xpLedger().total("local-user"))
        assertEquals(3, db.queryLedgerCountForTest())
        assertEquals("COMPLETED", db.tasks().find(task.id)?.status)
    }

    @Test fun missingTaskIsNotSilentlyIgnored() = runBlocking {
        repository.initialize()
        assertThrows(NoSuchElementException::class.java) {
            runBlocking { repository.setTaskCompleted("missing-task", true) }
        }
        assertEquals(0, db.queryLedgerCountForTest())
    }

    @Test fun habitRewardTracksPartialPeriodProgress() = runBlocking {
        repository.initialize()
        repository.addHabit("Чтение", "COUNT", 10, "мин")
        val habit = db.habits().observeAll().first().single()

        repository.setHabitProgress(habit.id, LocalDate.now(), 5)
        repository.setHabitProgress(habit.id, LocalDate.now(), 5)
        assertEquals(500L, db.xpLedger().total("local-user"))
        assertEquals(1, db.queryLedgerCountForTest())

        repository.setHabitProgress(habit.id, LocalDate.now(), 10)
        assertEquals(1_000L, db.xpLedger().total("local-user"))
        assertEquals(2, db.queryLedgerCountForTest())

        repository.setHabitProgress(habit.id, LocalDate.now(), 15)
        assertEquals(15, db.habits().progress(habit.id, LocalDate.now().toString())?.actualValue)
        assertEquals(1_000L, db.xpLedger().total("local-user"))
        assertEquals(2, db.queryLedgerCountForTest())

        repository.setHabitProgress(habit.id, LocalDate.now(), 5)
        assertEquals(500L, db.xpLedger().total("local-user"))
        assertEquals(3, db.queryLedgerCountForTest())
    }

    @Test fun questRewardIsGrantedOnceAndCanBeReversed() = runBlocking {
        repository.initialize()
        repository.addQuest("Тестовый квест", 25)
        val quest = db.quests().observeAll().first().single()

        repository.completeQuest(quest.id, true)
        repository.completeQuest(quest.id, true)
        assertEquals(2_500L, db.xpLedger().total("local-user"))
        assertEquals(1, db.queryLedgerCountForTest())

        repository.completeQuest(quest.id, false)
        assertEquals(0L, db.xpLedger().total("local-user"))
        assertEquals(2, db.queryLedgerCountForTest())
    }

    @Test fun completingQuestAgainAfterReversalCreatesNewLedgerRevision() = runBlocking {
        repository.initialize()
        repository.addQuest("Повторный квест", 10)
        val quest = db.quests().observeAll().first().single()

        repository.completeQuest(quest.id, true)
        repository.completeQuest(quest.id, false)
        repository.completeQuest(quest.id, true)

        assertEquals(1_000L, db.xpLedger().total("local-user"))
        assertEquals(3, db.queryLedgerCountForTest())
        assertEquals("COMPLETED", db.quests().find(quest.id)?.status)
    }

    @Test fun missingQuestDoesNotCreateLedgerEntry() = runBlocking {
        repository.initialize()
        assertThrows(NoSuchElementException::class.java) {
            runBlocking { repository.completeQuest("missing-quest", true) }
        }
        assertEquals(0, db.queryLedgerCountForTest())
    }


    @Test fun negativeHabitProgressIsRejectedBeforePersistence() = runBlocking {
        repository.initialize()
        repository.addHabit("Отрицательный прогресс", "COUNT", 10, "раз")
        val habit = db.habits().observeAll().first().single()
        val date = LocalDate.now()

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.setHabitProgress(habit.id, date, -1) }
        }
        assertEquals(null, db.habits().progress(habit.id, date.toString()))
        assertEquals(0, db.queryLedgerCountForTest())
    }

    @Test fun missingHabitIsNotSilentlyIgnored() = runBlocking {
        repository.initialize()
        assertThrows(NoSuchElementException::class.java) {
            runBlocking { repository.setHabitProgress("missing-habit", LocalDate.now(), 1) }
        }
        assertEquals(0, db.queryLedgerCountForTest())
    }

    @Test fun familyGoalRequiresSeparateConfirmation() = runBlocking {
        repository.addFamilyGoal("Уборка", 1)
        val goal = db.familyGoals().observeAll().first().single()

        repository.incrementFamilyGoal(goal.id)
        assertEquals("PENDING_CONFIRMATION", db.familyGoals().find(goal.id)?.status)

        repository.confirmFamilyGoalCompletion(goal.id)
        assertEquals("COMPLETED", db.familyGoals().find(goal.id)?.status)
    }
}

private suspend fun AppDatabase.queryLedgerCountForTest(): Int =
    xpLedger().countEntries()
