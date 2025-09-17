package com.hisabbook.`in`.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Order(
    @DocumentId
    val id: String = "",
    val customerId: String = "",
    @ServerTimestamp
    val orderDate: Date? = null,
    val orderStatus: String = "Pending", // e.g., "Pending", "Completed"
    val items: List<OrderItem> = emptyList(),
    val totalAmount: Double = 0.0
)

data class OrderItem(
    val itemName: String = "",
    val quantity: Int = 0,
    val pricePerItem: Double = 0.0
) {
    // No-argument constructor for Firestore deserialization
    constructor() : this("", 0, 0.0)
}
