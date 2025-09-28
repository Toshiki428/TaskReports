package io.github.toshiki428.taskreports

import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.DatePicker
import android.widget.TimePicker
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import io.github.toshiki428.taskreports.databinding.FragmentReportEditBinding
import io.github.toshiki428.taskreports.ui.ReportEditViewModel
import io.github.toshiki428.taskreports.ui.ReportViewModelFactory
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class ReportEditFragment : Fragment() {
    private val _reportEditViewModel: ReportEditViewModel by viewModels() {
        ReportViewModelFactory(requireActivity().application)
    }

    private var _fragmentReportEditBindingField: FragmentReportEditBinding? = null

    private val _fragmentReportEditBinding: FragmentReportEditBinding
        get() {
            return _fragmentReportEditBindingField!!
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _fragmentReportEditBindingField = FragmentReportEditBinding.inflate(inflater)
        return _fragmentReportEditBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val categoryStrings = listOf(
            getString(R.string.category_implementation),
            getString(R.string.category_meeting),
            getString(R.string.category_documentation),
            getString(R.string.category_customer_support),
            getString(R.string.category_design),
            getString(R.string.category_other)
        )

        val adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_dropdown_item_1line,
            categoryStrings
        )

        _fragmentReportEditBinding.editCategoryAutoComplete.setAdapter(adapter)

        _fragmentReportEditBinding.editToolbar.setNavigationOnClickListener(MenuNavigationOnClickListener())
        _fragmentReportEditBinding.editToolbar.setOnMenuItemClickListener(MenuItemClickListener())

        _fragmentReportEditBinding.editDateEditText.setOnClickListener(ShowDatePickerDialogClickListener())
        _fragmentReportEditBinding.editTimeFromEditText.setOnClickListener(
            ShowTimePickerDialogClickListener(_fragmentReportEditBinding.editTimeFromEditText.id)
        )
        _fragmentReportEditBinding.editTimeToEditText.setOnClickListener(
            ShowTimePickerDialogClickListener(_fragmentReportEditBinding.editTimeToEditText.id)
        )

        _reportEditViewModel.mode = arguments?.getInt(BUNDLE_KEY_MODE) ?: MODE_INSERT
        _reportEditViewModel.id = arguments?.getLong(BUNDLE_KEY_ID) ?: 0L

        setDateEditText(_reportEditViewModel.tempDate)

        lifecycleScope.launch {
            _reportEditViewModel.prepareReport()
            val report = _reportEditViewModel.report

            if (report != null) {
                setDateEditText(report.date)
                setTimeFromEditText(report.timeFrom)
                setTimeToEditText(report.timeTo)
                val categoryId = report.category.toStringResId()
                _fragmentReportEditBinding.editCategoryAutoComplete.setText(getString(categoryId), false)
                _fragmentReportEditBinding.editContentEditText.setText(report.content)
            }

            if (_reportEditViewModel.mode == MODE_INSERT) {
                _fragmentReportEditBinding.editToolbar.setTitle(R.string.page_title_insert)
                val menu = _fragmentReportEditBinding.editToolbar.menu
                val deleteMenu = menu.findItem(R.id.deleteButton)
                deleteMenu.isVisible = false
            }
        }
    }

    @SuppressLint("NewApi") // 警告抑制
    private fun setDateEditText(date: LocalDate) {
        val dateFormatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")
        _fragmentReportEditBinding.editDateEditText.setText(date.format(dateFormatter))
    }

    @SuppressLint("NewApi")
    private fun setTimeFromEditText(time: LocalTime) {
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        _fragmentReportEditBinding.editTimeFromEditText.setText(time.format(timeFormatter))
    }

    @SuppressLint("NewApi")
    private fun setTimeToEditText(time: LocalTime) {
        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
        _fragmentReportEditBinding.editTimeToEditText.setText(time.format(timeFormatter))
    }

    private fun updateErrorMessage() {
        val logicTimeFromError = _reportEditViewModel.logicTimeFromError
        val requiredTimeFromError = _reportEditViewModel.requiredTimeFromError
        if (logicTimeFromError != null) {
            _fragmentReportEditBinding.editTimeFromLayout.error = getString(logicTimeFromError)
        }
        else if (requiredTimeFromError != null) {
            _fragmentReportEditBinding.editTimeFromLayout.error = getString(requiredTimeFromError)
        }
        else {
            _fragmentReportEditBinding.editTimeFromLayout.error = null
            _fragmentReportEditBinding.editTimeFromLayout.isErrorEnabled = false
        }

        val logicTimeToError = _reportEditViewModel.logicTimeToError
        val requiredTimeToError = _reportEditViewModel.requiredTimeToError
        if (logicTimeToError != null) {
            _fragmentReportEditBinding.editTimeToLayout.error = getString(logicTimeToError)
        }
        else if (requiredTimeToError != null) {
            _fragmentReportEditBinding.editTimeToLayout.error = getString(requiredTimeToError)
        }
        else {
            _fragmentReportEditBinding.editTimeToLayout.error = null
            _fragmentReportEditBinding.editTimeToLayout.isErrorEnabled = false
        }

        val categoryError = _reportEditViewModel.requiredCategoryError
        if (categoryError != null) {
            _fragmentReportEditBinding.editCategoryLayout.error = getString(categoryError)
        }
        else {
            _fragmentReportEditBinding.editCategoryLayout.error = null
            _fragmentReportEditBinding.editCategoryLayout.isErrorEnabled = false
        }

        val contentError = _reportEditViewModel.requiredContentError
        if (contentError != null) {
            _fragmentReportEditBinding.editContentLayout.error = getString(contentError)
        }
        else {
            _fragmentReportEditBinding.editContentLayout.error = null
            _fragmentReportEditBinding.editContentLayout.isErrorEnabled = false
        }
    }

    /**
     * Toolbar上のナビゲーションアイコンがクリックされた時のリスナクラス。
     */
    private inner class MenuNavigationOnClickListener: View.OnClickListener {
        override fun onClick(view: View) {
            val manager = getParentFragmentManager()
            manager.popBackStack()
        }
    }

    /**
     * Toolbar上のメニューが選択された時のリスナクラス。
     */
    private inner class MenuItemClickListener: Toolbar.OnMenuItemClickListener {
        override fun onMenuItemClick(item: MenuItem): Boolean {
            var returnVal = true
            when (item.itemId) {
                R.id.saveButton -> {
                    val displayCategory = _fragmentReportEditBinding.editCategoryAutoComplete.text.toString()
                    _reportEditViewModel.onCategoryChanged(toCategoryMode(displayCategory, requireContext()))
                    _reportEditViewModel.onContentChanged(_fragmentReportEditBinding.editContentEditText.text.toString())

                    lifecycleScope.launch {
                        val result = _reportEditViewModel.saveReport()
                        if (result) {
                            val manager = getParentFragmentManager()
                            manager.popBackStack()
                        }
                        else {
                            updateErrorMessage()
                        }
                    }
                }
                R.id.deleteButton -> {
                    val dialog = DeleteDialogFragment(_reportEditViewModel)
                    val manager = getParentFragmentManager()
                    dialog.show(manager, "DeleteDialogFragment")
                }
                else -> {
                    returnVal = false
                }
            }
            return returnVal
        }
    }

    private inner class ShowDatePickerDialogClickListener: View.OnClickListener {
        @SuppressLint("NewApi")
        override fun onClick(view: View) {
            @SuppressLint("NewApi")
            val dialog = DatePickerDialog(
                requireContext(),
                DatePickerDialogDateSetListener(),
                _reportEditViewModel.tempDate.year,
                _reportEditViewModel.tempDate.monthValue - 1,
                _reportEditViewModel.tempDate.dayOfMonth
            )
            val today = LocalDate.now()
            val todayMillis = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            dialog.datePicker.maxDate = todayMillis
            dialog.show()
        }
    }

    private inner class DatePickerDialogDateSetListener: DatePickerDialog.OnDateSetListener {
        override fun onDateSet(view: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
            @SuppressLint("NewApi")
            val selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
            _reportEditViewModel.onDateSelected(selectedDate)

            setDateEditText(_reportEditViewModel.tempDate)
            updateErrorMessage()
        }
    }

    private inner class ShowTimePickerDialogClickListener(private val viewId: Int): View.OnClickListener {
        @SuppressLint("NewApi")
        override fun onClick(view: View) {
            val tempTime = when(viewId) {
                R.id.editTimeFromEditText -> _reportEditViewModel.tempTimeFrom
                else -> _reportEditViewModel.tempTimeTo
            }

            val currentTime = tempTime ?: LocalTime.now()

            val dialog = TimePickerDialog(
                requireContext(),
                TimePickerDialogDateSetListener(viewId),
                currentTime.hour,
                currentTime.minute,
                true
            )
            dialog.show()
        }
    }

    private inner class TimePickerDialogDateSetListener(private val viewId: Int): TimePickerDialog.OnTimeSetListener {
        override fun onTimeSet(view: TimePicker?, hourOfDay: Int, minute: Int) {
            @SuppressLint("NewApi")
            val selectedTime = LocalTime.of(hourOfDay, minute)
            when (viewId) {
                R.id.editTimeFromEditText -> {
                    _reportEditViewModel.onTimeFromSelected(selectedTime)
                    setTimeFromEditText(selectedTime)
                }
                else -> {
                    _reportEditViewModel.onTimeToSelected(selectedTime)
                    setTimeToEditText(selectedTime)
                }
            }

            updateErrorMessage()
        }
    }
}