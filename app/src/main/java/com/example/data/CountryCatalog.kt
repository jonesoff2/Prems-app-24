package com.example.data

import android.content.Context
import android.telephony.TelephonyManager
import java.util.Locale

data class CountryGeoPoint(
    val code: String,
    val lon: Float,
    val lat: Float
)

data class CountryCaptureStat(
    val countryCode: String,
    val displayName: String,
    val flagEmoji: String,
    val count: Int,
    val lon: Float,
    val lat: Float
)

object CountryCatalog {

    val popularCountryCodes: List<String> = listOf(
        "FR", "BE", "CH", "CA", "US", "GB", "DE", "ES", "IT", "PT",
        "NL", "FI", "SE", "NO", "DK", "PL", "MA", "DZ", "TN", "BR",
        "MX", "AR", "JP", "KR", "AU", "IN", "TR", "GR", "EG", "ZA"
    )

    private val centroids: Map<String, Pair<Float, Float>> = mapOf(
        "FR" to (2.2f to 46.2f),
        "BE" to (4.5f to 50.5f),
        "CH" to (8.2f to 46.8f),
        "LU" to (6.1f to 49.8f),
        "MC" to (7.4f to 43.7f),
        "GB" to (-2.5f to 54.0f),
        "IE" to (-8.2f to 53.1f),
        "ES" to (-3.7f to 40.4f),
        "PT" to (-8.2f to 39.4f),
        "IT" to (12.6f to 42.8f),
        "DE" to (10.4f to 51.2f),
        "NL" to (5.3f to 52.1f),
        "DK" to (9.5f to 56.2f),
        "NO" to (8.5f to 61.5f),
        "SE" to (16.5f to 62.0f),
        "FI" to (26.0f to 64.0f),
        "IS" to (-19.0f to 65.0f),
        "PL" to (19.1f to 52.0f),
        "CZ" to (15.5f to 49.8f),
        "AT" to (14.5f to 47.5f),
        "HU" to (19.5f to 47.2f),
        "RO" to (25.0f to 45.9f),
        "GR" to (22.0f to 39.1f),
        "TR" to (35.2f to 39.0f),
        "UA" to (31.2f to 48.4f),
        "RU" to (95.0f to 61.5f),
        "US" to (-98.5f to 39.8f),
        "CA" to (-106.3f to 56.1f),
        "MX" to (-102.5f to 23.6f),
        "CU" to (-77.8f to 21.5f),
        "CO" to (-74.3f to 4.6f),
        "VE" to (-66.6f to 6.4f),
        "PE" to (-75.0f to -9.2f),
        "BR" to (-51.9f to -14.2f),
        "CL" to (-71.5f to -35.7f),
        "AR" to (-63.6f to -38.4f),
        "MA" to (-7.1f to 31.8f),
        "DZ" to (1.7f to 28.0f),
        "TN" to (9.5f to 33.9f),
        "EG" to (30.8f to 26.8f),
        "SN" to (-14.5f to 14.5f),
        "CI" to (-5.5f to 7.5f),
        "NG" to (8.7f to 9.1f),
        "CM" to (12.4f to 7.4f),
        "KE" to (37.9f to 0.0f),
        "ET" to (40.5f to 9.1f),
        "MG" to (46.9f to -18.8f),
        "ZA" to (22.9f to -30.6f),
        "SA" to (45.1f to 23.9f),
        "AE" to (53.8f to 23.4f),
        "IL" to (34.8f to 31.0f),
        "PK" to (69.3f to 30.4f),
        "IN" to (78.9f to 20.6f),
        "TH" to (100.9f to 15.9f),
        "VN" to (108.3f to 14.1f),
        "MY" to (101.9f to 4.2f),
        "ID" to (113.9f to -0.8f),
        "PH" to (121.8f to 12.9f),
        "CN" to (104.2f to 35.9f),
        "TW" to (121.0f to 23.7f),
        "KR" to (127.8f to 35.9f),
        "JP" to (138.3f to 36.2f),
        "AU" to (133.8f to -25.3f),
        "NZ" to (174.9f to -40.9f),
        "RE" to (55.5f to -21.1f),
        "GP" to (-61.6f to 16.3f),
        "MQ" to (-61.0f to 14.6f),
        "GF" to (-53.1f to 3.9f),
        "PF" to (-149.4f to -17.7f),
        "NC" to (165.6f to -21.0f)
    )

