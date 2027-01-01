package com.example.premiumcamera

import android.Manifest
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner

/**
 * Helper to check and request camera and storage permissions.
 * Returns true if all required permissions are granted.
 */
object PermissionHandler {

    private const val PERMISSION_REQUEST_CODE_CAMERA = 1001
    private const val PERMISSION_REQUEST_CODE_STORAGE = 1002

    /** Check if camera permission is granted. */
    fun isCameraPermissionGranted(context: android.content.Context): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
    }

    /** Check if write external storage permission is granted (Android Q+). */
    fun isWriteStoragePermissionGranted(context: android.content.Context): Boolean {
        if (android.os.Build.VERSION.SDK_INT < android.os.Build.VERSION_CODES.Q) {
            return true
        }
        return ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE)
            == PackageManager.PERMISSION_GRANTED
    }

    /** Check if record audio permission is granted. */
    fun isRecordAudioPermissionGranted(context: android.content.Context): Boolean {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
            == PackageManager.PERMISSION_GRANTED
    }

    /** Launch permission request from an Activity. */
    fun requestCameraPermission(
        activity: android.app.Activity,
        onResult: (granted: Boolean) -> Unit
    ) {
        // In a real app we'd use ActivityResultContracts.RequestPermission.
        // Here we simply call the deprecated but working approach.
        activity.requestPermissions(
            arrayOf(Manifest.permission.CAMERA),
            PERMISSION_REQUEST_CODE_CAMERA
        )
        // The callback will be received in onRequestPermissionResult; for brevity we just mark as requested.
        onResult(false) // placeholder – actual result handling needed in Activity
    }

    /** Launch storage permission request. */
    fun requestStoragePermission(
        activity: android.app.Activity,
        onResult: (granted: Boolean) -> Unit
    ) {
        activity.requestPermissions(
            arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE),
            PERMISSION_REQUEST_CODE_STORAGE
        )
        onResult(false) // placeholder
    }

    /** Collect permission results from Activity.onRequestPermissionsResult. */
    fun onRequestPermissionResult(
        requestCode: Int,
        grantResults: Int[],
        context: android.content.Context
    ): Boolean {
        return when (requestCode) {
            PERMISSION_REQUEST_CODE_CAMERA -> {
                grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    isCameraPermissionGranted(context)
            }
            PERMISSION_REQUEST_CODE_STORAGE -> {
                grantResults.isNotEmpty() &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED &&
                    isWriteStoragePermissionGranted(context)
            }
            else -> false
        }
    }
}