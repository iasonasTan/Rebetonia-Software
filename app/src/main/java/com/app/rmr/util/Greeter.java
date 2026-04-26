package com.app.rmr.util;

import android.app.AlertDialog;
import android.content.Context;

import com.app.rmr.R;

/**
 * Handles the initial greeting/warning logic for the user.
 * Displays a one-time dialog regarding battery and notification settings.
 */
public final class Greeter {

    /**
     * Shows a warning dialog if the user has not been greeted before.
     * Marks the user as "greeted" in SharedPreferences upon display.
     * @param context The context used to display the dialog and access SharedPreferences.
     */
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
