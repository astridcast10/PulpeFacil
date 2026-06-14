package com.uth.pulpefacil.dao

import android.content.ContentValues
import android.content.Context
import com.uth.pulpefacil.db.DatabaseHelper
import com.uth.pulpefacil.model.Product

class ProductDAO(context: Context) {
    private val dbHelper = DatabaseHelper(context)

    fun insertProduct(product: Product): Long {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_PRODUCT_NAME, product.name)
            put(DatabaseHelper.COL_PRODUCT_PRICE, product.price)
            put(DatabaseHelper.COL_PRODUCT_STOCK, product.stock)
            put(DatabaseHelper.COL_PRODUCT_IMAGE, product.image)
            put(DatabaseHelper.COL_PRODUCT_BARCODE, product.barcode)
            put(DatabaseHelper.COL_PRODUCT_STATUS, product.status)
        }
        val id = db.insert(DatabaseHelper.TABLE_PRODUCTS, null, values)
        db.close()
        return id
    }

    fun getAllProducts(): List<Product> {
        val productList = mutableListOf<Product>()
        val db = dbHelper.readableDatabase
        val query = "SELECT * FROM ${DatabaseHelper.TABLE_PRODUCTS} WHERE ${DatabaseHelper.COL_PRODUCT_STATUS} = 1"
        val cursor = db.rawQuery(query, null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_NAME))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_PRICE))
                val stock = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_STOCK))
                val image = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_IMAGE))
                val barcode = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_BARCODE))
                val status = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_STATUS))

                productList.add(Product(id, name, price, stock, image, barcode, status))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return productList
    }

    fun getProductById(id: Int): Product? {
        val db = dbHelper.readableDatabase
        val cursor = db.query(
            DatabaseHelper.TABLE_PRODUCTS,
            null,
            "${DatabaseHelper.COL_PRODUCT_ID} = ?",
            arrayOf(id.toString()),
            null, null, null
        )

        var product: Product? = null
        if (cursor.moveToFirst()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_NAME))
            val price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_PRICE))
            val stock = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_STOCK))
            val image = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_IMAGE))
            val barcode = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_BARCODE))
            val status = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_STATUS))
            product = Product(id, name, price, stock, image, barcode, status)
        }
        cursor.close()
        db.close()
        return product
    }

    fun updateProduct(product: Product): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_PRODUCT_NAME, product.name)
            put(DatabaseHelper.COL_PRODUCT_PRICE, product.price)
            // Aseguramos que el stock no sea negativo
            put(DatabaseHelper.COL_PRODUCT_STOCK, if (product.stock < 0) 0 else product.stock)
            put(DatabaseHelper.COL_PRODUCT_IMAGE, product.image)
            put(DatabaseHelper.COL_PRODUCT_BARCODE, product.barcode)
        }
        val result = db.update(
            DatabaseHelper.TABLE_PRODUCTS,
            values,
            "${DatabaseHelper.COL_PRODUCT_ID} = ?",
            arrayOf(product.id.toString())
        )
        db.close()
        return result
    }

    fun isBarcodeExists(barcode: String, excludeId: Int? = null): Boolean {
        val db = dbHelper.readableDatabase
        val query = if (excludeId != null) {
            "SELECT COUNT(*) FROM ${DatabaseHelper.TABLE_PRODUCTS} " +
            "WHERE ${DatabaseHelper.COL_PRODUCT_BARCODE} = ? " +
            "AND ${DatabaseHelper.COL_PRODUCT_ID} != ? " +
            "AND ${DatabaseHelper.COL_PRODUCT_STATUS} = 1"
        } else {
            "SELECT COUNT(*) FROM ${DatabaseHelper.TABLE_PRODUCTS} " +
            "WHERE ${DatabaseHelper.COL_PRODUCT_BARCODE} = ? " +
            "AND ${DatabaseHelper.COL_PRODUCT_STATUS} = 1"
        }
        
        val args = if (excludeId != null) {
            arrayOf(barcode, excludeId.toString())
        } else {
            arrayOf(barcode)
        }

        val cursor = db.rawQuery(query, args)
        var exists = false
        if (cursor.moveToFirst()) {
            exists = cursor.getInt(0) > 0
        }
        cursor.close()
        db.close()
        return exists
    }

    fun deleteProductLogical(id: Int): Int {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put(DatabaseHelper.COL_PRODUCT_STATUS, 0) // Borrado lógico
        }
        val result = db.update(
            DatabaseHelper.TABLE_PRODUCTS,
            values,
            "${DatabaseHelper.COL_PRODUCT_ID} = ?",
            arrayOf(id.toString())
        )
        db.close()
        return result
    }

    fun getLowStockProducts(limit: Int = 5): List<Product> {
        val productList = mutableListOf<Product>()
        val db = dbHelper.readableDatabase
        val query = "SELECT * FROM ${DatabaseHelper.TABLE_PRODUCTS} " +
                    "WHERE ${DatabaseHelper.COL_PRODUCT_STOCK} < ? " +
                    "AND ${DatabaseHelper.COL_PRODUCT_STATUS} = 1"
        val cursor = db.rawQuery(query, arrayOf(limit.toString()))

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_NAME))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_PRICE))
                val stock = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_STOCK))
                val image = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_IMAGE))
                val barcode = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_BARCODE))
                val status = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_STATUS))

                productList.add(Product(id, name, price, stock, image, barcode, status))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return productList
    }

    fun getInventoryTotalValue(): Double {
        val db = dbHelper.readableDatabase
        val query = "SELECT SUM(${DatabaseHelper.COL_PRODUCT_PRICE} * ${DatabaseHelper.COL_PRODUCT_STOCK}) FROM ${DatabaseHelper.TABLE_PRODUCTS} WHERE ${DatabaseHelper.COL_PRODUCT_STATUS} = 1"
        val cursor = db.rawQuery(query, null)
        var total = 0.0
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0)
        }
        cursor.close()
        db.close()
        return total
    }

    fun getTopValuedProducts(limit: Int = 5): List<Product> {
        val productList = mutableListOf<Product>()
        val db = dbHelper.readableDatabase
        val query = "SELECT *, (${DatabaseHelper.COL_PRODUCT_PRICE} * ${DatabaseHelper.COL_PRODUCT_STOCK}) as total_val " +
                    "FROM ${DatabaseHelper.TABLE_PRODUCTS} " +
                    "WHERE ${DatabaseHelper.COL_PRODUCT_STATUS} = 1 " +
                    "ORDER BY total_val DESC LIMIT ?"
        val cursor = db.rawQuery(query, arrayOf(limit.toString()))

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_ID))
                val name = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_NAME))
                val price = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_PRICE))
                val stock = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_STOCK))
                val image = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_IMAGE))
                val barcode = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_BARCODE))
                val status = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRODUCT_STATUS))
                productList.add(Product(id, name, price, stock, image, barcode, status))
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return productList
    }
}
