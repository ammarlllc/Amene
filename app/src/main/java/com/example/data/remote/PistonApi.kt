package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.Body
import retrofit2.http.POST

@JsonClass(generateAdapter = true)
data class PistonFile(
    val name: String? = null,
    val content: String
)

@JsonClass(generateAdapter = true)
data class PistonExecuteRequest(
    val language: String,
    val version: String,
    val files: List<PistonFile>,
    val stdin: String = ""
)

@JsonClass(generateAdapter = true)
data class PistonStageOutput(
    val stdout: String? = null,
    val stderr: String? = null,
    val code: Int? = null,
    val signal: String? = null,
    val output: String? = null
)

@JsonClass(generateAdapter = true)
data class PistonExecuteResponse(
    val language: String? = null,
    val version: String? = null,
    val compile: PistonStageOutput? = null,
    val run: PistonStageOutput? = null
)

interface PistonService {
    @POST("execute")
    suspend fun execute(@Body request: PistonExecuteRequest): PistonExecuteResponse
}
