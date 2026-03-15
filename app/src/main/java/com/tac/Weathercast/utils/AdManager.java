package com.tac.Weathercast.utils;

import android.app.Activity;
import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;

public class AdManager {
    private static final String TAG = "AdManager";
    private static final int AD_FREQUENCY = 3;

    private static AdManager instance;
    private InterstitialAd mInterstitialAd;
    private int actionCount = 0;

    private AdManager() {
    }

    public static synchronized AdManager getInstance() {
        if (instance == null) {
            instance = new AdManager();
        }
        return instance;
    }

    public void loadInterstitialAd(Context context) {
        if (mInterstitialAd != null) {
            return;
        }

        String adUnitId = context.getString(com.tac.Weathercast.R.string.admob_interstitial_id);

        AdRequest adRequest = new AdRequest.Builder().build();
        InterstitialAd.load(context, adUnitId, adRequest,
                new InterstitialAdLoadCallback() {
                    @Override
                    public void onAdLoaded(@NonNull InterstitialAd interstitialAd) {
                        mInterstitialAd = interstitialAd;
                        Log.i(TAG, "InterstitialAd loaded.");

                        mInterstitialAd.setFullScreenContentCallback(new FullScreenContentCallback() {
                            @Override
                            public void onAdDismissedFullScreenContent() {
                                Log.d(TAG, "Ad was dismissed.");
                                mInterstitialAd = null;
                                loadInterstitialAd(context);
                            }

                            @Override
                            public void onAdFailedToShowFullScreenContent(@NonNull AdError adError) {
                                Log.d(TAG, "Ad failed to show.");
                                mInterstitialAd = null;
                            }

                            @Override
                            public void onAdShowedFullScreenContent() {
                                Log.d(TAG, "Ad showed fullscreen content.");
                            }
                        });
                    }

                    @Override
                    public void onAdFailedToLoad(@NonNull LoadAdError loadAdError) {
                        Log.i(TAG, "InterstitialAd failed to load: " + loadAdError.getMessage());
                        mInterstitialAd = null;
                    }
                });
    }

    public void showInterstitialAd(Activity activity) {
        actionCount++;
        if (actionCount >= AD_FREQUENCY) {
            if (mInterstitialAd != null) {
                mInterstitialAd.show(activity);
                actionCount = 0;
            } else {
                Log.d(TAG, "The interstitial ad wasn't ready yet.");
                loadInterstitialAd(activity);
            }
        }
    }
}
