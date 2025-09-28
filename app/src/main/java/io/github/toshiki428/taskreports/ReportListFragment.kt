package io.github.toshiki428.taskreports

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.datastore.preferences.core.edit
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.FlowCollector
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import io.github.toshiki428.taskreports.data.local.Report
import io.github.toshiki428.taskreports.databinding.FragmentReportListBinding
import io.github.toshiki428.taskreports.ui.ReportListViewModel
import io.github.toshiki428.taskreports.ui.ReportViewModelFactory
import java.time.format.DateTimeFormatter

class ReportListFragment : Fragment() {
    private val _reportListViewModel: ReportListViewModel by viewModels() {
        ReportViewModelFactory(requireActivity().application)
    }

    private var _fragmentReportListBindingField: FragmentReportListBinding? = null

    private val _fragmentReportListBinding: FragmentReportListBinding
        get() {
            return _fragmentReportListBindingField!!
        }

    private lateinit var _adapter: ReportListAdapter

    private var _collectingJob: Job? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _fragmentReportListBindingField = FragmentReportListBinding.inflate(inflater)
        return _fragmentReportListBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        _fragmentReportListBinding.fabAdd.setOnClickListener(FabAddClickListener())
        _fragmentReportListBinding.tbMain.setOnMenuItemClickListener(MenuItemClickListener())

        val layout = LinearLayoutManager(requireActivity())
        _fragmentReportListBinding.rvReport.layoutManager = layout
        val decoration = DividerItemDecoration(requireActivity(), layout.orientation)
        _fragmentReportListBinding.rvReport.addItemDecoration(decoration)
        val reportList = listOf<Report>()
        _adapter = ReportListAdapter(reportList)
        _fragmentReportListBinding.rvReport.adapter = _adapter

        lifecycleScope.launch {
            val preferences = requireContext().dataStore.data.first()
            val categoryCode = preferences[PREFS_KEY_LIST_CATEGORY]
            var category: CategoryMode? = null
            if (categoryCode != null && categoryCode != 0) {
                category = CategoryMode.findByCode(categoryCode)
            }
            changeMenuTitle(category)
            createRecyclerView(category)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _fragmentReportListBindingField = null
    }

