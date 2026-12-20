package com.ap.sysd.hello.networklib.internal

import com.ap.sysd.hello.networklib.data.Response
import com.ap.sysd.hello.networklib.data.interceptor.Chain
import com.ap.sysd.hello.networklib.data.interceptor.Interceptor

internal class CallServerInterceptor : Interceptor {
    override fun intercept(chain: Chain): Response {
        val request = chain.request
        val resultantResponse = NetworkHandler.handleNewRequest(request)
        return resultantResponse
    }
}