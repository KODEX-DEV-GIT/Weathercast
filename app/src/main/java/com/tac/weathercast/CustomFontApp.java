package com.tac.weathercast;

import android.app.Application;


public class CustomFontApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        OverrideFonts.setDefaultFont(this, "MONOSPACE", "fonts/google1.ttf");
        com.google.android.gms.ads.MobileAds.initialize(this, initializationStatus -> {});
    }
}
