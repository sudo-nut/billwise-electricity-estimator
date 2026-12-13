package com.java.individual_assignment

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.core.app.ApplicationProvider

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.java.individual_assignment", appContext.packageName)
    }

    @Test
    fun databaseRecordsCanBeEditedAndDeleted() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        val db = BillDatabase(context)
        db.writableDatabase.execSQL("DELETE FROM bills")
        val id = db.save(Bill(month = "Jan", kwh = 250, rebate = 0, charges = Tariff.charges(250), finalCost = Tariff.charges(250)))
        org.junit.Assert.assertTrue(db.update(Bill(id, "Feb", 300, 2, Tariff.charges(300), Tariff.finalCost(Tariff.charges(300), 2))))
        org.junit.Assert.assertEquals("Feb", db.get(id)?.month)
        val duplicateMonthId = db.save(Bill(month = "Feb", kwh = 200, rebate = 0, charges = Tariff.charges(200), finalCost = Tariff.charges(200)))
        org.junit.Assert.assertEquals(2, db.all().count { it.month == "Feb" })
        org.junit.Assert.assertTrue(db.delete(id))
        org.junit.Assert.assertNull(db.get(id))
        db.delete(duplicateMonthId)
        db.close()
    }
}
