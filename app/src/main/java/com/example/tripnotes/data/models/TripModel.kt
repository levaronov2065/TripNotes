package com.example.tripnotes.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CityHint(
    val city: String? = null,
    val country: String? = null,
    val lat: Double? = null,
    val lng: Double? = null,
)

@Serializable
data class Waypoint(
    val id: String,
    val lat: Double,
    val lng: Double,
    val title: String? = null,
    val type: String? = null,
    @SerialName("day_index") val dayIndex: Int,
    @SerialName("order_in_day") val orderInDay: Int
)

@Serializable
data class Trip(
    val id: String,
    @SerialName("user_id") val userId: String,
    val title: String,
    @SerialName("start_date") val startDate: String,
    @SerialName("end_date") val endDate: String,
    @SerialName("city_hint") val cityHint: CityHint? = null,
    val waypoints: List<Waypoint> = emptyList(),
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class NewTrip(
    @SerialName("user_id") val userId: String,
    val title: String,
    @SerialName("start_date") val startDate: String,
    @SerialName("end_date") val endDate: String,
    @SerialName("city_hint") val cityHint: CityHint? = null
)