package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ads.AdManager
import com.example.ui.navigation.BibleNavGraph
import com.example.ui.theme.BibleKidsTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.update.InAppUpdateManager
import com.google.android.gms.ads.MobileAds

class MainActivity : ComponentActivity() {
    private lateinit var updateManager: InAppUpdateManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        updateManager = InAppUpdateManager(this)
        updateManager.checkForUpdate()

        MobileAds.initialize(this) {
            AdManager.init(this)
        }

        setContent {
            val mainViewModel: MainViewModel = viewModel()
            val uiState by mainViewModel.uiState.collectAsStateWithLifecycle()
            val updateState by updateManager.updateState.collectAsStateWithLifecycle()

            BibleKidsTheme(
                dyslexiaFriendly = uiState.preferences.dyslexiaFriendly,
                fontScale = uiState.preferences.textSizeScale
            ) {
                BibleNavGraph(
                    uiState = uiState,
                    viewModel = mainViewModel,
                    updateState = updateState,
                    onStartUpdate = { updateManager.startUpdate(this) },
                    onCompleteUpdate = { updateManager.completeUpdate() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::updateManager.isInitialized) {
            updateManager.checkForUpdate()
        }
    }

    override fun onDestroy() {
        if (::updateManager.isInitialized) {
            updateManager.unregister()
        }
        super.onDestroy()
    }
}
