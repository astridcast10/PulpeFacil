package com.uth.pulpefacil.activities

import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.uth.pulpefacil.R
import com.uth.pulpefacil.adapter.ProductAdapter
import com.uth.pulpefacil.dao.ProductDAO

class InventoryReportsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_inventory_reports)

        val txtTotalValue = findViewById<TextView>(R.id.txtTotalInventoryValue)
        val rvTopProducts = findViewById<RecyclerView>(R.id.rvTopProducts)

        val productDAO = ProductDAO(this)

        // 1. Mostrar Valor Total
        val totalValue = productDAO.getInventoryTotalValue()
        val currency = getString(R.string.currency_symbol)
        txtTotalValue.text = "$currency ${String.format("%.2f", totalValue)}"

        // 2. Mostrar Top 5 Productos
        val topProducts = productDAO.getTopValuedProducts(5)
        val adapter = ProductAdapter(topProducts) { product ->
            // Opcional: ir al detalle si se desea
        }
        rvTopProducts.adapter = adapter
    }
}
