package com.example.myapplication

import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.VIEW_MODEL_STORE_OWNER_KEY
import com.example.myapplication.databinding.ActivityAdsNativeBinding
import com.example.myapplication.databinding.AdSimpleCustomTemplateBinding
import com.example.myapplication.databinding.AdUnifiedBinding
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdLoader
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.VideoController
import com.google.android.gms.ads.VideoOptions
import com.google.android.gms.ads.admanager.AdManagerAdRequest
import com.google.android.gms.ads.nativead.MediaView
import com.google.android.gms.ads.nativead.NativeAd
import com.google.android.gms.ads.nativead.NativeAdAssetNames
import com.google.android.gms.ads.nativead.NativeAdOptions
import com.google.android.gms.ads.nativead.NativeCustomFormatAd
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.Locale
import java.util.concurrent.atomic.AtomicBoolean

class AdsNativeActivity : AppCompatActivity() {

    companion object {
        private val AD_UNIT_ID = "/21775744923/example/native"
        private const val SIMPLE_TEMPLATE_ID = "12387226"
        private const val TAG = "Tuan Anh"

        const val TEST_DEVICE_HASED_ID = "ABCDEF012345"
    }

    private lateinit var binding: ActivityAdsNativeBinding

    private val isMobileAdsInitCalled = AtomicBoolean(false)
    private lateinit var googleMobileAdsConsentManager: GoogleMobileAdsConsentManager
    private lateinit var customTemplateBinding: AdSimpleCustomTemplateBinding
    private var currentNativeAd: NativeAd? = null
    private var currentCustomFormatAd: NativeCustomFormatAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdsNativeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        googleMobileAdsConsentManager =
            GoogleMobileAdsConsentManager.getInstance(applicationContext)
        googleMobileAdsConsentManager.gatherConsent(this) { consentError ->
            if (consentError != null) {
                Log.w(TAG, "${consentError.errorCode} ${consentError.message}")
            }

            if (googleMobileAdsConsentManager.canRequestAds) {
                binding.refreshButton.visibility = View.VISIBLE
                initMobileAdsSdk()
            }
        }

        if (googleMobileAdsConsentManager.canRequestAds) {
            initMobileAdsSdk()
        }

