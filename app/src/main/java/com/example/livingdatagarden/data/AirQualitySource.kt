package com.example.livingdatagarden.data

import com.google.gson.annotations.SerializedName
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Lo que devuelve Open-Meteo en "current"
data class AirCurrent(
    @SerializedName("us_aqi") val usAqi: Double?,
    @SerializedName("pm2_5") val pm25: Double?,
    @SerializedName("ozone") val ozone: Double?,
    @SerializedName("nitrogen_dioxide") val no2: Double?
)

data class AirResponse(val current: AirCurrent)

// Definición de la llamada (Retrofit arma el resto)
interface AirApi {
    @GET("v1/air-quality")
    suspend fun getAir(
        @Query("latitude") lat: Double,
        @Query("longitude") lon: Double,
        @Query("current") current: String = "us_aqi,pm2_5,ozone,nitrogen_dioxide"
    ): AirResponse
}

// Fuente de aire REAL: consulta la API de Open-Meteo
class AirQualitySource(
    private val lat: Double,
    private val lon: Double
) : AirSource {

    private val api: AirApi = Retrofit.Builder()
        .baseUrl("https://air-quality-api.open-meteo.com/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(AirApi::class.java)

    // Lectura completa (AQI + PM2.5 + ozono + NO2) para el Dashboard
    override suspend fun fetch(): AirCurrent = api.getAir(lat, lon).current

    // Solo el AQI, para cumplir con DataSource
    override suspend fun getValue(): Double =
        fetch().usAqi ?: error("La API no devolvió AQI")
}
// this connects with the air quality API to get the air quality data