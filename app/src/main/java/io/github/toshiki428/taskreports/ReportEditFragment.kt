package io.github.toshiki428.taskreports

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
import androidx.appcompat.widget.Toolbar
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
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
        _fragmentReportEditBinding.editCategoryAutoComplete.setOnItemClickListener { _, _, position, _ ->
            val selectedCategoryString = adapter.getItem(position) ?: ""
            val category = toCategoryMode(selectedCategoryString, requireContext())
            _reportEditViewModel.onCategoryChanged(category)
        }
        _fragmentReportEditBinding.editContentEditText.addTextChangedListener { text ->
            _reportEditViewModel.onContentChanged(text.toString())
        }

        
        _fragmentReportEditBinding.editCategoryAutoComplete.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                _reportEditViewModel.onCategoryFocusChanged()
            }
        }
        _fragmentReportEditBinding.editContentEditText.setOnFocusChangeListener { _, hasFocus ->
            if (!hasFocus) {
                _reportEditViewModel.onContentFocusChanged()
            }
        }

        _reportEditViewModel.mode = arguments?.getInt(BUNDLE_KEY_MODE) ?: MODE_INSERT
        _reportEditViewModel.id = arguments?.getLong(BUNDLE_KEY_ID) ?: 0L

        if (_reportEditViewModel.mode == MODE_EDIT) {
            lifecycleScope.launch {
                _reportEditViewModel.prepareReport()
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    _reportEditViewModel.date.collect { date ->
                        val dateFormatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")
                        _fragmentReportEditBinding.editDateEditText.setText(date.format(dateFormatter))
                    }
                }
                launch {
                    _reportEditViewModel.timeFrom.collect { time ->
                        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
                        _fragmentReportEditBinding.editTimeFromEditText.setText(time?.format(timeFormatter) ?: "")
                    }
                }
                launch {
                    _reportEditViewModel.timeTo.collect { time ->
                        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
                        _fragmentReportEditBinding.editTimeToEditText.setText(time?.format(timeFormatter) ?: "")
                    }
                }
                launch {
                    _reportEditViewModel.category.collect { category ->
                        if (category != null) {
                            val categoryId = category.toStringResId()
                            _fragmentReportEditBinding.editCategoryAutoComplete.setText(getString(categoryId), false)
                        }
                    }
                }
                launch {
                    _reportEditViewModel.content.collect { content ->
                        if (_fragmentReportEditBinding.editContentEditText.text.toString() != content) {
                            _fragmentReportEditBinding.editContentEditText.setText(content)
                        }
                    }
                }

                launch {
                    _reportEditViewModel.contentErrorStateFlow.collect { errorId ->
                        _fragmentReportEditBinding.editContentLayout.apply {
                            this.error = errorId?.let { getString(it) }
                            this.isErrorEnabled = errorId != null
                        }
                    }
                }
                launch {
                    _reportEditViewModel.categoryErrorStateFlow.collect { errorId ->
                        _fragmentReportEditBinding.editCategoryLayout.apply {
                            this.error = errorId?.let { getString(it) }
                            this.isErrorEnabled = errorId != null
                        }
                    }
                }
                launch {
                    _reportEditViewModel.timeFromErrorStateFlow.collect { errorId ->
                        _fragmentReportEditBinding.editTimeFromLayout.apply {
                            this.error = errorId?.let { getString(it) }
                            this.isErrorEnabled = errorId != null
                        }
                    }
                }
                launch {
                    _reportEditViewModel.timeToErrorStateFlow.collect { errorId ->
                        _fragmentReportEditBinding.editTimeToLayout.apply {
                            this.error = errorId?.let { getString(it) }
                            this.isErrorEnabled = errorId != null
                        }
                    }
                }

                launch {
                    val saveButton = _fragmentReportEditBinding.editToolbar.menu.findItem(R.id.saveButton)
                    _reportEditViewModel.isSaveEnableStateFlow.collect { isEnabled ->
                        saveButton.isEnabled = isEnabled
                    }
                }
            }
        }

        if (_reportEditViewModel.mode == MODE_INSERT) {
            _fragmentReportEditBinding.editToolbar.setTitle(R.string.page_title_insert)
            val menu = _fragmentReportEditBinding.editToolbar.menu
            val deleteMenu = menu.findItem(R.id.deleteButton)
            deleteMenu.isVisible = false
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
                    lifecycleScope.launch {
                        val result = _reportEditViewModel.saveReport()
                        if (result) {
                            val manager = getParentFragmentManager()
                            manager.popBackStack()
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
        override fun onClick(view: View) {
            val dialog = DatePickerDialog(
                requireContext(),
                DatePickerDialogDateSetListener(),
                _reportEditViewModel.date.value.year,
                _reportEditViewModel.date.value.monthValue - 1,
                _reportEditViewModel.date.value.dayOfMonth
            )
            val today = LocalDate.now()
            val todayMillis = today.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
            dialog.datePicker.maxDate = todayMillis
            dialog.show()
        }
    }

    private inner class DatePickerDialogDateSetListener: DatePickerDialog.OnDateSetListener {
        override fun onDateSet(view: DatePicker?, year: Int, month: Int, dayOfMonth: Int) {
            val selectedDate = LocalDate.of(year, month + 1, dayOfMonth)
            _reportEditViewModel.onDateSelected(selectedDate)
        }
    }

    private inner class ShowTimePickerDialogClickListener(private val viewId: Int): View.OnClickListener {
        override fun onClick(view: View) {
            var timeWasSet = false
            val tempTime = when (viewId) {
                R.id.editTimeFromEditText -> _reportEditViewModel.timeFrom.value
                else -> _reportEditViewModel.timeTo.value
            }
            val currentTime = tempTime ?: LocalTime.now()

            val dialog = TimePickerDialog(
                requireContext(),
                { _, hourOfDay, minute ->
                    val selectedTime = LocalTime.of(hourOfDay, minute)
                    when (viewId) {
                        R.id.editTimeFromEditText -> {
                            _reportEditViewModel.onTimeFromSelected(selectedTime)
                        }
                        else -> {
                            _reportEditViewModel.onTimeToSelected(selectedTime)
                        }
                    }
                    timeWasSet = true
                },
                currentTime.hour,
                currentTime.minute,
                true
            )

            dialog.setOnDismissListener {
                if (!timeWasSet) {
                    when (viewId) {
                        R.id.editTimeFromEditText -> _reportEditViewModel.onTimeFromFocusChanged()
                        else -> _reportEditViewModel.onTimeToFocusChanged()
                    }
                }
            }
            dialog.show()
        }
    }
}