package com.the_tms.ui.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.view.BaseView;
import com.tms.R;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.viewmodel.CurrentStatusViewModel;

/**
 * Created by Creative Mantra
 */

public class CurrentStatusActivity extends BaseActivity implements BaseView,View.OnClickListener
{
    private static final String TAG = CurrentStatusActivity.class.getSimpleName();
    private CustomTextView mTxtTime;
    private TextView mTxtDriverName, mTxtTruckNumber, mTxtTrailerNumber, txtBreakTimeRemaining;
    private CurrentStatusViewModel mViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_current_status, null);
        addLayoutToContainer(v);
        mViewModel = new CurrentStatusViewModel(this);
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
    public void initView(View view)
    {
        mTxtDriverName = (TextView) view.findViewById(R.id.txtDriverStatusName);
        mTxtTruckNumber = (TextView) view.findViewById(R.id.txtDriverStatusTruck);
        mTxtTrailerNumber = (TextView) view.findViewById(R.id.txtDriverStatusTrailer);
        mTxtTime = (CustomTextView) view.findViewById(R.id.txtTimeRemaining);
        txtBreakTimeRemaining = (CustomTextView)view.findViewById(R.id.txtBreakTimeRemaining);
        view.findViewById(R.id.imgAnnouncement).setOnClickListener(this);
    }

    @Override
    public <T> void setDataOnView(T data) {

    }

    @Override
    public void onClick(View view)
    {
        switch (view.getId())
        {
            case R.id.imgAnnouncement:
                mViewModel.onAnnocmentClickEvent();
                break;
        }
    }
}
