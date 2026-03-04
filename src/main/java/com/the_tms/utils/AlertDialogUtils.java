package com.the_tms.utils;

import android.content.Context;
import com.google.android.material.snackbar.Snackbar;
import android.view.View;
import android.widget.Toast;

/**
 * Created by Creative Mantra
 */
public class AlertDialogUtils
{
    private static final String TAG = AlertDialogUtils.class.getSimpleName();


    /**
     * @param view
     * @param message
     */
    public static void showSnackToast(View view, String message) {
        Snackbar.make(view, message, Snackbar.LENGTH_LONG).show();
    }

    /**
     * @param ctx
     * @param message
     */
    public static void showToast(Context ctx, String message) {
        Toast.makeText(ctx, message, Toast.LENGTH_LONG).show();
    }

}
