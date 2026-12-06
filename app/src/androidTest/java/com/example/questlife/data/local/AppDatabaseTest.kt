package com.example.questlife.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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

    @Test fun profileAndLedgerPersistInDatabase() = runBlocking {
        db.profiles().insert(UserProfileEntity("local-user", "Игрок", 1L))
        db.xpLedger().append(
            XpLedgerEntity("entry-1", "local-user", "TASK", "task-1", 500L, "CREDIT", "idem-1", 1, """{"targetUnits":500}""", 2L)
        )
        assertNotNull(db.profiles().observe().first())
        assertEquals(500L, db.xpLedger().total("local-user"))
    }
}
