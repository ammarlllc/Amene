package com.example.model

sealed class ExecutionState {
    data object Idle : ExecutionState()
    data class Running(val providerName: String) : ExecutionState()
    data class Success(
        val stdout: String,
        val stderr: String,
        val compileOutput: String,
        val exitCode: Int,
        val durationMs: Long,
        val providerName: String
    ) : ExecutionState()

    data class Error(
        val message: String,
        val details: String = "",
        val isTimeout: Boolean = false
    ) : ExecutionState()
}

enum class CompilerProvider(val id: String, val displayName: String, val description: String) {
    WANDBOX(
        id = "wandbox",
        displayName = "Wandbox Public API",
        description = "Free online execution for Python, Go, C++, Java & JS (no API key required)."
    ),
    JUDGE0(
        id = "judge0",
        displayName = "Judge0 CE / RapidAPI",
        description = "Standard Judge0 endpoint (configure custom URL and optional RapidAPI key)."
    ),
    PISTON(
        id = "piston",
        displayName = "Piston Engine",
        description = "Self-hosted or mirror Piston v2 /execute endpoint."
    );

    companion object {
        fun fromId(id: String): CompilerProvider =
            entries.firstOrNull { it.id == id } ?: WANDBOX
    }
}

data class CompilerSettings(
    val provider: CompilerProvider = CompilerProvider.WANDBOX,
    val judge0BaseUrl: String = "https://ce.judge0.com/",
    val judge0ApiKey: String = "",
    val pistonBaseUrl: String = "https://emkc.org/api/v2/piston/",
    val darkThemeEnabled: Boolean = true,
    val pdfNightModeDefault: Boolean = true
)
