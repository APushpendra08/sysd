package com.ap.sysd.hello.networklib.data.interceptor

import com.ap.sysd.hello.networklib.data.Response

interface Interceptor {
    fun intercept(chain: Chain): Response
}