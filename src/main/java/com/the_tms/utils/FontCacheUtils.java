package com.the_tms.utils;

import android.content.Context;
import android.graphics.Typeface;

import java.util.HashMap;

/**
 * Created by Creative Mantra
 */

public class FontCacheUtils {
    private static final String TAG = FontCacheUtils.class.getSimpleName();
    private static HashMap<String, Typeface> fontCache = new HashMap<>();

    public static Typeface getTypeface(String fontname, Context context) {
        Typeface typeface = null;
        try {
            typeface = fontCache.get(fontname);

            if (typeface == null) {
                try {
                    typeface = Typeface.createFromAsset(context.getAssets(), fontname);
                } catch (Exception e) {
                    return null;
                }

                fontCache.put(fontname, typeface);
            }
        } catch (Exception e) {
            AppLog.e(TAG, e.getMessage(), e);
        }

        return typeface;
    }
}
