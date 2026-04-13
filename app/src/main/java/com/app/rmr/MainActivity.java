package com.app.rmr;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.firebase.messaging.FirebaseMessaging;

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
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // noinspection all
        initWebView(Utils.calculate(getIntent(), intent -> intent.getAction().equals("highlight")));
        initRefreshListener();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            askForPermissions();
        }
//        else {
//            if (!getSharedPreferences("warning", Context.MODE_PRIVATE)
//                    .getBoolean("notificationWarningShown", false)) {
//
//                new AlertDialog.Builder(getBaseContext())
//                        .setTitle(R.string.notifications_may_not_work)
//                        .setMessage(R.string.notification_warning)
//                        .show();
//
//                getSharedPreferences("warning", Context.MODE_PRIVATE)
//                        .edit()
//                        .putBoolean("notificationWarningShown", true)
//                        .apply();
//            }
//        }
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
        findViewById(R.id.zoom_btn).setOnClickListener(new ZoomListener(ZoomListener.ZOOM));
        findViewById(R.id.unzoom_btn).setOnClickListener(new ZoomListener(ZoomListener.UNZOOM));
    }

    private void initWebView(boolean highlight) {
        mWebView = findViewById(R.id.web_view);
        mWebView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                view.loadUrl(request.getUrl().toString());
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
        //mWebView.reload();
    }

    private static final class URLManager {
        public static String getUrl(Context context, boolean highlight) {
            String url = "https://rebetonia.rf.gd/admin-09fio23r09fJF093L.php";
            if(Utils.isNightMode(context)) {
                url = url + "?night=1";
            }
            if(highlight) {
                url = url + "&highlight=1";
            }
            return url;
        }

        private URLManager() {
        }
    }

    private final class RefreshListener implements View.OnClickListener {
        @Override
        public void onClick(View v) {
            Toast.makeText(getBaseContext(), "Refreshing...", Toast.LENGTH_SHORT).show();
            mWebView.loadUrl(URLManager.getUrl(getBaseContext(), false));
            //mWebView.reload();
        }
    }

    private final class ZoomListener implements View.OnClickListener {
        public static final String ZOOM   = "zoom";
        public static final String UNZOOM = "unzoom";

        private final String mAction;

        public ZoomListener(String action) {
            mAction = action;
        }

        @Override
        public void onClick(View v) {
            int zoom = mWebView.getSettings().getTextZoom();
            if(mAction.equals(ZOOM)) {
                zoom += 10;
            }
            if(mAction.equals(UNZOOM)) {
                zoom -= 10;
            }
            mWebView.getSettings().setTextZoom(zoom);
            getSharedPreferences("zoomPreferences", Context.MODE_PRIVATE)
                    .edit()
                    .putInt("zoom", zoom)
                    .apply();
        }
    }
}