package io.github.toshiki428.taskreports.ui

import androidx.lifecycle.ViewModel
import io.github.toshiki428.taskreports.data.local.Report
import io.github.toshiki428.taskreports.data.repository.ReportRepository

class ReportDetailViewModel(private val _repository: ReportRepository) : ViewModel() {
    var id = 0L
    var report: Report? = null

    /**
     * 主キーに該当する作業報告を取得するメソッド。
     */
    suspend fun prepareReport() {
        report = _repository.getOneReport(id)
    }
}