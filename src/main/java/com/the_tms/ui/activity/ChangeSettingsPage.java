package com.the_tms.ui.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;

import com.the_tms.utils.SaveSharedPreference;
import com.tms.R;

/**
 * Created by Amlan on 9/20/2017.
 */

public class ChangeSettingsPage extends Activity
{
    Button changeSettingsBtn;
    @Override
    public void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.page_6);

        changeSettingsBtn = (Button)findViewById(R.id.changeSettingsBtn);
        changeSettingsBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v)
            {
                if (Build.VERSION.SDK_INT >= 23)
                {
                    SaveSharedPreference.CheckSettingStatus(ChangeSettingsPage.this, true);
                    Intent myIntent = new Intent();
                    myIntent.setAction(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS);
                    startActivity(myIntent);
                    finish();
                }
            }
        });
    }
}
