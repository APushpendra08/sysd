package com.ap.library.sysd.networklib

import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.key
import com.ap.library.sysd.networklib.data.APIHandle
import com.ap.library.sysd.networklib.data.Request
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

    private val waitingQueue =
        PriorityQueue<APIHandle>(
            compareByDescending<APIHandle> { it.request.priority }.thenBy { it.id },
        )
    private val processingQueue = mutableListOf<APIHandle>()
    private val lock = Any()

    private val parallelRequestExecutor = Executors.newFixedThreadPool(PROCESSING_QUEUE_MAX_SIZE)

    // For Unified request to same endpoints.
    private val inFlight = HashMap<String, MutableList<APIHandle>>()

    fun enqueue(apiHandle: APIHandle) {
        val key = keyOf(apiHandle.request)
        val isLeader = synchronized(lock) {
            val group = inFlight[key]
            if(group != null) {
                group.add(apiHandle)
                false
            }
            else {
                inFlight[key] = mutableListOf<APIHandle>(apiHandle)
                waitingQueue.add(apiHandle)
                true
            }
        }
        if(isLeader) {
            Log.d(TAG, "Request enqueued - ${apiHandle.request.url} on ${Thread.currentThread().name} | TAG - ${apiHandle.request.tag} | ID - ${apiHandle.id}")
            promote()
        }
        else {
            Log.d(TAG, "Request enqueued in flight - ${apiHandle.request.url} on ${Thread.currentThread().name} | TAG - ${apiHandle.request.tag} | ID - ${apiHandle.id}")
        }

    }

    private fun promote() {
        val toStart = mutableListOf<APIHandle>()

        synchronized(lock) {
            while (processingQueue.size < PROCESSING_QUEUE_MAX_SIZE && waitingQueue.isNotEmpty()) {
                val nextHandle = waitingQueue.poll()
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
                val group = synchronized(lock) {inFlight.remove(keyOf(apiRequest.request))} ?: listOf(apiRequest)
                val failure = Response(
                    isError = true,
                    errorMessage = t.message.toString(),
                    request = apiRequest.request,
                )
                mainHandler.post {
                    group.forEach { it.deliver(failure.copy(request = it.request)) }
                }
                finish(apiRequest)

            }
        }
    }

    private fun removeGroupIfCancelled(leader: APIHandle): Boolean = synchronized(lock) {
        val key = keyOf(leader.request)
        val group = inFlight[key]
        if (group == null || group.all { it.isCancelled }) { inFlight.remove(key); true } else false
    }

    fun cancelRequestByTag(tag: String) {

        val toCancelGroupMembers = synchronized(lock) {
            inFlight.values.flatten().filter { it.request.tag == tag }
        }

        toCancelGroupMembers.forEach { it.cancel() }

        val toCancel =
            synchronized(lock) {
                val fromWaitingWithGroup = waitingQueue.filter { leader -> isGroupCancelled(leader) }
                waitingQueue.removeAll(fromWaitingWithGroup)
                fromWaitingWithGroup.forEach { inFlight.remove(keyOf(it.request)) }
                fromWaitingWithGroup.forEach {
                    Log.d(
                        TAG,
                        "Request cancelled and removed - ${it.request.url} on ${Thread.currentThread().name} | TAG - ${it.request.tag} | ID - ${it.id}",
                    )
                }
                val fromProcessing = processingQueue.filter { it.request.tag == tag }
                fromWaitingWithGroup + fromProcessing
            }

        toCancel.forEach {
            it.cancel()
        }
    }

    fun isGroupCancelled(apiHandle: APIHandle) = synchronized(lock) {
        inFlight[keyOf(apiHandle.request)]?.all { it.isCancelled } ?: false
    }

    private fun processRequest(apiHandle: APIHandle) {

        if (removeGroupIfCancelled(apiHandle)) {
            Log.d(
                TAG,
                "Request cancelled before processing | ${apiHandle.request.url} on ${Thread.currentThread().name} | TAG - ${apiHandle.request.tag} | ID - ${apiHandle.id}",
            )
            finish(apiHandle)
            return
        }

        val resultantResponse = NetworkHandler.handleNewRequest(apiHandle.request)

        if (removeGroupIfCancelled(apiHandle)) {
            Log.d(
                TAG,
                "Request cancelled after response received | ${apiHandle.request.url} on ${Thread.currentThread().name} | TAG - ${apiHandle.request.tag} | ID - ${apiHandle.id}",
            )
            finish(apiHandle)
            return
        }

        mainHandler.post {
            val group = synchronized(lock) { inFlight.remove(keyOf(apiHandle.request)) ?: listOf<APIHandle>(apiHandle) }
            group.forEach {
                if (resultantResponse.isError) {
                    Log.e(
                        TAG,
                        "Request failed - ${resultantResponse.request.url} on ${Thread.currentThread().name} | TAG - ${resultantResponse.request.tag} | ID - ${it.id}",
                    )
                } else {
                    Log.d(
                        TAG,
                        "Request succeeded - ${resultantResponse.request.url} on ${Thread.currentThread().name} | TAG - ${resultantResponse.request.tag} | ID - ${it.id}",
                    )
                }
                it.deliver(resultantResponse.copy(request = it.request))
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

    private fun keyOf(r: Request) = "${r.url}|${r.headers?.toSortedMap()}"
}
