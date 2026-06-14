package com.uth.pulpefacil.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.uth.pulpefacil.R
import com.uth.pulpefacil.adapter.MovementAdapter
import com.uth.pulpefacil.dao.MovementDAO

class MovementHistoryActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_movement_history)

        val productId = intent.getIntExtra("PRODUCT_ID", -1)
        if (productId != -1) {
            val rvMovements = findViewById<RecyclerView>(R.id.rvMovements)
            val movementDAO = MovementDAO(this)
            val movements = movementDAO.getMovementsByProduct(productId)
            
            rvMovements.adapter = MovementAdapter(movements)
        }
    }
}
