package com.ap.library.sysd.networklib.data

import com.ap.library.sysd.networklib.DEFAULT_CONNECT_TIMEOUT
import com.ap.library.sysd.networklib.DEFAULT_READ_TIMEOUT

data class NetworkConfig(
    val connectTimeout: Int = DEFAULT_CONNECT_TIMEOUT,
    val readTimeout: Int = DEFAULT_READ_TIMEOUT,
)
