package io.github.toshiki428.taskreports

import android.app.AlertDialog
import android.app.Dialog
import android.content.DialogInterface
import android.os.Bundle
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.lifecycleScope
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import io.github.toshiki428.taskreports.ui.ReportEditViewModel

class DeleteDialogFragment(
    private val _reportEditViewModel: ReportEditViewModel
): DialogFragment() {
    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val builder = AlertDialog.Builder(requireActivity())
        builder.setTitle(R.string.dialog_delete_title)
        builder.setMessage(R.string.dialog_delete_message)
        builder.setPositiveButton(R.string.dialog_button_yes, DialogButtonClickListener())
        builder.setNegativeButton(R.string.dialog_button_no, DialogButtonClickListener())
        val dialog = builder.create()
        return dialog
    }

    private inner class DialogButtonClickListener: DialogInterface.OnClickListener {
        override fun onClick(dialog: DialogInterface?, which: Int) {
            if (which == DialogInterface.BUTTON_POSITIVE) {
                lifecycleScope.launch {
                    val parent = requireActivity()
                    val result = _reportEditViewModel.deleteReport()
                    if (result) {
                        // TODO: リスト画面に遷移
                    }
                    else {
                        Snackbar.make(parent.findViewById(R.id.main), R.string.error_delete, Snackbar.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}