package com.uth.pulpefacil.activities

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.RecyclerView
import com.uth.pulpefacil.R
import com.uth.pulpefacil.adapter.ProductAdapter
import com.uth.pulpefacil.dao.ProductDAO
import com.uth.pulpefacil.model.Product
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MainActivity : AppCompatActivity() {
    
    private lateinit var rvProducts: RecyclerView
    private lateinit var adapter: ProductAdapter
    private lateinit var productDAO: ProductDAO
    private lateinit var etSearch: EditText
    private var allProducts: List<Product> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        productDAO = ProductDAO(this)
        rvProducts = findViewById(R.id.rvProducts)
        etSearch = findViewById(R.id.etSearch)
        
        adapter = ProductAdapter(emptyList()) { product ->
            val intent = Intent(this, ProductDetailActivity::class.java)
            intent.putExtra("PRODUCT_ID", product.id)
            startActivity(intent)
        }
        rvProducts.adapter = adapter

        val fabAddProduct = findViewById<FloatingActionButton>(R.id.fabAddProduct)
        fabAddProduct.setOnClickListener {
            val intent = Intent(this, AddProductActivity::class.java)
            startActivity(intent)
        }

        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnGoToReports).setOnClickListener {
            val intent = Intent(this, InventoryReportsActivity::class.java)
            startActivity(intent)
        }

        setupSearch()
        checkCriticalStock()
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filterProducts(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun filterProducts(query: String) {
        val filteredList = if (query.isEmpty()) {
            allProducts
        } else {
            allProducts.filter { it.name.contains(query, ignoreCase = true) }
        }
        adapter.updateData(filteredList)
    }

    override fun onResume() {
        super.onResume()
        loadProducts()
    }

    private fun loadProducts() {
        allProducts = productDAO.getAllProducts()
        filterProducts(etSearch.text.toString())
    }

    private fun checkCriticalStock() {
        val lowStockProducts = productDAO.getLowStockProducts(5)
        if (lowStockProducts.isNotEmpty()) {
            val message = lowStockProducts.joinToString("\n") { 
                "- ${it.name}: ${it.stock} unidades" 
            }
            
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.critical_stock_title))
                .setMessage("${getString(R.string.critical_stock_message)}\n\n$message")
                .setPositiveButton(getString(R.string.btn_ok), null)
                .setIcon(android.R.drawable.ic_dialog_alert)
                .show()
        }
    }
}
