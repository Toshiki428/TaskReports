package io.github.toshiki428.taskreports.ui

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.Flow
import io.github.toshiki428.taskreports.data.local.Report
import io.github.toshiki428.taskreports.data.repository.ReportRepository

class ReportListViewModel(private val _repository: ReportRepository) : ViewModel() {
    var reportListFlow: Flow<List<Report>> = _repository.getAllReportsFlow()
}