package com.ap.library.sysd.networklib

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ap.library.sysd.networklib.composables.MyButton
import com.ap.library.sysd.networklib.data.APIHandle
import com.ap.library.sysd.networklib.data.Request
import com.ap.library.sysd.networklib.data.Response
import com.ap.library.sysd.networklib.ui.theme.SysdTheme

class NetworkLibActivity : ComponentActivity() {

    val urls = mutableListOf<String>("https://www.example.com/", "https://jsonviewer.stack.hu/", "https://png2jpg.com/", "https://www.apple.com/", "https://httpbin.org/delay/8")
    val requestQueue by lazy {  RequestQueue.getInstance() }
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
                            modifier = Modifier
                        )
                        Text(
                            text = text
                        )
                    }
                }
            }
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        requestQueue.cancelRequestByTag("NetworkLibActivity")
    }

    fun performNetworkCall(){
        val urlsC = urls.toMutableList()
        while (urlsC.size > 0){
            val url = urlsC.get(0)
            urlsC.remove(url)

            val request = Request(
                url = url,
                tag = "NetworkLibActivity"
            )

            val apiRequest = APIHandle(
                request = request,
                onSuccess = { response ->
                    Log.d("NetworkLibActivity Success", response.stream?.decodeToString() ?: "")
                    text.value += "Success"
                },
                onFailure = { response ->
                    Log.e("NetworkLibActivity Failure", response.errorMessage ?: "")
                    text.value += "Failure"
                }
            )

            requestQueue.enqueueDirect(apiRequest)
        }
    }
}