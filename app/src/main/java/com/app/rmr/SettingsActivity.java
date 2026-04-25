package com.app.rmr;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;

public class SettingsActivity extends AppCompatActivity {
    private TextView mZoomView;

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
        initViews();
        initUpdateCheck();
    }

    @SuppressLint("SetTextI18n")
    private void initViews() {
        findViewById(R.id.zoom_btn).setOnClickListener(new ZoomListener(ZoomListener.ZOOM));
        findViewById(R.id.unzoom_btn).setOnClickListener(new ZoomListener(ZoomListener.UNZOOM));

        mZoomView = findViewById(R.id.zoom_view);
        int zoom = getSharedPreferences("zoomPreferences", Context.MODE_PRIVATE)
                .getInt("zoom", 100);
        mZoomView.setText(getString(R.string.zoom) + ": " + zoom + "%");

        String appVersion = Utils.getAppVersion(getBaseContext());
        TextView versionView = findViewById(R.id.appVersion);
        versionView.setText(getString(R.string.app_version)+appVersion);

        String year = String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
        TextView copyrightView = findViewById(R.id.copyright);
        copyrightView.setText("© "+year+" Jason Tantaros\nAll rights reserved.");
    }

    private void initUpdateCheck() {
        WebView webView = findViewById(R.id.update_check_webView);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.endsWith(".apk") || url.endsWith(".html")) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(intent);
                    return true;
                }
                view.loadUrl(url);
                return true;
            }
        });
        WebSettings settings = webView.getSettings();
        // noinspection all
        settings.setJavaScriptEnabled(true);
        StringBuilder urlBuilder = new StringBuilder("https://rebetonia.rf.gd/check_version.php")
                .append("?")
                .append("version=").append(Utils.getAppVersion(getBaseContext()))
                .append("&")
                .append("night=").append(Utils.isNightMode(getBaseContext()) ? 1 : 0);
        Log.d("url-gen", "Generated URL : "+ urlBuilder);
        webView.loadUrl(urlBuilder.toString());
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
            int zoom = getSharedPreferences("zoomPreferences", Context.MODE_PRIVATE)
                    .getInt("zoom", 100);

            if(mAction.equals(ZOOM))   { zoom += 10; }
            if(mAction.equals(UNZOOM)) { zoom -= 10; }

            mZoomView.setText(getString(R.string.zoom)+": " + zoom + "%");
            getSharedPreferences("zoomPreferences", Context.MODE_PRIVATE)
                    .edit()
                    .putInt("zoom", zoom)
                    .apply();
        }
    }
}