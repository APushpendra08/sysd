package com.ap.library.sysd.networklib.ui.composables

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun MyButton(modifier: Modifier, onclick: () -> Unit) {
    Button(onClick = onclick, modifier = modifier) {
        Text("Press me for network call")
    }
}