    // Stylized equirectangular continent polygons (lon, lat) for Canvas map backdrop
    val continentPolygons: List<List<Pair<Float, Float>>> = listOf(
        // North & Central America
        listOf(-168f to 66f, -140f to 70f, -95f to 70f, -78f to 63f, -64f to 54f, -54f to 47f, -75f to 35f, -81f to 25f, -97f to 26f, -90f to 21f, -83f to 10f, -78f to 8f, -105f to 20f, -117f to 32f, -125f to 49f, -152f to 60f),
        // Greenland
        listOf(-55f to 76f, -20f to 81f, -18f to 70f, -43f to 60f, -53f to 68f),
        // South America
        listOf(-78f to 9f, -62f to 11f, -50f to 2f, -35f to -6f, -39f to -18f, -53f to -34f, -68f to -54f, -74f to -48f, -71f to -30f, -81f to -5f),
        // Europe + UK/Nordics silhouette
        listOf(-9f to 37f, -9f to 43f, -2f to 44f, -5f to 48f, 3f to 51f, 8f to 55f, 6f to 62f, 18f to 69f, 31f to 70f, 44f to 66f, 52f to 52f, 40f to 45f, 29f to 41f, 22f to 37f, 16f to 38f, 12f to 44f, 5f to 43f, -5f to 36f),
        // Africa
        listOf(-17f to 15f, -13f to 28f, -5f to 36f, 10f to 37f, 32f to 31f, 43f to 12f, 51f to 11f, 41f to -2f, 35f to -24f, 28f to -33f, 18f to -35f, 12f to -17f, 9f to 4f, -8f to 5f),
        // Madagascar
        listOf(44f to -13f, 50f to -15f, 47f to -25f, 43f to -23f),
        // Asia (Eurasia East + India + SE Asia)
        listOf(45f to 42f, 60f to 55f, 70f to 70f, 110f to 74f, 170f to 67f, 162f to 55f, 141f to 52f, 129f to 40f, 122f to 31f, 108f to 20f, 104f to 2f, 97f to 16f, 88f to 22f, 78f to 8f, 68f to 24f, 56f to 26f, 44f to 13f, 35f to 31f),
        // Japan silhouette
        listOf(130f to 32f, 141f to 44f, 145f to 43f, 136f to 34f),
        // Australia
        listOf(114f to -22f, 129f to -14f, 142f to -11f, 153f to -26f, 149f to -37f, 137f to -35f, 115f to -34f),
        // New Zealand
        listOf(167f to -46f, 178f to -37f, 176f to -41f)
    )

    fun normalizeCode(raw: String?): String? {
        val cleaned = raw?.trim()?.uppercase(Locale.ROOT) ?: return null
        return if (cleaned.length == 2 && cleaned[0] in 'A'..'Z' && cleaned[1] in 'A'..'Z' && cleaned != "ZZ" && cleaned != "XX") {
            cleaned
        } else {
            null
        }
    }

    /**
     * Permissionless ISO country resolver (zero location permissions required).
     * Checks profile override -> Telephony network/SIM country -> system Locale -> "FR".
     */
    fun detectCountryCode(context: Context?, profileOverride: String? = null): String {
        normalizeCode(profileOverride)?.let { return it }

        if (context != null) {
            try {
                val tm = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
                normalizeCode(tm?.networkCountryIso)?.let { return it }
                normalizeCode(tm?.simCountryIso)?.let { return it }
            } catch (_: Exception) { /* Ignore */ }
        }

        normalizeCode(Locale.getDefault().country)?.let { return it }
        return "FR"
    }

    fun coordinatesForCode(code: String): Pair<Float, Float> {
        val norm = normalizeCode(code) ?: return 2.2f to 46.2f
        centroids[norm]?.let { return it }
        // Deterministic land fallback within [-40..60] lon, [10..50] lat if rare country code
        val hash = norm[0].code * 31 + norm[1].code
        val lon = -20f + (hash % 120)
        val lat = -15f + ((hash / 7) % 65)
        return lon to lat
    }

    fun displayCountryName(code: String, locale: Locale): String {
        val norm = normalizeCode(code) ?: return code
        return try {
            val name = Locale.Builder().setRegion(norm).build().getDisplayCountry(locale)
            name.ifBlank { norm }
        } catch (_: Exception) {
            norm
        }
    }

    fun flagEmoji(code: String): String {
        val norm = normalizeCode(code) ?: return "\uD83C\uDF0D"
        val first = Character.toChars(0x1F1E6 + (norm[0].code - 'A'.code))
        val second = Character.toChars(0x1F1E6 + (norm[1].code - 'A'.code))
        return String(first) + String(second)
    }

    fun buildCountryStats(
        captures: List<MoonCapture>,
        locale: Locale
    ): List<CountryCaptureStat> {
        return captures
            .mapNotNull { normalizeCode(it.countryCode) }
            .groupingBy { it }
            .eachCount()
            .entries
            .map { (code, count) ->
                val (lon, lat) = coordinatesForCode(code)
                CountryCaptureStat(
                    countryCode = code,
                    displayName = displayCountryName(code, locale),
                    flagEmoji = flagEmoji(code),
                    count = count,
                    lon = lon,
                    lat = lat
                )
            }
            .sortedWith(compareByDescending<CountryCaptureStat> { it.count }.thenBy { it.displayName })
    }
}
