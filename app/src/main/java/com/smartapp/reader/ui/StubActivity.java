package com.smartapp.reader.ui;

import android.app.Activity;
import android.os.Bundle;
import android.util.Log;

public class StubActivity extends Activity {

    private static final String TAG = "DexLoader";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "stub activity started");
        finish();
    }
}
