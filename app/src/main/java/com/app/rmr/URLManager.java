package com.app.rmr;

import android.content.Context;

final class URLManager {
    public static String getUrl(Context context, boolean highlight) {
        String url = "https://rebetonia.rf.gd/admin-09fio23r09fJF093L.php";
        if (Utils.isNightMode(context)) {
            url = url + "?night=1";
        }
        if (highlight) {
            url = url + "&highlight=1";
        }
        return url;
    }

    private URLManager() {
    }
}
