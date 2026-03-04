package com.the_tms.utils;

import android.util.Log;

import com.tms.BuildConfig;

/**
 * Created by Amlan on 8/16/2017.
 */

public class Debug {


    public static void e(String className, String tag, String message) {
        if (BuildConfig.DEBUG) {
            Log.e(className, tag + ": " + message);
        }
    }

    public static void e(String className, String tag, long message) {
        if (BuildConfig.DEBUG) {
            Log.e(className, tag + ": " + message);
        }
    }

    public static void e(String className, String tag, boolean message) {
        if (BuildConfig.DEBUG) {
            Log.e(className, tag + ": " + message);
        }
    }

}
