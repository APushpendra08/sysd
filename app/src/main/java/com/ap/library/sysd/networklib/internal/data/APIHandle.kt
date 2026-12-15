package com.ap.library.sysd.networklib.internal.data

import java.net.URL
import java.util.concurrent.atomic.AtomicInteger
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

    internal var attempt = AtomicInteger(0)

    @Volatile private var successCallback: ((Response) -> Unit)? = onSuccess
    @Volatile private var failureCallback: ((Response) -> Unit)? = onFailure

    @Volatile
    var isCancelled = false
        private set

    internal val host : String = runCatching {  URL(request.url).host}.getOrDefault("")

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
