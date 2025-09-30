package io.github.toshiki428.taskreports.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import io.github.toshiki428.taskreports.data.local.Report
import io.github.toshiki428.taskreports.data.repository.ReportRepository

class ReportListViewModel(private val _repository: ReportRepository) : ViewModel() {
    val listCategoryFlow = _repository.listCategoryFlow

    val reportListFlow: Flow<List<Report>> = listCategoryFlow.flatMapLatest { category ->
        _repository.observeReportList(category)
    }
}