        binding.refreshButton.setOnClickListener {
            if (googleMobileAdsConsentManager.canRequestAds) {
                refreshAd(
                    binding.nativeadsCheckbox.isChecked,
                    binding.customtemplateCheckbox.isChecked
                )
            }
        }

    }

    private fun populateNativbeAdView(
        nativeAd: NativeAd,
        unifiedAdUnifiedBinding: AdUnifiedBinding
    ) {
        val nativeAdView = unifiedAdUnifiedBinding.root

        nativeAdView.mediaView = unifiedAdUnifiedBinding.adMedia

        nativeAdView.headlineView = unifiedAdUnifiedBinding.adHeadline
        nativeAdView.bodyView = unifiedAdUnifiedBinding.adBody
        nativeAdView.callToActionView = unifiedAdUnifiedBinding.adCallToAction
        nativeAdView.iconView = unifiedAdUnifiedBinding.adAppIcon
        nativeAdView.priceView = unifiedAdUnifiedBinding.adPrice
        nativeAdView.starRatingView = unifiedAdUnifiedBinding.adStars
        nativeAdView.storeView = unifiedAdUnifiedBinding.adStore
        nativeAdView.advertiserView = unifiedAdUnifiedBinding.adAdvertiser

        unifiedAdUnifiedBinding.adHeadline.text = nativeAd.headline
        nativeAd.mediaContent?.let { unifiedAdUnifiedBinding.adMedia.setMediaContent(it) }

        if (nativeAd.body == null) {
            unifiedAdUnifiedBinding.adBody.visibility = View.INVISIBLE
        } else {
            unifiedAdUnifiedBinding.adBody.visibility = View.VISIBLE
            unifiedAdUnifiedBinding.adBody.text = nativeAd.body
        }

        if (nativeAd.callToAction == null) {
            unifiedAdUnifiedBinding.adCallToAction.visibility = View.INVISIBLE
        } else {
            unifiedAdUnifiedBinding.adCallToAction.visibility = View.VISIBLE
            unifiedAdUnifiedBinding.adCallToAction.text = nativeAd.callToAction
        }

        if (nativeAd.icon == null) {
            unifiedAdUnifiedBinding.adAppIcon.visibility = View.GONE
        } else {
            unifiedAdUnifiedBinding.adAppIcon.setImageDrawable(nativeAd.icon?.drawable)
            unifiedAdUnifiedBinding.adAppIcon.visibility = View.VISIBLE
        }

        if (nativeAd.price == null) {
            unifiedAdUnifiedBinding.adPrice.visibility = View.INVISIBLE
        } else {
            unifiedAdUnifiedBinding.adPrice.visibility = View.VISIBLE
            unifiedAdUnifiedBinding.adPrice.text = nativeAd.price
        }

        if (nativeAd.store == null) {
            unifiedAdUnifiedBinding.adStore.visibility = View.INVISIBLE
        } else {
            unifiedAdUnifiedBinding.adStore.visibility = View.VISIBLE
            unifiedAdUnifiedBinding.adStore.text = nativeAd.store
        }

        if (nativeAd.starRating == null) {
            unifiedAdUnifiedBinding.adStars.visibility = View.INVISIBLE
        } else {
            unifiedAdUnifiedBinding.adStars.rating = nativeAd.starRating!!.toFloat()
            unifiedAdUnifiedBinding.adStars.visibility = View.VISIBLE
        }

        if (nativeAd.advertiser == null) {
            unifiedAdUnifiedBinding.adAdvertiser.visibility = View.INVISIBLE
        } else {
            unifiedAdUnifiedBinding.adAdvertiser.text = nativeAd.advertiser
            unifiedAdUnifiedBinding.adAdvertiser.visibility = View.VISIBLE
        }

        nativeAdView.setNativeAd(nativeAd)

        val mediaContent = nativeAd.mediaContent

        if (mediaContent != null && mediaContent.hasVideoContent()) {
            val videoController = mediaContent.videoController
            binding.videostatusText.text =
                String.format(
                    Locale.getDefault(),
                    "Video staus: Ad contains a %.2f:1 video asset.",
                    mediaContent.aspectRatio
                )

            videoController?.videoLifecycleCallbacks =
                object : VideoController.VideoLifecycleCallbacks() {
                    override fun onVideoEnd() {
                        binding.refreshButton.isEnabled = true
                        binding.videostatusText.text = "Video status: Video playback has ended"
                        super.onVideoEnd()
                    }
                }
        } else {
            binding.videostatusText.text = "Video status: Ad does not contain a video asset"
            binding.refreshButton.isEnabled = true
        }
    }

    private fun populateSimpleTemplateAdView(nativeCustomFormatAd: NativeCustomFormatAd) {
        customTemplateBinding.simplecustomHeadline.text = nativeCustomFormatAd.getText("Headline")
        customTemplateBinding.simplecustomCaption.text = nativeCustomFormatAd.getText("Caption")

        val videoController = nativeCustomFormatAd.mediaContent?.videoController

        if (videoController != null) {
            videoController.videoLifecycleCallbacks =
                object : VideoController.VideoLifecycleCallbacks() {
                    override fun onVideoEnd() {

                        binding.refreshButton.isEnabled = true
                        binding.videostatusText.text = "Video status: Video playback has ended"
                        super.onVideoEnd()
                    }
                }
        }

        val adChoicesKey = NativeAdAssetNames.ASSET_ADCHOICES_CONTAINER_VIEW
        val adChoiseAsset = nativeCustomFormatAd.getImage(adChoicesKey)
        if (adChoicesKey == null) {
            customTemplateBinding.simplecustomAdchoices.visibility = View.GONE
        } else {
            //customTemplateBinding.simplecustomAdchoices.setImageDrawable()
            customTemplateBinding.simplecustomAdchoices.visibility = View.VISIBLE
            customTemplateBinding.simplecustomAdchoices.setOnClickListener {
                nativeCustomFormatAd.performClick(adChoicesKey)
            }
        }

        val mediaContent = nativeCustomFormatAd.mediaContent

        if (mediaContent != null && mediaContent.hasVideoContent()) {
            val mediaView = MediaView(this)
            mediaView.mediaContent = mediaContent
            customTemplateBinding.simplecustomMediaPlaceholder.addView(mediaView)
            binding.videostatusText.text =
                String.format(Locale.getDefault(), "Video status: Ad contains a video asset.")
        } else {
            val mainImage = ImageView(this)
            mainImage.adjustViewBounds = true
            mainImage.setImageDrawable(nativeCustomFormatAd.getImage("MainImage")?.drawable)

            mainImage.setOnClickListener { nativeCustomFormatAd.performClick("MainImage") }
            customTemplateBinding.simplecustomMediaPlaceholder.addView(mainImage)
            binding.refreshButton.isEnabled = true
            binding.videostatusText.text = "Video status: Ad does not contain a video asset."
        }


    }

    private fun refreshAd(requestNativeAds: Boolean, requestCustomTemplateAds: Boolean) {
        if (!requestNativeAds && !requestCustomTemplateAds) {
            Toast.makeText(
                this,
                "At least one ad format must be checked to request an ad.",
                Toast.LENGTH_SHORT,
            )
                .show()
            return
        }
        binding.refreshButton.isEnabled = true

        val builder = AdLoader.Builder(this, AD_UNIT_ID)
        if (requestNativeAds) {
            builder.forNativeAd { nativeAd ->
                // If this callback occurs after the activity is destroyed, you must call
                // destroy and return or you may get a memory leak.
                var activityDestroyed = false
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                    activityDestroyed = isDestroyed
                }
                if (activityDestroyed || isFinishing || isChangingConfigurations) {
                    nativeAd.destroy()
                    return@forNativeAd
                }
                // You must call destroy on old ads when you are done with them,
                // otherwise you will have a memory leak.
                currentNativeAd?.destroy()
                currentNativeAd = nativeAd
                val unifiedAdBinding = AdUnifiedBinding.inflate(layoutInflater)
                populateNativbeAdView(nativeAd, unifiedAdBinding)
                binding.adFrame.removeAllViews()
                binding.adFrame.addView(unifiedAdBinding.root)
            }
        }

        if (requestCustomTemplateAds) {
            builder.forCustomFormatAd(
                SIMPLE_TEMPLATE_ID,
                { ad: NativeCustomFormatAd ->
                    // If this callback occurs after the activity is destroyed, you must call
                    // destroy and return or you may get a memory leak.
                    var activityDestroyed = false
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
                        activityDestroyed = isDestroyed
                    }
                    if (activityDestroyed || isFinishing || isChangingConfigurations) {
                        ad.destroy()
                        return@forCustomFormatAd
                    }
                    // You must call destroy on old ads when you are done with them,
                    // otherwise you will have a memory leak.
                    currentCustomFormatAd?.destroy()
                    currentCustomFormatAd = ad
                    customTemplateBinding = AdSimpleCustomTemplateBinding.inflate(layoutInflater)
                    populateSimpleTemplateAdView(ad)
                    binding.adFrame.removeAllViews()
                    binding.adFrame.addView(customTemplateBinding.root)
                },
                { ad: NativeCustomFormatAd, s: String ->
                    Toast.makeText(
                        this@AdsNativeActivity,
                        "A custom click has occurred in the simple template",
                        Toast.LENGTH_SHORT,
                    )
                        .show()
                },
            )
        }

        val videoOptions =
            VideoOptions.Builder().setStartMuted(binding.startMutedCheckbox.isChecked).build()

        val adOptions = NativeAdOptions.Builder().setVideoOptions(videoOptions).build()

        builder.withNativeAdOptions(adOptions)

        val adLoader =
            builder
                .withAdListener(
                    object : AdListener() {
                        override fun onAdFailedToLoad(loadAdError: LoadAdError) {
                            binding.refreshButton.isEnabled = true
                            val error =
                                """"
            domain: ${loadAdError.domain}, code: ${loadAdError.code}, message: ${loadAdError.message}
          """
                            Toast.makeText(
                                this@AdsNativeActivity,
                                "Failed to load native ad with error $error",
                                Toast.LENGTH_SHORT,
                            )
                                .show()
                        }
                    }
                )
                .build()

        adLoader.loadAd(AdManagerAdRequest.Builder().build())

        binding.videostatusText.text = ""
    }

    private fun initMobileAdsSdk() {
        if (isMobileAdsInitCalled.getAndSet(true)) {
            return
        }

        // Set your test devices.
        MobileAds.setRequestConfiguration(
            RequestConfiguration.Builder().setTestDeviceIds(listOf(TEST_DEVICE_HASED_ID)).build()
        )

        CoroutineScope(Dispatchers.IO).launch {
            // Initialize the Google Mobile Ads SDK on a background thread.
            MobileAds.initialize(this@AdsNativeActivity) {}
            runOnUiThread {
                // Load an ad on the main thread.
                refreshAd(
                    binding.nativeadsCheckbox.isChecked,
                    binding.customtemplateCheckbox.isChecked,
                )
            }
        }
    }
}