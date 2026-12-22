package com.jiaowen.app.data

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.jiaowen.app.data.db.HistoryDatabase
import com.jiaowen.app.data.db.HistoryEntity
import com.jiaowen.app.data.db.HistoryRepository
import com.jiaowen.app.domain.CupFace
import com.jiaowen.app.domain.TossSource
import com.jiaowen.app.domain.Verdict
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryDatabaseTest {

    private lateinit var database: HistoryDatabase
    private lateinit var repository: HistoryRepository

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, HistoryDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = HistoryRepository(database.historyDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun add_trimsQuestionAndDerivesFacesAndVerdict() = runBlocking {
        val record = repository.add(
            question = "  此事可成否？ ",
            facesMask = 3, // 阳阳阴 → 一阴二阳 → 圣杯
            source = TossSource.SENSOR,
            createdAt = 1_700_000_000_000L,
        )

        assertTrue(record.id > 0L)
        assertEquals("此事可成否？", record.question)
        assertEquals(listOf(CupFace.YANG, CupFace.YANG, CupFace.YIN), record.faces)
        assertEquals(Verdict.SHENG, record.verdict)
        assertEquals("圣杯", record.reading.verdict.title)
        assertEquals(TossSource.SENSOR, record.source)
        assertFalse(record.isFavorite)

        val all = repository.observeAll().first()
        assertEquals(1, all.size)
        assertEquals(record, all.single())
    }

    @Test
    fun favorites_sortFirstAndCanBeToggledBack() = runBlocking {
        val older = repository.add("较早的一卦", 0, TossSource.MANUAL, 1_000L)
        val newer = repository.add("较新的一卦", 7, TossSource.SENSOR, 2_000L)

        assertEquals(listOf(newer.id, older.id), repository.observeAll().first().map { it.id })

        repository.setFavorite(older.id, true)
        val withFavorite = repository.observeAll().first()
        assertEquals(listOf(older.id, newer.id), withFavorite.map { it.id })
        assertTrue(withFavorite.first().isFavorite)
        assertFalse(withFavorite.last().isFavorite)

        repository.setFavorite(older.id, false)
        assertEquals(listOf(newer.id, older.id), repository.observeAll().first().map { it.id })
    }

    @Test
    fun deleteById_andClear_removeRecords() = runBlocking {
        val first = repository.add("第一卦", 5, TossSource.MANUAL, 1_000L)
        val second = repository.add("第二卦", 6, TossSource.SENSOR, 2_000L)

        repository.delete(first.id)
        assertEquals(listOf(second.id), repository.observeAll().first().map { it.id })

        repository.clear()
        assertTrue(repository.observeAll().first().isEmpty())
        assertEquals(0, database.historyDao().count())
    }

    @Test
    fun unknownStoredSourceFallsBackToManual() = runBlocking {
        val id = database.historyDao().insert(
            HistoryEntity(
                question = "来源损坏的记录",
                facesMask = 1,
                source = "LEGACY_UNKNOWN",
                createdAt = 3_000L,
            ),
        )
        val record = repository.observeAll().first().single { it.id == id }
        assertEquals(TossSource.MANUAL, record.source)
        assertEquals(Verdict.YIN, record.verdict)
    }

    @Test
    fun findById_returnsInsertedRow() = runBlocking {
        val id = database.historyDao().insert(
            HistoryEntity(
                question = "按编号查找",
                facesMask = 2,
                source = "SENSOR",
                createdAt = 4_000L,
                isFavorite = true,
            ),
        )
        val entity = database.historyDao().findById(id)
        assertEquals("按编号查找", entity?.question)
        assertEquals(2, entity?.facesMask)
        assertTrue(entity?.isFavorite == true)
    }
}
