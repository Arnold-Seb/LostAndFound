package com.example.lostandfound

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.Spinner
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CreateAdvertActivity : Activity() {

    private val pickImageRequestCode = 100
    private var selectedImageUri: Uri? = null

    private lateinit var databaseHelper: DatabaseHelper

    private lateinit var radioLost: RadioButton
    private lateinit var radioFound: RadioButton
    private lateinit var editName: EditText
    private lateinit var editPhone: EditText
    private lateinit var editDescription: EditText
    private lateinit var editDateLostFound: EditText
    private lateinit var editLocation: EditText
    private lateinit var spinnerCategory: Spinner
    private lateinit var btnChooseImage: Button
    private lateinit var btnSaveAdvert: Button
    private lateinit var imagePreview: ImageView

    private val categories = arrayOf(
        "Electronics",
        "Pets",
        "Wallets",
        "Keys",
        "Documents",
        "Other"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_create_advert)

        databaseHelper = DatabaseHelper(this)

        radioLost = findViewById(R.id.radioLost)
        radioFound = findViewById(R.id.radioFound)
        editName = findViewById(R.id.editName)
        editPhone = findViewById(R.id.editPhone)
        editDescription = findViewById(R.id.editDescription)
        editDateLostFound = findViewById(R.id.editDateLostFound)
        editLocation = findViewById(R.id.editLocation)
        spinnerCategory = findViewById(R.id.spinnerCategory)
        btnChooseImage = findViewById(R.id.btnChooseImage)
        btnSaveAdvert = findViewById(R.id.btnSaveAdvert)
        imagePreview = findViewById(R.id.imagePreview)

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerCategory.adapter = adapter

        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        editDateLostFound.setText(today)

        btnChooseImage.setOnClickListener {
            openImagePicker()
        }

        btnSaveAdvert.setOnClickListener {
            saveAdvert()
        }
    }

    private fun openImagePicker() {
        val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)
        intent.type = "image/*"
        intent.addCategory(Intent.CATEGORY_OPENABLE)
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        intent.addFlags(Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
        startActivityForResult(intent, pickImageRequestCode)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == pickImageRequestCode && resultCode == RESULT_OK && data != null) {
            selectedImageUri = data.data

            selectedImageUri?.let { uri ->
                try {
                    val takeFlags = data.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION
                    contentResolver.takePersistableUriPermission(uri, takeFlags)
                } catch (e: Exception) {
                    e.printStackTrace()
                }

                imagePreview.setImageURI(uri)
            }
        }
    }

    private fun saveAdvert() {
        val postType = if (radioLost.isChecked) "Lost" else "Found"
        val name = editName.text.toString().trim()
        val phone = editPhone.text.toString().trim()
        val description = editDescription.text.toString().trim()
        val dateLostFound = editDateLostFound.text.toString().trim()
        val location = editLocation.text.toString().trim()
        val category = spinnerCategory.selectedItem.toString()

        val createdAt = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss",
            Locale.getDefault()
        ).format(Date())

        if (name.isEmpty()) {
            editName.error = "Name is required"
            editName.requestFocus()
            return
        }

        if (phone.isEmpty()) {
            editPhone.error = "Phone number is required"
            editPhone.requestFocus()
            return
        }

        if (description.isEmpty()) {
            editDescription.error = "Description is required"
            editDescription.requestFocus()
            return
        }

        if (dateLostFound.isEmpty()) {
            editDateLostFound.error = "Date is required"
            editDateLostFound.requestFocus()
            return
        }

        if (location.isEmpty()) {
            editLocation.error = "Location is required"
            editLocation.requestFocus()
            return
        }

        if (selectedImageUri == null) {
            Toast.makeText(this, "Please upload an image", Toast.LENGTH_SHORT).show()
            return
        }

        val inserted = databaseHelper.insertAdvert(
            postType = postType,
            name = name,
            phone = phone,
            description = description,
            dateLostFound = dateLostFound,
            location = location,
            category = category,
            imageUri = selectedImageUri.toString(),
            createdAt = createdAt
        )

        if (inserted) {
            Toast.makeText(this, "Advert saved successfully", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Error saving advert", Toast.LENGTH_SHORT).show()
        }
    }
}