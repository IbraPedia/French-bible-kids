package com.example.update

import android.app.Activity
import android.content.Context
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UpdateUiState(
    val isUpdateAvailable: Boolean = false,
    val isUpdateDownloaded: Boolean = false,
    val isDownloading: Boolean = false,
    val downloadProgress: Float = 0f,
    val availableVersionCode: Int = 0
)

class InAppUpdateManager(context: Context) {
    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(context.applicationContext)
    private var cachedAppUpdateInfo: AppUpdateInfo? = null

    private val _updateState = MutableStateFlow(UpdateUiState())
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val installStateUpdatedListener = InstallStateUpdatedListener { state: InstallState ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                val bytesDownloaded = state.bytesDownloaded()
                val totalBytes = state.totalBytesToDownload()
                val progress = if (totalBytes > 0) bytesDownloaded.toFloat() / totalBytes.toFloat() else 0f
                _updateState.value = _updateState.value.copy(
                    isDownloading = true,
                    downloadProgress = progress
                )
            }
            InstallStatus.DOWNLOADED -> {
                _updateState.value = _updateState.value.copy(
                    isUpdateAvailable = false,
                    isDownloading = false,
                    isUpdateDownloaded = true,
                    downloadProgress = 1f
                )
            }
            InstallStatus.FAILED, InstallStatus.CANCELED -> {
                _updateState.value = _updateState.value.copy(
                    isDownloading = false,
                    downloadProgress = 0f
                )
            }
            else -> {}
        }
    }

    init {
        appUpdateManager.registerListener(installStateUpdatedListener)
    }

    fun checkForUpdate() {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            cachedAppUpdateInfo = appUpdateInfo

            val isDownloaded = appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED
            val isAvailable = appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                    appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)

            val inProgress = appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS

            _updateState.value = UpdateUiState(
                isUpdateAvailable = isAvailable,
                isUpdateDownloaded = isDownloaded,
                isDownloading = inProgress,
                availableVersionCode = appUpdateInfo.availableVersionCode()
            )
        }.addOnFailureListener {
            // App is not installed via Play Store during debug development
        }
    }

    fun startUpdate(activity: Activity, requestCode: Int = REQUEST_CODE_IN_APP_UPDATE): Boolean {
        val info = cachedAppUpdateInfo ?: return false
        return if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
            info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
        ) {
            try {
                appUpdateManager.startUpdateFlowForResult(
                    info,
                    activity,
                    AppUpdateOptions.defaultOptions(AppUpdateType.FLEXIBLE),
                    requestCode
                )
                true
            } catch (e: Exception) {
                e.printStackTrace()
                false
            }
        } else false
    }

    fun completeUpdate() {
        appUpdateManager.completeUpdate()
    }

    fun unregister() {
        try {
            appUpdateManager.unregisterListener(installStateUpdatedListener)
        } catch (_: Exception) {}
    }

    companion object {
        const val REQUEST_CODE_IN_APP_UPDATE = 9001
    }
}
