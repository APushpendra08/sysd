package com.ap.library.sysd.networklib.data

data class Response(
    val responseCode: Int? = null,
    val stream: ByteArray? = null,
    val isError: Boolean = false,
    val errorMessage: String? = null,
    val request: Request,
    val exception: Exception? = null
)
