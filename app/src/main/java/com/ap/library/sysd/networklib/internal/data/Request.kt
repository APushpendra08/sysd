package com.ap.library.sysd.networklib.internal.data

data class Request(
    val url: String,
    val headers: Map<String, String>? = null,
    val tag: String? = null,
    val priority: Priority = Priority.NORMAL,
    val retryPolicy: RetryPolicy = RetryPolicy()
)

enum class Priority {
    LOW,
    NORMAL,
    HIGH,
    IMMEDIATE,
}
