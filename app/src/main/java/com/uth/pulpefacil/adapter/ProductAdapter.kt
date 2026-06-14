package com.uth.pulpefacil.adapter

import android.graphics.BitmapFactory
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.uth.pulpefacil.R
import com.uth.pulpefacil.model.Product

class ProductAdapter(
    private var productList: List<Product>,
    private val onItemClick: (Product) -> Unit
) : RecyclerView.Adapter<ProductAdapter.ProductViewHolder>() {

    class ProductViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgProduct: ImageView = view.findViewById(R.id.imgProduct)
        val txtProductName: TextView = view.findViewById(R.id.txtProductName)
        val txtProductPrice: TextView = view.findViewById(R.id.txtProductPrice)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ProductViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_product, parent, false)
        return ProductViewHolder(view)
    }

    override fun onBindViewHolder(holder: ProductViewHolder, position: Int) {
        val product = productList[position]
        val context = holder.itemView.context
        holder.txtProductName.text = product.name
        
        val currencySymbol = context.getString(R.string.currency_symbol)
        holder.txtProductPrice.text = "$currencySymbol ${String.format("%.2f", product.price)}"

        holder.itemView.setOnClickListener { onItemClick(product) }

        if (!product.image.isNullOrEmpty()) {
            try {
                val imageBytes = Base64.decode(product.image, Base64.DEFAULT)
                val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                holder.imgProduct.setImageBitmap(decodedImage)
            } catch (e: Exception) {
                holder.imgProduct.setImageResource(android.R.drawable.ic_menu_report_image)
            }
        } else {
            holder.imgProduct.setImageResource(android.R.drawable.ic_menu_report_image)
        }
    }

    override fun getItemCount(): Int = productList.size

    fun updateData(newList: List<Product>) {
        productList = newList
        notifyDataSetChanged()
    }
}
