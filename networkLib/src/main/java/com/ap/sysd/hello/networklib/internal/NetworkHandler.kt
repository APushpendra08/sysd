package com.ap.sysd.hello.networklib.internal

import com.ap.sysd.hello.networklib.data.NetworkConfig
import com.ap.sysd.hello.networklib.data.Request
import com.ap.sysd.hello.networklib.data.Response
import java.net.HttpURLConnection
import java.net.URL

internal object NetworkHandler {

    val TAG = "NetworkHandler"

    fun handleNewRequest(
        request: Request,
        networkConfig: NetworkConfig = NetworkConfig(),
    ): Response {

        var statusCode: Int? = null
        var urlConnection: HttpURLConnection? = null
        var response: Response? = null

        try {
            val url = URL(request.url)
            urlConnection = url.openConnection() as HttpURLConnection

            urlConnection.connectTimeout = networkConfig.connectTimeout
            urlConnection.readTimeout = networkConfig.readTimeout
            request.headers?.forEach { (k, v) -> urlConnection.setRequestProperty(k, v) }
            statusCode = urlConnection.responseCode
            val stream =
                if (statusCode in 200..399) urlConnection.getInputStream()
                else urlConnection.errorStream
            val responseBytes = stream?.use { it.readBytes() } ?: ByteArray(0)
            val cachedBytes = responseBytes.inputStream()
            val responseHeaders = urlConnection.headerFields
                .filter { it != null && !it.key.isNullOrBlank()}
                .mapKeys { it.key!!.lowercase() }
                .mapValues { it.value.joinToString("," ) }

            response =
                Response(
                    responseCode = statusCode,
                    isError = statusCode !in 200..399,
                    stream = cachedBytes.readBytes(),
                    request = request,
                    headers = responseHeaders
                )
        } catch (e: Exception) {
            response =
                Response(
                    responseCode = statusCode,
                    isError = true,
                    errorMessage = e.message.toString(),
                    stream = null,
                    request = request,
                    exception = e
                )
        } finally {
            urlConnection?.disconnect()
        }

        return response
    }
}