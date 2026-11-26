package com.example.tripnotes.data.photonapi

import com.example.tripnotes.data.models.PlaceResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class CitySuggestion(
    val city: String,
    val state: String,
    val country: String
) {
    fun displayName(): String =
        listOf(city, state, country).filter { it.isNotBlank() }.joinToString(", ")
}

object PhotonApi {
    suspend fun searchPlaces(query: String): List<PlaceResult> =
        withContext(Dispatchers.IO) {
            try {
                val encoded = URLEncoder.encode(query, "UTF-8")
                val url = URL("https://photon.komoot.io/api/?q=$encoded")
                val response = url.openConnection().getInputStream().bufferedReader().readText()
                val json = JSONObject(response)
                val features = json.getJSONArray("features")
                val places = mutableListOf<PlaceResult>()

                for (i in 0 until features.length()) {
                    val feature = features.getJSONObject(i)
                    val properties = feature.getJSONObject("properties")
                    val geometry = feature.getJSONObject("geometry")
                    val coordinates = geometry.getJSONArray("coordinates")

                    val name = properties.optString("name", "")
                    val street = properties.optString("street", "")
                    val houseNumber = properties.optString("housenumber", "")
                    val city = properties.optString("city", "")
                    val country = properties.optString("country", "")

                    val streetAddress = listOf(street, houseNumber)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")

                    val addressParts = listOf(country, city, streetAddress)
                        .filter { it.isNotBlank() }
                        .distinct()

                    val fullAddress = addressParts.joinToString(", ")
                    val displayName = if (name.isNotBlank()) name else fullAddress

                    if (displayName.isNotBlank()) {
                        places.add(
                            PlaceResult(
                                name = displayName,
                                address = fullAddress,
                                latitude = coordinates.getDouble(1),
                                longitude = coordinates.getDouble(0)
                            )
                        )
                    }
                }
                places
            } catch (_: Exception) {
                emptyList()
            }
        }

    suspend fun searchCities(query: String, limit: Int = 7): List<CitySuggestion> =
        withContext(Dispatchers.IO) {
            if (query.length < 2) return@withContext emptyList()

            val encoded = URLEncoder.encode(query, "UTF-8")
            val url = URL(
                "https://photon.komoot.io/api/?q=$encoded" +
                        "&layer=city" +
                        "&lang=en"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
            }
            try {
                if (conn.responseCode != 200) return@withContext emptyList()
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                parse(body)
            } catch (e: Exception) {
                emptyList()
            } finally {
                conn.disconnect()
            }
        }

    private fun parse(json: String): List<CitySuggestion> {
        return try {
            val features = JSONObject(json).optJSONArray("features") ?: return emptyList()
            buildList {
                for (i in 0 until features.length()) {
                    val props = features.getJSONObject(i).optJSONObject("properties") ?: continue
                    val name = props.optString("name").ifBlank { continue }
//                val type = props.optString("type")
                    // Дополнительная страховка поверх osm_tag
//                if (type != "city" && type != "locality") continue

                    add(
                        CitySuggestion(
                            city = name,
                            state = props.optString("state"),
                            country = props.optString("country")
                        )
                    )
                }
            }.distinctBy { it.displayName() }
        } catch (e: Exception) {
            emptyList()
        }
    }
}