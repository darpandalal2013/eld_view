package com.the_tms.ui.viewmodel;

import android.content.Intent;

import com.the_tms.ui.activity.DeviceListActivity;
import com.the_tms.ui.activity.DriverDetailsActivity;

/**
 * Created by Creative Mantra
 */

public class DeviceListViewModel
{
    private static final String TAG = DeviceListActivity.class.getSimpleName();
    private DeviceListActivity mActivity;

    public DeviceListViewModel(DeviceListActivity activity)
    {
        mActivity = activity;
    }

    public void onConnectClickEvent()
    {
        mActivity.startActivity(new Intent(mActivity, DriverDetailsActivity.class));
    }

    public void onCancelClickEvent()
    {

    }

    public void onRefreshClickEvent()
    {

    }
}
