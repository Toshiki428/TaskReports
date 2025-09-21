package io.github.toshiki428.taskreports.data.repository

import android.annotation.SuppressLint
import android.app.Application
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import io.github.toshiki428.taskreports.CategoryMode
import io.github.toshiki428.taskreports.data.local.Report
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime


/**
 * 作業報告に関するリポジトリクラス。
 *
 * @param application アプリケーションオブジェクト。
 */
class ReportRepository(application: Application) {
    @SuppressLint("NewApi") // 警告抑制
    fun getReportsFlow(listCategory: CategoryMode?): Flow<List<Report>> {
        // TODO: 後でRoomやDataStoreの実装に置き換える
        val mockReports = listOf(
            Report(
                id = 1L,
                date = LocalDate.of(2025, 9, 21),
                timeFrom = LocalTime.of(9, 0),
                timeTo = LocalTime.of(12, 0),
                content = "プロジェクトの要件定義とスケジュールの策定",
                category = CategoryMode.CUSTOMER_SUPPORT,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            ),
            Report(
                id = 2L,
                date = LocalDate.of(2025, 9, 21),
                timeFrom = LocalTime.of(13, 0),
                timeTo = LocalTime.of(17, 30),
                content = "画面AのUIコンポーネント実装とAPI連携",
                category = CategoryMode.IMPLEMENTATION,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            ),
            Report(
                id = 3L,
                date = LocalDate.of(2025, 9, 20),
                timeFrom = LocalTime.of(10, 0),
                timeTo = LocalTime.of(11, 30),
                content = "単体テストの計画とテストケースの作成",
                category = CategoryMode.DESIGN,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            ),
            Report(
                id = 4L,
                date = LocalDate.of(2025, 9, 20),
                timeFrom = LocalTime.of(14, 0),
                timeTo = LocalTime.of(16, 0),
                content = "ユーザーマニュアルの草稿作成",
                category = CategoryMode.DOCUMENTATION,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            ),
            Report(
                id = 5L,
                date = LocalDate.of(2025, 9, 19),
                timeFrom = LocalTime.of(9, 30),
                timeTo = LocalTime.of(18, 0),
                content = "機能Bのバックエンドロジックとデータベース設計",
                category = CategoryMode.DESIGN,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now()
            )
        )

        val reportsFlow = flow {
            emit(mockReports)
        }

        return reportsFlow.map { reports ->
            if (listCategory == null) {
                reports
            }
            else {
                reports.filter { it.category == listCategory }
            }
        }
    }

}