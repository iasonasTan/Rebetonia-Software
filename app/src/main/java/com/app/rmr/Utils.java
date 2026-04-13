package com.app.rmr;

import android.content.Context;
import android.content.res.Configuration;
import android.util.Log;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * This class contains documented, reusable utility methods and classes.
 */
public final class Utils {
    /**
     *
     * @param object
     * @param func
     * @return
     * @param <T>
     */
    public static <T> boolean calculate(T object, Function<T, Boolean> func) {
        try {
            return func.apply(object);
        } catch (Exception npe) {
            Log.d("utils.calculate", "NullPointerException ignored.");
            return false;
        }
    }

    // Source - https://stackoverflow.com/a/71727623
    // Posted by Mustafa Poya
    // Retrieved 2026-04-12, License - CC BY-SA 4.0
    public static boolean isNightMode(Context context) {
        int nightModeFlags = context.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES;
    }


    /**
     * Private constructor to prevent instantiation.
     */
    private Utils() {
    }
}