    /**
     * リスト表示用のデータを生成するメソッド。
     */
    private fun createRecyclerView(listCategory: CategoryMode?) {
        _collectingJob?.cancel()
        _reportListViewModel.switchReportList(listCategory)
        _collectingJob = lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                _reportListViewModel.reportListFlow.collect(ReportListCollector())
            }
        }
    }

    /**
     * メニューのタイトル文字列を選択したリストの種類に合わせて変更するメソッド。
     */
    private fun changeMenuTitle(listCategory: CategoryMode?) {
        val menu = _fragmentReportListBinding.tbMain.getMenu()
        val menuTitle = menu.findItem(R.id.menuTitle)
        if (listCategory == null) {
            menuTitle.setTitle(R.string.category_all)
        }
        else{
            val categoryId = listCategory.toStringResId()
            menuTitle.setTitle(categoryId)
        }
    }

    /**
     * ビューモデル中のメモ情報リストに変更があった際に、画面の更新を行う処理が記述されたクラス。
     */
    private inner class ReportListCollector: FlowCollector<List<Report>> {
        override suspend fun emit(value: List<Report>) {
            _adapter.changeReportList(value)
            if (value.isEmpty()) {
                _fragmentReportListBinding.rvReport.visibility = View.GONE
                _fragmentReportListBinding.tvEmptyListMessage.visibility = View.VISIBLE
            } else {
                _fragmentReportListBinding.rvReport.visibility = View.VISIBLE
                _fragmentReportListBinding.tvEmptyListMessage.visibility = View.GONE
            }
        }
    }

    /**
     * リサイクラービューで利用するビューホルダークラス。
     *
     * @param itemView リスト1行分の画面部品。
     */
    private class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val listRowDate: TextView = itemView.findViewById(R.id.listRowDate)
        val listRowCategory: TextView = itemView.findViewById(R.id.listRowCategory)
        val listRowContent: TextView = itemView.findViewById(R.id.listRowContent)
    }

    /**
     * リサイクラービューで利用するアダプタクラス。
     *
     * @property _listData リストデータ。
     */
    private inner class ReportListAdapter(
        private var _listData: List<Report>
    ): RecyclerView.Adapter<ReportViewHolder>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
            val layoutInflater = LayoutInflater.from(activity)
            val row = layoutInflater.inflate(R.layout.row_report_list, parent, false)
            row.setOnClickListener(ListItemClickListener())
            return ReportViewHolder(row)
        }


        override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
            val item = _listData[position]
            val formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")
            holder.listRowDate.text = item.date.format(formatter)
            val categoryId = item.category.toStringResId()
            holder.listRowCategory.text = holder.itemView.context.getString(categoryId)
            val contentWithoutBreaks = item.content.replace("\n", " ")
            val displayText = if (contentWithoutBreaks.length > 15) {
                contentWithoutBreaks.take(15) + "..."
            } else {
                contentWithoutBreaks
            }
            holder.listRowContent.text = displayText
            holder.listRowContent.tag = item.id
        }

        override fun getItemCount(): Int {
            return _listData.size
        }

        fun changeReportList(listData: List<Report>) {
            _listData = listData
            notifyDataSetChanged() // UIを更新
        }
    }

    /**
     * 追加FABが押されたときのイベント処理用メソッド。
     */
    private inner class FabAddClickListener: View.OnClickListener {
        override fun onClick(view: View) {
            val bundle = Bundle()
            bundle.putInt(BUNDLE_KEY_MODE, MODE_INSERT)
            bundle.putLong(BUNDLE_KEY_ID, 0)
            val manager = getParentFragmentManager()
            val transaction = manager.beginTransaction()
            transaction.setReorderingAllowed(true)
            transaction.addToBackStack(BACKSTACK_ID_LIST)
            transaction.replace(R.id.main, ReportEditFragment::class.java, bundle)
            transaction.commit()
        }
    }

    /**
     * リストがタップされた時の処理が記述されたメンバクラス。
     */
    private inner class ListItemClickListener: View.OnClickListener {
        override fun onClick(view: View) {
            val listRowContent: TextView = view.findViewById(R.id.listRowContent)
            val idNo = listRowContent.tag as Long
            val bundle = Bundle()
            bundle.putLong(BUNDLE_KEY_ID, idNo)

            val manager = getParentFragmentManager()
            val transaction = manager.beginTransaction()
            transaction.setReorderingAllowed(true)
            transaction.addToBackStack(BACKSTACK_ID_LIST)
            transaction.replace(R.id.main, ReportDetailFragment::class.java, bundle)
            transaction.commit()
        }
    }

    /**
     * Toolbar上のメニューが選択された時のリスナクラス。
     */
    private inner class MenuItemClickListener: Toolbar.OnMenuItemClickListener {
        override fun onMenuItemClick(item: MenuItem): Boolean {
            var returnValue = true
            var listCategory: CategoryMode? = null
            when (item.itemId) {
                R.id.categoryAll -> {
                    listCategory = null
                }
                R.id.categoryImplementation -> {
                    listCategory = CategoryMode.IMPLEMENTATION
                }
                R.id.categoryMeeting -> {
                    listCategory = CategoryMode.MEETING
                }
                R.id.categoryDocumentation -> {
                    listCategory = CategoryMode.DOCUMENTATION
                }
                R.id.categoryCustomerSupport -> {
                    listCategory = CategoryMode.CUSTOMER_SUPPORT
                }
                R.id.categoryDesign -> {
                    listCategory = CategoryMode.DESIGN
                }
                R.id.categoryOther -> {
                    listCategory = CategoryMode.OTHER
                }
                else -> {
                    returnValue = false
                }
            }

            if (returnValue) {
                lifecycleScope.launch {
                    requireContext().dataStore.edit {
                        settings -> settings[PREFS_KEY_LIST_CATEGORY] = listCategory?.id ?: 0
                    }
                }
                changeMenuTitle(listCategory)
                createRecyclerView(listCategory)
            }
            return false
        }
    }
}