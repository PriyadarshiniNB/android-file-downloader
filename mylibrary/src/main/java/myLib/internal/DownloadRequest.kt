package com.library.internal

import com.library.utils.getUniqueId
import kotlinx.coroutines.Job


//This class represents all the information needed to download a file.
//Think of DownloadRequest as a “download order form” that contains details like URL, file name, folder, timeouts, etc.

class DownloadRequest private constructor(
    internal val url: String, //file download link
    internal val tag: String?, //optional label for download
    internal val dirPath: String, //folder where file will be saved
    internal val downloadId: Int, //unique ID for download
    internal val fileName: String, //name of saved file
    internal val readTimeOut: Int, //time to wait for data
    internal val connectTimeOut: Int, //time to wait for connection
) {
    //private constructor means: You cannot create this class directly like: DownloadRequest(...)
    //Instead, you must create it using the Builder class.
    //Why?
    //Because Builder makes object creation easy and readable.

    internal var totalBytes: Long = 0
    internal var downloadedBytes: Long = 0
    internal lateinit var job: Job    // This stores the coroutine job for the download. for cancel the download
    internal lateinit var onStart: () -> Unit
    internal lateinit var onProgress: (value: Int, speed : Double , timeLeft : Double) -> Unit
    internal lateinit var onPause: () -> Unit
    internal lateinit var onCompleted: () -> Unit
    internal lateinit var onError: (error: String) -> Unit

    //These track download progress.

    data class Builder(                 //This helps create DownloadRequest objects easily.
        private val url: String, //mandatory
        private val dirPath: String, //mandatory
        private val fileName: String //mandatory
    ) {

        private var tag: String? = null // optional(group downloads)
        private var readTimeOut: Int = 0  // optional
        private var connectTimeOut: Int = 0 // optional

        fun tag(tag: String): Builder {
            this.tag = tag
            return this
        }
        //This method sets the tag.

//        The above method can be written using the "apply" as below
//        fun tag(tag: String) = apply {
//            this.tag = tag
//        }

        fun readTimeout(timeout: Int): Builder {
            this.readTimeOut = timeout
            return this
        }

//        The above method can be written using the "apply" as below
//        fun readTimeout(timeout: Int) = apply {
//            this.readTimeOut = timeout
//        }

        fun connectTimeout(timeout: Int): Builder {
            this.connectTimeOut = timeout
            return this
        }

//        The above method can be written using the "apply" as below
//        fun connectTimeout(timeout: Int) = apply {
//            this.connectTimeOut = timeout
//        }

        fun build(): DownloadRequest {   // This finally creates the DownloadRequest object.
            return DownloadRequest(
                url = url,
                tag = tag,
                dirPath = dirPath,
                downloadId = getUniqueId(url, dirPath, fileName),
                fileName = fileName,
                readTimeOut = readTimeOut,
                connectTimeOut = connectTimeOut,
            )
        }
    }

}