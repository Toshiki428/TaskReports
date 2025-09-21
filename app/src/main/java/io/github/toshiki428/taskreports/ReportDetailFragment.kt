package io.github.toshiki428.taskreports

import androidx.fragment.app.viewModels
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import io.github.toshiki428.taskreports.ui.ReportDetailViewModel
import io.github.toshiki428.taskreports.ui.ReportViewModelFactory

class ReportDetailFragment : Fragment() {
    private val _reportDetailViewModel: ReportDetailViewModel by viewModels() {
        ReportViewModelFactory(requireActivity().application)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_report_detail, container, false)
    }
}