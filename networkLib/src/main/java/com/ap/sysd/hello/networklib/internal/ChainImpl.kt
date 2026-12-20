package com.ap.sysd.hello.networklib.internal

import com.ap.sysd.hello.networklib.data.Request
import com.ap.sysd.hello.networklib.data.Response
import com.ap.sysd.hello.networklib.data.interceptor.Chain
import com.ap.sysd.hello.networklib.data.interceptor.Interceptor

internal class ChainImpl(
    private val interceptors: List<Interceptor>,
    private val index: Int = 0,
    override val request: Request
) : Chain {

    override fun proceed(request: Request) : Response {
//        this.request = request
        lateinit var res: Response
//        index

        if(index < interceptors.size) {
            val nextInteceptor = interceptors.get(index)
            res = nextInteceptor.intercept(ChainImpl(interceptors, index + 1, request))
        } else {
            res = CallServerInterceptor().intercept(ChainImpl(interceptors, index + 1, request))
        }
        return res
    }

}