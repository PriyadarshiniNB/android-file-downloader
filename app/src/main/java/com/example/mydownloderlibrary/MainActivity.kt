package com.example.mydownloderlibrary

import android.os.Bundle
import android.os.Environment
import androidx.appcompat.app.AppCompatActivity
import com.example.mydownloderlibrary.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var downloadId: Int = -1



        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)



            binding = ActivityMainBinding.inflate(layoutInflater)
            setContentView(binding.root)

            val downloader = (applicationContext as MyApplication).downloader

            binding.btnPause.setOnClickListener {
                downloader.pause(downloadId)
                binding.textViewStatus.text = "Paused"
            }

            binding.btnResume.setOnClickListener {
                downloader.resume(downloadId)
                binding.textViewStatus.text = "Resuming..."
            }


            // Use a real file URL for testing
            val request = downloader.newReqBuilder(
                "https://download.samplelib.com/mp4/sample-5s.mp4",
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).absolutePath,
                "testfile.bin"
            )
                .readTimeout(10000)
                .connectTimeout(10000)
                .tag("testDownload")
                .build()

            downloadId = downloader.enqueue(
                request,
                onStart = {
                    binding.textViewStatus.text = "Download Started"
                },
                onProgress = {  progress, speed, timeLeft ->


                binding.textViewProgress.text = "$progress %"
                    binding.progressBar.progress = progress

                    // 🔥 NEW (Speed formatting)
                    val speedText = if (speed > 1024 * 1024) {
                        String.format("%.2f MB/s", speed / (1024 * 1024))
                    } else {
                        String.format("%.2f KB/s", speed / 1024)
                    }

                    // 🔥 NEW (Time formatting)
                    val timeSec = timeLeft.toInt()

                    binding.textViewStatus.text =
                        "$speedText\nTime left: $timeSec sec"
                },
                onPause = {
                    binding.textViewStatus.text = "Download Paused"
                },
                onCompleted = {
                    binding.textViewStatus.text = "Download Completed ✅"
                    binding.progressBar.progress = 100
                },
                onError = {
                    binding.textViewStatus.text = "Error: $it"
                }
            )
        }
    }
