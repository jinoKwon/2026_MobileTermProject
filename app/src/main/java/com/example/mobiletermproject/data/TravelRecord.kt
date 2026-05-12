package com.example.mobiletermproject.data

data class TravelRecord(
    val no: Long = 0,
    val place: String,
    val visitDate: String,
    val memo: String = "",
    val photoUri: String? = null,
)
