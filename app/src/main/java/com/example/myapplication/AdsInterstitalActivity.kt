package com.example.myapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.databinding.ActivityAdsInterstitalBinding
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class AdsInterstitalActivity : AppCompatActivity() {

    companion object {
        const val AD_UNIT_ID = "ca-app-pub-3940256099942544/1033173712"
        private val TAG = "Tuan Anh Inter"
    }

    private lateinit var binding: ActivityAdsInterstitalBinding
    private var interstitialAs: InterstitialAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdsInterstitalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        MobileAds.initialize(this)

        loadAds()

        binding.btnLoadAds.setOnClickListener { showAds() }

    }

    private fun loadAds() {

        val adRequest = AdRequest.Builder().build()
        binding.btnLoadAds.isEnabled = false
        binding.btnLoadAds.text = "Ads is loading..."

        InterstitialAd.load(
            this,
            AD_UNIT_ID,
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Ad load success")
                    interstitialAs = ad
                    binding.btnLoadAds.isEnabled = true
                    binding.btnLoadAds.text = "Ads load successed. Please try"
                    setFullScreenCallBack()
                }

                override fun onAdFailedToLoad(ad: LoadAdError) {
                    Log.d(TAG, "Load ads fail")
                    interstitialAs = null
                }
            }

        )

    }

    private fun setFullScreenCallBack() {
        interstitialAs?.fullScreenContentCallback = object : FullScreenContentCallback() {

            override fun onAdClicked() {
                super.onAdClicked()
                Log.d(TAG, "Ads clicked")
            }

            override fun onAdDismissedFullScreenContent() {
                Log.d(TAG, "Dismiss full screen ads")
                interstitialAs = null
            }

            override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                Log.d(TAG, " Load ads fullscreen fail")
                interstitialAs = null
            }

            override fun onAdImpression() {
                super.onAdImpression()
                Log.d(TAG, "Ads on impression")
            }

            override fun onAdShowedFullScreenContent() {
                super.onAdShowedFullScreenContent()

                Log.d(TAG, "Ads show full Screen successed")
            }
        }
    }

    private fun showAds() {
        if (interstitialAs != null) {
            Log.d(TAG, "Loading show ads")
            interstitialAs?.show(this)
        } else {
            loadAds()
        }
    }
}