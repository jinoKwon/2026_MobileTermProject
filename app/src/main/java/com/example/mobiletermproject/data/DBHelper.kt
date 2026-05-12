package com.example.mobiletermproject.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE $TABLE_TRAVEL_RECORDS (
                $COL_NO INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_PLACE TEXT NOT NULL,
                $COL_VISIT_DATE TEXT NOT NULL,
                $COL_MEMO TEXT,
                $COL_PHOTO_URI TEXT
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            // v2는 이전 지도 기능용 스키마였으나, 현재 앱은 동일 테이블 구조를 그대로 사용한다.
        }
    }

    override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // 버전 번호만 낮아진 경우에도 기존 데이터를 유지한다.
    }

    fun insert(record: TravelRecord): Long {
        val values = recordToContentValues(record)
        return writableDatabase.insert(TABLE_TRAVEL_RECORDS, null, values)
    }

    fun getAll(sortByDateAscending: Boolean = false): List<TravelRecord> {
        val records = mutableListOf<TravelRecord>()
        val orderBy = if (sortByDateAscending) {
            "$COL_VISIT_DATE ASC"
        } else {
            "$COL_VISIT_DATE DESC"
        }
        val cursor = readableDatabase.query(
            TABLE_TRAVEL_RECORDS,
            null,
            null,
            null,
            null,
            null,
            orderBy,
        )
        cursor.use {
            while (it.moveToNext()) {
                records.add(cursorToRecord(it))
            }
        }
        return records
    }

    fun getById(id: Long): TravelRecord? {
        val cursor = readableDatabase.query(
            TABLE_TRAVEL_RECORDS,
            null,
            "$COL_NO = ?",
            arrayOf(id.toString()),
            null,
            null,
            null,
        )
        cursor.use {
            if (!it.moveToFirst()) return null
            return cursorToRecord(it)
        }
    }

    fun update(record: TravelRecord): Int {
        val values = recordToContentValues(record)
        return writableDatabase.update(
            TABLE_TRAVEL_RECORDS,
            values,
            "$COL_NO = ?",
            arrayOf(record.no.toString()),
        )
    }

    fun delete(id: Long): Int {
        return writableDatabase.delete(
            TABLE_TRAVEL_RECORDS,
            "$COL_NO = ?",
            arrayOf(id.toString()),
        )
    }

    fun deleteAll(): Int {
        return writableDatabase.delete(TABLE_TRAVEL_RECORDS, null, null)
    }

    fun getRecordCount(): Int {
        val cursor = readableDatabase.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_TRAVEL_RECORDS",
            null,
        )
        cursor.use {
            if (it.moveToFirst()) return it.getInt(0)
        }
        return 0
    }

    private fun recordToContentValues(record: TravelRecord): ContentValues {
        return ContentValues().apply {
            put(COL_PLACE, record.place)
            put(COL_VISIT_DATE, record.visitDate)
            put(COL_MEMO, record.memo)
            put(COL_PHOTO_URI, record.photoUri)
        }
    }

    private fun cursorToRecord(cursor: Cursor): TravelRecord {
        return TravelRecord(
            no = cursor.getLong(cursor.getColumnIndexOrThrow(COL_NO)),
            place = cursor.getString(cursor.getColumnIndexOrThrow(COL_PLACE)),
            visitDate = cursor.getString(cursor.getColumnIndexOrThrow(COL_VISIT_DATE)),
            memo = cursor.getString(cursor.getColumnIndexOrThrow(COL_MEMO)).orEmpty(),
            photoUri = cursor.getString(cursor.getColumnIndexOrThrow(COL_PHOTO_URI)),
        )
    }

    companion object {
        private const val DATABASE_NAME = "travel_record.db"
        private const val DATABASE_VERSION = 2

        const val TABLE_TRAVEL_RECORDS = "travel_records"

        const val COL_NO = "no"
        const val COL_PLACE = "place"
        const val COL_VISIT_DATE = "visit_date"
        const val COL_MEMO = "memo"
        const val COL_PHOTO_URI = "photo_uri"
    }
}
