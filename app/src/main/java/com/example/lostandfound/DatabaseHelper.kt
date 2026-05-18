package com.example.lostandfound

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {

        private const val DATABASE_NAME = "lost_found.db"
        private const val DATABASE_VERSION = 2

        private const val TABLE_ADVERTS = "adverts"

        private const val COL_ID = "id"
        private const val COL_POST_TYPE = "post_type"
        private const val COL_NAME = "name"
        private const val COL_PHONE = "phone"
        private const val COL_DESCRIPTION = "description"
        private const val COL_DATE_LOST_FOUND = "date_lost_found"
        private const val COL_LOCATION = "location"
        private const val COL_CATEGORY = "category"
        private const val COL_IMAGE_URI = "image_uri"
        private const val COL_CREATED_AT = "created_at"
        private const val COL_LATITUDE = "latitude"
        private const val COL_LONGITUDE = "longitude"
    }

    override fun onCreate(db: SQLiteDatabase) {

        val createTable = """
            CREATE TABLE $TABLE_ADVERTS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_POST_TYPE TEXT NOT NULL,
                $COL_NAME TEXT NOT NULL,
                $COL_PHONE TEXT NOT NULL,
                $COL_DESCRIPTION TEXT NOT NULL,
                $COL_DATE_LOST_FOUND TEXT NOT NULL,
                $COL_LOCATION TEXT NOT NULL,
                $COL_CATEGORY TEXT NOT NULL,
                $COL_IMAGE_URI TEXT NOT NULL,
                $COL_CREATED_AT TEXT NOT NULL,
                $COL_LATITUDE REAL NOT NULL,
                $COL_LONGITUDE REAL NOT NULL
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(
        db: SQLiteDatabase,
        oldVersion: Int,
        newVersion: Int
    ) {

        db.execSQL("DROP TABLE IF EXISTS $TABLE_ADVERTS")
        onCreate(db)
    }

    fun insertAdvert(
        postType: String,
        name: String,
        phone: String,
        description: String,
        dateLostFound: String,
        location: String,
        category: String,
        imageUri: String,
        createdAt: String,
        latitude: Double,
        longitude: Double
    ): Boolean {

        val db = writableDatabase

        val values = ContentValues().apply {

            put(COL_POST_TYPE, postType)
            put(COL_NAME, name)
            put(COL_PHONE, phone)
            put(COL_DESCRIPTION, description)
            put(COL_DATE_LOST_FOUND, dateLostFound)
            put(COL_LOCATION, location)
            put(COL_CATEGORY, category)
            put(COL_IMAGE_URI, imageUri)
            put(COL_CREATED_AT, createdAt)
            put(COL_LATITUDE, latitude)
            put(COL_LONGITUDE, longitude)
        }

        val result = db.insert(TABLE_ADVERTS, null, values)

        db.close()

        return result != -1L
    }

    fun getAllAdverts(): ArrayList<Advert> {

        val adverts = ArrayList<Advert>()

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_ADVERTS ORDER BY $COL_ID DESC",
            null
        )

        if (cursor.moveToFirst()) {

            do {
                adverts.add(cursorToAdvert(cursor))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return adverts
    }

    fun getAdvertsByCategory(category: String): ArrayList<Advert> {

        val adverts = ArrayList<Advert>()

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_ADVERTS WHERE $COL_CATEGORY = ? ORDER BY $COL_ID DESC",
            arrayOf(category)
        )

        if (cursor.moveToFirst()) {

            do {
                adverts.add(cursorToAdvert(cursor))
            } while (cursor.moveToNext())
        }

        cursor.close()
        db.close()

        return adverts
    }

    fun getAdvertById(id: Int): Advert? {

        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_ADVERTS WHERE $COL_ID = ?",
            arrayOf(id.toString())
        )

        var advert: Advert? = null

        if (cursor.moveToFirst()) {
            advert = cursorToAdvert(cursor)
        }

        cursor.close()
        db.close()

        return advert
    }

    fun deleteAdvert(id: Int): Boolean {

        val db = writableDatabase

        val result = db.delete(
            TABLE_ADVERTS,
            "$COL_ID = ?",
            arrayOf(id.toString())
        )

        db.close()

        return result > 0
    }

    private fun cursorToAdvert(cursor: Cursor): Advert {

        return Advert(
            id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
            postType = cursor.getString(cursor.getColumnIndexOrThrow(COL_POST_TYPE)),
            name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME)),
            phone = cursor.getString(cursor.getColumnIndexOrThrow(COL_PHONE)),
            description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
            dateLostFound = cursor.getString(cursor.getColumnIndexOrThrow(COL_DATE_LOST_FOUND)),
            location = cursor.getString(cursor.getColumnIndexOrThrow(COL_LOCATION)),
            category = cursor.getString(cursor.getColumnIndexOrThrow(COL_CATEGORY)),
            imageUri = cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_URI)),
            createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT)),
            latitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE)),
            longitude = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE))
        )
    }
}