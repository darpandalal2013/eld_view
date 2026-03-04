package com.the_tms.ui.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.tms.R;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.view.BaseView;

/**
 * Created by Amlan on 3/7/2017.
 */

public class CurrentStatusActivityYellow extends BaseActivity implements BaseView,View.OnClickListener
{
    private static final String TAG = CurrentStatusActivity.class.getSimpleName();
    private CustomTextView mTxtTime;
    private TextView mTxtDriverName, mTxtTruckNumber, mTxtTrailerNumber;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_current_status_yellow, null);
        addLayoutToContainer(v);
        initView(v);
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
    public void initView(View view) {
        mTxtDriverName = (TextView) view.findViewById(R.id.txtDriverStatusName);
        mTxtTruckNumber = (TextView) view.findViewById(R.id.txtDriverStatusTruck);
        mTxtTrailerNumber = (TextView) view.findViewById(R.id.txtDriverStatusTrailer);
        mTxtTime = (CustomTextView) view.findViewById(R.id.txtTimeRemaining);
        view.findViewById(R.id.imgAnnouncement).setOnClickListener(this);
    }

    @Override
    public <T> void setDataOnView(T data) {

    }

    @Override
    public void onClick(View view)
    {

    }
}
