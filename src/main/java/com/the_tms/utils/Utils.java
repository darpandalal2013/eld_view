package com.the_tms.utils;

import android.app.ProgressDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.TextView;

import com.tms.R;

import java.util.Hashtable;

/**
 * Created by Creative Mantra
 */

public class Utils {

    private static final String TAG = Utils.class.getSimpleName();
    public Hashtable statusTable= new Hashtable<>();
    /**
     * Check Edit text Validation
     *
     * @param edt
     * @param str
     * @return
     */
    public static boolean isValidText(EditText edt, String str)
    {
        if (edt != null)
        {
            String string = edt.getText().toString().trim();
            if (string != null && edt.getText().toString().length() > 0)
            {
                return true;
            }
            else
            {
                edt.setError(edt.getContext().getResources()
                        .getString(R.string.is_require_text, str));
                return false;
            }
        }
        return false;
    }

    public static class LoadingProgressDialog
    {
        private static ProgressDialog progressDialog;

        static void buildProgressDialog(Context context)
        {
            progressDialog = new ProgressDialog(context);
        }

        public static void showProgressDialog(Context context, String message)
        {
            if (progressDialog == null) {
                buildProgressDialog(context);
            }
            progressDialog.setIndeterminate(true);
            progressDialog.setCancelable(false);
            progressDialog.setMessage(message);
            progressDialog.show();
        }

        public static void closeProgressDialog()
        {
            if (progressDialog != null)
            {
                progressDialog.dismiss();
                progressDialog = null;
            }
        }
    }

    /**
     * get text From Edit Text
     *
     * @param edt
     * @return
     */
    public static String getText(EditText edt)
    {
        return edt.getText().toString();
    }

    /**
     * Hide Keyboard programtically
     *
     * @param context
     * @param view
     */
    public static void hideKeyboard(final Context context, final View view)
    {
        try
        {
            if (view != null)
            {
                InputMethodManager imm = (InputMethodManager) context.getSystemService(Context.INPUT_METHOD_SERVICE);
                imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
            }
        }
        catch (Exception e)
        {
            AppLog.e(TAG, e.getMessage(), e);
        }
    }

    /**
     * Check Server data is Valid or not
     *
     * @param str
     * @return
     */
    public static boolean isValidString(String str)
    {
        try
        {
            if (str != null && str.length() > 0 && !TextUtils.isEmpty(str))
            {
                return true;
            }
            else
            {
                return false;
            }
        }
        catch (Exception e)
        {
            AppLog.e(TAG, e.getMessage(), e);
            return false;
        }
    }

    /**
     * Set Imei Option To Edit Text
     *
     * @param edt
     * @param isNext
     * @param ctx
     */
    public static void setImeiOption(final EditText edt, final boolean isNext, final Context ctx)
    {
        try
        {
            edt.setOnEditorActionListener(new TextView.OnEditorActionListener()
            {
                @Override
                public boolean onEditorAction(TextView v, int actionId, KeyEvent event)
                {
                    try
                    {
                        if (isNext)
                        {
                            if (actionId == EditorInfo.IME_ACTION_NEXT)
                            {
                                AppLog.e(TAG, edt.getText().toString());
                                ((View) v.getTag()).setFocusable(true);
                            }
                        }
                        else
                        {
                            if (actionId == EditorInfo.IME_ACTION_DONE)
                            {
                                Utils.hideKeyboard(ctx, v);
                            }
                        }
                    }
                    catch (Exception e)
                    {
                        e.printStackTrace();
                    }
                    return false;
                }
            });
        }
        catch (Exception e)
        {
            AppLog.e(TAG, e.getMessage(), e);
        }
    }



    public static boolean isValidLatLng(double lat, double lng){
        if(lat < -90 || lat > 90)
        {
            return false;
        }
        else if(lng < -180 || lng > 180)
        {
            return false;
        }else {
            return true;
        }
    }

}
