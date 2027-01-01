package com.example.premiumcamera

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat

object PermissionHandler {

    fun isCameraPermissionGranted(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
    }

    fun isWriteStoragePermissionGranted(context: Context): Boolean {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
            return true
        }
        return ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            == PackageManager.PERMISSION_GRANTED
    }

    fun isRecordAudioPermissionGranted(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED
    }

    fun requestCameraPermission(
        activity: Activity
    ) {
        activity.requestPermissions(
            arrayOf(Manifest.permission.CAMERA),
            1001
        )
    }

    fun requestStoragePermission(
        activity: Activity
    ) {
        activity.requestPermissions(
            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
            1002
        )
    }

    fun onRequestPermissionResult(
        requestCode: Int,
        grantResults: IntArray,
        context: Context
    ): Boolean {
        return when (requestCode) {
            1001 -> {
                grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    isCameraPermissionGranted(context)
            }
            1002 -> {
                grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    isWriteStoragePermissionGranted(context)
            }
            else -> false
        }
    }
}
