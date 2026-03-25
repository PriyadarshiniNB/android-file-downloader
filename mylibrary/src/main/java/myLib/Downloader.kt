package com.library

import com.library.internal.DownloadDispatcher
import com.library.internal.DownloadRequest
import com.library.internal.DownloadRequestQueue

//This class Downloader is the main class of your download library.
//The app (UI or developer) will only interact with this class to start, pause, resume, or cancel downloads.
//
//Think of it as the entry point of the library.
//
//Flow of your library now:

//App/UI
//   ↓
//Downloader
//   ↓
//DownloadRequestQueue
//   ↓
//DownloadDispatcher
//   ↓
//DownloadTask
//   ↓
//HttpClient
//   ↓
//Server → File downloaded

class Downloader private constructor(private val config: DownloaderConfig) {

    companion object {
        fun create(config: DownloaderConfig = DownloaderConfig()): Downloader {
            return Downloader(config)
        }
    }

    //This is a factory method.
    //
    //Example usage:
    //
    //val downloader = Downloader.create()
    //
    //Or with custom configuration:
    //
    //val downloader = Downloader.create(
    //    DownloaderConfig(readTimeOut = 30000)
    //)
    //
    //So this function creates the Downloader object.

    private val reqQueue = DownloadRequestQueue(DownloadDispatcher(config.httpClient))

    fun newReqBuilder(url: String, dirPath: String, fileName: String): DownloadRequest.Builder {
        return DownloadRequest.Builder(url, dirPath, fileName).readTimeout(config.readTimeOut)
            .connectTimeout(config.connectTimeOut)
    }
    //This function helps create a DownloadRequest easily.

    fun enqueue(     //These functions tell the app what is happening during download.
        req: DownloadRequest,
        onStart: () -> Unit = {},
        onProgress: (value: Int, speed : Double , timeLeft : Double) -> Unit ,
        onPause: () -> Unit = {},
        onCompleted: () -> Unit = {},
        onError: (error: String) -> Unit = { _ -> }
    ): Int {

        req.onStart = onStart
        req.onProgress = onProgress
        req.onPause = onPause
        req.onCompleted = onCompleted
        req.onError = onError
        return reqQueue.enqueue(req)
    }

    fun pause(id: Int) {
        reqQueue.pause(id)
    }

    fun resume(id: Int) {
        reqQueue.resume(id)
    }

    fun cancel(id: Int) {
        reqQueue.cancel(id)
    }

    fun cancel(tag: String) {
        reqQueue.cancel(tag)
    }

    fun cancelAll() {
        reqQueue.cancelAll()
    }

}