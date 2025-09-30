package io.github.toshiki428.taskreports

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.text.method.ScrollingMovementMethod
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import io.github.toshiki428.taskreports.databinding.FragmentReportDetailBinding
import io.github.toshiki428.taskreports.ui.ReportDetailViewModel
import io.github.toshiki428.taskreports.ui.ReportViewModelFactory
import java.time.format.DateTimeFormatter

class ReportDetailFragment : Fragment() {
    private val _reportDetailViewModel: ReportDetailViewModel by viewModels() {
        ReportViewModelFactory(requireActivity().application)
    }

    private var _fragmentReportDetailBindingField: FragmentReportDetailBinding? = null

    private val _fragmentReportDetailBinding: FragmentReportDetailBinding
        get() {
            return _fragmentReportDetailBindingField!!
        }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _fragmentReportDetailBindingField = FragmentReportDetailBinding.inflate(inflater)
        return _fragmentReportDetailBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _fragmentReportDetailBinding.detailToolbar.setNavigationOnClickListener(MenuNavigationOnClickListener())
        _fragmentReportDetailBinding.detailToolbar.setOnMenuItemClickListener(MenuItemClickListener())

        val reportId = arguments?.getLong(BUNDLE_KEY_ID) ?: 0L
        _reportDetailViewModel.setReportId(reportId)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                _reportDetailViewModel.reportFlow.collect { report ->
                    if (report != null) {
                        _fragmentReportDetailBinding.detailContentValue.movementMethod = ScrollingMovementMethod()
                        _fragmentReportDetailBinding.detailGroup.visibility = View.VISIBLE
                        _fragmentReportDetailBinding.noReportText.visibility = View.GONE

                        val dateFormatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")
                        _fragmentReportDetailBinding.detailDateValue.text = report.date.format(dateFormatter)
                        val timeFormatter = DateTimeFormatter.ofPattern("HH:mm")
                        _fragmentReportDetailBinding.detailTimeFromValue.text = report.timeFrom.format(timeFormatter)
                        _fragmentReportDetailBinding.detailTimeToValue.text = report.timeTo.format(timeFormatter)
                        val categoryId = report.category.toStringResId()
                        _fragmentReportDetailBinding.detailCategoryValue.text = getString(categoryId)
                        _fragmentReportDetailBinding.detailContentValue.text = report.content
                    } else {
                        _fragmentReportDetailBinding.detailGroup.visibility = View.GONE
                        _fragmentReportDetailBinding.noReportText.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _fragmentReportDetailBindingField = null
    }

    /**
     * Toolbarのナビゲーションアイコンがクリックされた時のリスナクラス。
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
                R.id.editButton -> {
                    val bundle = Bundle()
                    bundle.putInt(BUNDLE_KEY_MODE, MODE_EDIT)
                    bundle.putLong(BUNDLE_KEY_ID, _reportDetailViewModel.currentReportId)
                    val manager = getParentFragmentManager()
                    val transaction = manager.beginTransaction()
                    transaction.setReorderingAllowed(true)
                    transaction.addToBackStack(BACKSTACK_ID_DETAIL)
                    transaction.replace(R.id.main, ReportEditFragment::class.java, bundle)
                    transaction.commit()
                }
                else -> returnVal = false
            }
            return returnVal
        }
    }
}