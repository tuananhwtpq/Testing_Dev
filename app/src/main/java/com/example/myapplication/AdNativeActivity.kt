package com.example.myapplication

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myapplication.databinding.ActivityAdNativeBinding
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdOptions

class AdNativeActivity : AppCompatActivity() {

    companion object {
        private val AD_UNIT_ID = "ca-app-pub-3940256099942544/2247696110"
        private const val SIMPLE_TEMPLATE_ID = "12387226"
        private const val TAG = "Tuan Anh"

        const val TEST_DEVICE_HASED_ID = "ABCDEF012345"
    }

    private lateinit var binding: ActivityAdNativeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdNativeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val adLoader = AdLoader.Builder(this, AD_UNIT_ID)
            .forNativeAd { nativeAd: NativeAd ->



            }
            .withAdListener(
                object : AdListener() {
                    override fun onAdFailedToLoad(p0: LoadAdError) {
                        super.onAdFailedToLoad(p0)
                    }

                    override fun onAdLoaded() {
                        super.onAdLoaded()
                    }

                    override fun onAdClosed() {
                        super.onAdClosed()
                    }
                }
            )
            .withNativeAdOptions(NativeAdOptions.Builder().build())
            .build()

        adLoader.loadAd(AdRequest.Builder().build())
    }
}