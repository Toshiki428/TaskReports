package io.github.toshiki428.taskreports.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import io.github.toshiki428.taskreports.CategoryMode
import io.github.toshiki428.taskreports.MODE_INSERT
import io.github.toshiki428.taskreports.R
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import io.github.toshiki428.taskreports.data.local.Report
import io.github.toshiki428.taskreports.data.repository.ReportRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class ReportEditViewModel(private val _repository: ReportRepository) : ViewModel() {
    var mode = MODE_INSERT
    var id = 0L

    private val _date = MutableStateFlow(LocalDate.now())
    val date: StateFlow<LocalDate> = _date.asStateFlow()

    private val _timeFrom = MutableStateFlow<LocalTime?>(null)
    val timeFrom: StateFlow<LocalTime?> = _timeFrom.asStateFlow()

    private val _timeTo = MutableStateFlow<LocalTime?>(null)
    val timeTo: StateFlow<LocalTime?> = _timeTo.asStateFlow()

    private val _category = MutableStateFlow<CategoryMode?>(null)
    val category: StateFlow<CategoryMode?> = _category.asStateFlow()

    private val _content = MutableStateFlow("")
    val content: StateFlow<String> = _content.asStateFlow()

    private val _timeFromIsTouched = MutableStateFlow(false)
    private val _timeToIsTouched = MutableStateFlow(false)
    private val _categoryIsTouched = MutableStateFlow(false)
    private val _contentIsTouched = MutableStateFlow(false)

    val timeFromErrorFlow: Flow<Int?> = combine(timeFrom, date, _timeFromIsTouched) { time, date, isTouched ->
        if (isTouched && !isTimeFromValid(time, date)) {
            if (time == null) {
                R.string.error_field_required_time_from
            } else {
                R.string.error_time_from_in_future
            }
        } else {
            null
        }
    }

    val timeToErrorFlow: Flow<Int?> = combine(timeTo, timeFrom, date, _timeToIsTouched) { timeTo, timeFrom, date, isTouched ->
        if (isTouched && !isTimeToValid(timeTo, timeFrom, date)) {
            if (timeTo == null) {
                R.string.error_field_required_time_to
            } else if (date.isEqual(LocalDate.now()) && timeTo.isAfter(LocalTime.now())) {
                R.string.error_time_from_in_future
            } else {
                R.string.error_time_to_before_from
            }
        } else {
            null
        }
    }

    val categoryErrorFlow: Flow<Int?> = combine(category, _categoryIsTouched) { category, isTouched ->
        if (isTouched && !isCategoryValid(category)) {
            R.string.error_field_required_category
        } else {
            null
        }
    }

    val contentErrorFlow: Flow<Int?> = combine(content, _contentIsTouched) { content, isTouched ->
        if (isTouched && !isContentValid(content)) {
            R.string.error_field_required_content
        } else {
            null
        }
    }

    val isSaveEnableFlow: Flow<Boolean> = combine(
        date,
        timeFrom,
        timeTo,
        category,
        content
    ) { date, timeFrom, timeTo, category, content ->
        isTimeFromValid(timeFrom, date) &&
                isTimeToValid(timeTo, timeFrom, date) &&
                isCategoryValid(category) &&
                isContentValid(content)
    }

    val timeFromErrorStateFlow: StateFlow<Int?> = timeFromErrorFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val timeToErrorStateFlow: StateFlow<Int?> = timeToErrorFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val categoryErrorStateFlow: StateFlow<Int?> = categoryErrorFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val contentErrorStateFlow: StateFlow<Int?> = contentErrorFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = null
    )

    val isSaveEnableStateFlow: StateFlow<Boolean> = isSaveEnableFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    fun onDateSelected(date: LocalDate) {
        _date.value = date
    }

    fun onTimeFromSelected(time: LocalTime) {
        _timeFrom.value = time
    }

    fun onTimeToSelected(time: LocalTime) {
        _timeTo.value = time
    }

    fun onCategoryChanged(category: CategoryMode?) {
        _category.value = category
    }

    fun onContentChanged(content: String) {
        _content.value = content
    }

    fun onTimeFromFocusChanged() {
        _timeFromIsTouched.value = true
    }

    fun onTimeToFocusChanged() {
        _timeToIsTouched.value = true
    }

    fun onCategoryFocusChanged() {
        _categoryIsTouched.value = true
    }

    fun onContentFocusChanged() {
        _contentIsTouched.value = true
    }

    /**
     * 編集モードの場合、既存のレポートを読み込んでStateFlowを初期化する
     */
    suspend fun prepareReport() {
        val report = _repository.observeReportById(id).first()
        if (report != null) {
            _date.value = report.date
            _timeFrom.value = report.timeFrom
            _timeTo.value = report.timeTo
            _category.value = report.category
            _content.value = report.content
        }
    }

    /**
     * 作業報告登録メソッド。
     */
    suspend fun saveReport(): Boolean {
        val newReport = Report(
            id = id,
            date = _date.value,
            timeFrom = _timeFrom.value!!,
            timeTo = _timeTo.value!!,
            content = _content.value,
            category = _category.value!!,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now(),
        )
        return _repository.saveReport(mode, newReport)
    }

    /**
     * 作業報告削除メソッド
     */
    suspend fun deleteReport(): Boolean {
        val report = _repository.observeReportById(id).first()
        if (report != null) {
            return _repository.deleteReport(report)
        }
        return false
    }

    private fun isContentValid(content: String): Boolean {
        return content.isNotBlank()
    }

    private fun isCategoryValid(category: CategoryMode?): Boolean {
        return category != null
    }

    private fun isTimeFromValid(time: LocalTime?, date: LocalDate): Boolean {
        return when {
            time == null -> false
            date.isEqual(LocalDate.now()) && time.isAfter(LocalTime.now()) -> false
            else -> true
        }
    }

    private fun isTimeToValid(timeTo: LocalTime?, timeFrom: LocalTime?, date: LocalDate): Boolean {
        return when {
            timeTo == null -> false
            date.isEqual(LocalDate.now()) && timeTo.isAfter(LocalTime.now()) -> false
            timeFrom != null && timeTo.isBefore(timeFrom) -> false
            else -> true
        }
    }
}