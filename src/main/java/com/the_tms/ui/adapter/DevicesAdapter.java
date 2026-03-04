package com.the_tms.ui.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.the_tms.ui.base.BaseRecyclerAdapter;
import com.the_tms.utils.AlertDialogUtils;
import com.tms.R;

import java.util.List;

/**
 * Created by Creative Mantra
 */

public class DevicesAdapter extends BaseRecyclerAdapter {
    private static final String TAG = DevicesAdapter.class.getSimpleName();
    private List<String> mList;
    private Context mContext;
    private TextView mTxtDevices;

    public DevicesAdapter(Context ctx, List<String> list) {
        mContext = ctx;
        mList = list;
    }

    @Override
    public View addRowLayout(ViewGroup parent)
    {
        View v = LayoutInflater.from(mContext).
                inflate(R.layout.row_layout_devices, parent, false);
        return v;
    }

    @Override
    public void initView(View view) {
        mTxtDevices = (TextView) view.findViewById(R.id.txtItemDevices);
    }

    @Override
    public <T> void setUpData(int pos, T data) {
        String devicesText = (String) data;
        mTxtDevices.setText(devicesText);
    }

    @Override
    public int getListCount() {
        return mList.size();
    }

    @Override
    public <T> T getItemAt(int pos) {
        return (T) mList.get(pos);
    }

    @Override
    public <T> void onItemClickEvent(int pos, T data)
    {
        AlertDialogUtils.showToast(mContext, (String) data);
    }
}
