package ru.aronovla.tripnotes.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CityHint(
    val city: String,
    val country: String,
    val lat: Double,
    val lng: Double
) {
    fun displayName(): String = "$city, $country"
}

@Serializable
data class Trip(
    val id: String,
    @SerialName("user_id") val userId: String,
    val title: String,
    @SerialName("start_date") val startDate: String,
    @SerialName("end_date") val endDate: String,
    @SerialName("city_hint") val cityHint: CityHint,
    @SerialName("route_items") val routeItems: List<RouteItem> = emptyList(),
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