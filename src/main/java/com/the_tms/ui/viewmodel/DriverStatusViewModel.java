package com.the_tms.ui.viewmodel;

import android.content.Intent;

import com.the_tms.ui.activity.DotInspectionModeActivity;
import com.the_tms.ui.activity.DriverStatusActivity;
import com.the_tms.ui.activity.ExemptionActivity;
import com.the_tms.ui.activity.StatusChangeActivity;
import com.the_tms.ui.activity.ViewActivity;
import com.the_tms.utils.TMSConstant;
import com.the_tms.ui.activity.ViewLogActivity;

/**
 * Created by Creative Mantra
 */

public class DriverStatusViewModel
{
    private static final String TAG = DriverStatusViewModel.class.getSimpleName();
    private DriverStatusActivity mActivity;

    public DriverStatusViewModel(DriverStatusActivity activity)
    {
        mActivity = activity;
    }

    public void onChangeStatusClickEvent()
    {
        mActivity.startActivity(new Intent(mActivity, StatusChangeActivity.class));
    }

    public void onEnterExceptionClickEvent()
    {
        mActivity.startActivity(new Intent(mActivity, ExemptionActivity.class));
    }

    public void onViewLogsClickEvent()
    {
        Intent i = new Intent(mActivity, ViewLogActivity.class);
        i.putExtra(TMSConstant.INTENT_VIEW_PAGER_TYPE, 0);
        mActivity.startActivity(i);
    }

    public void onVehicleInspectionClickEvent(String currentDate)
    {
        Intent i = new Intent(mActivity, ViewActivity.class);
        i.putExtra("currentDate", currentDate);
        mActivity.startActivity(i);
    }

    public void onDotInspectionClickEvent()
    {
        mActivity.startActivity(new Intent(mActivity, DotInspectionModeActivity.class));
    }
}
