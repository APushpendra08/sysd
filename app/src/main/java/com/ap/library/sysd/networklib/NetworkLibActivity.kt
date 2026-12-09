package com.ap.library.sysd.networklib

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.ap.library.sysd.networklib.data.APIHandle
import com.ap.library.sysd.networklib.data.Request
import com.ap.library.sysd.networklib.data.Response
import com.ap.library.sysd.networklib.ui.theme.SysdTheme

class NetworkLibActivity : ComponentActivity() {

    val urls = mutableListOf<String>("https://www.example.com/", "https://jsonviewer.stack.hu/", "https://png2jpg.com/", "https://www.apple.com/")
    val requestQueue by lazy {  RequestQueue.getInstance() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SysdTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MyButton(
                        onclick = {performNetworkCall()},
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }

//        val requestQueue = RequestQueue.getInstance()
//        requestQueue.startLoop()
//        performNetworkCall()

    }

    fun performNetworkCall(){
        while (urls.size > 0){
            val url = urls.get(0)
            urls.remove(url)

            val request = Request(
                url,
                headers = null
            )

            val responsed = Response()

            val apiRequest = APIHandle(
                request = request,
                response = responsed,
                onSuccess = { response ->
                    Log.d("NetworkLibActivity Success", response.stream?.decodeToString() ?: "")
                },
                onFailure = { response ->
                    Log.e("NetworkLibActivity Failure", response.errorMessage ?: "")
                }
            )

            requestQueue.enqueueDirect(apiRequest)
        }
    }
}

@Composable
fun MyButton(modifier: Modifier, onclick: () -> Unit) {
    Button(onClick = onclick, modifier = modifier) {
        Text("Press me for network call")
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    SysdTheme {
        Greeting("Android")
    }
}