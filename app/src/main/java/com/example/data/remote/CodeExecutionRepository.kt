package com.example.data.remote

import com.example.model.CompilerProvider
import com.example.model.CompilerSettings
import com.example.model.ExecutionState
import com.example.model.LanguageSpec
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.TimeUnit

class CodeExecutionRepository {

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
        )
        .build()

    private val wandboxService: WandboxService = Retrofit.Builder()
        .baseUrl("https://wandbox.org/")
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(WandboxService::class.java)

    @Volatile
    private var cachedWandboxCompilers: List<WandboxCompilerInfo>? = null

    suspend fun executeCode(
        language: LanguageSpec,
        code: String,
        stdin: String,
        settings: CompilerSettings
    ): ExecutionState = withContext(Dispatchers.IO) {
        if (code.isBlank()) {
            return@withContext ExecutionState.Error("Editor is empty. Write some ${language.displayName} code first.")
        }

        if (language.isOfflineWeb) {
            return@withContext ExecutionState.Success(
                stdout = "HTML/CSS/JS rendered offline in the embedded WebView.",
                stderr = "",
                compileOutput = "",
                exitCode = 0,
                durationMs = 0L,
                providerName = "Offline WebView"
            )
        }

        val startTime = System.currentTimeMillis()
        try {
            when (settings.provider) {
                CompilerProvider.WANDBOX -> runWandbox(language, code, stdin, startTime)
                CompilerProvider.JUDGE0 -> runJudge0(language, code, stdin, settings, startTime)
                CompilerProvider.PISTON -> runPiston(language, code, stdin, settings, startTime)
            }
        } catch (e: SocketTimeoutException) {
            ExecutionState.Error(
                message = "Execution timed out (25s limit).",
                details = e.localizedMessage ?: "The remote compiler took too long to respond.",
                isTimeout = true
            )
        } catch (e: UnknownHostException) {
            ExecutionState.Error(
                message = "No internet connection.",
                details = "Online compilation for ${language.displayName} requires network access. HTML/CSS/JS runs 100% offline."
            )
        } catch (e: HttpException) {
            val errorBody = runCatching { e.response()?.errorBody()?.string() }.getOrNull().orEmpty()
            val hint = when (e.code()) {
                401, 403 -> "Authentication required or rate limit reached for ${settings.provider.displayName}. Switch provider in Settings or configure an API key."
                429 -> "Rate limit exceeded on remote compiler. Wait a moment and retry."
                else -> "Remote compiler returned HTTP ${e.code()}."
            }
            ExecutionState.Error(
                message = hint,
                details = errorBody.take(500)
            )
        } catch (e: IOException) {
            ExecutionState.Error(
                message = "Network error while contacting ${settings.provider.displayName}.",
                details = e.localizedMessage ?: "Check your connection or endpoint URL in Settings."
            )
        } catch (e: Exception) {
            ExecutionState.Error(
                message = "Unexpected execution error.",
                details = e.localizedMessage ?: e::class.java.simpleName
            )
        }
    }

    private suspend fun runWandbox(
        language: LanguageSpec,
        code: String,
        stdin: String,
        startTime: Long
    ): ExecutionState {
        val compilerName = resolveWandboxCompiler(language)
        val response = wandboxService.compile(
            WandboxCompileRequest(
                compiler = compilerName,
                code = code,
                options = language.wandboxOptions,
                stdin = stdin
            )
        )
        val elapsed = System.currentTimeMillis() - startTime
        val exitCode = response.status?.toIntOrNull() ?: if (response.compilerError.isNullOrBlank() && response.programError.isNullOrBlank()) 0 else 1
        val compileOut = listOfNotNull(
            response.compilerOutput?.takeIf { it.isNotBlank() },
            response.compilerError?.takeIf { it.isNotBlank() }
        ).joinToString("\n")

        return ExecutionState.Success(
            stdout = response.programOutput.orEmpty(),
            stderr = response.programError.orEmpty(),
            compileOutput = compileOut,
            exitCode = exitCode,
            durationMs = elapsed,
            providerName = "Wandbox ($compilerName)"
        )
    }

    private suspend fun resolveWandboxCompiler(language: LanguageSpec): String {
        val list = cachedWandboxCompilers ?: runCatching {
            wandboxService.listCompilers().also { cachedWandboxCompilers = it }
        }.getOrNull()

        if (list.isNullOrEmpty()) return language.wandboxDefaultCompiler

        val byPrefix = list.filter { it.name.startsWith(language.wandboxCompilerPrefix, ignoreCase = true) }
        val nonHead = byPrefix.firstOrNull { !it.name.endsWith("-head", ignoreCase = true) }
        if (nonHead != null) return nonHead.name
        if (byPrefix.isNotEmpty()) return byPrefix.first().name

        val byLang = list.firstOrNull { it.language.equals(language.displayName, ignoreCase = true) }
        return byLang?.name ?: language.wandboxDefaultCompiler
    }

    private suspend fun runJudge0(
        language: LanguageSpec,
        code: String,
        stdin: String,
        settings: CompilerSettings,
        startTime: Long
    ): ExecutionState {
        val baseUrl = settings.judge0BaseUrl.let { if (it.endsWith("/")) it else "$it/" }
        val service = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(Judge0Service::class.java)

        val headers = buildMap {
            if (settings.judge0ApiKey.isNotBlank()) {
                put("X-RapidAPI-Key", settings.judge0ApiKey)
                put("X-Auth-Token", settings.judge0ApiKey)
            }
        }
        val response = service.submitAndWait(
            headers = headers,
            request = Judge0SubmissionRequest(
                sourceCode = code,
                languageId = language.judge0LanguageId,
                stdin = stdin.ifEmpty { null }
            )
        )
        val elapsed = System.currentTimeMillis() - startTime
        val statusId = response.status?.id ?: 3
        val exitCode = if (statusId == 3) 0 else 1
        val stderr = listOfNotNull(
            response.stderr?.takeIf { it.isNotBlank() },
            response.message?.takeIf { it.isNotBlank() }
        ).joinToString("\n")

        return ExecutionState.Success(
            stdout = response.stdout.orEmpty(),
            stderr = stderr,
            compileOutput = response.compileOutput.orEmpty(),
            exitCode = exitCode,
            durationMs = elapsed,
            providerName = "Judge0 (${response.status?.description ?: "Done"})"
        )
    }

    private suspend fun runPiston(
        language: LanguageSpec,
        code: String,
        stdin: String,
        settings: CompilerSettings,
        startTime: Long
    ): ExecutionState {
        val baseUrl = settings.pistonBaseUrl.let { if (it.endsWith("/")) it else "$it/" }
        val service = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(PistonService::class.java)

        val fileName = when (language) {
            LanguageSpec.JAVA -> "Main.java"
            else -> "main${language.fileExtension}"
        }
        val response = service.execute(
            PistonExecuteRequest(
                language = language.pistonLanguage,
                version = language.pistonVersion,
                files = listOf(PistonFile(name = fileName, content = code)),
                stdin = stdin
            )
        )
        val elapsed = System.currentTimeMillis() - startTime
        val compileOut = listOfNotNull(
            response.compile?.stdout?.takeIf { it.isNotBlank() },
            response.compile?.stderr?.takeIf { it.isNotBlank() }
        ).joinToString("\n")
        val exitCode = response.run?.code ?: response.compile?.code ?: 0
        return ExecutionState.Success(
            stdout = response.run?.stdout.orEmpty(),
            stderr = response.run?.stderr.orEmpty(),
            compileOutput = compileOut,
            exitCode = exitCode,
            durationMs = elapsed,
            providerName = "Piston (${response.version ?: language.pistonVersion})"
        )
    }
}
