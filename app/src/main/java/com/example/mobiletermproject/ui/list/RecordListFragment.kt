package com.example.mobiletermproject.ui.list

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupMenu
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.mobiletermproject.R
import com.example.mobiletermproject.data.DBHelper
import com.example.mobiletermproject.data.TravelRecord
import com.example.mobiletermproject.ui.detail.RecordDetailActivity
import com.example.mobiletermproject.ui.edit.RecordEditActivity
import com.google.android.material.floatingactionbutton.FloatingActionButton

class RecordListFragment : Fragment() {

    private lateinit var dbHelper: DBHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var layoutEmpty: View
    private lateinit var adapter: RecordAdapter

    private var sortByDateAscending = false

    private val editLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        if (it.resultCode == android.app.Activity.RESULT_OK) {
            refreshList()
        }
    }

    private val detailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        refreshList()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_record_list, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DBHelper(requireContext())

        recyclerView = view.findViewById(R.id.recyclerRecords)
        layoutEmpty = view.findViewById(R.id.layoutEmpty)

        adapter = RecordAdapter(
            onItemClick = { record -> openDetail(record) },
            onItemLongClick = { record, view -> showContextMenu(record, view) },
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        view.findViewById<FloatingActionButton>(R.id.fabAddRecord).setOnClickListener {
            openAddRecord()
        }
    }

    override fun onResume() {
        super.onResume()
        if (::dbHelper.isInitialized) {
            refreshList()
        }
    }

    private fun refreshList() {
        try {
            val records = dbHelper.getAll(sortByDateAscending)
            adapter.submitList(records)
            layoutEmpty.visibility = if (records.isEmpty()) View.VISIBLE else View.GONE
            recyclerView.visibility = if (records.isEmpty()) View.GONE else View.VISIBLE
        } catch (e: Exception) {
            Toast.makeText(requireContext(), R.string.error_load_failed, Toast.LENGTH_SHORT).show()
        }
    }

    fun applySortOrder(ascending: Boolean) {
        sortByDateAscending = ascending
        refreshList()
    }

    fun reloadList() {
        refreshList()
    }

    private fun openAddRecord() {
        val intent = Intent(requireContext(), RecordEditActivity::class.java)
        editLauncher.launch(intent)
    }

    private fun openEditRecord(record: TravelRecord) {
        val intent = Intent(requireContext(), RecordEditActivity::class.java).apply {
            putExtra(RecordEditActivity.EXTRA_RECORD_ID, record.no)
        }
        editLauncher.launch(intent)
    }

    private fun openDetail(record: TravelRecord) {
        val intent = Intent(requireContext(), RecordDetailActivity::class.java).apply {
            putExtra(RecordDetailActivity.EXTRA_RECORD_ID, record.no)
        }
        detailLauncher.launch(intent)
    }

    private fun showContextMenu(record: TravelRecord, anchor: View) {
        val popup = PopupMenu(requireContext(), anchor)
        popup.menuInflater.inflate(R.menu.context_menu_record, popup.menu)
        popup.setOnMenuItemClickListener { item ->
            when (item.itemId) {
                R.id.action_edit -> {
                    openEditRecord(record)
                    true
                }
                R.id.action_delete -> {
                    confirmDelete(record)
                    true
                }
                else -> false
            }
        }
        popup.show()
    }

    private fun confirmDelete(record: TravelRecord) {
        AlertDialog.Builder(requireContext())
            .setTitle(R.string.dialog_delete_title)
            .setMessage(getString(R.string.dialog_delete_message, record.place))
            .setPositiveButton(R.string.menu_delete) { _, _ ->
                try {
                    val deleted = dbHelper.delete(record.no)
                    if (deleted > 0) {
                        Toast.makeText(requireContext(), R.string.msg_deleted, Toast.LENGTH_SHORT).show()
                        refreshList()
                    } else {
                        Toast.makeText(requireContext(), R.string.error_delete_failed, Toast.LENGTH_SHORT).show()
                    }
                } catch (e: Exception) {
                    Toast.makeText(requireContext(), R.string.error_delete_failed, Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton(R.string.button_cancel, null)
            .show()
    }

    override fun onDestroyView() {
        if (::dbHelper.isInitialized) {
            dbHelper.close()
        }
        super.onDestroyView()
    }
}
