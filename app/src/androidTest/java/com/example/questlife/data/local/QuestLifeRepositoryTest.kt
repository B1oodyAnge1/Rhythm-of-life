package com.example.questlife.data.local

import android.content.Context
import androidx.room.Room
import androidx.room.withTransaction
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
        val date = LocalDate.now()

        repository.setHabitProgress(habit.id, date, 5)
        repository.setHabitProgress(habit.id, date, 5)
        assertEquals(500L, db.xpLedger().total("local-user"))
        assertEquals(1, db.queryLedgerCountForTest())

        repository.setHabitProgress(habit.id, date, 10)
        assertEquals(1_000L, db.xpLedger().total("local-user"))
        assertEquals(2, db.queryLedgerCountForTest())

        repository.setHabitProgress(habit.id, date, 15)
        assertEquals(15, db.habits().progress(habit.id, date.toString())?.actualValue)
        assertEquals(1_000L, db.xpLedger().total("local-user"))
        assertEquals(2, db.queryLedgerCountForTest())

        repository.setHabitProgress(habit.id, date, 5)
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




    @Test fun unsupportedQuestStateIsRejectedWithoutLedgerChanges() = runBlocking {
        repository.initialize()
        db.quests().insert(
            QuestEntity(
                id = "expired-quest",
                title = "Истёкший квест",
                rewardXpUnits = 1_000L,
                status = "EXPIRED",
                createdAt = System.currentTimeMillis(),
                completedAt = null
            )
        )

        assertThrows(IllegalStateException::class.java) {
            runBlocking { repository.completeQuest("expired-quest", true) }
        }
        assertEquals("EXPIRED", db.quests().find("expired-quest")?.status)
        assertEquals(0, db.queryLedgerCountForTest())
    }

    @Test fun rewardFailureRollsBackQuestCompletionState() = runBlocking {
        repository.initialize()
        db.quests().insert(
            QuestEntity(
                id = "invalid-reward-quest",
                title = "Некорректная награда",
                rewardXpUnits = -1L,
                status = "ACTIVE",
                createdAt = System.currentTimeMillis(),
                completedAt = null
            )
        )

        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { repository.completeQuest("invalid-reward-quest", true) }
        }
        assertEquals("ACTIVE", db.quests().find("invalid-reward-quest")?.status)
        assertEquals(null, db.quests().find("invalid-reward-quest")?.completedAt)
        assertEquals(0, db.queryLedgerCountForTest())
    }

    @Test fun habitSnapshotMismatchDoesNotPersistProgressOrReward() = runBlocking {
        repository.initialize()
        repository.addHabit("Снимок цели", "COUNT", 10, "раз")
        val habit = db.habits().observeAll().first().single()
        val useCase = com.example.questlife.domain.habit.RecordHabitProgressUseCase(
            RoomHabitProgressGateway(db, "local-user")
        )
        val command = com.example.questlife.domain.habit.HabitProgressCommand(
            habitId = habit.id,
            periodId = LocalDate.now().toString(),
            localDate = LocalDate.now(),
            actualValue = 5,
            targetValue = 20,
            fullPeriodRewardUnits = habit.fullPeriodRewardUnits
        )

        assertThrows(IllegalStateException::class.java) {
            runBlocking { useCase(command) }
        }
        assertEquals(null, db.habits().progress(habit.id, command.localDate.toString()))
        assertEquals(0, db.queryLedgerCountForTest())
    }

    @Test fun rewardKeysDoNotCollideWhenSourcePartsContainSeparators() = runBlocking {
        repository.initialize()
        val rewards = RoomXpRewardGateway(db, "local-user")

        db.withTransaction {
            rewards.reconcile(sourceType = "A:B", sourceId = "C", targetUnits = 1L)
        }
        db.withTransaction {
            rewards.reconcile(sourceType = "A", sourceId = "B:C", targetUnits = 1L)
        }

        val entries = db.xpLedger().entriesForUser("local-user")
        assertEquals(2, entries.size)
        assertEquals(2L, db.xpLedger().total("local-user"))
        assertEquals(2, entries.map { it.idempotencyKey }.distinct().size)
    }

    @Test fun rewardSnapshotEscapesJsonStringValues() = runBlocking {
        repository.initialize()
        val sourceId = "source\"\\\nvalue"
        val rewards = RoomXpRewardGateway(db, "local-user")

        db.withTransaction {
            rewards.reconcile(sourceType = "TEST", sourceId = sourceId, targetUnits = 10L)
        }

        val entry = db.xpLedger().entriesForUser("local-user").single()
        val snapshot = org.json.JSONObject(entry.calculationSnapshot)
        assertEquals(sourceId, snapshot.getString("sourceId"))
    }

    @Test fun unsupportedTaskStateIsRejectedWithoutChangingTaskOrLedger() = runBlocking {
        repository.initialize()
        db.tasks().insert(
            TaskEntity(
                id = "archived-task",
                title = "Архивная задача",
                dueDate = null,
                priority = "LOW",
                status = "ARCHIVED",
                createdAt = System.currentTimeMillis(),
                completedAt = null
            )
        )

        assertThrows(IllegalStateException::class.java) {
            runBlocking { repository.setTaskCompleted("archived-task", true) }
        }
        assertEquals("ARCHIVED", db.tasks().find("archived-task")?.status)
        assertEquals(0, db.queryLedgerCountForTest())
    }

    @Test fun familyGoalAtIntegerLimitDoesNotOverflowOnIncrement() = runBlocking {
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

        val updated = db.familyGoals().find(goal.id)
        assertEquals(Int.MAX_VALUE, updated?.currentValue)
        assertEquals("PENDING_CONFIRMATION", updated?.status)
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
