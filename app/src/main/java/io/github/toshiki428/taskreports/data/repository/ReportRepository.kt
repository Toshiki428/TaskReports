package io.github.toshiki428.taskreports.data.repository

import android.app.Application
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import io.github.toshiki428.taskreports.CategoryMode
import io.github.toshiki428.taskreports.MODE_EDIT
import io.github.toshiki428.taskreports.MODE_INSERT
import io.github.toshiki428.taskreports.PREFS_KEY_LIST_CATEGORY
import io.github.toshiki428.taskreports.data.local.AppDatabase
import io.github.toshiki428.taskreports.data.local.Report
import io.github.toshiki428.taskreports.dataStore
import java.io.IOException
import java.time.LocalDateTime


/**
 * 作業報告に関するリポジトリクラス。
 *
 * @param application アプリケーションオブジェクト。
 */
class ReportRepository(application: Application) {
    private val _db: AppDatabase = AppDatabase.getDatabase(application)

    fun observeReportList(filterByCategory: CategoryMode? = null): Flow<List<Report>> {
        val reportDAO = _db.reportDAO()
        val reports = when (filterByCategory) {
            null -> reportDAO.findAll()
            else -> reportDAO.findByCategory(filterByCategory)
        }

        return reports
    }

    fun observeReportById(id: Long): Flow<Report?> {
        val reportDAO = _db.reportDAO()
        return reportDAO.findByPK(id)
    }

    suspend fun saveReport(mode: Int, report: Report): Boolean {
        val reportDAO = _db.reportDAO()
        var result = false

        val now = LocalDateTime.now()

        val newReport = if(mode == MODE_EDIT) {
            val originalReport = observeReportById(report.id).first()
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

    val listCategoryFlow: Flow<CategoryMode?> = application.dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            val categoryCode = preferences[PREFS_KEY_LIST_CATEGORY] ?: 0
            CategoryMode.findByCode(categoryCode)
        }
}