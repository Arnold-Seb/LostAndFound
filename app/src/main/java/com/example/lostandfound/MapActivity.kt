package com.example.lostandfound

import android.app.Activity
import android.location.Geocoder
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Locale

class MapActivity : Activity(), OnMapReadyCallback {

    private lateinit var googleMap: GoogleMap
    private lateinit var databaseHelper: DatabaseHelper
    private lateinit var editSearchLocation: EditText
    private lateinit var btnSearchLocation: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        databaseHelper = DatabaseHelper(this)

        editSearchLocation = findViewById(R.id.editSearchLocation)
        btnSearchLocation = findViewById(R.id.btnSearchLocation)

        val mapFragment =
            fragmentManager.findFragmentById(R.id.map) as com.google.android.gms.maps.MapFragment

        mapFragment.getMapAsync(this)

        btnSearchLocation.setOnClickListener {
            searchLocation()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map

        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.uiSettings.isCompassEnabled = true

        loadAdvertMarkers()
    }

    private fun loadAdvertMarkers() {
        val adverts = databaseHelper.getAllAdverts()

        if (adverts.isEmpty()) {
            val defaultLocation = LatLng(-37.8136, 144.9631)
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10f))
            Toast.makeText(this, "No lost or found items saved yet", Toast.LENGTH_SHORT).show()
            return
        }

        var firstValidLocation: LatLng? = null

        for (advert in adverts) {
            if (advert.latitude != 0.0 && advert.longitude != 0.0) {
                val itemLocation = LatLng(advert.latitude, advert.longitude)

                googleMap.addMarker(
                    MarkerOptions()
                        .position(itemLocation)
                        .title("${advert.postType}: ${advert.category}")
                        .snippet("${advert.description} - ${advert.location}")
                )

                if (firstValidLocation == null) {
                    firstValidLocation = itemLocation
                }
            }
        }

        if (firstValidLocation != null) {
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(firstValidLocation, 13f))
        } else {
            val defaultLocation = LatLng(-37.8136, 144.9631)
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 10f))
            Toast.makeText(this, "Saved items do not have valid coordinates", Toast.LENGTH_LONG).show()
        }
    }

    private fun searchLocation() {
        val locationText = editSearchLocation.text.toString().trim()

        if (locationText.isEmpty()) {
            editSearchLocation.error = "Enter a location"
            return
        }

        try {
            val geocoder = Geocoder(this, Locale.getDefault())
            val addresses = geocoder.getFromLocationName(locationText, 1)

            if (!addresses.isNullOrEmpty()) {
                val address = addresses[0]
                val searchedLocation = LatLng(address.latitude, address.longitude)

                googleMap.addMarker(
                    MarkerOptions()
                        .position(searchedLocation)
                        .title("Searched Location")
                        .snippet(address.getAddressLine(0))
                )

                googleMap.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(searchedLocation, 15f)
                )
            } else {
                Toast.makeText(this, "Location not found", Toast.LENGTH_SHORT).show()
            }

        } catch (e: Exception) {
            Toast.makeText(this, "Error searching location", Toast.LENGTH_SHORT).show()
        }
    }
}