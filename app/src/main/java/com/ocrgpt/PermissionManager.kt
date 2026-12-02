package com.ocrgpt

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class PermissionManager(
    private val context: Context,
) {
    companion object {
        const val CAMERA_PERMISSION_REQUEST_CODE = 1001
        const val STORAGE_PERMISSION_REQUEST_CODE = 1002
        const val WRITE_EXTERNAL_STORAGE_PERMISSION_REQUEST_CODE = 1003

        private val REQUIRED_PERMISSIONS =
            arrayOf(
                Manifest.permission.CAMERA,
                Manifest.permission.READ_EXTERNAL_STORAGE,
            )

        @SuppressLint("InlinedApi")
        private val REQUIRED_PERMISSIONS_API_33_PLUS =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_MEDIA_IMAGES,
                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
                )
            } else {
                arrayOf(
                    Manifest.permission.CAMERA,
                    Manifest.permission.READ_MEDIA_IMAGES,
                )
            }
    }

    fun getRequiredPermissions(): Array<String> =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            REQUIRED_PERMISSIONS_API_33_PLUS
        } else {
            REQUIRED_PERMISSIONS
        }

    fun hasAllPermissions(): Boolean {
        val permissions = getRequiredPermissions()
        return permissions.all { permission ->
            ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
        }
    }

    fun hasCameraPermission(): Boolean =
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA,
        ) == PackageManager.PERMISSION_GRANTED

    fun hasStoragePermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE &&
            (
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) ==
                    PackageManager.PERMISSION_GRANTED ||
                    ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED) ==
                    PackageManager.PERMISSION_GRANTED
            )
        ) {
            true
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_MEDIA_IMAGES,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE,
            ) == PackageManager.PERMISSION_GRANTED
        }

    fun hasWriteStoragePermission(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // For API 33+, we don't need WRITE_EXTERNAL_STORAGE for media files
            true
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.WRITE_EXTERNAL_STORAGE,
            ) == PackageManager.PERMISSION_GRANTED
        }

    fun getMissingPermissions(): Array<String> {
        val requiredPermissions = getRequiredPermissions()
        return requiredPermissions
            .filter { permission ->
                ContextCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED
            }.toTypedArray()
    }

    fun shouldShowRationale(permission: String): Boolean =
        try {
            if (context is androidx.activity.ComponentActivity) {
                ActivityCompat.shouldShowRequestPermissionRationale(context, permission)
            } else {
                false
            }
        } catch (e: IllegalStateException) {
            Log.e("PermissionManager", "Illegal state error checking permission rationale: ${e.message}")
            false
        } catch (e: IllegalArgumentException) {
            Log.e("PermissionManager", "Invalid argument error checking permission rationale: ${e.message}")
            false
        }

    fun logPermissionStatus() {
        Log.d("PermissionManager", "Camera permission: ${hasCameraPermission()}")
        Log.d("PermissionManager", "Storage permission: ${hasStoragePermission()}")
        Log.d("PermissionManager", "Write storage permission: ${hasWriteStoragePermission()}")
        Log.d("PermissionManager", "All permissions: ${hasAllPermissions()}")
    }
}
