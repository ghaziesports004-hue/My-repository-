package com.example.util

import android.app.Activity
import android.content.Context
import android.util.Log
import android.widget.Toast
import com.unity3d.ads.IUnityAdsInitializationListener
import com.unity3d.ads.IUnityAdsLoadListener
import com.unity3d.ads.IUnityAdsShowListener
import com.unity3d.ads.UnityAds

object UnityAdsManager {
    private const val UNITY_GAME_ID = "800109391"
    private const val TEST_MODE = true
    
    const val PLACEMENT_BANNER = "Banner_Android"
    const val PLACEMENT_INTERSTITIAL = "Interstitial_Android"
    const val PLACEMENT_REWARDED = "Rewarded_Android"

    private var isInitializing = false

    fun initialize(context: Context, onInitComplete: (() -> Unit)? = null) {
        try {
            if (UnityAds.isInitialized) {
                onInitComplete?.invoke()
                return
            }
            if (isInitializing) return

            isInitializing = true
            UnityAds.initialize(context.applicationContext, UNITY_GAME_ID, TEST_MODE, object : IUnityAdsInitializationListener {
                override fun onInitializationComplete() {
                    isInitializing = false
                    Log.d("UnityAds", "Initialization Complete")
                    onInitComplete?.invoke()
                }

                override fun onInitializationFailed(error: UnityAds.UnityAdsInitializationError?, message: String?) {
                    isInitializing = false
                    Log.e("UnityAds", "Initialization Failed: $error - $message")
                }
            })
        } catch (e: Exception) {
            isInitializing = false
            Log.e("UnityAds", "Initialization exception: ${e.message}")
        }
    }

    fun loadAd(placementId: String, onLoaded: (() -> Unit)? = null, onError: ((String) -> Unit)? = null) {
        try {
            UnityAds.load(placementId, object : IUnityAdsLoadListener {
                override fun onUnityAdsAdLoaded(placementId: String) {
                    Log.d("UnityAds", "Ad Loaded successfully: $placementId")
                    onLoaded?.invoke()
                }
                override fun onUnityAdsFailedToLoad(placementId: String, error: UnityAds.UnityAdsLoadError, message: String) {
                    val err = "Failed to load Ad ($placementId): $error - $message"
                    Log.e("UnityAds", err)
                    onError?.invoke(message.ifEmpty { error.toString() })
                }
            })
        } catch (e: Exception) {
            Log.e("UnityAds", "Load ad exception: ${e.message}")
            onError?.invoke(e.message ?: "Unknown error")
        }
    }

    fun showAd(activity: Activity, placementId: String, onComplete: () -> Unit = {}, onFailure: ((String) -> Unit)? = null) {
        if (activity.isFinishing || activity.isDestroyed) return
        try {
            UnityAds.show(activity, placementId, object : IUnityAdsShowListener {
                override fun onUnityAdsShowFailure(placementId: String, error: UnityAds.UnityAdsShowError, message: String) {
                    Log.e("UnityAds", "Show Failure: $placementId - $error - $message")
                    onFailure?.invoke(message.ifEmpty { error.toString() })
                }

                override fun onUnityAdsShowStart(placementId: String) {
                    Log.d("UnityAds", "Show Start: $placementId")
                }

                override fun onUnityAdsShowClick(placementId: String) {
                    Log.d("UnityAds", "Show Click: $placementId")
                }

                override fun onUnityAdsShowComplete(placementId: String, state: UnityAds.UnityAdsShowCompletionState) {
                    Log.d("UnityAds", "Show Complete: $placementId with state $state")
                    if (state == UnityAds.UnityAdsShowCompletionState.COMPLETED) {
                        onComplete()
                    }
                }
            })
        } catch (e: Exception) {
            Log.e("UnityAds", "Show ad exception: ${e.message}")
            onFailure?.invoke(e.message ?: "Failed to display ad")
        }
    }

    fun loadAndShowRewardedAd(activity: Activity, onRewardGranted: () -> Unit) {
        if (activity.isFinishing || activity.isDestroyed) return
        Toast.makeText(activity, "Loading ad, please wait...", Toast.LENGTH_SHORT).show()
        
        val performLoadAndShow = {
            loadAd(
                placementId = PLACEMENT_REWARDED,
                onLoaded = {
                    showAd(
                        activity = activity,
                        placementId = PLACEMENT_REWARDED,
                        onComplete = {
                            Toast.makeText(activity, "Ad completed! Coins awarded.", Toast.LENGTH_SHORT).show()
                            onRewardGranted()
                        },
                        onFailure = { err ->
                            Toast.makeText(activity, "Failed to display ad: $err", Toast.LENGTH_LONG).show()
                        }
                    )
                },
                onError = { err ->
                    Toast.makeText(activity, "Failed to load ad: $err", Toast.LENGTH_LONG).show()
                }
            )
        }

        if (UnityAds.isInitialized) {
            performLoadAndShow()
        } else {
            initialize(activity) {
                performLoadAndShow()
            }
        }
    }
}
