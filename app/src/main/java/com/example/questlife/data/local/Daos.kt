package com.example.questlife.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProfileDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(profile: UserProfileEntity)
    @Query("SELECT * FROM user_profiles LIMIT 1")
    fun observe(): Flow<UserProfileEntity?>
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks WHERE status != 'DELETED' ORDER BY CASE priority WHEN 'HIGH' THEN 0 WHEN 'MEDIUM' THEN 1 WHEN 'LOW' THEN 2 ELSE 3 END, createdAt DESC")
    fun observeAll(): Flow<List<TaskEntity>>
    @Insert
    suspend fun insert(task: TaskEntity)
    @Query("SELECT * FROM tasks WHERE id = :id LIMIT 1")
    suspend fun find(id: String): TaskEntity?
    @Query("UPDATE tasks SET status = :status, completedAt = :completedAt WHERE id = :id")
    suspend fun setStatus(id: String, status: String, completedAt: Long?): Int
    @Query("UPDATE tasks SET status = 'DELETED' WHERE id = :id")
    suspend fun markDeleted(id: String): Int
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE status = 'ACTIVE' ORDER BY createdAt")
    fun observeAll(): Flow<List<HabitEntity>>
    @Insert
    suspend fun insert(habit: HabitEntity)
    @Query("SELECT * FROM habits WHERE id = :id LIMIT 1")
    suspend fun find(id: String): HabitEntity?
    @Query("UPDATE habits SET status = 'DELETED' WHERE id = :id AND status = 'ACTIVE'")
    suspend fun markDeleted(id: String): Int
    @Query("SELECT * FROM habit_progress WHERE habitId = :habitId AND localDate = :date LIMIT 1")
    suspend fun progress(habitId: String, date: String): HabitProgressEntity?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putProgress(progress: HabitProgressEntity)
    @Query("SELECT * FROM habit_progress WHERE localDate = :date")
    fun observeProgress(date: String): Flow<List<HabitProgressEntity>>
    @Query("SELECT * FROM habit_progress ORDER BY localDate DESC")
    fun observeHistory(): Flow<List<HabitProgressEntity>>
}

@Dao
interface QuestDao {
    @Query("SELECT * FROM quests ORDER BY CASE status WHEN 'ACTIVE' THEN 0 ELSE 1 END, createdAt DESC")
    fun observeAll(): Flow<List<QuestEntity>>
    @Insert
    suspend fun insert(quest: QuestEntity)
    @Query("SELECT * FROM quests WHERE id = :id LIMIT 1")
    suspend fun find(id: String): QuestEntity?
    @Query("UPDATE quests SET status = :status, completedAt = :completedAt WHERE id = :id")
    suspend fun setStatus(id: String, status: String, completedAt: Long?): Int
}

@Dao
interface FamilyGoalDao {
    @Query("SELECT * FROM family_goals ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<FamilyGoalEntity>>
    @Insert
    suspend fun insert(goal: FamilyGoalEntity)
    @Query("SELECT * FROM family_goals WHERE id = :id LIMIT 1")
    suspend fun find(id: String): FamilyGoalEntity?
    @Query("UPDATE family_goals SET currentValue = :value, status = :status WHERE id = :id")
    suspend fun updateProgress(id: String, value: Int, status: String)
}

@Dao
interface XpLedgerDao {
    @Insert
    suspend fun append(entry: XpLedgerEntity)
    @Query("SELECT COALESCE(SUM(xpUnits), 0) FROM xp_ledger WHERE userId = :userId")
    fun observeTotal(userId: String): Flow<Long>
    @Query("SELECT COALESCE(SUM(xpUnits), 0) FROM xp_ledger WHERE userId = :userId")
    suspend fun total(userId: String): Long
    @Query("SELECT COUNT(*) FROM xp_ledger")
    suspend fun countEntries(): Int
    @Query("SELECT COALESCE(SUM(xpUnits), 0) FROM xp_ledger WHERE userId = :userId AND sourceType = :sourceType AND sourceId = :sourceId")
    suspend fun netForSource(userId: String, sourceType: String, sourceId: String): Long
    @Query("SELECT COUNT(*) FROM xp_ledger WHERE userId = :userId AND sourceType = :sourceType AND sourceId = :sourceId")
    suspend fun countForSource(userId: String, sourceType: String, sourceId: String): Int
    @Query("SELECT * FROM xp_ledger WHERE userId = :userId ORDER BY occurredAt, id")
    suspend fun entriesForUser(userId: String): List<XpLedgerEntity>
}


@Dao
interface LifeAreaDao {
    @Query("SELECT * FROM life_areas ORDER BY sortOrder, createdAt")
    fun observeAll(): Flow<List<LifeAreaEntity>>
    @Insert
    suspend fun insert(area: LifeAreaEntity)
    @Query("SELECT COUNT(*) FROM life_areas")
    suspend fun count(): Int
}

@Dao
interface LifeGoalDao {
    @Query("SELECT * FROM life_goals ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<LifeGoalEntity>>
    @Insert
    suspend fun insert(goal: LifeGoalEntity)
    @Query("SELECT * FROM life_goals WHERE id = :id LIMIT 1")
    suspend fun find(id: String): LifeGoalEntity?
    @Query("UPDATE life_goals SET currentValue = :value, status = :status WHERE id = :id")
    suspend fun updateProgress(id: String, value: Int, status: String): Int
}
