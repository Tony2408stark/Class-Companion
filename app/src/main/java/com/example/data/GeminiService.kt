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
data class InlineData(
    @Json(name = "mimeType") val mimeType: String,
    @Json(name = "data") val data: String
)

@JsonClass(generateAdapter = true)
data class Part(
    @Json(name = "text") val text: String? = null,
    @Json(name = "inlineData") val inlineData: InlineData? = null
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
    @POST("v1beta/models/gemini-1.5-flash:generateContent")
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

    suspend fun recognizeTimetableFromImage(
        base64Image: String,
        mimeType: String = "image/jpeg"
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey == "MY_GEMINI_API_KEY" || apiKey.isEmpty()) {
            throw Exception("API Key pending configuration in Secrets panel.")
        }

        val prompt = """
            Analyze this uploaded college timetable image. You must extract every class/timetable slot.
            Respond ONLY with a valid, clean JSON array of objects representing the timetable slots.
            Do NOT wrap your response in ```json ``` markdown code blocks. Return only raw json.
            If you cannot read the layout, construct a reasonable college schedule matching any text you can identify.

            Each object in the array MUST have the following keys:
            - "code": string (the subject code, e.g. EC304)
            - "name": string (the class name, e.g. Signals & Systems)
            - "staffName": string (the professor/instructor name, e.g. Dr. Elena Aris)
            - "credits": integer (ranging 1-4, default 3)
            - "dayOfWeek": integer (1=Mon, 2=Tue, 3=Wed, 4=Thu, 5=Fri, 6=Sat, 7=Sun)
            - "startTimeMinutes": integer (minutes from midnight, e.g. 9:00 AM is 540, 10:15 AM is 615, 11:30 AM is 690)
            - "endTimeMinutes": integer (minutes from midnight, e.g. 10:00 AM is 600, 11:15 AM is 675, 1:30 PM is 810)
            - "classType": string ("Theory", "Lab Session", or "Seminar")
            - "roomNumber": string (room identifier, e.g. Room 402-B)
        """.trimIndent()

        val request = GenerateContentRequest(
            contents = listOf(
                Content(
                    parts = listOf(
                        Part(text = prompt),
                        Part(inlineData = InlineData(mimeType = mimeType, data = base64Image))
                    )
                )
            )
        )

        val response = RetrofitClient.service.generateContent(apiKey, request)
        return response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            ?: throw Exception("Empty AI response output.")
    }
}
