package com.example.lostandfound

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView

class ListAdvertActivity : Activity() {

    private lateinit var spinnerFilterCategory: Spinner
    private lateinit var listViewAdverts: ListView
    private lateinit var databaseHelper: DatabaseHelper

    private var advertList = ArrayList<Advert>()

    private val filterCategories = arrayOf(
        "All",
        "Electronics",
        "Pets",
        "Wallets",
        "Keys",
        "Documents",
        "Other"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_advert)

        spinnerFilterCategory = findViewById(R.id.spinnerFilterCategory)
        listViewAdverts = findViewById(R.id.listViewAdverts)
        databaseHelper = DatabaseHelper(this)

        val spinnerAdapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            filterCategories
        )
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerFilterCategory.adapter = spinnerAdapter

        spinnerFilterCategory.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                loadAdverts(filterCategories[position])
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        listViewAdverts.setOnItemClickListener { _, _, position, _ ->
            if (advertList.isNotEmpty()) {
                val selectedAdvert = advertList[position]
                val intent = Intent(this, DetailActivity::class.java)
                intent.putExtra("advert_id", selectedAdvert.id)
                startActivity(intent)
            }
        }
    }

    override fun onResume() {
        super.onResume()

        val selectedCategory = spinnerFilterCategory.selectedItem?.toString() ?: "All"
        loadAdverts(selectedCategory)
    }

    private fun loadAdverts(category: String) {
        advertList = if (category == "All") {
            databaseHelper.getAllAdverts()
        } else {
            databaseHelper.getAdvertsByCategory(category)
        }

        val displayList = ArrayList<String>()

        if (advertList.isEmpty()) {
            displayList.add("No adverts found.")
        } else {
            for (advert in advertList) {
                val itemText = """
                    ${advert.postType}: ${advert.description}
                    Category: ${advert.category}
                    Location: ${advert.location}
                    Posted: ${advert.createdAt}
                """.trimIndent()

                displayList.add(itemText)
            }
        }

        val listAdapter = object : ArrayAdapter<String>(
            this,
            android.R.layout.simple_list_item_1,
            displayList
        ) {
            override fun isEnabled(position: Int): Boolean {
                return advertList.isNotEmpty()
            }

            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val view = super.getView(position, convertView, parent)
                val textView = view.findViewById<TextView>(android.R.id.text1)
                textView.textSize = 16f
                textView.setPadding(20, 20, 20, 20)
                return view
            }
        }

        listViewAdverts.adapter = listAdapter
    }
}