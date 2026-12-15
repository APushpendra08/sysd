package com.ap.library.sysd.networklib.internal.data

import com.ap.library.sysd.networklib.internal.DEFAULT_CONNECT_TIMEOUT
import com.ap.library.sysd.networklib.internal.DEFAULT_READ_TIMEOUT

data class NetworkConfig(
    val connectTimeout: Int = DEFAULT_CONNECT_TIMEOUT,
    val readTimeout: Int = DEFAULT_READ_TIMEOUT,
)
