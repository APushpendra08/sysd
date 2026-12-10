package com.ap.library.sysd.networklib

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.ap.library.sysd.networklib.data.APIHandle
import com.ap.library.sysd.networklib.data.Response
import java.util.LinkedList
import java.util.Queue
import java.util.concurrent.BlockingQueue
import java.util.concurrent.ConcurrentHashMap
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

    private val activeRequests = ConcurrentHashMap<Long, APIHandle>()

    fun enqueueDirect(apiRequest: APIHandle) {
        try {
            activeRequests[apiRequest.id] = apiRequest
            singleRequestExecutor.execute {
                try {
                    processRequest(apiRequest)
                } catch (t: Throwable) {
                    // API Failure
                    activeRequests.remove(apiRequest.id)
                    Log.e(TAG, "Request Crashed", t)
                    mainHandler.post {
                        apiRequest.deliver(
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
            // Queue Addition failure
            Log.e(TAG, "Queue Full - ${apiRequest.request.url}", e)
            activeRequests.remove(apiRequest.id)
            mainHandler.post {
                apiRequest.deliver(
                    Response(
                        isError = true,
                        errorMessage = "Queue Full",
                        request = apiRequest.request
                    )
                )
            }
        }
    }

    fun cancelRequestWithId(id: Long) {
        val apiHandle = activeRequests[id]
        apiHandle?.cancel()
    }

    fun cancelRequestByTag(tag: String) {
        activeRequests.values.filter { it.request.tag == tag }.forEach { it.cancel() }
    }

    private fun processRequest(apiHandle: APIHandle) {

        if(apiHandle.isCancelled){
            Log.d(TAG, "Request cancelled - ${apiHandle.request.url} on ${Thread.currentThread().name} | TAG - ${apiHandle.request.tag} | ID - ${apiHandle.id}")
            activeRequests.remove(apiHandle.id)
            return
        }

        val resultantResponse = NetworkHandler.handleNewRequest(apiHandle.request)

        if(apiHandle.isCancelled) {
            Log.d(TAG, "Request cancelled - ${apiHandle.request.url} on ${Thread.currentThread().name} | TAG - ${apiHandle.request.tag} | ID - ${apiHandle.id}")
            activeRequests.remove(apiHandle.id)
            return
        }

        mainHandler.post {
            if (resultantResponse.isError) {
                Log.e(TAG, "Request failed - ${resultantResponse.request.url} on ${Thread.currentThread().name} | TAG - ${resultantResponse.request.tag} | ID - ${apiHandle.id}")
                apiHandle.deliver(resultantResponse)
            } else {
                Log.d(TAG, "Request succeeded - ${resultantResponse.request.url} on ${Thread.currentThread().name} | TAG - ${resultantResponse.request.tag} | ID - ${apiHandle.id}")
                apiHandle.deliver(resultantResponse)
            }
            activeRequests.remove(apiHandle.id)
        }

    }
    fun finish(apiHandle: APIHandle){
        Log.d(TAG, "Removing request - ${apiHandle.request.url} on ${Thread.currentThread().name} | TAG - ${apiHandle.request.tag} | ID - ${apiHandle.id}")
        activeRequests.remove(apiHandle.id)
    }

    fun endLoop() {
        singleRequestExecutor.shutdown()
    }
 }