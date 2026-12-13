package com.java.individual_assignment

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.math.BigDecimal

/** Device-local store. It has no network dependency and allows duplicate months. */
class BillDatabase(context: Context) : SQLiteOpenHelper(context, "electricity_bills.db", null, 2) {
    override fun onCreate(db: SQLiteDatabase) = createBillsTable(db, "bills")

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            createBillsTable(db, "bills_v2")
            db.execSQL("INSERT INTO bills_v2 (id,month,kwh,rebate,charges,final_cost) SELECT id,month,kwh,rebate,charges,final_cost FROM bills")
            db.execSQL("DROP TABLE bills")
            db.execSQL("ALTER TABLE bills_v2 RENAME TO bills")
        }
    }

    private fun createBillsTable(db: SQLiteDatabase, tableName: String) {
        db.execSQL(
            """CREATE TABLE $tableName (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                month TEXT NOT NULL,
                kwh INTEGER NOT NULL CHECK(kwh BETWEEN 1 AND 1000),
                rebate INTEGER NOT NULL CHECK(rebate BETWEEN 0 AND 5),
                charges TEXT NOT NULL,
                final_cost TEXT NOT NULL
            )""".trimIndent()
        )
    }

    fun save(bill: Bill): Long = writableDatabase.insertOrThrow("bills", null, bill.toContentValues())

    fun update(bill: Bill): Boolean = writableDatabase.update(
        "bills", bill.toContentValues(), "id=?", arrayOf(bill.id.toString())
    ) == 1

    fun delete(id: Long): Boolean = writableDatabase.delete("bills", "id=?", arrayOf(id.toString())) == 1

    fun get(id: Long): Bill? = readableDatabase.rawQuery(
        "SELECT id,month,kwh,rebate,charges,final_cost FROM bills WHERE id=?", arrayOf(id.toString())
    ).use { cursor -> if (cursor.moveToFirst()) cursor.toBill() else null }

    fun all(): List<Bill> = buildList {
        readableDatabase.rawQuery(
            "SELECT id,month,kwh,rebate,charges,final_cost FROM bills ORDER BY id DESC", null
        ).use { cursor ->
            while (cursor.moveToNext()) add(cursor.toBill())
        }
    }

    private fun Cursor.toBill() = Bill(
        id = getLong(0),
        month = getString(1),
        kwh = getInt(2),
        rebate = getInt(3),
        charges = BigDecimal(getString(4)),
        finalCost = BigDecimal(getString(5))
    )

    private fun Bill.toContentValues() = ContentValues().apply {
        put("month", month)
        put("kwh", kwh)
        put("rebate", rebate)
        put("charges", charges.toPlainString())
        put("final_cost", finalCost.toPlainString())
    }
}
