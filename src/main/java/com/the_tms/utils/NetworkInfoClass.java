package com.the_tms.utils;

import android.content.Context;
import android.net.ConnectivityManager;

public class NetworkInfoClass
{
    Context mContext;
    public NetworkInfoClass(Context context)
    {
        this.mContext = context;
    }

    public Boolean isNetworkAvailable()
    {
        ConnectivityManager connectivityManager
                = (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        android.net.NetworkInfo activeNetworkInfo = connectivityManager.getActiveNetworkInfo();
        return activeNetworkInfo != null && activeNetworkInfo.isConnectedOrConnecting();
    }

    public static Boolean isOnline()
    {
        try
        {
           // Process p1 = java.lang.Runtime.getRuntime().exec("ping -c 1 http://52.201.78.219/");
            Process p1 = java.lang.Runtime.getRuntime().exec("ping -c 1 www.google.com");
            int returnVal = p1.waitFor();
            boolean reachable = (returnVal==0);
            return reachable;
        }
        catch (Exception e)
        {
            e.printStackTrace();
        }
        return false;
    }
}
