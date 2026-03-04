package com.the_tms.ui.viewmodel;

import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.activity.DriverDetailsActivity;

/**
 * Created by Creative Mantra
 */

public class DriverDetailsViewModel extends BaseActivity
{
    private static final String TAG = DriverDetailsViewModel.class.getSimpleName();
    private DriverDetailsActivity mActivity;
    String result = null;

    public DriverDetailsViewModel(DriverDetailsActivity activity) {
        mActivity = activity;
    }

    public void onConfirmDetailsClickEvent()
    {
        /*UploadLogs logs = new UploadLogs();
        logs.execute();*/

        /*UploadLogs handler = new UploadLogs();
        try
        {
            result = handler.execute("http://infusionapi.com/tms/api/trip-log?token="+SaveSharedPreference.getToken(mActivity)).get();
        }
        catch (ExecutionException e)
        {
            e.printStackTrace();
        }
        catch (InterruptedException e)
        {
            e.printStackTrace();
        }*/
        //mActivity.startActivity(new Intent(mActivity, DriverStatusActivity.class));

    }

    @Override
    public String getActionTitle() {
        return null;
    }

    @Override
    public boolean isDisplayHomeAsUpEnabled() {
        return false;
    }

    @Override
    public boolean hasDrawer() {
        return false;
    }
}
