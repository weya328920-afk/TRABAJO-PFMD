package com.ejemplo.worldcards.data.remote

import com.ejemplo.worldcards.data.local.Card
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.nio.charset.StandardCharsets
import java.util.Locale

class RestCountriesApiClient {

    companion object {
        private const val API_KEY = "rc_live_f485ddc7b6814d09b8c338f876ad492e"
        private const val BASE_URL = "https://api.restcountries.com/countries/v5"
    }

    @Throws(Exception::class)
    fun fetchCountriesByRegion(region: String, targetDeckId: Long): List<Card> {
        // v5 espera la región capitalizada: "Europe", "Americas", "Asia", "Africa", "Oceania"
        val formattedRegion = region.trim().lowercase(Locale.US)
            .replaceFirstChar { it.titlecase(Locale.US) }

        val encodedRegion = URLEncoder.encode(formattedRegion, "UTF-8")
        val urlString = "$BASE_URL?region=$encodedRegion&limit=100"

        val url = URL(urlString)
        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 10000
            readTimeout = 10000
            setRequestProperty("Authorization", "Bearer $API_KEY")
            setRequestProperty("Accept", "application/json")
        }

        try {
            val status = conn.responseCode
            if (status != HttpURLConnection.HTTP_OK) {
                val errorBody = conn.errorStream?.bufferedReader()?.use { it.readText() } ?: ""
                throw Exception("Error HTTP $status: $errorBody")
            }

            val responseText = BufferedReader(
                InputStreamReader(conn.inputStream, StandardCharsets.UTF_8)
            ).use { it.readText() }

            return parseCountriesV5Json(responseText, targetDeckId)
        } finally {
            conn.disconnect()
        }
    }

    private fun parseCountriesV5Json(jsonString: String, targetDeckId: Long): List<Card> {
        val result = mutableListOf<Card>()
        val root = JSONObject(jsonString)

        // En v5 los países vienen dentro de data -> objects
        val dataObj = root.optJSONObject("data") ?: return result
        val array = dataObj.optJSONArray("objects") ?: return result

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)

            // Códigos ISO (codes.alpha_2 y codes.alpha_3)
            val codesObj = obj.optJSONObject("codes")
            val alpha2 = codesObj?.optString("alpha_2", "") ?: ""
            val alpha3 = codesObj?.optString("alpha_3", "") ?: ""

            // Nombre común (names.common)
            val namesObj = obj.optJSONObject("names")
            val commonName = namesObj?.optString("common", "Desconocido") ?: "Desconocido"

            // Capital (capitals es un array de objetos con "name")
            val capitalsArr = obj.optJSONArray("capitals")
            val capital = if (capitalsArr != null && capitalsArr.length() > 0) {
                val firstCap = capitalsArr.optJSONObject(0)
                firstCap?.optString("name", "Sin capital") ?: capitalsArr.optString(0, "Sin capital")
            } else {
                "Sin capital"
            }

            // URL de bandera PNG desde FlagCDN usando el código alpha_2
            val flagPngUrl = if (alpha2.isNotEmpty()) {
                "https://flagcdn.com/w320/${alpha2.lowercase(Locale.US)}.png"
            } else {
                ""
            }

            // Datos extendidos para CountryDetailFragment
            val extra = JSONObject().apply {
                put("region", obj.optString("region", "-"))
                put("subregion", obj.optString("subregion", "-"))
                put("population", extractPopulation(obj))
                put("languages", extractListOrMap(obj, "languages"))
                put("currency", extractCurrencies(obj))
            }

            val card = Card().apply {
                deckId = targetDeckId
                remoteId = alpha3.ifEmpty { alpha2.ifEmpty { commonName } }
                front = commonName
                back = capital
                imageUrl = flagPngUrl
                extraInfo = extra.toString()
                source = "API"
            }

            result.add(card)
        }
        return result
    }

    private fun extractPopulation(obj: JSONObject): Long {
        val popObj = obj.optJSONObject("population")
        if (popObj != null) {
            return popObj.optLong("total", popObj.optLong("value", 0L))
        }
        return obj.optLong("population", 0L)
    }

    private fun extractListOrMap(obj: JSONObject, key: String): String {
        val arr = obj.optJSONArray(key)
        if (arr != null) {
            val items = mutableListOf<String>()
            for (i in 0 until arr.length()) {
                val itemObj = arr.optJSONObject(i)
                items.add(itemObj?.optString("name") ?: arr.optString(i))
            }
            return if (items.isEmpty()) "-" else items.joinToString(", ")
        }
        val mapObj = obj.optJSONObject(key)
        if (mapObj != null) {
            val items = mutableListOf<String>()
            val keys = mapObj.keys()
            while (keys.hasNext()) {
                items.add(mapObj.optString(keys.next()))
            }
            return if (items.isEmpty()) "-" else items.joinToString(", ")
        }
        return "-"
    }

    private fun extractCurrencies(obj: JSONObject): String {
        val arr = obj.optJSONArray("currencies")
        if (arr != null && arr.length() > 0) {
            val first = arr.optJSONObject(0)
            if (first != null) {
                val name = first.optString("name", first.optString("code", "-"))
                val symbol = first.optString("symbol", "")
                return if (symbol.isNotEmpty()) "$name ($symbol)" else name
            }
        }
        val mapObj = obj.optJSONObject("currencies")
        if (mapObj != null) {
            val keys = mapObj.keys()
            if (keys.hasNext()) {
                val code = keys.next()
                val detail = mapObj.optJSONObject(code)
                val name = detail?.optString("name", code) ?: code
                val symbol = detail?.optString("symbol", "") ?: ""
                return if (symbol.isNotEmpty()) "$name ($symbol)" else name
            }
        }
        return "-"
    }
}