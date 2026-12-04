package br.com.universalbuild.core.ads

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.google.android.libraries.ads.mobile.sdk.nativead.MediaView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView

internal data class NativeAdCard(
    val surface: Int,
    val foreground: Int,
    val outline: Int,
    val primary: Int,
    val onPrimary: Int
)

internal fun createNativeCard(context: Context, ad: NativeAd): NativeAdView {
    val view = LayoutInflater.from(context).inflate(R.layout.ub_native_ad, null) as NativeAdView
    view.headlineView = view.bindText(R.id.ub_native_headline, ad.headline)
    view.bodyView = view.bindText(R.id.ub_native_body, ad.body)
    view.advertiserView = view.bindText(R.id.ub_native_advertiser, ad.advertiser)
    view.callToActionView = view.bindText(R.id.ub_native_cta, ad.callToAction)
    view.priceView = view.bindText(R.id.ub_native_price, ad.price)
    view.storeView = view.bindText(R.id.ub_native_store, ad.store)
    view.starRatingView = view.bindText(R.id.ub_native_rating, ad.starRating?.toString())
    val icon = view.findViewById<ImageView>(R.id.ub_native_icon)
    icon.setImageDrawable(ad.icon?.drawable)
    icon.visibility = if (ad.icon == null) View.GONE else View.VISIBLE
    view.iconView = icon
    val media = view.findViewById<MediaView>(R.id.ub_native_media)
    media.imageScaleType = ImageView.ScaleType.FIT_CENTER
    view.registerNativeAd(ad, media)
    return view
}

private fun NativeAdView.bindText(id: Int, value: String?): TextView {
    return findViewById<TextView>(id).apply {
        text = value
        visibility = if (value.isNullOrBlank()) View.GONE else View.VISIBLE
    }
}

internal fun styleNativeCard(view: NativeAdView, colors: NativeAdCard) {
    val density = view.resources.displayMetrics.density
    view.background = GradientDrawable().apply {
        setColor(colors.surface)
        setStroke(density.toInt().coerceAtLeast(1), colors.outline)
        cornerRadius = 12 * density
    }
    listOf(
        R.id.ub_native_label,
        R.id.ub_native_headline,
        R.id.ub_native_body,
        R.id.ub_native_advertiser,
        R.id.ub_native_price,
        R.id.ub_native_store,
        R.id.ub_native_rating
    ).forEach { view.findViewById<TextView>(it).setTextColor(colors.foreground) }
    view.findViewById<TextView>(R.id.ub_native_cta).apply {
        setTextColor(colors.onPrimary)
        background = GradientDrawable().apply {
            setColor(colors.primary)
            cornerRadius = 8 * density
        }
    }
}
