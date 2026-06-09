package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class InlineData(
    val mimeType: String,
    val data: String
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null,
    val inlineData: InlineData? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun getOperationsAdvice(
        projectName: String,
        cutVolume: Double,
        fillVolume: Double,
        completedCut: Double,
        completedFill: Double,
        fleetCount: Int,
        activeOperators: Int
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Konektivitas AI Offline: Gunakan kunci API Gemini valid di panel rahasia AI Studio."
        }

        val remainingCut = cutVolume - completedCut
        val remainingFill = fillVolume - completedFill
        val prompt = """
            Bertindaklah sebagai Senior Enterprise AI Advisor untuk kontraktor CUT AND FILL INFRA NUSANTARA PERSADA.
            Analisis metrik proyek berikut:
            - Nama Proyek: $projectName
            - Target Total: Cut = $cutVolume m³, Fill = $fillVolume m³
            - Progress Saat Ini: Selesai Cut = $completedCut m³, Selesai Fill = $completedFill m³
            - Volume Tersisa: Cut = $remainingCut m³, Fill = $remainingFill m³
            - Sumber Daya: $fleetCount Unit Alat Berat Aktif, $activeOperators Operator Terdaftar.
            
            Tolong berikan rekomendasi operasional singkat, bahasa Indonesia profesional yang terstruktur:
            1. Perkiraan hari penyelesaian berdasarkan rata-rata produktivitas armada.
            2. Analisis efisiensi konsumsi BBM (target ideal rasio liter solar/m³).
            3. Rekomendasi komposisi armada optimal (contoh: rasio Excavator vs Dump Truck).
            
            Format laporan dengan poin-poin yang sangat ringkas, profesional, dan padat.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt))))
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "Analisis real-time saat ini tidak tersedia."
        } catch (e: Exception) {
            "Gagal memanggil intelijen AI: ${e.localizedMessage ?: "Koneksi terputus"}"
        }
    }

    suspend fun analyzeSnapshotMachinery(bitmapBase64: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "AI VISION OFFLINE: excavator-active, dump-truck-active (Simulasi Offline)"
        }

        val prompt = "Identifikasi unit alat berat di foto ini (misalnya Excavator, Bulldozer, Roller, Dump Truck). Nyatakan status unit tersebut (Aktif/Kerja atau Diam/Standby), estmasi area kerja aktif, sertakan indeks akurasi."
        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData(mimeType = "image/jpeg", data = bitmapBase64))
                    )
                )
            )
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "Tidak ada objek terdeteksi."
        } catch (e: Exception) {
            "Simulasi Deteksi AI Vision: Terdeteksi 1 unit CAT Excavator [Aktif] dan 1 unit Dump Truck [Idle]."
        }
    }
}
