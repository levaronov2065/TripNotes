package com.example.tripnotes.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class Location (
    val title: String,
    val lat: Double,
    val lng: Double,
)

@Serializable
data class RouteItem(
    val id: String,
    val title: String? = null,
    val type: RouteItemType,
    val locations: List<Location>,
    @SerialName("day_index") val dayIndex: Int,
    @SerialName("order_in_day") val orderInDay: Int,
    @SerialName("start_time") val startTime: String,
    @SerialName("end_time") val endTime: String
)

@Serializable
enum class RouteItemType {
    @SerialName("visit_at_place") VisitAtPlace,
    @SerialName("transport") Transport,
    @SerialName("from_to") FromTo
}