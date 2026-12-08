package com.ap.library.sysd.networklib.data

data class APIHandle(
    val request: Request,
    val response: Response,
    val onSuccess: (Response) -> Unit,
    val onFailure: (Response) -> Unit
)