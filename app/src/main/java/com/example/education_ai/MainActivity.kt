package com.example.education_ai

import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import com.example.education_ai.navigation.AppNavGraph
import com.example.education_ai.service.ScreenshotHelper
import com.example.education_ai.ui.theme.EducationAITheme

class MainActivity : ComponentActivity() {

    private val mediaProjectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            val mpManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
            val projection = mpManager.getMediaProjection(result.resultCode, result.data!!)
            if (projection != null) {
                ScreenshotHelper.setMediaProjection(projection)
                performCapture()
            } else {
                Toast.makeText(this, "截图权限获取失败", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "截图权限被拒绝", Toast.LENGTH_SHORT).show()
        }
    }

    private val captureReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            requestScreenCapture()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val filter = IntentFilter("com.example.education_ai.CAPTURE_SCREEN")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            registerReceiver(captureReceiver, filter, RECEIVER_NOT_EXPORTED)
        } else {
            registerReceiver(captureReceiver, filter)
        }

        setContent {
            EducationAITheme {
                AppNavGraph()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        unregisterReceiver(captureReceiver)
        ScreenshotHelper.stop()
    }

    private fun requestScreenCapture() {
        val mpManager = getSystemService(MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjectionLauncher.launch(mpManager.createScreenCaptureIntent())
    }

    private fun performCapture() {
        ScreenshotHelper.captureScreen(this) { file ->
            runOnUiThread {
                if (file != null) {
                    val uri = Uri.fromFile(file)
                    val intent = Intent("com.example.education_ai.SHOW_SCAN").apply {
                        putExtra("image_uri", uri.toString())
                    }
                    sendBroadcast(intent)
                } else {
                    Toast.makeText(this, "截图失败", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
