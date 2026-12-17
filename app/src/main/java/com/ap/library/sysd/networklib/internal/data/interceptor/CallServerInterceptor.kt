package com.ap.library.sysd.networklib.internal.data.interceptor

import com.ap.library.sysd.networklib.internal.NetworkHandler
import com.ap.library.sysd.networklib.internal.data.Response

class CallServerInterceptor : Interceptor {
    override fun intercept(chain: Chain): Response {
        val request = chain.request
        val resultantResponse = NetworkHandler.handleNewRequest(request)
        return resultantResponse
    }
}