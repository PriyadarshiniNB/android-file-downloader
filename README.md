# android-file-downloader
A custom Android file downloader library with progress, speed, ETA, pause &amp; resume support using Kotlin and Coroutines.

## Features

-  File Download
-  Progress Tracking (%)
-  Download Speed (KB/s, MB/s)
-  Estimated Time Remaining (ETA)
-  Pause & Resume Support
-  Background Download using Coroutines

##  Demo

Shows:
- Progress bar
- Speed (e.g., 1.2 MB/s)
- Time left (e.g., 8 sec)

##  Tech Stack

- Kotlin
- Coroutines
- HttpURLConnection
- Android SDK

##  Usage

```kotlin
val request = downloader.newReqBuilder(
    url,
    path,
    fileName
).build()

downloader.enqueue(request)
