package com.app.rmr;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;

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
