package com.example.ads

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Handler
import android.os.Looper
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

object AdManager {
    private const val TAG = "AdManager"

    // Google Mobile Ads official test ad unit IDs
    const val TEST_INTERSTITIAL_AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
    const val TEST_BANNER_AD_UNIT_ID = "ca-app-pub-3940256099942544/6300978111"

    // 45 seconds interval requirement for interstitial ads
    const val INTERSTITIAL_INTERVAL_MS = 45_000L

    private var lastInterstitialTimeMs: Long = 0L
    private var interstitialAd: InterstitialAd? = null
    private var isLoadingInterstitial = false

    fun init(context: Context) {
        preloadInterstitial(context)
    }

    fun isOnline(context: Context): Boolean {
        return try {
            val connectivityManager =
                context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                    ?: return false
            val activeNetwork = connectivityManager.activeNetwork ?: return false
            val capabilities =
                connectivityManager.getNetworkCapabilities(activeNetwork) ?: return false
            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        } catch (e: Exception) {
            false
        }
    }

    fun preloadInterstitial(context: Context) {
        if (interstitialAd != null || isLoadingInterstitial || !isOnline(context)) {
            return
        }

        val appContext = context.applicationContext
        Handler(Looper.getMainLooper()).post {
            if (interstitialAd != null || isLoadingInterstitial) return@post

            isLoadingInterstitial = true
            val adRequest = AdRequest.Builder().build()
            InterstitialAd.load(
                appContext,
                TEST_INTERSTITIAL_AD_UNIT_ID,
                adRequest,
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        interstitialAd = ad
                        isLoadingInterstitial = false
                        Log.d(TAG, "Interstitial ad loaded successfully.")
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        interstitialAd = null
                        isLoadingInterstitial = false
                        Log.e(TAG, "Failed to load interstitial ad: ${error.message}")
                    }
                }
            )
        }
    }

    fun showInterstitialIfReady(
        activity: Activity?,
        onAdDismissed: () -> Unit
    ) {
        if (activity == null) {
            onAdDismissed()
            return
        }

        val currentTime = System.currentTimeMillis()
        val timeSinceLastAd = currentTime - lastInterstitialTimeMs
        val isTimeEligible = lastInterstitialTimeMs == 0L || (timeSinceLastAd >= INTERSTITIAL_INTERVAL_MS)
        val online = isOnline(activity)

        Log.d(
            TAG,
            "showInterstitialIfReady: timeElapsed=${timeSinceLastAd}ms, eligible=$isTimeEligible, online=$online, adAvailable=${interstitialAd != null}"
        )

        if (online && isTimeEligible && interstitialAd != null) {
            val ad = interstitialAd
            interstitialAd = null
            ad?.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    Log.d(TAG, "Interstitial ad dismissed.")
                    lastInterstitialTimeMs = System.currentTimeMillis()
                    preloadInterstitial(activity)
                    onAdDismissed()
                }

                override fun onAdFailedToShowFullScreenContent(error: AdError) {
                    Log.e(TAG, "Interstitial ad failed to show: ${error.message}")
                    lastInterstitialTimeMs = System.currentTimeMillis()
                    preloadInterstitial(activity)
                    onAdDismissed()
                }
            }
            ad?.show(activity)
        } else {
            if (online && interstitialAd == null) {
                preloadInterstitial(activity)
            }
            onAdDismissed()
        }
    }
}

fun Context.findActivity(): Activity? {
    var ctx = this
    while (ctx is ContextWrapper) {
        if (ctx is Activity) return ctx
        ctx = ctx.baseContext
    }
    return null
}

@Composable
fun rememberIsOnline(context: Context = LocalContext.current): State<Boolean> {
    val isOnlineState = remember { mutableStateOf(AdManager.isOnline(context)) }

    DisposableEffect(context) {
        val connectivityManager =
            context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: android.net.Network) {
                isOnlineState.value = true
                AdManager.preloadInterstitial(context)
            }

            override fun onLost(network: android.net.Network) {
                isOnlineState.value = AdManager.isOnline(context)
            }
        }

        try {
            connectivityManager?.registerDefaultNetworkCallback(callback)
        } catch (e: Exception) {
            Log.e("rememberIsOnline", "Failed to register network callback", e)
        }

        onDispose {
            try {
                connectivityManager?.unregisterNetworkCallback(callback)
            } catch (e: Exception) {
                // Ignore
            }
        }
    }

    return isOnlineState
}
