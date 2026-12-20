package com.imran.tvos.data.repository

import com.imran.tvos.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.CookieJar
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Antara muka penyedia AI supaya penyedia boleh ditukar kemudian
 * tanpa mengubah lapisan UI IMRAN AI.
 *
 * Tiada API Key disimpan dalam kod aplikasi Android.
 * Semua permintaan dihantar melalui pelayan proksi HTTPS yang sah.
 */
interface AiProvider {
    val displayName: String
    suspend fun sendMessage(
        message: String,
        history: List<Pair<String, String>>
    ): Result<String>
}

class ProxyBackendAiProvider(
    private val endpointUrl: String = BuildConfig.IMRAN_AI_BASE_URL
) : AiProvider {

    override val displayName: String = "Proksi Pelayan IMRAN AI"

    private val client = OkHttpClient.Builder()
        .cookieJar(CookieJar.NO_COOKIES)
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    override suspend fun sendMessage(
        message: String,
        history: List<Pair<String, String>>
    ): Result<String> = withContext(Dispatchers.IO) {
        if (endpointUrl.isBlank()) {
            return@withContext Result.failure(
                IllegalStateException(
                    "Alamat pelayan IMRAN AI belum ditetapkan dalam local.properties (IMRAN_AI_BASE_URL)."
                )
            )
        }

        try {
            val historyArray = JSONArray().apply {
                history.takeLast(8).forEach { (role, text) ->
                    put(
                        JSONObject()
                            .put("role", role)
                            .put("text", text)
                    )
                }
            }

            val payload = JSONObject()
                .put("message", message)
                .put("history", historyArray)
                .toString()

            val request = Request.Builder()
                .url(endpointUrl)
                .post(payload.toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                val bodyStr = response.body?.string().orEmpty()
                if (!response.isSuccessful) {
                    val serverError = runCatching {
                        JSONObject(bodyStr).optString("error")
                    }.getOrNull().orEmpty()
                    return@withContext Result.failure(
                        RuntimeException(
                            serverError.ifBlank { "Ralat pelayan AI (HTTP ${response.code})." }
                        )
                    )
                }

                val reply = JSONObject(bodyStr).optString("reply").trim()
                if (reply.isBlank()) {
                    return@withContext Result.failure(
                        RuntimeException("Pelayan AI tidak memulangkan jawapan teks.")
                    )
                }
                Result.success(reply)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
