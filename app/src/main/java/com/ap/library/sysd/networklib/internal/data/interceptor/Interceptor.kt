package com.ap.library.sysd.networklib.internal.data.interceptor

import com.ap.library.sysd.networklib.internal.data.Response

interface Interceptor {
    fun intercept(chain: Chain): Response
}