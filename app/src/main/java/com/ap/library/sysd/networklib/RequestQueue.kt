package com.ap.library.sysd.networklib

import android.os.Handler
import android.os.Looper
import android.util.Log
import com.ap.library.sysd.networklib.data.APIHandle
import com.ap.library.sysd.networklib.data.Response
import java.util.PriorityQueue
import java.util.concurrent.Executors

class RequestQueue {

    val TAG = "RequestQueue"

    private constructor()

    private val mainHandler = Handler(Looper.getMainLooper())

    companion object {

        @Volatile private lateinit var INSTANCE: RequestQueue

        fun getInstance(): RequestQueue {
            if (!::INSTANCE.isInitialized) {
                synchronized(RequestQueue::class.java) {
                    if (!::INSTANCE.isInitialized) {
                        INSTANCE = RequestQueue()
                    }
                    return INSTANCE
                }
            }
            return INSTANCE
        }
    }
    val priorityOrder = compareByDescending<APIHandle> { it.request.priority }.thenBy { it.id }

    private val waitingQueue =
        PriorityQueue<APIHandle>(
            priorityOrder
        )
    private val processingQueue = mutableListOf<APIHandle>()
    private val lock = Any()

    private val parallelRequestExecutor = Executors.newFixedThreadPool(PROCESSING_QUEUE_MAX_SIZE)

    fun enqueue(apiHandle: APIHandle) {
        synchronized(lock) {
            waitingQueue.add(apiHandle)
        }
        promote()
    }

    private fun promote() {
        val toStart = mutableListOf<APIHandle>()

        synchronized(lock) {

            for(nextHandle in waitingQueue.sortedWith(priorityOrder)) {
                if(processingQueue.size >= PROCESSING_QUEUE_MAX_SIZE) break;
                val currentHostRunningCount = processingQueue.count { it.host == nextHandle.host}
                if(currentHostRunningCount >= MAX_REQUESTS_PER_HOST) continue;

                waitingQueue.remove(nextHandle)
                processingQueue.add(nextHandle)
                toStart.add(nextHandle)
            }
        }

        toStart.forEach { handle -> runRequestAsync(apiRequest = handle) }
    }

    private fun runRequestAsync(apiRequest: APIHandle) {
        parallelRequestExecutor.execute {
            try {
                processRequest(apiRequest)
            } catch (t: Throwable) {
                // API Failure
                Log.e(TAG, "Request Crashed", t)
                finish(apiRequest)
                mainHandler.post {
                    apiRequest.deliver(
                        Response(
                            isError = true,
                            errorMessage = t.message.toString(),
                            request = apiRequest.request,
                        ),
                    )
                }
            }
        }
    }

    fun cancelRequestByTag(tag: String) {
        val toCancel =
            synchronized(lock) {
                val fromWaiting = waitingQueue.filter { it.request.tag == tag }
                waitingQueue.removeAll(fromWaiting)
                fromWaiting.forEach {
                    Log.d(
                        TAG,
                        "Request cancelled and removed - ${it.request.url} on ${Thread.currentThread().name} | TAG - ${it.request.tag} | ID - ${it.id}",
                    )
                }
                val fromProcessing = processingQueue.filter { it.request.tag == tag }
                fromWaiting + fromProcessing
            }

        toCancel.forEach {
            it.cancel()
        }
    }

    private fun processRequest(apiHandle: APIHandle) {

        if (apiHandle.isCancelled) {
            Log.d(
                TAG,
                "Request cancelled before processing | ${apiHandle.request.url} on ${Thread.currentThread().name} | TAG - ${apiHandle.request.tag} | ID - ${apiHandle.id}",
            )
            finish(apiHandle)
            return
        }

        val resultantResponse = NetworkHandler.handleNewRequest(apiHandle.request)

        if (apiHandle.isCancelled) {
            Log.d(
                TAG,
                "Request cancelled after response received | ${apiHandle.request.url} on ${Thread.currentThread().name} | TAG - ${apiHandle.request.tag} | ID - ${apiHandle.id}",
            )
            finish(apiHandle)
            return
        }

        mainHandler.post {
            if (resultantResponse.isError) {
                Log.e(
                    TAG,
                    "Request failed - ${resultantResponse.request.url} on ${Thread.currentThread().name} | TAG - ${resultantResponse.request.tag} | ID - ${apiHandle.id}",
                )
                apiHandle.deliver(resultantResponse)
            } else {
                Log.d(
                    TAG,
                    "Request succeeded - ${resultantResponse.request.url} on ${Thread.currentThread().name} | TAG - ${resultantResponse.request.tag} | ID - ${apiHandle.id}",
                )
                apiHandle.deliver(resultantResponse)
            }
            finish(apiHandle)
        }
    }

    private fun finish(apiHandle: APIHandle) {
        Log.d(
            TAG,
            "Removing request from Map/Processing Queue - ${apiHandle.request.url} on ${Thread.currentThread().name} | TAG - ${apiHandle.request.tag} | ID - ${apiHandle.id}",
        )
        synchronized(lock) {
            processingQueue.remove(apiHandle)
        }
        promote()
    }
}
