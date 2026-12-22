package com.jiaowen.app.data.db

import com.jiaowen.app.domain.CupFace
import com.jiaowen.app.domain.JiaobeiRules
import com.jiaowen.app.domain.Reading
import com.jiaowen.app.domain.TossSource
import com.jiaowen.app.domain.Verdict
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** 界面使用的卦历记录：筊面、卦象与解读均由掩码实时推导，避免重复存储造成不一致。 */
data class HistoryRecord(
    val id: Long,
    val question: String,
    val facesMask: Int,
    val source: TossSource,
    val createdAt: Long,
    val isFavorite: Boolean,
) {
    val faces: List<CupFace> get() = JiaobeiRules.facesFromMask(facesMask)
    val verdict: Verdict get() = JiaobeiRules.verdictForMask(facesMask)
    val reading: Reading get() = JiaobeiRules.readingForMask(facesMask)
}

class HistoryRepository(private val dao: HistoryDao) {
    fun observeAll(): Flow<List<HistoryRecord>> =
        dao.observeAll().map { entities -> entities.map(HistoryEntity::toRecord) }

    suspend fun add(
        question: String,
        facesMask: Int,
        source: TossSource,
        createdAt: Long,
    ): HistoryRecord {
        require(question.isNotBlank()) { "问题不能为空" }
        val entity = HistoryEntity(
            question = question.trim(),
            facesMask = facesMask,
            source = source.name,
            createdAt = createdAt,
            isFavorite = false,
        )
        val id = dao.insert(entity)
        return entity.copy(id = id).toRecord()
    }

    suspend fun setFavorite(id: Long, favorite: Boolean) {
        dao.setFavorite(id, favorite)
    }

    suspend fun delete(id: Long) {
        dao.deleteById(id)
    }

    suspend fun clear() {
        dao.clear()
    }
}

internal fun HistoryEntity.toRecord(): HistoryRecord = HistoryRecord(
    id = id,
    question = question,
    facesMask = facesMask,
    source = runCatching { TossSource.valueOf(source) }.getOrDefault(TossSource.MANUAL),
    createdAt = createdAt,
    isFavorite = isFavorite,
)
