package com.ap.library.sysd.networklib

import android.util.Log
import com.ap.library.sysd.networklib.data.APIHandle
import com.ap.library.sysd.networklib.data.NetworkConfig
import com.ap.library.sysd.networklib.data.Response
import java.net.HttpURLConnection
import java.net.URL

internal object NetworkHandler {

    val TAG = "NetworkHandler"

    fun handleNewRequest(apiRequest: APIHandle, networkConfig: NetworkConfig = NetworkConfig()) : APIHandle {

        var updatedResponse: APIHandle = apiRequest
        var statusCode : Int? = null
        var urlConnection: HttpURLConnection? = null

        try {
            val url = URL(apiRequest.request.url)
            Log.d(TAG, "Handling ${url} in ${Thread.currentThread().name}")
            urlConnection = url.openConnection() as HttpURLConnection

            urlConnection.connectTimeout = networkConfig.connectTimeout
            urlConnection.readTimeout = networkConfig.readTimeout

            statusCode = urlConnection.responseCode
            val stream = if(statusCode in 200..399) urlConnection.getInputStream() else urlConnection.errorStream
            val responseBytes = stream?.use { it.readBytes() } ?: ByteArray(0)
            val cachedBytes = responseBytes.inputStream()

            updatedResponse = apiRequest.copy(
                response = Response(
                    responseCode = statusCode,
                    isError = statusCode !in 200..399,
                    stream = cachedBytes.readBytes()
                )
            )

        } catch (e: Exception) {
            Log.e(TAG, "Error in handling request", e)
            updatedResponse = apiRequest.copy(
                response = Response(
                    responseCode =  statusCode,
                    isError = true,
                    errorMessage = e.message.toString(),
                    stream = null
                )
            )
        } finally {
            urlConnection?.disconnect()
        }

        return updatedResponse
    }

}