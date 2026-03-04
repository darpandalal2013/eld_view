package com.the_tms.ui.activity;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import com.tms.R;

/**
 * Created by Amlan on 9/13/2017.
 */

public class EnableAutoDateAndTimePromptActivity extends Activity
{
    Button setTimeButton;
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enable_auto_date_time_promt);

        setTimeButton = (Button)findViewById(R.id.setTimeButton);
        setTimeButton.setOnClickListener(new View.OnClickListener()
        {
            @Override
            public void onClick(View v)
            {
                Toast.makeText(EnableAutoDateAndTimePromptActivity.this, "Please turn on Auto Date & Time and Auto Time Zone", Toast.LENGTH_LONG).show();
                startActivityForResult(new Intent(android.provider.Settings.ACTION_DATE_SETTINGS), 0);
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
