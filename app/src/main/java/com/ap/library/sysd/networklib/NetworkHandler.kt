package com.ap.library.sysd.networklib

import android.util.Log
import com.ap.library.sysd.networklib.data.APIHandle
import com.ap.library.sysd.networklib.data.Response
import java.net.HttpURLConnection
import java.net.URL

internal object NetworkHandler {

    val TAG = "NetworkHandler"

    fun handleNewRequest(apiRequest: APIHandle) : APIHandle {

        val url = URL(apiRequest.request.url)
        Log.d(TAG, "Handling ${url}")
        val urlConnection: HttpURLConnection = url.openConnection() as HttpURLConnection
        var updatedResponse: APIHandle = apiRequest

        try {
            val status = urlConnection.responseCode
            val stream = if(status in 200..399) urlConnection.getInputStream() else urlConnection.errorStream
            val responseBytes = stream.use { it.readBytes() } ?: ByteArray(0)
            val cachedBytes = responseBytes.inputStream()

            updatedResponse = apiRequest.copy(
                response = Response(
                    responseCode = status.toString(),
                    isError = !(status in 200..399),
                    stream = cachedBytes.readBytes()
                )
            )

        } catch (e: Exception) {
            Log.e(TAG, e.message.toString())
            updatedResponse = apiRequest.copy(
                response = Response(
                    responseCode = urlConnection.responseCode.toString(),
                    isError = true,
                    errorMessage = e.message.toString(),
                    stream = null
                )
            )
        } finally {
            urlConnection.disconnect()
        }

        return updatedResponse
    }

}