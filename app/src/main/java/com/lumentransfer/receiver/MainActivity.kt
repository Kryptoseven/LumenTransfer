package com.lumentransfer.receiver

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import java.util.concurrent.Executors
import kotlin.math.max
import kotlin.math.min

class MainActivity : AppCompatActivity() {
    private lateinit var previewView: PreviewView
    private lateinit var statusText: TextView
    private lateinit var bitsText: TextView
    private val executor = Executors.newSingleThreadExecutor()
    private val history = StringBuilder()
    private var lastBit = -1
    private val threshold = 125

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        previewView = findViewById(R.id.previewView)
        statusText = findViewById(R.id.statusText)
        bitsText = findViewById(R.id.bitsText)
        findViewById<Button>(R.id.resetButton).setOnClickListener {
            history.clear()
            lastBit = -1
            bitsText.text = "Data: —"
        }
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED) startCamera()
        else ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.CAMERA), 10)
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 10 && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) startCamera()
        else statusText.text = "Kebenaran kamera diperlukan."
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            val provider = future.get()
            val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
            val analysis = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analysis.setAnalyzer(executor) { image ->
                val plane = image.planes.firstOrNull()
                if (plane != null) {
                    val buffer = plane.buffer
                    var sum = 0L
                    var count = 0
                    while (buffer.hasRemaining()) {
                        sum += (buffer.get().toInt() and 0xff)
                        count++
                    }
                    if (count > 0) {
                        val brightness = (sum / count).toInt()
                        val bit = if (brightness >= threshold) 1 else 0
                        runOnUiThread {
                            statusText.text = "Cahaya: $brightness | Ambang: $threshold | Bit: $bit"
                            if (bit != lastBit && history.length < 160) {
                                history.append(bit)
                                lastBit = bit
                                bitsText.text = "Data: $history"
                            }
                        }
                    }
                }
                image.close()
            }
            try {
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview, analysis)
                statusText.text = "Kamera aktif. Halakan ke LED."
            } catch (e: Exception) {
                statusText.text = "Ralat kamera: ${e.message}"
            }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdown()
    }
}
