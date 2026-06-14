package com.uth.pulpefacil.dao

import android.content.ContentValues
import android.content.Context
import com.uth.pulpefacil.db.DatabaseHelper
import com.uth.pulpefacil.model.Movement
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MovementDAO(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun insertMovement(movement: Movement): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_MOVEMENT_PRODUCT_ID, movement.productId)
            put(DatabaseHelper.COL_MOVEMENT_QTY, movement.qty)
            put(DatabaseHelper.COL_MOVEMENT_TYPE, movement.type)
            put(DatabaseHelper.COL_MOVEMENT_DATE, SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(Date()))
            put(DatabaseHelper.COL_MOVEMENT_STATUS, 1)
        }
        
        db.beginTransaction()
        try {
            val id = db.insert(DatabaseHelper.TABLE_MOVEMENTS, null, values)
            
            // Actualizar el stock del producto
            val productQuery = "SELECT ${DatabaseHelper.COL_PRODUCT_STOCK} FROM ${DatabaseHelper.TABLE_PRODUCTS} WHERE ${DatabaseHelper.COL_PRODUCT_ID} = ?"
            val cursor = db.rawQuery(productQuery, arrayOf(movement.productId.toString()))
            if (cursor.moveToFirst()) {
                val currentStock = cursor.getInt(0)
                val newStock = if (movement.type == "IN") currentStock + movement.qty else currentStock - movement.qty
                
                val updateValues = ContentValues().apply {
                    put(DatabaseHelper.COL_PRODUCT_STOCK, newStock)
                }
                db.update(DatabaseHelper.TABLE_PRODUCTS, updateValues, "${DatabaseHelper.COL_PRODUCT_ID} = ?", arrayOf(movement.productId.toString()))
            }
            cursor.close()
            db.setTransactionSuccessful()
            return id
        } finally {
            db.endTransaction()
            db.close()
        }
    }

    fun getMovementsByProduct(productId: Int): List<Movement> {
        val list = mutableListOf<Movement>()
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_MOVEMENTS,
            null,
            "${DatabaseHelper.COL_MOVEMENT_PRODUCT_ID} = ?",
            arrayOf(productId.toString()),
            null, null, "${DatabaseHelper.COL_MOVEMENT_DATE} DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                list.add(Movement(
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MOVEMENT_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MOVEMENT_PRODUCT_ID)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MOVEMENT_QTY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MOVEMENT_TYPE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MOVEMENT_DATE)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MOVEMENT_STATUS))
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return list
    }
}
