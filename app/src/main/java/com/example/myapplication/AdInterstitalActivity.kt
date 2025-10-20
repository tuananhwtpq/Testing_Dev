package com.example.myapplication

import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.databinding.ActivityAdInterstitalBinding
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

class AdInterstitalActivity : AppCompatActivity() {

    companion object {
        private const val AD_UNIT_AD = "ca-app-pub-3940256099942544/1033173712"
        private const val GAME_LENGTH_MILLISECONDS = 3000L
        private const val TAG = "Tuan Anh"

        const val TEST_DEVICE_HASHED_ID = "ABCDEF012345"

    }

    private lateinit var binding: ActivityAdInterstitalBinding
    private val isMobileAdsInitCalled = AtomicBoolean(false)
    private lateinit var googleMobileAdsConsentManager: GoogleMobileAdsConsentManager
    private var interstitialAd: InterstitialAd? = null
    private var countDownTimer: CountDownTimer? = null
    private var gamePaused = false
    private var gameOver = false
    private var adIsLoading: Boolean = false
    private var timerMilliseconds = 0L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdInterstitalBinding.inflate(layoutInflater)
        setContentView(binding.root)

        Log.d(TAG, "Google mobile ads sdk version: " + MobileAds.getVersion())


        googleMobileAdsConsentManager = GoogleMobileAdsConsentManager.getInstance(this)
        googleMobileAdsConsentManager.gatherConsent(this) { consentError ->
            if (consentError != null) {
                Log.w(TAG, "${consentError.errorCode} : ${consentError.message}")
            }

            startGame()

            if (googleMobileAdsConsentManager.canRequestAds) {
                initMobileAdsSdk()
            }

            if (googleMobileAdsConsentManager.isPrivacyOptionsRequired) {
                invalidateOptionsMenu()
            }

        }

        if (googleMobileAdsConsentManager.canRequestAds) {
            initMobileAdsSdk()
        }

        binding.retryButton.visibility = View.INVISIBLE
        binding.retryButton.setOnClickListener { showInterstitial() }

    }

    private fun loadAd() {
        if (adIsLoading || interstitialAd != null) {
            return
        }

        adIsLoading = true

        InterstitialAd.load(
            this,
            AD_UNIT_AD,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Ad as loaded")
                    interstitialAd = ad
                    adIsLoading = false
                    Toast.makeText(this@AdInterstitalActivity, "onAdLoaded()", Toast.LENGTH_SHORT).show()
                }

                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d(TAG, adError.message)
                    interstitialAd = null
                    adIsLoading = false
                    val error =
                        "domain: ${adError.domain}, code: ${adError.code}, " + "message: ${adError.message}"
                    Toast.makeText(
                        this@AdInterstitalActivity, "onAdFailedToLoad() with error: $error",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
        )
    }

    private fun createTimer(milliseconds: Long) {
        countDownTimer?.cancel()

        countDownTimer = object : CountDownTimer(milliseconds, 50) {
            override fun onTick(millisUntilFinished: Long) {
                timerMilliseconds = millisUntilFinished
                binding.timer.text = "seconds remaining: ${millisUntilFinished / 1000 + 1}"
            }

            override fun onFinish() {
                gameOver = true
                binding.timer.text = "Done"
                binding.retryButton.visibility = View.VISIBLE
            }
        }

        countDownTimer?.start()
    }

    private fun resumeGame() {
        if (gameOver || !gamePaused) return
        createTimer(timerMilliseconds)
        gamePaused = true
    }

    private fun pauseGame() {

        if(gameOver || gamePaused){
            return
        }
        countDownTimer?.cancel()
        gamePaused = true
    }

    override fun onResume() {
        super.onResume()
        resumeGame()
    }

    override fun onPause() {
        super.onPause()
        pauseGame()
    }

    private fun showInterstitial() {
        if (interstitialAd != null){
            interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback(){
                override fun onAdDismissedFullScreenContent() {

                    Log.d(TAG, "AD was dismissed")

                    interstitialAd = null
                }

                override fun onAdFailedToShowFullScreenContent(adsError: AdError) {

                    Log.d(TAG, "Ad failed to show")

                    interstitialAd = null
                }

                override fun onAdShowedFullScreenContent() {
                    Log.d(TAG, "Ad show full screen content")
                }

                override fun onAdImpression() {
                    Log.d(TAG, "Ad recorded an impression")
                }

                override fun onAdClicked() {
                    Log.d(TAG, "Ad wa clicked")
                }

            }
            interstitialAd?.show(this)

        } else {
            startGame()
            if (googleMobileAdsConsentManager.canRequestAds){
                loadAd()
            }
        }
    }

    private fun initMobileAdsSdk() {
        if (isMobileAdsInitCalled.getAndSet(true)) return

        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder().setTestDeviceIds(listOf(TEST_DEVICE_HASHED_ID)).build()
        )

        CoroutineScope(Dispatchers.IO).launch {
            MobileAds.initialize(this@AdInterstitalActivity){
                runOnUiThread {
                    loadAd()
                }
            }
        }
    }

    private fun startGame() {
        binding.retryButton.visibility = View.INVISIBLE
        createTimer(GAME_LENGTH_MILLISECONDS)
        gamePaused = false
        gameOver = false
    }
}