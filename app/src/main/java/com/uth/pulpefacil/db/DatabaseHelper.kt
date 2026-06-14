package com.uth.pulpefacil.db

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "pulpefacil.db"
        private const val DATABASE_VERSION = 3

        // Table Products
        const val TABLE_PRODUCTS = "products"
        const val COL_PRODUCT_ID = "id"
        const val COL_PRODUCT_NAME = "name"
        const val COL_PRODUCT_PRICE = "price"
        const val COL_PRODUCT_STOCK = "stock"
        const val COL_PRODUCT_IMAGE = "image"
        const val COL_PRODUCT_BARCODE = "barcode"
        const val COL_PRODUCT_STATUS = "status"

        // Table Movements
        const val TABLE_MOVEMENTS = "movements"
        const val COL_MOVEMENT_ID = "id"
        const val COL_MOVEMENT_PRODUCT_ID = "product_id"
        const val COL_MOVEMENT_QTY = "qty"
        const val COL_MOVEMENT_TYPE = "type"
        const val COL_MOVEMENT_DATE = "date"
        const val COL_MOVEMENT_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createProductsTable = ("CREATE TABLE " + TABLE_PRODUCTS + "("
                + COL_PRODUCT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_PRODUCT_NAME + " TEXT,"
                + COL_PRODUCT_PRICE + " REAL,"
                + COL_PRODUCT_STOCK + " INTEGER,"
                + COL_PRODUCT_IMAGE + " TEXT,"
                + COL_PRODUCT_BARCODE + " TEXT UNIQUE,"
                + COL_PRODUCT_STATUS + " INTEGER" + ")")

        val createMovementsTable = ("CREATE TABLE " + TABLE_MOVEMENTS + "("
                + COL_MOVEMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_MOVEMENT_PRODUCT_ID + " INTEGER,"
                + COL_MOVEMENT_QTY + " INTEGER,"
                + COL_MOVEMENT_TYPE + " TEXT,"
                + COL_MOVEMENT_DATE + " TEXT,"
                + COL_MOVEMENT_STATUS + " INTEGER,"
                + "FOREIGN KEY(" + COL_MOVEMENT_PRODUCT_ID + ") REFERENCES " + TABLE_PRODUCTS + "(" + COL_PRODUCT_ID + ")" + ")")

        db?.execSQL(createProductsTable)
        db?.execSQL(createMovementsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_MOVEMENTS")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_PRODUCTS")
        onCreate(db)
    }

    fun clearDatabase(context: Context) {
        val db = writableDatabase
        db.execSQL("DELETE FROM $TABLE_MOVEMENTS")
        db.execSQL("DELETE FROM $TABLE_PRODUCTS")
        db.close()
    }
}
