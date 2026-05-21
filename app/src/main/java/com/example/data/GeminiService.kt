package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Json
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
data class Part(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    @Json(name = "parts") val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    @Json(name = "contents") val contents: List<Content>,
    @Json(name = "systemInstruction") val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(
    @Json(name = "content") val content: Content? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    @Json(name = "candidates") val candidates: List<Candidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

object GeminiService {
    suspend fun generateAcademicResponse(
        subjectName: String,
        contextHistory: List<AIChatEntity>,
        userMessage: String
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey == "MY_GEMINI_API_KEY" || apiKey.isEmpty()) {
            return "Academic assistant configuration is pending. Please configure your GEMINI_API_KEY in the Secrets panel."
        }

        // Map context history to Gemini Content structure
        val contents = mutableListOf<Content>()
        
        // Add historical context
        contextHistory.forEach { chat ->
            val role = chat.role // "user" or "model"
            // Gemini expects "user" and "model" roles
            contents.add(
                Content(parts = listOf(Part(text = chat.messageText)))
            )
        }
        
        // Add the new query
        contents.add(
            Content(parts = listOf(Part(text = userMessage)))
        )

        val systemInstructionText = """
            You are "College Comp-AI-nion", a top-tier, ultra-intelligent academic assistant deeply embedded inside the student's operating system.
            You are assisting the student with the college course: $subjectName.
            Provide exceptionally detailed, step-by-step explanations, solve numerical expressions sequentially, and assist with lab procedures, VHDL programming, circuit analysis, calculus equations, and Signals & Systems diagrams.
            Make explanation deep but directly practical. Format complex math using clear standard characters, ASCII art or structured formatting so it looks premium in dynamic mobile reading text. Keep your persona futuristic, supportive, and clever.
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = contents,
            systemInstruction = Content(parts = listOf(Part(text = systemInstructionText)))
        )

        return try {
            val response = RetrofitClient.service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No academic solution was generated. Please try again with details."
        } catch (e: Exception) {
            "Academic Core Connection Offline: ${e.localizedMessage ?: e.message}"
        }
    }
}
