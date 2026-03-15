package com.tac.weathercast;

import android.app.Application;


public class CustomFontApp extends Application {
//    String APP_ID = "h69b3b98045e6e";
//    String APP_KEY = "a753dbf78c40ba7dddf734b877d663fce";

    @Override
    public void onCreate() {
        super.onCreate();
        OverrideFonts.setDefaultFont(this, "MONOSPACE", "fonts/google1.ttf");
        com.google.android.gms.ads.MobileAds.initialize(this, initializationStatus -> {
        });

//        AudienceNetworkAds.initialize(this);
//// TopOn init
//        ATSDK.init(this, APP_ID, APP_KEY);
    }
}
