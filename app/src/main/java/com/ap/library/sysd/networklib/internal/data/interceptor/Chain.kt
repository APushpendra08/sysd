package com.ap.library.sysd.networklib.internal.data.interceptor

import com.ap.library.sysd.networklib.internal.data.Request
import com.ap.library.sysd.networklib.internal.data.Response

interface Chain {
    val request: Request

    fun proceed(request: Request) : Response
}