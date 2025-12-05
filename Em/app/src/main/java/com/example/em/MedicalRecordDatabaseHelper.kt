package com.example.em

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class MedicalRecordDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, "medical_records.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE records (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT,
                age TEXT,
                category TEXT,
                condition TEXT
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS records")
        onCreate(db)
    }

    fun addRecord(record: MedicalRecord): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", record.name)
            put("age", record.age)
            put("category", record.category)
            put("condition", record.condition)
        }
        return db.insert("records", null, values)
    }

    fun getAllRecords(): List<MedicalRecord> {
        val list = mutableListOf<MedicalRecord>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM records", null)
        if (cursor.moveToFirst()) {
            do {
                val record = MedicalRecord(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    age = cursor.getString(cursor.getColumnIndexOrThrow("age")),
                    category = cursor.getString(cursor.getColumnIndexOrThrow("category")),
                    condition = cursor.getString(cursor.getColumnIndexOrThrow("condition"))
                )
                list.add(record)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}
