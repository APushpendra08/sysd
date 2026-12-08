package com.ap.library.sysd.networklib

import com.ap.library.sysd.networklib.data.APIHandle
import org.jetbrains.annotations.Blocking
import java.util.LinkedList
import java.util.Queue
import java.util.concurrent.BlockingQueue
import java.util.concurrent.Executors
import java.util.concurrent.LinkedBlockingQueue

class RequestQueue {


    private constructor()

    companion object {

        private lateinit var INSTANCE: RequestQueue

        fun getInstance() : RequestQueue {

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

    private val pendingQueueLimit = PENDING_QUEUE_MAX_SIZE
    private val processingQueueLimit = PROCESSING_QUEUE_MAX_SIZE

    private val pendingQueue: BlockingQueue<APIHandle> = LinkedBlockingQueue<APIHandle>(PENDING_QUEUE_MAX_SIZE)
    private val processingQueue: Queue<APIHandle> = LinkedList<APIHandle>()

    private val singleRequestExecutor = Executors.newSingleThreadExecutor()
    private val parallelRequestExecutor = Executors.newFixedThreadPool(3)

    fun enqueue(apiRequest: APIHandle) {
        pendingQueue.offer(apiRequest)
    }

    fun startLoop() {
        Thread {
            while (pendingQueue.size >= 0) {
                if (pendingQueue.size > 0) {
                    val currentAPIRequest = pendingQueue.poll()
                    singleRequestExecutor.execute {
                        val resultantAPI = NetworkHandler.handleNewRequest(currentAPIRequest)

                        if (resultantAPI.response.isError) {
                            resultantAPI.onFailure(resultantAPI.response)
                        } else {
                            resultantAPI.onSuccess(resultantAPI.response)
                        }
                    }
                }
            }
        }.start()
    }

    fun endLoop() {
        singleRequestExecutor.shutdown()
    }
 }