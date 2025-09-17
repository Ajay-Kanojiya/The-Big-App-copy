package com.hisabbook.`in`.data

import com.google.firebase.firestore.DocumentId

data class Shop(
    @DocumentId
    val uid: String = "",
    val shopName: String = ""
)
