package io.github.toshiki428.taskreports

import android.annotation.SuppressLint
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import io.github.toshiki428.taskreports.databinding.FragmentReportEditBinding
import io.github.toshiki428.taskreports.ui.ReportEditViewModel
import io.github.toshiki428.taskreports.ui.ReportViewModelFactory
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

        // TODO: modeは前画面によって変える
        _reportEditViewModel.mode = MODE_EDIT
        _reportEditViewModel.id = 1L

        lifecycleScope.launch {
            _reportEditViewModel.prepareReport()
            val report = _reportEditViewModel.report

            @SuppressLint("NewApi") // 警告抑制
            if (report != null) {
                val dateFormatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")
                _fragmentReportEditBinding.editDateEditText.setText(report.date.format(dateFormatter))
                val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
                _fragmentReportEditBinding.editTimeFromEditText.setText(report.timeFrom.format(timeFormatter))
                _fragmentReportEditBinding.editTimeToEditText.setText(report.timeTo.format(timeFormatter))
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

    /**
     * Toolbar上のナビゲーションアイコンがクリックされた時のリスナクラス。
     */
    private inner class MenuNavigationOnClickListener: View.OnClickListener {
        override fun onClick(view: View) {
            // TODO: ナビゲーションアイコンがクリックされた時の処理を追記する
        }
    }

    /**
     * Toolbar上のメニューが選択された時のリスナクラス。
     */
    private inner class MenuItemClickListener: Toolbar.OnMenuItemClickListener {
        override fun onMenuItemClick(item: MenuItem): Boolean {
            // TODO: メニューが選択された時の処理を追記する
            return false
        }
    }
}