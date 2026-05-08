package com.app.rmr.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.util.Log;

/**
 * Manages the generation of application-specific URLs.
 * Integrates user preferences and system settings (like night mode) into the URL parameters.
 */
public final class URLManager {
    /**
     * Generates a URL for the request manager based on current context and highlight state.
     *
     * @param context   The application context to access SharedPreferences and system resources.
     * @param highlight Whether to enable the highlight parameter in the URL.
     * @return The fully constructed URL string.
     */
    public static String getUrl(Context context, boolean highlight) {
        URLBuilder url = new URLBuilder("rebetonia.rf.gd")
                .setPath("admin-09fio23r09fJF093L.php")
                .addProperty("highlight", String.valueOf(highlight?1:0));

        // ALL COLORS MUST USE THE FOLLOWING FORMAT #FFFFFF
        // CSS UNITS SHOULD NOT BE ADDED.
        SharedPreferences preferences = context.getSharedPreferences("style", Context.MODE_PRIVATE);
        if(preferences.getBoolean("use_monochrome", false)) {
            url.addProperty("bc", preferences.getString("bc", "FFFFFF"));
            url.addProperty("fc", preferences.getString("fc", "000000"));
            url.addProperty("m",  String.valueOf(preferences.getInt("m",  2)));
            url.addProperty("p",  String.valueOf(preferences.getInt("p",  2)));
            url.addProperty("br", String.valueOf(preferences.getInt("br", 5)));
            url.addProperty("fw", String.valueOf(preferences.getInt("fw", 2)*100));
            url.addProperty("bw", String.valueOf(preferences.getInt("bw", 2)));
        } else if (Utils.isNightMode(context)) {
            url.addProperty("night", "1");
        }

        Log.d("url_gen", "Generated URL "+url.build());
        return url.build();
    }

    private URLManager() {
    }
}

/*
    https
    rebetonia.rf.gd
    admin-09fio23r09fJF093L.php
    AND
    (
        bc=230000
       AND
        fc=ff33ff
       AND
        br=20
       AND
        m=5
       AND
        p=5
    )
    OR
    (
        night=1
    )
    OR
    (
        highlight=1
    )
     */