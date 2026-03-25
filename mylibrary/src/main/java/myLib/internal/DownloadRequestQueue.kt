package com.library.internal


//This class is a manager that keeps track of all download requests.
//It stores every download using its downloadId so we can pause, resume, or cancel downloads later.
//
//Think of it as a download list controller.
class DownloadRequestQueue(private val dispatcher: DownloadDispatcher) {

    private val idRequestMap: HashMap<Int, DownloadRequest> = hashMapOf()
    //Map to Store Requests
    //This is a map (dictionary).
    // it stores downloadId  →  DownloadRequest

    //Example:
    //1001 → video.mp4 request
    //1002 → song.mp3 request
    //1003 → pdf.pdf request

    fun enqueue(request: DownloadRequest): Int { // Start Download
        idRequestMap[request.downloadId] = request //Store the request in the map.
        return dispatcher.enqueue(request) //return dispatcher.enqueue(request)
    }

    fun pause(id: Int) {
        idRequestMap[id]?.let {
            dispatcher.cancel(it) //Cancelling coroutine pauses the download.
        }
    }

    fun resume(id: Int) {
        idRequestMap[id]?.let {
            dispatcher.enqueue(it) //Since the file already has some bytes downloaded, the Range header resumes download.
        }
    }

    fun cancel(id: Int) {
        idRequestMap[id]?.let {
            dispatcher.cancel(it)
        }
        idRequestMap.remove(id)
    }

    fun cancel(tag: String) {
        val requestsWithTag = idRequestMap.values.filter {
            it.tag == tag
        }
        for (req in requestsWithTag) {
            cancel(req.downloadId)
        }
    }

    fun cancelAll() {
        idRequestMap.clear()
        dispatcher.cancelAll()
    }

}