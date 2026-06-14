package com.uth.pulpepos.model

data class Movement(
    val id: Int? = null,
    val productId: Int,
    val qty: Int,
    val type: String, // "IN" or "OUT"
    val date: String,
    val status: Int = 1
)
