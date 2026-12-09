package com.ap.library.sysd.networklib

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.ap.library.sysd.networklib.data.APIHandle
import com.ap.library.sysd.networklib.data.Response
import java.util.LinkedList
import java.util.Queue
import java.util.concurrent.BlockingQueue
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.RejectedExecutionException

class RequestQueue {

    val TAG = "RequestQueue"


    private constructor()

    private val mainHandler = Handler(Looper.getMainLooper())

    companion object {

        @Volatile
        private lateinit var INSTANCE: RequestQueue

        fun getInstance() : RequestQueue {
            if (!::INSTANCE.isInitialized) {
                synchronized(RequestQueue::class.java) {
                    if (!::INSTANCE.isInitialized) { INSTANCE = RequestQueue() }
                    return INSTANCE
                }
            }
            return INSTANCE
        }
    }

    private val pendingQueueLimit = PENDING_QUEUE_MAX_SIZE
    private val processingQueueLimit = PROCESSING_QUEUE_MAX_SIZE

    private val pendingQueue: BlockingQueue<APIHandle> = LinkedBlockingQueue<APIHandle>(PENDING_QUEUE_MAX_SIZE)
    private val processingQueue: Queue<APIHandle> = LinkedList<APIHandle>()

    private val singleRequestExecutor = Executors.newSingleThreadExecutor()
    private val parallelRequestExecutor = Executors.newFixedThreadPool(3)

//    @Deprecated("Use enqueueDirect()")
//    fun enqueue(apiRequest: APIHandle) {
//        pendingQueue.offer(apiRequest)
//    }

    fun enqueueDirect(apiRequest: APIHandle) {
        try {
            singleRequestExecutor.execute {
                try {
                    processRequest(apiRequest)
                } catch (t: Throwable) {
                    Log.e(TAG, "Request Crashed", t)
                    mainHandler.post {
                        apiRequest.onFailure(
                            Response(
                                isError = true,
                                errorMessage = t.message.toString(),
                                request = apiRequest.request
                            )
                        )
                    }
                }
            }
        } catch (e: RejectedExecutionException) {
            Log.e(TAG, "Queue Full - ${apiRequest.request.url}", e)
            mainHandler.post {
                apiRequest.onFailure(
                    Response(
                        isError = true,
                        errorMessage = "Queue Full",
                        request = apiRequest.request
                    )
                )
            }
        }
    }

//    fun startLoop() {
//        Thread {
//            while (pendingQueue.size >= 0) {
//                if (pendingQueue.size > 0) {
//                    val currentAPIRequest = pendingQueue.poll()
//                    singleRequestExecutor.execute {
//                        processRequest(currentAPIRequest)
//                    }
//                }
//            }
//        }.start()
//    }

    private fun processRequest(apiHandle: APIHandle) {
        val resultantResponse = NetworkHandler.handleNewRequest(apiHandle.request)

        mainHandler.post {
            if (resultantResponse.isError) {
                Log.e(TAG, "Request failed - ${resultantResponse.request.url} on ${Thread.currentThread().name} | TAG - ${resultantResponse.request.tag} | ID - ${apiHandle.id}")
                apiHandle.onFailure(resultantResponse)
            } else {
                Log.d(TAG, "Request succeeded - ${resultantResponse.request.url} on ${Thread.currentThread().name} | TAG - ${resultantResponse.request.tag} | ID - ${apiHandle.id}")
                apiHandle.onSuccess(resultantResponse)
            }
        }
    }

    fun endLoop() {
        singleRequestExecutor.shutdown()
    }
 }