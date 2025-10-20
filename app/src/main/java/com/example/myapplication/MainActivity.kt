package com.example.myapplication

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import com.example.myapplication.databinding.ActivityMainBinding
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean


//region AD INTERSTITAL
class MainActivity : AppCompatActivity() {

    companion object {
        private val AD_UNIT_ID = "/21775744923/example/native"
        private const val SIMPLE_TEMPLATE_ID = "12387226"
        private const val TAG = "Tuan Anh"

        const val TEST_DEVICE_HASED_ID = "ABCDEF012345"
    }


    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnAdsInterstital.setOnClickListener { navigateToActivity(AdsInterstitalActivity()) }
        binding.btnAdsBanner.setOnClickListener { navigateToActivity(AdBannerActivity()) }
        binding.btnAdsNative.setOnClickListener { navigateToActivity(AdsNativeActivity()) }
        binding.btnAdsRewarded.setOnClickListener { navigateToActivity(RewardAdActivity()) }

    }

    private fun navigateToActivity(activity: Activity) {
        val intent = Intent(this, activity::class.java)
        startActivity(intent)
    }


}

