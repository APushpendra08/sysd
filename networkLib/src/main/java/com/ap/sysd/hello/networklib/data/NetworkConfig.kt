package com.ap.sysd.hello.networklib.data

import com.ap.sysd.hello.networklib.DEFAULT_CONNECT_TIMEOUT
import com.ap.sysd.hello.networklib.DEFAULT_READ_TIMEOUT

internal data class NetworkConfig(
    val connectTimeout: Int = DEFAULT_CONNECT_TIMEOUT,
    val readTimeout: Int = DEFAULT_READ_TIMEOUT,
)
