package com.ap.library.sysd.networklib

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.ap.library.sysd.networklib.ui.composables.MyButton
import com.ap.library.sysd.networklib.internal.data.APIHandle
import com.ap.library.sysd.networklib.internal.data.Priority
import com.ap.library.sysd.networklib.internal.data.Request
import com.ap.library.sysd.networklib.internal.RequestQueue
import com.ap.library.sysd.networklib.ui.theme.SysdTheme

class NetworkLibActivity : ComponentActivity() {

    val urls =
        mutableListOf<String>(
            "https://www.example.com/",
            "https://jsonviewer.stack.hu/",
            "https://png2jpg.com/",
            "https://www.apple.com/",
//            "https://httpbin.or/delay/8",
            "https://httpbun.com/delay/8",
            "badmash"
        )
    val requestQueue by lazy { RequestQueue.getInstance() }
    var text = mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SysdTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val text by rememberSaveable { text }

                    Column(modifier = Modifier.padding(innerPadding)) {
                        MyButton(
                            onclick = { performNetworkCall() },
                            modifier = Modifier,
                        )
                        Text(text = text)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        requestQueue.cancelRequestByTag("NetworkLibActivity")
    }

    fun performNetworkCall() {
        val urlsC = urls.toMutableList()
        while (urlsC.size > 0) {
            val url = urlsC.get(0)
            urlsC.remove(url)

            val request =
                Request(
                    url = url,
                    tag = "NetworkLibActivity",
                    priority = if (url.contains("httpbin")) Priority.HIGH else Priority.NORMAL,
                )

            val apiRequest =
                APIHandle(
                    request = request,
                    onSuccess = { response ->
//                        Log.d("NetworkLibActivity Success", response.stream?.decodeToString() ?: "")
                        Log.d("NetworkLibActivity Success", "")
                        text.value += "Success"
                    },
                    onFailure = { response ->
                        Log.e("NetworkLibActivity Failure", response.errorMessage ?: "")
                        text.value += "Failure"
                    },
                )

            requestQueue.enqueue(apiRequest)
        }
    }
}
