package com.ap.sysd.hello.networklib.internal

import com.ap.sysd.hello.networklib.data.Request
import com.ap.sysd.hello.networklib.data.Response
import com.ap.sysd.hello.networklib.data.interceptor.Interceptor
import java.net.URL
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.atomic.AtomicInteger
import java.util.concurrent.atomic.AtomicLong

class APIHandle(
    val request: Request,
    onSuccess: (Response) -> Unit,
    onFailure: (Response) -> Unit
) {

    companion object {
        private val nextId = AtomicLong(0)
    }

    private val interceptors = CopyOnWriteArrayList<Interceptor>()

    internal val id: Long = nextId.incrementAndGet()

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

    fun addInterceptor(interceptor: Interceptor) {
        interceptors.add(interceptor)
    }

    internal fun trigger(request: Request) : Response {
        val result = ChainImpl(interceptors.toList(), request = request).proceed(request)
        return result
    }
}