package com.example.tripnotes.api.yandexgeo

import androidx.compose.ui.text.toLowerCase
import com.example.tripnotes.BuildConfig
import com.example.tripnotes.api.CitySuggestionYandex
import com.example.tripnotes.api.PlaceResult
import com.example.tripnotes.api.PlaceSuggestionYandex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object YandexGeocoderApi {
    val parser = YandexParser

    suspend fun suggestCities(
        query: String,
        limit: Int = 7
    ): List<CitySuggestionYandex> = withContext(Dispatchers.IO) {
        if (query.length < 2) return@withContext emptyList()

        suggestCitiesRaw(query, limit)
    }

    private suspend fun suggestCitiesRaw(
        query: String,
        limit: Int
    ): List<CitySuggestionYandex> = withContext(Dispatchers.IO) {
        if (query.length < 2) return@withContext emptyList()
        val apiKey = BuildConfig.YANDEX_GEOSUGGEST

        var connection: HttpURLConnection? = null
        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")

            val url = URL(
                "https://suggest-maps.yandex.ru/v1/suggest" +
                        "?apikey=$encodedKey" +
                        "&text=$encodedQuery" +
                        "&lang=ru_RU" +
                        "&results=$limit" +
                        "&types=country,province,locality" +
                        "&print_address=1"
            )

            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext emptyList()
            }

            val body = connection.inputStream.bufferedReader().use { it.readText() }

            parser.parseCitySuggestions(body)
        } catch (_: Exception) {
            emptyList()
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun suggestPlaces(
        query: String,
        latitude: Double,
        longitude: Double,
        apiKey: String,
        limit: Int = 7
    ): List<PlaceSuggestionYandex> = withContext(Dispatchers.IO) {
        if (query.length < 2) return@withContext emptyList()

        var connection: HttpURLConnection? = null

        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")

            val url = URL(
                "https://suggest-maps.yandex.ru/v1/suggest" +
                        "?apikey=$encodedKey" +
                        "&text=$encodedQuery" +
                        "&lang=ru_RU" +
                        "&results=$limit" +
                        "&types=geo,biz" +
                        "&print_address=1" +
                        "&ll=$longitude,$latitude" +
                        "&spn=1.0,1.0"
            )
            android.util.Log.d(
                "YandexSuggest",
                url.toString()
            )

            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                android.util.Log.d(
                    "YandexSuggest",
                    "yandex response code: ${connection.responseCode}"
                )
                return@withContext emptyList()
            }

            val body = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            android.util.Log.d(
                "YandexSuggest",
                "raw response: $body"
            )

            parser.parsePlaceSuggestions(body)
        } catch (_: Exception) {
            emptyList()
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun geocodeByAddress(
        query: String,
//        apiKey: String
    ): PlaceResult? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        val apiKey = BuildConfig.YANDEX_GEOCODER

        try {
            val encodedQuery = URLEncoder.encode(query, "UTF-8")
            val encodedKey = URLEncoder.encode(apiKey, "UTF-8")

            val url = URL(
                "https://geocode-maps.yandex.ru/1.x/" +
                        "?apikey=$encodedKey" +
                        "&geocode=$encodedQuery" +
                        "&lang=ru_RU" +
                        "&format=json" +
                        "&results=1"
            )
            android.util.Log.d(
                "CitySearch",
                url.toString()
            )

            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext null
            }

            val body = connection.inputStream
                .bufferedReader()
                .use { it.readText() }
            android.util.Log.d(
                "CitySearch",
                body
            )

            parser.parseYandexGeocodeResponse(body)
        } catch (e: Exception) {
            android.util.Log.d(
                "CitySearch",
                e.message.toString()
            )
            null
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun geocodeByCoordinates(
        latitude: Double,
        longitude: Double,
        apiKey: String
    ): PlaceResult? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null

        try {
            val encodedCoordinates = URLEncoder.encode(
                "$longitude,$latitude",
                "UTF-8"
            )

            val url = URL(
                "https://geocode-maps.yandex.ru/1.x/" +
                        "?apikey=${URLEncoder.encode(apiKey, "UTF-8")}" +
                        "&geocode=$encodedCoordinates" +
                        "&lang=ru_RU" +
                        "&format=json" +
                        "&results=1"
            )

            connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 5000
            connection.readTimeout = 5000

            if (connection.responseCode != HttpURLConnection.HTTP_OK) {
                return@withContext null
            }

            val body = connection.inputStream
                .bufferedReader()
                .use { it.readText() }

            parser.parseYandexGeocodeResponse(body)
        } catch (_: Exception) {
            null
        } finally {
            connection?.disconnect()
        }
    }
}

