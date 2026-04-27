package com.tac.weathercast;

import android.app.Application;

import com.anythink.core.api.ATSDK;
import com.facebook.ads.AudienceNetworkAds;


public class CustomFontApp extends Application {
//    String APP_ID = "h69c0ea72e9d18";
//    String APP_KEY = "a5ce018de1bb4b2c5ce1a0a353000d33d";

    //    Weathercast
//    facebook_app_id:890428060656429
//    facebook_client_token:7cb4689cd0bdfabf38b340b48953a9b1
//    APP_ID:h69c0ea72e9d18
//    APP_KEY:a5ce018de1bb4b2c5ce1a0a353000d33d
//    Email:ZORaupz2a@yeah.net
    @Override
    public void onCreate() {
        super.onCreate();
        OverrideFonts.setDefaultFont(this, "MONOSPACE", "fonts/google1.ttf");
        com.google.android.gms.ads.MobileAds.initialize(this, initializationStatus -> {
        });

//        AudienceNetworkAds.initialize(this);
//
//        ATSDK.init(this, APP_ID, APP_KEY);
    }
}
