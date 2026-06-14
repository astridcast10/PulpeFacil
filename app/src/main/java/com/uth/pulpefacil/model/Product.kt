package com.uth.pulpefacil.model

data class Product(
    val id: Int? = null,
    val name: String,
    val price: Double,
    val stock: Int,
    val image: String?,
    val barcode: String? = null,
    val status: Int = 1
)
