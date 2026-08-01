package com.example.ui.components

import android.util.Log
import android.view.View
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.util.UnityAdsManager
import com.example.util.findActivity
import com.unity3d.services.banners.BannerView
import com.unity3d.services.banners.BannerErrorInfo
import com.unity3d.services.banners.UnityBannerSize

@Composable
fun UnityBannerAd() {
    AndroidView(
        modifier = Modifier.fillMaxWidth(),
        factory = { context ->
            try {
                UnityAdsManager.initialize(context)
                val activity = context.findActivity()
                if (activity != null) {
                    BannerView(activity, UnityAdsManager.PLACEMENT_BANNER, UnityBannerSize(320, 50)).apply {
                        listener = object : BannerView.IListener {
                            override fun onBannerLoaded(bannerAdView: BannerView) {
                                Log.d("UnityAdsBanner", "Banner Loaded")
                            }

                            override fun onBannerShown(bannerAdView: BannerView) {
                                Log.d("UnityAdsBanner", "Banner Shown")
                            }

                            override fun onBannerFailedToLoad(bannerAdView: BannerView, errorInfo: BannerErrorInfo) {
                                Log.e("UnityAdsBanner", "Banner Failed to Load: ${errorInfo.errorMessage}")
                            }

                            override fun onBannerClick(bannerAdView: BannerView) {
                                Log.d("UnityAdsBanner", "Banner Clicked")
                            }

                            override fun onBannerLeftApplication(bannerAdView: BannerView) {
                                Log.d("UnityAdsBanner", "Banner Left App")
                            }
                        }
                        load()
                    }
                } else {
                    View(context)
                }
            } catch (e: Exception) {
                Log.e("UnityBannerAd", "BannerView creation error: ${e.message}")
                View(context)
            }
        }
    )
}
