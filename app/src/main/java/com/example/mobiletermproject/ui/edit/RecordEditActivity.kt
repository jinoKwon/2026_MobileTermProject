package com.example.mobiletermproject.ui.edit

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.example.mobiletermproject.R
import com.example.mobiletermproject.data.DBHelper
import com.example.mobiletermproject.data.TravelRecord
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.textfield.TextInputEditText
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RecordEditActivity : AppCompatActivity() {

    private lateinit var dbHelper: DBHelper
    private lateinit var editPlace: TextInputEditText
    private lateinit var editVisitDate: TextInputEditText
    private lateinit var editMemo: TextInputEditText
    private lateinit var imagePreview: ImageView

    private var recordId: Long = INVALID_ID
    private var selectedPhotoUri: Uri? = null
    private var cameraPhotoUri: Uri? = null

    private val pickFromGallery = registerForActivityResult(
        ActivityResultContracts.GetContent(),
    ) { uri ->
        if (uri != null) {
            selectedPhotoUri = uri
            showPhotoPreview(uri)
        }
    }

    private val takePicture = registerForActivityResult(
        ActivityResultContracts.TakePicture(),
    ) { success ->
        if (success && cameraPhotoUri != null) {
            selectedPhotoUri = cameraPhotoUri
            showPhotoPreview(cameraPhotoUri!!)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_record_edit)

        dbHelper = DBHelper(this)
        recordId = intent.getLongExtra(EXTRA_RECORD_ID, INVALID_ID)

        setupToolbar()
        bindViews()
        setupListeners()

        if (isEditMode()) {
            loadRecordForEdit()
        } else {
            editVisitDate.setText(todayDateString())
        }
    }

    private fun setupToolbar() {
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbarEdit)
        setSupportActionBar(toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = if (isEditMode()) {
            getString(R.string.title_edit_record)
        } else {
            getString(R.string.title_add_record)
        }
        toolbar.setNavigationOnClickListener { finish() }
    }

    private fun bindViews() {
        editPlace = findViewById(R.id.editPlace)
        editVisitDate = findViewById(R.id.editVisitDate)
        editMemo = findViewById(R.id.editMemo)
        imagePreview = findViewById(R.id.imagePreview)
    }

    private fun setupListeners() {
        findViewById<Button>(R.id.buttonPickGallery).setOnClickListener {
            pickFromGallery.launch("image/*")
        }
        findViewById<Button>(R.id.buttonTakePhoto).setOnClickListener {
            launchCamera()
        }
        findViewById<Button>(R.id.buttonSave).setOnClickListener {
            saveRecord()
        }
        findViewById<Button>(R.id.buttonCancel).setOnClickListener {
            finish()
        }
    }

    private fun loadRecordForEdit() {
        val record = dbHelper.getById(recordId)
        if (record == null) {
            Toast.makeText(this, R.string.error_record_not_found, Toast.LENGTH_SHORT).show()
            finish()
            return
        }
        editPlace.setText(record.place)
        editVisitDate.setText(record.visitDate)
        editMemo.setText(record.memo)
        if (!record.photoUri.isNullOrBlank()) {
            selectedPhotoUri = Uri.parse(record.photoUri)
            showPhotoPreview(selectedPhotoUri!!)
        }
    }

    private fun launchCamera() {
        try {
            val photoFile = File(cacheDir, "camera/${System.currentTimeMillis()}.jpg")
            photoFile.parentFile?.mkdirs()
            val uri = FileProvider.getUriForFile(
                this,
                "${packageName}.fileprovider",
                photoFile,
            )
            cameraPhotoUri = uri
            takePicture.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(this, R.string.error_camera, Toast.LENGTH_SHORT).show()
        }
    }

    private fun showPhotoPreview(uri: Uri) {
        imagePreview.setPadding(0, 0, 0, 0)
        imagePreview.setImageURI(uri)
        imagePreview.visibility = View.VISIBLE
    }

    private fun saveRecord() {
        val place = editPlace.text?.toString()?.trim().orEmpty()
        val visitDate = editVisitDate.text?.toString()?.trim().orEmpty()
        val memo = editMemo.text?.toString()?.trim().orEmpty()

        if (place.isEmpty()) {
            editPlace.error = getString(R.string.error_place_required)
            return
        }
        if (visitDate.isEmpty()) {
            editVisitDate.error = getString(R.string.error_date_required)
            return
        }

        val record = TravelRecord(
            no = if (isEditMode()) recordId else 0,
            place = place,
            visitDate = visitDate,
            memo = memo,
            photoUri = selectedPhotoUri?.toString(),
        )

        try {
            if (isEditMode()) {
                val updated = dbHelper.update(record)
                if (updated == 0) {
                    Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show()
                    return
                }
                Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show()
            } else {
                val id = dbHelper.insert(record)
                if (id == -1L) {
                    Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show()
                    return
                }
                Toast.makeText(this, R.string.msg_saved, Toast.LENGTH_SHORT).show()
            }
            setResult(RESULT_OK)
            finish()
        } catch (e: Exception) {
            Toast.makeText(this, R.string.error_save_failed, Toast.LENGTH_SHORT).show()
        }
    }

    private fun isEditMode(): Boolean = recordId != INVALID_ID

    private fun todayDateString(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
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
