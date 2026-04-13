package com.app.rmr;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SettingsActivity extends AppCompatActivity {
    private TextView mZoomView;

    @SuppressLint("SetTextI18n")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        findViewById(R.id.zoom_btn).setOnClickListener(new ZoomListener(ZoomListener.ZOOM));
        findViewById(R.id.unzoom_btn).setOnClickListener(new ZoomListener(ZoomListener.UNZOOM));
        mZoomView = findViewById(R.id.zoom_view);
        mZoomView.setText(getString(R.string.zoom) + ": " + getSharedPreferences("zoomPreferences", Context.MODE_PRIVATE)
                .getInt("zoom", 100)+"%");

        initUpdateCheck();
    }

    private void initUpdateCheck() {
        WebView webView = findViewById(R.id.update_check_webView);
        WebSettings settings = webView.getSettings();
        // noinspection all
        settings.setJavaScriptEnabled(true);
        StringBuilder urlBuilder = new StringBuilder("https://rebetonia.rf.gd/check_version.php")
                .append("?")
                .append("version=").append(getAppVersion())
                .append("&")
                .append("night=").append(Utils.isNightMode(getBaseContext()) ? 1 : 0);
        Log.d("url-gen", "Generated URL : "+ urlBuilder);
        webView.loadUrl(urlBuilder.toString());
    }

    private String getAppVersion() {
        try {
            PackageManager packageManager = getPackageManager();
            PackageInfo packageInfo = packageManager.getPackageInfo(getPackageName(), 0);
            return packageInfo.versionName;
        } catch (Exception e) {
            return "0.0";
        }
    }

    private final class ZoomListener implements View.OnClickListener {
        public static final String ZOOM   = "zoom";
        public static final String UNZOOM = "unzoom";

        private final String mAction;

        public ZoomListener(String action) {
            mAction = action;
        }

        @SuppressLint("SetTextI18n")
        @Override
        public void onClick(View v) {
            //int zoom = mWebView.getSettings().getTextZoom();
            int zoom = getSharedPreferences("zoomPreferences", Context.MODE_PRIVATE)
                    .getInt("zoom", 100); // 100 is the default
            if(mAction.equals(ZOOM))   { zoom += 10; }
            if(mAction.equals(UNZOOM)) { zoom -= 10; }
            mZoomView.setText(getString(R.string.zoom)+": " + zoom + "%");

            //mWebView.getSettings().setTextZoom(zoom);
            getSharedPreferences("zoomPreferences", Context.MODE_PRIVATE)
                    .edit()
                    .putInt("zoom", zoom)
                    .apply();
        }
    }
}