package io.github.toshiki428.taskreports.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import io.github.toshiki428.taskreports.data.local.Report
import io.github.toshiki428.taskreports.data.repository.ReportRepository

class ReportDetailViewModel(private val _repository: ReportRepository) : ViewModel() {
    private val _reportId = MutableStateFlow(0L)

    val currentReportId: Long
        get() = _reportId.value

    val reportFlow: Flow<Report?> = _reportId.flatMapLatest { id ->
        _repository.observeReportById(id)
    }

    /**
     * 表示するレポートのIDをセットするメソッド。
     * これを呼び出すと、reportFlowが新しいデータを発行する。
     */
    fun setReportId(id: Long) {
        _reportId.value = id
    }
}