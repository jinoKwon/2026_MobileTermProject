package com.example.mobiletermproject.ui.detail

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.mobiletermproject.R
import com.example.mobiletermproject.data.DBHelper
import com.example.mobiletermproject.ui.edit.RecordEditActivity
import com.google.android.material.appbar.MaterialToolbar

class RecordDetailActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private var recordId: Long = INVALID_ID

    private val editLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) {
        if (it.resultCode == RESULT_OK) {
            loadRecord()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_record_detail)

        dbHelper = DBHelper(this)
        recordId = intent.getLongExtra(EXTRA_RECORD_ID, INVALID_ID)

        if (recordId == INVALID_ID) {
            Toast.makeText(this, R.string.error_record_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        setupToolbar()
        loadRecord()

        findViewById<Button>(R.id.buttonEdit).setOnClickListener {
            val intent = Intent(this, RecordEditActivity::class.java).apply {
                putExtra(RecordEditActivity.EXTRA_RECORD_ID, recordId)
            }
            editLauncher.launch(intent)
        }
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarDetail)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.title_detail)
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadRecord() {
        val record = dbHelper.getById(recordId)
        if (record == null) {
            Toast.makeText(this, R.string.error_record_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        findViewById<TextView>(R.id.textDetailPlace).text = record.place
        findViewById<TextView>(R.id.textDetailDate).text = record.visitDate
        findViewById<TextView>(R.id.textDetailMemo).text =
            record.memo.ifBlank { getString(R.string.memo_empty) }

        val imagePhoto = findViewById<ImageView>(R.id.imageDetailPhoto)
        if (!record.photoUri.isNullOrBlank()) {
            try {
                imagePhoto.setImageURI(Uri.parse(record.photoUri))
                imagePhoto.visibility = View.VISIBLE
            } catch (e: Exception) {
                imagePhoto.visibility = View.GONE
            }
        } else {
            imagePhoto.visibility = View.GONE
        }
    }

    override fun onDestroy() {
        if (::dbHelper.isInitialized) {
            dbHelper.close()
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_RECORD_ID = "record_id"
        private const val INVALID_ID = -1L
    }
}
