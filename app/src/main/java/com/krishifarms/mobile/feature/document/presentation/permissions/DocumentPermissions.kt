package com.krishifarms.mobile.feature.document.presentation.permissions

import android.Manifest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat

enum class DocumentPermissionRequest {
    CAMERA,
}

@Composable
fun rememberDocumentPermissionState(): DocumentPermissionState {
    val context = LocalContext.current
    return remember {
        DocumentPermissionState(
            hasCameraPermission = {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA,
                ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            },
        )
    }
}

class DocumentPermissionState(
    private val hasCameraPermission: () -> Boolean,
) {
    var pendingRequest by mutableStateOf<DocumentPermissionRequest?>(null)
        private set

    fun needsCameraPermission(): Boolean = !hasCameraPermission()

    fun markPending(request: DocumentPermissionRequest) {
        pendingRequest = request
    }

    fun clearPending() {
        pendingRequest = null
    }

    fun permissionFor(request: DocumentPermissionRequest): String =
        when (request) {
            DocumentPermissionRequest.CAMERA -> Manifest.permission.CAMERA
        }
}
