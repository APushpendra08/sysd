package com.ap.library.sysd.networklib.data

data class Request(
    val url: String,
    val headers: Map<String, String>?,
    val tag: String? = null
)