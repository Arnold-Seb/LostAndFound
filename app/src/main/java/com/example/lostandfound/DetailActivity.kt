package com.example.lostandfound

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast

class DetailActivity : Activity() {

    private lateinit var detailImage: ImageView
    private lateinit var textTitle: TextView
    private lateinit var textDetails: TextView
    private lateinit var btnRemoveAdvert: Button
    private lateinit var btnViewLocation: Button

    private lateinit var databaseHelper: DatabaseHelper

    private var advertId: Int = -1
    private var advert: Advert? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail)

        detailImage = findViewById(R.id.detailImage)
        textTitle = findViewById(R.id.textTitle)
        textDetails = findViewById(R.id.textDetails)
        btnRemoveAdvert = findViewById(R.id.btnRemoveAdvert)
        btnViewLocation = findViewById(R.id.btnViewLocation)

        databaseHelper = DatabaseHelper(this)

        advertId = intent.getIntExtra("advert_id", -1)

        if (advertId == -1) {
            Toast.makeText(this, "Advert not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        loadAdvertDetails()

        btnRemoveAdvert.setOnClickListener {
            confirmDelete()
        }

        btnViewLocation.setOnClickListener {
            openLocationOnMap()
        }
    }

    private fun loadAdvertDetails() {
        advert = databaseHelper.getAdvertById(advertId)

        if (advert == null) {
            Toast.makeText(this, "Advert not found", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        val currentAdvert = advert!!

        textTitle.text = "${currentAdvert.postType} Item Details"

        val details = """
            Type: ${currentAdvert.postType}
            
            Name: ${currentAdvert.name}
            
            Phone: ${currentAdvert.phone}
            
            Category: ${currentAdvert.category}
            
            Description: ${currentAdvert.description}
            
            Date Lost/Found: ${currentAdvert.dateLostFound}
            
            Location: ${currentAdvert.location}
            
            Latitude: ${currentAdvert.latitude}
            
            Longitude: ${currentAdvert.longitude}
            
            Posted At: ${currentAdvert.createdAt}
        """.trimIndent()

        textDetails.text = details

        try {
            detailImage.setImageURI(Uri.parse(currentAdvert.imageUri))
        } catch (e: Exception) {
            detailImage.setImageResource(android.R.drawable.ic_menu_gallery)
        }
    }

    private fun openLocationOnMap() {
        val currentAdvert = advert

        if (currentAdvert == null) {
            Toast.makeText(this, "Location not available", Toast.LENGTH_SHORT).show()
            return
        }

        if (currentAdvert.latitude == 0.0 && currentAdvert.longitude == 0.0) {
            Toast.makeText(this, "This advert does not have saved coordinates", Toast.LENGTH_LONG).show()
            return
        }

        val uri = Uri.parse(
            "geo:${currentAdvert.latitude},${currentAdvert.longitude}?q=${currentAdvert.latitude},${currentAdvert.longitude}(${Uri.encode(currentAdvert.description)})"
        )

        val intent = Intent(Intent.ACTION_VIEW, uri)
        intent.setPackage("com.google.android.apps.maps")

        try {
            startActivity(intent)
        } catch (e: Exception) {
            val browserUri = Uri.parse(
                "https://www.google.com/maps/search/?api=1&query=${currentAdvert.latitude},${currentAdvert.longitude}"
            )
            startActivity(Intent(Intent.ACTION_VIEW, browserUri))
        }
    }

    private fun confirmDelete() {
        AlertDialog.Builder(this)
            .setTitle("Remove Advert")
            .setMessage("Are you sure you want to remove this advert?")
            .setPositiveButton("Remove") { _, _ ->
                deleteAdvert()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun deleteAdvert() {
        val deleted = databaseHelper.deleteAdvert(advertId)

        if (deleted) {
            Toast.makeText(this, "Advert removed successfully", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Error removing advert", Toast.LENGTH_SHORT).show()
        }
    }
}