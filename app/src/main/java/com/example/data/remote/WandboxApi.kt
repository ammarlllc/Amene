package com.example.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@JsonClass(generateAdapter = true)
data class WandboxCompilerInfo(
    val name: String,
    val language: String = "",
    val version: String = ""
)

@JsonClass(generateAdapter = true)
data class WandboxCompileRequest(
    val compiler: String,
    val code: String,
    val options: String = "",
    val stdin: String = ""
)

@JsonClass(generateAdapter = true)
data class WandboxCompileResponse(
    val status: String? = null,
    val signal: String? = null,
    @Json(name = "compiler_output") val compilerOutput: String? = null,
    @Json(name = "compiler_error") val compilerError: String? = null,
    @Json(name = "program_output") val programOutput: String? = null,
    @Json(name = "program_error") val programError: String? = null
)

interface WandboxService {
    @GET("api/list.json")
    suspend fun listCompilers(): List<WandboxCompilerInfo>

    @POST("api/compile.json")
    suspend fun compile(@Body request: WandboxCompileRequest): WandboxCompileResponse
}
