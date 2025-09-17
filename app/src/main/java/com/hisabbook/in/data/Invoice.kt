package com.hisabbook.`in`.data

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.ServerTimestamp
import java.util.Date

data class Invoice(
    @DocumentId
    val id: String = "",
    val customerId: String = "",
    @ServerTimestamp
    val generationDate: Date? = null,
    val startDate: Date? = null,
    val endDate: Date? = null,
    val totalAmount: Double = 0.0,
    val storageUrl: String = ""
)
