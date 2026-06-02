package com.example.mobiletermproject.ui.info

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.mobiletermproject.R
import com.example.mobiletermproject.data.DBHelper

class InfoFragment : Fragment() {

    private lateinit var dbHelper: DBHelper

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View? {
        return inflater.inflate(R.layout.fragment_info, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dbHelper = DBHelper(requireContext())
    }

    override fun onResume() {
        super.onResume()
        if (::dbHelper.isInitialized) {
            val count = dbHelper.getRecordCount()
            view?.findViewById<TextView>(R.id.textRecordCount)?.text =
                getString(R.string.info_record_count, count)
        }
    }

    override fun onDestroyView() {
        if (::dbHelper.isInitialized) {
            dbHelper.close()
        }
        super.onDestroyView()
    }
}
