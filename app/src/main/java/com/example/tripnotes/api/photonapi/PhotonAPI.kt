package com.example.tripnotes.api.photonapi

import com.example.tripnotes.api.CitySuggestionPhoton
import com.example.tripnotes.api.PlaceResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder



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

    suspend fun reverseGeocode(
        latitude: Double,
        longitude: Double,
        language: String = "ru"
    ): PlaceResult? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null

        try {
            val url = URL(
                "https://photon.komoot.io/reverse" +
                        "?lat=$latitude" +
                        "&lon=$longitude" +
//                        "&lang=$language" +
                        "&limit=1"
            )

            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            val responseCode = connection.responseCode
            if (responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext null
            }

            val body = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            parseReverseResponse(body)
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }

    private fun parseReverseResponse(json: String): PlaceResult? {
        val root = JSONObject(json)
        val features = root.optJSONArray("features") ?: return null

        val feature = features.optJSONObject(0) ?: return null
        val properties = feature.optJSONObject("properties") ?: return null
        val geometry = feature.optJSONObject("geometry") ?: return null
        val coordinates = geometry.optJSONArray("coordinates") ?: return null

        if (coordinates.length() < 2) return null

        val name = properties.optString("name", "")
        val street = properties.optString("street", "")
        val houseNumber = properties.optString("housenumber", "")
        val city = properties.optString("city", "")
        val state = properties.optString("state", "")
        val country = properties.optString("country", "")

        val streetAddress = listOf(street, houseNumber)
            .filter { it.isNotBlank() }
            .joinToString(" ")

        val address = listOf(country, state, city, streetAddress)
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")

        val title = when {
            name.isNotBlank() -> name
            city.isNotBlank() -> city
            address.isNotBlank() -> address
            else -> return null
        }

        return PlaceResult(
            name = title,
            address = address,
            latitude = coordinates.getDouble(1),
            longitude = coordinates.getDouble(0)
        )
    }

    suspend fun searchCities(query: String, limit: Int = 7): List<CitySuggestionPhoton> =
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
                connectTimeout = 10000
                readTimeout = 5000
            }
            try {
                if (conn.responseCode != 200) return@withContext emptyList()
                val body = conn.inputStream.bufferedReader().use { it.readText() }
                android.util.Log.d(
                    "FoundCity",
                    body
                )
                parse(body)
            } catch (e: Exception) {
                android.util.Log.d(
                    "FoundCity",
                    e.message.toString()
                )
                emptyList()
            } finally {
                conn.disconnect()
            }
        }

    private fun parse(json: String): List<CitySuggestionPhoton> {
        return try {
            val features = JSONObject(json).optJSONArray("features") ?: return emptyList()

            buildList {
                for (i in 0 until features.length()) {
                    val feature = features.getJSONObject(i)
                    val props = feature.optJSONObject("properties") ?: continue
                    val geometry = feature.optJSONObject("geometry") ?: continue
                    val coordinates = geometry.optJSONArray("coordinates") ?: continue

                    if (coordinates.length() < 2) continue

                    val name = props.optString("name").ifBlank { continue }

                    add(
                        CitySuggestionPhoton(
                            city = name,
                            state = props.optString("state"),
                            country = props.optString("country"),
                            latitude = coordinates.getDouble(1),
                            longitude = coordinates.getDouble(0)
                        )
                    )
                }
            }.distinctBy { it.displayName() }
        } catch (_: Exception) {
            emptyList()
        }
    }
}