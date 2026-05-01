package com.founda.attendance.ui.splash

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.VideoView
import androidx.appcompat.app.AppCompatActivity
import com.founda.attendance.R
import com.founda.attendance.ui.main.MainActivity

class SplashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        val videoView: VideoView = findViewById(R.id.videoView)
        val videoPath = "android.resource://" + packageName + "/" + R.raw.splash_video
        val uri = Uri.parse(videoPath)
        videoView.setVideoURI(uri)

        videoView.setOnPreparedListener { mediaPlayer ->
            mediaPlayer.setVolume(0f, 0f)
            try {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    val params = mediaPlayer.playbackParams
                    params.speed = 1.5f
                    mediaPlayer.playbackParams = params
                }
            } catch (e: Exception) {
                // Handle case where playback params might not be supported
            }
        }

        videoView.setOnCompletionListener {
            goToMainActivity()
        }

        videoView.setOnErrorListener { _, _, _ ->
            goToMainActivity()
            true
        }

        try {
            videoView.start()
        } catch (e: Exception) {
            goToMainActivity()
        }
    }

    private fun goToMainActivity() {
        if (!isFinishing) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }
    }
}
