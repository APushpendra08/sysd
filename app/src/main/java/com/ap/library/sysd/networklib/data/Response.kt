package com.ap.library.sysd.networklib.data

import java.io.InputStream

data class Response(
    val responseCode: String? = null,
    val stream: ByteArray? = null,
    val isError: Boolean = false,
    val errorMessage: String? = null
)