package com.ap.library.sysd.networklib.data

import java.util.concurrent.atomic.AtomicLong

class APIHandle(
    val request: Request,
    onSuccess: (Response) -> Unit,
    onFailure: (Response) -> Unit,
) {

    companion object {
        private val nextId = AtomicLong(0)
    }

    val id: Long = nextId.incrementAndGet()

    @Volatile private var successCallback: ((Response) -> Unit)? = onSuccess
    @Volatile private var failureCallback: ((Response) -> Unit)? = onFailure

    @Volatile
    var isCancelled = false
        private set

    val host : String = runCatching {  java.net.URL(request.url).host}.getOrDefault("")

    fun cancel() {
        isCancelled = true
        successCallback = null
        failureCallback = null
    }

    internal fun deliver(response: Response) {
        if (isCancelled) return
        if (response.isError) failureCallback?.invoke(response)
        else successCallback?.invoke(response)
    }
}
