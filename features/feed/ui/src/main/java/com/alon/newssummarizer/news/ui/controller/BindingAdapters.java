package com.alon.newssummarizer.news.ui.controller;

import android.view.View;
import android.widget.ImageView;
import androidx.databinding.BindingAdapter;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions;

public class BindingAdapters {

    /**
     * Custom adapter for 'imageUrl' that loads an image from a URL into an ImageView using Glide.
     */
    @BindingAdapter("imageUrl")
    public static void imageUrl(ImageView view, String url) {
        if (url != null && !url.isEmpty()) {
            Glide.with(view.getContext())
                .load(url)
                .transition(DrawableTransitionOptions.withCrossFade())
                .into(view);
        }
    }

    /**
     * Custom adapter for 'android:enabled' that also adjusts alpha for better visual feedback.
     */
    @BindingAdapter("android:enabled")
    public static void setEnabled(View view, boolean enabled) {
        view.setEnabled(enabled);
        view.setAlpha(enabled ? 1.0f : 0.38f); // Material 3 disabled alpha
    }
}
