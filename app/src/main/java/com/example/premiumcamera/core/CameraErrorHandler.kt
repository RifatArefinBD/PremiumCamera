package com.example.premiumcamera.core

import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import android.widget.Toast
import androidx.core.content.ContextCompat

class CameraErrorHandler(private val activity: Activity, private val context: Context) {

    private const val MIN_FREE_SPACE_BYTES: Long = 100L * 1024 * 1024

    fun hasEnoughStorage(): Boolean {
        return try {
            val stat = android.os.StatFs(Environment.getExternalStorageDirectory().path)
            val availableBytes = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR2) {
                stat.blockSizeLong.toLong() * stat.availableBlocksLong
            } else {
                stat.blockSize.toLong() * stat.availableBlocks.toLong()
            }
            availableBytes >= MIN_FREE_SPACE_BYTES
        } catch (e: Exception) {
            false
        }
    }

    fun checkStorageAndWarn(): Boolean {
        if (!hasEnoughStorage()) {
            Toast.makeText(context,
                context.getString(R.string.error_low_storage),
                Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }

    fun checkCameraPermission(): Boolean {
        return ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
    }

    fun checkStoragePermission(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return true
        }
        return ContextCompat.checkSelfPermission(context, android.Manifest.permission.WRITE_EXTERNAL_STORAGE)
            == PackageManager.PERMISSION_GRANTED
    }

    fun requestLocationPermission() {
        activity.requestPermissions(
            arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION),
            2001
        )
    }

    fun handleError(throwable: Throwable, userMessage: String) {
        Toast.makeText(context, userMessage, Toast.LENGTH_LONG).show()
    }

    fun isDeviceOverheating(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) {
            return false
        }
        return false
    }

    fun checkThermalAndWarn(): Boolean {
        if (isDeviceOverheating()) {
            Toast.makeText(context,
                context.getString(R.string.error_device_hot),
                Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }

    fun openAppSettings() {
        val intent = android.content.Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
        val uri = android.net.Uri.fromParts("package", context.packageName, null)
        intent.data = uri
        if (intent.resolveActivity(context.packageManager) != null) {
            activity.startActivity(intent)
        }
    }

    companion object {
        fun create(activity: Activity): CameraErrorHandler {
            return CameraErrorHandler(activity, activity.applicationContext)
        }
    }
}
