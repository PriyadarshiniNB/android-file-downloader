package com.library.httpclient



import com.library.Constants
import com.library.internal.DownloadRequest
import java.net.HttpURLConnection
import java.net.URL
import java.util.*

class DefaultHttpClient : HttpClient {

    override fun connect(req: DownloadRequest): HttpURLConnection {

        val range = String.format(
            Locale.ENGLISH,
            "bytes=%d-",
            req.downloadedBytes
        )

        //This creates a Range header.
        //Example:
        //If already downloaded 500 bytes, then: Range: bytes=500-
        //Meaning:
        //"Server, send file starting from byte 500"
        //Why this is needed?
        //For resume download.

        //Example:

        //File size = 1000 bytes
        //Downloaded = 500 bytes
        //Resume from = 500

        //Without range header → download restarts from 0.

        val connection = URL(req.url).openConnection() as HttpURLConnection
        /*
        Example URL: https://example.com/video.mp4
        This creates connection:
        Client  --->  Server
         */

        connection.apply {

            readTimeout = req.readTimeOut
            connectTimeout = req.connectTimeOut

            setRequestProperty(Constants.RANGE, range)
            //Equivalent HTTP request:
            //GET /video.mp4 HTTP/1.1
            //Range: bytes=500-

            requestMethod = "GET"

            //This tells server: We want to GET the file

            doInput = true
            //We want to read data from server
        }

        /*
        connectTimeout
        Maximum time to connect to server
        Example:
        connectTimeout = 10 seconds
        If server doesn't respond → connection fails.

        readTimeout
        Maximum time to wait for data
        Example:
        readTimeout = 20 seconds
        If server stops sending data → timeout.
         */

        connection.connect()
        //This actually starts the network connection.

        return connection
    }
}