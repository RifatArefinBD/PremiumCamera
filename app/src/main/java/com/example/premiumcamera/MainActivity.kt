package com.example.premiumcamera

import android.os.Bundle
import android.view.TextureView
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val previewView = findViewById<TextureView>(R.id.preview_view)
        val captureButton = findViewById<Button>(R.id.capture_button)

        captureButton.setOnClickListener {
            Toast.makeText(this, "Camera capture (placeholder)", Toast.LENGTH_SHORT).show()
        }
    }
}