object YandexParser {
    fun parseYandexGeocodeResponse(json: String): PlaceResult? {
        val root = JSONObject(json)
        val response = root.optJSONObject("response") ?: return null
        val collection = response.optJSONObject("GeoObjectCollection") ?: return null
        val features = collection.optJSONArray("featureMember") ?: return null

        val feature = features.optJSONObject(0) ?: return null
        val geoObject = feature.optJSONObject("GeoObject") ?: return null

        val metaData = geoObject.optJSONObject("metaDataProperty") ?: return null
        val geocoderMetaData = metaData.optJSONObject("GeocoderMetaData") ?: return null
        val address = geocoderMetaData.optJSONObject("Address") ?: return null

        val formattedAddress = address.optString("formatted", "")
        val title = geoObject.optString("name", "")

        val point = geoObject.optJSONObject("Point") ?: return null
        val pos = point.optString("pos", "")
        val parts = pos.split(" ")
        if (parts.size < 2) return null

        val longitude = parts[0].toDoubleOrNull() ?: return null
        val latitude = parts[1].toDoubleOrNull() ?: return null

        android.util.Log.d(
            "CitySearch",
            "$latitude and $longitude are coordinates!"
        )

        return PlaceResult(
            name = title.ifBlank { formattedAddress },
            address = formattedAddress,
            latitude = latitude,
            longitude = longitude
        )
    }

    fun parseCitySuggestions(json: String): List<CitySuggestionYandex> {
        android.util.Log.d(
            "CitySearch",
            json
        )
        val root = JSONObject(json)
        val results = root.optJSONArray("results") ?: return emptyList()

        val suggestions = mutableListOf<CitySuggestionYandex>()

        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue

            val address = item.optJSONObject("address")
            val components = address?.optJSONArray("component")

            var city = ""
            var state = ""
            var country = ""

            if (city.isBlank()) {
                val title = item.optJSONObject("title") ?: continue

                city = title.optString("text", "")
            }

            if (city.isBlank()) continue

            if (components != null) {
                for (j in 0 until components.length()) {
                    val component = components.optJSONObject(j) ?: continue
                    val name = component.optString("name", "")
                    val kind = component.optJSONArray("kind")?.get(0).toString().uppercase()

                    when (kind) {
                        "LOCALITY" -> if (city.isBlank()) city = name
                        "PROVINCE" -> if (state.isBlank()) state = name
                        "COUNTRY" -> if (country.isBlank()) country = name
                    }
                }
            }

            val pos = item.optString("pos", "")
            val parts = pos.split(" ")

            val longitude = parts.getOrNull(0)?.toDoubleOrNull()
            val latitude = parts.getOrNull(1)?.toDoubleOrNull()

            suggestions.add(
                CitySuggestionYandex(
                    city = city,
                    state = state,
                    country = country,
                    latitude = latitude ?: 0.0,
                    longitude = longitude ?: 0.0
                )
            )
        }

        android.util.Log.d(
            "CitySearch",
            suggestions.toString()
        )

        return suggestions
    }

    fun parsePlaceSuggestions(
        json: String
    ): List<PlaceSuggestionYandex> {
        val root = JSONObject(json)
        val results = root.optJSONArray("results") ?: return emptyList()

        val suggestions = mutableListOf<PlaceSuggestionYandex>()

        for (i in 0 until results.length()) {
            val item = results.optJSONObject(i) ?: continue

            val title = item.optJSONObject("title")
                ?.optString("text", "")
                .orEmpty()

            val subtitle = item.optJSONObject("subtitle")
                ?.optString("text", "")
                .orEmpty()

            val addressObject = item.optJSONObject("address")

            val fullAddress = addressObject
                ?.optString("formatted_address", "")
                .orEmpty()

            val components = addressObject
                ?.optJSONArray("component")

            var country = ""
            var province = ""
            var city = ""

            if (components != null) {
                for (j in 0 until components.length()) {
                    val component = components.optJSONObject(j) ?: continue

                    val name = component.optString("name", "")
                    val kinds = component.optJSONArray("kind") ?: continue

                    for (k in 0 until kinds.length()) {
                        when (kinds.optString(k, "")) {
                            "COUNTRY" -> if (country.isBlank()) country = name
                            "PROVINCE" -> if (province.isBlank()) province = name
                            "LOCALITY" -> if (city.isBlank()) city = name
                        }
                    }
                }
            }

            suggestions.add(
                PlaceSuggestionYandex(
                    title = title,
                    subtitle = subtitle,
                    fullAddress = fullAddress,
                    country = country,
                    province = province,
                    city = city
                )
            )
        }

        return suggestions
    }
}
