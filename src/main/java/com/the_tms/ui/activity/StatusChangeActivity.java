package com.the_tms.ui.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;

import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.view.BaseView;
import com.tms.R;

/**
 * Created by comp on 2/3/2017.
 */

public class StatusChangeActivity extends BaseActivity implements BaseView, View.OnClickListener
{
    private static final String TAG = StatusChangeActivity.class.getSimpleName();
    private ImageView mImgGraph;
    private EditText mEdtLocation, mEdtNotes;
    private Menu menu;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.activity_status_change, null);
        addLayoutToContainer(v);
        setDataOnView(null);
        initView(v);

    }

    @Override
    public void onClick(View v)
    {
        switch (v.getId()) {
            case R.id.txtUpdate:
                break;
            case R.id.txtCancel:
                break;
        }
    }

    @Override
    public String getActionTitle() {
        return getResources().getString(R.string.edit);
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
        findViewById(R.id.txtUpdate).setOnClickListener(this);
        findViewById(R.id.txtCancel).setOnClickListener(this);
        mImgGraph = (ImageView) findViewById(R.id.imgGraph);
        mEdtLocation = (EditText) findViewById(R.id.edtLocation);
        mEdtNotes = (EditText) findViewById(R.id.edtNotes);

        if (!BluetoothDeviceListActivity.bluetoothConnected)
        {
            lowerBanner.setVisibility(View.VISIBLE);
        }
        else
        {
            lowerBanner.setVisibility(View.GONE);
        }
    }

    @Override
    public <T> void setDataOnView(T data)
    {
        //ImageUtils.getImageLoader(this).displayImage("drawable://" + R.drawable.ic_graph, mImgGraph);
        //Picasso.with(this).load(R.drawable.ic_graph).fit().into(mImgGraph);
    }



    @Override
    public void onResume()
    {
        super.onResume();
        this.invalidateOptionsMenu();
        supportInvalidateOptionsMenu();


    }


}
