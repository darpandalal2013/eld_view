package com.the_tms.ui.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.tms.R;

/**
 * Created by Amlan on 9/29/2017.
 */

public class EnableGPSPrompt extends Activity
{
    Button setTimeButton;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_switch_on_hint);

        setTimeButton = (Button)findViewById(R.id.setTimeButton);
        setTimeButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                Toast.makeText(EnableGPSPrompt.this, "Please turn on the gps", Toast.LENGTH_LONG).show();
                startActivityForResult(new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS), 0);
                finish();
            }
        });


    }

    @Override
    public void onBackPressed()
    {
        super.onBackPressed();
        finish();
    }
}
