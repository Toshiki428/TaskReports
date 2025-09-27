package io.github.toshiki428.taskreports.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import io.github.toshiki428.taskreports.CategoryMode
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * 作業報告を表すデータクラス。
 *
 * @property id データベースでの一意な識別子。
 * @property date 報告書を作成した日付。
 * @property timeFrom 作業開始時刻。
 * @property timeTo 作業終了時刻。
 * @property content 作業内容の詳細。
 * @property category 作業の種類を示すカテゴリID。
 * @property createdAt 報告書が作成された日時。
 * @property updatedAt 報告書が最後に更新された日時。
 */
@Entity(tableName = "reports")
data class Report (
    @PrimaryKey(autoGenerate = true)
    val id: Long,
    val date: LocalDate,
    val timeFrom: LocalTime,
    val timeTo: LocalTime,
    val content: String,
    val category: CategoryMode,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
)