package com.imran.tvos.data.repository

import com.imran.tvos.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Antara muka penyedia AI modular untuk IMRAN SMART TV.
 * Apabila tiada pelayan proksi dikonfigurasikan, aplikasi terus disambungkan ke
 * aplikasi AI pilihan pengguna atau Apl Pembantu Digital Android TV tanpa ralat.
 */
interface AiProvider {
    val providerName: String
    suspend fun sendMessage(
        message: String,
        history: List<Pair<String, String>>
    ): Result<String>
}

class ProxyBackendAiProvider(
    private val endpointUrl: String = BuildConfig.IMRAN_AI_BASE_URL
) : AiProvider {

    override val providerName: String = "Apl Pembantu Digital / Aplikasi AI Pilihan"

    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    fun hasConfiguredServer(): Boolean = endpointUrl.isNotBlank()

    override suspend fun sendMessage(
        message: String,
        history: List<Pair<String, String>>
    ): Result<String> = withContext(Dispatchers.IO) {
        val base = endpointUrl.trim().trimEnd('/')
        if (base.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException("Sambungan terus ke Apl Pembantu Digital / aplikasi AI pilihan sedang digunakan.")
            )
        }

        runCatching {
            val payload = JSONObject().apply {
                put("message", message)
                put("history", JSONArray().apply {
                    history.takeLast(8).forEach { (role, text) ->
                        put(JSONObject().apply {
                            put("role", role)
                            put("text", text)
                        })
                    }
                })
            }

            val request = Request.Builder()
                .url("$base/api/ai/chat")
                .post(payload.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val raw = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    error("Ralat pelayan (${response.code}).")
                }
                val json = JSONObject(raw)
                json.optString("reply").ifBlank { error("Tiada jawapan diterima.") }
            }
        }
    }
}
