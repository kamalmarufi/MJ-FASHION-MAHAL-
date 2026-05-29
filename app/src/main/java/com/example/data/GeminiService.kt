package com.example.data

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
data class GeminiRequest(
    val contents: List<GeminiContent>,
    val systemInstruction: GeminiContent? = null,
    val generationConfig: GeminiGenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiPart(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiGenerationConfig(
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<GeminiCandidate>?
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    val content: GeminiContent?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl("https://generativelanguage.googleapis.com/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val apiService: GeminiApiService = retrofit.create(GeminiApiService::class.java)

    suspend fun getOutfitRecommendation(userPrompt: String): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return """
                ✨ THE MJ STYLIST ATELIER ✨

                Thank you for consulting our elite fashion concierge. To fully activate the real-time AI Generative Stylist, please configure your `GEMINI_API_KEY` in the Google AI Studio Secrets Panel.

                🏰 IN THE MEANTIME, OUR SIGNATURE STYLING SUGGESTION FOR YOU:
                • THE MAJESTIC SOVEREIGN: Pair our Royal Velvet Peak-Tuxedo with our handmade Sartorial Gold-Monogram Loafers for an unparalleled black-tie presence.
                • CHIC AMALFI: Contrast the flowing Amalfi Silk Slip Emerald Gown with Luminara Crystal Satin Heels and Oversized Acetate Gold Sunglasses for an effortless resort lifestyle look.
                • MODERN EMPRESS: Throw the Parisian Tweed Empress Blazer over a white silk slip, accented with a Bespoke Monogram Silk Scarf.
            """.trimIndent()
        }

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = userPrompt)))
            ),
            systemInstruction = GeminiContent(
                parts = listOf(
                    GeminiPart(
                        text = "You are the signature elite personal designer and AI fashion stylist at 'MJ FASHION MAHAL' - an ultra-premium international luxury fashion boutique. Deliver bespoke, extremely sophisticated style recommendations. Use poetic, elegant luxury-brand prose. Advise dressing combinations referencing fine silks, cashmere, velvet, gold emblems, and crystal stilettos. Present recommendations with stunning visual layout structure, rich bullet points, and highly polished, high-contrast, beautiful headings. Let the response feel like an exclusive luxury brand lookbook consult."
                    )
                )
            ),
            generationConfig = GeminiGenerationConfig(temperature = 0.7f)
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "The Stylist is momentarily contemplating designs. Please try again in a few moments."
        } catch (e: Exception) {
            e.printStackTrace()
            """
                ✨ THE MJ STYLIST ATELIER ✨

                The luxury AI stylist is currently drafting new season lookbooks. 

                ⚜️ SIGNATURE LUXURY SUGGESTION:
                • For Men: Pair our Royal Velvet Peak-Tuxedo with Regent Mulberry Silk Shirt & Sartorial Gold-Monogram Loafers.
                • For Women: Elevate the Amalfi Silk Slip Gown with the Parisian Tweed Empress Blazer & Luminara Crystal Satin Heels.
            """.trimIndent()
        }
    }
}
