package com.uth.pulpefacil.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.uth.pulpefacil.R
import com.uth.pulpefacil.model.Movement

class MovementAdapter(private val movementList: List<Movement>) :
    RecyclerView.Adapter<MovementAdapter.MovementViewHolder>() {

    class MovementViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgType: ImageView = view.findViewById(R.id.imgMovementType)
        val txtType: TextView = view.findViewById(R.id.txtMovementType)
        val txtDate: TextView = view.findViewById(R.id.txtMovementDate)
        val txtQty: TextView = view.findViewById(R.id.txtMovementQty)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MovementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_movement, parent, false)
        return MovementViewHolder(view)
    }

    override fun onBindViewHolder(holder: MovementViewHolder, position: Int) {
        val movement = movementList[position]
        
        if (movement.type == "IN") {
            holder.imgType.setImageResource(android.R.drawable.ic_input_add)
            holder.txtType.text = "Entrada"
            holder.txtQty.text = "+${movement.qty}"
            holder.txtQty.setTextColor(holder.itemView.context.getColor(R.color.pastel_purple_primary))
        } else {
            holder.imgType.setImageResource(android.R.drawable.ic_delete)
            holder.txtType.text = "Salida"
            holder.txtQty.text = "-${movement.qty}"
            holder.txtQty.setTextColor(holder.itemView.context.getColor(android.R.color.holo_red_dark))
        }
        
        holder.txtDate.text = movement.date
    }

    override fun getItemCount(): Int = movementList.size
}
