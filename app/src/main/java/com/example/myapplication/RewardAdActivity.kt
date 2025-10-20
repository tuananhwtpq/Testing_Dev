package com.example.myapplication

import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.databinding.ActivityRewardAdBinding
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.OnUserEarnedRewardListener
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback

class RewardAdActivity : AppCompatActivity() {

    companion object {
        const val TAG = "REWARD_APP"
        private const val AD_UNIT_ID = "ca-app-pub-3940256099942544/5224354917"
    }

    private lateinit var binding: ActivityRewardAdBinding

    private var rewardAd: RewardedAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRewardAdBinding.inflate(layoutInflater)
        setContentView(binding.root)

        MobileAds.initialize(this)

        loadingAds()

        binding.btnLoadAds.setOnClickListener { handleClickButton() }
    }

    private fun loadingAds() {

        val adRequest = AdRequest.Builder().build()
        binding.btnLoadAds.isEnabled = false
        binding.btnLoadAds.text = "Loading Ads"

        RewardedAd.load(
            this,
            AD_UNIT_ID,
            adRequest,
            object : RewardedAdLoadCallback() {
                override fun onAdFailedToLoad(ad: LoadAdError) {
                    rewardAd = null
                }

                override fun onAdLoaded(ad: RewardedAd) {
                    rewardAd = ad
                    binding.btnLoadAds.isEnabled = true
                    binding.btnLoadAds.text = "Loading successed. Please try"
                    setFullScreenCallBack()
                }
            }
        )
    }

    private fun setFullScreenCallBack() {

        rewardAd?.fullScreenContentCallback = object : FullScreenContentCallback() {

            override fun onAdClicked() {
                Log.d(TAG, "Ads was clicked")
                super.onAdClicked()
            }

            override fun onAdDismissedFullScreenContent() {
                super.onAdDismissedFullScreenContent()
                Log.d(TAG, "Ads was dismissed")
            }

            override fun onAdFailedToShowFullScreenContent(p0: AdError) {
                super.onAdFailedToShowFullScreenContent(p0)
                Log.d(TAG, "Ads fail to show full screen")
            }

            override fun onAdImpression() {
                super.onAdImpression()
                Log.d(TAG, "Ads on impression")
            }

            override fun onAdShowedFullScreenContent() {
                super.onAdShowedFullScreenContent()
                Log.d(TAG, "Ads show full screen success")
            }

        }
    }

    private fun handleClickButton() {
        if (rewardAd != null) {
            rewardAd?.show(
                this, OnUserEarnedRewardListener { rewardItem ->
                    val rewardAmount = rewardItem.amount
                    val rewardType = rewardItem.type
                }
            )
        } else {
            loadingAds()
        }
    }
}