package com.example.tripnotes.domain.model

data class Trip(
    val id: Int,
    val city: String,
    val country: String,
    val startDate: String,
    val endDate: String
)