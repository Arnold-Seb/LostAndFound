package com.example.lostandfound

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button

class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        setContentView(R.layout.activity_main)

        val btnCreateAdvert = findViewById<Button>(R.id.btnCreateAdvert)
        val btnShowItems = findViewById<Button>(R.id.btnShowItems)
        val btnShowMap = findViewById<Button>(R.id.btnShowMap)

        btnCreateAdvert.setOnClickListener {

            startActivity(
                Intent(this, CreateAdvertActivity::class.java)
            )
        }

        btnShowItems.setOnClickListener {

            startActivity(
                Intent(this, ListAdvertActivity::class.java)
            )
        }

        btnShowMap.setOnClickListener {

            startActivity(
                Intent(this, MapActivity::class.java)
            )
        }
    }
}