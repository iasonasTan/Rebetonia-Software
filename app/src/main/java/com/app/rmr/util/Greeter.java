package com.app.rmr.util;

import android.app.AlertDialog;
import android.content.Context;

import com.app.rmr.R;

public final class Greeter {

    public void greet(Context context) {
        boolean haveGreeted = context.getSharedPreferences("greet", Context.MODE_PRIVATE)
                .getBoolean("greeted", false);
        if(!haveGreeted) {
            new AlertDialog.Builder(context)
                    .setTitle(R.string.notifications_may_not)
                    .setMessage(R.string.battery_warning)
                    .setCancelable(false)
                    .setPositiveButton(context.getString(R.string.ok), (dialog, which) -> {
                        dialog.dismiss();
                    })
                    .show();
            context.getSharedPreferences("greet", Context.MODE_PRIVATE)
                    .edit()
                    .putBoolean("greeted", true)
                    .apply();
        }
    }
}
