package io.github.toshiki428.taskreports.ui

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import io.github.toshiki428.taskreports.MODE_INSERT
import io.github.toshiki428.taskreports.R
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

    var logicTimeFromError: Int? = null
    var logicTimeToError: Int? = null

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
        validateTimeFrom()
        validateTimeTo()
    }

    /**
     * TimePickerDialogで時間が選択されたとき、tempTimeFromを更新するメソッド
     */
    fun onTimeFromSelected(time: LocalTime) {
        tempTimeFrom = time
        validateTimeFrom()
        validateTimeTo()
    }

    /**
     * TimePickerDialogで時間が選択されたとき、tempTimeToを更新するメソッド
     */
    fun onTimeToSelected(time: LocalTime) {
        tempTimeTo = time
        validateTimeTo()
    }

    @SuppressLint("NewApi")
    private fun validateTimeFrom() {
        logicTimeFromError = null
        val now = LocalTime.now()
        val today = LocalDate.now()

        if (tempTimeFrom != null) {
            val timeFrom = tempTimeFrom!!
            if (tempDate.isEqual(today)) {
                if (timeFrom.isAfter(now)) {
                    logicTimeFromError = R.string.error_time_from_in_future
                }
            }
        }
    }

    @SuppressLint("NewApi")
    private fun validateTimeTo() {
        logicTimeToError = null
        val now = LocalTime.now()
        val today = LocalDate.now()

        if (tempTimeTo != null) {
            val timeTo = tempTimeTo!!
            if (tempDate.isEqual(today)) {
                if (timeTo.isAfter(now)) {
                    logicTimeToError = R.string.error_time_from_in_future
                }
            }

            if (tempTimeFrom != null) {
                if (timeTo.isBefore(tempTimeFrom)) {
                    logicTimeToError = R.string.error_time_to_before_from
                }
            }
        }
    }

}