package com.hisabbook.`in`.data

import com.google.firebase.firestore.DocumentId

data class PriceListItem(
    @DocumentId
    val id: String = "",
    val itemName: String = "",
    val price: Double = 0.0
)
