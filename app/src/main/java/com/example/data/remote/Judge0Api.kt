package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.Body
import retrofit2.http.HeaderMap
import retrofit2.http.POST
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class Judge0SubmissionRequest(
    @Json(name = "source_code") val sourceCode: String,
    @Json(name = "language_id") val languageId: Int,
    val stdin: String? = null
)

@JsonClass(generateAdapter = true)
data class Judge0Status(
    val id: Int = 0,
    val description: String = ""
)

@JsonClass(generateAdapter = true)
data class Judge0SubmissionResponse(
    val stdout: String? = null,
    val stderr: String? = null,
    @Json(name = "compile_output") val compileOutput: String? = null,
    val message: String? = null,
    val time: String? = null,
    val status: Judge0Status? = null
)

interface Judge0Service {
    @POST("submissions")
    suspend fun submitAndWait(
        @Query("base64_encoded") base64Encoded: Boolean = false,
        @Query("wait") wait: Boolean = true,
        @HeaderMap headers: Map<String, String> = emptyMap(),
        @Body request: Judge0SubmissionRequest
    ): Judge0SubmissionResponse
}
