package io.github.toshiki428.taskreports.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow
import io.github.toshiki428.taskreports.CategoryMode

@Dao
interface ReportDAO {
    /**
     * 全ての作業報告を取得
     */
    @Query("SELECT * FROM reports ORDER BY date DESC")
    fun findAll(): Flow<List<Report>>

    /**
     * カテゴリで絞り込み
     */
    @Query("SELECT * FROM reports WHERE category = :category ORDER BY date DESC")
    fun findByCategory(category: CategoryMode): Flow<List<Report>>

    /**
     * 主キーで絞り込み
     */
    @Query("SELECT * FROM reports WHERE id = :id")
    suspend fun findByPK(id: Long): Report?

    /**
     * 新規登録
     */
    @Insert
    suspend fun insert(report: Report): Long

    /**
     * 更新
     */
    @Update
    suspend fun update(report: Report): Int

    /**
     * 削除
     */
    @Delete
    suspend fun delete(report: Report): Int
}