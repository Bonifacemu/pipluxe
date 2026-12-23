package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class OpenErLatestResponse(
    val result: String = "",
    @Json(name = "base_code") val baseCode: String = "USD",
    @Json(name = "time_last_update_utc") val timeLastUpdateUtc: String = "",
    @Json(name = "time_last_update_unix") val timeLastUpdateUnix: Long = 0L,
    @Json(name = "time_next_update_unix") val timeNextUpdateUnix: Long = 0L,
    val rates: Map<String, Double> = emptyMap()
)

/**
 * ExchangeRate-API Open Access (free, keyless) covering 160+ ISO 4217 world currencies
 * including Kenyan Shilling (KES) and local African, Asian, Middle Eastern & Americas currencies.
 */
interface ExchangeRateApi {
    @GET("v6/latest/{base}")
    suspend fun getLatestRates(
        @Path("base") baseCurrency: String
    ): OpenErLatestResponse

    companion object {
        private const val BASE_URL = "https://open.er-api.com/"

        fun create(): ExchangeRateApi {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(ExchangeRateApi::class.java)
        }
    }
}
