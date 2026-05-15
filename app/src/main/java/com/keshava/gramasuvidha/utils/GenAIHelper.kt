package com.keshava.gramasuvidha.utils

import com.google.ai.client.generativeai.GenerativeModel
import com.keshava.gramasuvidha.BuildConfig
import com.keshava.gramasuvidha.domain.model.Project
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object GenAIHelper {

    private fun getModel(modelName: String) = GenerativeModel(
        modelName = modelName,
        apiKey = BuildConfig.GEMINI_API_KEY.trim()
    )

    private val modelsToTry = listOf("gemini-2.5-flash", "gemini-2.0-flash", "gemini-flash-latest", "gemini-pro-latest")

    suspend fun generateProjectSummary(project: Project, language: String): String {
        if (BuildConfig.GEMINI_API_KEY.isBlank() || BuildConfig.GEMINI_API_KEY == "YOUR_GEMINI_API_KEY") {
            return if (language == "kn") "ಸಹಾಯ: ಜಿಮಿಣಿ ಎಪಿಐ ಕೀ (API Key) ಕಾನ್ಫಿಗರ್ ಮಾಡಲಾಗಿಲ್ಲ." else "Instruction: Gemini API key is not configured yet."
        }
        
        val prompt = "Summarize this rural infrastructure project in 2-3 simple sentences. " +
                "Project: ${if (language == "kn") project.nameKn else project.name}, " +
                "Progress: ${project.progressPercent}%, " +
                "Status: ${project.status.name}, Budget: ${project.budget}. " +
                "Keep it citizen-friendly. Respond in ${if (language == "kn") "Kannada" else "English"}."

        return tryModels(prompt, language)
    }

    suspend fun generateComplaintText(title: String, description: String, language: String): String {
        if (BuildConfig.GEMINI_API_KEY.isBlank() || BuildConfig.GEMINI_API_KEY == "YOUR_GEMINI_API_KEY") {
            return if (language == "kn") "ಸಹಾಯ: ಜಿಮಿಣಿ ಎಪಿಐ ಕೀ (API Key) ಕಾನ್ಫಿಗರ್ ಮಾಡಲಾಗಿಲ್ಲ." else "Instruction: Gemini API key is not configured yet."
        }

        val prompt = "Format this citizen complaint professionally for a Gram Panchayat officer. " +
                "Title: $title, Description: $description. " +
                "Write in formal ${if (language == "kn") "Kannada" else "English"}."

        return tryModels(prompt, language)
    }

    private suspend fun tryModels(prompt: String, language: String): String {
        var lastError: Throwable? = null
        for (modelName in modelsToTry) {
            try {
                val response = withContext(Dispatchers.IO) {
                    getModel(modelName).generateContent(prompt)
                }
                return response.text ?: "Empty response from AI."
            } catch (e: Throwable) {
                lastError = e
                if (e.message?.contains("404") == true || e.message?.contains("not found") == true) {
                    continue // Try next model
                } else {
                    break // Fatal error
                }
            }
        }
        val errorMsg = lastError?.localizedMessage ?: "Unknown AI error"
        return if (language == "kn") "AI ದೋಷ: $errorMsg" else "AI Error: $errorMsg"
    }
}
