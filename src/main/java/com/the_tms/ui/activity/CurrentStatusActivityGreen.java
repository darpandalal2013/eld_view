package com.the_tms.ui.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import com.tms.R;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.SaveSharedPreference;

import static com.the_tms.ui.activity.DriverStatusActivity.txtBreakStatus;
import static com.the_tms.ui.activity.DriverStatusActivity.viewInitialized;

/**
 * Created by Amlan on 3/7/2017.
 */

public class CurrentStatusActivityGreen extends BaseActivity implements BaseView,View.OnClickListener
{
    private static final String TAG = CurrentStatusActivity.class.getSimpleName();
    public static CustomTextView mTxtTime,textViewTitle, txtBreakTimeRemaining;
    private TextView mTxtDriverName, mTxtTruckNumber, mTxtTrailerNumber ;
    static CurrentStatusActivityGreen activityGreen;
    private Menu menu;
    public static boolean greenActivityInstance = false;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,WindowManager.LayoutParams.FLAG_FULLSCREEN);
        //requestWindowFeature(Window.FEATURE_NO_TITLE);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_current_status_green, null);
        addLayoutToContainer(v);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        activityGreen = this;
        greenActivityInstance = true;
        initView(v);
    }

    public static CurrentStatusActivityGreen getInstance()
    {
        return   activityGreen;
    }

    @Override
    public String getActionTitle() {
        return null;
    }

    @Override
    public boolean isDisplayHomeAsUpEnabled() {
        return true;
    }

    @Override
    public boolean hasDrawer() {
        return true;
    }

    @Override
    public void initView(View view)
    {
        mTxtDriverName = (TextView) view.findViewById(R.id.txtDriverStatusName);
        mTxtTruckNumber = (TextView) view.findViewById(R.id.txtDriverStatusTruck);
        mTxtTrailerNumber = (TextView) view.findViewById(R.id.txtDriverStatusTrailer);
        mTxtTime = (CustomTextView) view.findViewById(R.id.txtTimeRemaining);
        txtBreakTimeRemaining = (CustomTextView)view.findViewById(R.id.txtBreakTimeRemaining);
        view.findViewById(R.id.imgAnnouncement).setOnClickListener(this);
        SaveSharedPreference.ViewStarted(this, true);
        textViewTitle = (CustomTextView)view.findViewById(R.id.textViewTitle);
        //baseTextView = (CustomTextView)view.findViewById(R.id.baseTextView);

        if (viewInitialized)
        {
            txtBreakTimeRemaining.setText(txtBreakStatus.getText().toString());
        }

        DriverStatusActivity.getCurrentStatus = "2";
        DriverStatusActivity.trip_status_value = "2";

    }

    @Override
    public <T> void setDataOnView(T data) {

    }

    @Override
    public void onClick(View view)
    {

    }

    @Override
    public void onBackPressed()
    {
        //super.onBackPressed();
    }


    @Override
    public void onDestroy()
    {
        SaveSharedPreference.ViewStarted(this, false);
        greenActivityInstance = false;
        super.onDestroy();
    }



    @Override
    public void onResume()
    {
        super.onResume();
        this.invalidateOptionsMenu();
        supportInvalidateOptionsMenu();

        if (!BluetoothDeviceListActivity.bluetoothConnected)
        {
            lowerBanner.setVisibility(View.VISIBLE);
        }
        else
        {
            lowerBanner.setVisibility(View.GONE);
        }
    }


}
