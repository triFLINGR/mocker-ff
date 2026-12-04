package com.example.locationsimulation;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;

public class MainActivity extends Activity {
    private FrameLayout root;
    private WebView browser;
    private EditText address;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        root = new FrameLayout(this);
        WebView view = new WebView(this);
        WebSettings settings = view.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        view.addJavascriptInterface(new BrowserBridge(), "AndroidBrowser");
        view.loadUrl("file:///android_asset/map.html");
        root.addView(view, new FrameLayout.LayoutParams(-1, -1));
        setContentView(root);
    }

    private void openBrowser(String rawUrl) {
        if (browser == null) {
            browser = new WebView(this);
            WebSettings settings = browser.getSettings();
            settings.setJavaScriptEnabled(true);
            settings.setDomStorageEnabled(true);
            browser.setWebViewClient(new WebViewClient());

            LinearLayout panel = new LinearLayout(this);
            panel.setOrientation(LinearLayout.VERTICAL);
            panel.setBackgroundColor(Color.WHITE);

            LinearLayout toolbar = new LinearLayout(this);
            toolbar.setGravity(Gravity.CENTER_VERTICAL);
            toolbar.setPadding(8, 8, 8, 8);
            toolbar.setBackgroundColor(Color.rgb(13, 19, 27));
            address = new EditText(this);
            address.setSingleLine(true);
            address.setTextColor(Color.WHITE);
            address.setHintTextColor(Color.LTGRAY);
            address.setHint("https://...");
            Button go = new Button(this);
            go.setText("Mergi");
            Button close = new Button(this);
            close.setText("Hartă");
            toolbar.addView(address, new LinearLayout.LayoutParams(0, -2, 1));
            toolbar.addView(go, new LinearLayout.LayoutParams(-2, -2));
            toolbar.addView(close, new LinearLayout.LayoutParams(-2, -2));
            panel.addView(toolbar, new LinearLayout.LayoutParams(-1, -2));
            panel.addView(browser, new LinearLayout.LayoutParams(-1, 0, 1));
            root.addView(panel, new FrameLayout.LayoutParams(-1, -1));
            go.setOnClickListener(v -> navigateBrowser());
            address.setOnEditorActionListener((v, actionId, event) -> { navigateBrowser(); return true; });
            close.setOnClickListener(v -> closeBrowser());
        }
        browser.setVisibility(View.VISIBLE);
        address.setText(rawUrl);
        navigateBrowser();
    }

    private void navigateBrowser() {
        String url = address.getText().toString().trim();
        if (!url.matches("^[a-zA-Z][a-zA-Z0-9+.-]*://.*$")) url = "https://" + url;
        address.setText(url);
        browser.loadUrl(url);
    }

    private void closeBrowser() {
        if (browser != null) browser.setVisibility(View.GONE);
    }

    private final class BrowserBridge {
        @JavascriptInterface public void open(String url) { runOnUiThread(() -> openBrowser(url)); }
        @JavascriptInterface public void close() { runOnUiThread(MainActivity.this::closeBrowser); }
    }
}
