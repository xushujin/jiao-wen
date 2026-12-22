package com.jiaowen.app.data

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.jiaowen.app.data.db.HistoryDatabase
import com.jiaowen.app.domain.JiaobeiRules
import com.jiaowen.app.domain.Verdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryDatabaseMigrationTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        HistoryDatabase::class.java,
    )

    @Test
    fun migrate1To2_preservesExistingRowsAndDefaultsFavoriteToZero() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                """
                INSERT INTO history (question, faces_mask, source, created_at)
                VALUES ('旧版卦历：此行顺遂否？', 3, 'SENSOR', 1700000000000)
                """.trimIndent(),
            )
            execSQL(
                """
                INSERT INTO history (question, faces_mask, source, created_at)
                VALUES ('旧版卦历：此事可成否？', 7, 'MANUAL', 1700000060000)
                """.trimIndent(),
            )
            close()
        }

        val migrated: SupportSQLiteDatabase =
            helper.runMigrationsAndValidate(TEST_DB, 2, true, HistoryDatabase.MIGRATION_1_2)

        migrated.query(
            "SELECT question, faces_mask, source, created_at, is_favorite FROM history ORDER BY id ASC",
        ).use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("旧版卦历：此行顺遂否？", cursor.getString(0))
            assertEquals(3, cursor.getInt(1))
            assertEquals("SENSOR", cursor.getString(2))
            assertEquals(1_700_000_000_000L, cursor.getLong(3))
            assertEquals(0, cursor.getInt(4))

            assertTrue(cursor.moveToNext())
            assertEquals("旧版卦历：此事可成否？", cursor.getString(0))
            assertEquals(7, cursor.getInt(1))
            assertEquals("MANUAL", cursor.getString(2))
            assertEquals(1_700_000_060_000L, cursor.getLong(3))
            assertEquals(0, cursor.getInt(4))

            assertFalse(cursor.moveToNext())
        }
        migrated.close()
    }

    @Test
    fun migratedDatabase_acceptsFavoriteUpdatesAndNewRows() {
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                """
                INSERT INTO history (question, faces_mask, source, created_at)
                VALUES ('迁移前的卦', 5, 'MANUAL', 1700000000000)
                """.trimIndent(),
            )
            close()
        }

        val migrated = helper.runMigrationsAndValidate(TEST_DB, 2, true, HistoryDatabase.MIGRATION_1_2)
        migrated.execSQL("UPDATE history SET is_favorite = 1 WHERE question = '迁移前的卦'")
        migrated.execSQL(
            """
            INSERT INTO history (question, faces_mask, source, created_at, is_favorite)
            VALUES ('迁移后的卦', 6, 'SENSOR', 1800000000000, 0)
            """.trimIndent(),
        )
        migrated.query("SELECT COUNT(*), SUM(is_favorite) FROM history").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals(2, cursor.getInt(0))
            assertEquals(1, cursor.getInt(1))
        }
        migrated.close()
    }

    @Test
    fun migrate2To3_mapsOldThreeCupMasksToTwoCupVerdicts() {
        helper.createDatabase(TEST_DB, 2).apply {
            (0..7).forEachIndexed { index, oldMask ->
                execSQL(
                    """
                    INSERT INTO history (question, faces_mask, source, created_at, is_favorite)
                    VALUES ('旧三筊-$oldMask', $oldMask, 'MANUAL', ${1_700_000_000_000L + index}, 0)
                    """.trimIndent(),
                )
            }
            close()
        }

        val migrated = helper.runMigrationsAndValidate(TEST_DB, 3, true, HistoryDatabase.MIGRATION_2_3)
        val expectedMasks = listOf(0, 0, 0, 1, 0, 1, 2, 3)
        val oldVerdicts = listOf(
            Verdict.YIN, Verdict.YIN, Verdict.YIN, Verdict.SHENG,
            Verdict.YIN, Verdict.SHENG, Verdict.SHENG, Verdict.YANG,
        )

        migrated.query("SELECT question, faces_mask, is_favorite FROM history ORDER BY id ASC").use { cursor ->
            var index = 0
            while (cursor.moveToNext()) {
                assertEquals("旧三筊-$index", cursor.getString(0))
                assertEquals("旧 mask=$index", expectedMasks[index], cursor.getInt(1))
                assertEquals(0, cursor.getInt(2))
                index++
            }
            assertEquals(8, index)
        }
        expectedMasks.forEachIndexed { oldMask, newMask ->
            assertEquals("旧 mask=$oldMask 的卦象应保留", oldVerdicts[oldMask], JiaobeiRules.verdictForMask(newMask))
        }
        migrated.close()
    }

    private companion object {
        const val TEST_DB = "migration-test.db"
    }
}
