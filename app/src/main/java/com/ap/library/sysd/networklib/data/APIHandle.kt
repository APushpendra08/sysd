package com.ap.library.sysd.networklib.data

import java.util.concurrent.atomic.AtomicLong

class APIHandle(
    val request: Request,
    val onSuccess: (Response) -> Unit,
    val onFailure: (Response) -> Unit
) {

    companion object {

        private val nextId = AtomicLong(0)
    }

    val id: Long = nextId.incrementAndGet()
}