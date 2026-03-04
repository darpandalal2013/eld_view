package com.the_tms.ui.activity;

import android.os.Bundle;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;

import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.view.BaseView;
import com.the_tms.ui.viewmodel.DeviceListViewModel;
import com.tms.R;
import com.the_tms.ui.adapter.DevicesAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by Creative Mantra
 */

public class DeviceListActivity extends BaseActivity implements BaseView, View.OnClickListener
{

    private static final String TAG = DeviceListActivity.class.getSimpleName();
    private RecyclerView mRvDevices;
    private DeviceListViewModel mViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_devices, null);
        addLayoutToContainer(v);
        mViewModel = new DeviceListViewModel(this);
        initView(v);
    }

    @Override
    public String getActionTitle()
    {
        return null;
    }

    @Override
    public boolean isDisplayHomeAsUpEnabled()
    {
        return true;
    }

    @Override
    public boolean hasDrawer()
    {
        return true;
    }

    @Override
    public void initView(View view)
    {
        mRvDevices = (RecyclerView) view.findViewById(R.id.rvDevices);
        mRvDevices.setLayoutManager(new LinearLayoutManager(this));
        mRvDevices.setAdapter(new DevicesAdapter(this, getTempList()));

        view.findViewById(R.id.imgRefreshDevices).setOnClickListener(this);
        view.findViewById(R.id.txtDeviceConnect).setOnClickListener(this);
        view.findViewById(R.id.txtDeviceCancel).setOnClickListener(this);
    }

    @Override
    public <T> void setDataOnView(T data) {

    }

    @Override
    public void onClick(View view) {
        switch (view.getId()) {
            case R.id.imgRefreshDevices:
                mViewModel.onRefreshClickEvent();
                break;

            case R.id.txtDeviceConnect:
                mViewModel.onConnectClickEvent();
                break;
            
            case R.id.txtDeviceCancel:
                mViewModel.onCancelClickEvent();
                break;
        }
    }

    private List<String> getTempList()
    {
        List<String> list = new ArrayList<>();
        list.add("Unit 1111");
        list.add("Unit 1114");
        return list;
    }
}
