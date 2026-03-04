package com.the_tms.ui.activity;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;

import com.afollestad.materialdialogs.MaterialDialog;
import com.the_tms.ui.base.BaseActivity;
import com.the_tms.ui.custom.CustomTextView;
import com.the_tms.ui.view.BaseView;
import com.the_tms.utils.DBLogs;
import com.tms.R;

/**
 * Created by Amlan on 3/7/2017.
 */

public class DotInspectionModeActivity extends BaseActivity implements BaseView,View.OnClickListener
{
    CustomTextView beginInspection, sendLogs, emailPdfBtn;
    private Menu menu;

    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        View v = LayoutInflater.from(this).inflate(R.layout.dot_inspection_mode, null);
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
    public void initView(View view)
    {
        beginInspection = (CustomTextView)view.findViewById(R.id.beginInspection);
        beginInspection.setOnClickListener(this);
        sendLogs = (CustomTextView)view.findViewById(R.id.sendLogs);
        sendLogs.setOnClickListener(this);

        emailPdfBtn = (CustomTextView)view.findViewById(R.id.emailPdfBtn);
        emailPdfBtn.setOnClickListener(this);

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
    public <T> void setDataOnView(T data) {

    }

    @Override
    public void onClick(View view)
    {
        DBLogs dbLogs = new DBLogs(DotInspectionModeActivity.this);
        if (view == beginInspection)
        {
            if (dbLogs.getProfilesCount() > 0)
            {
                Intent intent = new Intent(this, PdfViewActivity.class).putExtra("currentDate",GetCurrentDate());
                intent.putExtra("dbFormattedDate", GetCurrentDateForDB());
                intent.putExtra("purpose","view");
                startActivity(intent);
            }
            else
            {
                new MaterialDialog.Builder(DotInspectionModeActivity.this)
                        .content("There are no driver logs to be displayed on the PDF, please add some logs before trying to open the PDF")
                        .positiveText("OK")
                        .show();
            }
        }
        if (view == sendLogs)
        {
            if (dbLogs.getProfilesCount() > 0)
            {
                Intent intent = new Intent(this, PdfViewActivity.class).putExtra("currentDate",GetCurrentDate());
                intent.putExtra("dbFormattedDate", GetCurrentDateForDB());
                intent.putExtra("purpose","send");
                startActivity(intent);
            }
            else
            {
                new MaterialDialog.Builder(DotInspectionModeActivity.this)
                        .content("There are no driver logs to be sent, please add some logs before trying to send the PDF")
                        .positiveText("OK")
                        .show();
            }
        }
        if (view == emailPdfBtn)
        {
            if (dbLogs.getProfilesCount() > 0)
            {
                Intent intent = new Intent(this, PdfViewActivity.class).putExtra("currentDate",GetCurrentDate());
                intent.putExtra("dbFormattedDate", GetCurrentDateForDB());
                intent.putExtra("purpose","emailPdf");
                startActivity(intent);
            }
            else
            {
                AlertDialog.Builder builder = new AlertDialog.Builder(context, R.style.AppCompatAlertDialogStyle);
                builder.setTitle("The Tms");
                builder.setMessage("There are no driver logs to be sent, please add some logs before trying to send the PDF");
                builder.setPositiveButton("Ok", new DialogInterface.OnClickListener()
                {
                    @Override
                    public void onClick(DialogInterface dialog, int which)
                    {
                        dialog.dismiss();
                    }
                });

                builder.show();
            }
        }
        dbLogs.close();
    }





    @Override
    public void onResume()
    {
        super.onResume();
        this.invalidateOptionsMenu();
        supportInvalidateOptionsMenu();


    }


    @Override
    public void onBackPressed() {
        this.finish();
    }
}
