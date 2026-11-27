package com.precioluz.app.data.api

import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private val PRECIOS_URLS = listOf(
    "https://precioluz.hugoperezvigo.es/api/precios",
)

@Singleton
class PrecioLuzJsonApi @Inject constructor(
    private val client: OkHttpClient,
    private val json: Json,
) {
    suspend fun fetch(): PrecioLuzJsonResponse {
        var lastError: Exception? = null
        for (url in PRECIOS_URLS) {
            try {
                return fetchFrom(url)
            } catch (e: Exception) {
                lastError = e
            }
        }
        throw lastError ?: Exception("Sin URLs configuradas")
    }

    private suspend fun fetchFrom(url: String): PrecioLuzJsonResponse {
        val request = Request.Builder().url(url).build()
        val call = client.newCall(request)
        return suspendCancellableCoroutine { cont ->
            cont.invokeOnCancellation { call.cancel() }
            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (cont.isActive) cont.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    try {
                        response.use { res ->
                            val body = res.body?.string() ?: throw IOException("Respuesta vacía")
                            if (!res.isSuccessful) throw IOException("HTTP ${res.code}")
                            val parsed = json.decodeFromString<PrecioLuzJsonResponse>(body)
                            if (cont.isActive) cont.resume(parsed)
                        }
                    } catch (e: Exception) {
                        if (cont.isActive) cont.resumeWithException(e)
                    }
                }
            })
        }
    }
}
