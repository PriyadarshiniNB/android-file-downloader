package com.library.httpclient

import com.library.internal.DownloadRequest
import java.net.HttpURLConnection

interface HttpClient {

    fun connect(req: DownloadRequest) : HttpURLConnection

}