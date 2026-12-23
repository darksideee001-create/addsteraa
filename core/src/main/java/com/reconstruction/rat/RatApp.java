package com.reconstruction.rat;

import android.app.Application;

import com.reconstruction.rat.persistence.Persistence;
import com.reconstruction.rat.util.Logx;

public class RatApp extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        Logx.d("application created");
        try {
            Persistence.bootstrap(this);
        } catch (Exception e) {
            Logx.e("app bootstrap: " + e.getMessage());
        }
    }
}
