package com.ap.sysd.hello.networklib.data.interceptor

import com.ap.sysd.hello.networklib.data.Request
import com.ap.sysd.hello.networklib.data.Response

interface Chain {
    val request: Request

    fun proceed(request: Request) : Response
}