package com.example.lostandfound

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.widget.*
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationServices
import java.text.SimpleDateFormat
import java.util.*

class CreateAdvertActivity : Activity() {

    private val pickImageRequestCode = 100

    private var selectedImageUri: Uri? = null

    private var latitude = 0.0
    private var longitude = 0.0

    private lateinit var databaseHelper: DatabaseHelper

    private lateinit var editLocation: EditText

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_create_advert)

        databaseHelper = DatabaseHelper(this)

        val radioLost = findViewById<RadioButton>(R.id.radioLost)
        val editName = findViewById<EditText>(R.id.editName)
        val editPhone = findViewById<EditText>(R.id.editPhone)
        val editDescription = findViewById<EditText>(R.id.editDescription)
        val editDateLostFound = findViewById<EditText>(R.id.editDateLostFound)

        editLocation = findViewById(R.id.editLocation)

        val spinnerCategory = findViewById<Spinner>(R.id.spinnerCategory)

        val btnChooseImage = findViewById<Button>(R.id.btnChooseImage)
        val btnSaveAdvert = findViewById<Button>(R.id.btnSaveAdvert)
        val btnGetCurrentLocation = findViewById<Button>(R.id.btnGetCurrentLocation)

        val imagePreview = findViewById<ImageView>(R.id.imagePreview)

        val categories = arrayOf(
            "Electronics",
            "Pets",
            "Wallets",
            "Keys",
            "Documents",
            "Other"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            categories
        )

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        spinnerCategory.adapter = adapter

        val today = SimpleDateFormat(
            "yyyy-MM-dd",
            Locale.getDefault()
        ).format(Date())

        editDateLostFound.setText(today)

        btnChooseImage.setOnClickListener {

            val intent = Intent(Intent.ACTION_OPEN_DOCUMENT)

            intent.type = "image/*"

            startActivityForResult(intent, pickImageRequestCode)
        }

        btnGetCurrentLocation.setOnClickListener {
            getCurrentLocation()
        }

        btnSaveAdvert.setOnClickListener {

            val inserted = databaseHelper.insertAdvert(
                postType = if (radioLost.isChecked) "Lost" else "Found",
                name = editName.text.toString(),
                phone = editPhone.text.toString(),
                description = editDescription.text.toString(),
                dateLostFound = editDateLostFound.text.toString(),
                location = editLocation.text.toString(),
                category = spinnerCategory.selectedItem.toString(),
                imageUri = selectedImageUri.toString(),
                createdAt = today,
                latitude = latitude,
                longitude = longitude
            )

            if (inserted) {
                Toast.makeText(this, "Advert Saved", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getCurrentLocation() {

        if (
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {

            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                1
            )

            return
        }

        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->

            if (location != null) {

                latitude = location.latitude
                longitude = location.longitude

                val geocoder = Geocoder(this, Locale.getDefault())

                val addresses =
                    geocoder.getFromLocation(latitude, longitude, 1)

                if (!addresses.isNullOrEmpty()) {

                    editLocation.setText(addresses[0].getAddressLine(0))
                }
            }
        }
    }

    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {

        super.onActivityResult(requestCode, resultCode, data)

        if (
            requestCode == pickImageRequestCode &&
            resultCode == RESULT_OK
        ) {

            selectedImageUri = data?.data
        }
    }
}