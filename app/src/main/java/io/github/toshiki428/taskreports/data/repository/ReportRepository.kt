package io.github.toshiki428.taskreports.data.repository

import android.annotation.SuppressLint
import android.app.Application
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import io.github.toshiki428.taskreports.CategoryMode
import io.github.toshiki428.taskreports.MODE_EDIT
import io.github.toshiki428.taskreports.MODE_INSERT
import io.github.toshiki428.taskreports.data.local.AppDatabase
import io.github.toshiki428.taskreports.data.local.Report
import java.time.LocalDateTime


/**
 * 作業報告に関するリポジトリクラス。
 *
 * @param application アプリケーションオブジェクト。
 */
class ReportRepository(application: Application) {
    private val _db: AppDatabase = AppDatabase.getDatabase(application)

    fun getReportsFlow(listCategory: CategoryMode?): Flow<List<Report>> {
        val reportDAO = _db.reportDAO()
        val reports = when (listCategory) {
            null -> reportDAO.findAll()
            else -> reportDAO.findByCategory(listCategory)
        }

        return reports
    }

    suspend fun getOneReport(id: Long): Report? {
        val reportDAO = _db.reportDAO()
        return reportDAO.findByPK(id)
    }

    suspend fun saveReport(mode: Int, report: Report): Boolean {
        val reportDAO = _db.reportDAO()
        var result = false

        @SuppressLint("NewApi")
        val now = LocalDateTime.now()

        val newReport = if(mode == MODE_EDIT) {
            val originalReport = getOneReport(report.id)
            if (originalReport == null) {
                return false
            }
            report.copy(
                createdAt = originalReport.createdAt,
                updatedAt = now
            )
        } else {
            report.copy(createdAt = now, updatedAt = now)
        }

        if (mode == MODE_INSERT) {
            val insertedId = reportDAO.insert(newReport)
            if(insertedId >= 1) {
                result = true
            }
        }
        else {
            val updateResult = reportDAO.update(newReport)
            if(updateResult == 1) {
                result = true
            }
        }

        return result
    }

    suspend fun deleteReport(report: Report): Boolean {
        val reportDAO = _db.reportDAO()
        var result = false

        if (reportDAO.delete(report) == 1) {
            result = true
        }
        return result
    }
}