package com.library.internal

import com.library.httpclient.HttpClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

//Think of DownloadDispatcher as the manager of downloads.
//It starts downloads, sends progress updates to UI, and can cancel downloads.
//I’ll explain line by line in very simple words.
class DownloadDispatcher(private val httpClient: HttpClient) {

    //This class needs an HttpClient.
    //Why?
    //Because downloads need internet connection to get files.

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)// This creates a coroutine scope to run downloads.

    fun enqueue(req: DownloadRequest): Int { // Start download
        val job = scope.launch {
            execute(req)
        }
        req.job = job
        //Why save it?
        //So we can cancel the download later.
        //Example:
        //request.job.cancel()

        return req.downloadId
        //Return download ID
        //Used for pause resume cancel track progress

    }

    private suspend fun execute(request: DownloadRequest) { // This function runs the actual download.
        DownloadTask(request, httpClient).run(
            onStart = {
                executeOnMainThread { request.onStart() }
            },
            onProgress = {  progress, speed, timeLeft ->
                executeOnMainThread {
                    request.onProgress(progress, speed, timeLeft)
                }
            },
            onPause = {
                executeOnMainThread { request.onPause() }
            },
            onCompleted = {
                executeOnMainThread { request.onCompleted() }
            },
            onError = {
                executeOnMainThread { request.onError(it) }
            }
        )
    }

    private fun executeOnMainThread(block: () -> Unit) {
        scope.launch {
            block()
        }
    }

    fun cancel(req: DownloadRequest) { // This cancels a specific download.
        req.job.cancel()
    }

    fun cancelAll() {
        scope.cancel() // Stops all downloads.
    }

}

//enqueue(request)
//        ↓
//create coroutine
//        ↓
//execute(request)
//        ↓
//DownloadTask starts
//        ↓
//DownloadTask sends events
//        ↓
//Dispatcher sends events to Main thread
//        ↓
//UI updates progress