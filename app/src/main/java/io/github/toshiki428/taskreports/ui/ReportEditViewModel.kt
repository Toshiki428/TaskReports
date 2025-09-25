package io.github.toshiki428.taskreports.ui

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import io.github.toshiki428.taskreports.MODE_INSERT
import io.github.toshiki428.taskreports.data.local.Report
import io.github.toshiki428.taskreports.data.repository.ReportRepository
import java.time.LocalDate
import java.time.LocalTime

class ReportEditViewModel(private val _repository: ReportRepository) : ViewModel() {
    var mode = MODE_INSERT
    var id = 0L
    var report: Report? = null

    @SuppressLint("NewApi")
    var tempDate: LocalDate = LocalDate.now()
    @SuppressLint("NewApi")
    var tempTimeFrom: LocalTime? = null
    @SuppressLint("NewApi")
    var tempTimeTo: LocalTime? = null

    /**
     * 主キーに該当する作業報告を取得するメソッド。
     */
    fun prepareReport() {
        report = _repository.getOneReport(id)
        if (report != null) {
            val r = report!!
            tempDate = r.date
            tempTimeFrom = r.timeFrom
            tempTimeTo = r.timeTo
        }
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

    /**
     * DatePickerDialogで日付が選択されたとき、tempDateを更新するメソッド
     */
    fun onDateSelected(date: LocalDate) {
        tempDate = date
    }

    /**
     * TimePickerDialogで時間が選択されたとき、tempTimeFromを更新するメソッド
     */
    fun onTimeFromSelected(time: LocalTime) {
        tempTimeFrom = time
    }

    /**
     * TimePickerDialogで時間が選択されたとき、tempTimeToを更新するメソッド
     */
    fun onTimeToSelected(time: LocalTime) {
        tempTimeTo = time
    }
}