package com.app.rmr;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.JsResult;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.app.rmr.util.Greeter;
import com.app.rmr.util.URLManager;
import com.app.rmr.util.Utils;
import com.google.firebase.messaging.FirebaseMessaging;

/**
 * The main entry point of the application.
 * Hosts a WebView to display the request management interface and handles FCM topic subscriptions.
 */
public class MainActivity extends AppCompatActivity {
    private WebView mWebView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        FirebaseMessaging.getInstance().subscribeToTopic("band")
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Log.d("FCM", "Subscribed to band topic");
                    }
                });
        setContentView(R.layout.activity_main);
        if(getSharedPreferences("style", Context.MODE_PRIVATE).getBoolean("fullscreen", false)) {
            WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
            controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
            controller.hide(WindowInsetsCompat.Type.systemBars());
        } else {
            ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }
        initWebView(Utils.calculate(getIntent(), intent -> intent.hasExtra("highlight")));
        initRefreshListener();

        Intent settingsIntent = new Intent(getBaseContext(), SettingsActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        findViewById(R.id.show_settings).setOnClickListener(v ->
                        getBaseContext().startActivity(settingsIntent));

        new Greeter().greet(this);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            askForPermissions();
        }
    }

    @RequiresApi(api = Build.VERSION_CODES.TIRAMISU)
    private void askForPermissions() {
        if (checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED)
            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1000);
    }

    private void initRefreshListener() {
        View.OnClickListener refreshListener = new RefreshListener();
        findViewById(R.id.refresh_btn).setOnClickListener(refreshListener);
        findViewById(R.id.refresh_img_btn).setOnClickListener(refreshListener);
    }

    private void initWebView(boolean highlight) {
        Log.d("launch", "Launching main activity with intent action highlight = "+highlight);
        mWebView = findViewById(R.id.web_view);
        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                view.loadUrl(request.getUrl().toString());
                return true;
            }
        });
        mWebView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onJsConfirm(WebView view, String url, String message, JsResult result) {
                new AlertDialog.Builder(MainActivity.this)
                        .setMessage(message)
                        .setPositiveButton("OK", (dialog, which) -> result.confirm())
                        .setNegativeButton("Cancel", (dialog, which) -> result.cancel())
                        .show();
                return true;
            }
        });

        WebSettings settings = mWebView.getSettings();
        // noinspection ALL
        settings.setJavaScriptEnabled(true);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        settings.setSupportZoom(false);

        int zoom = getSharedPreferences("zoomPreferences", Context.MODE_PRIVATE).getInt("zoom", 100);
        settings.setTextZoom(zoom);
        mWebView.loadUrl(URLManager.getUrl(getBaseContext(), highlight));
    }

    @Override
    protected void onResume() {
        super.onResume();
        int zoom = getSharedPreferences("zoomPreferences", Context.MODE_PRIVATE).getInt("zoom", 100);
        mWebView.getSettings().setTextZoom(zoom);
        mWebView.loadUrl(URLManager.getUrl(this, false));

        ViewGroup viewGroup = findViewById(R.id.top_layout);
        TypedValue typedValue = new TypedValue();
        getTheme().resolveAttribute(android.R.attr.colorBackground, typedValue, true);
        int defaultColor = typedValue.data;
        if(getSharedPreferences("style", Context.MODE_PRIVATE).getBoolean("use_monochrome", false)) {
            viewGroup.setBackgroundColor(Color.parseColor(
                    "#"+getSharedPreferences("style", Context.MODE_PRIVATE).getString("bc", Utils.colorAndroidToHex(defaultColor))
            ));
        } else {
            viewGroup.setBackgroundColor(defaultColor);
        }
    }

    private final class RefreshListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            Toast.makeText(getBaseContext(), R.string.refreshing  , Toast.LENGTH_SHORT).show();
            mWebView.loadUrl(URLManager.getUrl(getBaseContext(), false));
            //mWebView.reload();
        }
    }
}