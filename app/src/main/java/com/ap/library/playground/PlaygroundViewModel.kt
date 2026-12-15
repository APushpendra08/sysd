package com.ap.library.playground

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel

class PlaygroundViewModel : ViewModel() {

    val TAG = "PlaygroundViewModel"
    val contextMap = mutableMapOf<String, Any>()

    init {
        Log.d(TAG, "Init Started")
    }

    fun putLContext(context: Context) {
        contextMap["context${Math.random()}"] = context
    }
}