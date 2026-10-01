package com.app.rmr;

import android.annotation.SuppressLint;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.CheckBox;
import android.widget.NumberPicker;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.app.rmr.util.Utils;

import java.util.Calendar;

import yuku.ambilwarna.AmbilWarnaDialog;

/**
 * Activity for managing application settings and preferences.
 * Allows users to customize the UI appearance, colors, and check for app updates.
 */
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

        // Set min/max values and listeners for number inputs.
        NumberPicker brInput = findViewById(R.id.select_br_np);
        brInput.setMinValue(0);
        brInput.setMaxValue(100);
        brInput.setOnValueChangedListener((picker, oldVal, newVal) ->
                getSharedPreferences("style", Context.MODE_PRIVATE)
                        .edit()
                        .putInt("br", newVal)
                        .apply()
        );

        NumberPicker spaceInput = findViewById(R.id.select_space_np);
        spaceInput.setMinValue(0);
        spaceInput.setMaxValue(100);
        spaceInput.setOnValueChangedListener((picker, oldVal, newVal) ->
                getSharedPreferences("style", Context.MODE_PRIVATE)
                        .edit()
                        .putInt("m", newVal/2)
                        .putInt("p", newVal/2)
                        .apply()
        );

        NumberPicker fwInput = findViewById(R.id.select_fw);
        fwInput.setMinValue(1);
        fwInput.setMaxValue(9);
        fwInput.setOnValueChangedListener((picker, oldVal, newVal) ->
                getSharedPreferences("style", Context.MODE_PRIVATE)
                        .edit()
                        .putInt("fw", newVal)
                        .apply()
        );

        NumberPicker bwInput = findViewById(R.id.select_bw);
        bwInput.setMinValue(0);
        bwInput.setMaxValue(100);
        bwInput.setOnValueChangedListener((picker, oldVal, newVal) ->
                getSharedPreferences("style", Context.MODE_PRIVATE)
                        .edit()
                        .putInt("bw", newVal)
                        .apply()
        );

        CheckBox fullScreen = findViewById(R.id.full_screen_cb); // Listener added after loading.

        // Set listeners for select bg/fg color buttons.
        int prevBgc = Color.parseColor("#"+getSharedPreferences("style", Context.MODE_PRIVATE).getString("bc", "000000"));
        findViewById(R.id.select_bgc_btn)
                .setOnClickListener(ignored -> new AmbilWarnaDialog(this, prevBgc, false, new AmbilWarnaDialog
                        .OnAmbilWarnaListener() {
                    @Override
                    public void onCancel(AmbilWarnaDialog dialog) {
                        // nothing
                    }

                    @Override
                    public void onOk(AmbilWarnaDialog dialog, int color) {
                        getSharedPreferences("style", Context.MODE_PRIVATE)
                                .edit()
                                .putString("bc", Utils.colorAndroidToHex(color))
                                .apply();
                    }
                }).show());

        int prevFgc = Color.parseColor("#"+getSharedPreferences("style", Context.MODE_PRIVATE).getString("fc", "000000"));
        findViewById(R.id.select_fgc_btn)
                .setOnClickListener(ignored -> new AmbilWarnaDialog(this, prevFgc, false, new AmbilWarnaDialog
                        .OnAmbilWarnaListener() {
                    @Override
                    public void onCancel(AmbilWarnaDialog dialog) {
                        // nothing
                    }

                    @Override
                    public void onOk(AmbilWarnaDialog dialog, int color) {
                        getSharedPreferences("style", Context.MODE_PRIVATE)
                                .edit()
                                .putString("fc", Utils.colorAndroidToHex(color))
                                .apply();
                    }
                }).show());

        // Config use_custom_style_cb
        ViewGroup viewGroup = findViewById(R.id.monochrome_settings_container);
        CheckBox checkBox = findViewById(R.id.use_custom_style_cb);
        checkBox.setOnClickListener(v -> {
            viewGroup.setVisibility(checkBox.isChecked() ? View.VISIBLE : View.GONE);
            getSharedPreferences("style", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("use_monochrome", checkBox.isChecked())
                    .apply();
        });

        // LOAD PREVIOUSLY SAVED SETTINGS
        SharedPreferences prefs = getSharedPreferences("style", Context.MODE_PRIVATE);

        checkBox.setChecked(prefs.getBoolean("use_monochrome", false));
        viewGroup.setVisibility(checkBox.isChecked() ? View.VISIBLE : View.GONE);

        spaceInput.setValue((prefs.getInt("m", 0)+prefs.getInt("p", 0))/2);
        brInput.setValue(prefs.getInt("br", 0));
        fwInput.setValue(prefs.getInt("fw", 0));
        bwInput.setValue(prefs.getInt("bw", 0));
        fullScreen.setChecked(prefs.getBoolean("fullscreen", false));

        fullScreen.setOnCheckedChangeListener((buttonView, isChecked) -> {
            getSharedPreferences("style", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("fullscreen", isChecked)
                    .apply();
            new AlertDialog.Builder(this)
                    .setTitle(R.string.restart_app)
                    .setMessage(R.string.restart_app_desc)
                    .show();
        });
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
                .append("?").append("version=").append(Utils.getAppVersion(getBaseContext()))
                .append("&").append("night=").append(Utils.isNightMode(getBaseContext()) ? 1 : 0);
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