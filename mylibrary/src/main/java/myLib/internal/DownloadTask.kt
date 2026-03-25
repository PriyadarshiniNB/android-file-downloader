package com.library.internal

import com.library.httpclient.HttpClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class DownloadTask(
    private val req: DownloadRequest,
    private val httpClient: HttpClient
) {

    suspend fun run(
        onStart: () -> Unit = {},
        onProgress: (value: Int, speed: Double, timeLeft: Double) -> Unit = {_,_,_ ->},
        onPause: () -> Unit = {},
        onCompleted: () -> Unit = {},
        onError: (error: String) -> Unit = {}
    ) {

        /*
                onStart	-download started
                onProgress	-progress updated
                onPause-	download paused
                 onComplete -download finished
                  onError -something failed

        */

        withContext(Dispatchers.IO) {

            try {

                onStart()

                val connection = httpClient.connect(req) // This creates the HTTP connection.
                // example - GET https://example.com/file.zip

                val total = connection.contentLengthLong // Get total file size

                if (total <= 0) {
                    req.totalBytes = -1 // unknown size
                } else {
                    req.totalBytes = total
                }

                val inputStream = connection.inputStream

                //This gives the data stream from server.
                //Think like a pipe of bytes:
                //Server → inputStream → your app

                val dir = File(req.dirPath) // Create directory

                if (!dir.exists()) {
                    dir.mkdirs()
                }
                //This creates folder if not present

                val file = File(dir, req.fileName) // Create file ex - /downloads/video.mp4

                val outputStream = FileOutputStream(file, true)
                // Open file output stream
                // true- This means append mode.
                //Because this is resume download.
                //Example:
                //Already downloaded = 1000 bytes
                //Continue writing from there

                val buffer = ByteArray(8 * 1024)
                //This creates 8KB memory buffer.
                //Why?
                //Instead of downloading 1 byte at a time, we download chunks.
                //Server → 8KB → buffer → file

                val startTime = System.currentTimeMillis()

                var bytes = inputStream.read(buffer)// Read data

                while (bytes >= 0) {

                    //This keeps downloading until file ends.

                    //Read bytes
                    //Write to file
                    //Update progress
                    //Read next bytes

                    if (!coroutineContext.isActive) { //If coroutine is cancelled: pause download
                        onPause()
                        return@withContext
                    }

                    outputStream.write(buffer, 0, bytes)
                    //  Write bytes to file

                    req.downloadedBytes += bytes
                    //Update downloaded bytes
                    //Example:
                    //previous = 1000
                    //new = 1000 + 8192

                    // 🔥 NEW (Speed + Time calculation)
                    val currentTime = System.currentTimeMillis()
                    val timeDiff = (currentTime - startTime) / 1000.0

                    val speed =
                        if (timeDiff > 0) req.downloadedBytes / timeDiff else 0.0

                    val remainingBytes =
                        req.totalBytes - req.downloadedBytes

                    val timeLeft =
                        if (speed > 0) remainingBytes / speed else 0.0


                    val progress =
                        ((req.downloadedBytes * 100) / req.totalBytes).toInt()

                    //Example:
                    //downloaded = 50 MB
                    //total = 100 MB
                    //progress = 50%

                    //  CHANGED
                    onProgress(progress, speed, timeLeft) // ui can show this

                    bytes = inputStream.read(buffer) // Read next chunk
                }

                outputStream.flush()
                outputStream.close()
                inputStream.close()

                //Always close streams.

                onCompleted() // Download completed


            } catch (e: Exception) {

                onError(e.message ?: "Download failed")

            }



        }
    }

    //Start download
    //      ↓
    //Connect to server
    //      ↓
    //Get file size
    //      ↓
    //Create directory
    //      ↓
    //Create file
    //      ↓
    //Read bytes from server
    //      ↓
    //Write bytes to file
    //      ↓
    //Update progress
    //      ↓
    //Repeat until complete
    //      ↓
    //Close streams
    //      ↓
    //Completed
}

