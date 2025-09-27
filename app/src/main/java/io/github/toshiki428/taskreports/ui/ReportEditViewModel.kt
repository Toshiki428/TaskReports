package io.github.toshiki428.taskreports.ui

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import io.github.toshiki428.taskreports.CategoryMode
import io.github.toshiki428.taskreports.MODE_INSERT
import io.github.toshiki428.taskreports.R
import io.github.toshiki428.taskreports.data.local.Report
import io.github.toshiki428.taskreports.data.repository.ReportRepository
import java.time.LocalDate
import java.time.LocalDateTime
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
    var tempCategory: CategoryMode? = null
    var tempContent: String = ""

    var logicTimeFromError: Int? = null
    var logicTimeToError: Int? = null

    var requiredTimeFromError: Int? = null
    var requiredTimeToError: Int? = null
    var requiredCategoryError: Int? = null
    var requiredContentError: Int? = null

    /**
     * 主キーに該当する作業報告を取得するメソッド。
     */
    suspend fun prepareReport() {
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
    suspend fun saveReport(): Boolean {
        if (validateAllFields()) {
            @SuppressLint("NewApi")
            val newReport = Report(
                id = id,
                date = tempDate,
                timeFrom = tempTimeFrom!!,
                timeTo = tempTimeTo!!,
                content = tempContent,
                category = tempCategory!!,
                createdAt = LocalDateTime.now(),
                updatedAt = LocalDateTime.now(),
            )
            return _repository.saveReport(mode, newReport)
        }

        return false
    }

    /**
     * 作業報告削除メソッド
     */
    suspend fun deleteReport(): Boolean {
        if (report != null) {
            return _repository.deleteReport(report!!)
        }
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

    /**
     * 作業種類の変更をViewModelに反映するメソッド
     */
    fun onCategoryChanged(category: CategoryMode?) {
        tempCategory = category
    }

    /**
     * 作業内容の変更をViewModelに反映するメソッド
     */
    fun onContentChanged(content: String) {
        tempContent = content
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

    private fun validateAllFields(): Boolean {
        requiredTimeFromError = if (tempTimeFrom == null) R.string.error_field_required_time_from else null
        requiredTimeToError = if (tempTimeTo == null) R.string.error_field_required_time_to else null
        requiredCategoryError = if (tempCategory == null) R.string.error_field_required_category else null
        requiredContentError = if (tempContent.isBlank()) R.string.error_field_required_content else null

        return requiredTimeFromError == null &&
                requiredTimeToError == null &&
                requiredCategoryError == null &&
                requiredContentError == null &&
                logicTimeFromError == null &&
                logicTimeToError == null
    }
}