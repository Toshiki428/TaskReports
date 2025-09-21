package io.github.toshiki428.taskreports

import android.annotation.SuppressLint
import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.appcompat.widget.Toolbar
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.FlowCollector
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
            createRecyclerView()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _fragmentReportListBindingField = null
    }

    /**
     * リスト表示用のデータを生成するメソッド。
     */
    private fun createRecyclerView() {
        _collectingJob?.cancel()
        _collectingJob = lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                _reportListViewModel.reportListFlow.collect(ReportListCollector())
            }
        }
    }

    /**
     * ビューモデル中のメモ情報リストに変更があった際に、画面の更新を行う処理が記述されたクラス。
     */
    private inner class ReportListCollector: FlowCollector<List<Report>> {
        override suspend fun emit(value: List<Report>) {
            _adapter.changeReportList(value)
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


        @SuppressLint("NewApi")
        override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
            val item = _listData[position]
            val formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日")
            holder.listRowDate.text = item.date.format(formatter)
            val categoryId = item.category.toStringResId()
            holder.listRowCategory.text = holder.itemView.context.getString(categoryId)
            holder.listRowContent.text = item.content.take(15)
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
            // TODO: 画面遷移の処理を追加
        }
    }

    /**
     * リストがタップされた時の処理が記述されたメンバクラス。
     */
    private inner class ListItemClickListener: View.OnClickListener {
        override fun onClick(view: View) {
            // TODO: 画面遷移の処理を追加
        }
    }

    /**
     * Toolbar上のメニューが選択された時のリスナクラス。
     */
    private inner class MenuItemClickListener: Toolbar.OnMenuItemClickListener {
        override fun onMenuItemClick(item: MenuItem): Boolean {
            // TODO: 絞り込みの処理を追加
            return false
        }
    }
}