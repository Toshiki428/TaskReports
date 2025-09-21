package io.github.toshiki428.taskreports.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import io.github.toshiki428.taskreports.data.repository.ReportRepository

class ReportViewModelFactory(private val application: Application): ViewModelProvider.Factory {
    // repositoryプロパティが初めて使われたときにインスタンス生成
    private val repository: ReportRepository by lazy {
        ReportRepository(application)
    }

    override fun <T: ViewModel> create(modelClass: Class<T>): T {
        // Repositoryを注入したViewModelインスタンスを返す
        return when {
            modelClass.isAssignableFrom(ReportListViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST") // 不必要なコンパイラ警告を消す
                ReportListViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ReportDetailViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                ReportDetailViewModel(repository) as T
            }
            modelClass.isAssignableFrom(ReportEditViewModel::class.java) -> {
                @Suppress("UNCHECKED_CAST")
                ReportEditViewModel(repository) as T
            }
            else -> throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}