package com.jiaowen.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(entities = [HistoryEntity::class], version = 3, exportSchema = true)
abstract class HistoryDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        const val NAME = "jiaowen.db"

        /**
         * v1 → v2：新增收藏列，历史数据保留且默认未收藏。
         */
        val MIGRATION_1_2: Migration = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE history ADD COLUMN is_favorite INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * v2 → v3：筊杯由三枚简化玩法改为传统一对两枚。
         *
         * 旧掩码 0..7 按「卦象不变」映射为 0..3：
         * - 旧 0/1/2/4（阴杯，含三阴与二阴一阳）→ 0（阴阴）；
         * - 旧 3/5/6（圣杯，一阴二阳）→ 1 或 2（一阴一阳）；
         * - 旧 7（阳杯，三阳）→ 3（阳阳）。
         *
         * 这是有损映射（逐枚筊面细节无法从旧数据恢复），但每条历史的卦象、解读与分享文本保持一致。
         */
        val MIGRATION_2_3: Migration = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    UPDATE history SET faces_mask = CASE faces_mask
                        WHEN 0 THEN 0
                        WHEN 1 THEN 0
                        WHEN 2 THEN 0
                        WHEN 3 THEN 1
                        WHEN 4 THEN 0
                        WHEN 5 THEN 1
                        WHEN 6 THEN 2
                        WHEN 7 THEN 3
                        ELSE 0
                    END
                    """.trimIndent(),
                )
            }
        }

        /** 数据库只通过显式迁移升级，构建代码中不存在任何 destructive migration 兜底。 */
        val ALL_MIGRATIONS: Array<Migration> = arrayOf(MIGRATION_1_2, MIGRATION_2_3)
    }
}
