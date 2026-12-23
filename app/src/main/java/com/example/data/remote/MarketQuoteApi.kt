package com.example.data.remote

import com.squareup.moshi.JsonClass
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class YahooChartEnvelope(
    val chart: YahooChartBody? = null
)

@JsonClass(generateAdapter = true)
data class YahooChartBody(
    val result: List<YahooChartResult>? = null
)

@JsonClass(generateAdapter = true)
data class YahooChartResult(
    val meta: YahooChartMeta? = null,
    val timestamp: List<Long>? = null,
    val indicators: YahooIndicators? = null
)

@JsonClass(generateAdapter = true)
data class YahooChartMeta(
    val symbol: String? = null,
    val currency: String? = null,
    val regularMarketPrice: Double? = null,
    val chartPreviousClose: Double? = null,
    val previousClose: Double? = null,
    val regularMarketTime: Long? = null
)

@JsonClass(generateAdapter = true)
data class YahooIndicators(
    val quote: List<YahooQuoteSeries>? = null
)

@JsonClass(generateAdapter = true)
data class YahooQuoteSeries(
    val open: List<Double?>? = null,
    val high: List<Double?>? = null,
    val low: List<Double?>? = null,
    val close: List<Double?>? = null,
    val volume: List<Long?>? = null
)

interface MarketQuoteApi {
    @GET("v8/finance/chart/{symbol}")
    suspend fun getChart(
        @Path(value = "symbol", encoded = true) symbol: String,
        @Query("range") range: String = "5d",
        @Query("interval") interval: String = "1d"
    ): YahooChartEnvelope

    companion object {
        private const val BASE_URL = "https://query1.finance.yahoo.com/"

        fun create(): MarketQuoteApi {
            val client = OkHttpClient.Builder()
                .addInterceptor { chain ->
                    val req = chain.request().newBuilder()
                        .header("User-Agent", "Mozilla/5.0 (Android) PipLuxe/2.0")
                        .header("Accept", "application/json")
                        .build()
                    chain.proceed(req)
                }
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(12, TimeUnit.SECONDS)
                .build()

            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create())
                .build()
                .create(MarketQuoteApi::class.java)
        }
    }
}
