package com.hisabbook.`in`.data

import com.google.firebase.firestore.DocumentId

data class Customer(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val phoneNumber: String = "",
    val address: String = ""
)
