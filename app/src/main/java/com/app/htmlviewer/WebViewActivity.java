package com.app.htmlviewer;

import android.os.Bundle;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;

public class WebViewActivity extends AppCompatActivity {
    private WebView webView;
    private Boolean hasWebView = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview);

        // Make sure to destroy old web view
        if (hasWebView) {
            destroyWebView();
        }

        webView = findViewById(R.id.webView);

        Button closeButton = findViewById(R.id.closeButton);

        // Enable JavaScript
        WebSettings webSettings = webView.getSettings();
        webSettings.setJavaScriptEnabled(true);
        webSettings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW); // Allow mixed content

        webView.setWebViewClient(new WebViewClient());

        String htmlContent = getIntent().getStringExtra("HTML_CONTENT");

        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null);

        closeButton.setOnClickListener(v -> finish());

        hasWebView = true;
    }

    private void destroyWebView() {
        // // Clear cache and history
        // webView.clearCache(true);
        // webView.clearHistory();

        // Clear the WebView to free up memory
        webView.destroy();

        hasWebView = false;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        destroyWebView();
    }
}
