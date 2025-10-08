package com.example.project_emerguard

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class PhoneNumbersDatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "phoneNumbers.db"
        private const val DATABASE_VERSION = 2
        private const val TABLE_NAME = "phoneNumbers"
        private const val COLUMN_ID = "id"
        private const val COLUMN_NAME = "name"
        private const val COLUMN_PHONE_NUMBER = "phoneNumber"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTableQuery = """
        CREATE TABLE $TABLE_NAME (
            $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
            $COLUMN_NAME TEXT,      
            $COLUMN_PHONE_NUMBER TEXT
        )
    """.trimIndent()
        db?.execSQL(createTableQuery)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db?.execSQL("ALTER TABLE $TABLE_NAME ADD COLUMN $COLUMN_NAME TEXT")
        }
        // Handle other future upgrades by adding more conditions here
    }

    fun insertPhoneNumber(name: String, phoneNumber: String) {
        val values = ContentValues().apply {
            put(COLUMN_NAME, name)
            put(COLUMN_PHONE_NUMBER, phoneNumber)
        }
        writableDatabase.use { it.insert(TABLE_NAME, null, values) }
    }

    fun getAllPhoneNumbers(): List<PhoneNumber> {
        val phoneNumbers = mutableListOf<PhoneNumber>()
        val db = readableDatabase
        val cursor = db.query(TABLE_NAME, arrayOf(COLUMN_ID, COLUMN_NAME, COLUMN_PHONE_NUMBER), null, null, null, null, null)

        while (cursor?.moveToNext() == true) {
            val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NAME)) ?: ""
            val number = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE_NUMBER)) ?: ""
            phoneNumbers.add(PhoneNumber(id, name, number))
        }
        cursor?.close()
        db.close()

        return phoneNumbers
    }

    fun deletePhoneNumber(phoneNumber: String) {
        writableDatabase.use { db ->
            db.delete(TABLE_NAME, "$COLUMN_PHONE_NUMBER = ?", arrayOf(phoneNumber))
        }
    }
}
