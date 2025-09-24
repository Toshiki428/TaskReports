package io.github.toshiki428.taskreports.ui

import androidx.lifecycle.ViewModel
import io.github.toshiki428.taskreports.MODE_INSERT
import io.github.toshiki428.taskreports.data.local.Report
import io.github.toshiki428.taskreports.data.repository.ReportRepository

class ReportEditViewModel(private val _repository: ReportRepository) : ViewModel() {
    var mode = MODE_INSERT
    var id = 0L
    var report: Report? = null

    /**
     * 主キーに該当する作業報告を取得するメソッド。
     */
    fun prepareReport() {
        report = _repository.getOneReport(id)
    }

    /**
     * 作業報告登録メソッド。
     */
    fun saveReport(): Boolean {
        // TODO: Repositoryの保存メソッドを呼び出す
        return false
    }

    /**
     * 作業報告削除メソッド
     */
    fun deleteReport(): Boolean {
        // TODO: Repositoryの削除メソッドを呼び出す
        return false
    }
}