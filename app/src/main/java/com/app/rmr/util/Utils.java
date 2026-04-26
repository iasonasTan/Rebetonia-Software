package com.app.rmr.util;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.util.Log;

import java.util.function.Function;

/**
 * This class contains documented, reusable utility methods and classes.
 */
public final class Utils {
    /**
     * This class returns results of given function and if any exception is thrown, false is returned.
     * @param object object used to generate a result.
     * @param func func that returns the condition
     * @return true only and only if func returns it and no exception is thrown; false otherwise.
     * @param <T> Type of object to check.
     */
    public static <T> boolean calculate(T object, Function<T, Boolean> func) {
        try {
            return func.apply(object);
        } catch (Exception npe) {
            Log.d("utils.calculate", "NullPointerException ignored.");
            return false;
        }
    }

    /**
     * This class checks if night mode is enabled.
     * @param context Context to check if it has night theme enabled.
     * @return true, if night theme is enabled; false otherwise.
     */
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

    /**
     * Retrieves the version name of the application.
     * @param context The application context.
     * @return The version name string, or an error message if it cannot be retrieved.
     */
    public static String getAppVersion(Context context) {
        try {
            PackageManager packageManager = context.getPackageManager();
            PackageInfo packageInfo = packageManager.getPackageInfo(context.getPackageName(), 0);
            return packageInfo.versionName;
        } catch (Exception e) {
            return "Could not get app version";
        }
    }

    /**
     * Convert a NON RGBA android color to a HTML Hex Color.
     * @param color Android color to convert.
     * @return Given color in HTML Hex format.
     */
    public static String colorAndroidToHex(int color) {
        return String.format("%06X", (0xFFFFFF & color));
    }
}
