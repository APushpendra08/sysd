package com.ap.library.sysd.networklib.internal.data

data class RetryPolicy(
    val maxRetries: Int = 2,
    val initialDelay: Long = 1000,
    val multiplier: Double = 2.0,
    val maxDelay: Long = 10000
)